/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.abstraction.layer.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTextToSpeachModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.abstraction.layer.model.GModelCarriedMediaTypes;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck.Outcome;
import ai.gebo.llms.abstraction.layer.services.impl.LLMUsageRecorder;
import ai.gebo.llms.abstraction.layer.services.impl.UsageRecordingTranscriptModel;
import io.micrometer.observation.ObservationRegistry;

/** Every outcome of trying a model's voice, and what each does to the saving of the model. */
@SuppressWarnings({ "rawtypes", "unchecked" })
class ModelVoiceCheckTest {

	/** Recognised by its name, as Spring AI's: it is not on this module's class path. */
	static class NonTransientAiException extends RuntimeException {
		NonTransientAiException(String message) {
			super(message);
		}
	}

	// ---- chat models

	/** A chat model whose provider answers the recording as told; a text is always answered. */
	static class HearingModel extends GAbstractConfigurableChatModel<GBaseChatModelConfig, ChatModel> {
		final List<Media> recordings = new ArrayList<>();
		private final GModelCarriedMediaTypes carried;

		HearingModel(GModelCarriedMediaTypes carried, Function<Media, String> ears) {
			super(null, null, recordingAsIs(), ObservationRegistry.NOOP, null);
			this.carried = carried;
			this.config = new GBaseChatModelConfig();
			this.config.setCode("hearing-test");
			GBaseChatModelChoice choice = new GBaseChatModelChoice();
			choice.setCode("model-1");
			this.config.setChoosedModel(choice);
			this.model = mock(ChatModel.class);
			when(this.model.call(any(Prompt.class))).thenAnswer(call -> {
				UserMessage message = (UserMessage) ((Prompt) call.getArgument(0)).getInstructions().get(0);
				if (message.getMedia().isEmpty()) {
					return ModelVoiceCheckTest.answer("OK");
				}
				recordings.add(message.getMedia().get(0));
				assertTrue(GModelVoiceTests.WORDS.stream().noneMatch(message.getText()::contains),
						"the request must not tell the word");
				return ModelVoiceCheckTest.answer(ears.apply(message.getMedia().get(0)));
			});
		}

		@Override
		public GModelCarriedMediaTypes getCarriedMediaTypes() {
			return carried;
		}

		@Override
		protected IGConfigurableChatModel cloneMeWithInjection() {
			throw new UnsupportedOperationException();
		}

		@Override
		protected ChatModel configureModel(GBaseChatModelConfig config, GChatModelType type) {
			return model;
		}
	}

	private static IChatModelUsageAdvisorFactory recordingAsIs() {
		IChatModelUsageAdvisorFactory usage = mock(IChatModelUsageAdvisorFactory.class);
		when(usage.recording(any(), any(), any(), any())).thenAnswer(call -> call.getArgument(0));
		return usage;
	}

	private static ChatResponse answer(String text) {
		return new ChatResponse(List.of(new Generation(new AssistantMessage(text))));
	}

	private static final GModelCarriedMediaTypes AUDIO = GModelCarriedMediaTypes.none().audio("audio/wav");

	/** Which word a recording says, by its bytes. */
	private static String wordOf(byte[] recording, boolean wav) {
		return GModelVoiceTests.WORDS.stream().filter(w -> Arrays.equals(recording, GModelVoiceTests.recording(w, wav)))
				.findFirst().orElseThrow();
	}

	private static GModelVoiceCheck savedChat(GModelCarriedMediaTypes carried, Function<Media, String> ears) {
		HearingModel model = new HearingModel(carried, ears);
		assertDoesNotThrow(model::testCall, "what the model hears never prevents saving it");
		return model.getConfig().getVoiceCheck();
	}

	@Test
	void aChatModelWritesDownARecordingWithoutAnsweringIt() throws LLMConfigException {
		byte[] wav = GModelVoiceTests.recording("umbrella", true);
		HearingModel model = new HearingModel(AUDIO, m -> " What is the capital of France? ");
		assertEquals("What is the capital of France?", model.writeDown(wav));
		assertTrue(Arrays.equals(wav, model.recordings.get(0).getDataAsByteArray()));
		assertEquals("audio/wav", model.recordings.get(0).getMimeType().toString());

		assertEquals("", new HearingModel(AUDIO, m -> "NO_SPEECH.").writeDown(wav), "a recording without words");
		assertEquals("", new HearingModel(AUDIO, m -> null).writeDown(wav));
		assertThrows(LLMConfigException.class, () -> model.writeDown(GModelVoiceTests.recording("umbrella", false)),
				"what browsers record is converted before");
		assertEquals(1, model.recordings.size());
	}

