/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.model;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseDecisionModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseRankerModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTextToSpeachModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;

/**
 * The kinds of model jinfer runs, as the catalog and the downloads name them. Each kind keeps its
 * model files in its own folder of the models area ({@link #folderName()}).
 */
public enum JinferModelKind {
	CHAT("chat-models"), EMBEDDING("embedding-models"), RANKER("ranker-models"), DECISION("decision-models"),
	TEXT_TO_SPEECH("text-to-speech-models"), TRANSCRIPT("transcript-models");

	private final String folderName;

	JinferModelKind(String folderName) {
		this.folderName = folderName;
	}

	/** The folder of the models area holding the files of this kind's models. */
	public String folderName() {
		return folderName;
	}

	/** The kind of a model configuration, by the base class it extends; null for none of them. */
	public static JinferModelKind of(GBaseModelConfig<?> config) {
		if (config instanceof GBaseChatModelConfig) {
			return CHAT;
		} else if (config instanceof GBaseEmbeddingModelConfig) {
			return EMBEDDING;
		} else if (config instanceof GBaseRankerModelConfig) {
			return RANKER;
		} else if (config instanceof GBaseDecisionModelConfig) {
			return DECISION;
		} else if (config instanceof GBaseTextToSpeachModelConfig) {
			return TEXT_TO_SPEECH;
		} else if (config instanceof GBaseTranscriptModelConfig) {
			return TRANSCRIPT;
		}
		return null;
	}
}
