/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.anthropic.services;

import ai.gebo.llms.abstraction.layer.model.GModelCarriedMediaTypes;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.anthropic.AnthropicChatOptions.Builder;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.ThinkingConfigAdaptive;

import ai.gebo.llms.anthropic.http.AnthropicClientCustomizer;

import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.llms.abstraction.layer.model.GChatModelParametersSupport;
import ai.gebo.llms.abstraction.layer.model.GSamplingAvailability;
import ai.gebo.llms.abstraction.layer.model.GSamplingParameterSupport;
import java.util.Map;
import ai.gebo.llms.models.metainfos.ModelMetaInfo;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption;
import ai.gebo.llms.models.metainfos.ModelParameterRules;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IChatModelUsageAdvisorFactory;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProvider;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.anthropic.model.AnthropicThinkingSupport;
import ai.gebo.llms.anthropic.model.GAnthropicChatModelChoice;
import ai.gebo.llms.anthropic.model.GAnthropicChatModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import io.micrometer.observation.ObservationRegistry;
import jakarta.el.MethodNotFoundException;
import lombok.AllArgsConstructor;

/**
 * Service for configuring and creating Anthropic chat models. AI generated
 * comments This service is only enabled if the anthropicEnabled property is set
 * to true.
 */
@Service
@AllArgsConstructor
public class AnthropicChatModelConfigurationSupportService
		implements IGChatModelConfigurationSupportService<GAnthropicChatModelChoice, GAnthropicChatModelConfig> {

	private static final Logger LOGGER = LoggerFactory.getLogger(AnthropicChatModelConfigurationSupportService.class);

	/**
	 * Static definition of the Anthropic model type
	 */
	static final GChatModelType type = new GChatModelType();
	static {
		type.setCode("chat-anthropic");
		type.setDescription("Chat models hosted on Anthropic");
		type.setModelConfigurationClass(GAnthropicChatModelConfig.class.getName());
		type.setProviderId("anthropic");
		type.setProviderName("Anthropic");
	}

	/**
	 * Service for looking up available Anthropic models
	 */
	final AnthropicModelsLookupService modelsService;

	/**
	 * List of available chat model choices
	 */
	static final List<GBaseChatModelChoice> choices = List.of();

	/**
	 * Service for accessing secrets like API keys
	 */
	/**
	 * Repository for tools/functions that can be called by the models
	 */
	final IGToolCallbackSourceRepositoryPattern functionsRepo;

	/**
	 * Factory for obtaining service clients providers
	 */
	final IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;

	final ModelRuntimeConfigureHandler configureHandler;
	final IGDocumentContentRendererProvider documentContentRenderProvider;

	final IChatModelUsageAdvisorFactory usageAdvisorFactory;
	final ObservationRegistry observationRegistry;
	/** The library the parameter rules of the chat models are read from. */
	final IGModelsLibraryDao modelsLibrary;

	/**
	 * Inner class that implements the configurable chat model for Anthropic
	 */
	class AnthropicConfigurableChatModel
			extends GAbstractConfigurableChatModel<GAnthropicChatModelConfig, AnthropicChatModel> {

		@Override
		public GModelCarriedMediaTypes getCarriedMediaTypes() {
			return carriedMediaTypes(getConfig() != null && getConfig().getChoosedModel() != null
					? getConfig().getChoosedModel().getCode()
					: null);
		}

		public AnthropicConfigurableChatModel(IGDocumentContentRendererProvider rendererFactory,
				IGToolCallbackSourceRepositoryPattern toolCallbacksRepository,
				IChatModelUsageAdvisorFactory usageAdvisorFactory, ObservationRegistry observationRegistry, IGModelsLibraryDao modelsLibrary) {
			super(rendererFactory, toolCallbacksRepository, usageAdvisorFactory, observationRegistry, modelsLibrary);
		}

		/**
		 * Configures an Anthropic chat model based on the provided configuration
		 * 
		 * @param config The Anthropic configuration
		 * @param type   The type of chat model
		 * @return A configured AnthropicChatModel instance
		 * @throws LLMConfigException If configuration fails
		 */
		@Override
		protected AnthropicChatModel configureModel(GAnthropicChatModelConfig config, GChatModelType type)
				throws LLMConfigException {
			String apiKey = modelsService.resolveApiKey(config);

			// Get the client providers for making API calls
			IGLlmsServiceClientsProvider clientsProvider = serviceClientsProviderFactory.get(getCode());

			// Configure Anthropic chat options (apiKey lives in options in Spring AI 2.0)
			Builder builder = AnthropicChatOptions.builder();
			builder.apiKey(apiKey);
			builder.timeout(AnthropicClientCustomizer.requestTimeout(clientsProvider));
			// Anthropic requires max_tokens on every request: without a configured value it was
			// Spring AI's 4096, which the always on thinking of the current models eats into,
			// cutting long answers. The default is a share of the model's context window.
			Integer maxTokens = GAbstractConfigurableChatModel.maxGeneratedTokensOf(config);
			if (maxTokens != null) {
				builder.maxTokens(maxTokens);
			}
			if (config.getChoosedModel() != null) {
				builder = builder.model(config.getChoosedModel().getCode());
			}
			// No sampling parameter is sent: the current Claude models removed temperature and
			// top_p (a request carrying them is a 400), the depth of an answer is steered by
			// the thinking effort instead.
			if (config.getBaseUrl() != null && !config.getBaseUrl().isBlank()) {
				builder = builder.baseUrl(config.getBaseUrl());
			}

			// Claude expresses thinking in two generations of api, and which one a model
			// takes is not negotiable: sending the wrong one is a failed call (a 400) rather
			// than a degraded answer.
			// - the current models let the model decide adaptively and take the depth as an
			//   effort level. They reject a token budget outright.
			// - the older ones (4.5 and earlier) know neither adaptive nor effort: they want
			//   an explicit budget in tokens, which has to be at least 1024 and stay below
			//   maxTokens - a pair we cannot derive when no generation cap is configured, so
			//   those models keep the provider default.
			// Which one a model takes, and which effort levels it accepts, is read from the
			// Models API capabilities; the model code is the fallback when they are unknown.
			// An option left unset (or Automatic) asks a model taking adaptive thinking for
			// adaptive thinking with no effort: what the current models run when thinking is
			// omitted, its text shown (they omit it by default).
			{
				String modelCode = config.getChoosedModel() != null ? config.getChoosedModel().getCode() : null;
				AnthropicThinkingSupport support = config.getChoosedModel() != null
						? AnthropicThinkingSupport.readFrom(config.getChoosedModel().getModelDetails())
						: null;
				if (support == null && modelCode != null) {
					support = modelsService.getThinkingSupport(apiKey, config.getBaseUrl(), modelCode);
				}
				ThinkingRequest thinking = thinkingFor(config.getThinking(), support, modelCode, parameterRules);
				if (thinking == null && config.getThinking() != null) {
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Chat model {} asks for thinking {} but {} cannot express it: the model is left"
								+ " at the provider default", config.getCode(), config.getThinking(), modelCode);
					}
				} else if (thinking != null) {
					// the thinking summarized: the current models omit its text by default, and
					// the user is shown the thinking as it comes
					if (thinking.disabled()) {
						builder = builder.thinkingDisabled();
					} else if (thinking.effort() != null) {
						builder = builder.thinkingAdaptive(ThinkingConfigAdaptive.Display.SUMMARIZED)
								.effort(thinking.effort());
					} else {
						builder = builder.thinkingAdaptive(ThinkingConfigAdaptive.Display.SUMMARIZED);
					}
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Chat model {} ({}) configured with thinking {} as {}", config.getCode(), modelCode,
								config.getThinking(), thinking);
					}
				}
			}

			// Add any enabled functions/tools
			List<ToolCallback> functions = new ArrayList<ToolCallback>();
			if (!toolNames.isEmpty()) {
				functions = functionsRepo.getTools((toolNames));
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
			AnthropicChatOptions anthropicChatOptions = builder.build();

			// Create the final AnthropicChatModel using the builder pattern (Spring AI 2.0)
			AnthropicChatModel model = AnthropicChatModel.builder()
					.options(anthropicChatOptions)
					.observationRegistry(observationRegistry)
					.httpClientBuilderCustomizer(AnthropicClientCustomizer.from(clientsProvider))
					.build();
			return model;
		}

		// Claude's thinking is read the way of every provider since Spring AI 2.1: the
		// reasoning parts of the one generation of a call, of each streamed chunk (its
		// thinking_delta as it comes, ahead of the answer). The HTTP tap and the reordering
		// of the thinking generations Spring AI 2.0 made necessary are gone with it.

		@Override
		protected IGConfigurableChatModel cloneMeWithInjection() {
			AnthropicConfigurableChatModel anthropicChatModel = new AnthropicConfigurableChatModel(rendererFactory,
					toolCallbacksRepository, usageAdvisorFactory, observationRegistry, modelsLibrary);
			return anthropicChatModel;
		}
	}

	/**
	 * Returns the type of chat model this service supports
	 * 
	 * @return The Anthropic chat model type
	 */
	@Override
	public GChatModelType getType() {
		return type;
	}

	/**
	 * Creates a configurable chat model using the provided configuration
	 * 
	 * @param config The Anthropic configuration
	 * @return A configurable chat model instance
	 * @throws LLMConfigException If creation fails
	 */
	@Override
	public IGConfigurableChatModel<GAnthropicChatModelConfig> create(GAnthropicChatModelConfig config)
			throws LLMConfigException {
		AnthropicConfigurableChatModel model = new AnthropicConfigurableChatModel(this.documentContentRenderProvider,
				functionsRepo, usageAdvisorFactory, observationRegistry, modelsLibrary);
		model.initialize(config, type);
		return model;
	}

	/**
	 * Retrieves available model choices for Anthropic
	 * 
	 * @param config The configuration to use for lookup
	 * @return Operation status containing list of available model choices
	 */
	@Override
	public OperationStatus<List<GAnthropicChatModelChoice>> getModelChoices(GAnthropicChatModelConfig config) {
		return modelsService.getChatModels(config);
	}

	/**
	 * Creates a base configuration for the specified preset model
	 * 
	 * @param presetModel The preset model identifier
	 * @return Base configuration
	 * @throws MethodNotFoundException This method is not implemented for Anthropic
	 */
	@Override
	public GAnthropicChatModelConfig createBaseConfiguration(String presetModel) {
		GAnthropicChatModelConfig clean = new GAnthropicChatModelConfig();
		clean.setModelTypeCode(getType().getCode());
		clean.setChoosedModel(new GAnthropicChatModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("chat model " + presetModel);
		clean.setDescription("Anthropic AI chat model " + presetModel);
		clean.setModelTypeCode(getType().getCode());
		return clean;

	}

	@Override
	public OperationStatus<GAnthropicChatModelConfig> insertAndConfigure(GAnthropicChatModelConfig config)
			throws GeboPersistenceException, LLMConfigException {

		return configureHandler.insertAndConfigure(config, type);
	}

	/**
	 * What a configured thinking option becomes in a request: thinking turned off, or
	 * adaptive thinking with an optional effort level.
	 */
	record ThinkingRequest(boolean disabled, OutputConfig.Effort effort) {
	}

	/**
	 * The thinking a request asks for an option, as {@link #thinkingRequest} maps it, and
	 * without the Models API's word no thinking is sent as disabled only to a model the
	 * parameter rules do not list without "none": the current models refuse disabled with
	 * a 400, and left at their default they think adaptively. What configureModel sends,
	 * and what the editors are told.
	 *
	 * @param rules the model's parameter rules, may be null
	 */
	static ThinkingRequest thinkingFor(ChatModelThinkingOption option, AnthropicThinkingSupport support,
			String modelCode, ModelParameterRules rules) {
		if (support == null && option == ChatModelThinkingOption.NO_THINKING && rules != null && rules.knowsEfforts()
				&& !rules.acceptsEffort(ModelParameterRules.NO_REASONING_EFFORT)) {
			option = null;
		}
		return thinkingRequest(option, support, modelCode);
	}

	/** How a thinking request reads in the editors, null when nothing is asked. */
	static String describe(ThinkingRequest thinking) {
		if (thinking == null)
			return null;
		if (thinking.disabled())
			return "thinking disabled";
		return thinking.effort() != null ? "adaptive thinking, effort " + thinking.effort().asString()
				: "adaptive thinking";
	}

	/**
	 * No sampling parameter is ever sent (configureModel); the thinking as
	 * {@link #thinkingFor} asks it, from the Models API capabilities the chosen model
	 * carries, else the models library's rules.
	 */
	@Override
	public GChatModelParametersSupport parametersSupport(String modelCode, ModelMetaInfo metaInfos,
			Map<String, Object> modelDetails) {
		final String providerId = type.getProviderId();
		final ModelParameterRules rules = modelsLibrary != null && modelCode != null
				? modelsLibrary.findParameterRules(providerId, modelCode)
				: null;
		final AnthropicThinkingSupport support = AnthropicThinkingSupport.readFrom(modelDetails);
		final GChatModelParametersSupport parameters = GChatModelParametersSupport.of(providerId, modelCode, rules,
				null, null, true, option -> describe(thinkingFor(option, support, modelCode, rules)));
		parameters.setTemperature(new GSamplingParameterSupport(GSamplingAvailability.NEVER));
		parameters.setTopP(new GSamplingParameterSupport(GSamplingAvailability.NEVER));
		parameters.getSources().add(support != null ? "Anthropic Models API capabilities of the model"
				: "the model code (no Models API capabilities on the choice)");
		return parameters;
	}

	/**
	 * Maps the thinking option of a configuration onto what the model accepts.
	 *
	 * An option left unset, or Automatic, is adaptive thinking with no effort on a model
	 * whose capabilities say it takes adaptive thinking: the current models run it when
	 * thinking is omitted (Opus 5.5 cannot leave it), and only asking for it lets their
	 * thinking text be shown. Without known capabilities it leaves the provider default.
	 *
	 * @param option    the configured option, null when unset
	 * @param support   the thinking the model accepts, from the Models API; null when
	 *                  unknown, the model code is then all there is to go by
	 * @param modelCode the configured model code
	 * @return the thinking to request, or null to leave the model at the provider
	 *         default
	 */
	static ThinkingRequest thinkingRequest(ChatModelThinkingOption option, AnthropicThinkingSupport support,
			String modelCode) {
		if (option == null || option == ChatModelThinkingOption.AUTO)
			return support != null && support.adaptive() ? new ThinkingRequest(false, null) : null;
		if (support == null) {
			if (isBudgetOnlyThinkingModel(modelCode))
				return null;
			return switch (option) {
			case NO_THINKING -> new ThinkingRequest(true, null);
			case LOW_THINKING -> new ThinkingRequest(false, OutputConfig.Effort.LOW);
			case MEDIUM_THINKING -> new ThinkingRequest(false, OutputConfig.Effort.MEDIUM);
			// Our HIGH_THINKING is labelled "maximum thinking" in the admin screens, so it
			// reaches for the top of claude's scale rather than for HIGH, which is merely
			// what a request gets when it asks for nothing.
			case HIGH_THINKING -> new ThinkingRequest(false, OutputConfig.Effort.MAX);
			default -> null;
			};
		}
		switch (option) {
		case NO_THINKING:
			return support.disabled() ? new ThinkingRequest(true, null) : null;
		case LOW_THINKING:
		case MEDIUM_THINKING:
		case HIGH_THINKING:
			if (!support.adaptive())
				return null;
			return new ThinkingRequest(false, effortFor(option, support));
		default:
			return null;
		}
	}

	/**
	 * The effort level for an option, among the ones the model accepts: low and medium
	 * as asked, maximum thinking as the highest level the model has. Null when the
	 * model takes no effort, or not the one asked: adaptive thinking alone then lets
	 * the model choose.
	 */
	private static OutputConfig.Effort effortFor(ChatModelThinkingOption option, AnthropicThinkingSupport support) {
		switch (option) {
		case LOW_THINKING:
			return support.acceptsEffort("low") ? OutputConfig.Effort.LOW : null;
		case MEDIUM_THINKING:
			return support.acceptsEffort("medium") ? OutputConfig.Effort.MEDIUM : null;
		case HIGH_THINKING: {
			List<String> scale = AnthropicThinkingSupport.EFFORT_SCALE;
			for (int i = scale.size() - 1; i >= 0; i--) {
				if (support.acceptsEffort(scale.get(i)))
					return OutputConfig.Effort.of(scale.get(i));
			}
			return null;
		}
		default:
			return null;
		}
	}

	/**
	 * Whether the model configures its thinking by a token budget rather than by the
	 * adaptive mode and an effort level, judged from its code alone.
	 *
	 * <p>
	 * Only used when the Models API capabilities of the model are unknown. The claude
	 * 4.5 generation and everything before it knows neither adaptive thinking nor an
	 * effort level and answers both with a 400; the generations after it answer a token
	 * budget the same way. The test names the older ones: a model this code has never
	 * heard of is taken as one of the newer ones, which is the direction releases move
	 * in.
	 * </p>
	 *
	 * @param modelCode the configured model code, null when none is chosen yet
	 * @return true when the model takes a token budget
	 */
	static boolean isBudgetOnlyThinkingModel(String modelCode) {
		if (modelCode == null || modelCode.isBlank())
			return false;
		String code = modelCode.toLowerCase();
		return code.contains("-4-5") || code.contains("-4.5") || code.contains("claude-3");
	}

	/**
	 * Spring AI's Anthropic chat model carries four picture types and PDF, and raises
	 * "Unsupported media type" on any other (AnthropicChatModel, 2.1.0-RC2).
	 */
	@Override
	public GModelCarriedMediaTypes carriedMediaTypes(String modelCode) {
		return GModelCarriedMediaTypes.none().images("image/png", "image/jpeg", "image/gif", "image/webp")
				.documents("application/pdf");
	}
}
