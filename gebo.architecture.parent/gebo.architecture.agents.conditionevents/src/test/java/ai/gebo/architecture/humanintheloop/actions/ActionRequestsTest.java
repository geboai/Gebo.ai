/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import ai.gebo.architecture.agents.actions.ActionRequestFiling;
import ai.gebo.architecture.agents.actions.ActionRequestState;
import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import ai.gebo.architecture.agents.actions.IActionRequestsRegistry.Filed;
import ai.gebo.architecture.agents.conditionevents.model.WaitingBlockView;
import ai.gebo.architecture.agents.conditionevents.services.impl.ConditionRespondersAuthorizationImpl;
import ai.gebo.architecture.agents.model.AgentInlineTools;
import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.model.ToolCallConfirmationOptions;
import ai.gebo.architecture.agents.services.IAgentConfigDao;
import ai.gebo.architecture.agents.services.IAgentsNetworkDao;
import ai.gebo.architecture.agents.services.IWaitingConditionTargetPolicy;
import ai.gebo.architecture.ai.files.GConversationFile;
import ai.gebo.architecture.ai.files.GLibraryFile;
import ai.gebo.architecture.ai.files.IGConversationFilesKeeper;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck.Outcome;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopRequestView;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.pipelines.service.impl.ClarificationConditionTransportTranslator;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.SystemMessagePublication;

/**
 * The life of an action request: filed once for a run, decided on by who may answer for
 * the conversation, performed as the owner with what was shown, told to who it matters,
 * and read again by its operation identifier.
 */
class ActionRequestsTest {
	private static final String OWNER = "arossi";
	private static final String COLLEAGUE = "bverdi";
	private static final String MANAGER = "cneri";
	private static final String CONVERSATION = "conversation-1";
	private static final String OTHER_CONVERSATION = "conversation-2";
	private static final String INPUT = "{\"customer\":\"C-1\"}";

	/** The requests, in memory; each read gives a copy of nothing, as they are saved at once. */
	private static class Store implements IActionRequestsStore {
		final Map<String, GActionRequest> kept = new LinkedHashMap<String, GActionRequest>();

		@Override
		public boolean insert(GActionRequest request) {
			return kept.putIfAbsent(request.getCode(), request) == null;
		}

		@Override
		public GActionRequest save(GActionRequest request) {
			kept.put(request.getCode(), request);
			return request;
		}

		@Override
		public Optional<GActionRequest> find(String code) {
			return Optional.ofNullable(kept.get(code));
		}

		@Override
		public List<GActionRequest> findAll(Collection<String> codes) {
			return kept.values().stream().filter(x -> codes.contains(x.getCode())).toList();
		}

		@Override
		public List<GActionRequest> ofRun(String conversationCode, String runCode, String toolName) {
			return ofConversation(conversationCode).stream()
					.filter(x -> runCode.equals(x.getRunCode()) && toolName.equals(x.getToolName())).toList();
		}

		@Override
		public List<GActionRequest> ofConversation(String conversationCode) {
			return new ArrayList<GActionRequest>(kept.values()).reversed().stream()
					.filter(x -> conversationCode.equals(x.getConversationCode())).toList();
		}

		@Override
		public List<GActionRequest> waiting() {
			return kept.values().stream().filter(x -> x.getStatus() == ActionRequestStatus.WAITING).toList();
		}

		@Override
		public List<GActionRequest> decided(String username, int limit) {
			return kept.values().stream().filter(x -> x.getStatus() != ActionRequestStatus.WAITING
					&& (username == null || username.equals(x.getOwner()) || username.equals(x.getDecidedBy())))
					.sorted(Comparator.comparing(GActionRequest::getDecidedAt).reversed()).limit(limit).toList();
		}

		@Override
		public boolean withdraw(String code) {
			return find(code).filter(x -> x.getStatus() == ActionRequestStatus.WAITING).map(x -> kept.remove(code))
					.isPresent();
		}

