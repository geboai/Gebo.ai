/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.model;

import ai.gebo.model.annotations.EntityDescription;

/**
 * The type of a decision model provider: a small dedicated model answering yes/no,
 * choice and score questions about an input (Spring AI's {@code DecisionModel}), used
 * for the decisions a chat model would be too slow or too costly for, such as judging
 * the relevance of a retrieved fragment.
 */
@EntityDescription(description = "A decision model provider type", entityCategory = GModelType.class)
public class GDecisionModelType extends GModelType {

}
