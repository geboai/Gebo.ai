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

import org.springframework.security.core.Authentication;

/**
 * Turns the identity of a person into a credential for a target that trusts the
 * same identity provider: an access token of the target's own authorization
 * server, obtained with an identity assertion authorization grant from the
 * person's single sign-on session. Who calls the target asks here and does not
 * talk to the provider itself.
 */
public interface IGIdentityAssertionCredentialService {

	/**
	 * The target of a credential.
	 *
	 * @param connection              what the credential is for, as its user names it
	 *                                (the code of a connection): tokens are kept per
	 *                                session and connection
	 * @param loginRegistrationId     the login configuration whose sessions may reach
	 *                                the target
	 * @param clientConfigurationCode the OAuth2 configuration of the client registered
	 *                                at the target's authorization server: its client
	 *                                secret is sent to the token address that
	 *                                configuration names, and to no other. It is the
	 *                                login configuration itself when the identity
	 *                                provider is the target's authorization server too
	 * @param authorizationServer     the issuer of the target's authorization server,
	 *                                which the grant is addressed to
	 * @param resource                the resource identifier of the target
	 * @param scope                   the scopes asked, space separated, may be null
	 */
	record Target(String connection, String loginRegistrationId, String clientConfigurationCode,
			String authorizationServer, String resource, String scope) {
	}

	/**
	 * A credential.
	 *
	 * @param accessToken the access token to present to the target
	 * @param expiresAt   when it expires, null when the server did not say
	 * @param scope       the scopes the server granted, null when it did not say
	 * @param sessionId   the single sign-on session it was obtained from; null for
	 *                    the credential of the application
	 * @param username    the Gebo.ai user it was obtained for; null for the
	 *                    credential of the application
	 * @param ownerSession whether it was obtained from the open session of a person
	 *                     who presented no token, for a call a person allowed
	 */
	record Credential(String accessToken, Instant expiresAt, String scope, String sessionId, String username,
			boolean ownerSession) {
		@Override
		public String toString() {
			// never the value: this ends up in logs
			return "Credential[accessToken=" + (accessToken != null) + ", expiresAt=" + expiresAt + ", scope=" + scope
					+ ", sessionId=" + sessionId + ", username=" + username + ", ownerSession=" + ownerSession + "]";
		}
	}

	/**
	 * The credential for the person whose request runs on this thread.
	 *
	 * @param fresh true to make the two requests now, whatever is kept: the check of
	 *              a connection shows what the servers answer at that moment
	 */
	Credential forCurrentRequest(Target target, boolean fresh) throws IdentityAssertionGrantException;

	/**
	 * The credential for the person of an authentication taken from their request:
	 * for who works on another thread than the request's. When the authentication
	 * presents no token at all and this thread is making a call a person allowed
	 * ({@link PersonAllowedCall}), the credential is the one of {@link #forOwner}.
	 */
	Credential forAuthentication(Authentication authentication, Target target, boolean fresh)
			throws IdentityAssertionGrantException;

	/**
	 * The credential for a person who is not presenting a token now, from their
	 * latest open single sign-on session on the login configuration of the target.
	 */
	Credential forOwner(String username, Target target) throws IdentityAssertionGrantException;

	/** The target refused the credential kept for the session: it is dropped, the next one is asked anew. */
	void forget(Target target, String sessionId);

	/**
	 * The credential of the application Gebo.ai itself for the target, with no
	 * person: an access token asked with the credentials of the client of the
	 * target (the client-credentials grant), at the token address the OAuth2
	 * configuration of that client names. For a work that no person asks and that
	 * serves everybody alike, as the reading of a server into a knowledge base:
	 * never for a call made in the name of a person, which
	 * {@link #forAuthentication} and {@link #forOwner} serve. What the application
	 * may reach is decided by the authorization server and by the target.
	 *
	 * @param fresh true to ask the token now, whatever is kept
	 */
	Credential forApplication(Target target, boolean fresh) throws IdentityAssertionGrantException;

	/** The target refused the credential kept for the application: it is dropped, the next one is asked anew. */
	void forgetApplication(Target target);
}
