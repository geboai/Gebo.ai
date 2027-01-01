/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.openai.services;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.llms.abstraction.layer.model.GTextToSpeechModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.services.IGModelApiAccessReadUtils;
import ai.gebo.llms.abstraction.layer.services.IGModelApiAccessReadUtils.ApiKeyInfo;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.openai.api.utils.IGOpenAIApiUtil;
import ai.gebo.llms.openai.http.OpenAiClientCustomizer;
import ai.gebo.llms.openai.model.GOpenAITextToSpeechModelChoice;
import ai.gebo.llms.openai.model.GOpenAITextToSpeechModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.openai.integration.client.model.OpenAIApiConfig;
import ai.gebo.openai.integration.client.model.OpenAIModel;
import ai.gebo.llms.openai.api.utils.impl.GOpenAIApiUtilImpl;

/**
 * Service to configure and create OpenAI text-to-speech models. AI generated
 * comments
 */
@Service
public class OpenAITextToSpeechModelConfigurationSupportService implements
		IGTextToSpeechModelConfigurationSupportService<GOpenAITextToSpeechModelChoice, GOpenAITextToSpeechModelConfig> {
	@Autowired
	IGModelApiAccessReadUtils apiKeyReader;
	@Autowired
	IGOpenAIApiUtil openaiApiUtil;
	@Autowired
	IGLlmsServiceClientsProviderFactory serviceClientsProviderFactory;
	@Autowired
	ModelRuntimeConfigureHandler configureHandler;

	/**
	 * Static definition of the model type with code and description
	 */
	static final GTextToSpeechModelType type = new GTextToSpeechModelType();
	static {
		type.setCode("openai-tts");
		type.setDescription("OpenAI TTS Service");
		type.setModelConfigurationClass(GOpenAITextToSpeechModelConfig.class.getName());
		type.setProviderId("openai");
		type.setProviderName("OpenAI");
	}

	/**
	 * Implementation of OpenAI's text-to-speech model that extends the abstract
	 * configurable model.
	 */
	class OpenAIConfigurableTextToSpeechModel
			extends GAbstractConfigurableTextToSpeechModel<GOpenAITextToSpeechModelConfig, TextToSpeechModel> {

		/**
		 * Converts text to speech and returns the audio as an InputStream.
		 * 
		 * @param text The text to convert to speech
		 * @return InputStream containing the audio data
		 */
		@Override
		public InputStream call(String text) {
			byte buffer[] = model.call(text);

			return new ByteArrayInputStream(buffer);
		}

		/**
		 * Configures and creates an OpenAI audio speech model using the provided
		 * configuration.
		 * 
		 * @param config The configuration for the model
		 * @param type   The type of text-to-speech model
		 * @return Configured speech model
		 * @throws LLMConfigException If the configuration fails
		 */
		@Override
		protected TextToSpeechModel configureModel(GOpenAITextToSpeechModelConfig config,
				GTextToSpeechModelType type) throws LLMConfigException {
			ApiKeyInfo apiKey;

			apiKey = apiKeyReader.getApiKeyInfo(config);

			String modelName = config.getChoosedModel() != null && config.getChoosedModel().getCode() != null
					&& !config.getChoosedModel().getCode().isBlank() ? config.getChoosedModel().getCode() : "gpt-audio-1.5";
			if (OpenAiAudioChat.isAudioChatModel(modelName)) {
				return OpenAiAudioChat.speech(apiKey.getApiKey(), modelName,
						serviceClientsProviderFactory.get(type.getCode()));
			}
			OpenAiAudioSpeechOptions speechOptions = OpenAiAudioSpeechOptions.builder().apiKey(apiKey.getApiKey()).model(modelName)
					.voice(OpenAiAudioSpeechOptions.Voice.ALLOY)
					.responseFormat(OpenAiAudioSpeechOptions.AudioResponseFormat.MP3).speed(1.0)
					.timeout(OpenAiClientCustomizer
							.requestTimeout(serviceClientsProviderFactory.get(type.getCode())))
					.build();
			OpenAiAudioSpeechModel model = OpenAiAudioSpeechModel.builder()
					.options(speechOptions)
					.httpClientBuilderCustomizer(OpenAiClientCustomizer.from(serviceClientsProviderFactory.get(type.getCode())))
					.build();

			return model;
		}
	}

	/**
	 * Default constructor for the service.
	 */
	public OpenAITextToSpeechModelConfigurationSupportService() {

	}

	/**
	 * Returns the type of text-to-speech model this service supports.
	 * 
	 * @return The GTextToSpeechModelType for OpenAI
	 */
	@Override
	public GTextToSpeechModelType getType() {

		return type;
	}

	/**
	 * Returns available OpenAI text-to-speech model choices.
	 * 
	 * @param config The configuration
	 * @return OperationStatus containing a list of available model choices
	 */
	@Override
	public OperationStatus<List<GOpenAITextToSpeechModelChoice>> getModelChoices(
			GOpenAITextToSpeechModelConfig config) {
		try {
			ApiKeyInfo apiKey = apiKeyReader.getApiKeyInfo(config);
			OpenAIApiConfig apiconfig = new OpenAIApiConfig();
			apiconfig.setProviderId("openai");
			apiconfig.setApiKey(apiKey.getApiKey());
			if (config.getBaseUrl() != null) {
				apiconfig.setBasePath(config.getBaseUrl());
			}
			List<GOpenAITextToSpeechModelChoice> choices = new ArrayList<GOpenAITextToSpeechModelChoice>();
			for (OpenAIModel model : openaiApiUtil.getModels(apiconfig)) {
				if (!isTextToSpeechModel(model.getId())) {
					continue;
				}
				GOpenAITextToSpeechModelChoice choice = new GOpenAITextToSpeechModelChoice();
				choice.setCode(model.getId());
				choice.setDescription(model.getId());
				// the shutdown date OpenAI publishes for the model, said in its description
				choice.setMetaInfos(GOpenAIApiUtilImpl.liveMetaInfos(model, "openai"));
				GOpenAIApiUtilImpl.describe(choice);
				choices.add(choice);
			}
			return OperationStatus.of(choices);
		} catch (Throwable e) {
			return OperationStatus.of(e);
		}
	}

	/**
	 * The OpenAI models listing carries no capability metadata, so the text to speech
	 * models are recognised by the identifiers OpenAI publishes for them (tts-1,
	 * tts-1-hd, gpt-4o-mini-tts, ...); the audio models (gpt-audio-1.5, ...) speak too, see
	 * {@link OpenAiAudioChat}.
	 */
	private static boolean isTextToSpeechModel(String modelId) {
		if (modelId == null) {
			return false;
		}
		return modelId.toLowerCase().contains("tts") || OpenAiAudioChat.isAudioChatModel(modelId);
	}

	/**
	 * Creates a base configuration with default model selection.
	 * 
	 * @param presetModel The preset model to use (not currently used)
	 * @return A new configuration with default values
	 */
	@Override
	public GOpenAITextToSpeechModelConfig createBaseConfiguration(String presetModel) {
		GOpenAITextToSpeechModelConfig config = new GOpenAITextToSpeechModelConfig();
		config.setDescription("OpenAI text to speech provider");
		GOpenAITextToSpeechModelChoice choice = new GOpenAITextToSpeechModelChoice();
		choice.setCode(presetModel != null && !presetModel.isBlank() ? presetModel : "gpt-audio-1.5");
		choice.setDescription(choice.getCode());
		config.setChoosedModel(choice);
		config.setModelTypeCode(getType().getCode());
		return config;
	}

	/**
	 * Creates a configured text-to-speech model using the provided configuration.
	 * 
	 * @param config The configuration to use
	 * @return Configured text-to-speech model
	 * @throws LLMConfigException If configuration fails
	 */
	@Override
	public IGConfigurableTextToSpeechModel<GOpenAITextToSpeechModelConfig> create(GOpenAITextToSpeechModelConfig config)
			throws LLMConfigException {
		OpenAIConfigurableTextToSpeechModel model = new OpenAIConfigurableTextToSpeechModel();
		model.initialize(config, type);
		return model;
	}

	@Override
	public OperationStatus<GOpenAITextToSpeechModelConfig> insertAndConfigure(GOpenAITextToSpeechModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}

}