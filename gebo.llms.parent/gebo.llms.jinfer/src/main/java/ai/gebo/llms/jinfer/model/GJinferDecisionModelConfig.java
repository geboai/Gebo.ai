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

import ai.gebo.llms.abstraction.layer.model.GBaseDecisionModelConfig;
import lombok.Getter;
import lombok.Setter;
import ai.gebo.model.annotations.EntityDescription;

/**
 * The configuration of a decision model Gebo.ai runs itself through jinfer. The chosen model's code is
 * its model reference ({@code owner/repository:QUANT}, a file in a repository, or
 * {@code modelscope.cn/...}); its file has to be in the local models folder before the model can
 * start.
 */
@Document
@Getter
@Setter
@EntityDescription(description = "A decision model configuration for jinfer (models run locally by Gebo.ai)", entityCategory = GBaseDecisionModelConfig.class)
public class GJinferDecisionModelConfig extends GBaseDecisionModelConfig<GJinferDecisionModelChoice> implements IGJinferModelConfig {
	/** the companion files, by capability: media (a projector for images, audio and video) */
	private Map<String, String> companions = new HashMap<>();

	/** the reusable state size in tokens; null keeps the engine default */
	private Integer contextCapacity = null;

	/** true answers each question of a prompt alone instead of in order */
	private Boolean independent = null;

	public GJinferDecisionModelConfig() {
	}
}
