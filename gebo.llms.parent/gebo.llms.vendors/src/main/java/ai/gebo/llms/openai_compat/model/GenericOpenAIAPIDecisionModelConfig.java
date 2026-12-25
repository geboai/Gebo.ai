/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.openai_compat.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseDecisionModelConfig;
import ai.gebo.model.annotations.EntityDescription;

/**
 * The configuration of a decision model of an OpenAI compatible provider: the
 * provider's base url (the provider's own by default), the optional token and the
 * chosen model.
 */
@Document
@EntityDescription(description = "A decision model configuration for an OpenAI compatible provider", entityCategory = GBaseDecisionModelConfig.class)
public class GenericOpenAIAPIDecisionModelConfig extends GBaseDecisionModelConfig<GenericOpenAIAPIDecisionModelChoice> {

}
