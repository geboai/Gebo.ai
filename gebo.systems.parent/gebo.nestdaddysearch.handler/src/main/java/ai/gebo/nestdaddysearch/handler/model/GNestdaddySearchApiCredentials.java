/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

/** Persisted NestDaddy credentials; the api key is kept in the secrets store. */
@Document
@Data
@EntityDescription(description = "The credentials of the NestDaddy web and news search provider")
public class GNestdaddySearchApiCredentials extends GBaseObject {
	@NotNull
	private String secretCode = null;
}
