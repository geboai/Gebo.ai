/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.BiFunction;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.data.annotation.Transient;

import ai.gebo.architecture.agents.model.AgentCapabilities;
import ai.gebo.architecture.agents.model.AgentCapabilityResource;
import ai.gebo.architecture.agents.model.AgentInlineTools;
import ai.gebo.architecture.agents.model.AgentMountedTools;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.ai.model.AIToolsAndResourcesLibraryType;
import ai.gebo.architecture.ai.model.ToolDataFlowTarget;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.ai.service.IGAIToolsLibraryInstancesService;
import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGToolCallbackSource;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel.ChatModelConfigOptions;
import ai.gebo.security.services.IGSecurityService;
import tools.jackson.databind.ObjectMapper;

/**
 * An agent declared in code can be given tools written inline with it: they reach
 * its model with the tools it mounts by name, they are told where the agent is
 * described, and they exist nowhere else. They are volatile: a copy through JSON
 * carries them as they are, JSON itself and the store never see them.
 */
class AgentInlineToolsMountingTest {

	/** The least of an agent service: enough to resolve what it mounts. */
	private static final class AnAgentService extends GAbstractGenericalAgentService {
		AnAgentService(IGToolCallbackSourceRepositoryPattern tools, IGRuntimeBinder binder,
				IGChatModelRuntimeConfigurationDao models) {
			super(models, tools, mock(IGPromptConfigDao.class), binder, mock(IGSecurityService.class),
					mock(IAgentRoleDao.class), mock(IGDocumentContentRendererProvider.class));
		}

		@Override
		public String getId() {
			return "an-agent-service";
		}

		@Override
		public String getDescription() {
			return "An agent service";
		}
	}

	public static class StockParam {
		public String article;
	}

	private static ToolCallback tool(String name) {
		ToolCallback tool = mock(ToolCallback.class);
		when(tool.getToolDefinition())
				.thenReturn(ToolDefinition.builder().name(name).description("Does " + name).inputSchema("{}").build());
		return tool;
	}

	/** A registry with one source exporting the tools of the given names. */
	private static IGToolCallbackSourceRepositoryPattern registryOf(String... toolNames) {
		List<ToolCallback> callbacks = List.of(toolNames).stream().map(x -> tool(x)).toList();
		IGToolCallbackSource source = mock(IGToolCallbackSource.class);
		when(source.getId()).thenReturn("erp");
		when(source.getDescription()).thenReturn("Source erp");
		when(source.getToolCategory()).thenReturn(new ToolsCategory("erp", "Category erp", false));
		when(source.getToolCallbacks()).thenReturn(callbacks);
		IGToolCallbackSourceRepositoryPattern registry = mock(IGToolCallbackSourceRepositoryPattern.class);
		when(registry.getImplementations()).thenReturn(List.of(source));
		when(registry.getTools()).thenReturn(callbacks);
		return registry;
	}

	private static AnAgentService aService(IGToolCallbackSourceRepositoryPattern registry) {
		return new AnAgentService(registry, mock(IGRuntimeBinder.class), mock(IGChatModelRuntimeConfigurationDao.class));
	}

	private static GAgentConfig aBuyer(AgentInlineTools inlineTools, String... enabledFunctions) {
		GAgentConfig config = new GAgentConfig();
		config.setCode("a-buyer");
		config.setEnabledFunctions(List.of(enabledFunctions));
		config.setInlineTools(inlineTools);
		return config;
	}

	private static List<String> names(AgentMountedTools mounted) {
		return mounted.getTools().stream().map(AgentMountedTools.MountedTool::getName).toList();
	}

