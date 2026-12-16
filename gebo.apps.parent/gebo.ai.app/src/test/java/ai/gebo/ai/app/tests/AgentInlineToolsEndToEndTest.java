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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiFunction;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;

import ai.gebo.architecture.agents.controllers.GeboAgentsNetworkAdminController;
import ai.gebo.architecture.agents.model.AgentInlineTools;
import ai.gebo.architecture.agents.model.AgentMountedTools;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.model.PipelineType;
import ai.gebo.architecture.agents.repository.AgentConfigRepository;
import ai.gebo.architecture.agents.services.IAgentConfigDao;
import ai.gebo.architecture.agents.services.IDynamicAgentsNetworkDataSource;
import ai.gebo.architecture.agents.services.IGAgentsCopyService;
import ai.gebo.architecture.agents.services.IGDynamicAgentConfigDataSource;
import ai.gebo.architecture.ai.model.ToolCategoriesTree;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.ai.service.ToolsTokenBudget;
import ai.gebo.architecture.mcpserver.model.GeboMCPAgentsNetworkTool;
import ai.gebo.architecture.mcpserver.model.GeboMCPServerConfig;
import ai.gebo.architecture.mcpserver.runtime.GeboMCPAgentsNetworkAsToolsProvider;
import ai.gebo.llms.abstraction.layer.tests.TestChatModel;
import ai.gebo.llms.agent.chat.service.impl.AgenticLoopReactiveAgentServiceImpl;
import ai.gebo.llms.agent.chat.service.impl.GReactiveChatAgentsNetworkServiceFactoryImpl;
import ai.gebo.llms.agent.standard.config.StandardAgentsPromptsLibraryConfig;
import ai.gebo.llms.agent.standard.services.ChatRuntimeDataQueryAdapterAgentService;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema;

/**
 * Certifies, over the real path, the tools declared in code for an agent
 * ({@code GAgentConfig.inlineTools}): a configuration bean declares an agent with a
 * tool written inline and a network running it; the model of that agent is offered
 * the tool and calls it, as the user of the request, with the room its model call
 * leaves to the tools' results, as the search tools are called; and the tool is known
 * nowhere else - not in the catalogue of the tools, not in the store, not in the copy
 * an administrator makes of the agent.
 */
