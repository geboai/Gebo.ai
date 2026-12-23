/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.humanintheloop.requests;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.conditionevents.model.ConditionEvent;
import ai.gebo.architecture.agents.conditionevents.model.ConditionEventAck;
import ai.gebo.architecture.agents.conditionevents.model.ConditionEventCaller;
import ai.gebo.architecture.agents.conditionevents.model.ConditionResponder;
import ai.gebo.architecture.agents.conditionevents.model.ConditionSources;
import ai.gebo.architecture.agents.conditionevents.services.IConditionEventsService;
import ai.gebo.architecture.agents.conditionevents.services.IConditionRespondersAuthorization;
import ai.gebo.architecture.agents.model.ConditionSource;
import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.WaitingCondition;
import ai.gebo.architecture.agents.repository.GNetworkOfAgentsSuspensionRepository;
import ai.gebo.architecture.agents.services.ConditionTargetNames;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck.Outcome;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.pipelines.service.impl.GAbstractConditionTransportTranslator;
import ai.gebo.llms.chat.pipelines.service.impl.NetworkOfAgentsSuspensionTransport;

/**
 * The answers given in the human in the loop panel to the requests handled as a
 * process, as condition events. A request is answered by
 * whoever may answer its condition ({@link IConditionRespondersAuthorization}):
 * who or what its target lists, else the conversation's owner and anyone the
 * conversation is shared with, and an administrator always. The owner answers
 * as the conversation's own user, as in the chat, so the agents are told the
 * user answered; anyone else answers on the channel
 * {@value #AGENTS_PROCESSES_AREA}, and the agents are told who. The source
 * keeps where the answer was given ({@value #ANSWERED_FROM}:
 * {@value #AGENTS_PROCESSES_AREA}). Every answer but the last is held, the last
 * one delivered for evaluation: the run resumes with all of them, and not
 * before the last is in. Should the last one be refused, the sweep takes the
 * others further.
 * <p>
 * A request that is not of a suspended run is read and answered by the source that
 * keeps it ({@link IHumanInTheLoopRequestsSource}).
 */
@Service
public class HumanInTheLoopRequestsServiceImpl implements IHumanInTheLoopRequestsService {
	private static final Logger LOGGER = LoggerFactory.getLogger(HumanInTheLoopRequestsServiceImpl.class);
	/** The detail of the answer's source saying where the answer was given. */
	public static final String ANSWERED_FROM = "answeredFrom";
	/**
	 * Where: the human in the loop panel; also the channel of the answers given
	 * there by anyone but the conversation's owner.
	 */
	public static final String AGENTS_PROCESSES_AREA = "AGENTS_PROCESSES_AREA";
	static final String NOT_THE_USERS = "The run waits for no request you may answer";
	static final String NO_ANSWER = "The answer names no request";
	static final String OTHER_RUN = "The answer is for another run: ";
	static final String NOT_WAITED = "The run does not wait for: ";
	static final String NOT_A_REQUEST = "Not a human in the loop request handled as a process, it is not answered here: ";
	static final String ANSWERED_TWICE = "The answer answers a request more than once: ";
	static final String GO_ON_WITHOUT = "Going on without a request is its own action, not an answer";
	static final String NOTHING_TAKEN = "No request took the answer";
	private final GNetworkOfAgentsSuspensionRepository blocks;
	private final GUserChatSessionRepository sessions;
	private final NetworkOfAgentsSuspensionTransport transport;
	private final IConditionEventsService events;
	private final IConditionRespondersAuthorization responders;
	/** Asked each time: a source may need this service in its turn. */
	private volatile ObjectProvider<IHumanInTheLoopRequestsSource> sources = null;
	private volatile ConditionTargetNames targetNames = null;

	public HumanInTheLoopRequestsServiceImpl(GNetworkOfAgentsSuspensionRepository blocks,
			GUserChatSessionRepository sessions, NetworkOfAgentsSuspensionTransport transport,
			IConditionEventsService events, IConditionRespondersAuthorization responders) {
		this.blocks = blocks;
		this.sessions = sessions;
		this.transport = transport;
		this.events = events;
		this.responders = responders;
	}

	/** The requests of the installation that are not the ones of suspended runs. */
	@Autowired
	public void setSources(ObjectProvider<IHumanInTheLoopRequestsSource> sources) {
		this.sources = sources;
	}

	/** Optional: without it a group a request is waited from is said by its code. */
	@Autowired(required = false)
	public void setTargetNames(ConditionTargetNames targetNames) {
		this.targetNames = targetNames;
	}

	private ConditionTarget named(ConditionTarget target) {
		return targetNames != null ? targetNames.naming().apply(target) : target;
	}

	private List<IHumanInTheLoopRequestsSource> sources() {
		return sources != null ? sources.orderedStream().toList() : List.of();
	}