		@Override
		public Optional<GActionRequest> decide(String code, ActionRequestStatus status, String decidedBy,
				Date decidedAt, String message, String decisionId) {
			final GActionRequest request = kept.get(code);
			if (request == null || request.getStatus() != ActionRequestStatus.WAITING) {
				return Optional.empty();
			}
			request.setStatus(status);
			request.setDecidedBy(decidedBy);
			request.setDecidedAt(decidedAt);
			request.setMessage(message);
			request.setDecisionId(decisionId);
			return Optional.of(request);
		}
	}

	/** An operation of a web service. */
	private class Operation implements IGConfirmableToolCallback, IGExternalToolCallback {
		String address = "https://erp.example.com";
		String answer = "order 17";
		String calledWith = null;
		String calledAs = null;
		Object calledIn = null;
		GLibraryFile returns = null;
		String refusedFor = null;
		String refusedAs = null;

		@Override
		public ToolDefinition getToolDefinition() {
			return ToolDefinition.builder().name("createOrder").description("Creates an order.").inputSchema("{}")
					.build();
		}

		@Override
		public String call(String toolInput) {
			return NOT_CONFIRMED;
		}

		@Override
		public ToolCallConfirmation getConfirmation() {
			return ToolCallConfirmation.ACTION_REQUEST;
		}

		@Override
		public List<ToolCallAttribute> attributesOf(String toolInput) {
			return List.of(ToolCallAttribute.of(ToolCallAttribute.Kind.SERVICE, "Service", "ERP"),
					ToolCallAttribute.of(ToolCallAttribute.Kind.ENDPOINT, "Endpoint", address),
					ToolCallAttribute.of(ToolCallAttribute.Kind.OPERATION, "Operation", "POST /orders"),
					ToolCallAttribute.of(ToolCallAttribute.Kind.PARAMETER, "customer",
							toolInput.contains("C-1") ? "C-1" : "C-2"));
		}

		@Override
		public String callConfirmed(String toolInput, ToolContext toolContext) {
			calledWith = toolInput;
			calledAs = SecurityContextHolder.getContext().getAuthentication().getName();
			calledIn = toolContext.getContext().get(ToolCallbackDeclarationUtil.CHAT_SESSION_CONTEXT_KEY);
			IGConversationFilesKeeper.report(toolContext, returns);
			return answer;
		}

		@Override
		public void refused(String toolInput, ToolContext toolContext, String reason) {
			refusedFor = reason;
			refusedAs = SecurityContextHolder.getContext().getAuthentication().getName();
		}
	}

	private final Store store = new Store();
	private final Operation operation = new Operation();
	private List<ToolCallback> tools = List.of(operation);
	private ConditionTarget target = null;
	private Instant now = Instant.parse("2026-12-11T10:00:00Z");
	private final List<Runnable> performing = new ArrayList<Runnable>();
	private final GUserChatSessionRepository sessions = mock(GUserChatSessionRepository.class);
	private final IAgentsNetworkDao networks = mock(IAgentsNetworkDao.class);
	private final IAgentConfigDao agentConfigs = mock(IAgentConfigDao.class);
	private final Set<String> sharedWith = new HashSet<String>();
	private final IGSystemMessagesService messages = mock(IGSystemMessagesService.class);
	private final List<SystemMessagePublication> told = new ArrayList<SystemMessagePublication>();
	private ActionRequestsNotifier notifier;
	private final List<String> takenBack = new ArrayList<String>();
	private ActionRequestsServiceImpl service;
	private ActionRequestsSource source;

	@SuppressWarnings("unchecked")
	private static <T> ObjectProvider<T> provider(T value) {
		final ObjectProvider<T> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(value);
		return provider;
	}

