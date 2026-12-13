/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler;

/**
 * The token a GitHub system's calls are made with, and whether it is the
 * installation access token of a GitHub App rather than a user's token. An
 * installation token reads no "authenticated user": its owners and
 * repositories are those the installation reaches
 * (GET /installation/repositories), and the connection test reads them too.
 *
 * @param token        the token, sent as "Authorization: Bearer &lt;token&gt;"
 *                     and as the password of the git transport
 * @param installation whether it is a GitHub App installation token
 */
public record GitHubAccessToken(String token, boolean installation) {
	/** A user's token: a personal access token, classic or fine-grained. */
	public static GitHubAccessToken user(String token) {
		return new GitHubAccessToken(token, false);
	}

	/** The installation access token of a GitHub App. */
	public static GitHubAccessToken installation(String token) {
		return new GitHubAccessToken(token, true);
	}

	@Override
	public String toString() {
		// never the token itself
		return "GitHubAccessToken[installation=" + installation + "]";
	}
}
