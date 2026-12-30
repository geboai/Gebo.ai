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

/**
 * The tool of the configuration architect for the web search: the agent proposes the
 * provider and what it was told of it, the key is the administrator's.
 */
public class OssConfigurationArchitectWebSearchToolsTest {
	private static final ObjectMapper JSON = new ObjectMapper();
	/** The draft names no other entry: nothing is asked. */
	private static final IEntityOperationAccessService NOTHING_NAMED = (type, code) -> false;

	private static JsonNode draftOf(ToolCallback tool) throws Exception {
		final JsonNode schema = JSON.readTree(tool.getToolDefinition().inputSchema());
		final JsonNode draft = schema.path("properties").path("draft");
		final String reference = draft.path("$ref").asText("");
		return reference.isEmpty() ? draft
				: schema.path("$defs").path(reference.substring(reference.lastIndexOf('/') + 1));
	}

	@Test
	public void theAgentProposesTheProviderAndWhatItWasToldOfIt() throws Exception {
		final ToolCallback tool = OssConfigurationArchitectWebSearchTools.declareInsertTool(NOTHING_NAMED);

		assertEquals("askUserInsertWebSearchProvider", tool.getToolDefinition().name());
		final JsonNode fields = draftOf(tool).path("properties");
		final Set<String> offered = new TreeSet<>();
		fields.fieldNames().forEachRemaining(offered::add);
		assertEquals(Set.of("baseUrl", "customSearchEngineId", "provider"), offered);
		// the providers of the form, by the product ids of their search services in upper case
		final String provider = fields.path("provider").toString();
		for (String id : List.of("GOOGLE", "TAVILY", "BRAVE", "SEARXNG", "SERPAPI", "NESTDADDY")) {
			assertTrue(provider.contains("\"" + id + "\""), id + " is a provider of the form: " + provider);
		}
		assertTrue(fields.path("provider").path("description").asText().contains("the form lets them choose another"),
				provider);
		assertTrue(fields.path("baseUrl").path("description").asText().contains("never made up"), fields.toString());
		assertTrue(fields.path("customSearchEngineId").path("description").asText().contains("never made up"),
				fields.toString());
	}

	@Test
	public void theKeyOfTheProviderIsNotOfferedToTheAgent() {
		final String schema = OssConfigurationArchitectWebSearchTools.declareInsertTool(NOTHING_NAMED)
				.getToolDefinition().inputSchema();

		for (String notTheAgents : List.of("apiKey", "secretCode", "enabled", "code")) {
			assertFalse(schema.contains("\"" + notTheAgents + "\""), notTheAgents + " is not the agent's: " + schema);
		}
	}

	@Test
	public void theToolSaysThatTheProviderActivatedTakesThePlaceOfTheOneActiveBefore() {
		final String description = OssConfigurationArchitectWebSearchTools.declareInsertTool(NOTHING_NAMED)
				.getToolDefinition().description();

		assertTrue(description.contains("web search provider"), description);
		assertTrue(description.contains("takes the place of the one active before"), description);
		assertTrue(description.contains("checked with one search"), description);
	}
}
