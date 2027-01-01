/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.openai_compat.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.model.NoopApiKey;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.OpenAiEmbeddingOptions.Builder;

import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.llms.abstraction.layer.model.GEmbeddingModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProvider;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.services.ILLMTypeFiltrerRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.abstraction.layer.vectorstores.IGVectorStoreFactoryProvider;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import ai.gebo.llms.models.metainfos.ModelMetaInfo;
import ai.gebo.llms.models.metainfos.ModelParameterRules;
import ai.gebo.llms.openai.api.utils.IGOpenAIApiUtil;
import ai.gebo.llms.openai.http.OpenAiClientCustomizer;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPIChatModelChoice;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPIEmbeddingModelChoice;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPIEmbeddingModelConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIChatModelTypeConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIEmbeddingModelTypeConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.openai.integration.client.model.OpenAIApiConfig;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import io.micrometer.observation.ObservationRegistry;

/**
 * AI generated comments
 * 
 * Service to configure and support OpenAI-compatible embedding models. This
 * class implements the embedding model configuration support interface for
 * generic OpenAI API embedding models.
 */
public class GenericOpenAIAPIEmbeddingModelConfigurationSupportService implements
		IGEmbeddingModelConfigurationSupportService<GenericOpenAIAPIEmbeddingModelChoice, GenericOpenAIAPIEmbeddingModelConfig> {
	/** The embedding model type configuration */
	final GenericOpenAIEmbeddingModelTypeConfig type;
	/** Service to access secrets for API authentication */
	final IGeboSecretsAccessService secretService;
	/** Utility for OpenAI API interactions */
	final IGOpenAIApiUtil openaiApiUtil;
	/** Repository for tool callbacks */
	final IGToolCallbackSourceRepositoryPattern functionsRepo;
	/** Provider for vector store factories */
	final IGVectorStoreFactoryProvider storeFactoryProvider;
	/** Service to get available models */
	final ModelsListProviderProxyService modelsListProxyService;
	/** Factory for LLM service clients */
	final IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;
	final ModelRuntimeConfigureHandler configureHandler;
	final ILLMTypeFiltrerRepositoryPattern llmTypeFiltrerRepoPattern;
	final ObservationRegistry observationRegistry;
	/** The library the parameter rules of the embedding models are read from, may be null. */
	final IGModelsLibraryDao modelsLibrary;

	/**
	 * Constructor initializing the service with required dependencies.
	 *
	 * @param type                          The embedding model type configuration
	 * @param secretService                 Service for accessing API keys
	 * @param openaiApiUtil                 Utility for OpenAI API operations
	 * @param functionsRepo                 Repository for tool callbacks
	 * @param storeFactoryProvider          Provider for vector store factories
	 * @param modelsListProxyService        Service to retrieve models list
	 * @param serviceClientsProviderFactory Factory for client providers
	 */
	public GenericOpenAIAPIEmbeddingModelConfigurationSupportService(GenericOpenAIEmbeddingModelTypeConfig type,
			IGeboSecretsAccessService secretService, IGOpenAIApiUtil openaiApiUtil,
			IGToolCallbackSourceRepositoryPattern functionsRepo, IGVectorStoreFactoryProvider storeFactoryProvider,
			ModelsListProviderProxyService modelsListProxyService,
			IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory,
			ModelRuntimeConfigureHandler configureHandler, ILLMTypeFiltrerRepositoryPattern llmTypeFiltrerRepoPattern,
			ObservationRegistry observationRegistry, IGModelsLibraryDao modelsLibrary) {
		this.type = type;
		this.secretService = secretService;
		this.functionsRepo = functionsRepo;
		this.openaiApiUtil = openaiApiUtil;
		this.storeFactoryProvider = storeFactoryProvider;
		this.modelsListProxyService = modelsListProxyService;
		this.serviceClientsProviderFactory = serviceClientsProviderFactory;
		this.configureHandler = configureHandler;
		this.llmTypeFiltrerRepoPattern = llmTypeFiltrerRepoPattern;
		this.observationRegistry = observationRegistry;
		this.modelsLibrary = modelsLibrary;
	}

	/**
	 * Inner class that implements the configurable embedding model for OpenAI API.
	 * Extends the abstract configurable embedding model with OpenAI-specific
	 * implementation.
	 */
	class GenericOpenAIConfigurableEmbeddingModel
			extends GAbstractConfigurableEmbeddingModel<GenericOpenAIAPIEmbeddingModelConfig, EmbeddingModel> {
		private final Logger LOGGER = LoggerFactory.getLogger(getClass());

		/**
		 * Constructor initializing the embedding model with a vector store factory
		 * provider.
		 */
		public GenericOpenAIConfigurableEmbeddingModel() {
			super(storeFactoryProvider,
					GenericOpenAIAPIEmbeddingModelConfigurationSupportService.this.observationRegistry);

		}

		/**
		 * Configures the OpenAI embedding model with the provided configuration.
		 *
		 * @param config The configuration for the embedding model
		 * @param type   The type of embedding model
		 * @return Configured OpenAiEmbeddingModel, wrapped to send an input_type with every
		 *         request where the model's parameter rules give one
		 * @throws LLMConfigException If configuration fails
		 */
		@Override
		protected EmbeddingModel configureModel(GenericOpenAIAPIEmbeddingModelConfig config,
				GEmbeddingModelType type) throws LLMConfigException {
			String apiKey = null;
			String user = null;

			if (config.getApiSecretCode() != null && config.getApiSecretCode().trim().length() > 0) {
				try {
					AbstractGeboSecretContent secret = secretService.getSecretContentById(config.getApiSecretCode());
					if (secret.type() == GeboSecretType.TOKEN) {
						GeboTokenContent token = (GeboTokenContent) secret;
						apiKey = token.getToken();
						user = token.getUser();
					} else {
						throw new LLMConfigException(
								type.getDescription() + " api can work only with an api key of type TOKEN");
					}
				} catch (GeboCryptSecretException e) {
					throw new LLMConfigException(type.getDescription() + " api  key configuration gone wrong ", e);
				}
			}
			String baseUrl = GenericOpenAIAPIEmbeddingModelConfigurationSupportService.this.type.getBaseUrl();
			if (config.getBaseUrl() != null) {
				baseUrl = config.getBaseUrl();
			}
			IGLlmsServiceClientsProvider clientsProvider = serviceClientsProviderFactory.get(getCode());

			Builder builder = OpenAiEmbeddingOptions.builder();
			builder.baseUrl(baseUrl);
			if (apiKey != null) {
				builder.apiKey(apiKey);
			} else {
				builder.apiKey(new NoopApiKey());
			}
			if (config.getChoosedModel() != null) {
				builder = builder.model(config.getChoosedModel().getCode());
			}
			if (user != null) {
				builder = builder.user(user);
			}
			builder.timeout(OpenAiClientCustomizer.requestTimeout(clientsProvider));
			OpenAiEmbeddingOptions options = builder.build();
			OpenAiEmbeddingModel model = OpenAiEmbeddingModel.builder()
					.options(options)
					.metadataMode(MetadataMode.EMBED)
					.observationRegistry(observationRegistry)
					.httpClientBuilderCustomizer(OpenAiClientCustomizer.from(clientsProvider))
					.build();
			// The asymmetric retrieval models take an input_type with every request, one
			// for the documents stored and one for the search queries.
			final String modelCode = config.getChoosedModel() != null ? config.getChoosedModel().getCode() : null;
			final ModelParameterRules rules = modelsLibrary != null && modelCode != null
					? modelsLibrary.findParameterRules(type.getProviderId(), modelCode)
					: null;
			if (rules != null && rules.sendsInputTypes()) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Embedding model {} ({}) sends input_type {} for queries and {} for documents",
							config.getCode(), modelCode, rules.getQueryInputType(), rules.getDocumentInputType());
				}
				return new InputTypeEmbeddingModel(model, rules.getQueryInputType(), rules.getDocumentInputType(),
						MetadataMode.EMBED);
			}
			return model;
		}

	};

	/**
	 * Gets the embedding model type.
	 *
	 * @return The embedding model type
	 */
	@Override
	public GEmbeddingModelType getType() {
		return type;
	}

	/**
	 * Creates a new configurable embedding model with the given configuration.
	 *
	 * @param config The configuration for the embedding model
	 * @return A new configurable embedding model
	 * @throws LLMConfigException If creation fails
	 */
	@Override
	public IGConfigurableEmbeddingModel create(GenericOpenAIAPIEmbeddingModelConfig config) throws LLMConfigException {
		GenericOpenAIConfigurableEmbeddingModel model = new GenericOpenAIConfigurableEmbeddingModel();
		model.initialize(config, type);
		return model;
	}

	/**
	 * Retrieves the available model choices for embedding models.
	 *
	 * @param config The configuration to use for retrieving model choices
	 * @return OperationStatus with a list of model choices
	 */
	@Override
	public OperationStatus<List<GenericOpenAIAPIEmbeddingModelChoice>> getModelChoices(
			GenericOpenAIAPIEmbeddingModelConfig config) {
		OperationStatus<List<GenericOpenAIAPIEmbeddingModelChoice>> result = null;
		// The configured base url wins, the provider's own is the default (as for chat
		// and ranker models).
		OpenAIApiConfig providerConfig = ProviderModelsLookup.apiConfigOf(config, type.getProviderId(),
				type.getBaseUrl());
		if (type.getModelsListProvider() != null && type.getModelsListProvider().trim().length() > 0) {
			// These lists tell the kind of each model: filtered by name too, they would lose
			// the embedding models not named "embed" (bge-m3, voyage-4, multilingual-e5-large).
			return this.modelsListProxyService.geModels(type.getModelsListProvider(), config,
					GenericOpenAIAPIEmbeddingModelChoice.class, type);
		} else
			result = this.openaiApiUtil.getEmbeddingModels(GenericOpenAIAPIEmbeddingModelChoice.class, providerConfig,
					config, (choice) -> {
						return new ModelMetaInfo();
					}, type);
		return llmTypeFiltrerRepoPattern.filterEmbeddingModels(type, result);
	}

	/**
	 * Creates a base configuration for an embedding model with a preset model.
	 *
	 * @param presetModel The code for the preset model
	 * @return A new embedding model configuration
	 */
	@Override
	public GenericOpenAIAPIEmbeddingModelConfig createBaseConfiguration(String presetModel) {
		GenericOpenAIAPIEmbeddingModelConfig clean = new GenericOpenAIAPIEmbeddingModelConfig();
		clean.setModelTypeCode(getType().getCode());
		clean.setChoosedModel(new GenericOpenAIAPIEmbeddingModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("embedding model " + presetModel);
		clean.setDescription(type.getDescription() + " " + presetModel);
		clean.setModelTypeCode(getType().getCode());
		return clean;
	}

	@Override
	public OperationStatus<GenericOpenAIAPIEmbeddingModelConfig> insertAndConfigure(
			GenericOpenAIAPIEmbeddingModelConfig config) throws GeboPersistenceException, LLMConfigException {

		return configureHandler.insertAndConfigure(config, type);
	}

	

}