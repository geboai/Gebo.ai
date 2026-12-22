/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.abstraction.layer.tests;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * This class represents a test configuration for embedding models.
 * It extends GBaseEmbeddingModelConfig to provide a concrete implementation
 * that can be used in test scenarios without complex initialization.
 */
@EntityDescription(description = "A test embedding model, for tests only (no provider)", entityCategory = GBaseEmbeddingModelConfig.class)
public class TestEmbeddingModelConfiguration extends GBaseEmbeddingModelConfig {

	/**
	 * Width of the vectors {@link TestEmbeddingModel} produces. Null means the
	 * model's own default, which is wider than 1024 on purpose - see that class.
	 */
	private Integer testDimensions = null;

	/**
	 * @return the configured vector width, or null for the model default
	 */
	public Integer getTestDimensions() {
		return testDimensions;
	}

	/**
	 * @param testDimensions vector width to produce, null for the model default
	 */
	public void setTestDimensions(Integer testDimensions) {
		this.testDimensions = testDimensions;
	}

    /**
     * Default constructor for TestEmbeddingModelConfiguration.
     * Creates an instance with default configuration values from the parent class.
     */
	public TestEmbeddingModelConfiguration() {
		
	}

}