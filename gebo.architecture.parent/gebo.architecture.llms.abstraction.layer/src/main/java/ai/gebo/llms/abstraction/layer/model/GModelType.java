/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.abstraction.layer.model;

import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.annotations.EntityDescription;

/**
 * Gebo.ai comment agent
 * 
 * Represents a model type with a specific configuration class.
 * This class extends the functionalities of GBaseObject.
 */
@EntityDescription(description = "A model provider type: the configuration class of the models it offers")
public class GModelType extends GBaseObject {
    
    // Stores the name of the class used for model configuration
    private String modelConfigurationClass = null;

    /**
     * The real provider behind this model type, e.g. "openai", "anthropic",
     * "regolo.ai": the same for every model type (chat, embedding, ...) of that
     * provider, unlike the type code, which is specific to the model type.
     */
    private String providerId = null;

    /**
     * The name of the provider behind this model type as people read it, e.g. "OpenAI",
     * "Regolo.ai": shown in place of {@link #providerId} wherever a screen names the
     * provider. The same for every model type of that provider.
     */
    private String providerName = null;

    /**
     * ISO 4217 code of the currency the provider prices its models in, e.g. "EUR":
     * the default currency of the provider's prices, which the admin can change.
     * Null for USD, the default when the provider declares none.
     */
    private String defaultCurrencyCode = null;

    /**
     * Default constructor for GModelType.
     */
    public GModelType() {
        // No specific initialization required
    }

    /**
     * Retrieves the model configuration class name.
     * 
     * @return the class name as a String.
     */
    public String getModelConfigurationClass() {
        return modelConfigurationClass;
    }

    /**
     * Sets the model configuration class name.
     * 
     * @param modelConfigurationClass the class name to set.
     */
    public void setModelConfigurationClass(String modelConfigurationClass) {
        this.modelConfigurationClass = modelConfigurationClass;
    }

    /** @return the real provider behind this model type, see {@link #providerId}. */
    public String getProviderId() {
        return providerId;
    }

    public void setProviderId(String providerId) {
        this.providerId = providerId;
    }

    /** @return the provider's readable name, see {@link #providerName}. */
    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    /** @return the provider's price currency, see {@link #defaultCurrencyCode}. */
    public String getDefaultCurrencyCode() {
        return defaultCurrencyCode;
    }

    public void setDefaultCurrencyCode(String defaultCurrencyCode) {
        this.defaultCurrencyCode = defaultCurrencyCode;
    }
}