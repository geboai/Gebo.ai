/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.aws_bedrock.services;

import ai.gebo.llms.abstraction.layer.model.GModelCarriedMediaTypes;
import org.springframework.ai.content.Media;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.bedrock.converse.BedrockChatOptions;
import org.springframework.ai.bedrock.converse.BedrockProxyChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.aws_bedrock.http.BedrockClientCustomizer;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IChatModelUsageAdvisorFactory;
import ai.gebo.llms.abstraction.layer.services.IGChatModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.aws_bedrock.model.GBedrockChatModelChoice;
import ai.gebo.llms.aws_bedrock.model.GBedrockChatModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrock.model.ModelModality;

/**
 * Chat model configuration support for AWS Bedrock, backed by the Spring AI
 * unified Bedrock Converse API ({@link BedrockProxyChatModel}). This single
 * model type transparently serves every Bedrock chat family (Anthropic Claude,
 * Amazon Nova, Meta Llama, Mistral, Cohere Command, AI21 ...) with tool calling
 * and multimodal support.
 */
@Service
@AllArgsConstructor
public class BedrockChatModelConfigurationSupportService
		implements IGChatModelConfigurationSupportService<GBedrockChatModelChoice, GBedrockChatModelConfig> {

	private static final Logger LOGGER = LoggerFactory.getLogger(BedrockChatModelConfigurationSupportService.class);

	static final GChatModelType type = new GChatModelType();
	static {
		type.setCode("chat-aws-bedrock");
		type.setDescription("Chat models hosted on AWS Bedrock (Converse API)");
		type.setModelConfigurationClass(GBedrockChatModelConfig.class.getName());
		type.setProviderId("aws-bedrock");
		type.setProviderName("Amazon Web Services");
	}

	final BedrockCredentialsResolver credentialsResolver;
	/**
	 * Supplies the configured connect/read timeouts and retry budget
	 * ({@code ai.gebo.llms.default.clients.config}); the AWS SDK defaults are
	 * tighter and are not otherwise overridable from configuration.
	 */
	final IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;
	final BedrockFoundationModelsLookupService modelsLookupService;
	final IGToolCallbackSourceRepositoryPattern functionsRepo;
	final ModelRuntimeConfigureHandler configureHandler;
	final IGDocumentContentRendererProvider documentContentRenderProvider;
	final IChatModelUsageAdvisorFactory usageAdvisorFactory;
	final ObservationRegistry observationRegistry;
	/** The library the parameter rules of the chat models are read from. */
	final IGModelsLibraryDao modelsLibrary;

	class BedrockConfigurableChatModel
			extends GAbstractConfigurableChatModel<GBedrockChatModelConfig, BedrockProxyChatModel> {

		@Override
		public GModelCarriedMediaTypes getCarriedMediaTypes() {
			return carriedMediaTypes(getConfig() != null && getConfig().getChoosedModel() != null
					? getConfig().getChoosedModel().getCode()
					: null);
		}

		public BedrockConfigurableChatModel(IGDocumentContentRendererProvider rendererFactory,
				IGToolCallbackSourceRepositoryPattern toolCallbacksRepository,
				IChatModelUsageAdvisorFactory usageAdvisorFactory, ObservationRegistry observationRegistry, IGModelsLibraryDao modelsLibrary) {
			super(rendererFactory, toolCallbacksRepository, usageAdvisorFactory, observationRegistry, modelsLibrary);
		}

		@Override
		protected BedrockProxyChatModel configureModel(GBedrockChatModelConfig config, GChatModelType type)
				throws LLMConfigException {

			AwsCredentialsProvider credentials = credentialsResolver.resolveCredentials(config.getApiSecretCode());
			Region region = credentialsResolver.resolveRegion(config.getApiSecretCode());

			BedrockChatOptions.Builder builder = BedrockChatOptions.builder();
			if (config.getChoosedModel() != null) {
				builder.model(config.getChoosedModel().getCode());
			}
			if (config.getTemperature() != null) {
				builder.temperature(config.getTemperature());
			}
			if (config.getTopP() != null && config.getTopP() > 0) {
				builder.topP(config.getTopP());
			}
			// The generation cap: the configured one, else the default sized on the model's context
			// window, never more than the budgets reserve (see maxTokensOf); a model left without one generates up to its own maximum.
			final Integer maxGeneratedTokens = maxTokensOf(config);
			if (maxGeneratedTokens != null) {
				builder.maxTokens(maxGeneratedTokens);
			}
			if (!toolNames.isEmpty()) {
				List<ToolCallback> functions = functionsRepo.getTools(toolNames);
				// The condition above tests the tool names that were REQUESTED. getTools filters
				// the callbacks actually available by those names, so it can return fewer - or
				// none at all, when the source that exports them failed. Configuring the model
				// from the request rather than from what resolved leaves it declaring tools it
				// will never send.
				if (functions != null && !functions.isEmpty()) {
					builder.toolCallbacks(functions);
				} else {
					logToolsNotRegistered(LOGGER, config.getCode(), functions);
				}
			}
			BedrockChatOptions options = builder.build();


			// The builder defaults asyncReadTimeout and socketTimeout to 30s and
			// connectionTimeout to 5s, which cut long streamed generations well before
			// the configured response timeout.
			java.time.Duration requestTimeout = BedrockClientCustomizer
					.requestTimeout(serviceClientsProviderFactory.get(type.getCode()));
			java.time.Duration connectTimeout = BedrockClientCustomizer
					.connectTimeout(serviceClientsProviderFactory.get(type.getCode()));
			BedrockProxyChatModel.Builder modelBuilder = BedrockProxyChatModel.builder()
					.credentialsProvider(credentials)
					.region(region)
					.timeout(requestTimeout)
					.asyncReadTimeout(requestTimeout)
					.socketTimeout(requestTimeout)
					.connectionTimeout(connectTimeout)
					.connectionAcquisitionTimeout(connectTimeout)
					.options(options)
					.observationRegistry(observationRegistry);
			// The thinking the configuration asks for, on the models whose efforts the
			// parameter rules know (Claude): Spring AI's options cannot carry it, the
			// model's own clients add it to each request (BedrockClaudeThinking)
			String effort = parameterRules != null && parameterRules.knowsEfforts()
					? reasoningEffortFor(config.getThinking())
					: null;
			if (effort != null) {
				software.amazon.awssdk.core.document.Document thinking = BedrockClaudeThinking.fields(effort);
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Chat model {} thinking {} sent as {}", config.getCode(), config.getThinking(), thinking);
				}
				modelBuilder
						.bedrockRuntimeClient(BedrockClaudeThinking.syncClient(credentials, region, requestTimeout,
								connectTimeout, thinking))
						.bedrockRuntimeAsyncClient(BedrockClaudeThinking.asyncClient(credentials, region,
								requestTimeout, connectTimeout, thinking));
			} else if (config.getThinking() != null && LOGGER.isDebugEnabled()) {
				LOGGER.debug("Chat model {} thinking {}: nothing sent, the model's rules list no matching effort",
						config.getCode(), config.getThinking());
			}
			return modelBuilder.build();
		}

		@Override
		public boolean isSupportsFunctionsCall() {
			return true;
		}

		@Override
		protected IGConfigurableChatModel cloneMeWithInjection() {
			return new BedrockConfigurableChatModel(rendererFactory, toolCallbacksRepository, usageAdvisorFactory,
					observationRegistry, modelsLibrary);
		}
	}

	/**
	 * The generation cap of the requests: the configured one as it is, else the default
	 * sized on the context window, within the maximum the chosen model can generate
	 * (4,000 tokens for Llama 3.3, 10,000 for Nova Pro).
	 */
	static Integer maxTokensOf(GBedrockChatModelConfig config) {
		final Integer cap = GAbstractConfigurableChatModel.maxGeneratedTokensOf(config);
		final boolean configured = config.getMaxGeneratedTokens() != null && config.getMaxGeneratedTokens() > 0;
		if (cap == null || configured || config.getChoosedModel() == null
				|| config.getChoosedModel().getMetaInfos() == null) {
			return cap;
		}
		final Integer modelMaximum = config.getChoosedModel().getMetaInfos().getMaxOutputToken();
		return modelMaximum != null && modelMaximum > 0 ? Integer.valueOf(Math.min(cap, modelMaximum)) : cap;
	}

	@Override
	public GChatModelType getType() {
		return type;
	}

	@Override
	public IGConfigurableChatModel<GBedrockChatModelConfig> create(GBedrockChatModelConfig config)
			throws LLMConfigException {
		BedrockConfigurableChatModel model = new BedrockConfigurableChatModel(documentContentRenderProvider,
				functionsRepo, usageAdvisorFactory, observationRegistry, modelsLibrary);
		model.initialize(config, type);
		return model;
	}

	@Override
	public OperationStatus<List<GBedrockChatModelChoice>> getModelChoices(GBedrockChatModelConfig config) {
		return modelsLookupService.listModels(config.getApiSecretCode(), ModelModality.TEXT,
				GBedrockChatModelChoice::new);
	}

	@Override
	public GBedrockChatModelConfig createBaseConfiguration(String presetModel) {
		GBedrockChatModelConfig clean = new GBedrockChatModelConfig();
		clean.setChoosedModel(new GBedrockChatModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("chat model " + presetModel);
		clean.setDescription("AWS Bedrock chat model " + presetModel);
		clean.setModelTypeCode(getType().getCode());
		return clean;
	}

	@Override
	public OperationStatus<GBedrockChatModelConfig> insertAndConfigure(GBedrockChatModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}

	/**
	 * Spring AI's Bedrock chat model carries the picture, document and video types of
	 * its format maps and raises "Unsupported media format" on any other, audio
	 * included (BedrockMediaFormat, 2.1.0-RC2). The types are read from the same
	 * constants its maps are keyed by.
	 */
	@Override
	public GModelCarriedMediaTypes carriedMediaTypes(String modelCode) {
		return GModelCarriedMediaTypes.none()
				.images(types(Media.Format.IMAGE_JPEG, Media.Format.IMAGE_PNG, Media.Format.IMAGE_GIF,
						Media.Format.IMAGE_WEBP))
				.documents(types(Media.Format.DOC_PDF, Media.Format.DOC_CSV, Media.Format.DOC_DOC,
						Media.Format.DOC_DOCX, Media.Format.DOC_XLS, Media.Format.DOC_XLSX, Media.Format.DOC_HTML,
						Media.Format.DOC_TXT, Media.Format.DOC_MD))
				.video(types(Media.Format.VIDEO_MKV, Media.Format.VIDEO_MOV, Media.Format.VIDEO_MP4,
						Media.Format.VIDEO_WEBM, Media.Format.VIDEO_FLV, Media.Format.VIDEO_MPEG,
						Media.Format.VIDEO_WMV, Media.Format.VIDEO_THREE_GP));
	}

	private static String[] types(org.springframework.util.MimeType... types) {
		return java.util.Arrays.stream(types).map(t -> t.getType() + "/" + t.getSubtype()).toArray(String[]::new);
	}
}
