/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.util.Date;

/**
 * What the tree needs of a repository, whichever listing it came from (the
 * account's, an organization's, a user's, or the repository itself).
 * {@code hasPullRequests} is null on servers that do not tell.
 */
public record GitHubRepositoryInfo(String name, String htmlUrl, String cloneUrl, String defaultBranch,
		Boolean hasIssues, Boolean hasPullRequests, Boolean hasDiscussions, Integer size, Date updatedAt,
		Date pushedAt, Boolean archived) {
}
