/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl;

import ai.gebo.security.services.impl.authmanagers.SessionAwareReactiveAuthenticationManager;

import io.jsonwebtoken.Claims;

import ai.gebo.security.services.GatewayRequestOrigins;
import ai.gebo.security.services.IGAuthenticatedTokenObserver;

import org.springframework.beans.factory.ObjectProvider;

import java.util.Map;

import java.util.Collections;

import java.util.Base64;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.ReactiveAuthenticationManagerResolver;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtReactiveAuthenticationManager;
import org.springframework.security.oauth2.server.resource.authentication.OpaqueTokenReactiveAuthenticationManager;
import org.springframework.security.oauth2.server.resource.introspection.ReactiveOpaqueTokenIntrospector;
import org.springframework.web.server.ServerWebExchange;

import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.authmanagers.GOauth2ResourceServerUserProvisioner;
import ai.gebo.security.services.impl.authmanagers.GReactiveJwtAuthenticationConverter;
import ai.gebo.security.services.impl.authmanagers.GReactiveOpaqueTokenAuthenticationConverter;
import ai.gebo.security.services.impl.authmanagers.Oauth2TokenUserLoader;
import ai.gebo.security.services.impl.authmanagers.OpaqueTokenIntrospectorCache;
import ai.gebo.security.services.impl.authmanagers.ReactiveJwtDecoderCache;
import ai.gebo.security.services.impl.authmanagers.ReactiveSecurityHeaderUtil;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tools.jackson.databind.ObjectMapper;

/**
 * Reactive (WebFlux) counterpart of
 * {@link GHttpRequestAuthenticationManagerResolverImpl}: resolves, per exchange,
 * a {@link ReactiveAuthenticationManager} for a local JWT or a dynamically
 * configured OAuth2 provider (JWT or opaque token), applying the same
 * header-based routing rules.
 *
 * <p>
 * The OAuth2 managers use the provisioning converters
 * ({@link GReactiveJwtAuthenticationConverter} /
 * {@link GReactiveOpaqueTokenAuthenticationConverter}), so - exactly as on the
 * servlet path - a validated token whose user does not exist yet triggers a
 * policy-gated create/sync, while an unauthenticated token never can.
 * </p>
 *
 * <p>
 * This is the reactive parallel provided for a WebFlux deployment; wire it into a
 * {@code SecurityWebFilterChain}'s {@code oauth2ResourceServer(...)} the way the
 * servlet chain wires {@code authenticationManagerResolver()}. Provider-config
 * lookups (blocking DAO) and the blocking user-details load are kept off the
 * event loop via the bounded-elastic scheduler.
 * </p>
 */
