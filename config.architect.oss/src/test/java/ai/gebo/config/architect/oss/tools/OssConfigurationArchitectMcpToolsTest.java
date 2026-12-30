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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;

/**
 * The configuration architect asks the administrator to insert and to change the
 * connection to an external MCP server, drafting only what the entity marks as the
 * agent's to propose: never its credential, nor a process to run.
 */
public class OssConfigurationArchitectMcpToolsTest {
	private static final ObjectMapper JSON = new ObjectMapper();
	/** The installation has the MCP server tickets, which the administrator may change. */
	private static final IEntityOperationAccessService ACCESS = (type,
			code) -> type == MCPClientConfig.class && "tickets".equals(code);

	private static JsonNode draftOf(ToolCallback tool) throws Exception {
		final JsonNode schema = JSON.readTree(tool.getToolDefinition().inputSchema());
		final JsonNode draft = schema.path("properties").path("draft");
		final String reference = draft.path("$ref").asText("");
		return reference.isEmpty() ? draft
				: schema.path("$defs").path(reference.substring(reference.lastIndexOf('/') + 1));
	}

	@Test
	public void theAgentProposesWhereTheServerIsAndHowItIsReachedNeverItsCredential() throws Exception {
		final ToolCallback tool = OssConfigurationArchitectMcpTools.declareInsertTool(ACCESS);

		assertEquals("askUserInsertMCPClientConfig", tool.getToolDefinition().name());
		final JsonNode fields = draftOf(tool).path("properties");
		final Set<String> offered = new TreeSet<>();
		fields.fieldNames().forEachRemaining(offered::add);
		assertEquals(Set.of("apiKeyHeaderName", "authMode", "baseUrl", "description", "exportingPrefix", "mcpEndpoint",
				"sseEndpoint", "transportType"), offered);
		assertTrue(fields.path("baseUrl").path("description").asText().contains("never made up"), fields.toString());
		assertTrue(fields.path("transportType").path("description").asText().contains("STREAMABLE_HTTP"),
				fields.toString());
		assertTrue(fields.path("authMode").path("description").asText().contains("API_KEY"), fields.toString());
		assertFalse(fields.path("description").path("description").asText().isBlank(), "the name of the entry is told");
	}

	@Test
	public void theCredentialAndAProcessToRunAreNotOfferedToTheAgent() throws Exception {
		final String schema = OssConfigurationArchitectMcpTools.declareInsertTool(ACCESS).getToolDefinition()
				.inputSchema();

		for (String notTheAgents : List.of("secretCode", "oauth2AuthenticatorCode", "stdioCommand", "stdioArgs",
				"stdioEnvironment", "tools", "aclAliases", "code")) {
			assertFalse(schema.contains("\"" + notTheAgents + "\""), notTheAgents + " is not the agent's: " + schema);
		}
	}

	@Test
	public void theServerToChangeIsNamedByItsCode() throws Exception {
		final ToolCallback tool = OssConfigurationArchitectMcpTools.declareUpdateTool(ACCESS);

		assertEquals("askUserUpdateMCPClientConfig", tool.getToolDefinition().name());
		final String schema = tool.getToolDefinition().inputSchema();
		assertTrue(schema.contains("\"code\""), schema);
		assertFalse(schema.contains("\"draft\""), "the administrator alone changes the data: " + schema);
	}
}
