/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services;

import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.services.GModelVoiceTests;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.chat.abstraction.layer.services.IGGenericalChatService.ModelProviderCapabilities;

/**
 * Which models listen to the spoken questions and read the answers aloud, by what is
 * configured and how each model did when its voice was tried
 * ({@link ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck}).
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
public final class VoiceModels {
	/** The format the chat models get the spoken questions in. */
	private static final String CHAT_MODEL_RECORDING = GModelVoiceTests.WAV;

	private VoiceModels() {
	}

	/**
	 * The model writing down the spoken questions: the default transcription model; when
	 * there is none, or it failed its last test, the default chat model and then the
	 * system architect one, if they passed theirs. A transcription model that failed is
	 * still used when nothing else listens. Spoken questions are no attached files: the
	 * switch of the recordings sent to the chat models does not concern them.
	 *
	 * @return an {@link IGConfigurableTranscriptModel} or an {@link IGConfigurableChatModel},
	 *         null when no model listens
	 */
	public static IGConfigurableModel listening(IGTranscriptModelRuntimeConfigurationDao transcriptModels,
			IGChatModelRuntimeConfigurationDao chatModels) {
		final IGConfigurableTranscriptModel transcript = transcriptModels != null
				? (IGConfigurableTranscriptModel) transcriptModels.defaultHandler()
				: null;
		if (transcript != null && !GModelVoiceTests.failed(transcript.getConfig())) {
			return transcript;
		}
		if (chatModels != null) {
			final IGConfigurableChatModel chat = chatModels.defaultHandler();
			if (chat != null && GModelVoiceTests.passed(chat.getConfig())) {
				return chat;
			}
			final IGConfigurableChatModel architect = chatModels.findByUses(ChatModelsUses.ARCHITECT);
			if (architect != null && GModelVoiceTests.passed(architect.getConfig())) {
				return architect;
			}
		}
		return transcript;
	}

	/** The model reading the answers: the default text to speech one, unless it failed its last test. */
	public static IGConfigurableTextToSpeechModel speaking(IGTextToSpeechModelRuntimeConfigurationDao speechModels) {
		final IGConfigurableTextToSpeechModel speech = (IGConfigurableTextToSpeechModel) speechModels.defaultHandler();
		return speech != null && !GModelVoiceTests.failed(speech.getConfig()) ? speech : null;
	}

	/**
	 * Adds to the capabilities of a chat the models of its voice. The speaking model is
	 * named also when it failed its test, for who reads them to tell it from none.
	 */
	public static ModelProviderCapabilities withVoice(ModelProviderCapabilities capabilities,
			IGConfigurableModel listening, IGTextToSpeechModelRuntimeConfigurationDao speechModels) {
		capabilities.recordingMimeType = listening instanceof IGConfigurableTranscriptModel transcript
				? transcript.getRecordingMimeType()
				: listening != null ? CHAT_MODEL_RECORDING : null;
		capabilities.listeningModel = nameOf(listening);
		capabilities.speakingModel = nameOf(speechModels.defaultHandler());
		return capabilities;
	}

	private static String nameOf(IGConfigurableModel model) {
		final GBaseModelConfig config = model != null ? model.getConfig() : null;
		final GBaseModelChoice choice = config != null ? config.getChoosedModel() : null;
		if (choice == null) {
			return model != null ? model.getCode() : null;
		}
		return choice.getDescription() != null && !choice.getDescription().isBlank() ? choice.getDescription()
				: choice.getCode();
	}
}