	@BeforeEach
	void aPlatform() {
		for (String code : List.of(CONVERSATION, OTHER_CONVERSATION)) {
			final GUserChatSession session = new GUserChatSession();
			session.setCode(code);
			session.setUsername(OWNER);
			session.setDescription("Orders of December");
			when(sessions.findById(code)).thenReturn(Optional.of(session));
			when(sessions.existsById(code)).thenReturn(true);
		}
		final IGSecurityDirectory directory = mock(IGSecurityDirectory.class);
		when(directory.findGroupsOfUser(anyString())).thenReturn(List.of());
		final IGAclSupport acl = mock(IGAclSupport.class,
				invocation -> "isGranted".equals(invocation.getMethod().getName())
						? (Object) sharedWith.contains(invocation.getArgument(0))
						: null);
		final IGToolCallbackSourceRepositoryPattern repository = mock(IGToolCallbackSourceRepositoryPattern.class);
		when(repository.getTools()).thenAnswer(invocation -> tools);
		final UserDetailsService accounts = username -> {
			if (!OWNER.equals(username)) {
				throw new UsernameNotFoundException(username);
			}
			return User.withUsername(OWNER).password("-").roles("USER").build();
		};
		when(messages.publish(any())).thenAnswer(invocation -> {
			told.add(invocation.getArgument(0));
			return null;
		});
		org.mockito.Mockito.doAnswer(invocation -> takenBack.add(invocation.getArgument(1))).when(messages)
				.retract(anyString(), anyString());
		final IWaitingConditionTargetPolicy policy = conversation -> target;
		final ConditionRespondersAuthorizationImpl responders = new ConditionRespondersAuthorizationImpl(
				provider(directory), provider(acl));
		final Clock clock = new Clock() {
			@Override
			public ZoneId getZone() {
				return ZoneId.of("UTC");
			}

			@Override
			public Clock withZone(ZoneId zone) {
				return this;
			}

			@Override
			public Instant instant() {
				return now;
			}
		};
		service = new ActionRequestsServiceImpl(store,
				new ActionRequestPerformer(provider(repository), provider(accounts), sessions, provider(networks),
						provider(agentConfigs)),
				notifier = new ActionRequestsNotifier(messages), sessions, responders, provider(policy), performing::add, clock);
		source = new ActionRequestsSource(service);
	}

	private ActionRequestFiling filing(String conversation, String run, String input) {
		return ActionRequestFiling.ofAgent(conversation, run, "the-network", "the-buyer", "createOrder", input,
				operation.attributesOf(input));
	}

	private String filed() {
		return service.file(filing(CONVERSATION, "run-1", INPUT)).request().operationId();
	}

	private ActionRequestState read(String operationId) {
		return service.read(CONVERSATION, List.of(operationId)).get(0);
	}

	private void thePlatformPerforms() {
		final List<Runnable> now = List.copyOf(performing);
		performing.clear();
		now.forEach(Runnable::run);
	}

	private static NetworkOfAgentsSuspendedStateReaction answer(String option, String message) {
		final AgentSuspendedWaitingConditionReactionDto given = new AgentSuspendedWaitingConditionReactionDto();
		given.setConditionType(ClarificationConditionTransportTranslator.ID);
		given.setAttributes(new LinkedHashMap<String, Object>());
		given.getAttributes().put(ClarificationConditionTransportTranslator.CHOSEN_OPTION, option);
		if (message != null) {
			given.getAttributes().put(ClarificationConditionTransportTranslator.CUSTOM_EXPLANATION, message);
		}
		final NetworkOfAgentsSuspendedStateReaction reaction = new NetworkOfAgentsSuspendedStateReaction();
		reaction.setReactions(new ArrayList<AgentSuspendedWaitingConditionReactionDto>(List.of(given)));
		return reaction;
	}

	private HumanInTheLoopAnswerAck answered(String operationId, String option, String username) {
		return source.answer(operationId, answer(option, null), "decision-" + username, username, false).orElseThrow();
	}

	@Test
	void oneIsFiledWithItsOwnIdentifierAndWhoDecidesIsTold() {
		final String id = filed();
		final String another = service.file(filing(CONVERSATION, "run-1", "{\"customer\":\"C-2\"}")).request()
				.operationId();

		assertTrue(id.matches("OP-[2-9A-HJ-NP-Z]{10}"), id);
		assertNotEquals(id, another);
		final GActionRequest kept = store.kept.get(id);
		assertEquals(OWNER, kept.getOwner());
		assertEquals("the-buyer", kept.getAgentName());
		assertEquals(ActionRequestStatus.WAITING, kept.getStatus());
		assertEquals("POST /orders of ERP", read(id).action());
		assertEquals(List.of(OWNER), told.get(0).recipients());
		assertTrue(told.get(0).detail().contains(id), told.get(0).detail());
		assertNull(operation.calledWith, "nothing is called before somebody decides");
	}