	/** 16 bit PCM samples, one channel, as the chat converts its recordings. */
	private static byte[] wavOf(int dataSize, int... samples) {
		ByteBuffer wav = ByteBuffer.allocate(44 + samples.length * 2).order(ByteOrder.LITTLE_ENDIAN);
		wav.put("RIFF".getBytes()).putInt(36 + samples.length * 2).put("WAVEfmt ".getBytes()).putInt(16);
		wav.putShort((short) 1).putShort((short) 1).putInt(16000).putInt(32000).putShort((short) 2).putShort((short) 16);
		wav.put("data".getBytes()).putInt(dataSize);
		for (int sample : samples) {
			wav.putShort((short) sample);
		}
		return wav.array();
	}

	@Test
	void aRecordingWithoutSoundHasNoWordsAndIsNotSent() throws LLMConfigException {
		HearingModel model = new HearingModel(AUDIO, m -> "But you know");
		assertEquals("", model.writeDown(wavOf(96000, new int[48000])), "a muted microphone");
		assertEquals("", model.writeDown(wavOf(6, 1, -1, 3)), "the rounding of a conversion");
		assertEquals("", model.writeDown(wavOf(0)), "nothing recorded");
		assertTrue(model.recordings.isEmpty());

		assertEquals("But you know", model.writeDown(wavOf(6, 0, -32, 0)), "speech, very quiet");
		assertEquals("But you know", model.writeDown(wavOf(2, Short.MIN_VALUE)));
		assertEquals("But you know", model.writeDown(wavOf(0, 0, 500)), "its size not told");
		assertEquals("But you know", model.writeDown(wavOf(-1, 0, 500)), "its size not told");
		byte[] otherFormat = wavOf(4, 0, 0);
		otherFormat[20] = 3;
		assertEquals("But you know", model.writeDown(otherFormat), "a format not judged");
		assertEquals(5, model.recordings.size());
	}

	@Test
	void everyTestRecordingHasSound() {
		GModelVoiceTests.WORDS.forEach(w -> assertTrue(GModelVoiceTests.hasSound(GModelVoiceTests.recording(w, true)), w));
	}

	@Test
	void aChatModelThatTellsTheWordHears() {
		GModelVoiceCheck check = savedChat(AUDIO, m -> wordOf(m.getDataAsByteArray(), true).toUpperCase() + ".");
		assertEquals(Outcome.PASSED, check.getOutcome());
		assertEquals("model-1", check.getModelCode());
		assertTrue(check.getCheckedAt() != null && check.getReason() == null);
	}

	@Test
	void anIntegrationWithItsOwnWayForTheRecordingsIsTriedToo() {
		HearingModel model = new HearingModel(GModelCarriedMediaTypes.none(),
				m -> wordOf(m.getDataAsByteArray(), true)) {
			@Override
			protected boolean isRecordingDeliverable() {
				return true;
			}
		};
		assertDoesNotThrow(model::testCall);
		assertEquals(Outcome.PASSED, model.getConfig().getVoiceCheck().getOutcome());
		assertTrue(!model.acceptsMedia("audio/wav"), "the attached recordings are another matter");
	}

	@Test
	void aChatModelThatIgnoresTheRecordingAndGuessesDoesNotHear() {
		GModelVoiceCheck check = savedChat(AUDIO, m -> "The word is apple");
		assertEquals(Outcome.FAILED, check.getOutcome());
		assertEquals("The word is apple", check.getAnswer());
	}

	@Test
	void aRefusedRecordingMeansItDoesNotHear() {
		for (String refusal : List.of("400 - audio input is not supported", "404 - No endpoints found that support input audio")) {
			GModelVoiceCheck check = savedChat(AUDIO, m -> {
				throw new NonTransientAiException(refusal);
			});
			assertEquals(Outcome.FAILED, check.getOutcome(), refusal);
			assertEquals(refusal, check.getReason());
		}
	}

