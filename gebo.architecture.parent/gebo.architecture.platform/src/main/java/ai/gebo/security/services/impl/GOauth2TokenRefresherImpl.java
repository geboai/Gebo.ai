/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2RefreshTokenGrantRequest;
import org.springframework.security.oauth2.client.endpoint.RestClientRefreshTokenTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.stereotype.Service;

import ai.gebo.security.services.IGOauth2TokenRefresher;

/**
 * The refresh token grant, sent to the token endpoint of the login configuration
 * with the client the login itself uses: same endpoint, same client
 * authentication method, same credentials.
 */
@Service
public class GOauth2TokenRefresherImpl implements IGOauth2TokenRefresher {
	private static final Logger LOGGER = LoggerFactory.getLogger(GOauth2TokenRefresherImpl.class);

	// Asked for when a session is renewed, not when this is built: the repository is
	// a bean of the security configuration, which is itself built on the services
	// that lead here.
	private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;
	private final OAuth2AccessTokenResponseClient<OAuth2RefreshTokenGrantRequest> tokenEndpoint;

	public GOauth2TokenRefresherImpl(ObjectProvider<ClientRegistrationRepository> clientRegistrations) {
		this.clientRegistrations = clientRegistrations;
		this.tokenEndpoint = new RestClientRefreshTokenTokenResponseClient();
	}

	@Override
	public RefreshedTokens refresh(String registrationId, String refreshToken) {
		ClientRegistrationRepository repository = clientRegistrations.getIfAvailable();
		ClientRegistration registration = repository != null ? repository.findByRegistrationId(registrationId)
				: null;
		if (registration == null) {
			throw new IllegalStateException("No oauth2 client registration " + registrationId);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Asking the token endpoint of the oauth2 configuration {} for new tokens (refresh token grant)",
					registrationId);
		}
		Instant now = Instant.now();
		// The grant sends the refresh token only. The request object still wants the
		// access token being replaced, which this deployment does not keep when the
		// browser presents the ID token: it is given a placeholder, never sent.
		OAuth2AccessToken replaced = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "replaced", null,
				null);
		OAuth2AccessTokenResponse response = tokenEndpoint.getTokenResponse(new OAuth2RefreshTokenGrantRequest(
				registration, replaced, new OAuth2RefreshToken(refreshToken, null)));
		OAuth2AccessToken accessToken = response.getAccessToken();
		Object idToken = response.getAdditionalParameters().get(OidcParameterNames.ID_TOKEN);
		RefreshedTokens refreshed = new RefreshedTokens(accessToken.getTokenValue(),
				accessToken.getIssuedAt() != null ? accessToken.getIssuedAt() : now, accessToken.getExpiresAt(),
				idToken != null ? idToken.toString() : null,
				response.getRefreshToken() != null ? response.getRefreshToken().getTokenValue() : null);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The token endpoint of the oauth2 configuration {} answered {}", registrationId, refreshed);
		}
		return refreshed;
	}
}
