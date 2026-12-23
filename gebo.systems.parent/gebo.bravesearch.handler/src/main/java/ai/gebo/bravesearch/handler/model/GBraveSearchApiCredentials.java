/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.bravesearch.handler.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

/**
 * Persisted Brave Search credentials. The subscription token is stored in the
 * Gebo secrets store and referenced here by {@link #secretCode}.
 */
@Document
@Data
@EntityDescription(description = "The credentials of the Brave Search API web search provider")
public class GBraveSearchApiCredentials extends GBaseObject {
	@NotNull
	private String secretCode = null;
}