	@Override
	public Optional<HumanInTheLoopRequestView> requestOf(String blockCode, String username, boolean administrator) {
		final GNetworkOfAgentsSuspension block = openBlock(blockCode);
		if (block == null) {
			return sources().stream().map(source -> source.requestOf(blockCode, username, administrator))
					.filter(Optional::isPresent).map(Optional::get).findFirst().map(this::sayingWhoIsAsked);
		}
		if (!waitsForProcessRequests(block)) {
			return Optional.empty();
		}
		final GUserChatSession session = sessionOf(block);
		final ConditionResponder responder = ConditionResponder.person(username, administrator);
		final Map<String, WaitingCondition> waiting = waitingOf(block);
		final Set<String> answerable = answerableOf(waiting, session, responder);
		// the owner follows the run even when its requests are waited from others
		if (answerable.isEmpty() && !isOwner(session, username)) {
			return Optional.empty();
		}
		final NetworkOfAgentsSuspendedState state = transport.stateOf(block);
		final List<AgentSuspendedWaitingConditionDto> requests = new ArrayList<AgentSuspendedWaitingConditionDto>();
		final HumanInTheLoopRequestView view = new HumanInTheLoopRequestView();
		Date earliestOfRequests = null;
		if (state != null && state.getConditions() != null) {
			for (AgentSuspendedWaitingConditionDto dto : state.getConditions()) {
				final WaitingCondition condition = waiting.get(dto.getConditionId());
				if (condition == null) {
					continue;
				}
				final boolean open = !isSolved(dto);
				if (!condition.isHumanInTheLoopProcessTreatment()) {
					// the conversation's alone: counted, never said
					if (open) {
						view.setOtherConditionsWaiting(view.getOtherConditionsWaiting() + 1);
					}
					continue;
				}
				if (open && condition.getExpiresAt() != null
						&& (earliestOfRequests == null || condition.getExpiresAt().before(earliestOfRequests))) {
					earliestOfRequests = condition.getExpiresAt();
				}
				if (answerable.contains(dto.getConditionId())) {
					requests.add(dto);
				} else if (open) {
					view.getAlsoWaitingFor().add(waitedFor(condition));
				}
			}
			state.setConditions(requests);
		}
		final boolean conversationAccessible = responders.mayAnswer(null, session, responder);
		view.setBlockCode(block.getCode());
		view.setConversationCode(block.getConversationCode());
		view.setConversationAccessible(conversationAccessible);
		// the conversation's description is told only to who may open it
		view.setConversationDescription(conversationAccessible && session != null ? session.getDescription() : null);
		view.setNetworkCode(block.getNetworkCode());
		view.setSuspendedAt(block.getSuspendedAt());
		view.setEarliestExpiryAt(earliestOfRequests);
		view.setState(state);
		return Optional.of(view);
	}

	/** The request of a source, with what the groups it is waited from are called. */
	private HumanInTheLoopRequestView sayingWhoIsAsked(HumanInTheLoopRequestView view) {
		if (view.getState() != null && view.getState().getConditions() != null) {
			view.getState().getConditions().forEach(dto -> dto.setTarget(named(dto.getTarget())));
		}
		return view;
	}

