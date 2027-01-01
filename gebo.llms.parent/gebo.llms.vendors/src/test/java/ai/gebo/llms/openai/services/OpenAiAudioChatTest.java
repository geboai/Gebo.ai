/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.openai.services;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.util.MimeTypeUtils;

/** OpenAI's audio models as a voice: recognised by id, and held to the text they are given. */
class OpenAiAudioChatTest {
	private static final byte[] SPEECH = { 1, 2, 3 };

	private static ChatResponse says(String words) {
		return new ChatResponse(List.of(new Generation(AssistantMessage.builder().content(words)
				.media(List.of(new Media(MimeTypeUtils.parseMimeType("audio/mp3"),
						new org.springframework.core.io.ByteArrayResource(SPEECH))))
				.build())));
	}

	@Test
	void theFamilyIsRecognisedByItsIds() {
		for (String id : List.of("gpt-audio-1.5", "gpt-audio", "gpt-audio-mini", "gpt-4o-audio-preview")) {
			assertTrue(OpenAiAudioChat.isAudioChatModel(id), id);
		}
		for (String id : List.of("gpt-4o-mini-tts", "gpt-4o-transcribe", "gpt-realtime-2.1", "gpt-5.5", "whisper-1",
				"gpt-4o-realtime-audio")) {
			assertFalse(OpenAiAudioChat.isAudioChatModel(id), id);
		}
		assertFalse(OpenAiAudioChat.isAudioChatModel(null));
	}

	@Test
	void theVoiceTakenWhenNoneIsAskedIsOfTheFamily() {
		final OpenAITextToSpeechModelConfigurationSupportService service = new OpenAITextToSpeechModelConfigurationSupportService();
		for (String none : new String[] { null, " " }) {
			assertEquals("gpt-audio-1.5", service.createBaseConfiguration(none).getChoosedModel().getCode());
		}
		assertEquals("gpt-audio", service.createBaseConfiguration("gpt-audio").getChoosedModel().getCode());
	}

	@Test
	void aTextIsReadWhenWhatIsSaidIsTheText() {
		assertTrue(OpenAiAudioChat.sameText("What is the capital of France?", "what is the capital of France"));
		assertTrue(OpenAiAudioChat.sameText("Il totale è di 1.250 € per il mese di marzo, IVA esclusa.",
				"Il totale è di milleduecentocinquanta euro per il mese di marzo, IVA esclusa"));
		assertTrue(OpenAiAudioChat.sameText("12 €", "dodici euro"));
		assertTrue(OpenAiAudioChat.sameText("法国的首都是哪里？", "法国的首都是哪里"));
		assertFalse(OpenAiAudioChat.sameText("What is the capital of France?", "The capital of France is Paris."));
		assertFalse(OpenAiAudioChat.sameText("What is the capital of France?", "Paris"));
		assertFalse(OpenAiAudioChat.sameText("Why?", "Because the knowledge base holds no such document"));
	}

	@Test
	void anAnswerInPlaceOfTheReadingIsAskedOnceMoreThenRefused() {
		ChatModel model = mock(ChatModel.class);
		when(model.call(any(Prompt.class))).thenReturn(says("The capital of France is Paris."),
				says("What is the capital of France?"));
		assertArrayEquals(SPEECH, new OpenAiAudioChat.SpeechModel(model).call("What is the capital of France?"));
		verify(model, times(2)).call(any(Prompt.class));

		ChatModel chatty = mock(ChatModel.class);
		when(chatty.call(any(Prompt.class))).thenReturn(says("Paris"));
		assertThrows(IllegalStateException.class,
				() -> new OpenAiAudioChat.SpeechModel(chatty).call("What is the capital of France?"));
	}

	@Test
	void onlyWavAndMp3RecordingsAreTaken() {
		assertEquals("audio/wav", OpenAiAudioChat.mimeTypeOf("RIFF0000WAVEfmt ".getBytes()));
		assertEquals("audio/mp3", OpenAiAudioChat.mimeTypeOf("ID3 something".getBytes()));
		assertEquals("audio/mp3", OpenAiAudioChat.mimeTypeOf(new byte[] { (byte) 0xFF, (byte) 0xFB, 0, 0, 0 }));
		assertThrows(IllegalArgumentException.class,
				() -> OpenAiAudioChat.mimeTypeOf(new byte[] { 0x1A, 0x45, (byte) 0xDF, (byte) 0xA3, 0 }));
	}
}
