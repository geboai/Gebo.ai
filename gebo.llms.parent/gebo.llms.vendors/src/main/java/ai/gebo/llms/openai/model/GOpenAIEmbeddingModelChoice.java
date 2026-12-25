/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.openai.model;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelChoice;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * This class represents a specific implementation of the embedding model choice for OpenAI.
 * It extends the base embedding model choice class from the abstraction layer.
 * This class will be used to define and configure OpenAI-specific embedding model options.
 */
@EntityDescription(description = "An embedding model offered by OpenAI", entityCategory = GBaseEmbeddingModelChoice.class)
public class GOpenAIEmbeddingModelChoice extends GBaseEmbeddingModelChoice {

	/**
	 * Default constructor for GOpenAIEmbeddingModelChoice.
	 * Initializes a new instance of the OpenAI embedding model choice.
	 * 
	 * TODO Auto-generated constructor stub
	 */
	public GOpenAIEmbeddingModelChoice() {
		// TODO Auto-generated constructor stub
	}

}