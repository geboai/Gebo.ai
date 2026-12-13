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

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import ai.gebo.architecture.search.service.INativeQueryObject;
import ai.gebo.architecture.search.service.KeywordListBuilder;
import lombok.Data;

/**
 * What every GitHub search filter has: where to search (owners and
 * repositories of the GitHub system) and the text terms. A search never goes
 * beyond the owners of the system it runs on.
 */
@Data
public abstract class GitHubSearchScope implements INativeQueryObject {
	@JsonPropertyDescription("Owners (users or organizations) to search in, as listed in the GitHub owners catalog. Empty or null searches every owner of the catalog")
	private List<String> owners = null;
	@JsonPropertyDescription("Repositories to search in, written owner/name (for example acme/api). Empty or null searches every repository of the owners")
	private List<String> repositories = null;
	@JsonPropertyDescription("Plain text keywords or short phrases to search for")
	private List<String> textTerms = null;
	@JsonPropertyDescription("ANY when any text term is enough, ALL when every text term must be present")
	private TextMatchMode textTermsMatchMode = null;

	@Override
	public List<String> relevantKeywords() {
		KeywordListBuilder builder = new KeywordListBuilder();
		builder.addKeywordsProvider(() -> textTerms);
		return builder.getKeywords();
	}
}
