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

import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelChoice;
import lombok.Getter;
import lombok.Setter;
import ai.gebo.model.annotations.EntityDescription;

/** A transcription model Gebo.ai can run itself through jinfer: its code is the model reference. */
@Getter
@Setter
@EntityDescription(description = "A transcription (speech-to-text) model offered by jinfer (models run locally by Gebo.ai)", entityCategory = GBaseTranscriptModelChoice.class)
public class GJinferTranscriptModelChoice extends GBaseTranscriptModelChoice implements IGJinferModelChoice {
	private Boolean cached = null;
	private Long sizeBytes = null;
	private Map<String, String> companions = new HashMap<>();
	private Boolean inCatalog = null;

	public GJinferTranscriptModelChoice() {
	}
}