	@Test
	void aBusyProviderTellsNothing() {
		GModelVoiceCheck check = savedChat(AUDIO, m -> {
			throw new NonTransientAiException("429 - rate limit");
		});
		assertEquals(Outcome.NOT_CHECKED, check.getOutcome());
		assertEquals("429 - rate limit", check.getReason());
	}

	@Test
	void whoeverTellsTheStatusABusyProviderIsRecognised() {
		assertTrue(GModelVoiceTests.unanswered(new RuntimeException(
				HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "busy", null, null, null))));
		assertFalse(GModelVoiceTests.unanswered(
				HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "key", null, null, null)));
		assertTrue(GModelVoiceTests.recordingRefused(
				HttpClientErrorException.create(HttpStatus.NOT_FOUND, "none", null, null, null)));
	}

	@Test
	void aConnectionThatCarriesNoRecordingIsToldAndNothingIsSent() {
		HearingModel model = new HearingModel(GModelCarriedMediaTypes.none().images("image/*"), m -> "never");
		assertDoesNotThrow(model::testCall);
		assertEquals(Outcome.NOT_CARRIED, model.getConfig().getVoiceCheck().getOutcome());
		assertTrue(model.recordings.isEmpty());
	}

	@Test
	void whatIsKnownIsNotTriedAgain() {
		HearingModel model = new HearingModel(AUDIO, m -> "apple");
		GModelVoiceCheck known = new GModelVoiceCheck();
		known.setOutcome(Outcome.PASSED);
		model.getConfig().setVoiceCheck(known);
		assertDoesNotThrow(model::testCall);
		assertEquals(known, model.getConfig().getVoiceCheck());
		assertTrue(model.recordings.isEmpty());
	}

	// ---- text to speech models

	private static IGConfigurableTextToSpeechModel<GBaseTextToSpeachModelConfig> voice(Function<String, byte[]> mouth) {
		GBaseTextToSpeachModelConfig config = new GBaseTextToSpeachModelConfig();
		IGConfigurableTextToSpeechModel model = mock(IGConfigurableTextToSpeechModel.class,
				org.mockito.Mockito.CALLS_REAL_METHODS);
		org.mockito.Mockito.doReturn(config).when(model).getConfig();
		org.mockito.Mockito.doAnswer(call -> new ByteArrayInputStream(mouth.apply(call.getArgument(0)))).when(model)
				.call(any());
		return model;
	}

	@Test
	void aVoiceThatSpeaksIsSaved() throws Exception {
		byte[] mp3 = new byte[2000];
		mp3[0] = (byte) 0xFF;
		IGConfigurableTextToSpeechModel<GBaseTextToSpeachModelConfig> model = voice(text -> mp3);
		model.testCall();
		assertEquals(Outcome.PASSED, model.getConfig().getVoiceCheck().getOutcome());
	}

	@Test
	void aVoiceThatDoesNotSpeakIsNotSaved() {
		byte[] message = ("{\"error\":\"" + "x".repeat(1000) + "\"}").getBytes();
		assertThrows(LLMConfigException.class, () -> voice(text -> message).testCall());
		assertThrows(LLMConfigException.class, () -> voice(text -> new byte[0]).testCall());
		LLMConfigException refused = assertThrows(LLMConfigException.class, () -> voice(text -> {
			throw new NonTransientAiException("404 - model retired");
		}).testCall());
		assertTrue(refused.getMessage().endsWith("404 - model retired"), refused.getMessage());
	}

	// ---- transcription models

	interface Ears {
		String hear(byte[] recording) throws IOException;
	}

	private static IGConfigurableTranscriptModel<GBaseTranscriptModelConfig> transcript(String format, Ears ears) {
		GBaseTranscriptModelConfig config = new GBaseTranscriptModelConfig();
		return new IGConfigurableTranscriptModel<>() {
			@Override
			public String getRecordingMimeType() {
				return format;
			}

			@Override
			public String call(InputStream audio) throws IOException {
				return ears.hear(audio.readAllBytes());
			}

			@Override
			public GBaseTranscriptModelConfig getConfig() {
				return config;
			}

			@Override
			public String getCode() {
				return "transcript-test";
			}

			@Override
			public String getDescription() {
				return null;
			}

			@Override
			public ai.gebo.llms.abstraction.layer.model.GTranscriptModelType getType() {
				return null;
			}

			@Override
			public void initialize(GBaseTranscriptModelConfig c, ai.gebo.llms.abstraction.layer.model.GTranscriptModelType t) {
			}

			@Override
			public void reconfigure(GBaseTranscriptModelConfig c) {
			}

			@Override
			public void delete() {
			}
		};
	}

	@Test
	void aTranscriptionModelGetsTheRecordingInItsOwnFormat() throws Exception {
		for (String format : new String[] { null, GModelVoiceTests.WAV }) {
			IGConfigurableTranscriptModel<GBaseTranscriptModelConfig> model = transcript(format,
					recording -> "The word is " + wordOf(recording, format != null) + ".");
			model.testCall();
			assertEquals(Outcome.PASSED, model.getConfig().getVoiceCheck().getOutcome());
		}
	}

	@Test
	void theUsageRecordingAroundATranscriptionModelTriesItToo() throws Exception {
		LLMUsageRecorder recorder = mock(LLMUsageRecorder.class);
		AtomicInteger recorded = new AtomicInteger();
		when(recorder.begin(any(), any(), any(), any())).thenAnswer(call -> {
			recorded.incrementAndGet();
			return mock(LLMUsageRecorder.Call.class);
		});
		IGConfigurableTranscriptModel<GBaseTranscriptModelConfig> model = transcript(GModelVoiceTests.WAV,
				recording -> wordOf(recording, true));
		new UsageRecordingTranscriptModel<>(model, recorder).testCall();
		assertEquals(Outcome.PASSED, model.getConfig().getVoiceCheck().getOutcome());
		assertEquals(1, recorded.get());
	}

	@Test
	void aTranscriptionModelThatMisheardOrWasNotAnsweredIsSaved() throws Exception {
		IGConfigurableTranscriptModel<GBaseTranscriptModelConfig> misheard = transcript(null, r -> "The bird is tall");
		misheard.testCall();
		assertEquals(Outcome.FAILED, misheard.getConfig().getVoiceCheck().getOutcome());
		assertEquals("The bird is tall", misheard.getConfig().getVoiceCheck().getAnswer());
		IGConfigurableTranscriptModel<GBaseTranscriptModelConfig> slow = transcript(null, r -> {
			throw new java.net.SocketTimeoutException("Read timed out");
		});
		slow.testCall();
		assertEquals(Outcome.NOT_CHECKED, slow.getConfig().getVoiceCheck().getOutcome());
	}

	@Test
	void aTranscriptionModelWhoseProviderRefusesTheRecordingIsNotSaved() {
		LLMConfigException refused = assertThrows(LLMConfigException.class, () -> transcript(null, r -> {
			throw new NonTransientAiException("401 - wrong key");
		}).testCall());
		assertTrue(refused.getMessage().endsWith("401 - wrong key"), refused.getMessage());
	}

	// ---- what is known

	@Test
	void whatIsKnownStandsForTheSameModelAtTheSameAddress() {
		GBaseChatModelConfig config = new GBaseChatModelConfig();
		GBaseChatModelChoice choice = new GBaseChatModelChoice();
		choice.setCode("model-1");
		config.setChoosedModel(choice);
		config.setBaseUrl("http://a");
		GModelVoiceCheck check = GModelVoiceTests.result(config, Outcome.FAILED, null, null);
		assertTrue(GModelVoiceTests.standsFor(check, config));
		config.setBaseUrl("http://b");
		assertFalse(GModelVoiceTests.standsFor(check, config));
		config.setBaseUrl("http://a");
		choice.setCode("model-2");
		assertFalse(GModelVoiceTests.standsFor(check, config));
		choice.setCode("model-1");
		check.setOutcome(Outcome.NOT_CHECKED);
		assertFalse(GModelVoiceTests.standsFor(check, config), "what is not known is tried at the next save");
		assertNull(new GBaseChatModelConfig().getVoiceCheck());
	}
}
