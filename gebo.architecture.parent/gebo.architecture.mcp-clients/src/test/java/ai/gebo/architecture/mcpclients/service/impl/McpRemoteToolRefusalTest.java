/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.mcpclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.security.services.ExternalToolCallAudit;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * Pins that a call of a tool of an external MCP server that was not made (a person
 * refused it, did not answer, or nobody could be asked) is written in the security log
 * as a denied tool invocation, with the server, the tool and the reason, never the
 * arguments; without a security log nothing fails.
 */
class McpRemoteToolRefusalTest {

	@SuppressWarnings("unchecked")
	private static McpRemoteToolCallback callback(ExternalToolCallAudit audit) {
		final MCPClientConfig config = new MCPClientConfig();
		config.setCode("crm-server");
		config.setBaseUrl("https://crm.example.com/mcp");
		final ObjectProvider<ExternalToolCallAudit> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(audit);
		return new McpRemoteToolCallback(null, config, "crm_deleteContact", "deleteContact", "deletes a contact", null,
				null, provider);
	}

	@Test
	void aCallNotMadeIsWrittenAsDenied() {
		final List<SecurityEvent> events = new ArrayList<SecurityEvent>();
		final IGSecurityAuditLoggerService log = new IGSecurityAuditLoggerService() {
			@Override
			public void log(SecurityEvent event) {
				events.add(event);
			}

			@Override
			public SecurityEvent newSecurityEvent() {
				return new SecurityEvent(null, "someone", null, "test", null, null, null, null, null);
			}
		};
		final ToolContext context = new ToolContext(
				Map.of(ToolCallbackDeclarationUtil.CHAT_SESSION_CONTEXT_KEY, "chat-7"));

		callback(new ExternalToolCallAudit(log)).refused("{\"contact\":\"mario.rossi@example.com\"}", context,
				IGExternalToolCallback.REFUSED_BY_A_PERSON);

		assertEquals(1, events.size());
		final SecurityEvent event = events.get(0);
		assertEquals(SecurityAuditTaxonomy.EventType.TOOL_INVOCATION, event.getEventType());
		assertEquals(SecurityAuditTaxonomy.Action.MCP_TOOL_CALL, event.getAction());
		assertEquals(SecurityAuditTaxonomy.ResourceType.MCP_SERVER, event.getResourceType());
		assertEquals("crm-server", event.getResourceId());
		assertEquals(SecurityAuditTaxonomy.Outcome.DENIED, event.getOutcome());
		assertEquals("crm_deleteContact", event.getDetails().get("tool"));
		assertEquals("deleteContact", event.getDetails().get("operation"));
		assertEquals("https://crm.example.com/mcp", event.getDetails().get("address"));
		assertEquals(IGExternalToolCallback.REFUSED_BY_A_PERSON, event.getDetails().get("reason"));
		assertEquals("chat-7", event.getDetails().get("chatSession"));
		assertFalse(event.getDetails().toString().contains("mario.rossi"), event.getDetails().toString());
	}

	@Test
	void withoutASecurityLogNothingFails() {
		assertDoesNotThrow(() -> callback(null).refused("{}", null, IGExternalToolCallback.NOBODY_ASKED));
	}
}
