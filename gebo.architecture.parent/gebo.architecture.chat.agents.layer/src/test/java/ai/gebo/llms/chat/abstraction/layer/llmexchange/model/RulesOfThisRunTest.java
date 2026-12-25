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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;

/**
 * The rules a run gives the request it serves are followed with the ones of the
 * conversation, and told apart from them for the suspension of the run to keep.
 */
class RulesOfThisRunTest {

	@Test
	void theRulesOfARunAreFollowedBesideTheConversationsAndToldApart() {
		final LLMChatRequestResources resources = new LLMChatRequestResources();
		resources.setRulesToFollow(new ArrayList<String>(List.of("Answer in English.")));

		assertEquals(0, resources.followInThisRun(null));
		assertEquals(0, resources.followInThisRun(List.of()));
		assertEquals(2, resources.followInThisRun(List.of("Work towards the goal.", "Ask a person when in doubt.")));

		final IChatRequestContext context = resources.createChatRequestContext();
		assertEquals(List.of("Answer in English.", "Work towards the goal.", "Ask a person when in doubt."),
				context.getRulesToFollow());
		assertEquals(List.of("Work towards the goal.", "Ask a person when in doubt."), context.getRulesOfThisRun());
	}

	@Test
	void aRequestGivenNoRuleByARunHasNone() {
		final LLMChatRequestResources resources = new LLMChatRequestResources();
		resources.setRulesToFollow(new ArrayList<String>(List.of("Answer in English.")));

		assertTrue(resources.createChatRequestContext().getRulesOfThisRun().isEmpty());
	}

	@Test
	void resourcesRebuiltFromTheRequestsKeepTheRulesOfTheRun() {
		final LLMChatRequestResources resources = new LLMChatRequestResources();
		resources.followInThisRun(List.of("Work towards the goal."));
		final LLMChatRequestResources rebuilt = new LLMChatRequestResources();

		rebuilt.copyRequestValuesFrom(resources);

		assertEquals(List.of("Work towards the goal."), rebuilt.createChatRequestContext().getRulesOfThisRun());
		assertEquals(List.of("Work towards the goal."), rebuilt.createChatRequestContext().getRulesToFollow());
	}

	@Test
	void theFixedContextObjectOfTheConversationIsGivenToEveryContextOfTheRequestAndKeptByRebuiltResources() {
		final Object fixed = java.util.Map.of("order", "A-42");
		final LLMChatRequestResources resources = new LLMChatRequestResources();
		org.junit.jupiter.api.Assertions.assertNull(resources.createChatRequestContext().getFixedContextObject());

		resources.setFixedContextObject(fixed);

		org.junit.jupiter.api.Assertions.assertSame(fixed, resources.createChatRequestContext().getFixedContextObject());
		final LLMChatRequestResources rebuilt = new LLMChatRequestResources();
		rebuilt.copyRequestValuesFrom(resources);
		org.junit.jupiter.api.Assertions.assertSame(fixed, rebuilt.createChatRequestContext().getFixedContextObject());
	}
}
