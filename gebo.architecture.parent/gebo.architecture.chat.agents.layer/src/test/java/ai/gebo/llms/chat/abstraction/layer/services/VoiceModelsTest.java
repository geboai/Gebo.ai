/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.application.messaging.model.DataEndpoint;
import ai.gebo.application.messaging.model.GDataFlowMetaInfos;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTextToSpeachModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck.Outcome;
import ai.gebo.llms.abstraction.layer.model.IGVoiceCheckedConfig;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.IGImageModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.chat.abstraction.layer.services.IGGenericalChatService.ModelProviderCapabilities;
import ai.gebo.llms.chat.abstraction.layer.services.impl.GMediaModelsDataFlowComponent;
import ai.gebo.llms.chat.abstraction.layer.services.impl.GTextToSpeechServiceImpl;
import ai.gebo.llms.chat.abstraction.layer.services.impl.GTranscriptServiceImpl;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;

/** Which model listens and which speaks, by what is configured and how its voice test went. */
@SuppressWarnings({ "rawtypes", "unchecked" })
class VoiceModelsTest {
	private final IGTranscriptModelRuntimeConfigurationDao transcripts = mock(IGTranscriptModelRuntimeConfigurationDao.class);
	private final IGTextToSpeechModelRuntimeConfigurationDao voices = mock(IGTextToSpeechModelRuntimeConfigurationDao.class);
	private final IGChatModelRuntimeConfigurationDao chats = mock(IGChatModelRuntimeConfigurationDao.class);

	/** The configuration of a model tried with the outcome told; null when it never was. */
	private static <C extends GBaseModelConfig & IGVoiceCheckedConfig> C tried(C config, GBaseModelChoice choice,
			String model, Outcome outcome) {
		choice.setCode(model);
		config.setCode(model + "-configuration");
		config.setChoosedModel(choice);
		if (outcome != null) {
			GModelVoiceCheck check = new GModelVoiceCheck();
			check.setModelCode(model);
			check.setOutcome(outcome);
			config.setVoiceCheck(check);
		}
		return config;
	}

	private IGConfigurableTranscriptModel transcript(Outcome outcome) {
		IGConfigurableTranscriptModel model = mock(IGConfigurableTranscriptModel.class);
		GBaseTranscriptModelConfig config = tried(new GBaseTranscriptModelConfig(), new GBaseModelChoice(), "transcriber",
				outcome);
		when(model.getConfig()).thenReturn(config);
		when(transcripts.defaultHandler()).thenReturn(model);
		return model;
	}

	private static IGConfigurableChatModel chat(String code, Outcome outcome) {
		IGConfigurableChatModel model = mock(IGConfigurableChatModel.class);
		GBaseChatModelConfig config = tried(new GBaseChatModelConfig(), new GBaseChatModelChoice(), code, outcome);
		when(model.getConfig()).thenReturn(config);
		when(model.getCode()).thenReturn(code + "-configuration");
		return model;
	}

	private IGConfigurableTextToSpeechModel voice(Outcome outcome) {
		IGConfigurableTextToSpeechModel model = mock(IGConfigurableTextToSpeechModel.class);
		GBaseTextToSpeachModelConfig config = tried(new GBaseTextToSpeachModelConfig(), new GBaseModelChoice(), "reader",
				outcome);
		when(model.getConfig()).thenReturn(config);
		when(voices.defaultHandler()).thenReturn(model);
		return model;
	}

	private Object listening() {
		return VoiceModels.listening(transcripts, chats);
	}

	@Test
	void theTranscriptionModelListensBeforeTheChatOnes() {
		IGConfigurableChatModel hearing = chat("chat", Outcome.PASSED);
		when(chats.defaultHandler()).thenReturn(hearing);
		for (Outcome outcome : new Outcome[] { null, Outcome.PASSED, Outcome.NOT_CHECKED }) {
			assertSame(transcript(outcome), listening(), "tried: " + outcome);
		}
	}

	@Test
	void withoutOneTheDefaultChatModelThatHearsListensThenTheArchitect() {
		assertNull(listening());
		IGConfigurableChatModel architect = chat("architect", Outcome.PASSED);
		when(chats.findByUses(ChatModelsUses.ARCHITECT)).thenReturn(architect);
		for (Outcome outcome : new Outcome[] { null, Outcome.FAILED, Outcome.NOT_CHECKED, Outcome.NOT_CARRIED }) {
			IGConfigurableChatModel deaf = chat("chat", outcome);
			when(chats.defaultHandler()).thenReturn(deaf);
			assertSame(architect, listening(), "the default model tried: " + outcome);
		}
		IGConfigurableChatModel hearing = chat("chat", Outcome.PASSED);
		when(chats.defaultHandler()).thenReturn(hearing);
		assertSame(hearing, listening());
	}

	@Test
	void aTestOfAnotherModelDoesNotCount() {
		IGConfigurableChatModel changed = chat("chat", Outcome.PASSED);
		changed.getConfig().getChoosedModel().setCode("another-chat");
		when(chats.defaultHandler()).thenReturn(changed);
		assertNull(listening());
	}