	@Test
	@SuppressWarnings("unchecked")
	void theModelOfARunDeclaresTheToolsDeclaredInCodeBesideTheConfiguredOnes() throws Exception {
		IGChatModelRuntimeConfigurationDao models = mock(IGChatModelRuntimeConfigurationDao.class);
		IGConfigurableChatModel model = mock(IGConfigurableChatModel.class);
		when(models.defaultHandler()).thenReturn(model);
		AnAgentService service = new AnAgentService(registryOf("searchOrders"), mock(IGRuntimeBinder.class), models);
		ToolCallback readStock = tool("readStock");
		ToolCallback readFile = tool("readFile");
		GAgentConfig config = aBuyer(AgentInlineTools.of(readStock), "searchOrders");
		config.setUseDefaultChatModel(true);

		service.getAgentModel(config, null, null, null, List.of(readFile));

		ArgumentCaptor<ChatModelConfigOptions> options = ArgumentCaptor.forClass(ChatModelConfigOptions.class);
		verify(model).cloneWithOptions(any(), options.capture());
		assertEquals(List.of("searchOrders", "readFile", "readStock"), options.getValue().getToolsName());
		assertEquals(List.of(readFile, readStock), options.getValue().getAdditionalTools(),
				"they reach the model as the tools made for this use of it, the path every such tool is wrapped on");
	}

	@Test
	void aToolDeclaredInCodeIsMountedAlsoByAnAgentSelectingNoToolByName() {
		AnAgentService service = aService(registryOf("searchOrders"));
		ToolCallback readStock = tool("readStock");

		assertEquals(List.of(readStock), service.withTheInlineTools(aBuyer(AgentInlineTools.of(readStock)), null));
		assertEquals(List.of("readStock"), names(service.getMountedTools(aBuyer(AgentInlineTools.of(readStock)))));
	}

	@Test
	void theToolOfALibraryKeepsItsNameAgainstOneDeclaredInCode() {
		AnAgentService service = aService(registryOf());
		ToolCallback ofTheLibrary = tool("readFile");
		ToolCallback declaredInCode = tool("readFile");
		ToolCallback readStock = tool("readStock");

		List<ToolCallback> bound = service.withTheInlineTools(aBuyer(AgentInlineTools.of(declaredInCode, readStock)),
				List.of(ofTheLibrary));

		assertEquals(2, bound.size());
		assertSame(ofTheLibrary, bound.get(0));
		assertSame(readStock, bound.get(1));
	}

	@Test
	void theMountedToolsTellTheOnesDeclaredInCodeUnderTheirOwnCategory() {
		AnAgentService service = aService(registryOf("searchOrders", "readStock"));

		AgentMountedTools mounted = service
				.getMountedTools(aBuyer(AgentInlineTools.of(tool("readStock"), tool("bookTruck")), "searchOrders",
						"readStock"));

		assertEquals(List.of("searchOrders", "readStock", "bookTruck"), names(mounted),
				"the one declared in code takes the place of the registered tool of its name");
		AgentMountedTools.MountedTool readStock = mounted.getTools().get(1);
		assertEquals(AgentInlineTools.CATEGORY.getCode(), readStock.getCategoryCode());
		assertEquals(AgentInlineTools.SOURCE_ID, readStock.getSourceId());
		assertTrue(AgentInlineTools.isInline(readStock));
		assertFalse(AgentInlineTools.isInline(mounted.getTools().get(0)));
		assertEquals("erp", mounted.getTools().get(0).getSourceId());
	}

	@Test
	void theMountedToolsLeaveOutTheOneDeclaredInCodeThatALibraryToolHasTheNameOf() {
		AIToolsAndResourcesLibraryType directory = new AIToolsAndResourcesLibraryType();
		directory.setId("working-directory");
		ToolReference readFile = new ToolReference();
		readFile.setName("readFile");
		directory.setTools(List.of(readFile));
		IGAIToolsLibraryInstancesService instances = mock(IGAIToolsLibraryInstancesService.class);
		when(instances.typesOf(any())).thenReturn(List.of(directory));
		IGRuntimeBinder binder = mock(IGRuntimeBinder.class);
		when(binder.getImplementationOf(IGAIToolsLibraryInstancesService.class)).thenReturn(instances);
		AnAgentService service = new AnAgentService(registryOf(), binder,
				mock(IGChatModelRuntimeConfigurationDao.class));
		GAgentConfig config = aBuyer(AgentInlineTools.of(tool("readFile"), tool("readStock")));
		config.setLibraryTypeIds(List.of("working-directory"));

		AgentMountedTools mounted = service.getMountedTools(config);

		assertEquals(List.of("readFile", "readStock"), names(mounted));
		assertEquals(IGAIToolsLibraryInstancesService.LIBRARY_CATEGORY.getCode(),
				mounted.getTools().get(0).getCategoryCode());
	}