	@Test
	void theSameCallOfTheSameRunIsTheSameRequestUnlessItFailed() {
		final String id = filed();
		final Filed again = service.file(ActionRequestFiling.ofAgent(CONVERSATION, "run-1", "the-network", "the-buyer",
				"createOrder", "{ \"customer\" : \"C-1\" }", operation.attributesOf(INPUT)));
		assertTrue(again.alreadyFiled());
		assertEquals(id, again.request().operationId());
		assertFalse(service.file(filing(CONVERSATION, "run-2", INPUT)).alreadyFiled(), "another run asks for itself");

		operation.answer = IGExternalToolCallback.FAILURE + "503";
		answered(id, ToolCallConfirmationOptions.ALLOW, OWNER);
		thePlatformPerforms();
		assertFalse(service.file(filing(CONVERSATION, "run-1", INPUT)).alreadyFiled(), "it did not succeed");
	}

	@Test
	void oneAllowedIsPerformedAsTheOwnerWithWhatWasShownAndTheOwnerIsTold() {
		target = ConditionTarget.of(List.of(MANAGER), List.of(), List.of());
		final String id = filed();
		assertEquals(List.of(MANAGER), told.get(0).recipients());

		final HumanInTheLoopAnswerAck ack = source
				.answer(id, answer(ToolCallConfirmationOptions.ALLOW, " Fine "), "decision-1", MANAGER, false)
				.orElseThrow();

		assertEquals(Outcome.ANSWERED, ack.getOutcome());
		assertEquals(ActionRequestStatus.PERFORMING, read(id).status());
		thePlatformPerforms();
		assertEquals(INPUT, operation.calledWith);
		assertEquals(OWNER, operation.calledAs, "with the rights of who the agents worked for");
		assertEquals(CONVERSATION, operation.calledIn);
		final ActionRequestState state = read(id);
		assertEquals(ActionRequestStatus.PERFORMED, state.status());
		assertEquals(MANAGER, state.decidedBy());
		assertEquals("Fine", state.message());
		assertEquals("order 17", state.result());
		assertEquals(List.of("requested:" + id), takenBack);
		assertEquals(List.of(OWNER), told.get(1).recipients());
		assertTrue(told.get(1).detail().contains("order 17"), told.get(1).detail());
	}

	/** The network of the requests, its buyer agent declared with the given tools in code. */
	private void theBuyerIsDeclaredWith(AgentInlineTools inlineTools) {
		final AgentNetworkParticipant buyer = new AgentNetworkParticipant();
		buyer.setAgentConfigCode("the-buyer");
		final GAgentsNetwork network = new GAgentsNetwork();
		network.setCode("the-network");
		network.setAgents(List.of(buyer));
		final GAgentConfig config = new GAgentConfig();
		config.setCode("the-buyer");
		config.setInlineTools(inlineTools);
		when(networks.findByCode("the-network")).thenReturn(network);
		when(agentConfigs.findByCode("the-buyer")).thenReturn(config);
	}

	@Test
	void oneAskedOfAToolDeclaredInCodeIsPerformedThoughNoCatalogueHasTheTool() {
		tools = List.of();
		theBuyerIsDeclaredWith(AgentInlineTools.of(operation));
		final String id = filed();

		assertEquals(Outcome.ANSWERED, answered(id, ToolCallConfirmationOptions.ALLOW, OWNER).getOutcome());
		thePlatformPerforms();

		assertEquals(INPUT, operation.calledWith);
		assertEquals(OWNER, operation.calledAs);
		assertEquals(ActionRequestStatus.PERFORMED, read(id).status());
		assertEquals("order 17", read(id).result());
	}

	@Test
	void aToolDeclaredInCodeForAnotherAgentIsNotTheOneOfTheRequest() {
		tools = List.of();
		theBuyerIsDeclaredWith(null);
		final String id = filed();

		assertEquals(Outcome.ANSWERED, answered(id, ToolCallConfirmationOptions.ALLOW, OWNER).getOutcome());
		thePlatformPerforms();

		assertNull(operation.calledWith);
		assertEquals(ActionRequestStatus.FAILED, read(id).status());
	}

