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

import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import lombok.Getter;
import lombok.Setter;
import ai.gebo.model.annotations.EntityDescription;

/**
 * The configuration of a transcription model Gebo.ai runs itself through jinfer. The chosen model's code is
 * its model reference ({@code owner/repository:QUANT}, a file in a repository, or
 * {@code modelscope.cn/...}); its file has to be in the local models folder before the model can
 * start.
 */
@Document
@Getter
@Setter
@EntityDescription(description = "A transcription (speech-to-text) model configuration for jinfer (models run locally by Gebo.ai)", entityCategory = GBaseTranscriptModelConfig.class)
public class GJinferTranscriptModelConfig extends GBaseTranscriptModelConfig<GJinferTranscriptModelChoice> implements IGJinferModelConfig {
	/** unused by the transcription models jinfer runs; kept for the shared contract */
	private Map<String, String> companions = new HashMap<>();

	public GJinferTranscriptModelConfig() {
	}
}
