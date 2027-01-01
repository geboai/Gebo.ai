/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.abstraction.layer.services;

import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelType;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.GModelPricingConditions;

/**
 * Gebo.ai comment agent
 * 
 * An interface for configurable models that outlines the essential methods
 * required for managing model configuration and lifecycle actions such as
 * initialization, reconfiguration, and deletion.
 * 
 * @param <ModelConfig> the type of the model configuration
 * @param <ModelType>   the type of the model
 */
public interface IGConfigurableModel<ModelConfig extends GBaseModelConfig, ModelType extends GModelType> {

	/**
	 * Retrieves the unique code associated with the model.
	 * 
	 * @return the model's code
	 */
	public String getCode();

	/**
	 * Provides a description of the model.
	 * 
	 * @return a descriptive text for the model
	 */
	public String getDescription();

	/**
	 * Obtains the type of the model.
	 * 
	 * @return the model type
	 */
	public ModelType getType();

	/**
	 * Initializes the model with the given configuration settings and type.
	 * 
	 * @param config the configuration settings for the model
	 * @param type   the type of the model
	 * @throws LLMConfigException if an error occurs during initialization
	 */
	public void initialize(ModelConfig config, ModelType type) throws LLMConfigException;

	/**
	 * Reconfigures the model using the provided configuration settings.
	 * 
	 * @param config the new configuration settings for the model
	 * @throws LLMConfigException if an error occurs during reconfiguration
	 */
	public void reconfigure(ModelConfig config) throws LLMConfigException;

	/**
	 * Retrieves the current configuration of the model.
	 * 
	 * @return the model's configuration
	 */
	public ModelConfig getConfig();

	/**
	 * Deletes or cleans up resources associated with the model.
	 * 
	 * @throws LLMConfigException if an error occurs during deletion
	 */
	public void delete() throws LLMConfigException;

	/**
	 * Sends the provider one short request made the way this model makes its own, so a
	 * setting the provider refuses (a sampling parameter, a thinking level, a retired
	 * model, a wrong key or url) is reported when the model is set rather than at its
	 * first real use. Called once on the instance where a user sets or changes the
	 * model, never at startup, on a cluster replica or for a per-request clone: see
	 * {@code GAbstractClusteredModelRuntimeConfigurationDao}.
	 * <p>
	 * By default nothing is sent: a model kind takes part by overriding it.
	 *
	 * @throws LLMConfigException when the provider refuses the request
	 */
	public default void testCall() throws LLMConfigException {
	}

	/**
	 * Tries the voice of this model: whether it hears a recording, or whether it speaks.
	 * Never fails: what went wrong is in the result. Null for the models that do neither.
	 */
	public default GModelVoiceCheck checkVoice() {
		return null;
	}

	/* Safetely gets the llm model code from this runtime object */
	public default String safeGetModelCode() {
		String modelCode = null;
		ModelConfig cfg = getConfig();
		if (cfg != null && cfg.getChoosedModel() != null) {
			modelCode = cfg.getChoosedModel().getCode();
		}
		return modelCode == null ? "unknown" : modelCode;
	}

	/**
	 * The real provider behind this model, e.g. "openai" or "regolo.ai", the same for
	 * every model type of that provider, see {@link GModelType#getProviderId()};
	 * null when the model has no type or its type declares no provider.
	 */
	public default String getProviderId() {
		ModelType type = getType();
		return type != null ? type.getProviderId() : null;
	}

	/**
	 * The model's pricing: by default the one the provider's API gave
	 * ({@link #getProviderApiPricingConditions()}). The abstract base implementations
	 * first look for the price the provider deal covering the model's API key gives
	 * to its model code, see {@link IGProviderDealPricedModel}.
	 */
	public default GModelPricingConditions getPricingConditions() {
		return getProviderApiPricingConditions();
	}

	/**
	 * The pricing the provider's API gave with the chosen model during the models
	 * lookup, for the providers that expose it; null otherwise.
	 */
	public default GModelPricingConditions getProviderApiPricingConditions() {
		ModelConfig cfg = getConfig();
		if (cfg != null && cfg.getChoosedModel() != null)
			return cfg.getChoosedModel().getPricingConditions();
		return null;
	}

}