	@Test
	void oneRefusedCallsNothingAndItsReasonIsRead() {
		final String id = filed();
		source.answer(id, answer(ToolCallConfirmationOptions.DENY, "Not this month"), "decision-1", OWNER, false);

		assertTrue(performing.isEmpty());
		assertNull(operation.calledWith);
		// the tool writes the refusal in the security log, as whose the call was
		assertEquals(IGExternalToolCallback.REFUSED_BY_A_PERSON, operation.refusedFor);
		assertEquals(OWNER, operation.refusedAs);
		assertEquals(ActionRequestStatus.REFUSED, read(id).status());
		assertEquals("Not this month", read(id).message());
		assertTrue(told.get(1).detail().contains("Not this month"), told.get(1).detail());
	}

	@Test
	void whoMayNotAnswerForTheConversationDecidesNothing() {
		final String id = filed();
		assertTrue(source.waitingFor(COLLEAGUE).isEmpty());
		assertTrue(source.requestOf(id, COLLEAGUE, false).isEmpty());
		assertEquals(Outcome.REFUSED, answered(id, ToolCallConfirmationOptions.ALLOW, COLLEAGUE).getOutcome());
		assertEquals(ActionRequestStatus.WAITING, read(id).status());

		sharedWith.add(COLLEAGUE);
		assertEquals(1, source.waitingFor(COLLEAGUE).size());
		assertEquals(Outcome.ANSWERED, answered(id, ToolCallConfirmationOptions.ALLOW, COLLEAGUE).getOutcome());
	}

	@Test
	void theOwnerFollowsTheOneAnotherPersonDecidesOn() {
		target = ConditionTarget.of(List.of(MANAGER), List.of(), List.of());
		final String id = filed();
		final WaitingBlockView followed = source.waitingFor(OWNER).get(0);
		assertEquals(List.of(MANAGER), followed.getConditions().get(0).getTarget().getUsers());
		assertTrue(source.requestOf(id, OWNER, false).isEmpty(), "followed, not decided");
		assertEquals(Outcome.REFUSED, answered(id, ToolCallConfirmationOptions.ALLOW, OWNER).getOutcome());
		assertTrue(source.requestOf(id, "admin", true).isPresent(), "an administrator decides on any");
	}

	@Test
	void oneDecisionWinsAndTheSameSentAgainIsTheSame() {
		sharedWith.add(COLLEAGUE);
		final String id = filed();
		assertEquals(Outcome.ANSWERED, answered(id, ToolCallConfirmationOptions.ALLOW, OWNER).getOutcome());
		assertEquals(Outcome.ANSWERED, answered(id, ToolCallConfirmationOptions.ALLOW, OWNER).getOutcome());
		assertEquals(Outcome.NOT_FOUND, answered(id, ToolCallConfirmationOptions.DENY, COLLEAGUE).getOutcome());
		assertEquals(1, performing.size(), "performed once");
		assertEquals(OWNER, read(id).decidedBy());
	}

	@Test
	void anAnswerThatIsNoDecisionDecidesNothing() {
		final String id = filed();
		assertEquals(Outcome.REFUSED, answered(id, null, OWNER).getOutcome());
		assertEquals(Outcome.REFUSED, answered(id, "Maybe", OWNER).getOutcome());
		assertEquals(Outcome.REFUSED, source.answer(id, null, "d", OWNER, false).orElseThrow().getOutcome());
		assertEquals(ActionRequestStatus.WAITING, read(id).status());
		assertTrue(source.answer("another", answer(ToolCallConfirmationOptions.ALLOW, null), "d", OWNER, false)
				.isEmpty(), "not one of these requests");
	}

