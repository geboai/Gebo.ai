/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl.authmanagers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.impl.GMicrosoftAccountsIdTokenValidator;

/**
 * Thread-safe cache of {@link JwtDecoder} instances keyed by OIDC issuer URI.
 *
 * <p>
 * Building a decoder via {@link JwtDecoders#fromIssuerLocation(String)} performs
 * blocking network IO (OIDC discovery on {@code /.well-known/openid-configuration}
 * plus the JWKS download). The per-request authentication managers used to build a
 * fresh decoder on every call, discarding the decoder's internal JWKS cache each
 * time and turning every bearer-token request into one or more round-trips to the
 * identity provider.
 * </p>
 *
 * <p>
 * Caching one decoder per issuer reuses that internal key cache. The
 * {@code NimbusJwtDecoder} returned by {@code fromIssuerLocation} refreshes the
 * JWKS on key rotation by itself, so a cached instance stays valid for the
 * lifetime of the application; the discovery/JWKS fetch becomes a one-time cost
 * per issuer instead of a per-request cost.
 * </p>
 *
 * <p>
 * A failed build is not cached (the exception propagates and the next request
 * retries), so a transiently unreachable issuer can recover without a restart.
 * </p>
 */
public final class JwtDecoderCache {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtDecoderCache.class);

	// Keyed by issuer plus the accepted-audience set, not issuer alone: two
	// registrations can share an issuer yet accept different audiences, and each
	// needs its own validator baked in. The key is built so audience order does not
	// matter and the case of nothing to accept is distinct (see
	// configurationCacheKey). One decoder per (issuer, audience-set) still keeps
	// discovery/JWKS a one-time cost per distinct configuration rather than a
	// per-request one.
	private final ConcurrentHashMap<String, JwtDecoder> decodersByKey = new ConcurrentHashMap<>();

	/**
	 * Returns a cached {@link JwtDecoder} for the tokens of a configuration, checked
	 * as its provider signs them.
	 *
	 * <p>
	 * For every provider but one that is its single issuer: signature, issuer and
	 * expiry, as {@link JwtDecoders#fromIssuerLocation(String)} checks them. The
	 * Microsoft accounts configuration has no single issuer: its people belong to several tenants, each
	 * signing under an issuer of its own. Its decoder verifies the signature against
	 * the keys of its library entry, which every tenant signs with, and checks the
	 * tenant instead of an issuer ({@link GeboMicrosoftAccountsTenantValidator}).
	 * </p>
	 *
	 * <p>
	 * The admitted tenants are part of what the decoder is cached by, as the
	 * accepted audiences are, so an edit of either applies from the next request.
	 * </p>
	 *
	 * <p>
	 * The audience is always checked: against the audiences the configuration lists
	 * and, when it lists none, against its own client id
	 * ({@link GeboOauth2AudienceValidator#acceptedBy}). A configuration that lists
	 * none and whose client is not known accepts no token.
	 * </p>
	 *
	 * @param configuration a configuration as the store hands it out, its endpoints
	 *                      resolved and its client included
	 * @return a reusable decoder for it
	 */
	public JwtDecoder forConfiguration(Oauth2RuntimeConfiguration configuration) {
		Oauth2ProviderConfig provider = configuration.getProviderConfig();
		List<String> audiences = GeboOauth2AudienceValidator.acceptedBy(configuration);
		if (configuration.getProvider() == AuthProvider.microsoft && provider.getJwkSetUri() != null) {
			Set<String> tenants = GMicrosoftAccountsIdTokenValidator.admittedTenants(configuration);
			return decodersByKey.computeIfAbsent(
					microsoftAccountsCacheKey(provider.getJwkSetUri(), configuration.getRegistrationId(), tenants,
							audiences),
					k -> {
						logAcceptedAudiences(configuration, audiences);
						NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(provider.getJwkSetUri()).build();
						decoder.setJwtValidator(
								microsoftAccountsValidator(tenants, configuration.getRegistrationId(), audiences));
						return decoder;
					});
		}
		String issuerUri = provider.getIssuerUri();
		if (issuerUri == null) {
			throw new IllegalArgumentException("issuerUri must not be null");
		}
		return decodersByKey.computeIfAbsent(configurationCacheKey(issuerUri, audiences), k -> {
			logAcceptedAudiences(configuration, audiences);
			NimbusJwtDecoder decoder = (NimbusJwtDecoder) JwtDecoders.fromIssuerLocation(issuerUri);
			decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
					JwtValidators.createDefaultWithIssuer(issuerUri), audienceValidator(audiences)));
			return decoder;
		});
	}

	/**
	 * The audience check of a configuration's decoder, from what
	 * {@link GeboOauth2AudienceValidator#acceptedBy} answered for it: those values,
	 * or no token at all when there is none. Shared with
	 * {@link ReactiveJwtDecoderCache}.
	 */
	static OAuth2TokenValidator<Jwt> audienceValidator(Collection<String> acceptedAudiences) {
		return acceptedAudiences == null || acceptedAudiences.isEmpty()
				? GeboOauth2AudienceValidator.refusingEveryToken()
				: new GeboOauth2AudienceValidator(acceptedAudiences);
	}

	/**
	 * Says, when a decoder is built, which audiences its configuration accepts and
	 * where they come from. Shared with {@link ReactiveJwtDecoderCache}.
	 */
	static void logAcceptedAudiences(Oauth2RuntimeConfiguration configuration, Collection<String> acceptedAudiences) {
		if (acceptedAudiences == null || acceptedAudiences.isEmpty()) {
			LOGGER.warn("The oauth2 configuration {} lists no accepted audience and its client is not known: "
					+ "every bearer token presented for it is refused", configuration.getRegistrationId());
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			List<String> listed = configuration.getResourceServerAudiences();
			boolean ownClientId = listed == null || listed.stream().allMatch(a -> a == null || a.isBlank());
			LOGGER.debug("The oauth2 configuration {} accepts bearer tokens addressed to {} ({})",
					configuration.getRegistrationId(), acceptedAudiences,
					ownClientId ? "its own client id: it lists no audience" : "the audiences it lists");
		}
	}

	// Space-separated so issuer and audiences cannot collide across the boundary
	// (a space is illegal in an issuer URI); sorting the audiences makes the key
	// order-insensitive. A configuration with nothing to accept gets a key no list of
	// audiences gives (a control character), and so never the decoder of a
	// configuration that accepts something.
	static String configurationCacheKey(String issuerUri, Collection<String> acceptedAudiences) {
		if (acceptedAudiences == null || acceptedAudiences.isEmpty()) {
			return issuerUri + " \u0000";
		}
		return issuerUri + " " + String.join(",", new TreeSet<>(acceptedAudiences));
	}

	/**
	 * The checks a token of the Microsoft accounts configuration passes after its
	 * signature: Spring's defaults without an issuer, the tenant, and the accepted
	 * audiences (no token passes when there is none: see {@link #audienceValidator}).
	 * Shared with {@link ReactiveJwtDecoderCache}.
	 */
	static OAuth2TokenValidator<Jwt> microsoftAccountsValidator(Set<String> admittedTenants, String registrationId,
			Collection<String> acceptedAudiences) {
		List<OAuth2TokenValidator<Jwt>> validators = new ArrayList<>();
		validators.add(new GeboMicrosoftAccountsTenantValidator(admittedTenants, registrationId));
		validators.add(audienceValidator(acceptedAudiences));
		return JwtValidators.createDefaultWithValidators(validators);
	}

	// Its own prefix, with a space in it, so it can never be taken for an issuer's
	// key; tenants and audiences sorted, as in configurationCacheKey.
	static String microsoftAccountsCacheKey(String jwkSetUri, String registrationId, Set<String> admittedTenants,
			Collection<String> acceptedAudiences) {
		return "microsoft-accounts " + jwkSetUri + " " + registrationId + " "
				+ String.join(",", new TreeSet<>(admittedTenants)) + " "
				+ (acceptedAudiences == null ? "" : String.join(",", new TreeSet<>(acceptedAudiences)));
	}

}
