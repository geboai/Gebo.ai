/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.setup.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.crypting.services.IGeboCryptingService;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelType;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableImageModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableDecisionModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableRankerModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGImageModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGImageModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGImageModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGDecisionModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGDecisionModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGDecisionModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatProfileManagementService;
import ai.gebo.llms.setup.config.LLMSModelsPresets;
import ai.gebo.llms.setup.config.LLMSVendor;
import ai.gebo.llms.setup.config.LLMSVendorsSetupConfig;
import ai.gebo.llms.setup.config.ModelType;
import ai.gebo.llms.setup.model.ComponentLLMSStatus;
import ai.gebo.llms.setup.model.LLMAutoconfigureCreationData;
import ai.gebo.llms.setup.model.LLMCreateModelData;
import ai.gebo.llms.setup.model.LLMCredentialsCreationData;
import ai.gebo.llms.setup.model.LLMCredentialsVerificationData;
import ai.gebo.llms.setup.model.LLMExistingConfiguration;
import ai.gebo.llms.setup.model.LLMModelsLookupParameter;
import ai.gebo.llms.setup.model.LLMSModelsCreationResult;
import ai.gebo.llms.setup.model.LLMSModelsCreationResult.LLMUnresolvedModel;
import ai.gebo.llms.setup.model.LLMSSetupConfigurationData;
import ai.gebo.llms.setup.model.LLMSSetupConfigurationData.LLMSSetupConfiguration;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

/**
 * Service to handle fast setup for LLMS integration in Gebo platform. This
 * class contains methods for configuring chat and embedding models.
 * 
 * AI generated comments
 */
@Service
@AllArgsConstructor
public class GeboLLMSSetupService {
	/** What a chosen model accepts: its stored metadata, else the models library. */
	private final org.springframework.beans.factory.ObjectProvider<ai.gebo.llms.abstraction.layer.services.GChatModelInputModalitiesResolver> inputModalitiesResolver;
	/** Which system roles a model may hold, as the models library tells. */
	private final org.springframework.beans.factory.ObjectProvider<ai.gebo.llms.abstraction.layer.services.GChatModelRolesResolver> rolesResolver;
	private final IGSecurityService securityService;
	private final IGChatModelRuntimeConfigurationDao chatModelsConfigDao;
	private final IGChatModelConfigurationSupportServiceRepositoryPattern chatModelsSupportRepo;
	private final IGeboCryptingService cryptService;
	private final IGEmbeddingModelRuntimeConfigurationDao embeddingModelsConfigDao;
	private final IGEmbeddingModelConfigurationSupportServiceRepositoryPattern embedModelsSupportRepo;
	private final IGToolCallbackSourceRepositoryPattern functionsCallbackWrapper;
	private final IGPersistentObjectManager persistenceManager;
	private final IGeboSecretsAccessService secretService;
	private final IGChatProfileManagementService chatProfileManagementService;
	private final IGImageModelRuntimeConfigurationDao imageModelRuntimeDao;
	private final IGImageModelConfigurationSupportServiceRepositoryPattern imageModelsSupportRepo;
	private final IGRankerModelRuntimeConfigurationDao rankerModelsRuntimeDao;
	private final IGRankerModelConfigurationSupportServiceRepositoryPattern rankerModelsSupportRepo;
	private final IGDecisionModelRuntimeConfigurationDao decisionModelsRuntimeDao;
	private final IGDecisionModelConfigurationSupportServiceRepositoryPattern decisionModelsSupportRepo;
	private final IGTextToSpeechModelRuntimeConfigurationDao ttsModelsRuntimeDao;
	private final IGTextToSpeechModelConfigurationSupportServiceRepositoryPattern ttsModelsSupportRepo;
	private final IGTranscriptModelRuntimeConfigurationDao transcriptModelsRuntimeDao;
	private final IGTranscriptModelConfigurationSupportServiceRepositoryPattern transcriptModelsSupportRepo;
	private final LLMSVendorsSetupConfig vendorsSetupConfig;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;

