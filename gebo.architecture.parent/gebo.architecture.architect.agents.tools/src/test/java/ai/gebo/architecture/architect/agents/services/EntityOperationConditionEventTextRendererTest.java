/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.agents.conditionevents.model.GConditionEvent;
import ai.gebo.architecture.agents.conditionevents.services.impl.ConditionEventTexts;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;

/** Pins the line of the history for an operation on an entity answered by an event. */
class EntityOperationConditionEventTextRendererTest {
	private final ConditionEventTexts texts = new ConditionEventTexts(
			List.of(new EntityOperationConditionEventTextRenderer()));

	private String lineOf(Map<String, Object> answer) {
		final AgentSuspendedWaitingConditionDto condition = new AgentSuspendedWaitingConditionDto();
		condition.setConditionType("standard-platform-user-editing-operation");
		condition.setConditionId("k1");
		condition.setAttributes(new LinkedHashMap<String, Object>(Map.of("statement", "The customer", "code", "c1")));
		final NetworkOfAgentsSuspendedState state = new NetworkOfAgentsSuspendedState();
		state.setConditions(List.of(condition));
		final GConditionEvent event = new GConditionEvent();
		event.setConditionId("k1");
		event.setSourceSystem("ERP");
		event.setAttributes(new LinkedHashMap<String, Object>(answer));
		return texts.queryOf(state, List.of(event));
	}

	@Test
	void theHistorySaysWhatWasDoneAndOnWhichEntity() {
		assertEquals("The customer\n→ inserted: Rossi (from ERP)",
				lineOf(Map.of("feedbackAction", "INSERTED", "code", "c9", "description", "Rossi")));
		assertEquals("The customer\n→ updated: c1 (from ERP)", lineOf(Map.of("feedbackAction", "SAVED", "code", "c1")));
		assertEquals("The customer\n→ deleted: c1 (from ERP)", lineOf(Map.of("feedbackAction", "DELETED")));
	}

	@Test
	void orThatItWasNotDone() {
		assertEquals("The customer\n→ skipped (from ERP)", lineOf(Map.of("feedbackAction", "CLOSING_WINDOW")));
		assertEquals("The customer\n→ declined (from ERP)", lineOf(Map.of("declined", true)));
	}
}
