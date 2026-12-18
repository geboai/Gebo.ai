/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.lang.ref.Cleaner;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.chat.Models;
import com.qxotic.jinfer.spring.ai.JinferChatModel;
import com.qxotic.jinfer.spring.ai.JinferChatOptions;

import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption;
import ai.gebo.llms.abstraction.layer.model.GChatModelParametersSupport;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.abstraction.layer.model.GModelCarriedMediaTypes;
import ai.gebo.llms.abstraction.layer.model.GModelInputModality;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IChatModelUsageAdvisorFactory;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGModelChoiceMetaInfoEnricherService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.jinfer.config.JinferCatalog;
import ai.gebo.llms.jinfer.model.GJinferChatModelChoice;
import ai.gebo.llms.jinfer.model.GJinferChatModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import ai.gebo.llms.models.metainfos.ModelMetaInfo;
import ai.gebo.llms.models.metainfos.ModelParameterRules;
import ai.gebo.model.OperationStatus;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;

/**
 * Chat models Gebo.ai runs itself through jinfer, from GGUF files in the local models folder.
 * Every configuration of one model file and engine settings shares one pool of pipelines over the
 * same loaded weights ({@link JinferPipelines}); a configuration only adds its own default options.
 */
@Service
@AllArgsConstructor
public class JinferChatModelConfigurationSupportService
		implements IGChatModelConfigurationSupportService<GJinferChatModelChoice, GJinferChatModelConfig> {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferChatModelConfigurationSupportService.class);
	/** the context jinfer gives a conversation when none is configured: min(4096, the model's) */
	static final int JINFER_DEFAULT_CONTEXT = 4096;
	/** the picture formats jinfer decodes without ffmpeg (ImageIO) */
	static final String[] IMAGE_TYPES = { "image/png", "image/jpeg", "image/gif", "image/bmp" };
	/** the sound formats jinfer decodes without ffmpeg (javax.sound) */
	static final String[] AUDIO_TYPES = { "audio/wav", "audio/x-wav", "audio/wave" };
	/** the capability of the companion that lets a chat model read media (the multimodal projector) */
	static final String MEDIA = "media";

	static final GChatModelType type = new GChatModelType();
	static {
		type.setCode("chat-jinfer");
		type.setDescription("Jinfer: chat models Gebo.ai runs itself (in-process, no external server)");
		type.setModelConfigurationClass(GJinferChatModelConfig.class.getName());
		type.setProviderId(JinferModelSupport.PROVIDER_ID);
		type.setProviderName(JinferModelSupport.PROVIDER_NAME);
	}

	/** The engine settings a pool of chat pipelines is built with. */
	record ChatPipelineSettings(String modelName, Integer contextCapacity, Integer retainedSessions,
			Integer speculationDepth) {
	}

	final JinferModelSupport support;
	final IGToolCallbackSourceRepositoryPattern functionsRepo;
	final IGModelChoiceMetaInfoEnricherService choiceEnricher;
	final ModelRuntimeConfigureHandler configureHandler;
	final IGDocumentContentRendererProvider documentContentRenderProvider;
	final IChatModelUsageAdvisorFactory usageAdvisorFactory;
	final ObservationRegistry observationRegistry;
	final IGModelsLibraryDao modelsLibrary;

	class JinferConfigurableChatModel extends GAbstractConfigurableChatModel<GJinferChatModelConfig, JinferOptionsChatModel> {
		/** the leases this model holds: two per configuration (its model and its chat client's) */
		private final List<Cleaner.Cleanable> leases = new ArrayList<>();
		/** the context capacity the pipelines really get, resolved against the loaded model */
		private volatile Integer contextWindow = null;
		/** whether the pipelines load a media companion (a projector): named, or found next to the model */
		private volatile boolean media = false;

		JinferConfigurableChatModel(IGDocumentContentRendererProvider rendererFactory,
				IGToolCallbackSourceRepositoryPattern toolCallbacksRepository,
				IChatModelUsageAdvisorFactory usageAdvisorFactory, ObservationRegistry observationRegistry,
				IGModelsLibraryDao modelsLibrary) {
			super(rendererFactory, toolCallbacksRepository, usageAdvisorFactory, observationRegistry, modelsLibrary);
		}

		@Override
		public void initialize(GJinferChatModelConfig config, GChatModelType type) throws LLMConfigException {
			final List<Cleaner.Cleanable> previous = takeLeases();
			boolean done = false;
			try {
				super.initialize(config, type);
				done = true;
			} finally {
				// the previous pipelines are released once the new ones hold theirs: a pool that
				// stays the same is not closed and built again
				previous.forEach(Cleaner.Cleanable::clean);
				if (!done) {
					takeLeases().forEach(Cleaner.Cleanable::clean);
				}
			}
		}

		private synchronized List<Cleaner.Cleanable> takeLeases() {
			final List<Cleaner.Cleanable> taken = new ArrayList<>(leases);
			leases.clear();
			return taken;
		}

		@Override
		protected JinferOptionsChatModel configureModel(GJinferChatModelConfig config, GChatModelType type)
				throws LLMConfigException {
			final String modelName = support.modelRef(config);
			final Integer contextCapacity = contextCapacityOf(config);
			final ChatPipelineSettings settings = new ChatPipelineSettings(modelName, contextCapacity,
					config.getRetainedSessions(), config.getSpeculationDepth());
			final JinferPipelines.Spec spec = support.spec(config, "chat", settings);
			media = spec.companions().containsKey(MEDIA);
			final JinferPipelines.Lease<JinferChatModel> lease = support.pipelines().acquire(
					"chat model " + JinferModelSupport.nameOf(config), spec, Models::load, loaded -> {
						final JinferChatModel.Builder builder = JinferChatModel.builder().model(loaded)
								.modelName(modelName);
						if (contextCapacity != null) {
							builder.contextCapacity(contextCapacity);
						}
						if (settings.retainedSessions() != null) {
							builder.retainedSessions(settings.retainedSessions());
						}
						if (settings.speculationDepth() != null) {
							builder.speculationDepth(settings.speculationDepth());
						}
						if (observationRegistry != null) {
							builder.observationRegistry(observationRegistry);
						}
						return builder.build();
					}, false);
			final JinferOptionsChatModel model = new JinferOptionsChatModel(lease, modelName, defaultOptions(config));
			synchronized (this) {
				leases.add(support.pipelines().releaseWhenUnreachable(model, lease));
			}
			contextWindow = resolvedContext(contextCapacity, lease.weights());
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer chat model " + config.getCode() + " configured on " + modelName
						+ " (context capacity " + contextCapacity + ", up to " + lease.parallelism()
						+ " requests at once)");
			}
			return model;
		}

		private JinferChatOptions defaultOptions(GJinferChatModelConfig config) {
			final JinferChatOptions.Builder options = JinferChatOptions.builder();
			if (config.getTemperature() != null) {
				options.temperature(config.getTemperature());
			}
			if (config.getTopP() != null && config.getTopP() > 0) {
				options.topP(config.getTopP());
			}
			if (config.getTopK() != null && config.getTopK() > 0) {
				options.topK(config.getTopK());
			}
			if (config.getMinP() != null && config.getMinP() > 0) {
				options.minP(config.getMinP());
			}
			if (config.getSeed() != null) {
				options.seed(config.getSeed());
			}
			final Boolean thinking = thinkingOf(config.getThinking());
			if (thinking != null) {
				options.thinking(thinking);
			}
			if (config.getMaxReasoningTokens() != null && config.getMaxReasoningTokens() > 0) {
				options.maxReasoningTokens(config.getMaxReasoningTokens());
			}
			final Integer maxGeneratedTokens = GAbstractConfigurableChatModel.maxGeneratedTokensOf(config);
			if (maxGeneratedTokens != null) {
				options.maxTokens(maxGeneratedTokens);
			}
			if (!toolNames.isEmpty()) {
				final List<ToolCallback> functions = functionsRepo.getTools(toolNames);
				if (functions != null && !functions.isEmpty()) {
					options.toolCallbacks(functions);
				} else {
					logToolsNotRegistered(LOGGER, config.getCode(), functions);
				}
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer chat model " + config.getCode() + " defaults: temperature=" + config.getTemperature()
						+ " topP=" + config.getTopP() + " topK=" + config.getTopK() + " minP=" + config.getMinP()
						+ " thinking=" + thinking + " maxTokens=" + maxGeneratedTokens + " tools=" + toolNames);
			}
			return options.build();
		}

		@Override
		public void delete() throws LLMConfigException {
			takeLeases().forEach(Cleaner.Cleanable::clean);
			super.delete();
		}

		@Override
		public boolean isSupportsFunctionsCall() {
			return true;
		}

		/** The window a conversation runs in is the pipelines' context capacity. */
		@Override
		protected Integer knownContextLength() {
			final Integer window = contextWindow;
			if (window != null) {
				return GAbstractConfigurableChatModel.usableContextWindow(window, getConfig());
			}
			final Integer capacity = getConfig() != null ? contextCapacityOf(getConfig()) : null;
			return GAbstractConfigurableChatModel.usableContextWindow(
					capacity != null && capacity > 0 ? capacity : JINFER_DEFAULT_CONTEXT, getConfig());
		}

		@Override
		public GModelCarriedMediaTypes getCarriedMediaTypes() {
			return carriedMediaTypes(getConfig(), media);
		}

		@Override
		protected IGConfigurableChatModel cloneMeWithInjection() {
			return new JinferConfigurableChatModel(rendererFactory, toolCallbacksRepository, usageAdvisorFactory,
					observationRegistry, modelsLibrary);
		}
	}

	/**
	 * The context capacity the pipelines get, as jinfer resolves it: -1 is the model's maximum, a
	 * capacity not set is the smaller of {@link #JINFER_DEFAULT_CONTEXT} and the model's maximum, any
	 * other is itself (jinfer refuses one past the model's). Null when the weights do not say their
	 * maximum.
	 */
	static Integer resolvedContext(Integer contextCapacity, Object weights) {
		Integer max = null;
		if (weights instanceof com.qxotic.jinfer.chat.LoadedModel<?> loaded && loaded.model() != null
				&& loaded.model().configuration() != null) {
			max = loaded.model().configuration().maxContextLength();
		}
		final Integer resolved;
		if (contextCapacity != null && contextCapacity > 0) {
			resolved = contextCapacity;
		} else if (max == null || max <= 0) {
			resolved = contextCapacity == null || contextCapacity == 0 ? JINFER_DEFAULT_CONTEXT : null;
		} else if (contextCapacity != null && contextCapacity == -1) {
			resolved = max;
		} else {
			resolved = Math.min(JINFER_DEFAULT_CONTEXT, max);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer chat context: configured " + contextCapacity + ", model maximum " + max
					+ ", resolved " + resolved);
		}
		return resolved;
	}

	/** The context capacity: the jinfer setting, else the configuration's context length. */
	static Integer contextCapacityOf(GJinferChatModelConfig config) {
		if (config.getContextCapacity() != null && config.getContextCapacity() != 0) {
			return config.getContextCapacity();
		}
		if (config.getContextLength() != null && config.getContextLength() > 0) {
			return config.getContextLength();
		}
		return null;
	}

	/** jinfer's thinking switch for a thinking option: null leaves the model's default. */
	static Boolean thinkingOf(ChatModelThinkingOption option) {
		if (option == null || option == ChatModelThinkingOption.AUTO) {
			return null;
		}
		return option != ChatModelThinkingOption.NO_THINKING;
	}

	/**
	 * Media reach a jinfer chat model only through its media companion (the projector): pictures
	 * then, and sound when the model is known to hear (its input modalities), in the formats
	 * jinfer decodes without ffmpeg. Video is not carried: jinfer reads it from a file path.
	 */
	static GModelCarriedMediaTypes carriedMediaTypes(GJinferChatModelConfig config, boolean mediaLoaded) {
		final boolean named = config != null && config.getCompanions() != null && config.getCompanions().get(MEDIA) != null;
		if (config == null || !named && !mediaLoaded) {
			return GModelCarriedMediaTypes.none();
		}
		final GModelCarriedMediaTypes types = GModelCarriedMediaTypes.none().images(IMAGE_TYPES);
		final List<GModelInputModality> modalities = IGChatModelConfigurationSupportService
				.inputModalitiesOf(config.getChoosedModel());
		if (modalities != null && modalities.contains(GModelInputModality.AUDIO)) {
			types.audio(AUDIO_TYPES);
		}
		return types;
	}

	@Override
	public GModelCarriedMediaTypes carriedMediaTypes(String modelCode) {
		final JinferCatalog.JinferCatalogEntry entry = support.catalog().find(modelCode);
		if (entry != null && entry.getCompanions() != null && entry.getCompanions().get(MEDIA) != null) {
			return GModelCarriedMediaTypes.none().images(IMAGE_TYPES);
		}
		// a model of no catalog entry reads pictures when a projector was downloaded next to it
		final boolean found = support.store().findCached(JinferModelKind.CHAT, modelCode)
				.flatMap(model -> support.companions().localCompanion(JinferModelKind.CHAT, model, MEDIA)).isPresent();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer chat model " + modelCode + (found ? " has" : " has no") + " media companion next to it");
		}
		return found ? GModelCarriedMediaTypes.none().images(IMAGE_TYPES) : GModelCarriedMediaTypes.none();
	}

	@Override
	public GChatModelType getType() {
		return type;
	}

	@Override
	public IGConfigurableChatModel<GJinferChatModelConfig> create(GJinferChatModelConfig config)
			throws LLMConfigException {
		final JinferConfigurableChatModel model = new JinferConfigurableChatModel(documentContentRenderProvider,
				functionsRepo, usageAdvisorFactory, observationRegistry, modelsLibrary);
		model.initialize(config, type);
		return model;
	}

	@Override
	public OperationStatus<List<GJinferChatModelChoice>> getModelChoices(GJinferChatModelConfig config) {
		final List<GJinferChatModelChoice> choices = support.choices(JinferModelKind.CHAT, GJinferChatModelChoice::new,
				config);
		for (GJinferChatModelChoice choice : choices) {
			choice.setSupportsFunctionCalls(true);
		}
		choiceEnricher.enrichChatModelMetaInfos(JinferModelSupport.PROVIDER_ID, choices, (choice) -> new ModelMetaInfo());
		return OperationStatus.of(choices);
	}

	@Override
	public GJinferChatModelConfig createBaseConfiguration(String presetModel) {
		final GJinferChatModelConfig clean = new GJinferChatModelConfig();
		clean.setModelTypeCode(type.getCode());
		clean.setChoosedModel(new GJinferChatModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("chat model " + presetModel);
		clean.getChoosedModel().setSupportsFunctionCalls(true);
		clean.setDescription("Jinfer chat model " + presetModel);
		support.preset(clean, presetModel);
		return clean;
	}

	@Override
	public OperationStatus<GJinferChatModelConfig> insertAndConfigure(GJinferChatModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}

	/** The sampling as the model's parameter rules let it go; thinking switched on or off. */
	@Override
	public GChatModelParametersSupport parametersSupport(String modelCode, ModelMetaInfo metaInfos,
			Map<String, Object> modelDetails) {
		final String providerId = type.getProviderId();
		final ModelParameterRules rules = modelsLibrary != null && modelCode != null
				? modelsLibrary.findParameterRules(providerId, modelCode)
				: null;
		return GChatModelParametersSupport.of(providerId, modelCode, rules,
				modelsLibrary != null ? modelsLibrary.findTemperatureRange(providerId, modelCode) : null,
				modelsLibrary != null ? modelsLibrary.findTopPRange(providerId, modelCode) : null, true, option -> {
					final Boolean thinking = thinkingOf(option);
					return thinking != null ? "thinking: " + thinking : null;
				});
	}
}
