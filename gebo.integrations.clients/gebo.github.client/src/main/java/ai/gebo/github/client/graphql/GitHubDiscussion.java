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
 * A discussion of a repository: its node id, its number in the repository, its
 * title and Markdown body, its page, its dates and state, who opened it, its
 * category and, when one was chosen, the node id of the comment that answers it.
 * A discussion found by a search also names its repository; the ones read from
 * a repository leave it null.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubDiscussion(String id, Integer number, String title, String body, String url,
		OffsetDateTime createdAt, OffsetDateTime updatedAt, Boolean locked, Boolean closed, Boolean isAnswered,
		GitHubActor author, GitHubDiscussionCategory category, Answer answer, Repository repository) {

	/** The comment chosen as the answer, by its node id. */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Answer(String id) {
	}

	/** The repository of a discussion: its name and its owner. */
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Repository(String name, GitHubActor owner) {
	}
}
