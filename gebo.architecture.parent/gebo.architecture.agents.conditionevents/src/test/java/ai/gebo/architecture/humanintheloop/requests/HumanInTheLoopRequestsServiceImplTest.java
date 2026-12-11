/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.humanintheloop.requests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.security.services.IGAclSupport;
import ai.gebo.architecture.agents.conditionevents.model.ConditionEvent;
import ai.gebo.architecture.agents.conditionevents.model.ConditionEventAck;
import ai.gebo.architecture.agents.conditionevents.model.ConditionEventCaller;
import ai.gebo.architecture.agents.conditionevents.model.ConditionResponder;
import ai.gebo.architecture.agents.conditionevents.services.IConditionEventsService;
import ai.gebo.architecture.agents.conditionevents.services.impl.ConditionRespondersAuthorizationImpl;
import ai.gebo.architecture.agents.model.ConditionSource;
import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.SuspendedAgentState;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.WaitingCondition;
import ai.gebo.architecture.agents.repository.GNetworkOfAgentsSuspensionRepository;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck.Outcome;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.pipelines.service.impl.GAbstractConditionTransportTranslator;
import ai.gebo.llms.chat.pipelines.service.impl.NetworkOfAgentsSuspensionTransport;
import ai.gebo.security.services.IGSecurityDirectory;

class HumanInTheLoopRequestsServiceImplTest {
	private static final String OWNER = "arossi";
	private static final String COLLEAGUE = "bverdi";
	private static final String MANAGER = "cneri";
	private static final String BLOCK = "block-1";
	private static final String CONVERSATION = "conversation-1";
	private static final String APPROVAL = "approval";
	private static final String BUDGET = "budget";
	private static final String CLARIFICATION = "clarification";
	/** The type a tool pins on its request, which another translator than the clarifications' reads. */
	private static final String REQUEST_TYPE = "a-request";

	private final GNetworkOfAgentsSuspensionRepository blocks = mock(GNetworkOfAgentsSuspensionRepository.class);
	private final GUserChatSessionRepository sessions = mock(GUserChatSessionRepository.class);
	private final NetworkOfAgentsSuspensionTransport transport = mock(NetworkOfAgentsSuspensionTransport.class);
	private final IConditionEventsService events = mock(IConditionEventsService.class);
	private final IGSecurityDirectory directory = mock(IGSecurityDirectory.class);
	/** The usernames the ACL of the conversation grants READ and WRITE. */
	private final Set<String> sharedWith = new HashSet<>();
	private final IGAclSupport acl = mock(IGAclSupport.class,
			invocation -> "isGranted".equals(invocation.getMethod().getName())
					? (Object) sharedWith.contains(invocation.getArgument(0))
					: null);
	@SuppressWarnings("unchecked")
	private final ObjectProvider<IGAclSupport> aclProvider = mock(ObjectProvider.class);
	@SuppressWarnings("unchecked")
	private final ObjectProvider<IGSecurityDirectory> provider = mock(ObjectProvider.class);
	private final HumanInTheLoopRequestsServiceImpl service = new HumanInTheLoopRequestsServiceImpl(blocks, sessions,
			transport, events, new ConditionRespondersAuthorizationImpl(provider, aclProvider));
	/** The conditions some source already answered, as the transport marks them. */
	private final Set<String> solved = new HashSet<String>();
	/** The types the transport shows the conditions with, when not the kept one. */
	private final Map<String, String> shownTypes = new HashMap<String, String>();
	private GNetworkOfAgentsSuspension block;
	private GUserChatSession session;

	@BeforeEach
	void aRunWaiting() {
		block = blockOf(condition(APPROVAL, "Approve the refund?", true, true),
				condition(BUDGET, "Which budget line?", false, true),
				condition(CLARIFICATION, "Which year do you mean?", true, false));
		when(blocks.findById(BLOCK)).thenAnswer(invocation -> Optional.of(block));
		session = new GUserChatSession();
		session.setCode(CONVERSATION);
		session.setUsername(OWNER);
		session.setDescription("Refunds of October");
		when(sessions.findById(CONVERSATION)).thenAnswer(invocation -> Optional.of(session));
		when(provider.getIfAvailable()).thenReturn(directory);
		when(aclProvider.getIfAvailable()).thenReturn(acl);
		when(directory.findGroupsOfUser(anyString())).thenReturn(List.of());
		when(transport.stateOf(any(GNetworkOfAgentsSuspension.class))).thenAnswer(invocation -> stateOf(invocation.getArgument(0)));
		when(events.deliver(any(), any())).thenAnswer(invocation -> accepted(invocation.getArgument(0)));
		when(events.deliverHeld(any(), any())).thenAnswer(invocation -> accepted(invocation.getArgument(0)));
	}

