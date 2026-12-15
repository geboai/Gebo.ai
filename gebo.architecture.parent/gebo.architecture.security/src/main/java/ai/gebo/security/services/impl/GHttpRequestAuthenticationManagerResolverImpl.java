package ai.gebo.security.services.impl;

import ai.gebo.security.services.GatewayRequestOrigins;
import ai.gebo.security.services.IGAuthenticatedTokenObserver;

import org.springframework.beans.factory.ObjectProvider;

import java.util.Base64;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGHttpRequestAuthenticationManagerResolver;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.authmanagers.GOauth2ResourceServerUserProvisioner;
import ai.gebo.security.services.impl.authmanagers.IssuerConfigCache;
import ai.gebo.security.services.impl.authmanagers.JwtDecoderCache;
import ai.gebo.security.services.impl.authmanagers.Oauth2TokenUserLoader;
import ai.gebo.security.services.impl.authmanagers.OpaqueTokenIntrospectorCache;
import ai.gebo.security.services.impl.authmanagers.LocalJwtAuthenticationManager;
import ai.gebo.security.services.impl.authmanagers.SessionAwareAuthenticationManager;
import ai.gebo.security.services.impl.authmanagers.MultiOauth2ConfigJwtAuthenticationManager;
import ai.gebo.security.services.impl.authmanagers.MultiOauth2ConfigOpaqueTokenAuthenticationManager;
import ai.gebo.security.services.impl.authmanagers.SingleOauth2ConfigJwtAuthenticationManager;
import ai.gebo.security.services.impl.authmanagers.SingleOauth2ConfigOpaqueTokenAuthenticationManager;
import jakarta.servlet.http.HttpServletRequest;

/***
 * AuthenticationManagerResolver to solve local generated jwt or opaque/jwt
 * Oauth2 providers dynamic configurations
 */
public class GHttpRequestAuthenticationManagerResolverImpl implements IGHttpRequestAuthenticationManagerResolver {
	static private final Logger LOGGER = LoggerFactory.getLogger(GHttpRequestAuthenticationManagerResolverImpl.class);

	/**
	 * The client is told only that its bearer token is invalid: the reason (which may say how
	 * authentication is configured here) goes to the server log, never into the response's
	 * WWW-Authenticate error_description.
	 */
	private static InvalidBearerTokenException invalidBearerToken(String reason) {
		LOGGER.debug("Bearer token refused: {}", reason);
		return new InvalidBearerTokenException("Invalid bearer token");
	}
	private final UserDetailsService userDetailsService;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager localLoginAuthenticationManager;
	private final IGOauth2RuntimeConfigurationDao oauth2RuntimeConfigurationDao;
	private final LocalJwtTokenProvider tokenProvider;
	private final UserDetailsService customUserDetailsService;
	private final GJwtAuthenticationConverter jwtAuthenticationConverter;
	private final GOpaqueTokenAuthenticationConverter tokenAuthenticationConverter;
	// Nullable: policy-gated resource-server user provisioning/sync collaborator, the
	// one place an unknown identity of a validated token becomes a user, for JWT and
	// opaque tokens alike (neither converter creates anybody).
	private final GOauth2ResourceServerUserProvisioner provisioner;
	// The sessions store, when present: told of every local token that authenticates
	private final List<IGAuthenticatedTokenObserver> tokenObservers;
	// In microservices: the observers are told a request's address and user agent only
	// when the gateway forwarded it (GatewayRequestOrigins)
	private final boolean gatewayOriginsOnly;
	// Shared per-issuer JwtDecoder cache. The resolver is a singleton, so this cache
	// lives for the application lifetime and is reused across all per-request managers.
	private final JwtDecoderCache jwtDecoderCache = new JwtDecoderCache();
	// Shared opaque token introspectors, one per configuration, for the same reason
	private final OpaqueTokenIntrospectorCache opaqueTokenIntrospectorCache = new OpaqueTokenIntrospectorCache();
	// Shared per-issuer -> Oauth2RuntimeConfiguration cache, used to pick a manager
	// when X-AuthType is AUTO (absent) - one cost per issuer, instead of scanning
	// every configured provider on every request.
	private final IssuerConfigCache issuerConfigCache;

