/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.aws_bedrock.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseRankerModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * Configuration for AWS Bedrock reranking models (Amazon Rerank / Cohere
 * Rerank). The native platform ranker abstraction is backed here by the Bedrock
 * Agent Runtime {@code Rerank} operation via the AWS SDK.
 */
@Document
@EntityDescription(description = "A ranker model configuration for Amazon Bedrock", entityCategory = GBaseRankerModelConfig.class)
public class GBedrockRankerModelConfig extends GBaseRankerModelConfig<GBedrockRankerModelChoice> {

	public GBedrockRankerModelConfig() {
	}
}
