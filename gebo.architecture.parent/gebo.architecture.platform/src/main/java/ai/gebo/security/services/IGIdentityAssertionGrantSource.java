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
 * Asks the identity provider of a single sign-on login for an identity assertion
 * authorization grant (an <i>ID-JAG</i>): a short-lived assertion, addressed to
 * another authorization server, that says who the person is. It is request 1 of
 * the flow (a token exchange of the person's ID token), made with the client of
 * the login. It is done where the session of the login is kept.
 */
public interface IGIdentityAssertionGrantSource {

	/**
	 * What is asked.
	 *
	 * @param loginRegistrationId the login configuration whose provider is asked
	 * @param audience            the issuer of the authorization server the grant is
	 *                            for
	 * @param resource            the resource the access token will be for, may be
	 *                            null
	 * @param scope               the scopes asked, space separated, may be null
	 */
	record GrantRequest(String loginRegistrationId, String audience, String resource, String scope) {
	}

	/**
	 * A grant.
	 *
	 * @param assertion the grant itself, to present once
	 * @param sessionId the single sign-on session it was asked from
	 * @param username  the Gebo.ai user of that session
	 * @param expiresAt when the grant expires, null when it does not say
	 */
	record Grant(String assertion, String sessionId, String username, Instant expiresAt) {
		@Override
		public String toString() {
			// never the value: this ends up in logs
			return "Grant[assertion=" + (assertion != null) + ", sessionId=" + sessionId + ", username=" + username
					+ ", expiresAt=" + expiresAt + "]";
		}
	}

	/**
	 * The grant for the person whose request presented the token.
	 *
	 * @param presentedToken the provider's token the request presented
	 */
	Grant grantForPresentedToken(String presentedToken, GrantRequest request) throws IdentityAssertionGrantException;

	/**
	 * The grant for a person who is not presenting a token now, from their latest
	 * open single sign-on session on the login configuration.
	 */
	Grant grantForOwner(String username, GrantRequest request) throws IdentityAssertionGrantException;
}