	public GHttpRequestAuthenticationManagerResolverImpl(UserDetailsService userDetailsService,
			PasswordEncoder passwordEncoder, IGOauth2RuntimeConfigurationDao oauth2RuntimeConfigurationDao,
			LocalJwtTokenProvider tokenProvider, UserDetailsService customUserDetailsService,
			IGUsersAdminService usersAdminService, GOauth2ResourceServerUserProvisioner provisioner,
			ObjectProvider<IGAuthenticatedTokenObserver> tokenObservers, boolean gatewayOriginsOnly) {
		this.tokenObservers = tokenObservers != null ? tokenObservers.orderedStream().toList() : List.of();
		this.gatewayOriginsOnly = gatewayOriginsOnly;
		this.userDetailsService = userDetailsService;
		this.passwordEncoder = passwordEncoder;
		this.oauth2RuntimeConfigurationDao = oauth2RuntimeConfigurationDao;
		// every lookup reads the configuration again by id, so a deleted or edited
		// provider is seen from the next request
		this.issuerConfigCache = new IssuerConfigCache(oauth2RuntimeConfigurationDao::findByCode);
		this.tokenProvider = tokenProvider;
		this.customUserDetailsService = customUserDetailsService;
		this.provisioner = provisioner;
		// One rule for both converters: which Gebo.ai user a validated token is, by the
		// configuration that validated it (the managers hand it over with every call).
		Oauth2TokenUserLoader userLoader = new Oauth2TokenUserLoader(usersAdminService, customUserDetailsService);
		this.jwtAuthenticationConverter = new GJwtAuthenticationConverter(userLoader);
		this.tokenAuthenticationConverter = new GOpaqueTokenAuthenticationConverter(userLoader);
		final DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
		authProvider.setPasswordEncoder(passwordEncoder);

		this.localLoginAuthenticationManager = new AuthenticationManager() {

			@Override
			public Authentication authenticate(Authentication authentication) throws AuthenticationException {
				// Delegate authentication to the provider
				return authProvider.authenticate(authentication);
			}
		};
	}

