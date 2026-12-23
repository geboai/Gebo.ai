/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.google_vertex.model;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * Represents a choice from a Google Vertex AI chat model response.
 * This class extends the base chat model choice functionality provided by
 * GBaseChatModelChoice to specifically handle choices returned by Google Vertex AI
 * language models.
 */
@EntityDescription(description = "A chat model offered by Google Vertex AI", entityCategory = GBaseChatModelChoice.class)
public class GGoogleVertexChatModelChoice extends GBaseChatModelChoice {

	/**
	 * Default constructor for GGoogleVertexChatModelChoice.
	 * Currently contains a placeholder for implementation.
	 */
	public GGoogleVertexChatModelChoice() {
		// TODO Auto-generated constructor stub
	}

}