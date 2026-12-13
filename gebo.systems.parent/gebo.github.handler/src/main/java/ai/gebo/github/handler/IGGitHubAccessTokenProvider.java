/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler;

import ai.gebo.crypting.services.GeboCryptSecretException;

/**
 * The token a GitHub system's calls are made with, read from its stored
 * secret: sent as "Authorization: Bearer &lt;token&gt;" to the REST and GraphQL
 * APIs and as the password of the git transport. The default reads a personal
 * access token (a TOKEN secret); another bean of this type replaces it, for
 * other ways a token is obtained.
 */
public interface IGGitHubAccessTokenProvider {
	/**
	 * The token of the system.
	 *
	 * @throws IllegalArgumentException when the system has no credentials, or
	 *                                  credentials of a kind this provider does
	 *                                  not take
	 */
	String accessToken(GGitHubSystem system) throws GeboCryptSecretException;
}
