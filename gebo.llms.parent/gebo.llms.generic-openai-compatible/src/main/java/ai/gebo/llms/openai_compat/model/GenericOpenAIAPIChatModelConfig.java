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

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * Represents a configuration for chat models that are compatible with the OpenAI API format.
 * This class extends the base chat model configuration and specializes it for OpenAI API compatible services.
 * AI generated comments
 */
@Document
@EntityDescription(description = "A chat model configuration for an OpenAI compatible provider", entityCategory = GBaseChatModelConfig.class)
public class GenericOpenAIAPIChatModelConfig extends GBaseChatModelConfig<GenericOpenAIAPIChatModelChoice>{
	
	/**
	 * Default constructor that initializes a new instance of the GenericOpenAIAPIChatModelConfig.
	 * No additional initialization is performed beyond what's provided by the parent class.
	 */
	public GenericOpenAIAPIChatModelConfig() {
		
	}
	
	

	

}