	@Test
	void thePanelShowsTheTableOfTheCallAndOffersOnlyAnswers() {
		final String id = filed();
		final WaitingBlockView block = source.waitingFor(OWNER).get(0);
		assertEquals(id, block.getBlockCode());
		assertEquals(ActionRequestsSource.SOURCE, block.getSource());
		assertTrue(block.isOnlyAnswered());
		assertTrue(block.isConversationAccessible());
		assertEquals("POST /orders of ERP", block.getTitle());

		final HumanInTheLoopRequestView request = source.requestOf(id, OWNER, false).orElseThrow();
		assertEquals("Orders of December", request.getConversationDescription());
		final AgentSuspendedWaitingConditionDto question = request.getState().getConditions().get(0);
		assertEquals(id, question.getConditionId());
		assertEquals(Boolean.TRUE, question.getAttributes().get(ActionRequestsSource.IS_ACTION_REQUEST));
		final Object rows = question.getAttributes().get("toolCallAttributes");
		assertTrue(rows instanceof List && ((List<?>) rows).size() == 4, String.valueOf(rows));
	}

	@Test
	void nothingIsCalledWhenWhatWouldBeCalledIsNotWhatWasShown() {
		final String moved = filed();
		answered(moved, ToolCallConfirmationOptions.ALLOW, OWNER);
		operation.address = "https://elsewhere.example.com";
		thePlatformPerforms();
		assertNull(operation.calledWith);
		assertEquals(ActionRequestStatus.FAILED, read(moved).status());
		assertTrue(read(moved).result().contains("has changed"), read(moved).result());

		final String gone = service.file(filing(CONVERSATION, "run-1", INPUT)).request().operationId();
		answered(gone, ToolCallConfirmationOptions.ALLOW, OWNER);
		tools = List.of();
		thePlatformPerforms();
		assertEquals(ActionRequestStatus.FAILED, read(gone).status());
		assertTrue(read(gone).result().contains("not there any more"), read(gone).result());
	}

	@Test
	void theOnesAnInstanceThatWentDownWasPerformingAreToldAsNotKnown() {
		final String id = filed();
		answered(id, ToolCallConfirmationOptions.ALLOW, OWNER);
		performing.clear();
		assertEquals(ActionRequestStatus.PERFORMING, read(id).status());
		now = now.plusMillis(ActionRequestsServiceImpl.INTERRUPTED_AFTER_MILLIS + 1);
		assertEquals(ActionRequestStatus.FAILED, read(id).status());
		assertEquals(ActionRequestsServiceImpl.INTERRUPTED, read(id).result());
	}

	@Test
	void theDecidedOnesAreReadByWhoTheAgentsWorkedForAndWhoDecided() {
		target = ConditionTarget.of(List.of(MANAGER), List.of(), List.of());
		final String id = filed();
		assertTrue(service.decidedOf(OWNER).isEmpty());
		answered(id, ToolCallConfirmationOptions.ALLOW, MANAGER);
		thePlatformPerforms();

		for (String reader : List.of(OWNER, MANAGER)) {
			final ActionRequestView view = service.decidedOf(reader).get(0);
			assertEquals(id, view.getOperationId());
			assertEquals("order 17", view.getResult());
			assertEquals(OWNER.equals(reader), view.isConversationAccessible());
			assertFalse(view.isDecidable());
		}
		assertTrue(service.decidedOf(COLLEAGUE).isEmpty());
		assertEquals(1, service.allDecided().size());
		assertEquals(1, service.ofConversation(CONVERSATION, OWNER, false).size());
		assertTrue(service.ofConversation(CONVERSATION, COLLEAGUE, false).isEmpty());
	}

	@Test
	void theAgentsReadTheOnesOfTheirConversationAndOfItsOwner() {
		final String id = filed();
		assertEquals(1, service.ofConversation(CONVERSATION).size());
		assertTrue(service.ofConversation(OTHER_CONVERSATION).isEmpty());
		assertEquals(id, service.read(OTHER_CONVERSATION, List.of(" " + id.toLowerCase() + " ")).get(0).operationId(),
				"another conversation of the same owner");

		final GUserChatSession ofAnother = new GUserChatSession();
		ofAnother.setCode("conversation-3");
		ofAnother.setUsername(COLLEAGUE);
		when(sessions.findById("conversation-3")).thenReturn(Optional.of(ofAnother));
		assertTrue(service.read("conversation-3", List.of(id)).isEmpty());
	}