	@Override
	public HumanInTheLoopAnswerAck answer(String blockCode, NetworkOfAgentsSuspendedStateReaction reaction,
			String requestId, String username, boolean administrator) {
		final GNetworkOfAgentsSuspension block = openBlock(blockCode);
		if (block == null) {
			return sources().stream()
					.map(source -> source.answer(blockCode, reaction, requestId, username, administrator))
					.filter(Optional::isPresent).map(Optional::get).findFirst()
					.orElseGet(() -> HumanInTheLoopAnswerAck.of(blockCode, Outcome.NOT_FOUND, null));
		}
		final GUserChatSession session = sessionOf(block);
		final ConditionResponder responder = ConditionResponder.person(username, administrator);
		final Map<String, WaitingCondition> waiting = waitingOf(block);
		final boolean owner = isOwner(session, username);
		if (!owner && answerableOf(waiting, session, responder).isEmpty()) {
			return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, NOT_THE_USERS);
		}
		if (reaction != null && reaction.getNetworkOfAgentsBlockId() != null
				&& !reaction.getNetworkOfAgentsBlockId().equals(blockCode)) {
			return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED,
					OTHER_RUN + reaction.getNetworkOfAgentsBlockId());
		}
		if (reaction == null || reaction.getReactions() == null || reaction.getReactions().isEmpty()) {
			return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, NO_ANSWER);
		}
		// checked whole before any answer is delivered: refused, none of it is
		final Map<String, String> types = typesOf(transport.stateOf(block));
		final Set<String> named = new HashSet<String>();
		final List<ConditionEvent> toDeliver = new ArrayList<ConditionEvent>();
		final String request = requestId != null && !requestId.isBlank() ? requestId.strip()
				: UUID.randomUUID().toString();
		for (AgentSuspendedWaitingConditionReactionDto answer : reaction.getReactions()) {
			final String conditionId = answer != null ? answer.getConditionId() : null;
			if (conditionId == null || conditionId.isBlank()) {
				return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, NO_ANSWER);
			}
			final WaitingCondition condition = waiting.get(conditionId);
			if (condition == null) {
				return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, NOT_WAITED + conditionId);
			}
			if (!named.add(conditionId)) {
				return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED,
						ANSWERED_TWICE + condition.getWaitingConditionStatement());
			}
			if (!condition.isHumanInTheLoopProcessTreatment()) {
				return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED,
						NOT_A_REQUEST + condition.getWaitingConditionStatement());
			}
			final String refusal = responders.refusal(condition.getTarget(), session, responder);
			if (refusal != null) {
				return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED,
						refusal + ": " + condition.getWaitingConditionStatement());
			}
			final LinkedHashMap<String, Object> attributes = attributesOf(answer);
			if (GAbstractConditionTransportTranslator
					.isTrue(attributes.get(GAbstractConditionTransportTranslator.GO_ON_WITHOUT))) {
				return HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, GO_ON_WITHOUT);
			}
			toDeliver.add(eventOf(block, condition, typeOf(condition, types, answer), attributes, username, request));
		}
		final ConditionEventCaller caller = ConditionEventCaller.of(username,
				administrator ? Set.of(ConditionResponder.ADMIN_AUTHORITY) : Set.of(),
				owner ? ConditionEventCaller.CHAT : AGENTS_PROCESSES_AREA);
		final HumanInTheLoopAnswerAck ack = HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, NOTHING_TAKEN);
		for (int i = 0; i < toDeliver.size(); i++) {
			final ConditionEvent event = toDeliver.get(i);
			// held but the last: the run resumes with every answer given here at once
			final ConditionEventAck delivered = i < toDeliver.size() - 1 ? events.deliverHeld(event, caller)
					: events.deliver(event, caller);
			ack.getAnswers().add(delivered);
			if (delivered != null && (delivered.getOutcome() == ConditionEventAck.Outcome.ACCEPTED
					|| delivered.getOutcome() == ConditionEventAck.Outcome.DUPLICATE)) {
				ack.setOutcome(Outcome.ANSWERED);
				ack.setReason(null);
			}
		}
		tellStillWaiting(block, ack);
		if (LOGGER.isInfoEnabled()) {
			LOGGER.info("Block:" + blockCode + " of conversation:" + block.getConversationCode() + ": " + username
					+ (owner ? " (its owner)" : administrator ? " (an administrator)" : "") + " answered "
					+ toDeliver.size() + " human in the loop request(s) from the panel: "
					+ ack.getOutcome() + ", still waiting for " + ack.getStillWaitingFor().size());
		}
		return ack;
	}

	private static ConditionEvent eventOf(GNetworkOfAgentsSuspension block, WaitingCondition condition,
			String conditionType, LinkedHashMap<String, Object> attributes, String username, String request) {
		final ConditionEvent event = new ConditionEvent();
		event.setSessionCode(block.getConversationCode());
		event.setConditionId(condition.getSuspendedConditionId());
		event.setConditionType(conditionType);
		event.setAttributes(attributes);
		// the person answering, verified on delivery as the account answering, on the
		// channel they answer from: the conversation's own user when it is its owner;
		// where it answered is kept with it
		final ConditionSource source = ConditionSources.forChatUser(username, null, block.getConversationCode());
		final LinkedHashMap<String, Object> details = new LinkedHashMap<String, Object>();
		details.put(ANSWERED_FROM, AGENTS_PROCESSES_AREA);
		source.setDetails(details);
		event.setSource(source);
		event.setSourceSystem(source.getSystem());
		// the same answer sent again is the same event of its source
		event.setSourceEventId(request + ":" + condition.getSuspendedConditionId());
		return event;
	}

	/**
	 * The type the request was shown with, which reads its answer: the one kept
	 * with the condition, else the one the run's state gives it; the answer's own
	 * only when the server knows none.
	 */
	private static String typeOf(WaitingCondition condition, Map<String, String> types,
			AgentSuspendedWaitingConditionReactionDto answer) {
		if (!isBlank(condition.getConditionType())) {
			return condition.getConditionType();
		}
		final String shown = types.get(condition.getSuspendedConditionId());
		return !isBlank(shown) ? shown : answer.getConditionType();
	}

	private static Map<String, String> typesOf(NetworkOfAgentsSuspendedState state) {
		final Map<String, String> types = new HashMap<String, String>();
		if (state != null && state.getConditions() != null) {
			for (AgentSuspendedWaitingConditionDto dto : state.getConditions()) {
				if (dto != null && dto.getConditionId() != null && !isBlank(dto.getConditionType())) {
					types.putIfAbsent(dto.getConditionId(), dto.getConditionType());
				}
			}
		}
		return types;
	}

	/** The answer's attributes, the typed ones merged in. */
	private static LinkedHashMap<String, Object> attributesOf(AgentSuspendedWaitingConditionReactionDto answer) {
		LinkedHashMap<String, Object> attributes = new LinkedHashMap<String, Object>();
		if (answer.getAttributes() != null) {
			attributes.putAll(answer.getAttributes());
		}
		if (answer.getClarificationAttributes() != null) {
			attributes = answer.getClarificationAttributes().mergeInto(attributes);
		}
		if (answer.getDefaultAttributes() != null) {
			attributes = answer.getDefaultAttributes().mergeInto(attributes);
		}
		return attributes != null ? attributes : new LinkedHashMap<String, Object>();
	}

	/** The requests handled as a process the responder may answer. */
	private Set<String> answerableOf(Map<String, WaitingCondition> waiting, GUserChatSession session,
			ConditionResponder responder) {
		final Set<String> answerable = new HashSet<String>();
		for (WaitingCondition condition : waiting.values()) {
			if (condition.isHumanInTheLoopProcessTreatment()
					&& responders.mayAnswer(condition.getTarget(), session, responder)) {
				answerable.add(condition.getSuspendedConditionId());
			}
		}
		return answerable;
	}

	/** What the run waits for, saying whom when it is waited from someone in particular. */
	private String waitedFor(WaitingCondition condition) {
		final ConditionTarget target = named(condition.getTarget());
		return target != null && target.isSet()
				? condition.getWaitingConditionStatement() + " (waited from " + target.label() + ")"
				: condition.getWaitingConditionStatement();
	}

	/**
	 * The mandatory conditions of the run no source answered yet: the requests
	 * said, whom when waited from someone; the others counted, never said.
	 */
	private void tellStillWaiting(GNetworkOfAgentsSuspension block, HumanInTheLoopAnswerAck ack) {
		final Set<String> solved = new HashSet<String>();
		final NetworkOfAgentsSuspendedState state = transport.stateOf(block);
		if (state != null && state.getConditions() != null) {
			for (AgentSuspendedWaitingConditionDto dto : state.getConditions()) {
				if (isSolved(dto)) {
					solved.add(dto.getConditionId());
				}
			}
		}
		for (WaitingCondition condition : block.conditions()) {
			if (!condition.isMandatory() || solved.contains(condition.getSuspendedConditionId())) {
				continue;
			}
			if (condition.isHumanInTheLoopProcessTreatment()) {
				ack.getStillWaitingFor().add(waitedFor(condition));
			} else {
				ack.setOtherConditionsWaiting(ack.getOtherConditionsWaiting() + 1);
			}
		}
	}

	private static boolean isSolved(AgentSuspendedWaitingConditionDto dto) {
		return dto.getAttributes() != null && GAbstractConditionTransportTranslator
				.isTrue(dto.getAttributes().get(NetworkOfAgentsSuspensionTransport.SOLVED));
	}

	private static boolean waitsForProcessRequests(GNetworkOfAgentsSuspension block) {
		for (WaitingCondition condition : block.conditions()) {
			if (condition.isHumanInTheLoopProcessTreatment()) {
				return true;
			}
		}
		return false;
	}

	private static Map<String, WaitingCondition> waitingOf(GNetworkOfAgentsSuspension block) {
		final Map<String, WaitingCondition> waiting = new LinkedHashMap<String, WaitingCondition>();
		for (WaitingCondition condition : block.conditions()) {
			if (condition != null && condition.getSuspendedConditionId() != null) {
				waiting.putIfAbsent(condition.getSuspendedConditionId(), condition);
			}
		}
		return waiting;
	}

	private GNetworkOfAgentsSuspension openBlock(String blockCode) {
		if (blockCode == null || blockCode.isBlank()) {
			return null;
		}
		final GNetworkOfAgentsSuspension block = blocks.findById(blockCode).orElse(null);
		return block != null && block.isOpen() ? block : null;
	}

	private GUserChatSession sessionOf(GNetworkOfAgentsSuspension block) {
		return block.getConversationCode() != null ? sessions.findById(block.getConversationCode()).orElse(null)
				: null;
	}

	private static boolean isOwner(GUserChatSession session, String username) {
		return session != null && username != null && !username.isBlank() && username.equals(session.getUsername());
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
