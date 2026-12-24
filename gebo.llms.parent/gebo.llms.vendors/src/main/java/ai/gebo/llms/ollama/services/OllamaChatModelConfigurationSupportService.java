/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.ollama.services;

import ai.gebo.llms.abstraction.layer.model.GModelCarriedMediaTypes;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.ollama.management.ModelManagementOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IChatModelUsageAdvisorFactory;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProvider;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.services.IGModelChoiceMetaInfoEnricherService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.abstraction.layer.services.ThinkTagSkippingOutputConverter;
import ai.gebo.llms.models.metainfos.ModelMetaInfo;
import ai.gebo.llms.ollama.model.GOllamaChatModelChoice;
import ai.gebo.llms.ollama.model.GOllamaChatModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import ai.gebo.llms.models.metainfos.ModelParameterRules;
import ai.gebo.llms.abstraction.layer.model.GChatModelParametersSupport;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption;
import io.micrometer.observation.ObservationRegistry;
import jakarta.el.MethodNotFoundException;
import lombok.AllArgsConstructor;

/**
 * AI generated comments
 * 
 * This service provides configuration support for Ollama chat models. It
 * enables the creation and configuration of Ollama chat models based on
 * provided configurations. The service is only active when the 'ollamaEnabled'
 * property is set to true.
 */
