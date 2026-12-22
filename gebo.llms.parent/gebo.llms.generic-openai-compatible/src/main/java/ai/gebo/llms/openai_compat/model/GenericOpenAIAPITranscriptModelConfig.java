/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.openai_compat.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * This class represents the configuration for OpenAI transcript models.
 * It extends the base transcript model configuration class and specializes it
 * for OpenAI-specific transcript model choices.
 */
@Document
@EntityDescription(description = "A transcription (speech-to-text) model configuration for an OpenAI compatible provider", entityCategory = GBaseTranscriptModelConfig.class)
public class GenericOpenAIAPITranscriptModelConfig extends GBaseTranscriptModelConfig<GenericOpenAIAPITranscriptModelChoice> {

	/**
	 * Default constructor for creating a new OpenAI transcript model configuration.
	 * Initializes an empty configuration object.
	 */
	public GenericOpenAIAPITranscriptModelConfig() {

	}

}