	@Test
	void theOwnerGetsTheRequestsHandledAsAProcessOnly() {
		final HumanInTheLoopRequestView view = service.requestOf(BLOCK, OWNER, false).orElseThrow();

		assertEquals(BLOCK, view.getBlockCode());
		assertEquals(CONVERSATION, view.getConversationCode());
		assertTrue(view.isConversationAccessible());
		assertEquals("Refunds of October", view.getConversationDescription());
		assertEquals(List.of(APPROVAL, BUDGET), conditionsOf(view), "a clarification is answered in the conversation alone");
		assertTrue(view.getAlsoWaitingFor().isEmpty(), "no request waited from others");
		assertEquals(1, view.getOtherConditionsWaiting(), "the clarification, counted, never said");
	}

	@Test
	void aClarificationAnsweredIsNoLongerCounted() {
		solved.add(CLARIFICATION);

		final HumanInTheLoopRequestView view = service.requestOf(BLOCK, OWNER, false).orElseThrow();
		assertTrue(view.getAlsoWaitingFor().isEmpty());
		assertEquals(0, view.getOtherConditionsWaiting());
	}

	@Test
	void theExpiryIsTheRequestsNeverAClarificationsOne() {
		final Date soon = new Date(System.currentTimeMillis() + 60_000L);
		final Date later = new Date(System.currentTimeMillis() + 3_600_000L);
		block.conditions().get(2).setExpiresAt(soon);
		block.conditions().get(1).setExpiresAt(later);

		assertEquals(later, service.requestOf(BLOCK, OWNER, false).orElseThrow().getEarliestExpiryAt());
	}

	@Test
	void nobodyWithoutAccessToTheConversationGetsTheRequests() {
		assertTrue(service.requestOf(BLOCK, "somebody-else", false).isEmpty());
		assertTrue(service.requestOf(BLOCK, null, false).isEmpty());
	}

	@Test
	void aRunNoLongerWaitingOrWaitingForClarificationsOnlyHasNoRequests() {
		block.setRespawnedAt(new Date());
		assertTrue(service.requestOf(BLOCK, OWNER, false).isEmpty(), "respawned");

		block = blockOf(condition(CLARIFICATION, "Which year do you mean?", true, false));
		assertTrue(service.requestOf(BLOCK, OWNER, false).isEmpty(), "clarifications only");
		assertTrue(service.requestOf("unknown", OWNER, false).isEmpty(), "no such run");
	}

	@Test
	void theAnswersAreDeliveredAsTheConversationUsersHeldButTheLast() {
		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK,
				reaction(answer(APPROVAL, "Approve"), answer(BUDGET, "Marketing")), "request-7", OWNER, false);

		assertEquals(Outcome.ANSWERED, ack.getOutcome());
		assertNull(ack.getReason());
		assertEquals(2, ack.getAnswers().size());
		final ArgumentCaptor<ConditionEvent> held = ArgumentCaptor.forClass(ConditionEvent.class);
		final ArgumentCaptor<ConditionEventCaller> heldBy = ArgumentCaptor.forClass(ConditionEventCaller.class);
		verify(events).deliverHeld(held.capture(), heldBy.capture());
		final ArgumentCaptor<ConditionEvent> last = ArgumentCaptor.forClass(ConditionEvent.class);
		verify(events).deliver(last.capture(), any());
		assertEquals(APPROVAL, held.getValue().getConditionId());
		assertEquals(BUDGET, last.getValue().getConditionId(), "the last one evaluated, with every answer in");

