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

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import lombok.Getter;
import lombok.Setter;
import ai.gebo.model.annotations.EntityDescription;

/**
 * The configuration of a chat model Gebo.ai runs itself through jinfer. The chosen model's code is
 * its model reference ({@code owner/repository:QUANT}, a file in a repository, or
 * {@code modelscope.cn/...}); its file has to be in the local models folder before the model can
 * start.
 */
@Document
@Getter
@Setter
@EntityDescription(description = "A chat model configuration for jinfer (models run locally by Gebo.ai)", entityCategory = GBaseChatModelConfig.class)
public class GJinferChatModelConfig extends GBaseChatModelConfig<GJinferChatModelChoice> implements IGJinferModelConfig {
	/** the companion files, by capability: media (a multimodal projector), speculation (a draft head) */
	private Map<String, String> companions = new HashMap<>();

	/** the upper bound of the conversation context in tokens; null keeps 8192, 0 takes the model maximum */
	private Integer contextCapacity = null;

	/** finished conversation states kept warm for follow-up requests; null keeps 1 */
	private Integer retainedSessions = null;

	/** the top-k cutoff; 0 disables it, null keeps the model recommendation */
	private Integer topK = null;

	/** the min-p cutoff; null keeps the model recommendation */
	private Double minP = null;

	/** the sampling seed; null draws a new one per request */
	private Long seed = null;

	/** the most tokens spent reasoning; -1 removes the limit, null keeps the family policy */
	private Integer maxReasoningTokens = null;

	/** draft tokens per verification step with a speculation companion; 0 disables it */
	private Integer speculationDepth = null;

	public GJinferChatModelConfig() {
	}
}
