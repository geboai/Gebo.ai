/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.uploads.content.handler;

import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * A content management system specifically designed for handling uploads.
 * This class extends the base GContentManagementSystem to provide specialized
 * functionality for managing uploaded content.
 */
@EntityDescription(description = "The uploads system (no third-party product): documents uploaded by users into knowledge bases", entityCategory = GContentManagementSystem.class)
public class GUploadsContentManagementSystem extends GContentManagementSystem {

    /**
     * Default constructor for GUploadsContentManagementSystem.
     * Initializes a new instance without any specific configuration.
     */
	public GUploadsContentManagementSystem() {
		
	}

}