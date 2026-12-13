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

/**
 * Follow-up searches a model suggests while reading GitHub results: the same
 * kind of search (code, issues and pull requests, or discussions) is run again
 * with them.
 */
@Data
@JsonClassDescription("Additional GitHub searches related to the analyzed text")
public class GitHubAdditionalSearchFilter {
	@JsonPropertyDescription("Repositories referenced by the analyzed text, written owner/name (for example acme/api)")
	private List<String> repositories = null;
	@JsonPropertyDescription("Plain text keywords or short phrases worth searching in other GitHub items")
	private List<String> textTerms = null;
	@JsonPropertyDescription("ANY when any text term is enough, ALL when every text term must be present")
	private TextMatchMode textTermsMatchMode = null;
}
