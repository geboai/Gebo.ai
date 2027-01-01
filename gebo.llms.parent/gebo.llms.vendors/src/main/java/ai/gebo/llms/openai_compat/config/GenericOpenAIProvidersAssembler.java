/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

/**
 * AI generated comments
 * 
 * Configuration class responsible for assembling and registering OpenAI-compatible
 * chat and embedding model providers to their respective repositories.
 * This class handles the configuration and setup of both generic OpenAI API chat models
 * and embedding models based on configuration provided.
 */
package ai.gebo.llms.openai_compat.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IChatModelUsageAdvisorFactory;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGImageModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGDecisionModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.ILLMTypeFiltrerRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.abstraction.layer.vectorstores.IGVectorStoreFactoryProvider;
import ai.gebo.llms.openai.api.utils.IGOpenAIApiUtil;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIChatModelTypeConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIEmbeddingModelTypeConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIImageModelTypeConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIRankerModelTypeConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIDecisionModelTypeConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAITextToSpeechModelType;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAITranscriptModelType;
import ai.gebo.llms.openai_compat.services.GenericOpenAIAPIChatModelConfigurationSupportService;
import ai.gebo.llms.openai_compat.services.GenericOpenAIAPIEmbeddingModelConfigurationSupportService;
import ai.gebo.llms.openai_compat.services.GenericOpenAIAPIImageModelConfigurationSupportService;
import ai.gebo.llms.openai_compat.services.GenericOpenAIAPITextToSpeechModelConfigurationSupportService;
import ai.gebo.llms.openai_compat.services.GenericOpenAIAPITranscriptModelConfigurationSupportService;
import ai.gebo.llms.openai_compat.services.GenericOpenAIAPIRankerModelConfigurationSupportService;
import ai.gebo.llms.openai_compat.services.GenericOpenAIAPIDecisionModelConfigurationSupportService;
import ai.gebo.llms.openai_compat.services.ModelsListProviderProxyService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import io.micrometer.observation.ObservationRegistry;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class GenericOpenAIProvidersAssembler {
	/**
	 * Configuration containing OpenAI-compatible providers settings
	 */
	final GenericOpenAICompatibleProvidersConfig config;

	/**
	 * Repository for chat model configuration support services
	 */
	final IGChatModelConfigurationSupportServiceRepositoryPattern chatModelProvidersRepo;

	/**
	 * Repository for embedding model configuration support services
	 */
	final IGEmbeddingModelConfigurationSupportServiceRepositoryPattern embeddingModelProvidersRepo;

	final IGTextToSpeechModelConfigurationSupportServiceRepositoryPattern textToSpeechProvidersRepo;

	final IGTranscriptModelConfigurationSupportServiceRepositoryPattern transcriptsProvidersRepo;

	final IGImageModelConfigurationSupportServiceRepositoryPattern imagesProvidersRepo;

	final IGRankerModelConfigurationSupportServiceRepositoryPattern rankerProvidersRepo;
	final IGDecisionModelConfigurationSupportServiceRepositoryPattern decisionProvidersRepo;
	/**
	 * Service for accessing secrets required by model providers
	 */
	final IGeboSecretsAccessService secretService;

	/**
	 * Utility for interacting with OpenAI API
	 */
	final IGOpenAIApiUtil openaiApiUtil;

	/**
	 * Repository for tool/function callbacks
	 */
	final IGToolCallbackSourceRepositoryPattern functionsRepo;

	/**
	 * Provider for vector store factories
	 */
	final IGVectorStoreFactoryProvider storeFactoryProvider;

	/**
	 * Service that provides model listing capabilities
	 */
	final ModelsListProviderProxyService modelsListProxyService;

	/**
	 * Factory for creating LLM service clients
	 */
	final IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;
	final ModelRuntimeConfigureHandler configureHandler;
	final ILLMTypeFiltrerRepositoryPattern llmTypeFiltrerRepoPattern;
	final IGDocumentContentRendererProvider documentsContentRendererProvider;
	final IChatModelUsageAdvisorFactory usageAdvisorFactory;
	final ObservationRegistry observationRegistry;
	final IGModelsLibraryDao modelsLibrary;
	/** Tells the language of the person a text is spoken to. */
	final IGSecurityService securityService;

	/**
	 * Initializes and registers all configured OpenAI-compatible providers. This
	 * method creates provider instances for both chat and embedding models and adds
	 * them to their respective repositories.
	 */
	@PostConstruct
	public void assemble() {
		// Initialize chat model providers if configured
		if (config.getChatModelProviders() != null) {
			for (GenericOpenAIChatModelTypeConfig pc : config.getChatModelProviders()) {
				GenericOpenAIAPIChatModelConfigurationSupportService provider = new GenericOpenAIAPIChatModelConfigurationSupportService(
						pc, secretService, openaiApiUtil, functionsRepo, modelsListProxyService,
						serviceClientsProviderFactory, configureHandler, llmTypeFiltrerRepoPattern,
						documentsContentRendererProvider, usageAdvisorFactory, observationRegistry, modelsLibrary);
				chatModelProvidersRepo.addImplementation(provider);
			}
		}

		// Initialize embedding model providers if configured
		if (config.getEmbeddingModelProviders() != null) {
			for (GenericOpenAIEmbeddingModelTypeConfig pc : config.getEmbeddingModelProviders()) {
				GenericOpenAIAPIEmbeddingModelConfigurationSupportService provider = new GenericOpenAIAPIEmbeddingModelConfigurationSupportService(
						pc, secretService, openaiApiUtil, functionsRepo, storeFactoryProvider, modelsListProxyService,
						serviceClientsProviderFactory, configureHandler, llmTypeFiltrerRepoPattern, observationRegistry, modelsLibrary);
				embeddingModelProvidersRepo.addImplementation(provider);
			}
		}
		if (config.getImageModelProviders() != null) {
			for (GenericOpenAIImageModelTypeConfig pc : config.getImageModelProviders()) {
				GenericOpenAIAPIImageModelConfigurationSupportService provider = new GenericOpenAIAPIImageModelConfigurationSupportService(
						pc, secretService, openaiApiUtil, serviceClientsProviderFactory, configureHandler,
						modelsListProxyService, llmTypeFiltrerRepoPattern);
				imagesProvidersRepo.addImplementation(provider);
			}
		}
		if (config.getTextToSpeechModelProviders() != null) {
			for (GenericOpenAITextToSpeechModelType pc : config.getTextToSpeechModelProviders()) {
				GenericOpenAIAPITextToSpeechModelConfigurationSupportService service = new GenericOpenAIAPITextToSpeechModelConfigurationSupportService(
						pc, secretService, openaiApiUtil, modelsListProxyService, serviceClientsProviderFactory,
						configureHandler, modelsLibrary, securityService);
				textToSpeechProvidersRepo.addImplementation(service);
			}
		}
		if (config.getTranscriptModelProviders() != null) {
			for (GenericOpenAITranscriptModelType pc : config.getTranscriptModelProviders()) {
			GenericOpenAIAPITranscriptModelConfigurationSupportService service = new GenericOpenAIAPITranscriptModelConfigurationSupportService(
					pc, secretService, openaiApiUtil, modelsListProxyService, serviceClientsProviderFactory,
					configureHandler);
				this.transcriptsProvidersRepo.addImplementation(service);
			}
		}
		if (config.getRankerModelProviders() != null) {
			for (GenericOpenAIRankerModelTypeConfig rm : config.getRankerModelProviders()) {
				GenericOpenAIAPIRankerModelConfigurationSupportService service = new GenericOpenAIAPIRankerModelConfigurationSupportService(
						rm, secretService, configureHandler, serviceClientsProviderFactory, modelsListProxyService,
						openaiApiUtil);
				this.rankerProvidersRepo.addImplementation(service);
			}
		}
		if (config.getDecisionModelProviders() != null) {
			for (GenericOpenAIDecisionModelTypeConfig dm : config.getDecisionModelProviders()) {
				GenericOpenAIAPIDecisionModelConfigurationSupportService service = new GenericOpenAIAPIDecisionModelConfigurationSupportService(
						dm, secretService, openaiApiUtil, modelsListProxyService, serviceClientsProviderFactory,
						configureHandler, observationRegistry);
				this.decisionProvidersRepo.addImplementation(service);
			}
		}
	}
}