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

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import com.sun.net.httpserver.HttpServer;

import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;

import ai.gebo.architecture.agents.actions.ActionRequestDecisionTool;
import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import ai.gebo.architecture.humanintheloop.actions.ActionRequestView;
import ai.gebo.architecture.humanintheloop.actions.ActionRequestsSource;
import ai.gebo.architecture.humanintheloop.actions.GActionRequest;
import ai.gebo.architecture.humanintheloop.actions.IActionRequestsService;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.agents.conditionevents.model.WaitingBlockView;
import ai.gebo.architecture.agents.conditionevents.services.IWaitingConditionsService;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.repository.GNetworkOfAgentsSuspensionRepository;
import ai.gebo.architecture.agents.services.INotificationSink;
import ai.gebo.architecture.agents.services.IAgentsNetworkDao;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopRequestView;
import ai.gebo.architecture.humanintheloop.requests.IHumanInTheLoopRequestsService;
import ai.gebo.architecture.openapiclients.controllers.OpenApiServiceConfigController;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiDescriptionSource;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.repository.OpenApiServiceConfigRepository;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiToolsSource;
import ai.gebo.llms.abstraction.layer.model.RequestContextType;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.llms.abstraction.layer.tests.TestChatModel;
import ai.gebo.llms.agent.standard.config.AgenticLoopAgentsInitialization;
import ai.gebo.llms.agent.standard.services.GChatEnvironmentRunRequest;
import ai.gebo.llms.agent.standard.services.IGChatEnvironment;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineService;

/**
 * An agent calls an operation of a web service that a person has to allow, with only
 * the model scripted: where a service asked, the request is among the human in the
 * loop ones; in a chat it is in the conversation. Either way the person reads what is
 * called and with what, and the web service is reached only when they allow it. An
 * operation that is an action request does not stop the agents: they go on with its
 * operation identifier, and read with it, in a later question, what was decided.
 */
@TestPropertySource(properties = { "ai.gebo.agents.standard.enabled=true",
		"ai.gebo.agents.standard.default-chat-network-of-agents=AGENTIC_LOOP_AGENTS_NETWORK" })
public class WebServiceConfirmationEndToEndTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String USER_QUESTION = "Please answer in English, write down that 3 pieces of P-1 went out.";
	private static final String LATER_QUESTION = "Please answer in English, was that movement written down in the end?";
	private static final INotificationSink NO_NOTICES = state -> {
	};
	private static final String ARGUMENTS = "{\"product\":\"P-1\",\"quantity\":3}";
	private static final String DESCRIPTION = """
			{"openapi":"3.0.3","info":{"title":"Stock","version":"2"},"servers":[{"url":"%s/api"}],
			 "paths":{"/movements":{"post":{"operationId":"addMovement","summary":"Adds a movement of the stock",
			  "requestBody":{"required":true,"content":{"application/json":{"schema":{"type":"object",
			   "required":["product","quantity"],"properties":{
			    "product":{"type":"string","description":"The code of the product"},"quantity":{"type":"integer"}}}}}},
			  "responses":{"201":{"description":"created"}}}}}}
			""";

	@Autowired
	private OpenApiServiceConfigController controller;
	@Autowired
	private OpenApiServiceConfigRepository services;
	@Autowired
	private IGChatEnvironment environment;
	@Autowired
	private IAgentsNetworkDao networks;
	@Autowired
	private IChatPipelineService pipelines;
	@Autowired
	private IWaitingConditionsService waiting;
	@Autowired
	private IHumanInTheLoopRequestsService requests;
	@Autowired
	private GNetworkOfAgentsSuspensionRepository blocks;
	@Autowired
	private GUserChatSessionRepository sessions;
	@Autowired
	private IGChatSessionLifeCycleService lifeCycle;

	@Autowired
	private IActionRequestsService actionRequests;
	@Autowired
	private MongoOperations mongo;

	private final List<String> calls = new CopyOnWriteArrayList<String>();
	private final tools.jackson.databind.json.JsonMapper json = tools.jackson.databind.json.JsonMapper.builder().build();
	private HttpServer server;
	private volatile String lastToolResult;
	/** The operation identifier the model reads the decision of, when the user asks for it. */
	private volatile String operationToRead = null;

	@Override
	protected void beforeEachCallback() throws Exception {
		impersonateAdminUser();
		services.deleteAll();
		mongo.remove(new Query(), GActionRequest.class);
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/api", exchange -> {
			calls.add(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " "
					+ new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			final byte[] body = "{\"movement\":\"M-77\"}".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "application/json");
			exchange.sendResponseHeaders(201, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
		final OpenApiServiceConfig given = new OpenApiServiceConfig();
		given.setDescriptionSource(OpenApiDescriptionSource.DOCUMENT);
		given.setDescriptionContent(DESCRIPTION.formatted("http://127.0.0.1:" + server.getAddress().getPort()));
		final OpenApiServiceConfig read = controller.readOpenApiDescription(given).getResult();
		read.setAuthenticationType(OpenApiAuthenticationType.NONE);
		final OpenApiOperation movement = read.getOperations().get(0);
		movement.setExported(true);
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, movement.getConfirmation(), "an operation that writes is confirmed");
		assertFalse(controller.insertOpenApiServiceConfig(read).isHasErrorMessages());

		// what the tools answered in the prompt the model is given
		TestChatModel.setGlobalPromptObserver(prompt -> {
			String result = null;
			for (Message message : prompt.getInstructions()) {
				if (message instanceof ToolResponseMessage response) {
					result = response.getResponses().get(0).responseData();
				}
			}
			lastToolResult = result;
		});
		operationToRead = null;
		TestChatModel.setGlobalToolCallLogic(prompt -> {
			if (prompt != null && operationToRead != null && prompt.contains(LATER_QUESTION) && lastToolResult == null
					&& !prompt.contains("Minimal Question Rewriter") && !prompt.contains("summarization assistant")) {
				return List.of(new AssistantMessage.ToolCall("call-" + UUID.randomUUID(), "function",
						ActionRequestDecisionTool.TOOL_NAME, "{\"operationIds\":[\"" + operationToRead + "\"]}"));
			}
			final boolean refused = prompt != null && prompt.contains("A person refused the call to the tool");
			if (prompt == null || !prompt.contains(USER_QUESTION) || refused || lastToolResult != null
					|| prompt.contains("Minimal Question Rewriter") || prompt.contains("summarization assistant")) {
				return null;
			}
			return List.of(new AssistantMessage.ToolCall("call-" + UUID.randomUUID(), "function", "stock_addMovement",
					ARGUMENTS));
		});
		TestChatModel.setGlobalResponseLogic(prompt -> {
			if (prompt == null || prompt.contains("summarization assistant")) {
				return "Stock";
			}
			if (operationToRead != null) {
				return lastToolResult != null ? "DECIDED: " + lastToolResult : "";
			}
			if (prompt.contains("A person refused the call to the tool")) {
				return "NOT WRITTEN DOWN" + (prompt.contains("Count them again") ? ": they are to be counted again" : "");
			}
			return lastToolResult != null ? "WRITTEN DOWN with " + lastToolResult : "";
		});
	}

	@Override
	protected void afterEachCallback() throws Exception {
		TestChatModel.clearGlobalPromptObserver();
		TestChatModel.clearGlobalToolCallLogic();
		TestChatModel.clearGlobalResponseLogic();
		server.stop(0);
		services.deleteAll();
	}

	/** The agents of the chats, given the tools of the web services. */
	private GAgentsNetwork network() {
		final GAgentsNetwork network = json.readValue(
				json.writeValueAsString(
						networks.findByCode(AgenticLoopAgentsInitialization.AGENTIC_LOOP_AGENTS_NETWORK)),
				GAgentsNetwork.class);
		for (AgentNetworkParticipant participant : network.getAgents()) {
			participant.setAdditionalToolSources(List.of(OpenApiToolsSource.ID));
		}
		return network;
	}

	private GeboChatRequest asked(boolean attended) throws Exception {
		final GeboChatRequest request = environment.requestOf(USER_QUESTION, null, null);
		final var run = environment.run(GChatEnvironmentRunRequest.builder().sink(NO_NOTICES).network(network()).request(request)
				.toolCallingOfThisRun(GeboToolCalling.builder().caller("test:confirmation").build()).origin("TEST")
				.attended(attended).build());
		assertTrue(run.isSuspended(), "the call is put to a person");
		assertEquals(List.of(), calls, "nothing reaches the web service before");
		return request;
	}

	private static List<String> table(AgentSuspendedWaitingConditionDto condition) {
		return ((List<?>) condition.getAttributes().get("toolCallAttributes")).stream().map(row -> (Map<?, ?>) row)
				.map(row -> row.get("attribute") + " | " + row.get("value")
						+ (row.get("description") != null ? " | " + row.get("description") : ""))
				.toList();
	}

	private void readsWhatIsCalled(AgentSuspendedWaitingConditionDto condition) {
		assertEquals(Boolean.TRUE, condition.getAttributes().get("toolCallConfirmation"));
		assertEquals(
				List.of("Web service | Stock", "Operation | POST /movements",
						"Address | http://127.0.0.1:" + server.getAddress().getPort() + "/api/movements",
						"What it does | Adds a movement of the stock", "product | P-1 | The code of the product",
						"quantity | 3"),
				table(condition));
	}

	private static NetworkOfAgentsSuspendedStateReaction answer(String block, AgentSuspendedWaitingConditionDto condition,
			String option, String message) {
		final AgentSuspendedWaitingConditionReactionDto reaction = new AgentSuspendedWaitingConditionReactionDto();
		reaction.setConditionId(condition.getConditionId());
		reaction.setConditionType(condition.getConditionType());
		final LinkedHashMap<String, Object> attributes = new LinkedHashMap<String, Object>(Map.of("chosenOption", option));
		if (message != null) {
			attributes.put("customExplanation", message);
		}
		reaction.setAttributes(attributes);
		final NetworkOfAgentsSuspendedStateReaction given = new NetworkOfAgentsSuspendedStateReaction();
		given.setNetworkOfAgentsBlockId(block);
		given.setReactions(List.of(reaction));
		return given;
	}

	private static <T> T await(String what, Supplier<T> probe) throws InterruptedException {
		final long deadline = System.currentTimeMillis() + Duration.ofSeconds(120).toMillis();
		T value = probe.get();
		while (value == null && System.currentTimeMillis() < deadline) {
			Thread.sleep(300);
			value = probe.get();
		}
		assertNotNull(value, "timed out waiting for: " + what);
		return value;
	}

	private String lastAnswerOf(String conversation, String beginning) throws InterruptedException {
		return await("an answer that begins with " + beginning,
				() -> sessions.findById(conversation).map(x -> x.getInteractions()).stream().flatMap(List::stream)
						.map(x -> x.getResponse() != null ? String.valueOf(x.getResponse().getQueryResponse()) : "")
						.filter(x -> x.contains(beginning)).reduce((first, last) -> last).orElse(null));
	}

	@Test
	public void whereAServiceAskedAHumanInTheLoopAllowsTheCall() throws Exception {
		final GeboChatRequest request = asked(false);
		final String conversation = request.getUserChatContextCode();
		try {
			assertEquals(RequestContextType.NON_INTERACTIVE_SERVICE, request.getRequestContextType());
			final WaitingBlockView listed = waiting.waitingFor(DEFAULT_ALL_ROLES_USER).stream()
					.filter(x -> conversation.equals(x.getConversationCode())).findFirst().orElseThrow();
			assertTrue(listed.isHumanInTheLoopProcessTreatment());
			final HumanInTheLoopRequestView shown = requests
					.requestOf(listed.getBlockCode(), DEFAULT_ALL_ROLES_USER, false).orElseThrow();
			final AgentSuspendedWaitingConditionDto condition = shown.getState().getConditions().get(0);
			readsWhatIsCalled(condition);

			final HumanInTheLoopAnswerAck ack = requests.answer(listed.getBlockCode(),
					answer(listed.getBlockCode(), condition, "Allow", null), "answer-1", DEFAULT_ALL_ROLES_USER, false);
			assertEquals(HumanInTheLoopAnswerAck.Outcome.ANSWERED, ack.getOutcome(), ack.getReason());
			assertTrue(lastAnswerOf(conversation, "WRITTEN DOWN with").contains("M-77"));
			assertEquals(List.of("POST /api/movements " + ARGUMENTS), calls, "called once, with what was allowed");
		} finally {
			lifeCycle.removeChatSession(conversation);
		}
	}

	@Test
	public void inAChatTheUserIsAskedInTheConversationAndARefusedCallIsNotMade() throws Exception {
		final GeboChatRequest request = asked(true);
		final String conversation = request.getUserChatContextCode();
		try {
			assertEquals(RequestContextType.CHAT, request.getRequestContextType());
			assertTrue(waiting.waitingFor(DEFAULT_ALL_ROLES_USER).stream()
					.noneMatch(x -> conversation.equals(x.getConversationCode())), "it is not among the requests");
			final NetworkOfAgentsSuspendedState state = pipelines.pendingNetworkOfAgentsSuspension(conversation)
					.orElseThrow();
			final AgentSuspendedWaitingConditionDto condition = state.getConditions().get(0);
			assertFalse(condition.isHumanInTheLoopProcessTreatment());
			readsWhatIsCalled(condition);
			assertEquals(RequestContextType.CHAT,
					blocks.findById(state.getNetworkOfAgentsBlockId()).orElseThrow().getRequestContextType());

			final GeboChatRequest answered = environment.requestOf("Deny", null, conversation);
			answered.setNetworkOfAgentsSuspendedStateReaction(
					answer(state.getNetworkOfAgentsBlockId(), condition, "Deny", "Count them again"));
			pipelines.respawnAgenticChat(null, answered, new LinkedHashMap<String, Object>());
			assertTrue(lastAnswerOf(conversation, "NOT WRITTEN DOWN").contains("counted again"),
					"the agent is told why");
			assertEquals(List.of(), calls, "nothing reached the web service");
		} finally {
			lifeCycle.removeChatSession(conversation);
		}
	}

	/** The operation of the stock, set as an action request by its administrator. */
	private void theOperationIsAnActionRequest() throws Exception {
		final OpenApiServiceConfig service = services.findAll().get(0);
		service.getOperations().get(0).setConfirmation(ToolCallConfirmation.ACTION_REQUEST);
		assertFalse(controller.updateOpenApiServiceConfig(service).isHasErrorMessages());
	}

	/** A run that asks for the movement: it ends by itself, with the action requested and not performed. */
	private ActionRequestView requested(boolean attended, GeboChatRequest request) throws Exception {
		final var run = environment.run(GChatEnvironmentRunRequest.builder().sink(NO_NOTICES).network(network()).request(request)
				.toolCallingOfThisRun(GeboToolCalling.builder().caller("test:action-request").build()).origin("TEST")
				.attended(attended).build());
		assertFalse(run.isSuspended(), "the agents go on");
		assertEquals(List.of(), calls, "nothing reaches the web service before somebody decides");
		final List<ActionRequestView> filed = actionRequests.ofConversation(request.getUserChatContextCode(),
				DEFAULT_ALL_ROLES_USER, false);
		assertEquals(1, filed.size(), "requested once");
		assertEquals(ActionRequestStatus.WAITING, filed.get(0).getStatus());
		assertTrue(filed.get(0).isDecidable());
		assertTrue(lastAnswerOf(request.getUserChatContextCode(), "WRITTEN DOWN with")
				.contains(filed.get(0).getOperationId()), "the agents have its operation identifier");
		return filed.get(0);
	}

	private AgentSuspendedWaitingConditionDto inThePanel(ActionRequestView filed) {
		final WaitingBlockView listed = waiting.waitingFor(DEFAULT_ALL_ROLES_USER).stream()
				.filter(x -> filed.getOperationId().equals(x.getBlockCode())).findFirst().orElseThrow();
		assertEquals(ActionRequestsSource.SOURCE, listed.getSource());
		final AgentSuspendedWaitingConditionDto condition = requests
				.requestOf(filed.getOperationId(), DEFAULT_ALL_ROLES_USER, false).orElseThrow().getState()
				.getConditions().get(0);
		readsWhatIsCalled(condition);
		return condition;
	}

	private void decides(ActionRequestView filed, String option, String message) {
		final HumanInTheLoopAnswerAck ack = requests.answer(filed.getOperationId(),
				answer(filed.getOperationId(), inThePanel(filed), option, message), "answer-1", DEFAULT_ALL_ROLES_USER,
				false);
		assertEquals(HumanInTheLoopAnswerAck.Outcome.ANSWERED, ack.getOutcome(), ack.getReason());
		assertTrue(waiting.waitingFor(DEFAULT_ALL_ROLES_USER).stream()
				.noneMatch(x -> filed.getOperationId().equals(x.getBlockCode())), "it does not wait any more");
	}

	/** The next question of the same conversation, whose agents read what was decided. */
	private String laterAnswer(String conversation, ActionRequestView filed) throws Exception {
		operationToRead = filed.getOperationId();
		final var run = environment.run(GChatEnvironmentRunRequest.builder().sink(NO_NOTICES).network(network())
				.request(environment.requestOf(LATER_QUESTION, null, conversation))
				.toolCallingOfThisRun(GeboToolCalling.builder().caller("test:action-request").build()).origin("TEST")
				.attended(true).build());
		assertFalse(run.isSuspended());
		return lastAnswerOf(conversation, "DECIDED: ");
	}

	@Test
	public void anActionRequestDoesNotStopTheAgentsAndItsOutcomeIsReadByItsIdentifier() throws Exception {
		theOperationIsAnActionRequest();
		final GeboChatRequest request = environment.requestOf(USER_QUESTION, null, null);
		final ActionRequestView filed = requested(true, request);
		// the run gave the conversation its code
		final String conversation = request.getUserChatContextCode();
		try {
			decides(filed, "Allow", "Fine");
			final ActionRequestView performed = await("the action performed",
					() -> actionRequests.decidedOf(DEFAULT_ALL_ROLES_USER).stream()
							.filter(x -> x.getStatus() != ActionRequestStatus.PERFORMING).findFirst().orElse(null));
			assertEquals(ActionRequestStatus.PERFORMED, performed.getStatus(), performed.getResult());
			assertTrue(performed.getResult().contains("M-77"), performed.getResult());
			assertEquals(List.of("POST /api/movements " + ARGUMENTS), calls, "called once, with what was shown");

			final String later = laterAnswer(conversation, filed);
			assertTrue(later.contains("allowed by " + DEFAULT_ALL_ROLES_USER), later);
			assertTrue(later.contains("Their message: Fine"), later);
			assertTrue(later.contains("M-77"), later);
		} finally {
			lifeCycle.removeChatSession(conversation);
		}
	}

	@Test
	public void aRefusedActionRequestOfAServiceIsNotPerformedAndTheAgentsReadIt() throws Exception {
		theOperationIsAnActionRequest();
		final GeboChatRequest request = environment.requestOf(USER_QUESTION, null, null);
		final ActionRequestView filed = requested(false, request);
		// the run gave the conversation its code
		final String conversation = request.getUserChatContextCode();
		try {
			decides(filed, "Deny", "Count them again");
			final ActionRequestView refused = actionRequests.decidedOf(DEFAULT_ALL_ROLES_USER).get(0);
			assertEquals(ActionRequestStatus.REFUSED, refused.getStatus());

			final String later = laterAnswer(conversation, filed);
			assertTrue(later.contains("it was not performed"), later);
			assertTrue(later.contains("Count them again"), later);
			assertEquals(List.of(), calls, "nothing reached the web service");
		} finally {
			lifeCycle.removeChatSession(conversation);
		}
	}
}
