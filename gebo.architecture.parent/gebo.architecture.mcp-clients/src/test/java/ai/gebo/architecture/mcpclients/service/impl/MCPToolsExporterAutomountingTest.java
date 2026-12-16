/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.mcpclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTool;
import ai.gebo.architecture.mcpclients.repository.McpClientConfigRepository;
import ai.gebo.security.services.IGSecurityService;

/**
 * An imported MCP tool the administrator keeps out of automatic mounting while
 * configuring the importation: its platform reference says so, under the name it is
 * exported with, and the other tools of the server are not touched.
 */
class MCPToolsExporterAutomountingTest {

	private static MCPTool tool(String name, boolean automountingSkipped) {
		MCPTool tool = new MCPTool();
		tool.setName(name);
		tool.setDescription(name);
		tool.setAutomountingSkipped(automountingSkipped);
		return tool;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static MCPToolsExporterImpl exporter(MCPClientConfig... configs) {
		McpClientConfigRepository repository = mock(McpClientConfigRepository.class);
		when(repository.findAll()).thenReturn(List.of(configs));
		IGSecurityService security = mock(IGSecurityService.class);
		// everybody may use every server and tool here: the access rules are tested elsewhere
		when(security.filterCanDoAction(any(Collection.class), anyBoolean(), any()))
				.thenAnswer(invocation -> new ArrayList((Collection) invocation.getArgument(0)));
		return new MCPToolsExporterImpl(repository, security, null, null, null);
	}

	@Test
	void theReferenceOfAnImportedToolTellsItSkipsAutomounting() {
		MCPClientConfig config = new MCPClientConfig();
		config.setCode("tickets");
		config.setExportingPrefix("tickets_");
		config.setTools(List.of(tool("readTicket", false), tool("deleteTicket", true)));

		Map<String, Boolean> skipped = exporter(config).getFullToolReferences().stream()
				.collect(Collectors.toMap(ToolReference::getName, ToolReference::isAutomountingSkipped));

		assertEquals(Map.of("tickets_readTicket", false, "tickets_deleteTicket", true), skipped);
	}

	@Test
	void anImportedToolIsNotSkippingAutomountingUnlessTheAdministratorSaysSo() {
		assertEquals(false, new MCPTool().isAutomountingSkipped());
	}
}
