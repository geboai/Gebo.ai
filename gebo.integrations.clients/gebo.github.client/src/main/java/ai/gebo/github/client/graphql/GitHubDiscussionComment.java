/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.github.client.graphql;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A comment of a discussion, or a reply to one: its node id and numeric id, its
 * Markdown body, its page, its dates, whether it is the chosen answer, who wrote
 * it and, for a comment, the replies to it (a reply has none).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubDiscussionComment(String id, Long databaseId, String body, String url, OffsetDateTime createdAt,
		OffsetDateTime updatedAt, Boolean isAnswer, GitHubActor author, GitHubDiscussionReplies replies) {

	/** The same comment with other replies. */
	public GitHubDiscussionComment withReplies(GitHubDiscussionReplies otherReplies) {
		return new GitHubDiscussionComment(id, databaseId, body, url, createdAt, updatedAt, isAnswer, author,
				otherReplies);
	}
}
