/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services;

/**
 * Revokes, at the provider of a login configuration, a refresh token that
 * provider issued (RFC 7009). It is what makes a logout here the end of what the
 * login obtained there: without it the refresh token forgotten here would still
 * be good at the provider until it expires.
 */
public interface IGOauth2TokenRevoker {

	/** What became of a revocation. */
	enum Outcome {
		/** The provider answered that the token is no longer good. */
		REVOKED,
		/** The provider configuration names no revocation endpoint: nothing was asked. */
		NO_ENDPOINT,
		/** The provider could not be asked, or refused. */
		FAILED
	}

	/**
	 * @param registrationId the login configuration the token was issued for
	 * @param refreshToken   the refresh token to revoke
	 * @return what became of it; never throws
	 */
	Outcome revokeRefreshToken(String registrationId, String refreshToken);
}
