/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services;

import java.time.Instant;

/**
 * Asks an identity provider for new tokens with a refresh token (the
 * {@code refresh_token} grant of the configuration's token endpoint).
 */
public interface IGOauth2TokenRefresher {

	/**
	 * What the provider answered.
	 *
	 * @param accessToken          the new access token
	 * @param accessTokenIssuedAt  when it was issued
	 * @param accessTokenExpiresAt when it expires, null if the provider did not say
	 * @param idToken              the new ID token, null when the provider sent none
	 * @param refreshToken         the refresh token to use from now on, null when
	 *                             the provider keeps the one it was asked with
	 */
	record RefreshedTokens(String accessToken, Instant accessTokenIssuedAt, Instant accessTokenExpiresAt,
			String idToken, String refreshToken) {
		@Override
		public String toString() {
			// never the values: this ends up in logs
			return "RefreshedTokens[accessToken=" + (accessToken != null) + ", idToken=" + (idToken != null)
					+ ", refreshToken=" + (refreshToken != null) + ", accessTokenExpiresAt=" + accessTokenExpiresAt
					+ "]";
		}
	}

	/**
	 * @param registrationId the login configuration whose client asks
	 * @param refreshToken   the refresh token of the session
	 * @return the provider's answer
	 * @throws RuntimeException when the provider refuses (the refresh token expired
	 *                          or was revoked, the person's account is disabled) or
	 *                          cannot be reached, or the configuration is gone
	 */
	RefreshedTokens refresh(String registrationId, String refreshToken);
}
