/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import ai.gebo.architecture.agents.conditionevents.model.WaitingBlockView;
import ai.gebo.architecture.agents.conditionevents.model.WaitingConditionView;
import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.model.ClarificationAnswer;
import ai.gebo.architecture.agents.model.ClarificationOption;
import ai.gebo.architecture.agents.model.ClarificationOptions;
import ai.gebo.architecture.agents.model.ToolCallConfirmationOptions;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck.Outcome;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopRequestView;
import ai.gebo.architecture.humanintheloop.requests.IHumanInTheLoopRequestsSource;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.pipelines.service.impl.ClarificationConditionTransportTranslator;

/**
 * The action requests among the human in the loop ones: each with what is called and
 * with what, to allow or to refuse. No run of agents waits for them, so they are
 * answered and nothing else.
 */
@Component
public class ActionRequestsSource implements IHumanInTheLoopRequestsSource {
	public static final String SOURCE = "ACTION_REQUEST";
	/** True on the question of an action request: a client says that the platform performs it, no agent waiting. */
	public static final String IS_ACTION_REQUEST = "actionRequest";
	/** True on the question of an action request that what asked for it waits for. */
	public static final String IS_AWAITED = "awaited";
	static final String NOT_AN_ANSWER = "Choose to allow the action or to refuse it";
	static final String NOT_THE_USERS = "You may not decide on this action";
	static final String NOT_WAITING = "It was decided on already";
	static final String PERFORMING = "The action is being performed: what comes of it is among the decided actions.";
	static final String REFUSED = "The action is refused: nothing is called.";
	private final ActionRequestsServiceImpl requests;
	private final ClarificationConditionTransportTranslator questions = new ClarificationConditionTransportTranslator();

	public ActionRequestsSource(ActionRequestsServiceImpl requests) {
		this.requests = requests;
	}

	@Override
	public String getSourceCode() {
		return SOURCE;
	}

	@Override
	public List<WaitingBlockView> waitingFor(String username) {
		return requests.waitingFor(username).stream().map(x -> blockOf(x, username, false)).toList();
	}

	@Override
	public List<WaitingBlockView> allWaiting() {
		return requests.allWaiting().stream().map(x -> blockOf(x, null, true)).toList();
	}

	private WaitingBlockView blockOf(GActionRequest request, String username, boolean administrator) {
		final WaitingBlockView block = new WaitingBlockView();
		block.setBlockCode(request.getCode());
		block.setSource(SOURCE);
		block.setTitle(ActionRequestsServiceImpl.actionOf(request));
		// asked by what is no agent (a step of a process with no model): a request of the process
		block.setProcessRequest(isOfAProcess(request));
		block.setOnlyAnswered(true);
		block.setMandatory(request.isAwaited());
		block.setOwner(request.getOwner());
		block.setNetworkCode(request.getNetworkCode());
		block.setConversationCode(request.getConversationCode());
		block.setConversationAccessible(
				requests.isAccessible(requests.sessionOf(request.getConversationCode()), username, administrator));
		block.setSuspendedAt(request.getRequestedAt());
		block.setHumanInTheLoopProcessTreatment(true);
		final WaitingConditionView condition = new WaitingConditionView();
		condition.setConditionId(request.getCode());
		condition.setConditionType(ClarificationConditionTransportTranslator.ID);
		condition.setStatement(questionOf(request));
		condition.setHumanInTheLoopProcessTreatment(true);
		condition.setTarget(request.getTarget());
		block.setConditions(new ArrayList<WaitingConditionView>(List.of(condition)));
		return block;
	}

	private static String questionOf(GActionRequest request) {
		return (request.getAskedBy() != null
				? "Action requested by " + request.getAskedBy() + (request.isAwaited() ? ", which waits for it" : "")
				: "Action requested by the agents") + ", not performed yet: "
				+ ActionRequestsServiceImpl.actionOf(request) + ". Operation " + request.getCode();
	}

	@Override
	public Optional<HumanInTheLoopRequestView> requestOf(String blockCode, String username, boolean administrator) {
		final GActionRequest request = requests.waitingOne(blockCode, username, administrator).orElse(null);
		if (request == null) {
			return Optional.empty();
		}
		final GUserChatSession session = requests.sessionOf(request.getConversationCode());
		final boolean accessible = requests.isAccessible(session, username, administrator);
		final HumanInTheLoopRequestView view = new HumanInTheLoopRequestView();
		view.setBlockCode(request.getCode());
		view.setConversationCode(request.getConversationCode());
		view.setConversationAccessible(accessible);
		view.setConversationDescription(accessible ? session.getDescription() : null);
		view.setNetworkCode(request.getNetworkCode());
		view.setSuspendedAt(request.getRequestedAt());
		final NetworkOfAgentsSuspendedState state = new NetworkOfAgentsSuspendedState();
		state.setNetworkOfAgentsBlockId(request.getCode());
		state.setConditions(new ArrayList<AgentSuspendedWaitingConditionDto>(List.of(questionAbout(request))));
		view.setState(state);
		return Optional.of(view);
	}

