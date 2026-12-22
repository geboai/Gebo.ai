/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.openai.model;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * This class represents a chat model choice specific to OpenAI implementation.
 * It extends the base chat model choice class from the abstraction layer,
 * allowing for OpenAI-specific functionality to be added while maintaining
 * compatibility with the general chat model interface.
 */
@EntityDescription(description = "A chat model offered by OpenAI", entityCategory = GBaseChatModelChoice.class)
public class GOpenAIChatModelChoice extends GBaseChatModelChoice {

	/**
	 * Default constructor for creating an instance of GOpenAIChatModelChoice.
	 * Currently has no implementation and is marked with a TODO comment.
	 */
	public GOpenAIChatModelChoice() {
		// TODO Auto-generated constructor stub
	}

}