/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.model;

import java.util.List;

import ai.gebo.architecture.search.service.INativeQueryObject;
import lombok.Data;

/**
 * Native query the LLM fills for a NestDaddy news feed. A feed is not searched by
 * words: it gives its latest articles; the keywords say what is looked for in
 * them, and pick the passages of the articles read.
 */
@Data
public class NestdaddyFeedNativeQuery implements INativeQueryObject {
	/** The words of what is looked for in the latest articles. */
	private List<String> keywords;
	/** Country of the news, a 2-letter code, e.g. "US", "IT": world news only. */
	private String country;

	@Override
	public List<String> relevantKeywords() {
		return keywords;
	}
}
