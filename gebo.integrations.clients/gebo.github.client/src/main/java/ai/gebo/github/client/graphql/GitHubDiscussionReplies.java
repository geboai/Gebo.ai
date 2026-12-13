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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The replies to a discussion comment as GraphQL gives them: a page of nodes
 * and whether more follow.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubDiscussionReplies(List<GitHubDiscussionComment> nodes, PageInfo pageInfo) {
	public GitHubDiscussionReplies {
		nodes = nodes == null ? List.of() : List.copyOf(nodes);
	}

	/** Whether more replies follow, and the cursor to ask for them. */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record PageInfo(Boolean hasNextPage, String endCursor) {
	}

	public boolean hasNextPage() {
		return pageInfo != null && Boolean.TRUE.equals(pageInfo.hasNextPage());
	}

	public String endCursor() {
		return pageInfo == null ? null : pageInfo.endCursor();
	}

	/** All the replies, nothing more to read. */
	public static GitHubDiscussionReplies complete(List<GitHubDiscussionComment> all) {
		return new GitHubDiscussionReplies(all, new PageInfo(false, null));
	}
}
