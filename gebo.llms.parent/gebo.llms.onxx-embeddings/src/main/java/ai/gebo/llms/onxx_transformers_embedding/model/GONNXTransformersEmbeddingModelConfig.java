/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.onxx_transformers_embedding.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * Configuration class for ONNX Transformers Embedding Models.
 * This class extends the base embedding model configuration and specializes
 * it for ONNX-based transformer models used for generating embeddings.
 * It inherits configuration properties from GBaseEmbeddingModelConfig and
 * specifies GONNXTransformersEmbeddingModelChoice as its model choice type.
 */
@Document
@EntityDescription(description = "An embedding model configuration for ONNX Runtime transformers (embeddings computed locally)", entityCategory = GBaseEmbeddingModelConfig.class)
public class GONNXTransformersEmbeddingModelConfig extends GBaseEmbeddingModelConfig<GONNXTransformersEmbeddingModelChoice> {
	
    /**
     * Default constructor that initializes a new ONNX Transformers Embedding Model configuration
     * with default settings.
     */
	public GONNXTransformersEmbeddingModelConfig() {

	}

	
}