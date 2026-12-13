/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.model;

/**
 * An address typed in a GitHub system form, to be understood and checked
 * before the system is saved: without credentials, with public access, with a
 * token typed in the form (not stored yet) or with a stored identity.
 */
public class GitHubAddressCheckRequest {
	/** The web or API address of a user, organization or repository, as pasted. */
	public String address = null;
	/** The system reads without credentials. */
	public Boolean publicAccess = null;
	/** A personal access token typed in the form, checked and never stored here. */
	public String token = null;
	/** The code of a stored identity (secret) to check with, instead of a typed token. */
	public String secretCode = null;
	/** The code of the system being edited, not counted as a duplicate of itself. */
	public String systemCode = null;
}
