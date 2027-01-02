/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import ai.gebo.model.OperationStatus;
import ai.gebo.model.GUserMessage;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.IGVoiceCheckedConfig;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck.Outcome;

/**
 * How the voice of a model is tried when it is set (see {@link GModelVoiceCheck}): the
 * recordings a hearing model is given, the sentence a speaking one reads and how their
 * answers are judged.
 */
public final class GModelVoiceTests {
	public static final String WAV = "audio/wav";
	/** One of these, at random, so that an answer not coming from the recording does not pass. */
	static final List<String> WORDS = List.of("telescope", "umbrella", "pineapple");
	/** What goes with the recording: it never tells the word. */
	static final String HEARING_PROMPT = "Listen to the attached recording. It says one word after \"The word is\". "
			+ "Reply with that word only. If there is no recording you can hear, reply with NONE.";
	/** A question: a model that answers it instead of reading it is found out. */
	static final String SPOKEN_TEXT = "What is the capital of France?";
	/** The least size of a spoken sentence, in any format: less is no speech. */
	private static final int LEAST_AUDIO_BYTES = 500;
	/**
	 * The highest 16 bit sample of a recording without sound. A muted microphone records
	 * zeros and the conversions may add a rounding; speech a thousand times quieter than the
	 * loudest one still reaches 32.
	 */
	private static final int SILENCE_PEAK = 3;

	private GModelVoiceTests() {
	}

	static String anyWord() {
		return WORDS.get(ThreadLocalRandom.current().nextInt(WORDS.size()));
	}

	/** The recording of a word, as WAV or as browsers record it (WebM with Opus). */
	static byte[] recording(String word, boolean wav) {
		final String resource = "voice-check/" + word + (wav ? ".wav" : ".webm");
		try (InputStream in = new ClassPathResource(resource, GModelVoiceTests.class.getClassLoader())
				.getInputStream()) {
			return in.readAllBytes();
		} catch (IOException e) {
			throw new IllegalStateException("The recording " + resource + " cannot be read", e);
		}
	}

	/** Whether the bytes are a WAV file, by how they begin. */
	static boolean isWav(byte[] audio) {
		return audio != null && audio.length > 12
				&& new String(audio, 0, 12, StandardCharsets.ISO_8859_1).matches("(?s)RIFF.{4}WAVE");
	}

