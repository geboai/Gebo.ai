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
 * This class represents a specific choice model associated with transcripts
 * in a broader framework of base model choices.
 * It extends the functionality of the GBaseModelChoice class.
 */
@EntityDescription(description = "A transcription (speech-to-text) model a provider offers", entityCategory = GBaseModelChoice.class)
public class GBaseTranscriptModelChoice extends GBaseModelChoice {

    /**
     * Default constructor for the GBaseTranscriptModelChoice class.
     * Currently, it does not perform any specific actions aside from
     * invoking the constructor of its superclass.
     */
    public GBaseTranscriptModelChoice() {
        // TODO Auto-generated constructor stub
    }

}