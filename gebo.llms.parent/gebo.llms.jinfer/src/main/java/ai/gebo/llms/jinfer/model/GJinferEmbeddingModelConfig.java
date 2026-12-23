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

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import lombok.Getter;
import lombok.Setter;
import ai.gebo.model.annotations.EntityDescription;

/**
 * The configuration of a embedding model Gebo.ai runs itself through jinfer. The chosen model's code is
 * its model reference ({@code owner/repository:QUANT}, a file in a repository, or
 * {@code modelscope.cn/...}); its file has to be in the local models folder before the model can
 * start.
 */
@Document
@Getter
@Setter
@EntityDescription(description = "An embedding model configuration for jinfer (models run locally by Gebo.ai)", entityCategory = GBaseEmbeddingModelConfig.class)
public class GJinferEmbeddingModelConfig extends GBaseEmbeddingModelConfig<GJinferEmbeddingModelChoice> implements IGJinferModelConfig {
	/** the companion files, by capability */
	private Map<String, String> companions = new HashMap<>();

	/** the batching window and longest text embedded, in tokens; null keeps 2048, 0 takes the model maximum */
	private Integer contextCapacity = null;

	/** the output dimension of a Matryoshka-trained model; null keeps the native one */
	private Integer dimensions = null;

	public GJinferEmbeddingModelConfig() {
	}
}
