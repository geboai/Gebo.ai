/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.services;

import java.util.Map;

import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.conditionevents.model.GConditionEvent;
import ai.gebo.architecture.agents.conditionevents.services.IConditionEventTextRenderer;
import ai.gebo.architecture.agents.conditionevents.services.impl.DefaultConditionEventTextRenderer;
import ai.gebo.architecture.architect.agents.model.WaitedEntityOperation;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionDto;
import ai.gebo.llms.chat.pipelines.service.impl.GAbstractConditionTransportTranslator;

/**
 * Renders an operation the user was asked to do on an entity, answered by an event:
 * what was asked, then what was done and on which entity, by its description or its
 * code, and the source.
 */
@Service
public class EntityOperationConditionEventTextRenderer implements IConditionEventTextRenderer {
	static final String SKIPPED = "skipped";

	@Override
	public String getConditionType() {
		return WaitedEntityOperation.CONDITION_TYPE;
	}

	@Override
	public String render(AgentSuspendedWaitingConditionDto condition, GConditionEvent event) {
		return DefaultConditionEventTextRenderer.statementOf(condition, GAbstractConditionTransportTranslator.STATEMENT)
				+ "\n→ " + outcomeOf(condition, event) + DefaultConditionEventTextRenderer.fromOf(event);
	}

	private static String outcomeOf(AgentSuspendedWaitingConditionDto condition, GConditionEvent event) {
		if (DefaultConditionEventTextRenderer.isDeclined(event)) {
			return DefaultConditionEventTextRenderer.DECLINED;
		}
		final Map<String, Object> done = event.getAttributes();
		final String action = textIn(done, AskUserEntityOperationToolConditionTransportTranslator.FEEDBACK_ACTION);
		final String outcome = switch (action != null ? action : "") {
		case AskUserEntityOperationToolConditionTransportTranslator.INSERTED -> "inserted";
		case AskUserEntityOperationToolConditionTransportTranslator.SAVED -> "updated";
		case AskUserEntityOperationToolConditionTransportTranslator.DELETED -> "deleted";
		default -> null;
		};
		if (outcome == null) {
			return SKIPPED;
		}
		String entity = textIn(done, AskUserEntityOperationToolConditionTransportTranslator.DESCRIPTION);
		if (entity == null) {
			entity = textIn(done, AskUserEntityOperationToolConditionTransportTranslator.CODE);
		}
		if (entity == null && condition != null) {
			// a deletion may be reported without the code
			entity = textIn(condition.getAttributes(), AskUserEntityOperationToolConditionTransportTranslator.CODE);
		}
		return entity != null ? outcome + ": " + entity : outcome;
	}

	private static String textIn(Map<String, Object> attributes, String name) {
		final Object value = attributes != null ? attributes.get(name) : null;
		return value != null && !String.valueOf(value).isBlank() ? String.valueOf(value).strip() : null;
	}
}
