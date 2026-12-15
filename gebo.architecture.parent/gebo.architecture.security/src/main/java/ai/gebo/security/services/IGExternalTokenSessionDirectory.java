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
 * Tells which session a token not minted here belongs to.
 *
 * <p>
 * A token of an identity provider is listed in the sessions store under its own
 * hash, one session per token. The tokens this deployment handed to a browser
 * after a single sign-on login are different: they are renewed, and all the
 * tokens of one login are one session. This is asked for every external token
 * that authenticates, so an implementation answers from memory once it knows.
 * </p>
 */
public interface IGExternalTokenSessionDirectory {

	/**
	 * @param tokenId the hash of the token, as
	 *                {@code LocalJwtTokenProvider.tokenHash} gives it
	 * @return the id of the session the token was handed out for, or null when it
	 *         was not handed out here (the token is then a session of its own)
	 */
	String sessionIdOfToken(String tokenId);

	/**
	 * A session was ended here, by a logout or a revocation: if it is one a login
	 * handed tokens out for, what the login obtained from its provider is given up.
	 *
	 * @param sessionId the id of the session
	 */
	default void sessionEnded(String sessionId) {
	}
}
