/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl.authmanagers;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.impl.GMicrosoftAccountsIdTokenValidator;

/**
 * Reactive counterpart of {@link JwtDecoderCache}: a thread-safe cache of
 * {@link ReactiveJwtDecoder} instances keyed by OIDC issuer plus accepted-audience
 * set, so reactive bearer-token requests reuse one decoder (and its JWKS cache)
 * per distinct configuration instead of rebuilding it per request, and enforce the
 * same audience check as the servlet path.
 */
public final class ReactiveJwtDecoderCache {

	private final ConcurrentHashMap<String, ReactiveJwtDecoder> decodersByKey = new ConcurrentHashMap<>();

	/**
	 * Returns a cached decoder for the tokens of a configuration, checked as its
	 * provider signs them: see {@link JwtDecoderCache#forConfiguration}, which this
	 * mirrors, Microsoft accounts configuration included.
	 *
	 * @param configuration a configuration as the store hands it out, its endpoints
	 *                      resolved and its client included
	 */
	public ReactiveJwtDecoder forConfiguration(Oauth2RuntimeConfiguration configuration) {
		Oauth2ProviderConfig provider = configuration.getProviderConfig();
		// always checked: the audiences listed, else the configuration's own client id
		List<String> audiences = GeboOauth2AudienceValidator.acceptedBy(configuration);
		if (configuration.getProvider() == AuthProvider.microsoft && provider.getJwkSetUri() != null) {
			Set<String> tenants = GMicrosoftAccountsIdTokenValidator.admittedTenants(configuration);
			return decodersByKey.computeIfAbsent(JwtDecoderCache.microsoftAccountsCacheKey(provider.getJwkSetUri(),
					configuration.getRegistrationId(), tenants, audiences), k -> {
						JwtDecoderCache.logAcceptedAudiences(configuration, audiences);
						NimbusReactiveJwtDecoder decoder = NimbusReactiveJwtDecoder
								.withJwkSetUri(provider.getJwkSetUri()).build();
						decoder.setJwtValidator(JwtDecoderCache.microsoftAccountsValidator(tenants,
								configuration.getRegistrationId(), audiences));
						return decoder;
					});
		}
		String issuerUri = provider.getIssuerUri();
		if (issuerUri == null) {
			throw new IllegalArgumentException("issuerUri must not be null");
		}
		return decodersByKey.computeIfAbsent(JwtDecoderCache.configurationCacheKey(issuerUri, audiences), k -> {
			JwtDecoderCache.logAcceptedAudiences(configuration, audiences);
			NimbusReactiveJwtDecoder decoder = (NimbusReactiveJwtDecoder) ReactiveJwtDecoders
					.fromIssuerLocation(issuerUri);
			decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
					JwtValidators.createDefaultWithIssuer(issuerUri), JwtDecoderCache.audienceValidator(audiences)));
			return decoder;
		});
	}

}
