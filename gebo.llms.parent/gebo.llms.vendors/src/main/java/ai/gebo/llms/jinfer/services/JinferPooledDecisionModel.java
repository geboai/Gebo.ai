/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;

import com.qxotic.jinfer.spring.ai.JinferDecisionModel;

/** A decision model over a pool of jinfer decision pipelines: each call runs on a free one. */
public class JinferPooledDecisionModel implements DecisionModel {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferPooledDecisionModel.class);
	private final JinferPipelines.Lease<JinferDecisionModel> pipelines;
	private final String name;

	public JinferPooledDecisionModel(JinferPipelines.Lease<JinferDecisionModel> pipelines, String name) {
		this.pipelines = pipelines;
		this.name = name;
	}

	@Override
	public DecisionResponse call(DecisionPrompt prompt) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer decision " + name + " called");
		}
		final DecisionResponse response = pipelines.call(pipeline -> pipeline.call(prompt));
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("jinfer decision " + name + " answered: " + response);
		}
		return response;
	}
}
