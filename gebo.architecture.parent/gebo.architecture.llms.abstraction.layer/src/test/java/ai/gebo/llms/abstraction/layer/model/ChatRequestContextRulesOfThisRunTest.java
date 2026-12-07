/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * The rules a run is started with are told apart from the ones of its
 * conversation, so that a suspension of the run can keep them.
 */
class ChatRequestContextRulesOfThisRunTest {

	@Test
	void aRequestOfAChatHasNoRuleOfARun() {
		final IChatRequestContext chat = IChatRequestContext.builder().actualUserRequest("Hello")
				.rulesToFollow(List.of("Answer in English.")).build();

		assertTrue(chat.getRulesOfThisRun().isEmpty());
		assertSame(chat, chat.withRulesOfThisRun(null), "nothing added, the same context");
		assertSame(chat, chat.withRulesOfThisRun(List.of()));
	}

	@Test
	void theRulesOfARunAreFollowedAfterTheContextsOwnAndToldAsItsOwn() {
		final IChatRequestContext chat = IChatRequestContext.builder().actualUserRequest("Hello")
				.rulesToFollow(List.of("Answer in English.", "Work towards the goal.")).build();

		final IChatRequestContext run = chat
				.withRulesOfThisRun(List.of("Work towards the goal.", "Ask a person when in doubt."));

		assertEquals(List.of("Answer in English.", "Work towards the goal.", "Ask a person when in doubt."),
				run.getRulesToFollow(), "a rule the context follows already is not followed twice");
		assertEquals(List.of("Work towards the goal.", "Ask a person when in doubt."), run.getRulesOfThisRun());
		assertEquals("Hello", run.getActualUserRequest(), "every other value is the context's");
		assertEquals(List.of("Answer in English.", "Work towards the goal."), chat.getRulesToFollow(),
				"the context it was made from is left as it was");
	}

	@Test
	void aContextMadeFromOneOfARunStillTellsTheRulesOfTheRun() {
		final IChatRequestContext run = IChatRequestContext.builder().actualUserRequest("Hello")
				.rulesToFollow(List.of("Work towards the goal.")).rulesOfThisRun(List.of("Work towards the goal."))
				.build();

		assertEquals(List.of("Work towards the goal."),
				run.withRulesToFollow(List.of("A rule of a library.")).withToolsContextValue("KEY", "value")
						.getRulesOfThisRun(),
				"the contexts that change one thing of a context keep the rest");
	}
}
