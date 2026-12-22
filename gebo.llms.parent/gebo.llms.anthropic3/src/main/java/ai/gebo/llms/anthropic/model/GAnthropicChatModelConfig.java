/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.anthropic.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * Configuration class for Anthropic chat models.
 * This class extends the base chat model configuration and specifically handles
 * configuration settings for Anthropic's language models.
 * It uses GAnthropicChatModelChoice as its choice type parameter.
 */
@Document
@EntityDescription(description = "A chat model configuration for Anthropic", entityCategory = GBaseChatModelConfig.class)
public class GAnthropicChatModelConfig extends GBaseChatModelConfig<GAnthropicChatModelChoice> {
	
	/**
	 * Default constructor for GAnthropicChatModelConfig.
	 * Initializes a new instance with default configuration values.
	 */
	public GAnthropicChatModelConfig() {

	}

	

	

}