@Service
@AllArgsConstructor
public class OllamaChatModelConfigurationSupportService
		implements IGChatModelConfigurationSupportService<GOllamaChatModelChoice, GOllamaChatModelConfig> {

	private static final Logger LOGGER = LoggerFactory.getLogger(OllamaChatModelConfigurationSupportService.class);
	/**
	 * Static definition of the Ollama chat model type with its metadata
	 */
	static final GChatModelType type = new GChatModelType();
	static {
		type.setCode("chat-ollama");
		type.setDescription("Chat models hosted on local Ollama server");
		type.setModelConfigurationClass(GOllamaChatModelConfig.class.getName());
		type.setProviderId("ollama");
		type.setProviderName("Ollama");
	}

	/**
	 * Service for looking up available Ollama models
	 */
	final OllamaModelsLookupService modelsService;

	/**
	 * Repository for accessing tool/function callbacks
	 */
	final IGToolCallbackSourceRepositoryPattern functionsRepo;

	/**
	 * Service for enriching model choice metadata
	 */
	final IGModelChoiceMetaInfoEnricherService choiceEnricher;

	/**
	 * Service for accessing secrets
	 */
	final IGeboSecretsAccessService secretService;

	/**
	 * Factory for creating LLM service clients
	 */
	final IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;
	final ModelRuntimeConfigureHandler configureHandler;
	final IGDocumentContentRendererProvider documentContentRenderProvider;
	final IChatModelUsageAdvisorFactory usageAdvisorFactory;
	final ObservationRegistry observationRegistry;
	/** The library the parameter rules of the chat models are read from. */
	final IGModelsLibraryDao modelsLibrary;

	/**
	 * Inner class that implements the configurable chat model for Ollama
	 */
	class OllamaConfigurableChatModel extends GAbstractConfigurableChatModel<GOllamaChatModelConfig, OllamaChatModel> {

		@Override
		public GModelCarriedMediaTypes getCarriedMediaTypes() {
			return carriedMediaTypes(getConfig() != null && getConfig().getChoosedModel() != null
					? getConfig().getChoosedModel().getCode()
					: null);
		}

		public OllamaConfigurableChatModel(IGDocumentContentRendererProvider rendererFactory,
				IGToolCallbackSourceRepositoryPattern toolCallbacksRepository,
				IChatModelUsageAdvisorFactory usageAdvisorFactory, ObservationRegistry observationRegistry, IGModelsLibraryDao modelsLibrary) {
			super(rendererFactory, toolCallbacksRepository, usageAdvisorFactory, observationRegistry, modelsLibrary);

		}

		/**
		 * Configures and creates an Ollama chat model based on the provided
		 * configuration
		 * 
		 * @param config The configuration for the Ollama chat model
		 * @param type   The type of chat model
		 * @return The configured Ollama chat model
		 * @throws LLMConfigException If configuration fails
		 */
		@Override
		protected OllamaChatModel configureModel(GOllamaChatModelConfig config, GChatModelType type)
				throws LLMConfigException {
			org.springframework.ai.ollama.api.OllamaApi.Builder apiBuilder = OllamaApi.builder();
			apiBuilder.baseUrl(config.getBaseUrl());
			IGLlmsServiceClientsProvider clientsProvider = serviceClientsProviderFactory.get(getCode());
			org.springframework.web.client.RestClient.Builder restClient = clientsProvider.getRestClientBuilder();
			org.springframework.web.reactive.function.client.WebClient.Builder webClient = clientsProvider
					.getWebClientBuilder();
			apiBuilder.restClientBuilder(restClient);
			apiBuilder.webClientBuilder(webClient);
			OllamaApi ollamaapi = apiBuilder.build();
			org.springframework.ai.ollama.api.OllamaChatOptions.Builder builder = OllamaChatOptions.builder();
			// Set the model if specified
			if (config.getChoosedModel() != null) {
				builder = builder.model(config.getChoosedModel().getCode());
			}

			// Configure temperature if specified
			if (config.getTemperature() != null) {
				builder = builder.temperature(config.getTemperature());
			}
			// think is "for thinking models" (Ollama's api): a model whose /api/show
			// capabilities lack "thinking" gets no think at all. AUTO sends none either: it
			// means the model's default ("null: use the model default"), as it does for every
			// other provider - it used to ask every model to think. A level the model lists
			// in its thinking values (gpt-oss: low, medium, high) is sent as that level,
			// otherwise thinking is just switched on.
			if (config.getThinking() != null) {
				final Map<String, Object> details = config.getChoosedModel() != null
						? config.getChoosedModel().getModelDetails()
						: null;
				final Boolean thinks = thinkingCapability(details);
				final String think = thinkOf(config.getThinking(), thinks, thinkingLevels(details));
				if (think == null) {
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Chat model {} asks for thinking {}: no think sent (model thinks: {})",
								config.getCode(), config.getThinking(), thinks);
					}
				} else {
					switch (think) {
					case THINK_OFF:
						builder.disableThinking();
						break;
					case "low":
						builder.thinkLow();
						break;
					case "medium":
						builder.thinkMedium();
						break;
					case "high":
						builder.thinkHigh();
						break;
					default:
						builder.enableThinking();
					}
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Chat model {} configured with thinking {} (model thinks: {}, levels: {})",
								config.getCode(), config.getThinking(), thinks, thinkingLevels(details));
					}
				}
			}
			// The output limit of the model, sent as num_predict: Ollama ignored it.
			// The generation cap: the configured one, else the default sized on the model's context
			// window (see GAbstractConfigurableChatModel.maxGeneratedTokensOf), the same the budgets
			// reserve; a model left without one generates up to its own maximum.
			final Integer maxGeneratedTokens = GAbstractConfigurableChatModel.maxGeneratedTokensOf(config);
			if (maxGeneratedTokens != null) {
				builder = builder.numPredict(maxGeneratedTokens);
			}
			// The context window set on the model, sent as num_ctx: without it the server
			// runs its own default (4k below 24 GiB of VRAM, Ollama's docs), whatever window
			// Gebo budgets the prompts with. Only a window the configuration sets: the model's
			// maximum from /api/show is not sent, it sets the memory the server allocates.
			if (config.getContextLength() != null && config.getContextLength() > 0) {
				builder = builder.numCtx(config.getContextLength());
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Chat model {} sends num_ctx {}", config.getCode(), config.getContextLength());
				}
			}
			// Configure topP if specified
			if (config.getTopP() != null && config.getTopP() > 0) {
				builder = builder.topP(config.getTopP());
			}

			// Configure tool callbacks (functions) if enabled
			if (!toolNames.isEmpty()) {
				List<ToolCallback> functions = functionsRepo.getTools((toolNames));
				// The condition above tests the tool names that were REQUESTED. getTools filters
				// the callbacks actually available by those names, so it can return fewer - or
				// none at all, when the source that exports them failed. Configuring the model
				// from the request rather than from what resolved leaves it declaring tools it
				// will never send.
				if (functions != null && !functions.isEmpty()) {
					builder = builder.toolCallbacks(functions);
				} else {
					logToolsNotRegistered(LOGGER, config.getCode(), functions);
				}
			}
			
			OllamaChatOptions options = builder.build();
			OllamaChatModel model = new OllamaChatModel(ollamaapi, options, functionsRepo.createToolCallingManager(),
					observationRegistry, ModelManagementOptions.defaults());
			return model;
		}

		/**
		 * Indicates that this model supports function/tool calling
		 * 
		 * @return true, as Ollama models support function calls
		 */
		@Override
		public boolean isSupportsFunctionsCall() {
			return true;
		}

		/**
		 * A model Ollama runs without its thinking api writes its reasoning in its text
		 * between thinking tags: taken out of the answer (InlineThinkingSplitter), a model
		 * writing none answering as it streams.
		 */
		@Override
		public boolean isApplyThinkingMarkupHandling() {

			return true;
		}

		@Override
		public <T> BeanOutputConverter<T> createConverter(Class<T> type) {
			return new ThinkTagSkippingOutputConverter<T>(type);
		}

		@Override
		protected IGConfigurableChatModel cloneMeWithInjection() {

			return new OllamaConfigurableChatModel(rendererFactory, toolCallbacksRepository, usageAdvisorFactory,
					observationRegistry, modelsLibrary);
		}
	};

	/**
	 * Returns the type of chat model this service supports
	 * 
	 * @return The Ollama chat model type
	 */
	@Override
	public GChatModelType getType() {
		return type;
	}

	/**
	 * Creates and initializes a configurable chat model based on the provided
	 * configuration
	 * 
	 * @param config The configuration for the Ollama chat model
	 * @return A configured chat model
	 * @throws LLMConfigException If configuration fails
	 */
	@Override
	public IGConfigurableChatModel<GOllamaChatModelConfig> create(GOllamaChatModelConfig config)
			throws LLMConfigException {
		OllamaConfigurableChatModel model = new OllamaConfigurableChatModel(documentContentRenderProvider,
				functionsRepo, usageAdvisorFactory, observationRegistry, modelsLibrary);
		model.initialize(config, type);
		return model;
	}

	/**
	 * Whether the model thinks, from the capabilities its /api/show reported; null when
	 * they are unknown.
	 */
	/** The think a request sends to turn the thinking off. */
	static final String THINK_OFF = "false";
	/** The think a request sends to turn the thinking on with no level. */
	static final String THINK_ON = "true";

	/**
	 * The think a request sends for a thinking option: nothing to a model that does not
	 * think, or for Automatic; false for no thinking; a level the model lists in its
	 * thinking values as that level, otherwise the thinking just switched on. What
	 * configureModel sends, and what the editors are told.
	 *
	 * @param thinks whether the model thinks, its /api/show capabilities; null when unknown
	 * @param levels the levels the model lists
	 */
	static String thinkOf(ChatModelThinkingOption option, Boolean thinks, List<String> levels) {
		if (option == null || Boolean.FALSE.equals(thinks))
			return null;
		switch (option) {
		case NO_THINKING:
			return THINK_OFF;
		case AUTO:
			return null;
		case LOW_THINKING:
			return levels.contains("low") ? "low" : THINK_ON;
		case MEDIUM_THINKING:
			return levels.contains("medium") ? "medium" : THINK_ON;
		case HIGH_THINKING:
			return levels.contains("high") ? "high" : THINK_ON;
		default:
			return THINK_ON;
		}
	}

	/**
	 * The sampling parameters as the model's parameter rules let them go; the thinking as
	 * {@link #thinkOf} sends it, by the /api/show details the chosen model carries.
	 */
	@Override
	public GChatModelParametersSupport parametersSupport(String modelCode, ModelMetaInfo metaInfos,
			Map<String, Object> modelDetails) {
		final String providerId = type.getProviderId();
		final ModelParameterRules rules = modelsLibrary != null && modelCode != null
				? modelsLibrary.findParameterRules(providerId, modelCode)
				: null;
		final Boolean thinks = thinkingCapability(modelDetails);
		final List<String> levels = thinkingLevels(modelDetails);
		return GChatModelParametersSupport.of(providerId, modelCode, rules,
				modelsLibrary != null ? modelsLibrary.findTemperatureRange(providerId, modelCode) : null,
				modelsLibrary != null ? modelsLibrary.findTopPRange(providerId, modelCode) : null,
				!Boolean.FALSE.equals(thinks), option -> {
					final String think = thinkOf(option, thinks, levels);
					return think != null ? "think: " + think : null;
				});
	}

	static Boolean thinkingCapability(Map<String, Object> details) {
		if (details != null && details.get("capabilities") instanceof List<?> capabilities) {
			return capabilities.contains("thinking");
		}
		return null;
	}

	/**
	 * The named thinking levels the model lists in its /api/show thinking values; empty
	 * when it lists none, booleans being no levels.
	 */
	static List<String> thinkingLevels(Map<String, Object> details) {
		if (details != null && details.get("thinking") instanceof Map<?, ?> thinking
				&& thinking.get("values") instanceof List<?> values) {
			return values.stream().filter(String.class::isInstance).map(String.class::cast).toList();
		}
		return List.of();
	}

	/**
	 * Retrieves the available model choices for Ollama and enriches them with
	 * metadata
	 * 
	 * @param config The configuration to use for retrieving model choices
	 * @return An operation status containing the list of model choices
	 */
	@Override
	public OperationStatus<List<GOllamaChatModelChoice>> getModelChoices(GOllamaChatModelConfig config) {
		OperationStatus<List<GOllamaChatModelChoice>> rv = modelsService.getChatModels(config);
		if (rv.getResult() != null)
			this.choiceEnricher.enrichChatModelMetaInfos("ollama", rv.getResult(), (choice) -> new ModelMetaInfo());
		return rv;
	}

	/**
	 * Creates a base configuration for Ollama with a preset model
	 * 
	 * @param presetModel The preset model to use
	 * @return A base configuration
	 * @throws MethodNotFoundException This method is not implemented for Ollama
	 */
	@Override
	public GOllamaChatModelConfig createBaseConfiguration(String presetModel) {
		GOllamaChatModelConfig clean = new GOllamaChatModelConfig();
		clean.setModelTypeCode(getType().getCode());
		clean.setChoosedModel(new GOllamaChatModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("chat model " + presetModel);
		clean.setDescription("Ollama chat model " + presetModel);
		clean.setModelTypeCode(getType().getCode());
		return clean;
	}

	@Override
	public OperationStatus<GOllamaChatModelConfig> insertAndConfigure(GOllamaChatModelConfig config)
			throws GeboPersistenceException, LLMConfigException {

		return configureHandler.insertAndConfigure(config, type);
	}

	/**
	 * Spring AI's Ollama chat model sends every media of a user message in the
	 * message's images, whatever its type (OllamaChatModel, 2.1.0-RC2): pictures only.
	 */
	@Override
	public GModelCarriedMediaTypes carriedMediaTypes(String modelCode) {
		return GModelCarriedMediaTypes.none().images("image/*");
	}
}
