/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import ai.gebo.llms.abstraction.layer.services.IGProgressNotifier;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.ChatNotificationContent.NotificationType;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GUserInterfaceNavigation;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.pipelines.service.ISinkUIEmitter;

/** A tool shows a page through the stream of the conversation its agent shares with it. */
class UserInterfacePagesTest {

	/** The stream of a conversation, keeping what is sent in it. */
	@SuppressWarnings("rawtypes")
	private static final class Stream implements ISinkUIEmitter {
		final List<GeboChatMessageEnvelope> sent = new ArrayList<>();

		@Override
		public void notifyUser(String code, String message, String icon, Long duration,
				NotificationType notificationType) {
		}

		@Override
		public void next(GeboChatMessageEnvelope event) {
			sent.add(event);
		}

		@Override
		public void error(Throwable error) {
		}

		@Override
		public void complete() {
		}
	}

	@Test
	void thePageIsSentInTheStreamOfTheConversation() {
		final Stream stream = new Stream();
		final ToolContext context = new ToolContext(Map.of(ToolsProgress.TOOLS_CONTEXT_KEY, stream));

		assertTrue(UserInterfacePages.show(context, "ui/admin/users-groups"));

		assertEquals(1, stream.sent.size());
		assertEquals("GUserInterfaceNavigation", stream.sent.get(0).getContentObjectType());
		assertFalse(stream.sent.get(0).isLastMessage());
		final GUserInterfaceNavigation page = assertInstanceOf(GUserInterfaceNavigation.class,
				stream.sent.get(0).getContent());
		assertEquals("ui/admin/users-groups", page.getRoute());
	}

	@Test
	void aCallWithNoStreamToThePersonShowsNothing() {
		assertFalse(UserInterfacePages.show(null, "ui/admin/users-groups"));
		assertFalse(UserInterfacePages.show(new ToolContext(Map.of()), "ui/admin/users-groups"));
		// a notifier that is no stream of a conversation: its progress is told, a page is not shown
		assertFalse(UserInterfacePages.show(
				new ToolContext(Map.of(ToolsProgress.TOOLS_CONTEXT_KEY, IGProgressNotifier.NONE)), "ui/admin/users-groups"));
	}

	@Test
	void noRouteShowsNothing() {
		final Stream stream = new Stream();
		final ToolContext context = new ToolContext(Map.of(ToolsProgress.TOOLS_CONTEXT_KEY, stream));

		assertFalse(UserInterfacePages.show(context, null));
		assertFalse(UserInterfacePages.show(context, " "));
		assertTrue(stream.sent.isEmpty());
	}
}
