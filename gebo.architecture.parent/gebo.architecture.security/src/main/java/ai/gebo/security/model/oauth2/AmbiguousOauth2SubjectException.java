/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.model.oauth2;

/**
 * Several users of one OAuth2 login configuration carry the same permanent id, so
 * a sign-in under that id cannot tell which of them it is.
 *
 * <p>
 * A type of its own, not a bare {@link IllegalStateException}: the sign-in refuses
 * such an identity with that reason, and must not take for it any other failure of
 * the lookup - a user store that does not answer raises an
 * {@code IllegalStateException} too, and is an outage, not a refusal.
 * </p>
 */
public class AmbiguousOauth2SubjectException extends IllegalStateException {

	private static final long serialVersionUID = 1L;

	public AmbiguousOauth2SubjectException(String message) {
		super(message);
	}
}
