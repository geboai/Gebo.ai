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
 * A single sign-on login ended with no token of the provider this deployment can
 * verify: neither its access token nor its ID token is accepted by the API for
 * the user who logged in. The login is refused: no other token is handed out in
 * their place.
 */
public class Oauth2TokenNotDeliverableException extends Exception {
	private static final long serialVersionUID = 1L;

	public Oauth2TokenNotDeliverableException(String message) {
		super(message);
	}
}
