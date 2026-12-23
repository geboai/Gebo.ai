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
 * The GTextToSpeechModelType class represents a specific model type for
 * text-to-speech models within the application. It extends the
 * {@link GModelType} class to inherit common model type functionalities.
 */
@EntityDescription(description = "A text-to-speech model provider type", entityCategory = GModelType.class)
public class GTextToSpeechModelType extends GModelType {

    /**
     * Default constructor for the GTextToSpeechModelType class.
     * Currently, there are no additional properties or behaviors specific to this
     * class besides those inherited from GModelType.
     */
    public GTextToSpeechModelType() {
        // TODO Auto-generated constructor stub
    }

}