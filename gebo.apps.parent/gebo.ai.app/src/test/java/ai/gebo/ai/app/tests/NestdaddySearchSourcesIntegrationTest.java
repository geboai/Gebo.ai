/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import ai.gebo.application.messaging.model.GStandardDataFlowEndpoints;
import ai.gebo.architecture.search.service.AbstractWebSearchServiceImpl;
import ai.gebo.architecture.search.service.INativeSearchService;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.architecture.search.service.WebSearchConnectionCheck;
import ai.gebo.architecture.agents.services.IGDynamicAgentConfigDataSource;
import ai.gebo.llms.agent.standard.services.NativeDocumentsSearchNetworkAgentService;
import ai.gebo.llms.agent.standardtools.StandardSearchesToolsImpl;
import ai.gebo.llms.chat.abstraction.layer.services.impl.GSearchSourcesDataFlowComponent;
import ai.gebo.model.OperationStatus;
import ai.gebo.nestdaddysearch.handler.controllers.NestdaddySearchConfigurationController;
import ai.gebo.nestdaddysearch.handler.impl.AbstractNestdaddyNewsSourceServiceImpl;
import ai.gebo.nestdaddysearch.handler.impl.NestdaddySearchTestService;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.model.NestdaddySearchConfig;

/**
 * NestDaddy in the whole application, with no real model and no NestDaddy key: its
 * settings, once stored, switch on its five searchers (web search, news search,
 * world, financial and tech news feeds), and with them what the platform builds
 * at runtime to call them - the generated search tools, the searcher agents, the
 * entries of the data-flow register. Removed, they all go away.
 */
public class NestdaddySearchSourcesIntegrationTest extends AbstractBaseIntegrationTest {
	@Autowired
	private NestdaddySearchConfigurationController controller;
	/** The settings are tested with one real search before they are stored: no NestDaddy in the tests */
	@MockitoBean
	private NestdaddySearchTestService testService;
	@Autowired
	private ISearchServiceRepositoryPattern searchServices;
	@Autowired
	private StandardSearchesToolsImpl searchTools;
	@Autowired
	@Qualifier("externalSourcesAgentConfigDataSource")
	private IGDynamicAgentConfigDataSource searcherAgents;
	@Autowired
	private GSearchSourcesDataFlowComponent dataFlow;

	@AfterEach
	public void removeTheSettings() {
		for (GNestdaddySearchApiCredentials stored : controller.getNestdaddySearchApiCredentials()) {
			controller.deleteGNestdaddySearchApiCredentials(stored);
		}
	}

	private List<ISearchService> nestdaddySearchers() {
		return searchServices.getImplementations().stream()
				.filter(s -> AbstractNestdaddyNewsSourceServiceImpl.NESTDADDY_MODULE.equals(s.getMessagingModuleId()))
				.toList();
	}

	private Set<String> toolNames() {
		return searchTools.getToolCallbacks().stream().map(t -> t.getToolDefinition().name()).collect(Collectors.toSet());
	}

	private Map<String, String> searcherAgentsPrompts() {
		return searcherAgents.getConfigurations().stream()
				.collect(Collectors.toMap(a -> a.getCode(), a -> a.getMainLoopPromptUseCode(), (a, b) -> a));
	}

	private Set<String> dataFlowEndpoints() {
		final var flow = dataFlow.getDataFlowMetaInfos();
		return flow == null ? Set.of()
				: flow.getDataEndpoints().stream().map(e -> e.getId()).collect(Collectors.toSet());
	}

	private static String agentOf(ISearchService searcher) {
		return searcher.getProductId() + NativeDocumentsSearchNetworkAgentService.NATIVE_SEARCHER_AGENT;
	}

	@Test
	public void theStoredSettingsSwitchOnEveryNestdaddySearcherWithItsToolsAndAgents() throws Exception {
		// the connection test answers as for a working key
		when(testService.test(anyString(), any())).thenAnswer(
				invocation -> WebSearchConnectionCheck.check(NestdaddySearchTestService.PROVIDER,
						invocation.getArgument(1), () -> {
						}, ""));
		final List<ISearchService> searchers = nestdaddySearchers();
		assertEquals(5, searchers.size(), "web search, news search and three news feeds: " + searchers);
		final Map<String, ISearchService> byId = searchers.stream()
				.collect(Collectors.toMap(ISearchService::getId, Function.identity()));
		assertEquals(5, byId.size(), "one id each");
		assertEquals(1, searchers.stream().filter(s -> s instanceof AbstractWebSearchServiceImpl).count(),
				"only the web search is the web");
		for (ISearchService searcher : searchers) {
			assertFalse(searcher.isEnabled(), "no settings, " + searcher.getId() + " is off");
		}
		final Map<String, String> agentsBefore = searcherAgentsPrompts();
		searchers.forEach(s -> assertFalse(agentsBefore.containsKey(agentOf(s)), agentOf(s)));

		NestdaddySearchConfig config = new NestdaddySearchConfig();
		config.setApiKey("a-key-the-test-never-sends");
		config.setEnabled(true);
		OperationStatus<GNestdaddySearchApiCredentials> stored = controller.fastInsertNestdaddySearchApiCredentials(config);
		assertFalse(stored.isHasErrorMessages(), stored.getMessages().toString());

		final Set<String> tools = toolNames();
		final Map<String, String> agents = searcherAgentsPrompts();
		final Set<String> endpoints = dataFlowEndpoints();
		for (ISearchService searcher : searchers) {
			assertTrue(searcher.isEnabled(), searcher.getId());
			// a searcher agent each, planning with the searcher's own native query prompt
			assertEquals(((INativeSearchService<?, ?>) searcher).getNativePromptTemplateUseCode(),
					agents.get(agentOf(searcher)), "agent of " + searcher.getId() + ": " + agents.keySet());
			// what is sent to the provider is in the data-flow register
			assertTrue(endpoints.contains(GStandardDataFlowEndpoints.searchSourceId(searcher.getId(), searcher.getId())),
					searcher.getId() + " in " + endpoints);
			// a generated tool each, but for the web search: served as the one web search tool
			final String tool = searcher.getProductId() + "NativeSearch";
			assertEquals(!(searcher instanceof AbstractWebSearchServiceImpl), tools.contains(tool), tool + " in " + tools);
		}

		removeTheSettings();

		final Set<String> toolsAfter = toolNames();
		final Map<String, String> agentsAfter = searcherAgentsPrompts();
		for (ISearchService searcher : searchers) {
			assertFalse(searcher.isEnabled(), searcher.getId());
			assertFalse(agentsAfter.containsKey(agentOf(searcher)), agentOf(searcher));
			assertFalse(toolsAfter.contains(searcher.getProductId() + "NativeSearch"), searcher.getId());
		}
	}
}
