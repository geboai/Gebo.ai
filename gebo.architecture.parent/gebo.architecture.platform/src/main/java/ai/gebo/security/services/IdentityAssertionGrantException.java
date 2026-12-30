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
 * An access token for another authorization server could not be obtained in the
 * name of a person from their single sign-on session (the identity assertion
 * authorization grant). It tells where the flow stopped and why, with the code
 * the server answered when one did, so that who asked can say what to do.
 */
public class IdentityAssertionGrantException extends Exception {
	private static final long serialVersionUID = 1L;

	/** Where the flow stopped. */
	public enum Step {
		/** Finding the single sign-on session and its ID token. */
		SESSION,
		/** Request 1: the grant, asked of the identity provider. */
		GRANT,
		/** Request 2: the access token, asked of the other authorization server. */
		REDEMPTION,
		/** The token of the application itself, asked with the credentials of its client and no person. */
		APPLICATION
	}

	/** Why it stopped. */
	public enum Reason {
		/** The request presents no token of a single sign-on login: a local login, an API key, nobody connected. */
		NOT_A_SINGLE_SIGN_ON_SESSION,
		/** The person logged in through another login configuration than the one asked. */
		OTHER_LOGIN_CONFIGURATION,
		/** The person has no open single sign-on session on the login configuration. */
		NO_OPEN_SESSION,
		/** The session holds no valid ID token and the provider gave no new one. */
		NO_ID_TOKEN,
		/** Something of the configuration is missing or cannot be used. */
		CONFIGURATION,
		/** The server did not answer. */
		UNREACHABLE,
		/** The server answered an OAuth error: {@link #getCode()} and {@link #getDescription()}. */
		REFUSED,
		/** The server answered something that is not what the flow expects. */
		UNEXPECTED_ANSWER
	}

	private final Step step;
	private final Reason reason;
	private final String code;
	private final String description;

	public IdentityAssertionGrantException(Step step, Reason reason, String message) {
		this(step, reason, null, null, message, null);
	}

	public IdentityAssertionGrantException(Step step, Reason reason, String code, String description, String message,
			Throwable cause) {
		super(message, cause);
		this.step = step;
		this.reason = reason;
		this.code = code;
		this.description = description;
	}

	public Step getStep() {
		return step;
	}

	public Reason getReason() {
		return reason;
	}

	/** The OAuth error code the server answered, when {@link Reason#REFUSED}. */
	public String getCode() {
		return code;
	}

	/** The description the server gave with its error code, when it gave one. */
	public String getDescription() {
		return description;
	}

	/** Whether the server refused with the given OAuth error code. */
	public boolean refusedWith(String errorCode) {
		return reason == Reason.REFUSED && errorCode != null && errorCode.equals(code);
	}
}
