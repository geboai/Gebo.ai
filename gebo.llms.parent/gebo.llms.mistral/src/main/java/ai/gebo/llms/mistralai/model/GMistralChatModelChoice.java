/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.mistralai.model;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments Represents a chat model choice specific to Mistral AI
 * implementation. This class extends the base chat model choice class from the
 * abstraction layer, which allows for consistent handling of model choices
 * across different LLM providers.
 */
@Data
@EntityDescription(description = "A chat model offered by Mistral AI", entityCategory = GBaseChatModelChoice.class)
public class GMistralChatModelChoice extends GBaseChatModelChoice {

	private MistralBaseModelCard modelCard = null;

}