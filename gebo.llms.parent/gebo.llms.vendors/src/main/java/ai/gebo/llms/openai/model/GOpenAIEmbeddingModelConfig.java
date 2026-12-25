/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.openai.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * Configuration class for OpenAI embedding models.
 * This class extends the base embedding model configuration and specializes it
 * for OpenAI-specific embedding model choices.
 */
@Document
@EntityDescription(description = "An embedding model configuration for OpenAI", entityCategory = GBaseEmbeddingModelConfig.class)
public class GOpenAIEmbeddingModelConfig extends GBaseEmbeddingModelConfig<GOpenAIEmbeddingModelChoice> {
	
	/**
	 * Default constructor that initializes an empty OpenAI embedding model configuration.
	 */
	public GOpenAIEmbeddingModelConfig() {

	}

	

}