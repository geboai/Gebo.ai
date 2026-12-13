/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

/**
 * The local copy of a repository's sources could not be brought up to date
 * (clone or fetch refused, disk error).
 */
public class GitHubSourcesException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public GitHubSourcesException(String message, Throwable cause) {
		super(message, cause);
	}
}
