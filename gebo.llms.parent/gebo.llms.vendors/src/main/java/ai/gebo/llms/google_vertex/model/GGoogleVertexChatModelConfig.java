/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.google_vertex.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * This class represents the configuration for Google Vertex AI chat model.
 * It extends the base chat model configuration class and specifies the Google Vertex
 * chat model choice type as its generic parameter.
 */
@Document
@EntityDescription(description = "A chat model configuration for Google Vertex AI", entityCategory = GBaseChatModelConfig.class)
public class GGoogleVertexChatModelConfig extends GBaseChatModelConfig<GGoogleVertexChatModelChoice>{
	
	/**
	 * Default constructor that initializes a new Google Vertex chat model configuration
	 * with default settings.
	 */
	public GGoogleVertexChatModelConfig() {
		
	}
	
	
	

	

}