/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.abstraction.layer.services.impl;

import java.util.ArrayList;
import java.util.List;
import ai.gebo.llms.abstraction.layer.services.GChatModelInputModalitiesResolver;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.GModelInputModality;
import java.util.Set;
import java.util.LinkedHashSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.patterns.model.GModuleUseInfo;
import ai.gebo.architecture.patterns.model.GModuleUseInfo.MInfoType;
import ai.gebo.architecture.patterns.model.GModuleUseInfo.ModuleType;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.llms.abstraction.layer.cluster.GAbstractClusteredModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.cluster.GLlmModelClusterCategory;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGPromptContextProviders;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;

/**
 * AI generated comments Implementation of the
 * IGChatModelRuntimeConfigurationDao interface. Manages runtime configurations
 * of chat models. Handles dynamic initialization of chat models upon
 * application context refresh.
 */
@Component
@Scope("singleton")
public class GChatModelRuntimeConfigurationDaoImpl
		extends GAbstractClusteredModelRuntimeConfigurationDao<IGConfigurableChatModel, GBaseChatModelConfig>
		implements IGChatModelRuntimeConfigurationDao {

	@Override
	protected GLlmModelClusterCategory getClusterCategory() {
		return GLlmModelClusterCategory.CHAT;
	}

	// Logger instance for this class
	static Logger LOGGER = LoggerFactory.getLogger(GChatModelRuntimeConfigurationDaoImpl.class);
	// ObjectMapper instance for JSON processing
	static ObjectMapper mapper = new ObjectMapper();

	@Autowired
	IGChatModelConfigurationSupportServiceRepositoryPattern supportRepoPattern;

	@Autowired
	IGPersistentObjectManager persistentObjectManager;

	/** Fills the placeholders of the prompts of every model registered here; looked up late, it may not exist. */
	@Autowired(required = false)
	ObjectProvider<IGPromptContextProviders> promptContextProviders;

	/** Every model registered here fills its prompts with the providers of the application. */
	private void attachPromptContextProviders(IGConfigurableChatModel element) {
		final IGPromptContextProviders providers = promptContextProviders != null
				? promptContextProviders.getIfAvailable()
				: null;
		if (providers != null && element instanceof GAbstractConfigurableChatModel model) {
			model.setPromptContextProviders(providers);
		}
	}

	/** Tells of the files a provider refused to the models registered here; looked up late, it may not exist. */
	@Autowired(required = false)
	ObjectProvider<RefusedFilesNotifier> refusedFilesNotifier;

	/** Every model registered here tells of the files its provider refuses. */
	private void attachRefusedFilesNotifier(IGConfigurableChatModel element) {
		final RefusedFilesNotifier notifier = refusedFilesNotifier != null ? refusedFilesNotifier.getIfAvailable()
				: null;
		if (notifier != null && element instanceof GAbstractConfigurableChatModel model) {
			model.setRefusedFilesNotifier(notifier);
		}
	}

	/**
	 * Default constructor initializing the base class with an empty list.
	 */
	public GChatModelRuntimeConfigurationDaoImpl() {
		super(new ArrayList(), null);
	}

	/**
	 * Find a chat model configuration by its unique code.
	 * 
	 * @param code The unique code identifying the chat model configuration.
	 * @return The chat model configuration associated with the provided code.
	 */
	@Override
	public IGConfigurableChatModel findByCode(String code) {

		return this.findByPredicate(x -> {
			return x.getCode() != null && code != null && x.getCode().equals(code);
		});
	}

	/**
	 * Initializes chat models dynamically. Invoked once this DAO's own
	 * application context finishes refreshing.
	 */
	@Override
	protected void initializeRuntimeModels() {
		LOGGER.info("Begin initializing chat models dinamically");
		try {
			// Retrieve all configurations extending GBaseChatModelConfig
			List<GBaseChatModelConfig> configs = persistentObjectManager
					.findAllExtendingType(GBaseChatModelConfig.class);
			for (GBaseChatModelConfig config : configs) {
				try {
					this.addRuntimeByConfig(config);
				} catch (Throwable e) {
					// A single model that cannot be allocated (revoked key, provider down, stale
					// configuration) must never keep the whole application from starting: report
					// it and carry on with the remaining models.
					LOGGER.error("Cannot initialize the chat model with code=>" + config.getCode(), e);
				}
			}
		} catch (GeboPersistenceException e) {
			LOGGER.error("Cannot read the chat models configuration", e);
		}

		LOGGER.info("End initializing chat models dinamically");
	}

	/** What a chosen model accepts as its metadata or the library tell; looked up late, it may not exist. */
	@Autowired(required = false)
	ObjectProvider<GChatModelInputModalitiesResolver> inputModalitiesResolver;

	/**
	 * A model that heard the recording accepts audio, whatever is published about it: its
	 * configuration says so, unless someone set by hand what the model accepts.
	 */
	@Override
	protected void voiceChecked(GBaseChatModelConfig config, boolean added) {
		if (config.getVoiceCheck() == null || config.getVoiceCheck().getOutcome() != GModelVoiceCheck.Outcome.PASSED) {
			return;
		}
		final GChatModelInputModalitiesResolver resolver = inputModalitiesResolver != null
				? inputModalitiesResolver.getIfAvailable()
				: null;
		final List<GModelInputModality> published = resolver != null
				? resolver.of(config.getModelTypeCode(), config.getChoosedModel())
				: null;
		final Set<GModelInputModality> known = new LinkedHashSet<>(
				published != null ? published : List.of(GModelInputModality.TEXT));
		final List<GModelInputModality> declared = config.getInputModalities();
		if (declared == null || declared.isEmpty()
				|| published != null && known.equals(new LinkedHashSet<>(declared))) {
			known.add(GModelInputModality.AUDIO);
			config.setInputModalities(new ArrayList<>(known));
		}
	}

	/**
	 * Add a chat model to the static configurations list.
	 * 
	 * @param element The chat model to be added.
	 */
	@Override
	public void add(IGConfigurableChatModel element) {
		attachProviderDealPricing(element);
		attachPromptContextProviders(element);
		attachRefusedFilesNotifier(element);
		this.staticConfigs.add(element);
	}

	/**
	 * Add a chat model to runtime configurations based on the provided
	 * configuration. If the handler is not found, an exception is thrown.
	 * 
	 * @param config The configuration of the chat model.
	 * @throws LLMConfigException If the chat model configuration fails.
	 */
	@Override
	public void addRuntimeByConfig(GBaseChatModelConfig config) throws LLMConfigException {
		IGChatModelConfigurationSupportService handler = supportRepoPattern.findImplementation(x -> {
			return x.getType().getCode().equals(config.getModelTypeCode());
		});
		if (handler == null) {
			LOGGER.error("Received in configuration a chat model with type=>" + config.getModelTypeCode()
					+ " that is not found");
			throw new LLMConfigException("Cannot find handler for code=>" + config.getModelTypeCode());
		} else {
			try {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Initializing chatModel with configuration:" + mapper.writeValueAsString(config));
				}
			} catch (JacksonException e) {
				// Log parsing exception if necessary
			}
			IGConfigurableChatModel chatModel = handler.create(config);
			attachPromptContextProviders(chatModel);
			attachRefusedFilesNotifier(chatModel);
			LOGGER.info("Initialized chatModel successfully");
			attachProviderDealPricing(chatModel);
			this.staticConfigs.add(chatModel);
		}
	}

	/**
	 * Delete a chat model configuration by its unique code.
	 * 
	 * @param code The unique code identifying the chat model configuration to be
	 *             deleted.
	 * @throws LLMConfigException If the chat model configuration cannot be found.
	 */
	@Override
	public void deleteByCode(String code) throws LLMConfigException {
		IGConfigurableChatModel item = this.findByCode(code);
		staticConfigs.remove(item);
		item.delete();
	}

	/**
	 * Retrieve usage information of modules.
	 * 
	 * @return A list of module usage information.
	 */
	@Override
	public List<GModuleUseInfo> getModuleUseInfo() {

		List<GModuleUseInfo> use = new ArrayList<GModuleUseInfo>();
		for (IGConfigurableChatModel igConfigurableChatModel : staticConfigs) {
			GModuleUseInfo useItem = new GModuleUseInfo();
			useItem.setModuleId(GStandardModulesConstraints.CORE_MODULE);
			useItem.setHandlerId(igConfigurableChatModel.getType().getCode());
			GBaseModelChoice choosedModel = (igConfigurableChatModel.getConfig()).getChoosedModel();
			String specsCode = choosedModel != null ? choosedModel.getCode() : null;
			useItem.setSpecsCode(specsCode);
			useItem.setUsed(true);
			useItem.setInfoType(MInfoType.SETUP);
			useItem.setModuleType(ModuleType.LLMS);
			use.add(useItem);
		}
		return use;
	}

	@Override
	public IGConfigurableChatModel findByUses(ChatModelsUses... graphExtraction) {
		if (graphExtraction != null) {
			for (ChatModelsUses chatModelsUses : graphExtraction) {
				IGConfigurableChatModel foundModel = findByPredicate(x -> {
					GBaseChatModelConfig chatMConfig = (GBaseChatModelConfig) x.getConfig();

					return chatMConfig.getForUses() != null && chatMConfig.getForUses().contains(chatModelsUses);
				});
				return foundModel;
			}
		}
		return null;
	}

	@Override
	public IGConfigurableChatModel findByUsesOrGetDefault(ChatModelsUses... graphExtraction) {
		IGConfigurableChatModel outValue = findByUses(graphExtraction);
		if (outValue == null)
			outValue = defaultHandler();
		return outValue;
	}

}