/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.model.oauth2;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

/**
 * A single sign-on session: the provider's tokens one login obtained, and every
 * token of the provider this deployment handed to the browser for it.
 *
 * <p>
 * The browser presents the provider's own token on every request. That token
 * changes each time it is renewed, so the session cannot be the token: it is this
 * record, and each token handed out is listed in it by its hash. The sessions
 * store finds the session of a presented token through that list, which is how a
 * revoked session refuses all of its tokens, the ones still unexpired after a
 * renewal included.
 * </p>
 *
 * <p>
 * One record per login, not per user: two devices of the same person are two
 * sessions, each with a refresh token of its own. The token values are kept
 * encrypted; the hashes are not secrets.
 * </p>
 */
@Data
@Document
public class GOauth2TokenSession {

	/** Which of the provider's tokens the browser presents to the API. */
	public enum DeliveredToken {
		/** The access token: the API verifies it, and it is issued to this deployment's client. */
		ACCESS_TOKEN,
		/**
		 * The ID token: used where the provider's access token cannot be verified by
		 * anyone but the provider (an opaque one, or one meant for the provider's own
		 * API).
		 */
		ID_TOKEN
	}

	/** A token handed out for the session. */
	@Data
	public static class HandedOutToken {
		/** The hash of the token: never the token. */
		private String tokenId = null;
		/** When the token expires; null when the provider did not say. */
		private Date expiresAt = null;

		public HandedOutToken() {
		}

		public HandedOutToken(String tokenId, Date expiresAt) {
			this.tokenId = tokenId;
			this.expiresAt = expiresAt;
		}
	}

	/** The session id: the one the sessions store lists the session under. */
	@Id
	private String id = null;
	/** The login configuration the session went through. */
	private String registrationId = null;
	/** The person as the provider names them, as the login knew them. */
	private String principalName = null;
	/** The Gebo.ai user the login was resolved to. */
	private String username = null;
	private DeliveredToken deliveredToken = null;
	/**
	 * Every token handed out for this session that has not expired yet, the current
	 * one included. A renewed token is left to expire, so more than one can be valid
	 * at a time.
	 */
	private List<HandedOutToken> tokens = new ArrayList<>();
	/** The hash of the token handed out last. */
	private String currentTokenId = null;
	private Date currentTokenIssuedAt = null;
	private Date currentTokenExpiresAt = null;
	/**
	 * The token handed out last, encrypted: given again to a request that asks to
	 * renew with a token of this session that was already renewed (two tabs sharing
	 * a session, two instances renewing at once).
	 */
	private String currentToken = null;
	/** The provider's refresh token, encrypted; null when the provider gave none. */
	private String refreshToken = null;
	/**
	 * The provider's ID token of the login, encrypted, kept when the browser
	 * presents the access token: it is what an identity assertion grant towards
	 * another authorization server is asked with. Replaced by each renewal whose
	 * answer carries one. Null when the browser presents the ID token, which is then
	 * {@link #currentToken}, and when the provider gave none.
	 */
	private String idToken = null;
	/** When {@link #idToken} expires; null when it does not say. */
	private Date idTokenExpiresAt = null;
	private Date dateCreated = null;
	private Date lastRenewed = null;
	/**
	 * When the session was ended here, by a logout or a revocation: from then on it
	 * holds no token, only the list that tells its tokens belong to it, so that each
	 * of them is refused until it expires.
	 */
	private Date closed = null;
}
