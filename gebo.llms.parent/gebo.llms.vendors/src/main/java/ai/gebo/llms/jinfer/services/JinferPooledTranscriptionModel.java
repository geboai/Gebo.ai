/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;

import com.qxotic.jinfer.Transcription;
import com.qxotic.jinfer.spring.ai.JinferTranscriptionModel;

/**
 * A transcription model over a shared jinfer transcription model: it serves concurrent requests
 * itself, up to {@code ai.gebo.jinfer.parallelism} at once. WAV, AIFF and AU are decoded by the JVM;
 * any other format (the browsers' webm) needs ffmpeg on the PATH of this node.
 */
public class JinferPooledTranscriptionModel implements TranscriptionModel {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferPooledTranscriptionModel.class);
	private final JinferPipelines.Lease<JinferTranscriptionModel> pipelines;
	private final String name;

	public JinferPooledTranscriptionModel(JinferPipelines.Lease<JinferTranscriptionModel> pipelines, String name) {
		this.pipelines = pipelines;
		this.name = name;
	}

	@Override
	public AudioTranscriptionResponse call(AudioTranscriptionPrompt prompt) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer transcription " + name + " called");
		}
		return pipelines.call(pipeline -> pipeline.call(prompt));
	}

	/** Transcribes encoded audio bytes. */
	public String transcribe(byte[] audio) {
		final long begin = System.currentTimeMillis();
		final Transcription transcription = pipelines.call(pipeline -> pipeline.transcribe(audio));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer transcription " + name + " of " + audio.length + " bytes in "
					+ (System.currentTimeMillis() - begin) + "ms");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("jinfer transcription " + name + ": " + transcription.text());
		}
		return transcription.text();
	}
}
