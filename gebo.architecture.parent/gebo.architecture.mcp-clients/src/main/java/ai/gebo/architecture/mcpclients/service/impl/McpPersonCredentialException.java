/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.mcpclients.service.impl;

import ai.gebo.security.services.IdentityAssertionGrantException;

/**
 * No access token could be obtained in the name of the person for a server reached
 * with their single sign-on: the operation on the server is not made. The cause
 * says where the flow stopped and why.
 */
public class McpPersonCredentialException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public McpPersonCredentialException(IdentityAssertionGrantException cause) {
		super(cause.getMessage(), cause);
	}

	public IdentityAssertionGrantException getGrantFailure() {
		return (IdentityAssertionGrantException) getCause();
	}
}
