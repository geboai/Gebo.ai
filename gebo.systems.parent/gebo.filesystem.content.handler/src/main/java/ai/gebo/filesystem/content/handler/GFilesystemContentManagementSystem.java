/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.filesystem.content.handler;

import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * A file system implementation of the Content Management System.
 * This class extends the base GContentManagementSystem to provide
 * file system specific content management functionality.
 */
@EntityDescription(description = "The server's own filesystem (no third-party product): the shared folders Gebo.ai reads documents from", entityCategory = GContentManagementSystem.class)
public class GFilesystemContentManagementSystem extends GContentManagementSystem {

	/**
	 * Default constructor for creating a new instance of the file system
	 * content management system.
	 */
	public GFilesystemContentManagementSystem() {
		
	}

}