	@Test
	void oneOutlivesItsConversation() {
		final String id = filed();
		when(sessions.findById(CONVERSATION)).thenReturn(Optional.empty());
		when(sessions.existsById(CONVERSATION)).thenReturn(false);

		assertEquals(Outcome.REFUSED, answered(id, ToolCallConfirmationOptions.ALLOW, COLLEAGUE).getOutcome());
		assertEquals(Outcome.ANSWERED, answered(id, ToolCallConfirmationOptions.ALLOW, OWNER).getOutcome());
		thePlatformPerforms();
		assertEquals(ActionRequestStatus.PERFORMED, store.kept.get(id).getStatus());
		assertNull(operation.calledIn);
		assertFalse(service.canFile(CONVERSATION));
		assertFalse(service.canFile(null));
		assertThrows(IllegalStateException.class, () -> service.file(filing(CONVERSATION, "run-9", INPUT)));
	}

	private String filedByAJob(boolean awaited) {
		return service.file(ActionRequestFiling.askedBy("the job \"Nightly orders\"", awaited,
				ConditionTarget.of(List.of(MANAGER), List.of(), List.of()), CONVERSATION, "job-1", "createOrder", INPUT,
				operation.attributesOf(INPUT))).request().operationId();
	}

	@Test
	void whatIsNoAgentAsksForOneToo() {
		target = ConditionTarget.of(List.of(COLLEAGUE), List.of(), List.of());
		final String id = filedByAJob(false);

		assertEquals(List.of(MANAGER), told.get(0).recipients(), "who the filing names, before who the conversation does");
		assertTrue(told.get(0).detail().startsWith("The job \"Nightly orders\" asked for an action: POST /orders of ERP"),
				told.get(0).detail());
		assertTrue(source.waitingFor(COLLEAGUE).isEmpty());
		final WaitingBlockView block = source.waitingFor(MANAGER).get(0);
		assertFalse(block.isMandatory());
		assertTrue(block.getConditions().get(0).getStatement().startsWith("Action requested by the job"),
				block.getConditions().get(0).getStatement());
		answered(id, ToolCallConfirmationOptions.ALLOW, MANAGER);
		thePlatformPerforms();
		assertEquals(OWNER, operation.calledAs, "as the owner of the conversation, whoever asks");
		assertEquals(List.of(OWNER), told.get(1).recipients());
		assertEquals("the job \"Nightly orders\"", service.allDecided().get(0).getAskedBy());
	}

	@Test
	void oneAProcessAsksForIsInTheNotificationsOfWhoDecidesAndNotAmongTheAIs() {
		final ai.gebo.notifications.services.IGNotificationsService notifications = mock(
				ai.gebo.notifications.services.IGNotificationsService.class);
		notifier.setNotifications(notifications);
		final String id = filedByAJob(false);

		final org.mockito.ArgumentCaptor<ai.gebo.notifications.services.GNotificationPublication> published = org.mockito.ArgumentCaptor
				.forClass(ai.gebo.notifications.services.GNotificationPublication.class);
		org.mockito.Mockito.verify(notifications).notify(org.mockito.ArgumentMatchers.eq(List.of(MANAGER)),
				published.capture());
		assertEquals(ActionRequestsNotifier.TYPE_REQUESTED, published.getValue().getNotificationTypeId());
		assertEquals("/ui/notifications", published.getValue().getLink());
		assertEquals(id, published.getValue().getData().get("operation"));
		assertTrue(published.getValue().getDetail().contains("in your notifications"), published.getValue().getDetail());
		assertTrue(told.isEmpty(), "no system message for it");
		assertTrue(source.waitingFor(MANAGER).get(0).isProcessRequest());

		answered(id, ToolCallConfirmationOptions.ALLOW, MANAGER);
		thePlatformPerforms();
		org.mockito.Mockito.verify(notifications).retract(ActionRequestsNotifier.SOURCE, "requested:" + id);
		org.mockito.Mockito.verify(notifications, org.mockito.Mockito.times(2)).notify(org.mockito.ArgumentMatchers.anyList(),
				published.capture());
		assertEquals(ActionRequestsNotifier.TYPE_OUTCOME, published.getValue().getNotificationTypeId());
		assertTrue(told.isEmpty());
		// one an agent asks for is the AI's, told as before
		final String ofTheAgents = filed();
		assertFalse(source.waitingFor(OWNER).stream().filter(x -> x.getBlockCode().equals(ofTheAgents)).findFirst()
				.orElseThrow().isProcessRequest());
		assertEquals(1, told.size());
	}