	/** The question as the answer form reads the one of a call that waits. */
	private AgentSuspendedWaitingConditionDto questionAbout(GActionRequest request) {
		final ToolCallConfirmationOptions options = new ToolCallConfirmationOptions();
		options.setToolName(request.getToolName());
		options.setArguments(request.getToolInput());
		options.setAttributes(request.getAttributes());
		options.setQuestion(questionOf(request));
		options.setOptions(new ArrayList<ClarificationOption>(List.of(
				ClarificationOption.of(ToolCallConfirmationOptions.ALLOW, "The platform performs it now"),
				ClarificationOption.of(ToolCallConfirmationOptions.DENY, "Nothing is called"))));
		options.setCustomAnswerAllowed(true);
		final AgentSuspendedWaitingCondition<ClarificationAnswer, ClarificationOptions> condition = new AgentSuspendedWaitingCondition<ClarificationAnswer, ClarificationOptions>(
				ClarificationAnswer.class, options.getQuestion(), null, null, true, ClarificationOptions.class, options);
		final AgentSuspendedWaitingConditionDto dto = questions.translate(condition);
		dto.setConditionId(request.getCode());
		dto.setConditionType(ClarificationConditionTransportTranslator.ID);
		dto.setTarget(request.getTarget());
		dto.setHumanInTheLoopProcessTreatment(true);
		dto.getAttributes().put(IS_ACTION_REQUEST, true);
		dto.getAttributes().put(IS_AWAITED, request.isAwaited());
		return dto;
	}

	@Override
	public Optional<HumanInTheLoopAnswerAck> answer(String blockCode, NetworkOfAgentsSuspendedStateReaction reaction,
			String requestId, String username, boolean administrator) {
		if (requests.find(blockCode).isEmpty()) {
			return Optional.empty();
		}
		final AgentSuspendedWaitingConditionReactionDto given = reaction != null && reaction.getReactions() != null
				&& reaction.getReactions().size() == 1 ? reaction.getReactions().get(0) : null;
		final LinkedHashMap<String, Object> attributes = given != null ? attributesOf(given)
				: new LinkedHashMap<String, Object>();
		final Object option = attributes.get(ClarificationConditionTransportTranslator.CHOSEN_OPTION);
		final boolean allowed = ToolCallConfirmationOptions.ALLOW.equals(option);
		if (!allowed && !ToolCallConfirmationOptions.DENY.equals(option)
				|| given.getConditionId() != null && !blockCode.equals(given.getConditionId())) {
			return Optional.of(HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, NOT_AN_ANSWER));
		}
		final Object message = attributes.get(ClarificationConditionTransportTranslator.CUSTOM_EXPLANATION);
		return Optional.of(switch (requests.decide(blockCode, allowed, message != null ? message.toString() : null,
				requestId, username, administrator)) {
		case TAKEN, TAKEN_BEFORE -> HumanInTheLoopAnswerAck.of(blockCode, Outcome.ANSWERED,
				allowed ? PERFORMING : REFUSED);
		case NOT_THE_USERS -> HumanInTheLoopAnswerAck.of(blockCode, Outcome.REFUSED, NOT_THE_USERS);
		case NOT_WAITING -> HumanInTheLoopAnswerAck.of(blockCode, Outcome.NOT_FOUND, NOT_WAITING);
		});
	}

	private static LinkedHashMap<String, Object> attributesOf(AgentSuspendedWaitingConditionReactionDto given) {
		final LinkedHashMap<String, Object> attributes = new LinkedHashMap<String, Object>();
		if (given.getAttributes() != null) {
			attributes.putAll(given.getAttributes());
		}
		return given.getClarificationAttributes() != null ? given.getClarificationAttributes().mergeInto(attributes)
				: attributes;
	}

	/** Whether no agent asked for it: something of a process did, which says so in {@code askedBy}. */
	static boolean isOfAProcess(GActionRequest request) {
		return request != null && request.getAskedBy() != null && !request.getAskedBy().isBlank()
				&& (request.getAgentName() == null || request.getAgentName().isBlank());
	}
}
