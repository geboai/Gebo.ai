/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.openai.services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.openai.models.audio.AudioResponseFormat;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GTranscriptModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.GModelVoiceTests;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.IGModelApiAccessReadUtils;
import ai.gebo.llms.abstraction.layer.services.IGModelApiAccessReadUtils.ApiKeyInfo;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.openai.http.OpenAiClientCustomizer;
import ai.gebo.llms.openai.api.utils.IGOpenAIApiUtil;
import ai.gebo.llms.openai.model.GOpenAITranscriptModelChoice;
import ai.gebo.llms.openai.model.GOpenAITranscriptModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.openai.integration.client.model.OpenAIApiConfig;
import ai.gebo.openai.integration.client.model.OpenAIModel;
import ai.gebo.llms.openai.api.utils.impl.GOpenAIApiUtilImpl;

/**
 * AI generated comments
 * 
 * Service class responsible for configuring and supporting OpenAI transcript
 * models. This service provides functionality to create, configure, and manage
 * OpenAI transcript models that can convert audio to text using OpenAI's
 * Whisper model.
 */
@Service
public class OpenAITranscriptModelConfigurationSupportService implements
		IGTranscriptModelConfigurationSupportService<GOpenAITranscriptModelChoice, GOpenAITranscriptModelConfig> {

	/**
	 * Static transcript model type for OpenAI transcript service
	 */
	static final GTranscriptModelType type = new GTranscriptModelType();
	static {
		type.setCode("openai-transcript");
		type.setDescription("OpenAI transcript service");
		type.setModelConfigurationClass(GOpenAITranscriptModelConfig.class.getName());
		type.setProviderId("openai");
		type.setProviderName("OpenAI");
	}

	/**
	 * Utility for reading API access information
	 */
	private static final String MODELS_DOC_URL = "https://platform.openai.com/docs/models/";

	@Autowired
	IGModelApiAccessReadUtils apiKeyReader;
	@Autowired
	IGOpenAIApiUtil openaiApiUtil;
	@Autowired
	IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;
	@Autowired
	ModelRuntimeConfigureHandler configureHandler;

	/**
	 * Implementation of a configurable transcript model for OpenAI services.
	 * Extends the abstract transcript model and provides OpenAI-specific
	 * functionality.
	 */
	public class OpenAIConfigurableTranscriptModel
			extends GAbstractConfigurableTranscriptModel<GOpenAITranscriptModelConfig, TranscriptionModel> {
		private final Logger LOGGER = LoggerFactory.getLogger(getClass());

		/** The audio models take WAV, the transcription ones what the browsers record. */
		@Override
		public String getRecordingMimeType() {
			return OpenAiAudioChat.isAudioChatModel(safeGetModelCode()) ? GModelVoiceTests.WAV : null;
		}

		/**
		 * Processes the audio from an input stream and returns the transcribed text
		 *
		 * @param audioResource The input stream containing audio data to transcribe
		 * @return The transcribed text from the audio
		 * @throws LLMConfigException If there is an issue with the configuration
		 * @throws IOException
		 */
		@Override
		public String call(InputStream audioResource) throws LLMConfigException, IOException {
			// receiving .webm format, saving and sending deleting after execution
			Path created = null;
			try {
				created = Files.createTempFile("usr-audio", ".webm");
				try (OutputStream os = Files.newOutputStream(created)) {
					IOUtils.copy(audioResource, os);
					Resource resource = new FileSystemResource(created);
					return model.call(new AudioTranscriptionPrompt(resource)).getResult().getOutput();
				}
			} catch (IOException exc) {
				throw new IOException("Handled exception in call",exc);
			} finally {
				try {
					audioResource.close();
				} catch (Throwable t) {
				}
				try {
					if (created!=null) {
						Files.deleteIfExists(created);
					}
				} catch (Throwable t) {
				}
			}
		}

		/**
		 * Configures the OpenAI audio transcription model based on the provided
		 * configuration
		 *
		 * @param config The OpenAI transcript model configuration
		 * @param type   The transcript model type
		 * @return A configured OpenAI audio transcription model
		 * @throws LLMConfigException If there is an issue with configuration or API
		 *                            access
		 */
		@Override
		protected TranscriptionModel configureModel(GOpenAITranscriptModelConfig config,
				GTranscriptModelType type) throws LLMConfigException {
			ApiKeyInfo apiKey;

			apiKey = apiKeyReader.getApiKeyInfo(config);
			org.springframework.ai.openai.OpenAiAudioTranscriptionOptions.Builder builder = OpenAiAudioTranscriptionOptions
					.builder();

			String modelName = config.getChoosedModel() != null && config.getChoosedModel().getCode() != null
					&& !config.getChoosedModel().getCode().isBlank() ? config.getChoosedModel().getCode() : "whisper-1";
			if (OpenAiAudioChat.isAudioChatModel(modelName)) {
				return OpenAiAudioChat.transcription(apiKey.getApiKey(), modelName,
						serviceClientsProviderFactory.get(type.getCode()));
			}
			// json, not text: gpt-4o-transcribe and gpt-4o-mini-transcribe answer json only, json
			// is the format the transcription api answers by default, and Spring AI reads the
			// text out of it (the OpenAI compatible transcript handler asks for json too).
			builder.apiKey(apiKey.getApiKey()).responseFormat(AudioResponseFormat.JSON).temperature(0f).model(modelName);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Transcript model {} ({}) configured with response format json", config.getCode(),
						modelName);
			}
			builder.timeout(OpenAiClientCustomizer.requestTimeout(serviceClientsProviderFactory.get(type.getCode())));
			OpenAiAudioTranscriptionOptions options = builder.build();
			OpenAiAudioTranscriptionModel model = OpenAiAudioTranscriptionModel.builder()
					.options(options)
					.httpClientBuilderCustomizer(OpenAiClientCustomizer.from(serviceClientsProviderFactory.get(type.getCode())))
					.build();

			return model;
		}
	}

	/**
	 * Default constructor for the OpenAI transcript model configuration support
	 * service
	 */
	public OpenAITranscriptModelConfigurationSupportService() {
	}

	/**
	 * Returns the transcript model type supported by this service
	 *
	 * @return The OpenAI transcript model type
	 */
	@Override
	public GTranscriptModelType getType() {
		return type;
	}

	/**
	 * Retrieves available model choices for OpenAI transcript models
	 *
	 * @param config The model configuration
	 * @return Operation status containing a list of available model choices
	 */
	@Override
	public OperationStatus<List<GOpenAITranscriptModelChoice>> getModelChoices(GOpenAITranscriptModelConfig config) {
		try {
			ApiKeyInfo apiKey = apiKeyReader.getApiKeyInfo(config);
			OpenAIApiConfig apiconfig = new OpenAIApiConfig();
			apiconfig.setProviderId("openai");
			apiconfig.setApiKey(apiKey.getApiKey());
			if (config.getBaseUrl() != null) {
				apiconfig.setBasePath(config.getBaseUrl());
			}
			List<GOpenAITranscriptModelChoice> choices = new ArrayList<GOpenAITranscriptModelChoice>();
			for (OpenAIModel model : openaiApiUtil.getModels(apiconfig)) {
				if (!isTranscriptModel(model.getId())) {
					continue;
				}
				GOpenAITranscriptModelChoice choice = new GOpenAITranscriptModelChoice();
				choice.setCode(model.getId());
				choice.setDescription(model.getId());
				// the shutdown date OpenAI publishes for the model, said in its description
				choice.setMetaInfos(GOpenAIApiUtilImpl.liveMetaInfos(model, "openai"));
				GOpenAIApiUtilImpl.describe(choice);
				choice.setInformativeUrl(MODELS_DOC_URL);
				choices.add(choice);
			}
			return OperationStatus.of(choices);
		} catch (Throwable e) {
			return OperationStatus.of(e);
		}
	}

	/**
	 * The OpenAI models listing carries no capability metadata, so the speech to text
	 * models are recognised by the identifiers OpenAI publishes for them (whisper-1,
	 * gpt-4o-transcribe, gpt-4o-mini-transcribe, ...); the audio models (gpt-audio-1.5, ...)
	 * hear too, see {@link OpenAiAudioChat}.
	 */
	private static boolean isTranscriptModel(String modelId) {
		if (modelId == null) {
			return false;
		}
		String id = modelId.toLowerCase();
		return id.contains("whisper") || id.contains("transcribe") || OpenAiAudioChat.isAudioChatModel(id);
	}

	/**
	 * Creates a base configuration for an OpenAI transcript model
	 *
	 * @param presetModel Optional preset model identifier (not used in current
	 *                    implementation)
	 * @return A new OpenAI transcript model configuration with default settings
	 */
	@Override
	public GOpenAITranscriptModelConfig createBaseConfiguration(String presetModel) {
		GOpenAITranscriptModelConfig config = new GOpenAITranscriptModelConfig();
		config.setDescription("OpenAI transcript provider");
		GOpenAITranscriptModelChoice choice = new GOpenAITranscriptModelChoice();
		choice.setCode(presetModel != null && !presetModel.isBlank() ? presetModel : "whisper-1");
		choice.setDescription(choice.getCode());
		config.setChoosedModel(choice);
		config.setModelTypeCode(getType().getCode());
		return config;
	}

	/**
	 * Creates a configurable transcript model based on the provided configuration
	 *
	 * @param config The OpenAI transcript model configuration
	 * @return A configured transcript model ready to use
	 * @throws LLMConfigException If there is an issue with the configuration
	 */
	@Override
	public IGConfigurableTranscriptModel<GOpenAITranscriptModelConfig> create(GOpenAITranscriptModelConfig config)
			throws LLMConfigException {
		OpenAIConfigurableTranscriptModel tModel = new OpenAIConfigurableTranscriptModel();
		tModel.initialize(config, type);
		return tModel;
	}

	@Override
	public OperationStatus<GOpenAITranscriptModelConfig> insertAndConfigure(GOpenAITranscriptModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}
}