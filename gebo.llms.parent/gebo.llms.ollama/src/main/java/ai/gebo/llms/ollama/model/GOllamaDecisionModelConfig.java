/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.ollama.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseDecisionModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/** The configuration of an Ollama decision model: the server address and the model. */
@Document
@EntityDescription(description = "A decision model configuration for Ollama", entityCategory = GBaseDecisionModelConfig.class)
public class GOllamaDecisionModelConfig extends GBaseDecisionModelConfig<GOllamaDecisionModelChoice> {

	public GOllamaDecisionModelConfig() {
	}
}