	/**
	 * Whether a WAV recording has any sound. Only 16 bit PCM is judged, the format the chat
	 * converts to: the others are taken as having some.
	 */
	static boolean hasSound(byte[] wav) {
		final ByteBuffer file = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN);
		boolean pcm16 = false;
		// after "RIFF", size and "WAVE", a list of chunks: name, size and content, padded to even
		for (long at = 12; at + 8 <= wav.length;) {
			final int content = (int) at + 8;
			final String name = new String(wav, (int) at, 4, StandardCharsets.ISO_8859_1);
			final long size = Integer.toUnsignedLong(file.getInt((int) at + 4));
			if ("fmt ".equals(name) && content + 16 <= wav.length) {
				pcm16 = file.getShort(content) == 1 && file.getShort(content + 14) == 16;
			} else if ("data".equals(name)) {
				if (!pcm16) {
					return true;
				}
				// a recording written while it was made may not tell its size
				final long end = size == 0 ? wav.length : Math.min(wav.length, content + size);
				for (int sample = content; sample + 2 <= end; sample += 2) {
					if (Math.abs(file.getShort(sample)) > SILENCE_PEAK) {
						return true;
					}
				}
				return false;
			}
			at = content + size + (size & 1);
		}
		return true;
	}

	static boolean heard(String answer, String word) {
		return answer != null && answer.toLowerCase(Locale.ROOT).contains(word);
	}

	static GModelVoiceCheck result(GBaseModelConfig<?> config, Outcome outcome, String answer, String reason) {
		final GModelVoiceCheck check = new GModelVoiceCheck();
		check.setOutcome(outcome);
		check.setCheckedAt(new Date());
		check.setModelCode(modelOf(config));
		check.setBaseUrl(config != null ? config.getBaseUrl() : null);
		check.setAnswer(shortened(answer));
		check.setReason(shortened(reason));
		return check;
	}

	private static String shortened(String text) {
		return text != null && text.length() > 500 ? text.substring(0, 500) + "..." : text;
	}

	private static String modelOf(GBaseModelConfig<?> config) {
		return config != null && config.getChoosedModel() != null ? config.getChoosedModel().getCode() : null;
	}

	/** Whether what is known still stands for the configuration: same model at the same address. */
	public static boolean standsFor(GModelVoiceCheck check, GBaseModelConfig<?> config) {
		return check != null && (check.getOutcome() == Outcome.PASSED || check.getOutcome() == Outcome.FAILED)
				&& Objects.equals(check.getModelCode(), modelOf(config))
				&& Objects.equals(check.getBaseUrl(), config.getBaseUrl());
	}

	/** The HTTP status an error tells, null when it tells none. */
	private static Integer statusOf(Throwable t) {
		if (t instanceof HttpStatusCodeException http) {
			return http.getStatusCode().value();
		}
		if (t instanceof WebClientResponseException http) {
			return http.getStatusCode().value();
		}
		return RefusedFilesRetryingChatModel.statusOf(t);
	}

	/** Whether the provider did not get to judge the request: it was busy, down or too slow. */
	static boolean unanswered(Throwable failure) {
		for (Throwable t = failure; t != null; t = t.getCause() == t ? null : t.getCause()) {
			final Integer status = statusOf(t);
			if (status != null && (status == 408 || status == 429 || status >= 500)) {
				return true;
			}
			final String name = t.getClass().getSimpleName().toLowerCase(Locale.ROOT);
			if (name.contains("timeout") || name.contains("ratelimit") || name.contains("transientaiexception")
					&& !name.startsWith("non")) {
				return true;
			}
		}
		return false;
	}

	/** Whether the provider refused the recording: as a bad request, or knowing no way to take it (404). */
	static boolean recordingRefused(Throwable failure) {
		if (RefusedFilesRetryingChatModel.refusedAsBadRequest(failure)) {
			return true;
		}
		for (Throwable t = failure; t != null; t = t.getCause() == t ? null : t.getCause()) {
			final Integer status = statusOf(t);
			if (status != null && status == 404) {
				return true;
			}
		}
		return false;
	}

	/** Whether the bytes may be speech: enough of them, and no error page or message. */
	static boolean isAudio(byte[] audio) {
		if (audio == null || audio.length < LEAST_AUDIO_BYTES) {
			return false;
		}
		int first = 0;
		while (first < audio.length && Character.isWhitespace(audio[first])) {
			first++;
		}
		return first < audio.length && audio[first] != '{' && audio[first] != '<';
	}

	/** Whether the model of the configuration passed the test of its voice. */
	public static boolean passed(GBaseModelConfig<?> config) {
		return config instanceof IGVoiceCheckedConfig voice && standsFor(voice.getVoiceCheck(), config)
				&& voice.getVoiceCheck().getOutcome() == Outcome.PASSED;
	}

	/** Whether the model of the configuration failed the last test of its voice; not when it was never tried. */
	public static boolean failed(GBaseModelConfig<?> config) {
		return config instanceof IGVoiceCheckedConfig voice && standsFor(voice.getVoiceCheck(), config)
				&& voice.getVoiceCheck().getOutcome() == Outcome.FAILED;
	}

	/**
	 * What to answer for a new model that was saved: with a warning when it was asked as the
	 * default one and did not become it, having not heard the test recording.
	 */
	public static <T extends GBaseModelConfig> OperationStatus<T> saved(T config, boolean askedAsDefault) {
		if (!askedAsDefault || Boolean.TRUE.equals(config.getDefaultModel())) {
			return OperationStatus.of(config);
		}
		return OperationStatus.of(config, GUserMessage.warnMessage("Saved, not set as default",
				"The model did not pass the test recording: try it again with \"Check again\", or set it as default and save"));
	}
}