		final ConditionEvent event = held.getValue();
		assertEquals(CONVERSATION, event.getSessionCode());
		assertEquals(REQUEST_TYPE, event.getConditionType(),
				"the type the request was shown with");
		assertEquals("Approve", event.getAttributes().get("answer"));
		assertEquals("request-7:" + APPROVAL, event.getSourceEventId());
		final ConditionSource source = event.getSource();
		assertEquals(ConditionSource.Kind.PERSON, source.getKind());
		assertEquals(OWNER, source.getId());
		assertEquals(CONVERSATION, source.getSessionCode());
		assertEquals(HumanInTheLoopRequestsServiceImpl.AGENTS_PROCESSES_AREA,
				source.getDetails().get(HumanInTheLoopRequestsServiceImpl.ANSWERED_FROM));
		assertEquals(OWNER, heldBy.getValue().getName());
		assertEquals(ConditionEventCaller.CHAT, heldBy.getValue().getChannel(),
				"the conversation's own user, as when answering in the chat");
		assertTrue(heldBy.getValue().getAuthorities().isEmpty());
	}

	@Test
	void theTypeIsTheOneTheServerShowedTheRequestWithNeverThePagesWhenItKnowsOne() {
		block.conditions().forEach(condition -> condition.setConditionType(null));
		shownTypes.put(APPROVAL, REQUEST_TYPE);

		service.answer(BLOCK, reaction(answer(APPROVAL, "Approve"), answer(BUDGET, "Marketing")), null, OWNER, false);

		final ArgumentCaptor<ConditionEvent> held = ArgumentCaptor.forClass(ConditionEvent.class);
		verify(events).deliverHeld(held.capture(), any());
		assertEquals(REQUEST_TYPE, held.getValue().getConditionType(),
				"the run's state's");
		final ArgumentCaptor<ConditionEvent> last = ArgumentCaptor.forClass(ConditionEvent.class);
		verify(events).deliver(last.capture(), any());
		assertEquals("whatever the page says", last.getValue().getConditionType(), "the server knowing none");
	}

	@Test
	void theAckSaysWhatTheRunStillWaitsFor() {
		solved.add(APPROVAL);

		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK, reaction(answer(APPROVAL, "Approve")), null, OWNER,
				false);

		assertTrue(ack.getStillWaitingFor().isEmpty(), "no mandatory request is left");
		assertEquals(1, ack.getOtherConditionsWaiting(),
				"the clarification, mandatory, is still to be answered in the conversation, never said here");
		verify(events).deliver(any(), any());
		verify(events, never()).deliverHeld(any(), any());
	}

	@Test
	void nobodyWithoutAccessToTheConversationAnswers() {
		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK, reaction(answer(APPROVAL, "Approve")), null,
				"somebody-else", false);

		assertEquals(Outcome.REFUSED, ack.getOutcome());
		assertEquals(HumanInTheLoopRequestsServiceImpl.NOT_THE_USERS, ack.getReason());
		nothingDelivered();
	}

	@Test
	void anyoneTheConversationIsSharedWithAnswersAndIsNamedToTheAgents() {
		sharedWith.add(COLLEAGUE);

		final HumanInTheLoopRequestView view = service.requestOf(BLOCK, COLLEAGUE, false).orElseThrow();
		assertEquals(List.of(APPROVAL, BUDGET), conditionsOf(view));
		assertTrue(view.isConversationAccessible());
		assertEquals("Refunds of October", view.getConversationDescription());

		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK, reaction(answer(APPROVAL, "Approve")), null,
				COLLEAGUE, false);

		assertEquals(Outcome.ANSWERED, ack.getOutcome());
		final ArgumentCaptor<ConditionEvent> event = ArgumentCaptor.forClass(ConditionEvent.class);
		final ArgumentCaptor<ConditionEventCaller> by = ArgumentCaptor.forClass(ConditionEventCaller.class);
		verify(events).deliver(event.capture(), by.capture());
		assertEquals(COLLEAGUE, event.getValue().getSource().getId());
		assertEquals(COLLEAGUE, by.getValue().getName());
		assertEquals(HumanInTheLoopRequestsServiceImpl.AGENTS_PROCESSES_AREA, by.getValue().getChannel(),
				"not the conversation's user: the agents are told who answered");
	}

	@Test
	void aRequestWaitedFromSomeoneIsTheirsAloneTheOwnerToldWhom() {
		block.conditions().get(0).setTarget(ConditionTarget.of(List.of(MANAGER), null, null));

		final HumanInTheLoopRequestView theirs = service.requestOf(BLOCK, MANAGER, false).orElseThrow();
		assertEquals(List.of(APPROVAL), conditionsOf(theirs));
		assertFalse(theirs.isConversationAccessible(), "the conversation is not shared with them");
		assertNull(theirs.getConversationDescription(), "nor described to them");
		assertEquals(List.of("Which budget line?"), theirs.getAlsoWaitingFor(),
				"the owner's clarification is never said to them");
		assertEquals(1, theirs.getOtherConditionsWaiting());

		final HumanInTheLoopRequestView owners = service.requestOf(BLOCK, OWNER, false).orElseThrow();
		assertEquals(List.of(BUDGET), conditionsOf(owners));
		assertEquals(List.of("Approve the refund? (waited from users " + MANAGER + ")"), owners.getAlsoWaitingFor());
		assertEquals(1, owners.getOtherConditionsWaiting());

		final HumanInTheLoopAnswerAck refused = service.answer(BLOCK, reaction(answer(APPROVAL, "Approve")), null,
				OWNER, false);
		assertEquals(Outcome.REFUSED, refused.getOutcome());
		assertEquals("The condition is waited from users " + MANAGER + " only: Approve the refund?",
				refused.getReason());
		nothingDelivered();

		final HumanInTheLoopAnswerAck answered = service.answer(BLOCK, reaction(answer(APPROVAL, "Approve")), null,
				MANAGER, false);
		assertEquals(Outcome.ANSWERED, answered.getOutcome());
		final ArgumentCaptor<ConditionEventCaller> by = ArgumentCaptor.forClass(ConditionEventCaller.class);
		verify(events).deliver(any(), by.capture());
		assertEquals(HumanInTheLoopRequestsServiceImpl.AGENTS_PROCESSES_AREA, by.getValue().getChannel());
	}

	/** Names one group, as the directory of the users does. */
	private static ai.gebo.architecture.agents.services.ConditionTargetNames names(String code, String name) {
		final ai.gebo.security.model.UsersGroup group = new ai.gebo.security.model.UsersGroup();
		group.setCode(code);
		group.setDescription(name);
		final ai.gebo.security.services.IGSecurityDirectory directory = mock(
				ai.gebo.security.services.IGSecurityDirectory.class);
		when(directory.findAllGroups()).thenReturn(List.of(group));
		final ObjectProvider<ai.gebo.security.services.IGSecurityDirectory> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(directory);
		return new ai.gebo.architecture.agents.services.ConditionTargetNames(provider);
	}

	@Test
	void theGroupARequestIsWaitedFromIsSaidByName() {
		block.conditions().get(0).setTarget(ConditionTarget.of(null, List.of("6b16"), null));
		service.setTargetNames(names("6b16", "Managers"));

		assertEquals(List.of("Approve the refund? (waited from groups Managers)"),
				service.requestOf(block.getCode(), OWNER, false).orElseThrow().getAlsoWaitingFor());
	}

	@Test
	void theOwnerFollowsARunWhoseRequestsAreAllWaitedFromOthers() {
		block = blockOf(waitedFrom(condition(APPROVAL, "Approve the refund?", true, true), MANAGER),
				condition(CLARIFICATION, "Which year do you mean?", true, false));

		final HumanInTheLoopRequestView owners = service.requestOf(BLOCK, OWNER, false).orElseThrow();

		assertTrue(conditionsOf(owners).isEmpty(), "nothing for them to answer");
		assertEquals(List.of("Approve the refund? (waited from users " + MANAGER + ")"), owners.getAlsoWaitingFor());
		assertEquals(1, owners.getOtherConditionsWaiting());
		assertTrue(service.requestOf(BLOCK, COLLEAGUE, false).isEmpty());
	}

	@Test
	void anAdministratorAnswersAnyRequestHandledAsAProcessCarryingTheAuthority() {
		block.conditions().get(0).setTarget(ConditionTarget.of(List.of(MANAGER), null, null));

		final HumanInTheLoopRequestView view = service.requestOf(BLOCK, "admin", true).orElseThrow();
		assertEquals(List.of(APPROVAL, BUDGET), conditionsOf(view), "never a clarification");

		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK, reaction(answer(APPROVAL, "Approve")), null,
				"admin", true);

		assertEquals(Outcome.ANSWERED, ack.getOutcome());
		final ArgumentCaptor<ConditionEventCaller> by = ArgumentCaptor.forClass(ConditionEventCaller.class);
		verify(events).deliver(any(), by.capture());
		assertTrue(by.getValue().holds(ConditionResponder.ADMIN_AUTHORITY),
				"the delivery checks the administrator again");
		assertEquals(HumanInTheLoopRequestsServiceImpl.AGENTS_PROCESSES_AREA, by.getValue().getChannel());
	}

	@Test
	void aRunNoLongerWaitingIsNotFound() {
		block.setDroppedAt(new Date());

		assertEquals(Outcome.NOT_FOUND,
				service.answer(BLOCK, reaction(answer(APPROVAL, "Approve")), null, OWNER, false).getOutcome());
		nothingDelivered();
	}

	@Test
	void anAnswerToAConditionNotHandledAsAProcessRefusesTheWholeAnswer() {
		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK,
				reaction(answer(APPROVAL, "Approve"), answer(CLARIFICATION, "2024")), null, OWNER, false);

		assertEquals(Outcome.REFUSED, ack.getOutcome());
		assertEquals(HumanInTheLoopRequestsServiceImpl.NOT_A_REQUEST + "Which year do you mean?", ack.getReason());
		nothingDelivered();
	}

	@Test
	void goingOnWithoutARequestIsNotAnAnswer() {
		final AgentSuspendedWaitingConditionReactionDto goOn = answer(APPROVAL, null);
		goOn.getAttributes().put(GAbstractConditionTransportTranslator.GO_ON_WITHOUT, Boolean.TRUE);

		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK, reaction(goOn), null, OWNER, false);

		assertEquals(Outcome.REFUSED, ack.getOutcome());
		assertEquals(HumanInTheLoopRequestsServiceImpl.GO_ON_WITHOUT, ack.getReason());
		nothingDelivered();
	}

	@Test
	void malformedAnswersAreRefused() {
		assertEquals(HumanInTheLoopRequestsServiceImpl.NO_ANSWER,
				service.answer(BLOCK, reaction(), null, OWNER, false).getReason());
		assertEquals(HumanInTheLoopRequestsServiceImpl.NO_ANSWER,
				service.answer(BLOCK, null, null, OWNER, false).getReason());
		assertEquals(HumanInTheLoopRequestsServiceImpl.NOT_WAITED + "unknown",
				service.answer(BLOCK, reaction(answer("unknown", "x")), null, OWNER, false).getReason());
		assertTrue(service.answer(BLOCK, reaction(answer(APPROVAL, "Approve"), answer(APPROVAL, "Reject")), null,
				OWNER, false).getReason().startsWith(HumanInTheLoopRequestsServiceImpl.ANSWERED_TWICE));
		final NetworkOfAgentsSuspendedStateReaction another = reaction(answer(APPROVAL, "Approve"));
		another.setNetworkOfAgentsBlockId("block-2");
		assertEquals(HumanInTheLoopRequestsServiceImpl.OTHER_RUN + "block-2",
				service.answer(BLOCK, another, null, OWNER, false).getReason());
		nothingDelivered();
	}

	@Test
	void anAnswerNoRequestTookIsRefusedWithWhatEachDid() {
		doReturn(ConditionEventAck.refused("not a valid choice")).when(events).deliver(any(), any());

		final HumanInTheLoopAnswerAck ack = service.answer(BLOCK, reaction(answer(APPROVAL, "Maybe")), null, OWNER,
				false);

		assertEquals(Outcome.REFUSED, ack.getOutcome());
		assertEquals(HumanInTheLoopRequestsServiceImpl.NOTHING_TAKEN, ack.getReason());
		assertEquals("not a valid choice", ack.getAnswers().get(0).getReason());
	}

	private void nothingDelivered() {
		verify(events, never()).deliver(any(), any());
		verify(events, never()).deliverHeld(any(), any());
	}

	private static List<String> conditionsOf(HumanInTheLoopRequestView view) {
		return view.getState().getConditions().stream().map(AgentSuspendedWaitingConditionDto::getConditionId)
				.toList();
	}

	private static ConditionEventAck accepted(ConditionEvent event) {
		return ConditionEventAck.of(ConditionEventAck.Outcome.ACCEPTED, null, event.getSessionCode(),
				event.getConditionId(), null, null);
	}

	private NetworkOfAgentsSuspendedState stateOf(GNetworkOfAgentsSuspension of) {
		final NetworkOfAgentsSuspendedState state = new NetworkOfAgentsSuspendedState();
		state.setNetworkOfAgentsBlockId(of.getCode());
		final List<AgentSuspendedWaitingConditionDto> conditions = new ArrayList<AgentSuspendedWaitingConditionDto>();
		for (WaitingCondition condition : of.conditions()) {
			final AgentSuspendedWaitingConditionDto dto = new AgentSuspendedWaitingConditionDto();
			dto.setConditionId(condition.getSuspendedConditionId());
			dto.setConditionType(
					shownTypes.getOrDefault(condition.getSuspendedConditionId(), condition.getConditionType()));
			dto.setHumanInTheLoopProcessTreatment(condition.isHumanInTheLoopProcessTreatment());
			dto.setAttributes(new LinkedHashMap<String, Object>());
			if (solved.contains(condition.getSuspendedConditionId())) {
				dto.getAttributes().put(NetworkOfAgentsSuspensionTransport.SOLVED, Boolean.TRUE);
			}
			conditions.add(dto);
		}
		state.setConditions(conditions);
		return state;
	}

	private static GNetworkOfAgentsSuspension blockOf(WaitingCondition... conditions) {
		final GNetworkOfAgentsSuspension suspension = new GNetworkOfAgentsSuspension();
		suspension.setCode(BLOCK);
		suspension.setConversationCode(CONVERSATION);
		final SuspendedAgentState agent = new SuspendedAgentState();
		agent.getWaitingConditions().addAll(List.of(conditions));
		suspension.getSuspendedAgents().add(agent);
		return suspension;
	}

	private static WaitingCondition condition(String id, String statement, boolean mandatory, boolean process) {
		final WaitingCondition condition = new WaitingCondition();
		condition.setSuspendedConditionId(id);
		condition.setWaitingConditionStatement(statement);
		condition.setMandatory(mandatory);
		condition.setHumanInTheLoopProcessTreatment(process);
		condition.setConditionType(process ? REQUEST_TYPE : null);
		return condition;
	}

	private static WaitingCondition waitedFrom(WaitingCondition condition, String user) {
		condition.setTarget(ConditionTarget.of(List.of(user), null, null));
		return condition;
	}

	private static AgentSuspendedWaitingConditionReactionDto answer(String conditionId, String chosen) {
		final AgentSuspendedWaitingConditionReactionDto answer = new AgentSuspendedWaitingConditionReactionDto();
		answer.setConditionId(conditionId);
		answer.setConditionType("whatever the page says");
		answer.setAttributes(new LinkedHashMap<String, Object>());
		if (chosen != null) {
			answer.getAttributes().put("answer", chosen);
		}
		return answer;
	}

	private static NetworkOfAgentsSuspendedStateReaction reaction(AgentSuspendedWaitingConditionReactionDto... answers) {
		final NetworkOfAgentsSuspendedStateReaction reaction = new NetworkOfAgentsSuspendedStateReaction();
		reaction.setReactions(new ArrayList<AgentSuspendedWaitingConditionReactionDto>(List.of(answers)));
		return reaction;
	}

	@Test
	@SuppressWarnings("unchecked")
	void aRequestThatIsNotOfARunIsReadAndAnsweredByTheSourceThatKeepsIt() {
		final IHumanInTheLoopRequestsSource source = mock(IHumanInTheLoopRequestsSource.class);
		final HumanInTheLoopRequestView kept = new HumanInTheLoopRequestView();
		kept.setBlockCode("kept-1");
		when(source.requestOf(anyString(), any(), org.mockito.ArgumentMatchers.anyBoolean()))
				.thenAnswer(call -> "kept-1".equals(call.getArgument(0)) ? Optional.of(kept) : Optional.empty());
		when(source.answer(any(), any(), any(), any(), org.mockito.ArgumentMatchers.anyBoolean()))
				.thenAnswer(call -> "kept-1".equals(call.getArgument(0))
						? Optional.of(HumanInTheLoopAnswerAck.of("kept-1", Outcome.ANSWERED, null))
						: Optional.empty());
		final ObjectProvider<IHumanInTheLoopRequestsSource> sources = mock(ObjectProvider.class);
		when(sources.orderedStream()).thenAnswer(call -> java.util.stream.Stream.of(source));
		service.setSources(sources);

		assertEquals("kept-1", service.requestOf("kept-1", OWNER, false).orElseThrow().getBlockCode());
		assertTrue(service.requestOf("unknown", OWNER, false).isEmpty());
		assertEquals(BLOCK, service.requestOf(BLOCK, OWNER, false).orElseThrow().getBlockCode(), "a run's is its own");
		assertEquals(Outcome.ANSWERED,
				service.answer("kept-1", reaction(answer(APPROVAL, "Approve")), "request-7", OWNER, false).getOutcome());
		assertEquals(Outcome.NOT_FOUND,
				service.answer("unknown", reaction(answer(APPROVAL, "Approve")), "request-7", OWNER, false).getOutcome());
	}
}
