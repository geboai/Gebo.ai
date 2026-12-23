/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

// Gebo.ai comment agent
package ai.gebo.llms.abstraction.layer.model;

import ai.gebo.model.annotations.EntityDescription;

/**
 * Represents a model type specifically for handling transcripts.
 * This class extends the generic GModelType class to specialize its functionality
 * for transcription-based models.
 */
@EntityDescription(description = "A transcription (speech-to-text) model provider type", entityCategory = GModelType.class)
public class GTranscriptModelType extends GModelType {

    /**
     * Default constructor for GTranscriptModelType.
     * Currently, it does not perform any additional operations
     * but serves as a placeholder for potential future customizations
     * specific to transcript models.
     */
    public GTranscriptModelType() {
        
    }

}