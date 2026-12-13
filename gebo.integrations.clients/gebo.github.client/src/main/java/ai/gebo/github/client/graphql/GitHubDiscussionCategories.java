/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.github.client.graphql;

import java.util.List;

/**
 * The node id of a repository, whether its Discussions are enabled, and its
 * discussion categories: what opening a discussion in it needs.
 */
public record GitHubDiscussionCategories(String repositoryId, boolean discussionsEnabled,
		List<GitHubDiscussionCategory> categories) {
	public GitHubDiscussionCategories {
		categories = categories == null ? List.of() : List.copyOf(categories);
	}
}