public class GReactiveHttpRequestAuthenticationManagerResolverImpl
		implements ReactiveAuthenticationManagerResolver<ServerWebExchange> {

	private static final Logger LOGGER = LoggerFactory
			.getLogger(GReactiveHttpRequestAuthenticationManagerResolverImpl.class);

	/**
	 * The client is told only that its bearer token is invalid: the reason (which may say how
	 * authentication is configured here) goes to the server log, never into the response's
	 * WWW-Authenticate error_description.
	 */
	private static InvalidBearerTokenException invalidBearerToken(String reason) {
		LOGGER.debug("Bearer token refused: {}", reason);
		return new InvalidBearerTokenException("Invalid bearer token");
	}
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	private final UserDetailsService customUserDetailsService;
	// Which Gebo.ai user a validated provider's token is, for the converters built below
	private final Oauth2TokenUserLoader oauth2TokenUserLoader;
	private final IGOauth2RuntimeConfigurationDao oauth2RuntimeConfigurationDao;
	private final LocalJwtTokenProvider tokenProvider;
	// Nullable: policy-gated resource-server provisioner (as on the servlet path).
	private final GOauth2ResourceServerUserProvisioner provisioner;
	private final ReactiveJwtDecoderCache reactiveJwtDecoderCache = new ReactiveJwtDecoderCache();
	private final OpaqueTokenIntrospectorCache opaqueTokenIntrospectorCache = new OpaqueTokenIntrospectorCache();

	// The sessions store, when present: told of every local token that authenticates
	private final List<IGAuthenticatedTokenObserver> tokenObservers;
	// In microservices: the observers are told a request's address and user agent only
	// when the gateway forwarded it (GatewayRequestOrigins)
	private final boolean gatewayOriginsOnly;

	public GReactiveHttpRequestAuthenticationManagerResolverImpl(UserDetailsService customUserDetailsService,
			IGOauth2RuntimeConfigurationDao oauth2RuntimeConfigurationDao, LocalJwtTokenProvider tokenProvider,
			IGUsersAdminService usersAdminService, GOauth2ResourceServerUserProvisioner provisioner,
			ObjectProvider<IGAuthenticatedTokenObserver> tokenObservers, boolean gatewayOriginsOnly) {
		this.tokenObservers = tokenObservers != null ? tokenObservers.orderedStream().toList() : List.of();
		this.gatewayOriginsOnly = gatewayOriginsOnly;
		this.customUserDetailsService = customUserDetailsService;
		this.oauth2TokenUserLoader = new Oauth2TokenUserLoader(usersAdminService, customUserDetailsService);
		this.oauth2RuntimeConfigurationDao = oauth2RuntimeConfigurationDao;
		this.tokenProvider = tokenProvider;
		this.provisioner = provisioner;
	}

	@Override
	public Mono<ReactiveAuthenticationManager> resolve(ServerWebExchange exchange) {
		SecurityHeaderData header = ReactiveSecurityHeaderUtil.getSecurityHeaderData(exchange);
		if (header.isEmpty())
			return Mono.empty();
		switch (header.getAuthType()) {
		case LOCAL_JWT:
			return Mono.just(localJwtManager(exchange));
		case OAUTH2:
			// Building an OAuth2 manager reads provider config (blocking DAO) and, for JWT,
			// performs OIDC discovery; keep that off the event loop.
			// a token of an external identity provider: listed and revocable by its hash
			return Mono.fromCallable(() -> (ReactiveAuthenticationManager) new SessionAwareReactiveAuthenticationManager(
					oauth2Manager(header), header.getToken(), tokenProvider, tokenObservers, clientIp(exchange),
					userAgent(exchange), header.getAuthProviderId())).subscribeOn(Schedulers.boundedElastic());
		default:
			return Mono.empty();
		}
	}

	private ReactiveAuthenticationManager oauth2Manager(SecurityHeaderData header) {
		if (header.getAuthProviderId() != null
				&& !header.getAuthProviderId().equals(SecurityHeaderUtil.DEFAULT_PROVIDER_ID)) {
			Oauth2RuntimeConfiguration oauth2Configuration = oauth2RuntimeConfigurationDao
					.findByCode(header.getAuthProviderId());
			return isJwtFormatStrict(header.getToken()) ? singleJwt(oauth2Configuration)
					: singleOpaque(oauth2Configuration);
		}
		List<Oauth2RuntimeConfiguration> oauth2AuthenticationConfigs = oauth2RuntimeConfigurationDao
				.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		if (oauth2AuthenticationConfigs.isEmpty())
			throw invalidBearerToken(
					"Oauth2 specified in request header but no AUTHENTICATION oauth2 configuration found");
		return isJwtFormatStrict(header.getToken()) ? multiJwt(oauth2AuthenticationConfigs)
				: multiOpaque(oauth2AuthenticationConfigs);
	}

	private ReactiveAuthenticationManager singleJwt(Oauth2RuntimeConfiguration cfg) {
		ReactiveJwtDecoder decoder = reactiveJwtDecoderCache.forConfiguration(cfg);
		JwtReactiveAuthenticationManager manager = new JwtReactiveAuthenticationManager(decoder);
		manager.setJwtAuthenticationConverter(
				new GReactiveJwtAuthenticationConverter(oauth2TokenUserLoader, provisioner, cfg));
		return manager;
	}

	private ReactiveAuthenticationManager singleOpaque(Oauth2RuntimeConfiguration cfg) {
		ReactiveOpaqueTokenIntrospector introspector = opaqueTokenIntrospectorCache.reactiveForConfiguration(cfg);
		OpaqueTokenReactiveAuthenticationManager manager = new OpaqueTokenReactiveAuthenticationManager(introspector);
		manager.setAuthenticationConverter(
				new GReactiveOpaqueTokenAuthenticationConverter(oauth2TokenUserLoader, provisioner, cfg));
		return manager;
	}

	private ReactiveAuthenticationManager multiJwt(List<Oauth2RuntimeConfiguration> configs) {
		List<ReactiveAuthenticationManager> managers = configs.stream().map(this::singleJwt).toList();
		return authentication -> Flux.fromIterable(managers)
				.concatMap(m -> m.authenticate(authentication).onErrorResume(ex -> {
					LOGGER.debug("Reactive JWT not accepted by a configured provider: {}", ex.getMessage());
					return Mono.empty();
				})).next()
				.switchIfEmpty(Mono.error(new BadCredentialsException("JWT not recognized by any configured provider")));
	}

	private ReactiveAuthenticationManager multiOpaque(List<Oauth2RuntimeConfiguration> configs) {
		List<ReactiveAuthenticationManager> managers = configs.stream().map(this::singleOpaque).toList();
		return authentication -> Flux.fromIterable(managers)
				.concatMap(m -> m.authenticate(authentication).onErrorResume(ex -> {
					LOGGER.debug("Reactive opaque token not accepted by a configured provider: {}", ex.getMessage());
					return Mono.empty();
				})).next().switchIfEmpty(
						Mono.error(new BadCredentialsException("Opaque Token not recognized by any configured provider")));
	}

	private ReactiveAuthenticationManager localJwtManager(ServerWebExchange exchange) {
		return authentication -> Mono.fromCallable(() -> {
			if (authentication instanceof BearerTokenAuthenticationToken auth) {
				String token = auth.getToken();
				if (!tokenProvider.validateToken(token))
					throw new BadCredentialsException("invalid local jwt value");
				String userId = tokenProvider.getUserIdFromToken(token);
				notifyObservers(token, exchange);
				UserDetails userDetails = customUserDetailsService.loadUserByUsername(userId);
				return (Authentication) new UsernamePasswordAuthenticationToken(userDetails, null,
						userDetails.getAuthorities());
			}
			return authentication;
		}).subscribeOn(Schedulers.boundedElastic());
	}

	/**
	 * The caller's address, behind a reverse proxy the first forwarded one; {@code null}
	 * when the observers are not told it.
	 */
	private String clientIp(ServerWebExchange exchange) {
		if (exchange == null || exchange.getRequest() == null || !tellsOrigin(exchange)) {
			return null;
		}
		String forwarded = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
		if (forwarded != null && !forwarded.isBlank()) {
			return forwarded.split(",")[0].trim();
		}
		return exchange.getRequest().getRemoteAddress() != null
				? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
				: null;
	}

	/** The caller's user agent; {@code null} when the observers are not told it. */
	private String userAgent(ServerWebExchange exchange) {
		return exchange != null && exchange.getRequest() != null && tellsOrigin(exchange)
				? exchange.getRequest().getHeaders().getFirst("User-Agent")
				: null;
	}

	/** Whether the observers are told the request's address and user agent. */
	private boolean tellsOrigin(ServerWebExchange exchange) {
		return GatewayRequestOrigins.tellsOrigin(gatewayOriginsOnly,
				exchange.getRequest().getHeaders().getFirst(GatewayRequestOrigins.FORWARDED_FOR));
	}

	/** The sessions store learns of the token and where the request came from. */
	private void notifyObservers(String token, ServerWebExchange exchange) {
		if (tokenObservers.isEmpty()) {
			return;
		}
		Claims claims = tokenProvider.parseClaims(token);
		if (claims == null || claims.getId() == null) {
			return;
		}
		String ip = clientIp(exchange);
		String userAgent = userAgent(exchange);
		Map<String, Object> readOnly = Collections.unmodifiableMap(claims);
		for (IGAuthenticatedTokenObserver observer : tokenObservers) {
			try {
				observer.onAuthenticated(claims.getId(), readOnly, ip, userAgent);
			} catch (RuntimeException e) {
				LOGGER.warn("Token observer failed (ignored): {}", e.getMessage());
			}
		}
	}

	/***
	 * Check if a token is an actual JWT without checking the crypto part.
	 */
	public boolean isJwtFormatStrict(String token) {
		if (token == null || token.chars().filter(ch -> ch == '.').count() != 2) {
			return false;
		}
		try {
			String[] parts = token.split("\\.");
			String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]));
			String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));
			OBJECT_MAPPER.readTree(headerJson);
			OBJECT_MAPPER.readTree(payloadJson);
			return true;
		} catch (Throwable e) {
			return false;
		}
	}
}
