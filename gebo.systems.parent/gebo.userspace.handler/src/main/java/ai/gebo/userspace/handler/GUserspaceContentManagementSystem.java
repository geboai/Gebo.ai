/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.userspace.handler;

import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * This class represents a content management system specifically for user space.
 * It extends the base GContentManagementSystem to provide user-specific content
 * management functionality.
 */
@EntityDescription(description = "The user space system (no third-party product): the personal files of each user", entityCategory = GContentManagementSystem.class)
public class GUserspaceContentManagementSystem extends GContentManagementSystem {

	/**
	 * Default constructor for GUserspaceContentManagementSystem.
	 * Initializes a new instance of the user space content management system.
	 */
	public GUserspaceContentManagementSystem() {
		
	}

}