/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.google_vertex.model;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelChoice;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * Represents a choice of an embedding model in the Google Vertex AI platform.
 * This class extends the base embedding model choice to provide specific functionality
 * for Google Vertex AI embedding models.
 */
@EntityDescription(description = "An embedding model offered by Google Vertex AI", entityCategory = GBaseEmbeddingModelChoice.class)
public class GGoogleVertexEmbeddingModelChoice extends GBaseEmbeddingModelChoice {

	/**
	 * Default constructor for GGoogleVertexEmbeddingModelChoice.
	 * Initializes a new instance of Google Vertex embedding model choice.
	 * TODO Auto-generated constructor stub
	 */
	public GGoogleVertexEmbeddingModelChoice() {
		// TODO Auto-generated constructor stub
	}

}