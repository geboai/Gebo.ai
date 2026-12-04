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
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;

import com.qxotic.jinfer.spring.ai.JinferSpeechModel;

import reactor.core.publisher.Flux;

/**
 * A speech model over a shared jinfer speech model: it serves concurrent requests itself, up to
 * {@code ai.gebo.jinfer.parallelism} at once. The audio is WAV.
 */
public class JinferPooledSpeechModel implements TextToSpeechModel {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferPooledSpeechModel.class);
	private final JinferPipelines.Lease<JinferSpeechModel> pipelines;
	private final String name;

	public JinferPooledSpeechModel(JinferPipelines.Lease<JinferSpeechModel> pipelines, String name) {
		this.pipelines = pipelines;
		this.name = name;
	}

	@Override
	public TextToSpeechResponse call(TextToSpeechPrompt prompt) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer speech " + name + " called");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("jinfer speech " + name + " of: " + prompt.getInstructions().getText());
		}
		return pipelines.call(pipeline -> pipeline.call(prompt));
	}

	@Override
	public Flux<TextToSpeechResponse> stream(TextToSpeechPrompt prompt) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer speech " + name + " streamed");
		}
		return pipelines.stream(pipeline -> pipeline.stream(prompt));
	}
}
