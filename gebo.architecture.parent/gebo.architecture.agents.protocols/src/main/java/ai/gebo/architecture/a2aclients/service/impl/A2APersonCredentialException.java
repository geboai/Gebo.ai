/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.a2aclients.service.impl;

import ai.gebo.security.services.IdentityAssertionGrantException;

/**
 * No access token could be obtained in the name of the person for a remote A2A
 * agent reached with their single sign-on: the call to the agent is not made. Its
 * message says, in words for the person, why and what to do;
 * {@link #getGrantFailure()} says where the flow stopped.
 * <p>
 * The failure of the flow is kept beside the exception and is not its cause: a
 * network of agents tells the person the message of the deepest cause of an agent
 * that failed, and that message has to be the one written for them.
 */
public class A2APersonCredentialException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	private final transient IdentityAssertionGrantException grantFailure;

	public A2APersonCredentialException(String message, IdentityAssertionGrantException grantFailure) {
		super(message);
		this.grantFailure = grantFailure;
	}

	public IdentityAssertionGrantException getGrantFailure() {
		return grantFailure;
	}
}
