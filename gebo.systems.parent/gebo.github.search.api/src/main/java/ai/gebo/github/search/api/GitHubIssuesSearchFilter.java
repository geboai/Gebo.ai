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
 * Structured GitHub issues and pull requests search filter, filled by a model
 * from the user's question and translated server side into GitHub issues
 * search queries; the numbers it names are read directly from their
 * repositories.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonClassDescription("GitHub issues and pull requests search filter")
public class GitHubIssuesSearchFilter extends GitHubSearchScope {
	@JsonPropertyDescription("ISSUE for issues only, PULL_REQUEST for pull requests only, null for both")
	private GitHubIssueKind kind = null;
	@JsonPropertyDescription("Issue or pull request numbers the user mentions (for example 1234 for #1234); they are read in the repositories listed in repositories")
	private List<Integer> numbers = null;
	@JsonPropertyDescription("true for open items only, false for closed items only, null for both")
	private Boolean open = null;
	@JsonPropertyDescription("Label names exactly as the user wrote them (for example bug); an item with any of them matches")
	private List<String> labels = null;
	@JsonPropertyDescription("GitHub login of the author, only when the user names one")
	private String author = null;
	@JsonPropertyDescription("GitHub login of the assignee, only when the user names one")
	private String assignee = null;
	@JsonPropertyDescription("true when the user asks for the items assigned to the person asking (me, my)")
	private Boolean assignedToMe = null;
	@JsonPropertyDescription("Items created on or after this date, format yyyy-MM-dd")
	private String createdFrom = null;
	@JsonPropertyDescription("Items created on or before this date, format yyyy-MM-dd")
	private String createdTo = null;
	@JsonPropertyDescription("Items updated on or after this date, format yyyy-MM-dd")
	private String updatedFrom = null;
	@JsonPropertyDescription("Items updated on or before this date, format yyyy-MM-dd")
	private String updatedTo = null;
}