	// Takes an already-created SecurityEvent (never calls newSecurityEvent()
	// itself) so newSecurityEvent()'s caller-stack capture points at the real
	// public API method, not at this shared helper.
	private void logLlmCredentialsEvent(SecurityEvent event, String action, String resourceId, String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.LLM_CONFIGURATION);
		event.setCategory(SecurityAuditTaxonomy.Category.LLM_CONFIGURATION);
		event.setAction(action);
		event.setResourceId(resourceId);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}
	// Sample text for testing embedding model configurations.
	private static final String embeddingText4Test = "By default, the length of the embedding vector will be 1536 for text-embedding-3-small or 3072 for text-embedding-3-large. You can reduce the dimensions of the embedding by passing in the dimensions parameter without the embedding losing its concept-representing properties. We go into more detail on embedding dimensions in the embedding use case section.";
	// Logger instance to log messages.
	private static final Logger LOGGER = org.slf4j.LoggerFactory.getLogger(GeboLLMSSetupService.class);

	/**
	 * Checks if the default language models (chat and embedding) are present.
	 *
	 * @return OperationStatus<Boolean> indicating the presence of default models.
	 */
	private OperationStatus<Boolean> checkLlmsDefaultModelsPresence() {
		IGConfigurableChatModel defaultChatModel = chatModelsConfigDao.defaultHandler();
		IGConfigurableEmbeddingModel defaultEmbeddingModel = embeddingModelsConfigDao.defaultHandler();
		OperationStatus<Boolean> value = null;
		if (defaultChatModel == null || defaultEmbeddingModel == null) {
			value = OperationStatus.of(false);
			value.getMessages().clear();
			value.getMessages().add(GUserMessage.warnMessage("LLMS default model not set",
					"The defaul llms model provider (openai chatgpt,google gemini or anthropic claude) is not set yet"));
		} else {
			value = OperationStatus.of(true);
			value.getMessages().clear();
			value.getMessages().add(GUserMessage.successMessage("LLMS default model set",
					"The defaul llms model provider  is not set"));
		}
		return value;
	}

	/**
	 * Lightweight snapshot of which model "kinds" already have a suitable model
	 * configured. Presence is default-based (a model flagged as default), except the
	 * internal-services and the architect chat slots which are identified by their declared uses. This is
	 * the single source of truth shared by {@link #getActualConfiguration()},
	 * {@link #getLLMSSetupStatus()} and the wizard-only creation guards, so the
	 * various entry points can never disagree on what is already set up.
	 */
	private static class ModelKindPresence {
		boolean defaultChat;
		boolean internalServicesChat;
		boolean architectChat;
		boolean embedding;
		boolean ranker;
		boolean images;
		boolean tts;
		boolean transcript;
		boolean decision;
		// The model code of the current default (or, for the chat service slot, the
		// internal-services model) of each kind, for display in the expert UI.
		String defaultChatCode;
		String internalServicesChatCode;
		String architectChatCode;
		String embeddingCode;
		String rankerCode;
		String imagesCode;
		String ttsCode;
		String transcriptCode;
		String decisionCode;
		// The provider (model type handler code, e.g. chatgpt-OpenAI / chatmodel-regolo.ai)
		// of each current default, so the expert UI can show which provider owns it.
		String defaultChatProviderId;
		String internalServicesChatProviderId;
		String architectChatProviderId;
		String embeddingProviderId;
		String rankerProviderId;
		String imagesProviderId;
		String ttsProviderId;
		String transcriptProviderId;
		String decisionProviderId;
	}

	private static String modelCodeOf(GBaseModelConfig config) {
		// Show the actual model (the chosen model code), never the internal config code.
		return config != null && config.getChoosedModel() != null ? config.getChoosedModel().getCode() : null;
	}

	/**
	 * Resolves the provider id of a configured model by mapping its handler (model
	 * type) code back to the vendor that declares it in the fast-setup library
	 * ({@code library.yml}), so the UI shows e.g. "nvidia" rather than the internal
	 * "chatmodel-nvidia" handler code. Falls back to the handler code if the model
	 * comes from a provider not present in the library.
	 */
	private String providerIdOf(GModelType type) {
		if (type == null || type.getCode() == null) {
			return null;
		}
		String handlerCode = type.getCode();
		for (LLMSVendor vendor : vendorsSetupConfig.getVendors()) {
			if (vendor.getPresets() == null) {
				continue;
			}
			for (LLMSModelsPresets preset : vendor.getPresets()) {
				if (handlerCode.equals(preset.getServiceHandler()) && vendor.getVendorInfo() != null) {
					return vendor.getVendorInfo().getVendorId();
				}
			}
		}
		return handlerCode;
	}

	private ModelKindPresence computeModelKindPresence() {
		ModelKindPresence presence = new ModelKindPresence();
		for (IGConfigurableChatModel chatModel : chatModelsConfigDao.getConfigurations()) {
			if (chatModel.getConfig() instanceof GBaseChatModelConfig chatModelConfig) {
				if (chatModelConfig.getDefaultModel() != null && chatModelConfig.getDefaultModel()) {
					presence.defaultChat = true;
					presence.defaultChatCode = modelCodeOf(chatModelConfig);
					presence.defaultChatProviderId = providerIdOf(chatModel.getType());
				}
				if (chatModelConfig.getForUses() != null
						&& chatModelConfig.getForUses().contains(ChatModelsUses.INTERNAL_SERVICES)) {
					presence.internalServicesChat = true;
					presence.internalServicesChatCode = modelCodeOf(chatModelConfig);
					presence.internalServicesChatProviderId = providerIdOf(chatModel.getType());
				}
				if (chatModelConfig.getForUses() != null
						&& chatModelConfig.getForUses().contains(ChatModelsUses.ARCHITECT)) {
					presence.architectChat = true;
					presence.architectChatCode = modelCodeOf(chatModelConfig);
					presence.architectChatProviderId = providerIdOf(chatModel.getType());
				}
			}
		}
		for (IGConfigurableEmbeddingModel model : embeddingModelsConfigDao.getConfigurations()) {
			if (model.getConfig().getDefaultModel() != null && model.getConfig().getDefaultModel()) {
				presence.embedding = true;
				presence.embeddingCode = modelCodeOf(model.getConfig());
				presence.embeddingProviderId = providerIdOf(model.getType());
			}
		}
		for (IGConfigurableRankerModel model : rankerModelsRuntimeDao.getConfigurations()) {
			if (model.getConfig().getDefaultModel() != null && model.getConfig().getDefaultModel()) {
				presence.ranker = true;
				presence.rankerCode = modelCodeOf(model.getConfig());
				presence.rankerProviderId = providerIdOf(model.getType());
			}
		}
		for (IGConfigurableImageModel model : imageModelRuntimeDao.getConfigurations()) {
			if (model.getConfig().getDefaultModel() != null && model.getConfig().getDefaultModel()) {
				presence.images = true;
				presence.imagesCode = modelCodeOf(model.getConfig());
				presence.imagesProviderId = providerIdOf(model.getType());
			}
		}
		for (IGConfigurableTextToSpeechModel model : ttsModelsRuntimeDao.getConfigurations()) {
			if (model.getConfig().getDefaultModel() != null && model.getConfig().getDefaultModel()) {
				presence.tts = true;
				presence.ttsCode = modelCodeOf(model.getConfig());
				presence.ttsProviderId = providerIdOf(model.getType());
			}
		}
		for (IGConfigurableTranscriptModel model : transcriptModelsRuntimeDao.getConfigurations()) {
			if (model.getConfig().getDefaultModel() != null && model.getConfig().getDefaultModel()) {
				presence.transcript = true;
				presence.transcriptCode = modelCodeOf(model.getConfig());
				presence.transcriptProviderId = providerIdOf(model.getType());
			}
		}
		for (IGConfigurableDecisionModel model : decisionModelsRuntimeDao.getConfigurations()) {
			if (model.getConfig().getDefaultModel() != null && model.getConfig().getDefaultModel()) {
				presence.decision = true;
				presence.decisionCode = modelCodeOf(model.getConfig());
				presence.decisionProviderId = providerIdOf(model.getType());
			}
		}
		return presence;
	}

	public LLMSSetupConfigurationData getActualConfiguration() throws GeboCryptSecretException {
		LLMSSetupConfigurationData configData = new LLMSSetupConfigurationData();

		for (LLMSVendor vendor : vendorsSetupConfig.getVendors()) {
			LLMSSetupConfiguration vendorData = new LLMSSetupConfiguration();
			vendorData.setParentModel(vendor.getVendorInfo());
			vendorData.setLibraryModel(vendor.getPresets());
			vendorData.setRuntimeConfigs(new ArrayList<>());
			for (LLMSModelsPresets preset : vendor.getPresets()) {
				switch (preset.getType()) {
				case CHAT: {
					IGChatModelConfigurationSupportService handler = chatModelsSupportRepo
							.findByCode(preset.getServiceHandler());
					if (handler == null) {
						LOGGER.debug("The {} handler {} is not present or started up", preset.getType(),
								preset.getServiceHandler());
						continue;
					}
					GModelType modelProviderType = handler.getType();
					List<IGConfigurableChatModel> chatConfigurations = chatModelsConfigDao.getConfigurations();
					for (IGConfigurableChatModel chatModel : chatConfigurations) {
						if (chatModel.getType().getCode().equals(modelProviderType.getCode())) {
							LLMExistingConfiguration existingConfiguration = new LLMExistingConfiguration();
							existingConfiguration.setModelType(ModelType.CHAT);
							existingConfiguration.setExistingModelConfig(GObjectRef.of(chatModel.getConfig()));

							String secretCode = chatModel.getConfig().getApiSecretCode();
							if (secretCode != null) {
								SecretInfo infos = secretService.getSecretInfoById(secretCode);
								existingConfiguration.setSecretInfo(infos);
							}
							if (vendorData.getParentModel().isRequiresCustomUrl()) {
								existingConfiguration.setBaseUrl(chatModel.getConfig().getBaseUrl());
							}
							vendorData.getRuntimeConfigs().add(existingConfiguration);
						}
					}
				}
					break;
				case EMBEDDING: {
					IGEmbeddingModelConfigurationSupportService handler = embedModelsSupportRepo
							.findByCode(preset.getServiceHandler());
					if (handler == null) {
						LOGGER.debug("The {} handler {} is not present or started up", preset.getType(),
								preset.getServiceHandler());
						continue;
					}
					GModelType modelProviderType = handler.getType();
					List<IGConfigurableEmbeddingModel> embeddingConfigurations = embeddingModelsConfigDao
							.getConfigurations();
					for (IGConfigurableEmbeddingModel embeddingModel : embeddingConfigurations) {
						if (embeddingModel.getType().getCode().equals(modelProviderType.getCode())) {
							LLMExistingConfiguration existingConfiguration = new LLMExistingConfiguration();
							existingConfiguration.setModelType(ModelType.EMBEDDING);
							existingConfiguration.setExistingModelConfig(GObjectRef.of(embeddingModel.getConfig()));
							String secretCode = embeddingModel.getConfig().getApiSecretCode();
							if (secretCode != null) {
								SecretInfo infos = secretService.getSecretInfoById(secretCode);
								existingConfiguration.setSecretInfo(infos);
							}
							if (vendorData.getParentModel().isRequiresCustomUrl()) {
								existingConfiguration.setBaseUrl(embeddingModel.getConfig().getBaseUrl());
							}
							vendorData.getRuntimeConfigs().add(existingConfiguration);
						}
					}
				}
					break;
				case RANKING: {
					IGRankerModelConfigurationSupportService handler = rankerModelsSupportRepo
							.findByCode(preset.getServiceHandler());
					if (handler == null) {
						LOGGER.debug("The {} handler {} is not present or started up", preset.getType(),
								preset.getServiceHandler());
						continue;
					}
					GModelType modelProviderType = handler.getType();
					List<IGConfigurableRankerModel> configurations = this.rankerModelsRuntimeDao.getConfigurations();
					for (IGConfigurableRankerModel thisModel : configurations) {
						if (thisModel.getType().getCode().equals(modelProviderType.getCode())) {
							LLMExistingConfiguration existingConfiguration = new LLMExistingConfiguration();
							existingConfiguration.setModelType(ModelType.RANKING);
							existingConfiguration.setExistingModelConfig(GObjectRef.of(thisModel.getConfig()));
							String secretCode = thisModel.getConfig().getApiSecretCode();
							if (secretCode != null) {
								SecretInfo infos = secretService.getSecretInfoById(secretCode);
								existingConfiguration.setSecretInfo(infos);
							}
							if (vendorData.getParentModel().isRequiresCustomUrl()) {
								existingConfiguration.setBaseUrl(thisModel.getConfig().getBaseUrl());
							}
							vendorData.getRuntimeConfigs().add(existingConfiguration);
						}
					}
				}
					break;
				case IMAGESGEN: {
					IGImageModelConfigurationSupportService handler = imageModelsSupportRepo
							.findByCode(preset.getServiceHandler());
					if (handler == null) {
						LOGGER.debug("The {} handler {} is not present or started up", preset.getType(),
								preset.getServiceHandler());
						continue;
					}
					GModelType modelProviderType = handler.getType();
					List<IGConfigurableImageModel> configurations = this.imageModelRuntimeDao.getConfigurations();
					for (IGConfigurableImageModel thisModel : configurations) {
						if (thisModel.getType().getCode().equals(modelProviderType.getCode())) {
							LLMExistingConfiguration existingConfiguration = new LLMExistingConfiguration();
							existingConfiguration.setModelType(ModelType.IMAGESGEN);
							existingConfiguration.setExistingModelConfig(GObjectRef.of(thisModel.getConfig()));
							String secretCode = thisModel.getConfig().getApiSecretCode();
							if (secretCode != null) {
								SecretInfo infos = secretService.getSecretInfoById(secretCode);
								existingConfiguration.setSecretInfo(infos);
							}
							if (vendorData.getParentModel().isRequiresCustomUrl()) {
								existingConfiguration.setBaseUrl(thisModel.getConfig().getBaseUrl());
							}
							vendorData.getRuntimeConfigs().add(existingConfiguration);
						}
					}
				}
					break;
				case TRANSCRIPT: {
					IGTranscriptModelConfigurationSupportService handler = transcriptModelsSupportRepo
							.findByCode(preset.getServiceHandler());
					if (handler == null) {
						LOGGER.debug("The {} handler {} is not present or started up", preset.getType(),
								preset.getServiceHandler());
						continue;
					}
					GModelType modelProviderType = handler.getType();
					List<IGConfigurableTranscriptModel> configurations = this.transcriptModelsRuntimeDao
							.getConfigurations();
					for (IGConfigurableTranscriptModel thisModel : configurations) {
						if (thisModel.getType().getCode().equals(modelProviderType.getCode())) {
							LLMExistingConfiguration existingConfiguration = new LLMExistingConfiguration();
							existingConfiguration.setModelType(ModelType.TRANSCRIPT);
							existingConfiguration.setExistingModelConfig(GObjectRef.of(thisModel.getConfig()));
							String secretCode = thisModel.getConfig().getApiSecretCode();
							if (secretCode != null) {
								SecretInfo infos = secretService.getSecretInfoById(secretCode);
								existingConfiguration.setSecretInfo(infos);
							}
							if (vendorData.getParentModel().isRequiresCustomUrl()) {
								existingConfiguration.setBaseUrl(thisModel.getConfig().getBaseUrl());
							}
							vendorData.getRuntimeConfigs().add(existingConfiguration);
						}
					}
				}
					break;
				case TTS: {
					IGTextToSpeechModelConfigurationSupportService handler = ttsModelsSupportRepo
							.findByCode(preset.getServiceHandler());
					if (handler == null) {
						LOGGER.debug("The {} handler {} is not present or started up", preset.getType(),
								preset.getServiceHandler());
						continue;
					}
					GModelType modelProviderType = handler.getType();
					List<IGConfigurableTextToSpeechModel> configurations = this.ttsModelsRuntimeDao.getConfigurations();
					for (IGConfigurableTextToSpeechModel thisModel : configurations) {
						if (thisModel.getType().getCode().equals(modelProviderType.getCode())) {
							LLMExistingConfiguration existingConfiguration = new LLMExistingConfiguration();
							existingConfiguration.setModelType(ModelType.TTS);
							existingConfiguration.setExistingModelConfig(GObjectRef.of(thisModel.getConfig()));
							String secretCode = thisModel.getConfig().getApiSecretCode();
							if (secretCode != null) {
								SecretInfo infos = secretService.getSecretInfoById(secretCode);
								existingConfiguration.setSecretInfo(infos);
							}
							if (vendorData.getParentModel().isRequiresCustomUrl()) {
								existingConfiguration.setBaseUrl(thisModel.getConfig().getBaseUrl());
							}
							vendorData.getRuntimeConfigs().add(existingConfiguration);
						}
					}
				}
					break;
				case DECISION: {
					IGDecisionModelConfigurationSupportService handler = decisionModelsSupportRepo
							.findByCode(preset.getServiceHandler());
					if (handler == null) {
						LOGGER.debug("The {} handler {} is not present or started up", preset.getType(),
								preset.getServiceHandler());
						continue;
					}
					GModelType modelProviderType = handler.getType();
					List<IGConfigurableDecisionModel> configurations = this.decisionModelsRuntimeDao
							.getConfigurations();
					for (IGConfigurableDecisionModel thisModel : configurations) {
						if (thisModel.getType().getCode().equals(modelProviderType.getCode())) {
							LLMExistingConfiguration existingConfiguration = new LLMExistingConfiguration();
							existingConfiguration.setModelType(ModelType.DECISION);
							existingConfiguration.setExistingModelConfig(GObjectRef.of(thisModel.getConfig()));
							String secretCode = thisModel.getConfig().getApiSecretCode();
							if (secretCode != null) {
								SecretInfo infos = secretService.getSecretInfoById(secretCode);
								existingConfiguration.setSecretInfo(infos);
							}
							if (vendorData.getParentModel().isRequiresCustomUrl()) {
								existingConfiguration.setBaseUrl(thisModel.getConfig().getBaseUrl());
							}
							vendorData.getRuntimeConfigs().add(existingConfiguration);
						}
					}
				}
					break;
				}
			}
			configData.getConfigurations().add(vendorData);
		}

		ModelKindPresence presence = computeModelKindPresence();
		configData.setDefaultChatModelExists(presence.defaultChat);
		configData.setEmbeddingModelExists(presence.embedding);
		configData.setInternalServicesChatModelExists(presence.internalServicesChat);
		configData.setArchitectChatModelExists(presence.architectChat);
		configData.setImagesModelExists(presence.images);
		configData.setRankerModelExists(presence.ranker);
		configData.setTranscriptModelExists(presence.transcript);
		configData.setTtsModelExists(presence.tts);
		configData.setDecisionModelExists(presence.decision);
		configData.setCanRunAutoconfigure(!(presence.defaultChat && presence.embedding));
		return configData;
	}

	/**
	 * Get the current setup status of language models (LLMS).
	 *
	 * @return ComponentLLMSStatus indicating the setup status of chat and embedding
	 *         models.
	 */
	public ComponentLLMSStatus getLLMSSetupStatus() {
		ComponentLLMSStatus status = new ComponentLLMSStatus();
		ModelKindPresence presence = computeModelKindPresence();
		status.chatModelSetup = presence.defaultChat;
		status.internalServicesChatModelSetup = presence.internalServicesChat;
		status.architectChatModelSetup = presence.architectChat;
		status.embeddedModelSetup = presence.embedding;
		status.rankingModelSetup = presence.ranker;
		status.imagesModelSetup = presence.images;
		status.ttsModelSetup = presence.tts;
		status.transcriptModelSetup = presence.transcript;
		status.decisionModelSetup = presence.decision;
		status.chatModelCode = presence.defaultChatCode;
		status.internalServicesChatModelCode = presence.internalServicesChatCode;
		status.architectChatModelCode = presence.architectChatCode;
		status.embeddedModelCode = presence.embeddingCode;
		status.rankingModelCode = presence.rankerCode;
		status.imagesModelCode = presence.imagesCode;
		status.ttsModelCode = presence.ttsCode;
		status.transcriptModelCode = presence.transcriptCode;
		status.decisionModelCode = presence.decisionCode;
		status.chatModelProviderId = presence.defaultChatProviderId;
		status.internalServicesChatModelProviderId = presence.internalServicesChatProviderId;
		status.architectChatModelProviderId = presence.architectChatProviderId;
		status.embeddedModelProviderId = presence.embeddingProviderId;
		status.rankingModelProviderId = presence.rankerProviderId;
		status.imagesModelProviderId = presence.imagesProviderId;
		status.ttsModelProviderId = presence.ttsProviderId;
		status.transcriptModelProviderId = presence.transcriptProviderId;
		status.decisionModelProviderId = presence.decisionProviderId;
		status.isSetup = status.chatModelSetup && status.embeddedModelSetup;
		return status;
	}

	public OperationStatus<SecretInfo> createLLMCredentials(@Valid @NotNull LLMCredentialsCreationData apiKeyData)
			throws GeboCryptSecretException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			OperationStatus<SecretInfo> status = createLLMCredentialsInternal(apiKeyData);
			logLlmCredentialsEvent(event, SecurityAuditTaxonomy.Action.LLM_CREDENTIALS_CREATE,
					apiKeyData != null ? apiKeyData.getServiceHandler() : null,
					status.isHasErrorMessages() ? SecurityAuditTaxonomy.Outcome.FAILURE
							: SecurityAuditTaxonomy.Outcome.SUCCESS);
			return status;
		} catch (RuntimeException | GeboCryptSecretException e) {
			logLlmCredentialsEvent(event, SecurityAuditTaxonomy.Action.LLM_CREDENTIALS_CREATE,
					apiKeyData != null ? apiKeyData.getServiceHandler() : null, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	private OperationStatus<SecretInfo> createLLMCredentialsInternal(LLMCredentialsCreationData apiKeyData)
			throws GeboCryptSecretException {

		GeboTokenContent geboToken = new GeboTokenContent();
		geboToken.setToken(apiKeyData.getNewApiSecret());
		geboToken.setUser(apiKeyData.getNewUserName());
		switch (apiKeyData.getType()) {
		case CHAT: {
			IGChatModelConfigurationSupportService supportLogic = this.chatModelsSupportRepo
					.findByCode(apiKeyData.getServiceHandler());
			String secretId = secretService.storeSecret(geboToken, supportLogic.getType().getDescription() + " api key",
					apiKeyData.getApiKeySecretContext());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(secretId);
			configuration.setBaseUrl(apiKeyData.getBaseUrl());
			if (apiKeyData.getDoModelsLookup() != null && apiKeyData.getDoModelsLookup()) {
				OperationStatus modelsLookupStatus = supportLogic.getModelChoices(configuration);
				if (modelsLookupStatus.isHasErrorMessages()) {
					secretService.deleteSecret(secretId);
					return OperationStatus.ofError("Invalid credentials",
							"Cannot access provider service with entered credentials");
				}
			}
			return OperationStatus.of(secretService.getSecretInfoById(secretId));

		}

		case EMBEDDING: {
			IGEmbeddingModelConfigurationSupportService supportLogic = this.embedModelsSupportRepo
					.findByCode(apiKeyData.getServiceHandler());
			String secretId = secretService.storeSecret(geboToken, supportLogic.getType().getDescription() + " api key",
					apiKeyData.getApiKeySecretContext());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(secretId);
			configuration.setBaseUrl(apiKeyData.getBaseUrl());

			if (apiKeyData.getDoModelsLookup() != null && apiKeyData.getDoModelsLookup()) {
				OperationStatus modelsLookupStatus = supportLogic.getModelChoices(configuration);
				if (modelsLookupStatus.isHasErrorMessages()) {
					secretService.deleteSecret(secretId);
					return OperationStatus.ofError("Invalid credentials",
							"Cannot access provider service with entered credentials");
				}
			}
			return OperationStatus.of(secretService.getSecretInfoById(secretId));

		}
		case RANKING: {
			IGRankerModelConfigurationSupportService supportLogic = this.rankerModelsSupportRepo
					.findByCode(apiKeyData.getServiceHandler());
			String secretId = secretService.storeSecret(geboToken, supportLogic.getType().getDescription() + " api key",
					apiKeyData.getApiKeySecretContext());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(secretId);
			configuration.setBaseUrl(apiKeyData.getBaseUrl());

			if (apiKeyData.getDoModelsLookup() != null && apiKeyData.getDoModelsLookup()) {
				OperationStatus modelsLookupStatus = supportLogic.getModelChoices(configuration);
				if (modelsLookupStatus.isHasErrorMessages()) {
					secretService.deleteSecret(secretId);
					return OperationStatus.ofError("Invalid credentials",
							"Cannot access provider service with entered credentials");
				}
			}
			return OperationStatus.of(secretService.getSecretInfoById(secretId));

		}
		case IMAGESGEN: {
			IGImageModelConfigurationSupportService supportLogic = this.imageModelsSupportRepo
					.findByCode(apiKeyData.getServiceHandler());
			String secretId = secretService.storeSecret(geboToken, supportLogic.getType().getDescription() + " api key",
					apiKeyData.getApiKeySecretContext());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(secretId);
			configuration.setBaseUrl(apiKeyData.getBaseUrl());

			if (apiKeyData.getDoModelsLookup() != null && apiKeyData.getDoModelsLookup()) {
				OperationStatus modelsLookupStatus = supportLogic.getModelChoices(configuration);
				if (modelsLookupStatus.isHasErrorMessages()) {
					secretService.deleteSecret(secretId);
					return OperationStatus.ofError("Invalid credentials",
							"Cannot access provider service with entered credentials");
				}
			}
			return OperationStatus.of(secretService.getSecretInfoById(secretId));

		}
		case TRANSCRIPT: {
			IGTranscriptModelConfigurationSupportService supportLogic = this.transcriptModelsSupportRepo
					.findByCode(apiKeyData.getServiceHandler());
			String secretId = secretService.storeSecret(geboToken, supportLogic.getType().getDescription() + " api key",
					apiKeyData.getApiKeySecretContext());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(secretId);
			configuration.setBaseUrl(apiKeyData.getBaseUrl());

			if (apiKeyData.getDoModelsLookup() != null && apiKeyData.getDoModelsLookup()) {
				OperationStatus modelsLookupStatus = supportLogic.getModelChoices(configuration);
				if (modelsLookupStatus.isHasErrorMessages()) {
					secretService.deleteSecret(secretId);
					return OperationStatus.ofError("Invalid credentials",
							"Cannot access provider service with entered credentials");
				}
			}
			return OperationStatus.of(secretService.getSecretInfoById(secretId));

		}
		case TTS: {
			IGTextToSpeechModelConfigurationSupportService supportLogic = this.ttsModelsSupportRepo
					.findByCode(apiKeyData.getServiceHandler());
			String secretId = secretService.storeSecret(geboToken, supportLogic.getType().getDescription() + " api key",
					apiKeyData.getApiKeySecretContext());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(secretId);
			configuration.setBaseUrl(apiKeyData.getBaseUrl());

			if (apiKeyData.getDoModelsLookup() != null && apiKeyData.getDoModelsLookup()) {
				OperationStatus modelsLookupStatus = supportLogic.getModelChoices(configuration);
				if (modelsLookupStatus.isHasErrorMessages()) {
					secretService.deleteSecret(secretId);
					return OperationStatus.ofError("Invalid credentials",
							"Cannot access provider service with entered credentials");
				}
			}
			return OperationStatus.of(secretService.getSecretInfoById(secretId));

		}
		case DECISION: {
			IGDecisionModelConfigurationSupportService supportLogic = this.decisionModelsSupportRepo
					.findByCode(apiKeyData.getServiceHandler());
			String secretId = secretService.storeSecret(geboToken, supportLogic.getType().getDescription() + " api key",
					apiKeyData.getApiKeySecretContext());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(secretId);
			configuration.setBaseUrl(apiKeyData.getBaseUrl());

			if (apiKeyData.getDoModelsLookup() != null && apiKeyData.getDoModelsLookup()) {
				OperationStatus modelsLookupStatus = supportLogic.getModelChoices(configuration);
				if (modelsLookupStatus.isHasErrorMessages()) {
					secretService.deleteSecret(secretId);
					return OperationStatus.ofError("Invalid credentials",
							"Cannot access provider service with entered credentials");
				}
			}
			return OperationStatus.of(secretService.getSecretInfoById(secretId));

		}
		}
		throw new RuntimeException("This code zone has not to be reached");

	}

	public OperationStatus<List<GBaseModelConfig>> runAutoConfigure(
			@Valid @NotNull LLMAutoconfigureCreationData autoconfiguredata) throws GeboCryptSecretException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			OperationStatus<List<GBaseModelConfig>> status = runAutoConfigureInternal(autoconfiguredata);
			logLlmCredentialsEvent(event, SecurityAuditTaxonomy.Action.LLM_AUTOCONFIGURE,
					autoconfiguredata != null ? autoconfiguredata.getVendorId() : null,
					status.isHasErrorMessages() ? SecurityAuditTaxonomy.Outcome.FAILURE
							: SecurityAuditTaxonomy.Outcome.SUCCESS);
			return status;
		} catch (RuntimeException | GeboCryptSecretException e) {
			logLlmCredentialsEvent(event, SecurityAuditTaxonomy.Action.LLM_AUTOCONFIGURE,
					autoconfiguredata != null ? autoconfiguredata.getVendorId() : null,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	private OperationStatus<List<GBaseModelConfig>> runAutoConfigureInternal(
			LLMAutoconfigureCreationData autoconfiguredata) throws GeboCryptSecretException {
		Optional<LLMSVendor> vendor = vendorsSetupConfig.getVendors().stream()
				.filter(x -> x.getVendorInfo().getVendorId().equals(autoconfiguredata.getVendorId())).findFirst();
		if (vendor.isPresent()) {
			LLMSVendor vendorData = vendor.get();
			String secretId = autoconfiguredata.getSecretId();
			if (secretId != null && secretId.trim().length() > 0) {

			} else {
				// Only an api key vendor gets its credentials made here from the key typed in;
				// one taking another kind of secret (AWS, Google) needs it picked or created
				List<GeboSecretType> secretTypes = vendorData.getVendorInfo().getSecretTypes();
				if (secretTypes != null && !secretTypes.isEmpty() && !secretTypes.contains(GeboSecretType.TOKEN)) {
					LOGGER.warn("Autoconfigure of vendor " + autoconfiguredata.getVendorId()
							+ " without a secret: it takes " + secretTypes + ", not an api key");
					return OperationStatus.ofError("Credentials required",
							vendorData.getVendorInfo().getName() + " needs credentials of kind " + secretTypes
									+ ": choose or create them");
				}
				GeboTokenContent geboToken = new GeboTokenContent();
				geboToken.setToken(autoconfiguredata.getNewApiSecret());
				geboToken.setUser(autoconfiguredata.getNewUserName());
				secretId = secretService.storeSecret(geboToken, vendorData.getVendorInfo().getName() + " credentials",
						vendorData.getVendorInfo().getApiKeySecretContext());
			}
			List<LLMCreateModelData> configs = new ArrayList<LLMCreateModelData>();
			for (LLMSModelsPresets preset : vendorData.getPresets()) {
				switch (preset.getType()) {
				case CHAT: {
					// check if a default chat model is present and if not add one
					if (autoconfiguredata.getDefaultChatModel() != null
							&& autoconfiguredata.getDefaultChatModel().trim().length() > 0) {
						LLMCreateModelData modelData = createChatModel(secretId, vendorData,
								autoconfiguredata.getDefaultChatModel(), true, ChatModelsUses.CHAT);
						configs.add(modelData);
					}
					if (autoconfiguredata.getInternalServicesModel() != null
							&& autoconfiguredata.getInternalServicesModel().trim().length() > 0) {
						LLMCreateModelData modelData = createChatModel(secretId, vendorData,
								autoconfiguredata.getInternalServicesModel(), false, ChatModelsUses.INTERNAL_SERVICES);
						configs.add(modelData);
					}
					// optional: the system architect model, one of the presets the models
					// library tells fit for the role (refused on creation otherwise)
					if (autoconfiguredata.getArchitectModel() != null
							&& autoconfiguredata.getArchitectModel().trim().length() > 0) {
						LLMCreateModelData modelData = createChatModel(secretId, vendorData,
								autoconfiguredata.getArchitectModel(), false, ChatModelsUses.ARCHITECT);
						configs.add(modelData);
					}

				}
					break;

				case EMBEDDING: {
					// check if a default embedding model is present and if not add one
					if (autoconfiguredata.getEmbeddingModel() != null
							&& autoconfiguredata.getEmbeddingModel().trim().length() > 0) {
						LLMCreateModelData modelData = createEmbeddingModel(secretId, vendorData,
								autoconfiguredata.getEmbeddingModel());
						configs.add(modelData);
					}
				}
					break;
				case IMAGESGEN: {
					if (autoconfiguredata.getImagesModel() != null
							&& autoconfiguredata.getImagesModel().trim().length() > 0) {
						LLMCreateModelData modelData = this.createModel(secretId, vendorData,
								autoconfiguredata.getImagesModel(), preset.getType());
						configs.add(modelData);
					}
				}
					break;
				case RANKING: {
					if (autoconfiguredata.getRankerModel() != null
							&& autoconfiguredata.getRankerModel().trim().length() > 0) {
						LLMCreateModelData modelData = this.createModel(secretId, vendorData,
								autoconfiguredata.getRankerModel(), preset.getType());
						configs.add(modelData);
					}
				}
					break;
				case TRANSCRIPT: {
					if (autoconfiguredata.getTranscriptModel() != null
							&& autoconfiguredata.getTranscriptModel().trim().length() > 0) {
						LLMCreateModelData modelData = this.createModel(secretId, vendorData,
								autoconfiguredata.getTranscriptModel(), preset.getType());
						configs.add(modelData);
					}
				}
					break;
				case TTS: {
					if (autoconfiguredata.getTtsModel() != null
							&& autoconfiguredata.getTtsModel().trim().length() > 0) {
						LLMCreateModelData modelData = this.createModel(secretId, vendorData,
								autoconfiguredata.getTtsModel(), preset.getType());
						configs.add(modelData);
					}
				}
					break;
				case DECISION: {
					// optional, as the images: created only when the wizard asks for one
					if (autoconfiguredata.getDecisionModel() != null
							&& autoconfiguredata.getDecisionModel().trim().length() > 0) {
						LLMCreateModelData modelData = this.createModel(secretId, vendorData,
								autoconfiguredata.getDecisionModel(), preset.getType());
						configs.add(modelData);
					}
				}
					break;
				}
			}
			OperationStatus<LLMSModelsCreationResult> creation = createLLMS(configs);
			OperationStatus<List<GBaseModelConfig>> out = new OperationStatus<>();
			out.getMessages().addAll(creation.getMessages());
			if (creation.getResult() != null) {
				out.setResult(creation.getResult().getCreated());
				for (LLMUnresolvedModel unresolved : creation.getResult().getUnresolved()) {
					out.getMessages()
							.add(GUserMessage.warnMessage("Model not available",
									"The " + unresolved.getType() + " model '" + unresolved.getRequestedModelCode()
											+ "' is no longer offered by the provider. Configure it from the LLMs admin screens."));
				}
			}
			return out;
		} else
			throw new RuntimeException("Vendor not found by data:" + autoconfiguredata);
	}

	private LLMCreateModelData createModel(String secretId, LLMSVendor vendorData, String model, ModelType type) {
		LLMCreateModelData md = new LLMCreateModelData();
		md.setModelCode(model);
		md.setSecretId(secretId);
		LLMSModelsPresets preset = vendorData.getPresets().stream().filter(x -> x.getType() == type).toList().get(0);
		md.setServiceHandler(preset.getServiceHandler());
		md.setDoModelsLookup(preset.isDoModelsLookup());
		md.setSetAsDefaultModel(true);
		md.setType(type);
		return md;
	}

	private LLMCreateModelData createEmbeddingModel(String secretId, LLMSVendor vendorData, String embeddingModel) {
		LLMCreateModelData md = new LLMCreateModelData();
		md.setModelCode(embeddingModel);
		md.setSecretId(secretId);
		LLMSModelsPresets embeddingPreset = vendorData.getPresets().stream()
				.filter(x -> x.getType() == ModelType.EMBEDDING).toList().get(0);
		md.setServiceHandler(embeddingPreset.getServiceHandler());
		md.setDoModelsLookup(embeddingPreset.isDoModelsLookup());
		md.setSetAsDefaultModel(true);
		md.setType(ModelType.EMBEDDING);

		return md;
	}

	private LLMCreateModelData createChatModel(String secretId, LLMSVendor vendorData, String chatModel,
			boolean defaultModel, ChatModelsUses use) {
		LLMCreateModelData md = new LLMCreateModelData();
		md.setModelCode(chatModel);
		md.setSecretId(secretId);
		LLMSModelsPresets chatPreset = vendorData.getPresets().stream().filter(x -> x.getType() == ModelType.CHAT)
				.toList().get(0);
		md.setServiceHandler(chatPreset.getServiceHandler());
		md.setDoModelsLookup(chatPreset.isDoModelsLookup());
		md.setSetAsDefaultModel(defaultModel);
		md.setType(ModelType.CHAT);
		md.setUses(List.of(use));
		// carry over preset-defined generation/thinking defaults for the chosen model
		chatPreset.getChoices().stream().filter(x -> chatModel.equals(x.getCode())).findFirst().ifPresent(choice -> {
			if (choice.getContextWindow() != null) {
				md.setContextWindow(choice.getContextWindow());
			}
			if (choice.getMaxGeneratedTokens() != null) {
				md.setMaxGeneratedTokens(choice.getMaxGeneratedTokens());
			}
			if (choice.thinkingFor(md.getUses()) != null) {
				md.setThinking(choice.thinkingFor(md.getUses()));
			}
			if (choice.getTemperature() != null) {
				md.setTemperature(choice.getTemperature());
			}
			if (choice.getInputModalities() != null) {
				md.setInputModalities(choice.getInputModalities());
			}
		});
		return md;
	}

	public OperationStatus<List<GBaseModelChoice>> verifyCredentialsAndDownloadModels(
			@Valid @NotNull LLMCredentialsVerificationData data) {
		Optional<LLMSVendor> vendorOpt = this.vendorsSetupConfig.getVendors().stream()
				.filter(x -> x.getVendorInfo() != null && x.getVendorInfo().getVendorId() != null
						&& x.getVendorInfo().getVendorId().equals(data.getVendorId()))
				.findFirst();
		if (vendorOpt.isEmpty()) {
			return OperationStatus.ofError("Vendor unknown", "Vendor " + data.getVendorId() + " unknown");
		}
		LLMSVendor vendor = vendorOpt.get();
		if (!vendor.getPresets().isEmpty()) {
			LLMSModelsPresets preset = vendor.getPresets().get(0);
			LLMModelsLookupParameter credentials = new LLMModelsLookupParameter();
			credentials.setSecretId(data.getSecretId());
			credentials.setServiceHandler(preset.getServiceHandler());
			credentials.setBaseUrl(data.getBaseUrl());
			credentials.setType(preset.getType());
			return verifyCredentialsAndDownloadModels(credentials);
		} else {
			return OperationStatus.ofError("Vendor without presets",
					"Vendor " + data.getVendorId() + " has no presets");
		}
	}

	public OperationStatus<List<GBaseModelChoice>> verifyCredentialsAndDownloadModels(
			@Valid @NotNull LLMModelsLookupParameter credentials) {

		switch (credentials.getType()) {
		case CHAT: {
			IGChatModelConfigurationSupportService supportLogic = this.chatModelsSupportRepo
					.findByCode(credentials.getServiceHandler());

			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(credentials.getSecretId());
			configuration.setBaseUrl(credentials.getBaseUrl());
			return supportLogic.getModelChoices(configuration);

		}

		case EMBEDDING: {
			IGEmbeddingModelConfigurationSupportService supportLogic = this.embedModelsSupportRepo
					.findByCode(credentials.getServiceHandler());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(credentials.getSecretId());
			configuration.setBaseUrl(credentials.getBaseUrl());
			return supportLogic.getModelChoices(configuration);
		}
		case RANKING: {
			IGRankerModelConfigurationSupportService supportLogic = this.rankerModelsSupportRepo
					.findByCode(credentials.getServiceHandler());

			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(credentials.getSecretId());
			configuration.setBaseUrl(credentials.getBaseUrl());
			return supportLogic.getModelChoices(configuration);
		}
		case IMAGESGEN: {
			IGImageModelConfigurationSupportService supportLogic = this.imageModelsSupportRepo
					.findByCode(credentials.getServiceHandler());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(credentials.getSecretId());
			configuration.setBaseUrl(credentials.getBaseUrl());
			return supportLogic.getModelChoices(configuration);
		}
		case TRANSCRIPT: {
			IGTranscriptModelConfigurationSupportService supportLogic = this.transcriptModelsSupportRepo
					.findByCode(credentials.getServiceHandler());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(credentials.getSecretId());
			configuration.setBaseUrl(credentials.getBaseUrl());
			return supportLogic.getModelChoices(configuration);
		}
		case TTS: {
			IGTextToSpeechModelConfigurationSupportService supportLogic = this.ttsModelsSupportRepo
					.findByCode(credentials.getServiceHandler());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(credentials.getSecretId());
			configuration.setBaseUrl(credentials.getBaseUrl());
			return supportLogic.getModelChoices(configuration);
		}
		case DECISION: {
			IGDecisionModelConfigurationSupportService supportLogic = this.decisionModelsSupportRepo
					.findByCode(credentials.getServiceHandler());
			GBaseModelConfig configuration = supportLogic.createBaseConfiguration(null);
			configuration.setApiSecretCode(credentials.getSecretId());
			configuration.setBaseUrl(credentials.getBaseUrl());
			return supportLogic.getModelChoices(configuration);
		}
		}
		throw new RuntimeException("This code zone has not to be reached");
	}

	/**
	 * Configures a model only after confirming its code is still offered by the
	 * provider. We ask the provider for its live model list and create the model only
	 * when the requested code (e.g. a preset from the vendor .yml) is actually there.
	 * A code the lookup does not discover is never force-created: it is recorded as
	 * unresolved together with the choices the provider does offer, so the user picks
	 * a replacement. When the provider refuses the listing (invalid credentials,
	 * provider unreachable) nothing is created either: the provider's own messages are
	 * handed back as the operation status.
	 */
	/**
	 * Gives a chat model its preset leaves without a thinking level the platform's one
	 * ({@link SetupThinkingDefaults}), on what its integration tells the model takes,
	 * read on the choice the provider's live list offers for it.
	 */
	@SuppressWarnings("rawtypes")
	private void applyThinkingDefault(IGModelConfigurationSupportService supportLogic, GBaseModelConfig configuration,
			List<GBaseModelChoice> available, LLMCreateModelData req) {
		if (!(configuration instanceof GBaseChatModelConfig chat) || chat.getThinking() != null
				|| !(supportLogic instanceof IGChatModelConfigurationSupportService chatSupport))
			return;
		try {
			final GBaseModelChoice choice = available.stream()
					.filter(c -> c.getCode() != null && c.getCode().equalsIgnoreCase(req.getModelCode())).findFirst()
					.orElse(null);
			final ai.gebo.llms.abstraction.layer.model.GChatModelParametersSupport support = chatSupport
					.parametersSupport(req.getModelCode(), choice != null ? choice.getMetaInfos() : null,
							SetupThinkingDefaults.modelDetailsOf(choice));
			final ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption thinking = SetupThinkingDefaults
					.forUses(support, chat.getForUses());
			if (thinking != null) {
				chat.setThinking(thinking);
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Chat model '{}' on {} for {}: no preset thinking, the platform's is {}",
						req.getModelCode(), req.getServiceHandler(), chat.getForUses(), thinking);
			}
		} catch (RuntimeException e) {
			LOGGER.error("Cannot decide the thinking of the chat model '" + req.getModelCode() + "' on "
					+ req.getServiceHandler() + ", its provider's default applies", e);
		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void configureModelValidating(IGModelConfigurationSupportService supportLogic,
			GBaseModelConfig configuration, LLMCreateModelData req,
			List<OperationStatus<GBaseModelConfig>> operationsOutput, LLMSModelsCreationResult result) {
		// The .yml preset declares doModelsLookup=false for model types the provider does
		// not enumerate through its models endpoint (typically image/tts/transcript). For
		// those, validating the requested code against getModelChoices produces false
		// negatives (the model is valid but simply not listed), so we trust the preset
		// code and create directly. Validation runs only when the preset opts into lookup.
		boolean doLookup = req.getDoModelsLookup() != null && req.getDoModelsLookup();
		if (!doLookup) {
			createDirect(supportLogic, configuration, operationsOutput);
			return;
		}
		OperationStatus choicesStatus = supportLogic.getModelChoices(configuration);
		List<GBaseModelChoice> choices = (List<GBaseModelChoice>) choicesStatus.getResult();
		if (choicesStatus.isHasErrorMessages()) {
			// The provider refused the listing: invalid credentials or the service is down.
			// A model that could not be validated is never created nor persisted - the
			// provider's own messages are returned instead, as every other operation does.
			operationsOutput.add(OperationStatus.of(null, choicesStatus.getMessages()));
			return;
		}
		List<GBaseModelChoice> available = choices != null ? choices : List.of();
		boolean exists = available.stream()
				.anyMatch(c -> c.getCode() != null && c.getCode().equalsIgnoreCase(req.getModelCode()));
		if (!exists) {
			LOGGER.warn("Requested model '{}' ({}) is not offered by the provider anymore", req.getModelCode(),
					req.getServiceHandler());
			LLMUnresolvedModel unresolved = new LLMUnresolvedModel();
			unresolved.setType(req.getType());
			unresolved.setUses(req.getUses());
			unresolved.setServiceHandler(req.getServiceHandler());
			unresolved.setRequestedModelCode(req.getModelCode());
			unresolved.setAvailableChoices(available);
			result.getUnresolved().add(unresolved);
			return;
		}
		applyThinkingDefault(supportLogic, configuration, available, req);
		try {
			operationsOutput.add(supportLogic.insertAndConfigureModel(configuration, req.getModelCode()));
		} catch (Throwable th) {
			// The user gets the message, the log keeps the stack: the cause of a failed
			// allocation (the provider call the model does to configure itself, the vector
			// store creation, ...) is nowhere else to be found once it becomes a message.
			LOGGER.error("Cannot create the " + req.getType() + " model '" + req.getModelCode() + "' on "
					+ req.getServiceHandler(), th);
			operationsOutput.add(OperationStatus.of(th));
		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void createDirect(IGModelConfigurationSupportService supportLogic, GBaseModelConfig configuration,
			List<OperationStatus<GBaseModelConfig>> operationsOutput) {
		try {
			operationsOutput.add(supportLogic.insertAndConfigure(configuration));
		} catch (Throwable th) {
			LOGGER.error("Cannot create the model configured as " + configuration.getModelTypeCode(), th);
			operationsOutput.add(OperationStatus.of(th));
		}
	}

	/**
	 * Fills the generation settings the setup library defines for the requested model
	 * when the caller did not send them.
	 *
	 * <p>
	 * The context window, the generation cap and the thinking level belong to the preset
	 * choice in library.yml, not to whoever is asking for the model: a client that knows
	 * which model to create does not necessarily know how that model is meant to be run.
	 * {@link #createChatModel} resolves them for the autoconfigure flow and the startup
	 * initialization does the same, but this entry point used to take them only from the
	 * request - so the guided wizard, which builds its own {@code LLMCreateModelData} and
	 * sends no generation settings, created chat models with no thinking level and no
	 * generation cap at all, whatever the library declared for them.
	 * </p>
	 *
	 * <p>
	 * Only null fields are filled, so a caller that does state a value keeps it: the
	 * library provides the default, it does not override a decision.
	 * </p>
	 *
	 * @param config the requested model, modified in place
	 */
	private void applyPresetDefaults(LLMCreateModelData config) {
		if (config.getType() == null || config.getServiceHandler() == null || config.getModelCode() == null)
			return;
		if (config.getContextWindow() != null && config.getMaxGeneratedTokens() != null && config.getThinking() != null
				&& config.getTemperature() != null)
			return;
		vendorsSetupConfig.getVendors().stream()
				.flatMap(vendor -> vendor.getPresets().stream())
				.filter(preset -> preset.getType() == config.getType()
						&& config.getServiceHandler().equals(preset.getServiceHandler()))
				.flatMap(preset -> preset.getChoices().stream())
				.filter(choice -> config.getModelCode().equals(choice.getCode()))
				.findFirst()
				.ifPresent(choice -> {
					if (config.getContextWindow() == null && choice.getContextWindow() != null) {
						config.setContextWindow(choice.getContextWindow());
					}
					if (config.getMaxGeneratedTokens() == null && choice.getMaxGeneratedTokens() != null) {
						config.setMaxGeneratedTokens(choice.getMaxGeneratedTokens());
					}
					if (config.getThinking() == null && choice.thinkingFor(config.getUses()) != null) {
						config.setThinking(choice.thinkingFor(config.getUses()));
					}
					if (config.getTemperature() == null && choice.getTemperature() != null) {
						config.setTemperature(choice.getTemperature());
					}
					if (config.getInputModalities() == null && choice.getInputModalities() != null) {
						config.setInputModalities(choice.getInputModalities());
					}
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug(
								"Model '{}' on {} for {} takes the setup library defaults contextWindow={} maxGeneratedTokens={} thinking={} temperature={}",
								config.getModelCode(), config.getServiceHandler(), config.getUses(),
								config.getContextWindow(), config.getMaxGeneratedTokens(), config.getThinking(),
								config.getTemperature());
					}
				});
	}

	public OperationStatus<LLMSModelsCreationResult> createLLMS(List<LLMCreateModelData> configs) {

		LLMSModelsCreationResult result = new LLMSModelsCreationResult();
		List<OperationStatus<GBaseModelConfig>> operationsOutput = new ArrayList<>();
		for (LLMCreateModelData config : configs) {
			applyPresetDefaults(config);
			// The guided flows (easy tab / suggested presets) gate by existence in the UI,
			// so they never resend an already-configured kind. The expert Advanced tab may
			// deliberately add extra models and override the default, so the requested
			// setAsDefaultModel / uses are honoured as-is.
			switch (config.getType()) {
			case CHAT: {
				try {
					IGChatModelConfigurationSupportService supportLogic = this.chatModelsSupportRepo
							.findByCode(config.getServiceHandler());
					GBaseChatModelConfig configuration = (GBaseChatModelConfig) supportLogic
							.createBaseConfiguration(config.getModelCode());
					configuration.setApiSecretCode(config.getSecretId());
					configuration.setBaseUrl(config.getBaseUrl());
					configuration.setDefaultModel(config.getSetAsDefaultModel());
					// a chat model has no ACL: who uses it is decided by its profiles and agents
					configuration.setForUses(config.getUses());
					// the system architect model is one the models library tells fit for the
					// role: another one is refused here, before the provider is asked anything
					if (config.getUses() != null && config.getUses().contains(ChatModelsUses.ARCHITECT)) {
						final ai.gebo.llms.abstraction.layer.services.GChatModelRolesResolver roles = rolesResolver != null
								? rolesResolver.getIfAvailable()
								: null;
						final boolean fit = roles != null
								&& roles.isArchitectFit(config.getServiceHandler(), config.getModelCode());
						if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("Model '{}' on {} asked as the system architect model: {}",
									config.getModelCode(), config.getServiceHandler(), fit ? "fit" : "not fit");
						}
						if (!fit) {
							LOGGER.warn("Model '{}' on {} refused as the system architect model: the models library"
									+ " does not flag it as fit for this role", config.getModelCode(),
									config.getServiceHandler());
							operationsOutput.add(OperationStatus.ofError("Model role not available", "The model '"
									+ config.getModelCode()
									+ "' cannot be the system architect model: the models library does not flag it as"
									+ " fit for this role (a frontier model with a context of about a million tokens)"));
							break;
						}
					}
					// No temperature is written unless the preset or the caller gives one: the
					// chat model decides it from the model's parameter rules when it starts -
					// temperature 0, deterministic, where the model takes one (the ranking
					// irrelevance filter, routing and query rewriting then do not vary run to
					// run), none where the model refuses the sampling parameters, which the
					// reasoning models do. Written here, a 0 broke those models on every call.
					configuration.setTemperature(config.getTemperature());
					if (config.getContextWindow() != null) {
						configuration.setContextLength(config.getContextWindow());
					}
					if (config.getMaxGeneratedTokens() != null) {
						configuration.setMaxGeneratedTokens(config.getMaxGeneratedTokens());
					}
					if (config.getThinking() != null) {
						configuration.setThinking(config.getThinking());
					}
					// what the model accepts as input: the preset's, else the chosen model's metadata
					// (filled where the model is chosen, IGChatModelConfigurationSupportService)
					if (config.getInputModalities() != null) {
						configuration.setInputModalities(config.getInputModalities());
					} else if (configuration.getInputModalities() == null) {
						final ai.gebo.llms.abstraction.layer.services.GChatModelInputModalitiesResolver resolver = inputModalitiesResolver != null
								? inputModalitiesResolver.getIfAvailable()
								: null;
						configuration.setInputModalities(resolver != null
								? resolver.of(configuration.getModelTypeCode(), configuration.getChoosedModel())
								: IGChatModelConfigurationSupportService
										.inputModalitiesOf(configuration.getChoosedModel()));
					}
					configureModelValidating(supportLogic, configuration, config, operationsOutput, result);
				} catch (Throwable th) {
					operationsOutput.add(OperationStatus.of(th));
				}

			}
				break;

			case EMBEDDING: {
				try {
					IGEmbeddingModelConfigurationSupportService supportLogic = this.embedModelsSupportRepo
							.findByCode(config.getServiceHandler());
					GBaseModelConfig configuration = supportLogic.createBaseConfiguration(config.getModelCode());
					configuration.setApiSecretCode(config.getSecretId());
					configuration.setBaseUrl(config.getBaseUrl());
					configuration.setDefaultModel(config.getSetAsDefaultModel());
					configureModelValidating(supportLogic, configuration, config, operationsOutput, result);
				} catch (Throwable th) {
					operationsOutput.add(OperationStatus.of(th));
				}
			}
				break;
			case RANKING: {
				try {
					IGRankerModelConfigurationSupportService supportLogic = this.rankerModelsSupportRepo
							.findByCode(config.getServiceHandler());
					GBaseModelConfig configuration = supportLogic.createBaseConfiguration(config.getModelCode());
					configuration.setApiSecretCode(config.getSecretId());
					configuration.setBaseUrl(config.getBaseUrl());
					configuration.setDefaultModel(config.getSetAsDefaultModel());
					configureModelValidating(supportLogic, configuration, config, operationsOutput, result);
				} catch (Throwable th) {
					operationsOutput.add(OperationStatus.of(th));
				}
			}
				break;
			case TRANSCRIPT: {
				try {
					IGTranscriptModelConfigurationSupportService supportLogic = this.transcriptModelsSupportRepo
							.findByCode(config.getServiceHandler());
					GBaseModelConfig configuration = supportLogic.createBaseConfiguration(config.getModelCode());
					configuration.setApiSecretCode(config.getSecretId());
					configuration.setBaseUrl(config.getBaseUrl());
					configuration.setDefaultModel(config.getSetAsDefaultModel());
					configureModelValidating(supportLogic, configuration, config, operationsOutput, result);
				} catch (Throwable th) {
					operationsOutput.add(OperationStatus.of(th));
				}
			}
				break;
			case TTS: {
				try {
					IGTextToSpeechModelConfigurationSupportService supportLogic = this.ttsModelsSupportRepo
							.findByCode(config.getServiceHandler());
					GBaseModelConfig configuration = supportLogic.createBaseConfiguration(config.getModelCode());
					configuration.setApiSecretCode(config.getSecretId());
					configuration.setBaseUrl(config.getBaseUrl());
					configuration.setDefaultModel(config.getSetAsDefaultModel());
					configureModelValidating(supportLogic, configuration, config, operationsOutput, result);
				} catch (Throwable th) {
					operationsOutput.add(OperationStatus.of(th));
				}
			}
				break;
			case IMAGESGEN: {
				try {
					IGImageModelConfigurationSupportService supportLogic = this.imageModelsSupportRepo
							.findByCode(config.getServiceHandler());
					GBaseModelConfig configuration = supportLogic.createBaseConfiguration(config.getModelCode());
					configuration.setApiSecretCode(config.getSecretId());
					configuration.setBaseUrl(config.getBaseUrl());
					configuration.setDefaultModel(config.getSetAsDefaultModel());
					configureModelValidating(supportLogic, configuration, config, operationsOutput, result);
				} catch (Throwable th) {
					operationsOutput.add(OperationStatus.of(th));
				}
			}
				break;
			case DECISION: {
				try {
					IGDecisionModelConfigurationSupportService supportLogic = this.decisionModelsSupportRepo
							.findByCode(config.getServiceHandler());
					GBaseModelConfig configuration = supportLogic.createBaseConfiguration(config.getModelCode());
					configuration.setApiSecretCode(config.getSecretId());
					configuration.setBaseUrl(config.getBaseUrl());
					configuration.setDefaultModel(config.getSetAsDefaultModel());
					configureModelValidating(supportLogic, configuration, config, operationsOutput, result);
				} catch (Throwable th) {
					operationsOutput.add(OperationStatus.of(th));
				}
			}
				break;
			}

		}
		OperationStatus<LLMSModelsCreationResult> out = new OperationStatus<>();
		out.setResult(result);
		for (OperationStatus<GBaseModelConfig> res : operationsOutput) {
			if (res.getResult() != null) {
				result.getCreated().add(res.getResult());
			}
			if (res.isHasErrorMessages()) {
				out.getMessages().addAll(res.getMessages());
			}
		}

		return out;
	}

}