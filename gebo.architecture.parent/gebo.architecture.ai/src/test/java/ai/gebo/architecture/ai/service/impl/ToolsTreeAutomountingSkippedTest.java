/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import ai.gebo.architecture.ai.model.ToolCategoriesTree;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.ai.service.IGToolCallbackSource;

/**
 * The tools tree tells, for each tool, whether its source keeps it out of automatic
 * mounting, as the source declares it in its tool references: only the source
 * knows, a tool callback cannot say it.
 */
class ToolsTreeAutomountingSkippedTest {

	private static ToolCallback tool(String name) {
		final ToolDefinition definition = ToolDefinition.builder().name(name).description(name).inputSchema("{}")
				.build();
		return new ToolCallback() {
			@Override
			public ToolDefinition getToolDefinition() {
				return definition;
			}

			@Override
			public String call(String toolInput) {
				return "";
			}
		};
	}

	private static ToolReference reference(String name, boolean automountingSkipped) {
		ToolReference reference = new ToolReference();
		reference.setName(name);
		reference.setAutomountingSkipped(automountingSkipped);
		return reference;
	}

	private static IGToolCallbackSource source(List<ToolReference> references, ToolCallback... tools) {
		final ToolsCategory category = new ToolsCategory("TICKETS", "Tickets", false);
		return new IGToolCallbackSource() {
			@Override
			public String getId() {
				return "tickets";
			}

			@Override
			public ToolsCategory getToolCategory() {
				return category;
			}

			@Override
			public List<ToolReference> getFullToolReferences() {
				return references;
			}

			@Override
			public List<ToolCallback> getToolCallbacks() {
				return List.of(tools);
			}
		};
	}

	@Test
	void aToolIsNotSkippingAutomountingUnlessItSaysSo() {
		assertFalse(new ToolReference().isAutomountingSkipped());
		assertFalse(new ToolReference(tool("readTicket")).isAutomountingSkipped());
	}

	@Test
	void theTreeTellsTheToolsTheirSourceKeepsOutOfAutomaticMounting() {
		GToolCallbackRepositoryPatternImpl repository = new GToolCallbackRepositoryPatternImpl(List.of(source(
				List.of(reference("readTicket", false), reference("deleteTicket", true)), tool("readTicket"),
				tool("deleteTicket"))));

		List<ToolCategoriesTree> trees = repository.getAllToolsTree();

		assertEquals(1, trees.size());
		Map<String, Boolean> skipped = trees.get(0).getToolsReference().stream()
				.collect(Collectors.toMap(ToolReference::getName, ToolReference::isAutomountingSkipped));
		assertEquals(Map.of("readTicket", false, "deleteTicket", true), skipped);
	}

	@Test
	void aSourceDeclaringNoReferencesSkipsNothing() {
		GToolCallbackRepositoryPatternImpl repository = new GToolCallbackRepositoryPatternImpl(
				List.of(source(null, tool("readTicket"))));

		assertTrue(repository.getAllToolsTree().get(0).getToolsReference().stream()
				.noneMatch(ToolReference::isAutomountingSkipped));
	}
}
