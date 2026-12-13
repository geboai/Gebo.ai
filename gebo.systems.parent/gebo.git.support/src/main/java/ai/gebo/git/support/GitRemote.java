/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.git.support;

import org.eclipse.jgit.transport.CredentialsProvider;

/**
 * A remote git repository to keep a local copy of: its URI, the branch (null:
 * the remote's default branch) and the credentials (null: none, a public
 * repository).
 */
public record GitRemote(String uri, String branch, CredentialsProvider credentials) {
	@Override
	public String toString() {
		// never the credentials
		return "{uri=" + uri + ", branch=" + branch + ", credentials=" + (credentials != null) + "}";
	}
}
