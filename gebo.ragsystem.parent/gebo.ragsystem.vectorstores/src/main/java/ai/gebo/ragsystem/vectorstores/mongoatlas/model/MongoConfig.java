/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.ragsystem.vectorstores.mongoatlas.model;

import ai.gebo.llms.abstraction.layer.vectorstores.model.GBaseVectorStoreConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * Configuration class for MongoDB Atlas vector store.
 * This class extends the base vector store configuration to provide
 * specific configuration options for MongoDB Atlas integration.
 * Currently, it inherits all functionality from the parent class
 * without adding additional properties or methods.
 */
@EntityDescription(description = "A MongoDB Atlas Vector Search vector store", entityCategory = GBaseVectorStoreConfig.class)
public class MongoConfig extends GBaseVectorStoreConfig {

}