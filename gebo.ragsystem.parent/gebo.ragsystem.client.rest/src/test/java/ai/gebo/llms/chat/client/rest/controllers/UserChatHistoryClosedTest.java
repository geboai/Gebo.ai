/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.client.rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.client.rest.controllers.GeboUserChatsController.UserChatHistory;

/**
 * The history of a conversation tells whether the conversation is closed, which
 * is what makes the chat show it with nothing to write with.
 */
class UserChatHistoryClosedTest {

	private static GUserChatSession conversation(Boolean closed) {
		final GUserChatSession session = new GUserChatSession();
		session.setCode("a-conversation");
		session.setDescription("A conversation");
		session.setClosed(closed);
		return session;
	}

	@Test
	void theHistoryOfAClosedConversationSaysSo() throws Exception {
		final UserChatHistory history = UserChatHistory.from(conversation(true));

		assertEquals(Boolean.TRUE, history.getClosed());
		assertEquals("a-conversation", history.getCode());
		assertEquals("A conversation", history.getDescription());
	}

	@Test
	void theHistoryOfAConversationThatGoesOnSaysNothingOfIt() throws Exception {
		assertNull(UserChatHistory.from(conversation(null)).getClosed());
		assertNull(UserChatHistory.from(conversation(false)).getClosed());
	}
}
