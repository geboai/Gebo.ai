/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.search.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Structured GitHub discussions search filter, filled by a model from the
 * user's question and translated server side into GitHub discussions search
 * queries; the numbers it names are read directly from their repositories.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonClassDescription("GitHub discussions search filter")
public class GitHubDiscussionsSearchFilter extends GitHubSearchScope {
	@JsonPropertyDescription("Discussion numbers the user mentions (for example 12 for #12); they are read in the repositories listed in repositories")
	private List<Integer> numbers = null;
	@JsonPropertyDescription("true for answered discussions only, false for unanswered ones only, null for both")
	private Boolean answered = null;
	@JsonPropertyDescription("true for open discussions only, false for closed ones only, null for both")
	private Boolean open = null;
	@JsonPropertyDescription("Discussion category name exactly as the user wrote it (for example Q&A, Ideas), only when the user states one")
	private String category = null;
	@JsonPropertyDescription("GitHub login of the author, only when the user names one")
	private String author = null;
	@JsonPropertyDescription("Discussions created on or after this date, format yyyy-MM-dd")
	private String createdFrom = null;
	@JsonPropertyDescription("Discussions created on or before this date, format yyyy-MM-dd")
	private String createdTo = null;
	@JsonPropertyDescription("Discussions updated on or after this date, format yyyy-MM-dd")
	private String updatedFrom = null;
	@JsonPropertyDescription("Discussions updated on or before this date, format yyyy-MM-dd")
	private String updatedTo = null;
}
