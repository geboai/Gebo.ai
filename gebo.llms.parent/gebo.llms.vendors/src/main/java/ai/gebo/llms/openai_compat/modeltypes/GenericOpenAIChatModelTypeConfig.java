/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.openai_compat.modeltypes;

import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPIChatModelConfig;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * Represents a configuration for generic OpenAI-compatible chat model types.
 * This class extends GChatModelType and provides additional configuration
 * options specific to OpenAI-compatible API implementations, such as base URL
 * and models list provider.
 */
@Data
@EntityDescription(description = "A chat model provider with an OpenAI compatible API (base url and models list)", entityCategory = GChatModelType.class)
public class GenericOpenAIChatModelTypeConfig extends GChatModelType {
	/** The base URL of the OpenAI-compatible API */
	private String baseUrl = null;
	/** The provider name for the models list */
	private String modelsListProvider = null;
	// providerId is inherited from GModelType and bound from providers.yml.
	/** Flag indicating whether authentication is optional */
	private boolean optionalAuthentication = false;
	private boolean applyThinkingMarkupHandling = false;

	/**
	 * Constructor that initializes the model configuration class. Sets the default
	 * model configuration class to GenericOpenAIAPIChatModelConfig.
	 */
	public GenericOpenAIChatModelTypeConfig() {
		setModelConfigurationClass(GenericOpenAIAPIChatModelConfig.class.getName());
	}
}