	@Override
	public AuthenticationManager resolve(HttpServletRequest request) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin resolve(...)");
		}
		SecurityHeaderData header = SecurityHeaderUtil.getSecurityHeaderData(request);
		if (header.isEmpty())
			return null;
		AuthenticationManager manager = null;
		switch (header.getAuthType()) {
		case LOCAL_JWT: {
			manager = new LocalJwtAuthenticationManager(request, tokenProvider, customUserDetailsService, tokenObservers,
					tellsOrigin(request));
		}
			break;
		case OAUTH2: {
			if (header.getAuthProviderId() != null
					&& !header.getAuthProviderId().equals(SecurityHeaderUtil.DEFAULT_PROVIDER_ID)) {
				Oauth2RuntimeConfiguration oauth2Configuration = oauth2RuntimeConfigurationDao
						.findByCode(header.getAuthProviderId());
				if (isJwtFormatStrict(header.getToken())) {
					manager = new SingleOauth2ConfigJwtAuthenticationManager(header, oauth2Configuration,
							jwtAuthenticationConverter, jwtDecoderCache, provisioner);
				} else {
					manager = new SingleOauth2ConfigOpaqueTokenAuthenticationManager(header, oauth2Configuration,
							tokenAuthenticationConverter, provisioner, opaqueTokenIntrospectorCache);
				}
			} else {
				List<Oauth2RuntimeConfiguration> oauth2AuthenticationConfigs = oauth2RuntimeConfigurationDao
						.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
				if (oauth2AuthenticationConfigs.isEmpty())
					throw invalidBearerToken(
							"Oauth2 specified in request header but no AUTHENTICATION oauth2 configuration found");
				if (isJwtFormatStrict(header.getToken())) {
					manager = new MultiOauth2ConfigJwtAuthenticationManager(header, oauth2AuthenticationConfigs,
							jwtAuthenticationConverter, jwtDecoderCache, provisioner);
				} else {
					manager = new MultiOauth2ConfigOpaqueTokenAuthenticationManager(header, oauth2AuthenticationConfigs,
							tokenAuthenticationConverter, provisioner, opaqueTokenIntrospectorCache);
				}
			}
		}
			break;
		case AUTO: {
			manager = resolveAuto(request, header);
		}
			break;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End resolve(...) returning manager of class "
					+ (manager != null ? manager.getClass().getName() : "NULL"));
		}
		if (manager != null && !(manager instanceof LocalJwtAuthenticationManager)) {
			// a token of an external identity provider: listed and revocable by its hash
			boolean tellsOrigin = tellsOrigin(request);
			manager = new SessionAwareAuthenticationManager(manager, header.getToken(), tokenProvider,
					tokenObservers, tellsOrigin ? LocalJwtAuthenticationManager.clientIp(request) : null,
					tellsOrigin ? request.getHeader("User-Agent") : null, header.getAuthProviderId());
		}
		return manager;
	}

	/** Whether the observers are told the request's address and user agent. */
	private boolean tellsOrigin(HttpServletRequest request) {
		return GatewayRequestOrigins.tellsOrigin(gatewayOriginsOnly,
				request.getHeader(GatewayRequestOrigins.FORWARDED_FOR));
	}

	/**
	 * X-AuthType was absent: sniff the token itself instead of assuming LOCAL_JWT.
	 *
	 * <p>
	 * Safe by construction, not by care: this only ever picks <i>which</i> validator
	 * to try next, and every branch below still independently and fully verifies the
	 * token (the HMAC check in {@link LocalJwtAuthenticationManager}, or the JWT
	 * decoder's signature check against the <i>matched config's own</i> issuer JWKS -
	 * never a claim taken at face value). A forged claim in the unverified peek below
	 * can at worst route to the wrong validator, which then correctly rejects it.
	 * </p>
	 */
	private AuthenticationManager resolveAuto(HttpServletRequest request, SecurityHeaderData header) {
		String token = header.getToken();
		JsonNode payload = decodeUnverifiedPayload(token);
		if (payload == null) {
			// Not JWT-shaped at all: Gebo's own LOCAL_JWT is always a compact HMAC JWT, so
			// this can only be an opaque OAuth2 access token (or garbage, which the
			// introspection call below will then correctly reject).
			List<Oauth2RuntimeConfiguration> oauth2AuthenticationConfigs = oauth2RuntimeConfigurationDao
					.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
			if (oauth2AuthenticationConfigs.isEmpty()) {
				throw invalidBearerToken(
						"Bearer token is not a recognizable JWT and no AUTHENTICATION oauth2 configuration is "
								+ "configured to try it as an opaque token against");
			}
			return new MultiOauth2ConfigOpaqueTokenAuthenticationManager(header, oauth2AuthenticationConfigs,
					tokenAuthenticationConverter, provisioner, opaqueTokenIntrospectorCache);
		}
		// Gebo's own LOCAL_JWT self-identifies with these claims (see
		// SecurityHeaderUtil.createSelfsignedJwtSecurityHeader and LocalJwtTokenProvider) -
		// an external IdP's JWT will not carry them.
		if (payload.has("AUTH_TYPE") || payload.has("AUTH_PROVIDER")) {
			return new LocalJwtAuthenticationManager(request, tokenProvider, customUserDetailsService, tokenObservers,
					tellsOrigin(request));
		}
		String issuer = payload.has("iss") ? payload.get("iss").asText() : null;
		if (issuer != null) {
			Oauth2RuntimeConfiguration matched = issuerConfigCache.forIssuer(issuer,
					() -> IssuerConfigCache.answeringFor(oauth2RuntimeConfigurationDao
							.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION), issuer))
					.orElse(null);
			if (matched != null) {
				// Unambiguous: this issuer belongs to one configured provider (its own issuer,
				// or a tenant the Microsoft accounts configuration admits), so there is no
				// need for X-Authprovider-id at all to disambiguate.
				return new SingleOauth2ConfigJwtAuthenticationManager(header, matched, jwtAuthenticationConverter,
						jwtDecoderCache, provisioner);
			}
			List<Oauth2RuntimeConfiguration> oauth2AuthenticationConfigs = oauth2RuntimeConfigurationDao
					.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
			if (!oauth2AuthenticationConfigs.isEmpty()) {
				// An iss claim is present but doesn't match any known issuerUri exactly (e.g. a
				// trailing slash or path difference) - fall back to trying every configured
				// provider rather than giving up outright.
				return new MultiOauth2ConfigJwtAuthenticationManager(header, oauth2AuthenticationConfigs,
						jwtAuthenticationConverter, jwtDecoderCache, provisioner);
			}
		}
		// JWT-shaped but neither self-identifies as LOCAL_JWT nor carries a recognized
		// issuer: fall back to LOCAL_JWT, today's default - tokenProvider.validateToken()
		// will correctly reject it (fails closed) if it isn't really one.
		return new LocalJwtAuthenticationManager(request, tokenProvider, customUserDetailsService, tokenObservers,
				tellsOrigin(request));
	}

	private static ObjectMapper objectMapper = new ObjectMapper();

	/***
	 * Check if a token is an actual JWT without checking for the crypto part
	 *
	 * @param token
	 * @return
	 */
	public boolean isJwtFormatStrict(String token) {
		return decodeUnverifiedPayload(token) != null;
	}

	/**
	 * Decodes and JSON-parses a compact JWT's payload segment <b>without checking the
	 * signature</b> - i.e. this proves the token is JWT-<i>shaped</i>, never that it is
	 * authentic. Used only to decide which real, signature-verifying validator to try
	 * (see {@link #resolveAuto}); never to make an authentication or authorization
	 * decision by itself.
	 *
	 * @param token the raw bearer token
	 * @return the parsed payload, or {@code null} if the token is not a
	 *         three-segment, base64url/JSON-shaped compact JWT
	 */
	private JsonNode decodeUnverifiedPayload(String token) {
		if (token == null || token.chars().filter(ch -> ch == '.').count() != 2) {
			return null;
		}
		try {
			String[] parts = token.split("\\.");
			String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]));
			String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));

			// Validate JSON structure
			objectMapper.readTree(headerJson);
			return objectMapper.readTree(payloadJson);
		} catch (Throwable e) {
			return null;
		}
	}

	@Override
	public Authentication authenticateOauth2Token(Oauth2RuntimeConfiguration configuration, String token) {
		if (configuration == null || token == null) {
			throw invalidBearerToken("no oauth2 configuration or no token to authenticate");
		}
		// The managers of a request naming this configuration, without the user
		// provisioning (the user of a login exists already) and without the session
		// tracking (nothing was handed out yet).
		SecurityHeaderData header = new SecurityHeaderData(token, SecurityHeaderUtil.XAuthType.OAUTH2,
				configuration.getRegistrationId(), SecurityHeaderUtil.DEFAULT_TENANT, false);
		AuthenticationManager manager = isJwtFormatStrict(token)
				? new SingleOauth2ConfigJwtAuthenticationManager(header, configuration, jwtAuthenticationConverter,
						jwtDecoderCache, null)
				: new SingleOauth2ConfigOpaqueTokenAuthenticationManager(header, configuration,
						tokenAuthenticationConverter, null, opaqueTokenIntrospectorCache);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Authenticating a token of the oauth2 configuration {} with {}",
					configuration.getRegistrationId(), manager.getClass().getSimpleName());
		}
		return manager.authenticate(new BearerTokenAuthenticationToken(token));
	}

	@Override
	public Authentication authenticateByLocalJWT(
			UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken) {

		return localLoginAuthenticationManager.authenticate(usernamePasswordAuthenticationToken);
	}
}
