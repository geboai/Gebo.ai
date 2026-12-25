/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.model;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseTextToSpeachModelConfig;
import lombok.Getter;
import lombok.Setter;
import ai.gebo.model.annotations.EntityDescription;

/**
 * The configuration of a text-to-speech model Gebo.ai runs itself through jinfer. The chosen model's code is
 * its model reference ({@code owner/repository:QUANT}, a file in a repository, or
 * {@code modelscope.cn/...}); its file has to be in the local models folder before the model can
 * start.
 */
@Document
@Getter
@Setter
@EntityDescription(description = "A text-to-speech model configuration for jinfer (models run locally by Gebo.ai)", entityCategory = GBaseTextToSpeachModelConfig.class)
public class GJinferTextToSpeechModelConfig extends GBaseTextToSpeachModelConfig<GJinferTextToSpeechModelChoice> implements IGJinferModelConfig {
	/** the companion files, by capability: lexicon (Inflect), voice (Kokoro) */
	private Map<String, String> companions = new HashMap<>();

	/** a playback speed multiplier; null keeps the model pace */
	private Double speed = null;

	/** texts longer than this are refused before synthesis; null or 0 applies 4096 */
	private Integer maxInputChars = null;

	public GJinferTextToSpeechModelConfig() {
	}
}