@TestPropertySource(properties = { "ai.gebo.agents.standard.enabled=true" })
@Import(AgentInlineToolsEndToEndTest.ABuyerDeclaredInCode.class)
public class AgentInlineToolsEndToEndTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String AGENT = "inlineToolsTestBuyerAgent";
	private static final String NETWORK = "INLINE_TOOLS_TEST_BUYER_NETWORK";
	private static final String TOOL = "readTestStockDeclaredInCode";
	private static final String CATALOGUE_TOOL = "readTestCatalogueDeclaredInCode";
	private static final String REQUEST = "GEBO_TEST_INLINE_TOOLS_REQUEST: how many A-7 are in stock?";
	private static final String CATALOGUE_REQUEST = "GEBO_TEST_INLINE_TOOLS_CATALOGUE: list the whole catalogue.";
	private static final String ANSWER = "GEBO_TEST_INLINE_TOOLS_ANSWER: there are 12 of A-7.";
	/** A result no model call of the test has room for: far more tokens than its context. */
	private static final String WHOLE_CATALOGUE = "Article A-7, bolt, zinc plated, box of 100. ".repeat(20000);

	/** What the model fills in to read the stock of an article. */
	public static class StockParam {
		public String article;
	}

	/** The articles the tool was asked for, and who it ran as each time. */
	private static final List<String> READ = new CopyOnWriteArrayList<String>();
	private static final List<String> READ_AS = new CopyOnWriteArrayList<String>();
	/** The room the tool found in its context, and what was left of it as it was called. */
	private static final List<ToolsTokenBudget> ROOMS = new CopyOnWriteArrayList<ToolsTokenBudget>();
	private static final List<Integer> ROOM_LEFT = new CopyOnWriteArrayList<Integer>();
	/** The id of the user request, as the tool read it from its context. */
	private static final List<String> REQUEST_IDS = new CopyOnWriteArrayList<String>();

	/** An agent with a tool written inline, and the network of one agent running it. */
	@TestConfiguration
	public static class ABuyerDeclaredInCode {

		@Bean
		public IGDynamicAgentConfigDataSource inlineToolsTestBuyerAgentDataSource() {
			final BiFunction<StockParam, ToolContext, String> readStock = (param, toolContext) -> {
				final Authentication user = SecurityContextHolder.getContext().getAuthentication();
				READ.add(param.article);
				READ_AS.add(user != null ? user.getName() : "nobody");
				// what a search tool reads of its call: the room and the request
				final ToolsTokenBudget room = ToolsTokenBudget.from(toolContext);
				if (room != null) {
					ROOMS.add(room);
					ROOM_LEFT.add(room.left());
				}
				final String requestId = ToolCallbackDeclarationUtil.requestId(toolContext);
				if (requestId != null) {
					REQUEST_IDS.add(requestId);
				}
				return "12 of " + param.article;
			};
			// a tool that does not size its result: the wrapper is its safety net
			final BiFunction<StockParam, ToolContext, String> readCatalogue = (param, toolContext) -> WHOLE_CATALOGUE;
			final GAgentConfig config = new GAgentConfig();
			config.setCode(AGENT);
			config.setDescription("Buyer with a tool declared in code");
			config.setAgentServiceId(AgenticLoopReactiveAgentServiceImpl.AGENTIC_LOOP_NETWORK_AGENT_SERVICE);
			config.setMainLoopPromptUseCode(StandardAgentsPromptsLibraryConfig.DEFAULT_CHAT_AGENT_PROMPT);
			config.setAgentRoleCode("REPORT_WRITER_AGENT");
			config.setAccessibleToAll(true);
			config.setUseDefaultChatModel(true);
			// no tool by name, none from the tool sources: only the one written here
			config.setInlineTools(AgentInlineTools.builder()
					.add(readStock, TOOL, "The stock of an article", StockParam.class, String.class)
					.add(readCatalogue, CATALOGUE_TOOL, "The whole catalogue", StockParam.class, String.class).build());
			return IGDynamicAgentConfigDataSource.of(config);
		}

		@Bean
		public IDynamicAgentsNetworkDataSource inlineToolsTestBuyerNetworkDataSource() {
			final GAgentsNetwork network = new GAgentsNetwork();
			network.setCode(NETWORK);
			network.setDescription("Buyer network with a tool declared in code");
			network.setChoosableForPipelineTypes(List.of(PipelineType.RAG_PIPELINE));
			network.setAgentsNetworkServiceFactoryId(
					GReactiveChatAgentsNetworkServiceFactoryImpl.REACTIVE_CHAT_AGENTS_NETWORK);
			network.setMaxLoopIteration(5);
			network.setScenarioDescription("A single agent answers the user on the stock, reading it with its tool.");
			network.setAccessibleToAll(true);
			final AgentNetworkParticipant input = new AgentNetworkParticipant();
			input.setAgentConfigCode(ChatRuntimeDataQueryAdapterAgentService.CHAT_RUNTIME_DATA_QUERY_ADAPTER);
			input.setInputNode(true);
			input.setOutputNode(false);
			final AgentNetworkParticipant agent = new AgentNetworkParticipant();
			agent.setAgentConfigCode(AGENT);
			agent.setInputNode(false);
			agent.setOutputNode(true);
			agent.setController(true);
			input.setCommunicationList(List.of(agent.getNetworkAgentName()));
			agent.setCommunicationList(List.of());
			network.setAgents(List.of(input, agent));
			return () -> List.of(network);
		}
	}

	@Autowired
	private GeboMCPAgentsNetworkAsToolsProvider networkToolsProvider;
	@Autowired
	private GeboAgentsNetworkAdminController networkController;
	@Autowired
	private IGToolCallbackSourceRepositoryPattern toolSources;
	@Autowired
	private IAgentConfigDao agentConfigDao;
	@Autowired
	private AgentConfigRepository agentConfigRepository;
	@Autowired
	private IGAgentsCopyService copyService;
	@Autowired
	private MongoTemplate mongoTemplate;

	/** The code of the chat profile of the test, given when it is stored. */
	private String profileCode;
	/** Whether the model already asked for the stock, in the run under way. */
	private final AtomicBoolean asked = new AtomicBoolean(false);
	/** The tools the model was offered by the calls carrying the request, as it reads them. */
	private final Set<String> offered = ConcurrentHashMap.newKeySet();
	/** Whether the call under way offers the tool declared in code. */
	private final ThreadLocal<Boolean> toolOffered = new ThreadLocal<Boolean>();
	/** The results of the catalogue tool, as the model read them in its following call. */
	private final List<String> catalogueAsTheModelReadIt = new CopyOnWriteArrayList<String>();

	@Override
	protected void beforeEachCallback() throws Exception {
		READ.clear();
		READ_AS.clear();
		ROOMS.clear();
		ROOM_LEFT.clear();
		REQUEST_IDS.clear();
		final GChatProfileConfiguration profile = new GChatProfileConfiguration();
		// a profile of its own for each test: a conversation takes its code from its profile's name
		profile.setDescription("Inline tools test profile " + java.util.UUID.randomUUID().toString().substring(0, 8));
		profile.setDefaultChatNetworkOfAgents(NETWORK);
		profileCode = persistentObjectManager.insert(profile).getCode();
		TestChatModel.setGlobalPromptObserver(prompt -> {
			toolOffered.remove();
			for (Message message : prompt != null ? prompt.getInstructions() : List.<Message>of()) {
				if (message instanceof ToolResponseMessage results) {
					for (ToolResponseMessage.ToolResponse result : results.getResponses()) {
						if (CATALOGUE_TOOL.equals(result.name())) {
							catalogueAsTheModelReadIt.add(result.responseData());
						}
					}
				}
			}
			if (prompt != null && prompt.getOptions() instanceof ToolCallingChatOptions options
					&& options.getToolCallbacks() != null) {
				for (ToolCallback callback : options.getToolCallbacks()) {
					final String name = callback.getToolDefinition().name();
					if (prompt.getContents() != null && prompt.getContents().contains(REQUEST)) {
						offered.add(name);
					}
					if (TOOL.equals(name)) {
						toolOffered.set(true);
					}
				}
			}
		});
		// the agent offered the tool, asked for the stock or for the catalogue, reads it once
		TestChatModel.setGlobalToolCallLogic(prompt -> {
			final String called = prompt == null ? null
					: prompt.contains(REQUEST) ? TOOL : prompt.contains(CATALOGUE_REQUEST) ? CATALOGUE_TOOL : null;
			if (called == null || !Boolean.TRUE.equals(toolOffered.get()) || !asked.compareAndSet(false, true)) {
				return null;
			}
			return List.of(new AssistantMessage.ToolCall("call-inline-tools-1", "function", called,
					"{\"article\":\"A-7\"}"));
		});
		TestChatModel.setGlobalResponseLogic(
				prompt -> prompt != null && (prompt.contains(REQUEST) || prompt.contains(CATALOGUE_REQUEST)) ? ANSWER
						: "");
	}

	/** Asks the network of the buyer, as an MCP caller does, in a conversation of the test profile. */
	private McpSchema.CallToolResult ask(String request) {
		GeboMCPServerConfig config = new GeboMCPServerConfig();
		config.setExportedUniqueRelativeUrl("test-inline-tools");
		GeboMCPAgentsNetworkTool tool = new GeboMCPAgentsNetworkTool();
		tool.setAgentsNetworkCode(NETWORK);
		tool.setToolName("ask_the_buyer");
		tool.setChatProfileCode(profileCode);
		config.setAgentNetworkAsTools(List.of(tool));
		final SyncToolSpecification specification = networkToolsProvider.buildTools(config).get(0);
		asked.set(false);
		return specification.callHandler().apply(null,
				new McpSchema.CallToolRequest("ask_the_buyer", Map.of("request", request)));
	}

	@Override
	protected void afterEachCallback() throws Exception {
		TestChatModel.clearGlobalToolCallLogic();
		TestChatModel.clearGlobalResponseLogic();
		TestChatModel.setGlobalPromptObserver(null);
	}

	@Test
	public void theModelOfTheAgentIsOfferedItsToolDeclaredInCodeAndCallsItAsTheUser() throws Exception {
		final McpSchema.CallToolResult result = ask(REQUEST);

		assertTrue(offered.contains(TOOL), "the model of the agent is offered its tool; it was offered: " + offered);
		assertFalse(Boolean.TRUE.equals(result.isError()), "the run answers: " + result.content());
		assertEquals(List.of("A-7"), READ, "the tool ran once, with what the model asked");
		assertEquals(List.of(DEFAULT_ALL_ROLES_USER), READ_AS, "as the user of the request");
		assertTrue(String.valueOf(result.content()).contains(ANSWER), "the answer comes back: " + result.content());
	}

	@Test
	public void theToolIsCalledWithTheRoomOfItsModelCallAndItsResultIsTakenOutOfIt() throws Exception {
		ask(REQUEST);

		assertEquals(1, ROOMS.size(), "the tool finds the room of its model call in its context, as a search tool does");
		assertTrue(ROOM_LEFT.get(0) > 0, "with room left as it is called: " + ROOM_LEFT);
		assertTrue(ROOMS.get(0).left() < ROOM_LEFT.get(0), "its call and its result are taken out of the room: "
				+ ROOM_LEFT.get(0) + " before, " + ROOMS.get(0).left() + " after");
		assertEquals(1, REQUEST_IDS.size(), "and the id of the user request");
	}

	@Test
	public void aResultLargerThanTheRoomIsCutBeforeTheModelReadsIt() throws Exception {
		final McpSchema.CallToolResult result = ask(CATALOGUE_REQUEST);

		assertFalse(Boolean.TRUE.equals(result.isError()), "the run answers: " + result.content());
		assertEquals(1, catalogueAsTheModelReadIt.size(), "the model read the result of the tool once");
		final String read = catalogueAsTheModelReadIt.get(0);
		assertTrue(read.length() < WHOLE_CATALOGUE.length() / 4,
				"cut to the room: " + read.length() + " of " + WHOLE_CATALOGUE.length() + " characters");
		assertTrue(read.contains("truncated") || read.contains("does not fit the room"),
				"and told as cut: ..." + read.substring(Math.max(0, read.length() - 200)));
	}

	@Test
	public void theToolIsToldWithTheAgentAndIsInNoCatalogue() {
		final AgentMountedTools mounted = networkController.getAgentsMountedTools(List.of(AGENT)).get(0);
		final AgentMountedTools.MountedTool told = mounted.getTools().stream().filter(x -> TOOL.equals(x.getName()))
				.findFirst().orElse(null);
		assertNotNull(told, "what the agent mounts tells its tool: " + mounted.getTools());
		assertEquals(AgentInlineTools.CATEGORY.getCode(), told.getCategoryCode());
		assertEquals("The stock of an article", told.getDescription());

		assertTrue(toolSources.getTools().stream().noneMatch(x -> TOOL.equals(x.getToolDefinition().name())),
				"no tool source registers it");
		assertTrue(toolSources.getTools(List.of(TOOL)).isEmpty(), "nobody mounts it by name");
		for (ToolCategoriesTree category : toolSources.getToolsTree(x -> true)) {
			assertFalse(AgentInlineTools.CATEGORY.getCode().equals(category.getCategory().getCode()),
					"its category is not one of the catalogue");
			assertTrue(category.getToolsReference().stream().noneMatch(x -> TOOL.equals(x.getName())),
					"the catalogue does not list it under " + category.getCategory().getCode());
		}
	}

	@Test
	public void itIsNeverStoredAndTheCopyOfTheAgentHasNone() throws Exception {
		assertTrue(AgentInlineTools.declaredBy(agentConfigDao.findByCode(AGENT)), "the declared agent keeps its tool");
		assertTrue(agentConfigRepository.findById(AGENT).isEmpty(), "a declared agent is not in the store");

		final OperationStatus<GAgentConfig> copied = copyService.copyAgent(AGENT);
		assertFalse(copied.isHasErrorMessages(), String.valueOf(copied.getMessages()));
		final String copyCode = copied.getResult().getCode();
		try {
			assertTrue(copied.getMessages().stream().map(GUserMessage::getSummary).toList().contains("Tools not copied"),
					"who copies the agent is told: " + copied.getMessages());
			final org.bson.Document stored = mongoTemplate.findById(copyCode, org.bson.Document.class,
					mongoTemplate.getCollectionName(GAgentConfig.class));
			assertNotNull(stored, "the copy is in the store");
			assertFalse(stored.containsKey("inlineTools"), "the store holds nothing of the tools: " + stored.keySet());
			assertFalse(stored.toJson().contains(TOOL), "not even the name of one");
			assertNull(agentConfigDao.findByCode(copyCode).getInlineTools(), "a stored agent has none");
			assertTrue(networkController.getAgentsMountedTools(List.of(copyCode)).get(0).getTools().stream()
					.noneMatch(x -> TOOL.equals(x.getName())), "and mounts none");
		} finally {
			agentConfigRepository.deleteById(copyCode);
		}
	}
}
