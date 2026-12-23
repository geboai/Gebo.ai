/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.agent.standard.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import ai.gebo.architecture.agents.model.AgentMountedTools;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.ai.service.IGToolCallbackSource;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.llms.agent.standard.services.StringToStringToolCallingNetworkAgent;

/**
 * A tool its source declares skipping automatic mounting
 * ({@link ToolReference#isAutomountingSkipped()}), usually a dangerous one: no agent
 * in automounting mode mounts it (the loop agents: see ChatNetworkOfAgentsChoiceTest), while its siblings of the
 * same source are mounted; an agent reaches it by naming its source, or by selecting
 * it by name when it does not automount.
 */
class ToolsSkippingAutomountingTest {
	private static final String SOURCE = "tickets-tool-source";
	private static final String DANGEROUS = "deleteTicket";
	private static final String HARMLESS = "readTicket";

	private static ToolCallback tool(String name) {
		ToolCallback callback = mock(ToolCallback.class);
		when(callback.getToolDefinition())
				.thenReturn(ToolDefinition.builder().name(name).description(name).inputSchema("{}").build());
		return callback;
	}

	private static ToolReference reference(String name, boolean automountingSkipped) {
		ToolReference reference = new ToolReference();
		reference.setName(name);
		reference.setDescription(name);
		reference.setAutomountingSkipped(automountingSkipped);
		return reference;
	}

	private static IGToolCallbackSource source(String id, List<ToolReference> references, ToolCallback... tools) {
		IGToolCallbackSource source = mock(IGToolCallbackSource.class);
		when(source.getId()).thenReturn(id);
		when(source.getDescription()).thenReturn("source " + id);
		ToolsCategory category = new ToolsCategory();
		category.setCode(id);
		category.setDescription(id);
		when(source.getToolCategory()).thenReturn(category);
		when(source.getToolCallbacks()).thenReturn(List.of(tools));
		when(source.getFullToolReferences()).thenReturn(references);
		return source;
	}

	private static IGToolCallbackSourceRepositoryPattern toolsRepository() {
		List<IGToolCallbackSource> sources = List.of(source("ActualDateFunctions", null, tool("getActualDate")),
				source(SOURCE, List.of(reference(HARMLESS, false), reference(DANGEROUS, true)), tool(HARMLESS),
						tool(DANGEROUS)));
		List<ToolCallback> all = new ArrayList<>();
		sources.forEach(x -> all.addAll(x.getToolCallbacks()));
		IGToolCallbackSourceRepositoryPattern repository = mock(IGToolCallbackSourceRepositoryPattern.class);
		when(repository.getImplementations()).thenReturn(sources);
		when(repository.getTools()).thenReturn(all);
		return repository;
	}

	private static GAgentConfig anAgent(boolean automounting) {
		GAgentConfig config = new GAgentConfig();
		config.setCode("an-agent");
		config.setAgentServiceId(StringToStringToolCallingNetworkAgent.STRING_TO_STRING_TOOL_CALLING_AGENT_SERVICE);
		config.setSubscribeAllTools(automounting);
		return config;
	}

	private static AgentMountedTools mountedTools(GAgentConfig config) {
		return new StringToStringToolCallingNetworkAgent(null, toolsRepository(), null, null, null, null, null)
				.getMountedTools(config);
	}

	private static Set<String> names(List<AgentMountedTools.MountedTool> tools) {
		return tools.stream().map(AgentMountedTools.MountedTool::getName).collect(Collectors.toSet());
	}

	@Test
	void anAutomountingAgentDoesNotMountAToolSkippingAutomounting() {
		AgentMountedTools tools = mountedTools(anAgent(true));

		assertFalse(names(tools.getTools()).contains(DANGEROUS), "its source keeps it out of automatic mounting");
		assertTrue(names(tools.getTools()).containsAll(List.of(HARMLESS, "getActualDate")),
				"the other tools, of its source too, are mounted");
		assertTrue(names(tools.getExcludedTools()).contains(DANGEROUS), "the administrator is told it is left out");
		assertEquals(AgentMountedTools.Exclusion.TOOL_SOURCE, tools.getExcludedTools().stream()
				.filter(x -> DANGEROUS.equals(x.getName())).findFirst().orElseThrow().getExclusion(),
				"and that its source keeps it out, not the system settings");
	}

	@Test
	void selectingAToolByNameIsNotEnoughForAnAutomountingAgent() {
		GAgentConfig config = anAgent(true);
		config.setEnabledFunctions(List.of(DANGEROUS));

		assertFalse(names(mountedTools(config).getTools()).contains(DANGEROUS),
				"the automatic mounting replaces the tools selected by name");
	}

	@Test
	void anAutomountingAgentNamingTheSourceMountsTheTool() {
		GAgentConfig config = anAgent(true);
		config.setAdditionalToolSources(List.of(SOURCE));

		assertTrue(names(mountedTools(config).getTools()).contains(DANGEROUS), "it asked for the source");
	}

	@Test
	void anAgentSelectingTheToolByNameMountsIt() {
		GAgentConfig config = anAgent(false);
		config.setEnabledFunctions(List.of(DANGEROUS));

		assertTrue(names(mountedTools(config).getTools()).contains(DANGEROUS), "nothing is mounted automatically");
	}
}