	@Test
	void theCapabilitiesTellTheToolsDeclaredInCode() {
		AnAgentService service = aService(registryOf());
		AgentCapabilities capabilities = new AgentCapabilities();

		service.appendConfiguredTools(capabilities, aBuyer(AgentInlineTools.of(tool("readStock")), "searchOrders"));

		assertEquals(List.of("searchOrders", "readStock"),
				capabilities.getTools().stream().map(AgentCapabilityResource::getCode).toList());
		assertEquals("Does readStock", capabilities.getTools().get(1).getDescription());
	}

	@Test
	void theCatalogueOfTheToolsIsNeverAskedToHoldThem() {
		IGToolCallbackSourceRepositoryPattern registry = registryOf("searchOrders");
		AnAgentService service = aService(registry);

		service.getMountedTools(aBuyer(AgentInlineTools.of(tool("readStock")), "searchOrders"));

		assertEquals(List.of("searchOrders"),
				registry.getTools().stream().map(x -> x.getToolDefinition().name()).toList());
	}

	@Test
	void aToolIsDeclaredOfAFunctionWithWhatItReaches() {
		BiFunction<StockParam, ToolContext, String> stock = (param, context) -> "12 of " + param.article;
		ToolDataFlowTarget erp = new ToolDataFlowTarget(ToolDataFlowTarget.Kind.EXTERNAL_DATABASE, "erp", "ERP",
				"jdbc:db2://erp/stock", null, "Reads the stock of an article");

		AgentInlineTools tools = AgentInlineTools.builder()
				.add(stock, "readStock", "The stock of an article", StockParam.class, String.class, erp)
				.add(tool("bookTruck")).build();

		assertEquals(List.of("readStock", "bookTruck"), tools.getToolNames());
		assertEquals("The stock of an article", tools.find("readStock").getToolDefinition().description());
		assertTrue(tools.find("readStock").call("{\"article\":\"A-7\"}").contains("12 of A-7"));
		assertEquals(List.of(erp), tools.dataFlowTargetsOf("readStock"));
		assertTrue(tools.dataFlowTargetsOf("bookTruck").isEmpty());
		assertTrue(tools.dataFlowTargetsOf("unknown").isEmpty());
		assertNull(tools.find("unknown"));
		assertEquals("AgentInlineTools[readStock, bookTruck]", tools.toString());
	}

	@Test
	void aNameIsDeclaredOnceAndAToolHasAName() {
		assertThrows(IllegalArgumentException.class, () -> AgentInlineTools.of(tool("readStock"), tool("readStock")));
		assertThrows(IllegalArgumentException.class, () -> AgentInlineTools.builder().add((ToolCallback) null));
		assertTrue(AgentInlineTools.of().isEmpty());
		assertFalse(AgentInlineTools.declaredBy(aBuyer(AgentInlineTools.of())));
		assertFalse(AgentInlineTools.declaredBy(aBuyer(null)));
	}

	@Test
	void theyAreNeitherExchangedNorStoredAndACopyCarriesThemAsTheyAre() throws Exception {
		AgentInlineTools tools = AgentInlineTools.of(tool("readStock"));
		GAgentConfig config = aBuyer(tools, "searchOrders");

		String json = new ObjectMapper().writeValueAsString(config);
		assertFalse(json.contains("inlineTools"), json);
		assertFalse(json.contains("readStock"), json);
		assertNull(new ObjectMapper().readValue(json, GAgentConfig.class).getInlineTools());
		assertTrue(GAgentConfig.class.getDeclaredField("inlineTools").isAnnotationPresent(Transient.class),
				"the store does not keep the field");

		GAgentConfig copy = config.jsonClone();
		assertSame(tools, copy.getInlineTools());
		assertEquals(List.of("searchOrders"), copy.getEnabledFunctions());
	}
}
