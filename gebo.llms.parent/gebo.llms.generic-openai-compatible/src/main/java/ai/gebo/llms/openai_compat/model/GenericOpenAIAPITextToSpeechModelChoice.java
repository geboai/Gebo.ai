/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.openai_compat.model;

import ai.gebo.llms.abstraction.layer.model.GBaseTextToSpeachModelChice;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * A model choice implementation specific to OpenAI's text-to-speech service.
 * This class extends the base text-to-speech model choice class, which would handle
 * general functionality for selecting text-to-speech models across different providers.
 * Currently, this implementation is a skeleton that will likely be expanded
 * to include OpenAI-specific functionality.
 */
@EntityDescription(description = "A text-to-speech model offered by an OpenAI compatible provider", entityCategory = GBaseTextToSpeachModelChice.class)
public class GenericOpenAIAPITextToSpeechModelChoice extends GBaseTextToSpeachModelChice {

    /**
     * Default constructor for the OpenAI text-to-speech model choice.
     * Currently empty but will likely be implemented to set up OpenAI-specific
     * configuration for text-to-speech services.
     */
	public GenericOpenAIAPITextToSpeechModelChoice() {
		// TODO Auto-generated constructor stub
	}

}