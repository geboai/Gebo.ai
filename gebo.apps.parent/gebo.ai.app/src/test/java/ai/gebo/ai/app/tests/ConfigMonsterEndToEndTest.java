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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ai.gebo.architecture.agents.controllers.GeboAgentsNetworkAdminController;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.services.IDynamicAgentsNetworkDataSource;
import ai.gebo.architecture.agents.tools.AskUserSingleChoiceQuestionTool;
import ai.gebo.architecture.architect.agents.configmonster.ConfigMonsterConstants;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.llms.abstraction.layer.tests.TestChatModel;
import ai.gebo.llms.agent.chat.service.impl.GReactiveChatAgentsNetworkServiceFactoryImpl;
import ai.gebo.llms.agent.standard.config.AgenticLoopAgentsInitialization;
import ai.gebo.llms.agent.standard.services.ChatRuntimeDataQueryAdapterAgentService;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineService;
import ai.gebo.llms.chat.pipelines.service.IPipelineToolingAdminService;
import ai.gebo.model.GUserMessage;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * A config monster declared in code, over a hidden network of agents, used as the UI
 * does, with only the model scripted: the administrator chooses it by its title, opens
 * a conversation and is answered by its network, also after the agent suspended on a
 * question; the conversation stays out of the administrator's own chats, the network
 * and the pipeline out of the administration listings, and whoever is not an
 * administrator out of it, by the controller and by the chat pipelines' endpoint alike.
 */
@Import(ConfigMonsterEndToEndTest.AMonsterDeclaredInCode.class)
@TestPropertySource(properties = { "ai.gebo.agents.standard.enabled=true",
		// Test-only signing key: the test context configures none, and the tokens below must be verifiable.
		"ai.gebo.security.auth.token-secret=dGVzdC1vbmx5LXNpZ25pbmcta2V5LWZvci10aGUtY29uZmlnLW1vbnN0ZXItdGVzdC1uZXZlci1hLXJlYWwtc2VjcmV0LTAxMjM0NTY3ODkwMTIzNDU2Nzg5" })
public class ConfigMonsterEndToEndTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String PIPELINE = "config-monster-test";
	private static final String TITLE = "Config monster of the test";
	private static final String NETWORK = "CONFIG_MONSTER_TEST_NETWORK";
	private static final String CONTROLLER = "/api/admin/ConfigMonsterController/";
	private static final String MY_CHATS = "/api/users/GeboUserChatsController/getMyChats";
	private static final String CHAT_HISTORY = "/api/users/GeboUserChatsController/getChatHistory";
	private static final String MENU = "/api/users/GeboChatPipelinesController/personalPipelinesChatMenu";
	private static final String PLAIN_USER = "config-monster-user@gebo.ai";
	private static final String QUESTION = "GEBO_TEST_CONFIG_MONSTER_QUESTION: set the platform up.";
	private static final String ASKING_QUESTION = "GEBO_TEST_CONFIG_MONSTER_ASKING: ask me the provider first.";
	private static final String ANSWER = "GEBO_TEST_CONFIG_MONSTER_ANSWER";
	private static final String FAILING_QUESTION = "GEBO_TEST_CONFIG_MONSTER_FAILING: what about our ERP?";
	private static final String PROVIDER_FAILURE = "what the provider of the test said";
	private static final String TOLD_THE_CHOICE = " chose: Ollama";
	private static final Duration TIMEOUT = Duration.ofSeconds(120);

	@TestConfiguration
	public static class AMonsterDeclaredInCode {
		@Bean
		public IDynamicAgentsNetworkDataSource configMonsterTestNetworkDataSource() {
			final GAgentsNetwork network = new GAgentsNetwork();
			network.setCode(NETWORK);
			network.setDescription("Network of the config monster of the test");
			network.setHidden(true);
			network.setAgentsNetworkServiceFactoryId(
					GReactiveChatAgentsNetworkServiceFactoryImpl.REACTIVE_CHAT_AGENTS_NETWORK);
			network.setMaxLoopIteration(5);
			network.setScenarioDescription("A single agent helps the administrator to configure the platform.");
			network.setAccessibleToAll(true);
			final AgentNetworkParticipant input = new AgentNetworkParticipant();
			input.setAgentConfigCode(ChatRuntimeDataQueryAdapterAgentService.CHAT_RUNTIME_DATA_QUERY_ADAPTER);
			input.setInputNode(true);
			final AgentNetworkParticipant agent = new AgentNetworkParticipant();
			agent.setAgentConfigCode(AgenticLoopAgentsInitialization.AGENTIC_LOOP_PURE_CHAT_AGENT_CONFIG);
			agent.setOutputNode(true);
			agent.setController(true);
			input.setCommunicationList(List.of(agent.getNetworkAgentName()));
			agent.setCommunicationList(List.of());
			network.setAgents(List.of(input, agent));
			return () -> List.of(network);
		}

		@Bean
		public IConfigurationMonsterPipeline configMonsterTestPipeline() {
			return new IConfigurationMonsterPipeline() {
				@Override
				public String getPipelineId() {
					return PIPELINE;
				}

				@Override
				public String getTitle() {
					return TITLE;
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
	private IPipelineToolingAdminService pipelineTooling;
	@Autowired
	private GeboAgentsNetworkAdminController networksAdmin;
	@Autowired
	private GUserChatSessionRepository sessionsRepo;
	@Autowired
	private WebApplicationContext context;
	@Autowired
	private FilterChainProxy securityFilters;
	@Autowired
	private LocalJwtTokenProvider tokens;
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final List<String> prompts = new CopyOnWriteArrayList<>();

	@Override
	protected void beforeEachCallback() throws Exception {
		if (getUser(PLAIN_USER) == null) {
			createUser(PLAIN_USER, List.of("USER"));
		}
		TestChatModel.setGlobalToolCallLogic(prompt -> prompt != null && prompt.contains(ASKING_QUESTION)
				&& !prompt.contains(TOLD_THE_CHOICE)
						? List.of(new AssistantMessage.ToolCall("call-config-monster-1", "function",
								AskUserSingleChoiceQuestionTool.TOOL_NAME, questionArguments()))
						: null);
		TestChatModel.setGlobalResponseLogic(prompt -> {
			prompts.add(String.valueOf(prompt));
			if (prompt != null && prompt.contains(FAILING_QUESTION) && !prompt.contains(QUESTION)) {
				throw new IllegalStateException(PROVIDER_FAILURE);
			}
			return prompt != null && (prompt.contains(QUESTION) || prompt.contains(TOLD_THE_CHOICE)) ? ANSWER : "";
		});
	}

	@Override
	protected void afterEachCallback() throws Exception {
		TestChatModel.clearGlobalToolCallLogic();
		TestChatModel.clearGlobalResponseLogic();
	}

	private String questionArguments() {
		try {
			return objectMapper.writeValueAsString(Map.of("question", "Which provider?", "whyNeeded", "To set it up.",
					"options", List.of(Map.of("label", "Ollama", "description", "Local models"),
							Map.of("label", "OpenAI", "description", "Remote models")),
					"customAnswerAllowed", false, "mandatory", true));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private MockHttpServletResponse http(String username, MockHttpServletRequestBuilder request) throws Exception {
		// the filters clear the security context of the test's thread: it is put back
		final MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilters)
				.alwaysDo(result -> impersonateAdminUser()).build();
		final String token = tokens.createToken(username, new Date(System.currentTimeMillis() + 600_000));
		return mvc.perform(request.header("Authorization", "Bearer " + token)).andReturn().getResponse();
	}

	private JsonNode json(MockHttpServletResponse response) throws Exception {
		assertEquals(200, response.getStatus(), response.getContentAsString());
		return objectMapper.readTree(response.getContentAsString());
	}

	private String openChat() throws Exception {
		final JsonNode chat = json(http(DEFAULT_ALL_ROLES_USER,
				post(CONTROLLER + "createConfigMonsterChat").param("pipelineId", PIPELINE)));
		assertEquals(PIPELINE, chat.path("pipelineCode").asText());
		assertEquals(ConfigMonsterConstants.CONFIG_MONSTER_CONTEXT, chat.path("contextCode").asText());
		return chat.path("code").asText();
	}

	private static GeboChatRequest request(String chat, String query) {
		final GeboChatRequest request = new GeboChatRequest();
		request.setUserChatContextCode(chat);
		request.setQuery(query);
		return request;
	}

	private static GeboChatResponse lastOf(List<GeboChatMessageEnvelope> streamed) {
		return streamed.stream().filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
				.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
	}

	private List<GeboChatMessageEnvelope> stream(GeboChatRequest request) throws Exception {
		return chatPipelineService.streamingChat(PIPELINE, request, new LinkedHashMap<>()).collectList().block(TIMEOUT);
	}

	@Test
	public void theAdministratorChoosesItAndItsNetworkAnswers() throws Exception {
		final JsonNode offered = json(http(DEFAULT_ALL_ROLES_USER, get(CONTROLLER + "getConfigMonsterPipelines")));
		assertTrue(offered.findValuesAsText("title").contains(TITLE), offered.toString());

		final String chat = openChat();
		final GeboChatResponse answer = lastOf(stream(request(chat, QUESTION)));

		assertNotNull(answer, "the run ends with its response");
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(ANSWER), answer.getQueryResponse());
		assertEquals(ConfigMonsterConstants.CONFIG_MONSTER_AGENTIC_ANSWER, answer.getPipelineRouterDecisionCode());
		final GUserChatSession saved = sessionsRepo.findById(chat).orElseThrow();
		assertEquals(1, saved.getInteractions().size(), "the interaction is kept in the conversation");
		assertNull(saved.getChatProfileCode(), "no chat profile, so no knowledge base");
	}

	@Test
	public void anAgentSuspendedOnAQuestionGoesOnWithTheAnswer() throws Exception {
		final String chat = openChat();
		stream(request(chat, ASKING_QUESTION));
		final NetworkOfAgentsSuspendedState state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the network waits for the answer"));
		final AgentSuspendedWaitingConditionReactionDto chosen = new AgentSuspendedWaitingConditionReactionDto();
		chosen.setConditionId(state.getConditions().get(0).getConditionId());
		chosen.setConditionType(state.getConditions().get(0).getConditionType());
		chosen.setAttributes(new LinkedHashMap<>(Map.of("chosenOption", "Ollama")));
		final NetworkOfAgentsSuspendedStateReaction reaction = new NetworkOfAgentsSuspendedStateReaction();
		reaction.setNetworkOfAgentsBlockId(state.getNetworkOfAgentsBlockId());
		reaction.setReactions(List.of(chosen));
		final GeboChatRequest respawn = request(chat, "Ollama");
		respawn.setNetworkOfAgentsSuspendedStateReaction(reaction);

		final GeboChatResponse answer = lastOf(
				chatPipelineService.streamingRespawnAgenticChat(PIPELINE, respawn, new LinkedHashMap<>()).collectList()
						.block(TIMEOUT));

		assertNotNull(answer, "the respawn ends with its response");
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(ANSWER), answer.getQueryResponse());
		assertTrue(chatPipelineService.pendingNetworkOfAgentsSuspension(chat).isEmpty(), "nothing waits any more");
	}

	@Test
	public void aQuestionTheProviderFailedIsKeptWithTheReason() throws Exception {
		final String chat = openChat();
		final List<GeboChatMessageEnvelope> streamed = stream(request(chat, FAILING_QUESTION));
		final GeboChatResponse failed = lastOf(streamed);

		// the error pops up in the chat while the request runs, as every failure of the network
		assertTrue(streamed.stream().map(GeboChatMessageEnvelope::getContent).filter(GUserMessage.class::isInstance)
				.map(GUserMessage.class::cast).anyMatch(x -> x.getSeverity() == GUserMessage.MsgServerity.error
						&& x.getSummary().contains(PROVIDER_FAILURE)), "the failure is told live");
		assertNotNull(failed, "the run ends with its response");
		assertTrue(failed.getBackendMessages().stream().anyMatch(x -> x.getSummary().contains(PROVIDER_FAILURE)),
				"told with the answer that did not come: " + failed.getBackendMessages());
		// who opens the conversation again reads it
		final JsonNode history = json(
				http(DEFAULT_ALL_ROLES_USER, get(CHAT_HISTORY).param("code", chat))).path("interactions");
		assertEquals(1, history.size(), "the question is kept: " + history);
		final JsonNode reason = history.get(0).path("response").path("backendMessages");
		assertEquals(1, reason.size(), reason.toString());
		assertEquals("error", reason.get(0).path("severity").asText());
		assertTrue(reason.get(0).path("summary").asText().contains(PROVIDER_FAILURE), reason.toString());

		// and the conversation goes on, the answer that comes with no error on it
		final GeboChatResponse answer = lastOf(stream(request(chat, QUESTION)));
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(ANSWER), answer.getQueryResponse());
		assertTrue(answer.getBackendMessages().isEmpty(), "no error on it: " + answer.getBackendMessages());
	}

	@Test
	public void theConversationsStayApartFromTheUsersChats() throws Exception {
		final String chat = openChat();

		assertTrue(json(http(DEFAULT_ALL_ROLES_USER, get(CONTROLLER + "getMyConfigMonsterChats")))
				.findValuesAsText("code").contains(chat));
		assertFalse(json(http(DEFAULT_ALL_ROLES_USER, get(MY_CHATS))).findValuesAsText("code").contains(chat));
	}

	@Test
	public void theNetworkAndThePipelineAreNotListed() throws Exception {
		assertTrue(networksAdmin.getAgentsNetwork().stream().noneMatch(x -> NETWORK.equals(x.getCode())));
		assertTrue(pipelineTooling.getPipelinesTooling().stream().noneMatch(x -> PIPELINE.equals(x.getPipelineCode())));
		final JsonNode menu = json(http(DEFAULT_ALL_ROLES_USER, get(MENU).param("pipelineCode", PIPELINE)));
		assertEquals(1, menu.size(), "the chat control loads the menu of the pipeline: " + menu);
	}

	@Test
	public void whoIsNotAnAdministratorIsRefused() throws Exception {
		assertEquals(403, http(PLAIN_USER, get(CONTROLLER + "getConfigMonsterPipelines")).getStatus());
		assertEquals(403, http(PLAIN_USER, get(CONTROLLER + "getMyConfigMonsterChats")).getStatus());
		assertEquals(403, http(PLAIN_USER, post(CONTROLLER + "createConfigMonsterChat").param("pipelineId", PIPELINE))
				.getStatus());

		// the chat pipelines' endpoint takes any pipeline code: the streaming step refuses the run
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(PLAIN_USER,
				"NOPASSWORD", List.of(new SimpleGrantedAuthority("USER"))));
		prompts.clear();
		final List<GeboChatMessageEnvelope> streamed = stream(request(null, QUESTION));

		assertNull(lastOf(streamed), "the run is refused");
		assertTrue(prompts.stream().noneMatch(x -> x.contains(ANSWER)), "nothing was answered");
		final List<String> told = streamed.stream().filter(x -> x.getContent() instanceof GUserMessage)
				.map(x -> (GUserMessage) x.getContent()).map(x -> x.getSummary() + ": " + x.getDetail()).toList();
		assertTrue(told.stream().anyMatch(x -> x.contains("administrators only")), "the refusal is said: " + told);
	}
}
