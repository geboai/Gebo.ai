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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import ai.gebo.architecture.agents.model.AgentInlineTools;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.services.IDynamicAgentsNetworkDataSource;
import ai.gebo.architecture.agents.services.IGDynamicAgentConfigDataSource;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.architecture.architect.agents.configmonster.controllers.ConfigMonsterController;
import ai.gebo.architecture.architect.agents.model.WaitedEntityOperation;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.AskUserEntityOperationsToolFactory;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.llms.abstraction.layer.tests.TestChatModel;
import ai.gebo.llms.agent.chat.service.impl.AgenticLoopPureChatReactiveAgentServiceImpl;
import ai.gebo.llms.agent.chat.service.impl.GReactiveChatAgentsNetworkServiceFactoryImpl;
import ai.gebo.llms.agent.standard.config.StandardAgentsPromptsLibraryConfig;
import ai.gebo.llms.agent.standard.services.ChatRuntimeDataQueryAdapterAgentService;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineService;

/**
 * An assistant of the config monster asking the administrator to insert an entity, over
 * the real path with only the model scripted: it drafts a project in a knowledge base,
 * is told when the one it names is not there, and goes on told which project was
 * inserted.
 */
@Import(AskUserInsertEndToEndTest.AnAssistantDeclaredInCode.class)
@TestPropertySource(properties = { "ai.gebo.agents.standard.enabled=true" })
public class AskUserInsertEndToEndTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String PIPELINE = "ask-user-insert-test";
	private static final String NETWORK = "ASK_USER_INSERT_TEST_NETWORK";
	private static final String AGENT = "askUserInsertTestAgent";
	private static final String REQUEST = "GEBO_TEST_INSERT_REQUEST: I need a project for the contracts.";
	private static final String INSERT_TOOL = "askUserInsertGProject";
	private static final String INSERTED = "contracts-of-the-test";
	private static final String ANSWER = "GEBO_TEST_INSERT_ANSWER";
	private static final Duration TIMEOUT = Duration.ofSeconds(120);

	@TestConfiguration
	public static class AnAssistantDeclaredInCode {
		@Bean
		public IGDynamicAgentConfigDataSource askUserInsertTestAgentDataSource(IEntityOperationAccessService access) {
			final GAgentConfig config = new GAgentConfig();
			config.setCode(AGENT);
			config.setDescription("Assistant asking the administrator to insert a project");
			config.setAgentServiceId(
					AgenticLoopPureChatReactiveAgentServiceImpl.AGENTIC_LOOP_PURE_CHAT_NETWORK_AGENT_SERVICE);
			config.setMainLoopPromptUseCode(StandardAgentsPromptsLibraryConfig.PURE_CHAT_AGENT_PROMPT);
			config.setAgentRoleCode("REPORT_WRITER_AGENT");
			config.setAccessibleToAll(true);
			config.setUseDefaultChatModel(true);
			config.setInlineTools(AgentInlineTools.builder().add(AskUserEntityOperationsToolFactory
					.declareAskUserInsertTool(GProject.class, "GProject", "project", access, false)).build());
			return IGDynamicAgentConfigDataSource.of(config);
		}

		@Bean
		public IDynamicAgentsNetworkDataSource askUserInsertTestNetworkDataSource() {
			final AgentNetworkParticipant input = new AgentNetworkParticipant();
			input.setAgentConfigCode(ChatRuntimeDataQueryAdapterAgentService.CHAT_RUNTIME_DATA_QUERY_ADAPTER);
			input.setInputNode(true);
			final AgentNetworkParticipant agent = new AgentNetworkParticipant();
			agent.setAgentConfigCode(AGENT);
			agent.setOutputNode(true);
			agent.setController(true);
			input.setCommunicationList(List.of(agent.getNetworkAgentName()));
			agent.setCommunicationList(List.of());
			final GAgentsNetwork network = new GAgentsNetwork();
			network.setCode(NETWORK);
			network.setDescription("Network of the assistant of the test");
			network.setHidden(true);
			network.setAccessibleToAll(true);
			network.setAgentsNetworkServiceFactoryId(
					GReactiveChatAgentsNetworkServiceFactoryImpl.REACTIVE_CHAT_AGENTS_NETWORK);
			network.setMaxLoopIteration(5);
			network.setScenarioDescription("A single agent asks the administrator to insert a project.");
			network.setAgents(List.of(input, agent));
			return () -> List.of(network);
		}

		@Bean
		public IConfigurationMonsterPipeline askUserInsertTestPipeline() {
			return new IConfigurationMonsterPipeline() {
				@Override
				public String getPipelineId() {
					return PIPELINE;
				}

				@Override
				public String getTitle() {
					return "Assistant of the test";
				}

				@Override
				public String getAgentsNetworkCode() {
					return NETWORK;
				}
			};
		}
	}

	@Autowired
	private IChatPipelineService chatPipelineService;
	@Autowired
	private ConfigMonsterController configMonster;
	@Autowired
	private IGPersistentObjectManager entries;
	private String knowledgeBase;
	/** What the insert tool told the model. */
	private final List<String> told = new CopyOnWriteArrayList<>();

	@Override
	protected void beforeEachCallback() throws Exception {
		final GKnowledgeBase existing = new GKnowledgeBase();
		existing.setDescription("GEBO_TEST_INSERT_EXISTING_KB");
		knowledgeBase = entries.insert(existing).getCode();
		// the contents of a prompt have no tool results: they are read from its messages
		TestChatModel.setGlobalPromptObserver(prompt -> prompt.getInstructions().stream()
				.filter(x -> x instanceof ToolResponseMessage).map(x -> (ToolResponseMessage) x)
				.flatMap(x -> x.getResponses().stream()).filter(x -> INSERT_TOOL.equals(x.name()))
				.forEach(x -> told.add(x.responseData())));
		TestChatModel.setGlobalToolCallLogic(prompt -> {
			if (prompt == null || !prompt.contains(REQUEST) || prompt.contains(INSERTED)) {
				return null;
			}
			// a knowledge base made up first, then, once told it is not there, the one there is
			return told.isEmpty() ? draft("call-insert-1", "made-up-knowledge-base")
					: draft("call-insert-2", knowledgeBase);
		});
		TestChatModel
				.setGlobalResponseLogic(prompt -> prompt != null && prompt.contains(INSERTED) ? ANSWER : "");
	}

	@Override
	protected void afterEachCallback() throws Exception {
		TestChatModel.clearGlobalPromptObserver();
		TestChatModel.clearGlobalToolCallLogic();
		TestChatModel.clearGlobalResponseLogic();
	}

	private static List<AssistantMessage.ToolCall> draft(String id, String knowledgeBase) {
		return List.of(new AssistantMessage.ToolCall(id, "function", INSERT_TOOL,
				"{\"dialog\":{\"stepTitle\":\"The contracts\",\"stepDetailedIndications\":\"Check the name\"},"
						+ "\"draft\":{\"code\":\"made-up\",\"description\":\"Contracts\",\"rootKnowledgeBaseCode\":\""
						+ knowledgeBase + "\"},\"whyNeeded\":\"None holds the contracts\"}"));
	}

	private static GeboChatRequest request(String chat, String query) {
		final GeboChatRequest request = new GeboChatRequest();
		request.setUserChatContextCode(chat);
		request.setQuery(query);
		return request;
	}

	@Test
	public void itDraftsTheProjectAndGoesOnOnceItIsInserted() throws Exception {
		final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

		chatPipelineService.streamingChat(PIPELINE, request(chat, REQUEST), new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);

		final NetworkOfAgentsSuspendedState state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the assistant waits for the administrator"));
		assertTrue(told.get(0).contains("made-up-knowledge-base"), told.get(0));
		assertEquals(1, state.getConditions().size(), "the wrong draft was not put to the administrator");
		assertEquals(WaitedEntityOperation.CONDITION_TYPE, state.getConditions().get(0).getConditionType());
		final Map<String, Object> asked = state.getConditions().get(0).getAttributes();
		assertEquals("GProject", asked.get("entityAlias"));
		assertEquals("project", asked.get("entityDescription"));
		assertEquals("NEW", asked.get("uiAction"));
		assertEquals("The contracts", asked.get("stepTitle"));
		final Map<?, ?> draft = (Map<?, ?>) asked.get("draft");
		assertEquals("Contracts", draft.get("description"));
		assertEquals(knowledgeBase, draft.get("rootKnowledgeBaseCode"));
		assertFalse(draft.containsKey("code"), "a new entry has no code yet");

		final AgentSuspendedWaitingConditionReactionDto done = new AgentSuspendedWaitingConditionReactionDto();
		done.setConditionId(state.getConditions().get(0).getConditionId());
		done.setConditionType(WaitedEntityOperation.CONDITION_TYPE);
		done.setAttributes(new LinkedHashMap<>(
				Map.of("feedbackAction", "INSERTED", "code", INSERTED, "description", "Contracts")));
		final NetworkOfAgentsSuspendedStateReaction reaction = new NetworkOfAgentsSuspendedStateReaction();
		reaction.setNetworkOfAgentsBlockId(state.getNetworkOfAgentsBlockId());
		reaction.setReactions(List.of(done));
		final GeboChatRequest respawn = request(chat, "Done");
		respawn.setNetworkOfAgentsSuspendedStateReaction(reaction);
		final List<GeboChatMessageEnvelope> streamed = chatPipelineService
				.streamingRespawnAgenticChat(PIPELINE, respawn, new LinkedHashMap<>()).collectList().block(TIMEOUT);

		final GeboChatResponse answer = streamed.stream()
				.filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
				.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
		assertNotNull(answer, "the assistant goes on");
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(ANSWER), answer.getQueryResponse());
	}
}