	@Test
	void oneThatIsWaitedForSaysSoAndItsOutcomeIsReadByWhatWaits() {
		final String id = filedByAJob(true);
		final WaitingBlockView block = source.waitingFor(MANAGER).get(0);
		assertTrue(block.isMandatory());
		assertTrue(block.isOnlyAnswered());
		assertTrue(block.getConditions().get(0).getStatement().contains("which waits for it"));
		assertEquals(true, source.requestOf(id, MANAGER, false).orElseThrow().getState().getConditions().get(0)
				.getAttributes().get(ActionRequestsSource.IS_AWAITED));

		answered(id, ToolCallConfirmationOptions.ALLOW, MANAGER);
		assertEquals(ActionRequestStatus.PERFORMING, read(id).status());
		thePlatformPerforms();
		assertEquals(ActionRequestStatus.PERFORMED, read(id).status());
		assertEquals("order 17", read(id).result());
		assertEquals(1, told.size(), "what waits tells the outcome itself: no message says it again");
		assertEquals(1, takenBack.size(), "nobody is asked any more");
	}

	@Test
	void oneThatWaitedLongEnoughIsWaitedFromOthersBesideWhoItNamedOrInTheirPlace() {
		final String id = filedByAJob(true);
		final ConditionTarget colleague = ConditionTarget.of(List.of(COLLEAGUE), List.of(), List.of());
		assertTrue(source.waitingFor(COLLEAGUE).isEmpty());

		assertFalse(service.waitFrom(OTHER_CONVERSATION, id, colleague, true), "of another conversation");
		assertFalse(service.waitFrom(CONVERSATION, id, ConditionTarget.of(List.of(), List.of(), List.of()), true),
				"nobody given");
		assertTrue(service.waitFrom(CONVERSATION, id, colleague, true));
		assertEquals(1, source.waitingFor(COLLEAGUE).size(), "beside who it named");
		assertEquals(1, source.waitingFor(MANAGER).size());
		assertEquals(1, takenBack.size(), "who was told is told again, with who decides now");

		assertTrue(service.waitFrom(CONVERSATION, id, colleague, false));
		assertTrue(source.waitingFor(MANAGER).isEmpty(), "in their place: who it named decides no more");
		assertEquals(Outcome.REFUSED, answered(id, ToolCallConfirmationOptions.ALLOW, MANAGER).getOutcome());
		assertEquals(Outcome.ANSWERED, answered(id, ToolCallConfirmationOptions.ALLOW, COLLEAGUE).getOutcome());

		assertFalse(service.waitFrom(CONVERSATION, id, colleague, true), "decided on: it waits from nobody");
	}

	@Test
	void oneNobodyDecidedOnIsTakenBack() {
		final String id = filedByAJob(true);
		assertFalse(service.withdraw(OTHER_CONVERSATION, id), "of another conversation");
		assertTrue(service.withdraw(CONVERSATION, id));
		assertTrue(source.waitingFor(MANAGER).isEmpty());
		assertEquals(1, takenBack.size());
		assertEquals(Outcome.NOT_FOUND,
				source.answer(id, answer(ToolCallConfirmationOptions.ALLOW, null), "d", MANAGER, false)
						.map(HumanInTheLoopAnswerAck::getOutcome).orElse(Outcome.NOT_FOUND));

		final String decided = filedByAJob(true);
		answered(decided, ToolCallConfirmationOptions.DENY, MANAGER);
		assertFalse(service.withdraw(CONVERSATION, decided), "what was decided stays");
		assertEquals(ActionRequestStatus.REFUSED, read(decided).status());
	}

	@Test
	void theFilesTheCalledSystemReturnsAreToldWithTheOutcome() {
		operation.returns = new GLibraryFile("generated", "label.pdf", 12, null, "1", "application/pdf");
		final String id = filed();
		answered(id, ToolCallConfirmationOptions.ALLOW, OWNER);
		thePlatformPerforms();
		assertEquals(List.of("label.pdf"), read(id).files().stream().map(GConversationFile::getPath).toList());
	}
}