	@Test
	void aTranscriptionModelThatFailedGivesWayToAChatModelThatHearsOnly() {
		IGConfigurableTranscriptModel failed = transcript(Outcome.FAILED);
		assertSame(failed, listening(), "nothing else listens");
		IGConfigurableChatModel hearing = chat("chat", Outcome.PASSED);
		when(chats.defaultHandler()).thenReturn(hearing);
		assertSame(hearing, listening());
	}

	@Test
	void theCapabilitiesTellWhoListensAndWhoSpeaks() {
		ModelProviderCapabilities none = capabilities();
		assertFalse(none.supportsTranscript || none.supportsSpeech);
		assertNull(none.listeningModel);
		assertNull(none.speakingModel);
		assertNull(none.recordingMimeType);

		IGConfigurableChatModel hearing = chat("chat", Outcome.PASSED);
		hearing.getConfig().getChoosedModel().setDescription("The Chat Model");
		when(chats.defaultHandler()).thenReturn(hearing);
		voice(Outcome.FAILED);
		ModelProviderCapabilities chat = capabilities();
		assertTrue(chat.supportsTranscript);
		assertEquals("The Chat Model", chat.listeningModel);
		assertEquals("audio/wav", chat.recordingMimeType);
		assertFalse(chat.supportsSpeech);
		assertEquals("reader", chat.speakingModel, "configured, though it failed");

		transcript(Outcome.PASSED);
		voice(Outcome.PASSED);
		ModelProviderCapabilities dedicated = capabilities();
		assertEquals("transcriber", dedicated.listeningModel);
		assertNull(dedicated.recordingMimeType, "it takes the recordings as browsers make them");
		assertTrue(dedicated.supportsSpeech);
	}

	private ModelProviderCapabilities capabilities() {
		return VoiceModels.withVoice(
				new ModelProviderCapabilities("chat", listening() != null, VoiceModels.speaking(voices) != null, false,
						false, List.of()),
				VoiceModels.listening(transcripts, chats), voices);
	}

	@Test
	void aRecordingIsWrittenDownByTheModelThatListensAndTheAuditNamesIt() throws Exception {
		SecurityEvent event = mock(SecurityEvent.class);
		when(event.getDetails()).thenReturn(new java.util.HashMap<>());
		IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
		when(audit.newSecurityEvent()).thenReturn(event);
		GTranscriptServiceImpl service = new GTranscriptServiceImpl(transcripts, chats, audit);
		assertFalse(service.isEnabled());
		assertThrows(LLMConfigException.class, () -> service.transcript(new ByteArrayInputStream(new byte[3])));

		byte[] recording = { 1, 2, 3 };
		IGConfigurableChatModel hearing = chat("chat", Outcome.PASSED);
		when(hearing.writeDown(recording)).thenReturn("the question");
		when(chats.defaultHandler()).thenReturn(hearing);
		assertTrue(service.isEnabled());
		assertEquals("the question", service.transcript(new ByteArrayInputStream(recording)));
		verify(event).setResourceId("chat-configuration");

		IGConfigurableTranscriptModel dedicated = transcript(null);
		when(dedicated.call(any(InputStream.class))).thenReturn("written by the transcriber");
		assertEquals("written by the transcriber", service.transcript(new ByteArrayInputStream(recording)));
	}

	@Test
	void aVoiceThatFailedItsTestIsNotEnabled() {
		GTextToSpeechServiceImpl service = new GTextToSpeechServiceImpl(voices, null);
		assertFalse(service.isEnabled());
		voice(Outcome.FAILED);
		assertFalse(service.isEnabled());
		voice(null);
		assertTrue(service.isEnabled());
	}

	@Test
	void theDataFlowReportShowsTheModelTheRecordingsGoTo() {
		IGConfigurableChatModel architect = chat("architect", Outcome.PASSED);
		GBaseChatModelConfig config = (GBaseChatModelConfig) architect.getConfig();
		config.setBaseUrl("https://models.example.com");
		config.getVoiceCheck().setBaseUrl("https://models.example.com");
		when(chats.findByUses(ChatModelsUses.ARCHITECT)).thenReturn(architect);
		GDataFlowMetaInfos flow = new GMediaModelsDataFlowComponent(provider(transcripts), provider(voices),
				provider(mock(IGImageModelRuntimeConfigurationDao.class)), provider(chats)).getDataFlowMetaInfos();
		DataEndpoint model = flow.getDataEndpoints().stream().filter(e -> "media-model-transcript".equals(e.getId()))
				.findFirst().orElseThrow();
		assertEquals("Chat model listening to the spoken questions (architect)", model.getDescription());
		assertEquals("https://models.example.com", model.getEndpoint());
	}

	private static <T> ObjectProvider<T> provider(T value) {
		ObjectProvider<T> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(value);
		return provider;
	}
}
