/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.config.architect.oss.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectPagesTool.Page;
import ai.gebo.llms.agent.standardtools.ToolsProgress;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.ChatNotificationContent.NotificationType;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GUserInterfaceNavigation;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.pipelines.service.ISinkUIEmitter;

/** The configuration architect shows a page of the application on the administrator's screen. */
public class OssConfigurationArchitectPagesToolTest {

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
	public void thePageNamedIsSentInTheStreamOfTheConversation() {
		final ToolCallback tool = OssConfigurationArchitectPagesTool.declareTool();
		final Stream stream = new Stream();

		final String told = tool.call("{\"page\":\"ADMIN_USERS_AND_GROUPS\"}",
				new ToolContext(Map.of(ToolsProgress.TOOLS_CONTEXT_KEY, stream)));

		assertEquals(1, stream.sent.size());
		assertEquals("ui/admin/users-groups",
				assertInstanceOf(GUserInterfaceNavigation.class, stream.sent.get(0).getContent()).getRoute());
		assertTrue(told.contains("Admin > Users and groups") && told.contains("on the administrator's screen"), told);
	}

	@Test
	public void whereNoConversationIsShownTheMenuPathIsGivenAsTheNextStep() {
		final String told = OssConfigurationArchitectPagesTool.declareTool()
				.call("{\"page\":\"SETUP_ENTERPRISE_INTEGRATIONS\"}", new ToolContext(Map.of()));

		assertTrue(told.contains("Setup > Enterprise integrations") && told.contains("next step"), told);
	}

	@Test
	public void aCallNamingNoPageIsToldThePages() {
		final Stream stream = new Stream();

		final String told = OssConfigurationArchitectPagesTool.declareTool().call("{}",
				new ToolContext(Map.of(ToolsProgress.TOOLS_CONTEXT_KEY, stream)));

		assertTrue(stream.sent.isEmpty());
		assertTrue(told.contains("ADMIN_DASHBOARD") && told.contains("SETUP_EXTERNAL_SEARCH"), told);
	}

	@Test
	public void everyPageIsAPageOfTheAdministrationOrOfTheSetupWithARouteOfItsOwn() {
		final Set<String> routes = new HashSet<>();
		for (Page page : Page.values()) {
			assertTrue(page.route().startsWith("ui/admin/") || page.route().startsWith("ui/setup/"), page.route());
			assertTrue(page.menuPath().startsWith("Admin > ") || page.menuPath().startsWith("Setup > "),
					page.menuPath());
			assertTrue(routes.add(page.route()), "one page per route: " + page.route());
		}
		assertEquals(15, routes.size(), "the nine administration pages and the six groups of the setup");
	}
}
