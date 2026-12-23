/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.aws_bedrock.model;

import ai.gebo.llms.abstraction.layer.model.GBaseRankerModelChoice;
import ai.gebo.model.annotations.EntityDescription;

/**
 * Represents a reranking model choice specific to AWS Bedrock (Amazon Rerank /
 * Cohere Rerank), served through the Bedrock Agent Runtime {@code Rerank} API.
 */
@EntityDescription(description = "A ranker model offered by Amazon Bedrock", entityCategory = GBaseRankerModelChoice.class)
public class GBedrockRankerModelChoice extends GBaseRankerModelChoice {

	public GBedrockRankerModelChoice() {
	}
}
