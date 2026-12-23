/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.abstraction.layer.model;

import ai.gebo.model.annotations.EntityDescription;

/**
 * Gebo.ai comment agent
 * 
 * The GBaseTextToSpeachModelChice class represents a choice for a text-to-speech model.
 * This class extends from GBaseModelChoice, inheriting its properties and functionalities.
 */
@EntityDescription(description = "A text-to-speech model a provider offers", entityCategory = GBaseModelChoice.class)
public class GBaseTextToSpeachModelChice extends GBaseModelChoice {

    /**
     * Default constructor for the GBaseTextToSpeachModelChice class.
     * Currently, does not perform any specific operations.
     */
    public GBaseTextToSpeachModelChice() {
        // TODO Auto-generated constructor stub
    }

}