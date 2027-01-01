/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.google_vertex.services;

import ai.gebo.llms.abstraction.layer.model.GModelCarriedMediaTypes;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel.ChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import com.google.genai.Client;

import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IChatModelUsageAdvisorFactory;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGModelChoiceMetaInfoEnricherService;
import ai.gebo.llms.abstraction.layer.services.ILLMTypeFiltrerRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.google_vertex.model.GGoogleVertexChatModelChoice;
import ai.gebo.llms.google_vertex.model.GGoogleVertexChatModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import ai.gebo.llms.models.metainfos.ModelParameterRules;
import ai.gebo.llms.models.metainfos.ModelMetaInfo;
import ai.gebo.llms.abstraction.layer.model.GChatModelParametersSupport;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;

/**
 * AI generated comments
 * 
 * Service responsible for configuring and managing Google Vertex AI chat
 * models. This service is only active when googleVertexEnabled property is set
 * to true.
 */
@Service
@AllArgsConstructor
public class GoogleVertexChatModelConfigurationSupportService
		implements IGChatModelConfigurationSupportService<GGoogleVertexChatModelChoice, GGoogleVertexChatModelConfig> {

	private static final Logger LOGGER = LoggerFactory.getLogger(GoogleVertexChatModelConfigurationSupportService.class);
	/**
	 * Static model type definition for Google Vertex chat models
	 */
	static final GChatModelType type = new GChatModelType();
	static {
		type.setCode("chatmodel-google-vertex");
		type.setDescription("Google vertex (Gemini models)");
		type.setModelConfigurationClass(GGoogleVertexChatModelConfig.class.getName());
		type.setProviderId("google-vertex");
		type.setProviderName("Google Vertex AI");
	}

	/**
	 * List of available Google Vertex chat model choices based on ChatModel enum
	 * values
	 */
	static final List<GGoogleVertexChatModelChoice> choices = distinctByCode(
			GBaseModelChoice.of(GGoogleVertexChatModelChoice.class, ChatModel.values()));

	/**
	 * Repository for tool callbacks used by the models
	 */
	final IGToolCallbackSourceRepositoryPattern functionsRepo;

	/**
	 * Helper service to configure VertexAI instances
	 */
	final VertexAIConfigurator configurator;
	/**
	 * Supplies the configured retry budget for the model builder; the timeouts ride
	 * on the GenAI client built by {@link VertexAIConfigurator}.
	 */
	final IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;
	final ModelRuntimeConfigureHandler configureHandler;
	final ILLMTypeFiltrerRepositoryPattern llmTypeFiltrerRepoPattern;
	final IGDocumentContentRendererProvider documentContentRenderProvider;
	final IChatModelUsageAdvisorFactory usageAdvisorFactory;
	final ObservationRegistry observationRegistry;
	/** The library the parameter rules of the chat models are read from. */
	final IGModelsLibraryDao modelsLibrary;
	/** Fills what the Vertex models api leaves unknown (retirement dates) from GoogleVertexModelsLibrary. */
	final IGModelChoiceMetaInfoEnricherService enricherService;

	/**
	 * Inner class that handles the configuration and initialization of Google
	 * Vertex chat models
	 */
	class GoogleVertexConfigurableChatModel
			extends GAbstractConfigurableChatModel<GGoogleVertexChatModelConfig, GoogleGenAiChatModel> {

		@Override
		public GModelCarriedMediaTypes getCarriedMediaTypes() {
			return carriedMediaTypes(getConfig() != null && getConfig().getChoosedModel() != null
					? getConfig().getChoosedModel().getCode()
					: null);
		}

		public GoogleVertexConfigurableChatModel(IGDocumentContentRendererProvider rendererFactory,
				IGToolCallbackSourceRepositoryPattern toolCallbacksRepository,
				IChatModelUsageAdvisorFactory usageAdvisorFactory, ObservationRegistry observationRegistry, IGModelsLibraryDao modelsLibrary) {
			super(rendererFactory, toolCallbacksRepository, usageAdvisorFactory, observationRegistry, modelsLibrary);

		}

		/**
		 * Configures a VertexAiGeminiChatModel based on the provided configuration
		 * 
		 * @param config The Google Vertex chat model configuration
		 * @param type   The chat model type
		 * @return A configured VertexAiGeminiChatModel instance
		 * @throws LLMConfigException if there's an error during configuration
		 */
		@Override
		protected GoogleGenAiChatModel configureModel(GGoogleVertexChatModelConfig config, GChatModelType type)
				throws LLMConfigException {

			Client genAiClient = configurator.createGenAiClient(config.getApiSecretCode(), config.getBaseUrl());
			GoogleGenAiChatOptions.Builder builder = GoogleGenAiChatOptions.builder();

			// Configure model selection if specified
			if (config.getChoosedModel() != null) {
				builder = builder.model(config.getChoosedModel().getCode());
			}

			// Configure temperature if specified and valid
			if (config.getTemperature() != null) {
				builder = builder.temperature(config.getTemperature());
			}

			// Configure topP if specified and valid
			if (config.getTopP() != null && config.getTopP() > 0) {
				builder = builder.topP(config.getTopP());
			}

			// The generation cap is maxOutputTokens here, not maxTokens as on the other
			// providers, which is why this one was left unconfigured: a model asked to keep
			// its answers short answered at whatever length vertex defaults to.
			// The generation cap: the configured one, else the default sized on the model's context
			// window (see GAbstractConfigurableChatModel.maxGeneratedTokensOf), the same the budgets
			// reserve; a model left without one generates up to its own maximum.
			final Integer maxGeneratedTokens = GAbstractConfigurableChatModel.maxGeneratedTokensOf(config);
			if (maxGeneratedTokens != null) {
				builder = builder.maxOutputTokens(maxGeneratedTokens);
			}

			// No thinking level is sent: which levels a Gemini model takes is the model's own
			// (Spring AI checks it against a table: 2.5 Flash and Flash-Lite take none, 3 Pro
			// preview LOW and HIGH only), and a level the model does not take fails the call.
			// The model thinks as its provider default says; the editor offers no thinking.
			if (config.getThinking() != null && LOGGER.isDebugEnabled()) {
				LOGGER.debug("Chat model {} has thinking {} configured: not sent, Gemini models think at their"
						+ " default", config.getCode(), config.getThinking());
			}

			// Configure enabled functions if specified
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

			GoogleGenAiChatOptions options = builder.build();
			GoogleGenAiChatModel model = GoogleGenAiChatModel.builder()
					.genAiClient(genAiClient)
					.retryTemplate(serviceClientsProviderFactory.get(getType().getCode()).getCoreRetryTemplate())
					.options(options)
					.toolCallingManager(
							functionsRepo.createToolCallingManager())
					.observationRegistry(observationRegistry)
					.build();
			return model;
		}

		@Override
		protected IGConfigurableChatModel cloneMeWithInjection() {

			return new GoogleVertexConfigurableChatModel(rendererFactory, toolCallbacksRepository, usageAdvisorFactory,
					observationRegistry, modelsLibrary);
		}
	};

	/**
	 * Returns the model type for Google Vertex chat models
	 * 
	 * @return GChatModelType for Google Vertex models
	 */
	@Override
	public GChatModelType getType() {
		return type;
	}

	/**
	 * Creates a configured chat model instance based on the provided configuration
	 * 
	 * @param config The Google Vertex chat model configuration
	 * @return A configured chat model instance
	 * @throws LLMConfigException if there's an error during configuration
	 */
	@Override
	public IGConfigurableChatModel<GGoogleVertexChatModelConfig> create(GGoogleVertexChatModelConfig config)
			throws LLMConfigException {
		GoogleVertexConfigurableChatModel model = new GoogleVertexConfigurableChatModel(documentContentRenderProvider,
				functionsRepo, usageAdvisorFactory, observationRegistry, modelsLibrary);
		model.initialize(config, type);
		return model;
	}

	/**
	 * Returns the list of available model choices for Google Vertex
	 * 
	 * @param config The Google Vertex chat model configuration
	 * @return An operation status containing the list of model choices
	 */
	@Override
	public OperationStatus<List<GGoogleVertexChatModelChoice>> getModelChoices(GGoogleVertexChatModelConfig config) {
		if (config == null || config.getApiSecretCode() == null || config.getApiSecretCode().isBlank()) {
			return OperationStatus.of(choices, ai.gebo.model.GUserMessage.warnMessage("Google Vertex models",
					"No credentials are configured yet: the models Spring AI knows are offered"));
		}
		Client client = null;
		try {
			client = configurator.createGenAiClient(config.getApiSecretCode(), config.getBaseUrl());
			List<GGoogleVertexChatModelChoice> live = new java.util.ArrayList<>();
			for (com.google.genai.types.Model model : client.models
					.list(com.google.genai.types.ListModelsConfig.builder().queryBase(true).pageSize(100).build())) {
				GGoogleVertexChatModelChoice choice = toChoice(model, id -> modelsLibrary != null
						&& modelsLibrary.knowsAsChatModel(type.getProviderId(), id));
				if (choice != null) {
					// the api's values win, the library fills what it does not tell
					enricherService.enrichChatModelMetaInfos(type.getProviderId(), choice, x -> null);
					live.add(choice);
				}
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Vertex AI listed {} Gemini chat models", live.size());
			}
			if (!live.isEmpty())
				return OperationStatus.of(distinctByCode(live));
			return OperationStatus.of(choices, ai.gebo.model.GUserMessage.warnMessage("Google Vertex models",
					"Vertex AI listed no Gemini model: the models Spring AI knows are offered"));
		} catch (Throwable th) {
			LOGGER.warn("Cannot list the Vertex AI publisher models: " + th.getMessage());
			final String detail = "Vertex AI could not be asked for its models (" + th.getMessage()
					+ "): the models Spring AI knows are offered";
			// an account may use the models without being allowed to list them: any other
			// failure (a refused key, a service out of reach) is told as an error, as for
			// every provider, so the setup does not take the key as good
			final boolean onlyListingDenied = th instanceof com.google.genai.errors.ApiException refused
					&& refused.code() == 403;
			return OperationStatus.of(choices,
					onlyListingDenied ? ai.gebo.model.GUserMessage.warnMessage("Google Vertex models", detail)
							: ai.gebo.model.GUserMessage.errorMessage("Google Vertex models", detail));
		} finally {
			if (client != null) {
				try {
					client.close();
				} catch (Throwable e) {
				}
			}
		}
	}

	/**
	 * A chat choice for a Vertex publisher model, null for what is not a Gemini chat
	 * model (embedding, image, live, speech ones). The name comes as
	 * {@code publishers/google/models/<id>}; the limits are filled when the api tells
	 * them.
	 */
	static GGoogleVertexChatModelChoice toChoice(com.google.genai.types.Model model) {
		return toChoice(model, id -> false);
	}

	/**
	 * As {@link #toChoice(com.google.genai.types.Model)}, keeping a Gemini model whose
	 * id carries the marker of another kind ("audio", "image", "live") when the models
	 * library knows it as a chat model: one that listens or draws is named that way too.
	 */
	static GGoogleVertexChatModelChoice toChoice(com.google.genai.types.Model model,
			java.util.function.Predicate<String> knownAsChatModel) {
		String name = model.name().orElse(null);
		if (name == null)
			return null;
		String id = name.substring(name.lastIndexOf('/') + 1);
		String lower = id.toLowerCase();
		if (!lower.startsWith("gemini-"))
			return null;
		for (String excluded : List.of("embedding", "image", "live", "tts", "audio")) {
			if (lower.contains(excluded) && !knownAsChatModel.test(id))
				return null;
		}
		GGoogleVertexChatModelChoice choice = new GGoogleVertexChatModelChoice();
		choice.setCode(id);
		choice.setDescription(model.displayName().filter(d -> !d.isBlank()).map(d -> d + " (" + id + ")").orElse(id));
		ai.gebo.llms.models.metainfos.ModelMetaInfo meta = new ai.gebo.llms.models.metainfos.ModelMetaInfo();
		meta.setProviderId(type.getProviderId());
		meta.setModelId(id);
		meta.setChatModel(true);
		meta.setDescription(choice.getDescription());
		meta.setContextLength(model.inputTokenLimit().orElse(null));
		meta.setMaxOutputToken(model.outputTokenLimit().orElse(null));
		meta.setSupportsReasoning(model.thinking().orElse(null));
		meta.setInformativeUrl("https://cloud.google.com/vertex-ai/generative-ai/docs/models");
		choice.setMetaInfos(meta);
		choice.setContextLength(meta.getContextLength());
		choice.setInformativeUrl(meta.getInformativeUrl());
		return choice;
	}

	/** The choices without the duplicates two enum constants naming one model id make. */
	static <C extends GBaseModelChoice> List<C> distinctByCode(List<C> choices) {
		java.util.Map<String, C> byCode = new java.util.LinkedHashMap<>();
		for (C choice : choices) {
			if (choice.getCode() != null)
				byCode.putIfAbsent(choice.getCode(), choice);
		}
		return List.copyOf(byCode.values());
	}

	/**
	 * Creates a base configuration for a Google Vertex chat model with the
	 * specified preset model
	 * 
	 * @param presetModel The code of the preset model to use
	 * @return A base configuration for a Google Vertex chat model
	 */
	@Override
	public GGoogleVertexChatModelConfig createBaseConfiguration(String presetModel) {
		GGoogleVertexChatModelConfig clean = new GGoogleVertexChatModelConfig();
		clean.setChoosedModel(new GGoogleVertexChatModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("chat model " + presetModel);
		clean.setDescription("Google vertex  chat model " + presetModel);
		clean.setModelTypeCode(getType().getCode());
		return clean;
	}

	@Override
	public OperationStatus<GGoogleVertexChatModelConfig> insertAndConfigure(GGoogleVertexChatModelConfig config)
			throws GeboPersistenceException, LLMConfigException {

		return configureHandler.insertAndConfigure(config, type);
	}

	/**
	 * The sampling parameters as the model's parameter rules let them go (Gemini 3 keeps
	 * Google's default, Gemini 3.6 Flash and later ignore them), with the ranges of the
	 * Vertex reference; no thinking, which configureModel never sends.
	 */
	@Override
	public GChatModelParametersSupport parametersSupport(String modelCode, ModelMetaInfo metaInfos,
			java.util.Map<String, Object> modelDetails) {
		final String providerId = type.getProviderId();
		final ModelParameterRules rules = modelsLibrary != null && modelCode != null
				? modelsLibrary.findParameterRules(providerId, modelCode)
				: null;
		final GChatModelParametersSupport parameters = GChatModelParametersSupport.of(providerId, modelCode, rules,
				modelsLibrary != null ? modelsLibrary.findTemperatureRange(providerId, modelCode) : null,
				modelsLibrary != null ? modelsLibrary.findTopPRange(providerId, modelCode) : null, false, null);
		parameters.getSources().add("no thinking level is sent to a Gemini model (configureModel)");
		return parameters;
	}

	/**
	 * Spring AI's Google GenAI chat model sends any media of a user message as it is,
	 * bytes or a uri, with no check of its type (GoogleGenAiChatModel, 2.1.0-RC2). What
	 * is listed is what Gemini's models read: pictures, audio, video and PDF.
	 */
	@Override
	public GModelCarriedMediaTypes carriedMediaTypes(String modelCode) {
		return GModelCarriedMediaTypes.none().images("image/*").audio("audio/*").video("video/*")
				.documents("application/pdf");
	}
}
