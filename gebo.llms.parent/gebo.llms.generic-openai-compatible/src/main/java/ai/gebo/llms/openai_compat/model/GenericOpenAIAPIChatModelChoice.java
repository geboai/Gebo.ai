/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.openai_compat.model;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * This class represents a choice in the OpenAI-compatible API chat model responses.
 * It extends the base chat model choice class from the abstraction layer to provide
 * compatibility with the OpenAI API format for chat model choices.
 */
@EntityDescription(description = "A chat model offered by an OpenAI compatible provider", entityCategory = GBaseChatModelChoice.class)
public class GenericOpenAIAPIChatModelChoice extends GBaseChatModelChoice {

    /**
     * Default constructor for creating a new instance of GenericOpenAIAPIChatModelChoice.
     * Initializes an empty chat model choice object compatible with OpenAI API format.
     */
	public GenericOpenAIAPIChatModelChoice() {
		
	}

}