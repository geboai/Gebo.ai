/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.llmexchange.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.abstraction.layer.model.IChatSessionEntry;
import ai.gebo.llms.chat.abstraction.layer.services.impl.GShrinkedChatSessionStateServiceImpl;
import ai.gebo.llms.chat.abstraction.layer.session.model.CSSSimplefiedInteraction;
import ai.gebo.llms.chat.abstraction.layer.session.model.ShrinkedChatSessionState;

/**
 * Pins what the model reads of the turns a form or a question was put to the user in:
 * never the platform's sentence as an answer of its own, which it wrote again instead
 * of calling the tool.
 */
class WhatWasPutToTheUserInTheHistoryTest {
	private static final String SENTENCE = "Insert a new users group\n(You may leave this unanswered and go on.)";

	/** What the model reads of one turn saved with the answer, null state for a turn nothing was put to the user in. */
	private static LLMChatRequestResources savedTurn(String answer, NetworkOfAgentsSuspendedState state) {
		final GeboChatRequest request = new GeboChatRequest();
		request.setId("request-1");
		request.setQuery("Consultants must read the manuals.");
		final GeboChatResponse response = new GeboChatResponse();
		response.setQueryResponse(answer);
		response.setNetworkOfAgentsSuspendedState(state);
		final ShrinkedChatSessionState session = new GShrinkedChatSessionStateServiceImpl(null, null)
				.addInteractionToState(new ShrinkedChatSessionState(), request, response, 0);
		final LLMChatRequestResources resources = new LLMChatRequestResources();
		resources.setChathistory(session.getChatHistory());
		return resources;
	}

	private static IChatSessionEntry readByTheModel(LLMChatRequestResources resources) {
		return resources.createChatRequestContext().getInteractions().get(0);
	}

	private static NetworkOfAgentsSuspendedState form() {
		final AgentSuspendedWaitingConditionDto condition = new AgentSuspendedWaitingConditionDto();
		condition.setAttributes(new LinkedHashMap<>(Map.of("statement", "Insert a new users group", "mandatory", false)));
		final NetworkOfAgentsSuspendedState state = new NetworkOfAgentsSuspendedState();
		state.setNetworkOfAgentsBlockId("block-1");
		state.setConditions(List.of(condition));
		return state;
	}

	@Test
	void aFormIsToldWithTheRequestAndNeverAsAnAnswerOfTheModel() {
		final LLMChatRequestResources saved = savedTurn(SENTENCE, form());

		final IChatSessionEntry turn = readByTheModel(saved);

		assertNull(turn.getAssistant());
		assertTrue(turn.getUser().startsWith("Consultants must read the manuals.\n\n[Added by the platform"),
				turn.getUser());
		assertTrue(turn.getUser().contains("you called one of your tools"), turn.getUser());
		assertTrue(turn.getUser().contains(SENTENCE), turn.getUser());
		assertEquals(SENTENCE, saved.getChathistory().getLatestEntries().getInteractions().get(0).getAssistant(),
				"the saved answer stays whole, as the summaries of the chat read it");
	}

	@Test
	void whatTheModelWroteBeforeTheFormStaysItsAnswer() {
		final IChatSessionEntry turn = readByTheModel(savedTurn("First the group.\n\n" + SENTENCE, form()));

		assertEquals("First the group.", turn.getAssistant());
		assertTrue(turn.getUser().contains(SENTENCE), turn.getUser());
	}

	@Test
	void anAnswerWithNothingPutToTheUserIsReadAsItIs() {
		final IChatSessionEntry turn = readByTheModel(savedTurn("The group is there.", null));

		assertEquals("The group is there.", turn.getAssistant());
		assertEquals("Consultants must read the manuals.", turn.getUser());
	}

	/** The reply to answers recorded one at a time carries the state with a text of its own. */
	@Test
	void aStateCarriedWithAnotherTextLeavesTheAnswerAsItIs() {
		final IChatSessionEntry turn = readByTheModel(savedTurn("Taken. One question is still open.", form()));

		assertEquals("Taken. One question is still open.", turn.getAssistant());
		assertFalse(turn.getUser().contains("Added by the platform"));
	}

	@Test
	void anInteractionSavedBeforeItWasKeptApartIsReadAsItIs() {
		final CSSSimplefiedInteraction before = new CSSSimplefiedInteraction();
		before.setAssistant(SENTENCE);

		assertEquals(SENTENCE, before.writtenByTheModel());
	}
}
