/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import java.security.SecureRandom;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.actions.ActionRequestFiling;
import ai.gebo.architecture.agents.actions.ActionRequestState;
import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import ai.gebo.architecture.agents.actions.IActionRequestsRegistry;
import ai.gebo.architecture.agents.conditionevents.model.ConditionResponder;
import ai.gebo.architecture.agents.conditionevents.services.IConditionRespondersAuthorization;
import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.architecture.agents.services.IWaitingConditionTargetPolicy;
import ai.gebo.architecture.ai.files.GConversationFile;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.service.ToolCallAttributes;
import ai.gebo.architecture.multithreading.IGeboThreadManager;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;

/**
 * The action requests: filed by the agents, decided on by whoever may answer a human in
 * the loop request of the same conversation, performed by the platform once allowed, and
 * read by the agents with their operation identifier.
 */
@Service
public class ActionRequestsServiceImpl implements IActionRequestsRegistry, IActionRequestsService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ActionRequestsServiceImpl.class);
	/** The letters and digits nobody takes one for another. */
	private static final String ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
	private static final String PREFIX = "OP-";
	private static final int LENGTH = 10;
	private static final int LISTED = 100;
	/** Past this an action still being performed is the one of an instance that went down. */
	static final long INTERRUPTED_AFTER_MILLIS = 60 * 60 * 1000L;
	static final String INTERRUPTED = "The platform stopped while it was performing it: whether the called system did"
			+ " it is not known, and has to be verified there";
	private static final SecureRandom RANDOM = new SecureRandom();
	private final IActionRequestsStore store;
	private final ActionRequestPerformer performer;
	private final ActionRequestsNotifier notifier;
	private final GUserChatSessionRepository sessions;
	private final IConditionRespondersAuthorization responders;
	private final ObjectProvider<IWaitingConditionTargetPolicy> targets;
	private final Executor performing;
	private final Clock clock;

	@Autowired
	public ActionRequestsServiceImpl(IActionRequestsStore store, ActionRequestPerformer performer,
			ActionRequestsNotifier notifier, GUserChatSessionRepository sessions,
			IConditionRespondersAuthorization responders, ObjectProvider<IWaitingConditionTargetPolicy> targets,
			ObjectProvider<IGeboThreadManager> threads) {
		this(store, performer, notifier, sessions, responders, targets, task -> {
			final IGeboThreadManager manager = threads.getIfAvailable();
			final Executor executor = manager != null ? manager.getExecutorService() : null;
			(executor != null ? executor : (Executor) Runnable::run).execute(task);
		}, Clock.systemUTC());
	}

	ActionRequestsServiceImpl(IActionRequestsStore store, ActionRequestPerformer performer,
			ActionRequestsNotifier notifier, GUserChatSessionRepository sessions,
			IConditionRespondersAuthorization responders, ObjectProvider<IWaitingConditionTargetPolicy> targets,
			Executor performing, Clock clock) {
		this.store = store;
		this.performer = performer;
		this.notifier = notifier;
		this.sessions = sessions;
		this.responders = responders;
		this.targets = targets;
		this.performing = performing;
		this.clock = clock;
	}

	// ---- for the agents ---------------------------------------------------------

	@Override
	public boolean canFile(String conversationCode) {
		final GUserChatSession session = sessionOf(conversationCode);
		return session != null && session.getUsername() != null && !session.getUsername().isBlank();
	}

	@Override
	public synchronized Filed file(ActionRequestFiling filing) {
		final GActionRequest before = filedBefore(filing);
		if (before != null) {
			return new Filed(stateOf(before), true);
		}
		final GUserChatSession session = sessionOf(filing.conversationCode());
		if (session == null || session.getUsername() == null) {
			throw new IllegalStateException("An action request needs the conversation it is asked in");
		}
		final Date now = new Date(clock.millis());
		final GActionRequest request = new GActionRequest();
		request.setConversationCode(filing.conversationCode());
		request.setOwner(session.getUsername());
		request.setRunCode(filing.runCode());
		request.setNetworkCode(filing.networkCode());
		request.setAgentName(filing.agentName());
		request.setAskedBy(filing.askedBy());
		request.setAwaited(filing.awaited());
		request.setToolName(filing.toolName());
		request.setToolInput(filing.toolInput());
		request.setAttributes(new ArrayList<ToolCallAttribute>(
				filing.attributes() != null ? filing.attributes() : List.of()));
		request.setRequestedAt(now);
		request.setDateCreated(now);
		request.setDateModified(now);
		request.setDescription(actionOf(request));
		request.setTarget(targetOf(filing));
		do {
			request.setCode(newOperationId());
		} while (!store.insert(request));
		LOGGER.info("Action request " + request.getCode() + " of conversation:" + request.getConversationCode()
				+ " filed by " + (request.getAskedBy() != null ? request.getAskedBy() : "agent:" + request.getAgentName())
				+ " for the tool:" + request.getToolName());
		notifier.requested(request, actionOf(request));
		return new Filed(stateOf(request), false);
	}

	/** Who decides: who the filing names, else who the requests of the conversation are waited from. */
	private ConditionTarget targetOf(ActionRequestFiling filing) {
		if (filing.target() != null && filing.target().isSet()) {
			return filing.target();
		}
		final IWaitingConditionTargetPolicy policy = targets.getIfAvailable();
		return policy != null ? policy.targetOf(filing.conversationCode()) : null;
	}

	@Override
	public boolean withdraw(String conversationCode, String operationId) {
		final GActionRequest request = store.find(operationId).orElse(null);
		if (request == null || !Objects.equals(conversationCode, request.getConversationCode())
				|| !store.withdraw(operationId)) {
			return false;
		}
		LOGGER.info("Action request " + operationId + " taken back by what asked for it");
		notifier.withdrawn(request);
		return true;
	}

	@Override
	public boolean waitFrom(String conversationCode, String operationId, ConditionTarget people, boolean beside) {
		if (people == null || !people.isSet()) {
			return false;
		}
		final GActionRequest request = store.find(operationId).orElse(null);
		if (request == null || !Objects.equals(conversationCode, request.getConversationCode())
				|| request.getStatus() != ActionRequestStatus.WAITING) {
			return false;
		}
		ConditionTarget target = people.copy();
		if (beside) {
			// who it named, or, when it named nobody, who the agents work for: nobody loses the request
			target = request.getTarget() != null && request.getTarget().isSet() ? request.getTarget().with(people)
					: ConditionTarget.of(request.getOwner() != null ? List.of(request.getOwner()) : List.of(), List.of(),
							List.of()).with(people);
		}
		final GActionRequest changed = store.waitFrom(operationId, target, new Date(clock.millis())).orElse(null);
		if (changed == null) {
			return false;
		}
		LOGGER.info("Action request " + operationId + " is waited from " + target.label() + " now"
				+ (beside ? "" : ", in the place of who it was waited from"));
		// who was told and decides no more is told no more; who decides now is told
		notifier.withdrawn(request);
		notifier.requested(changed, actionOf(changed));
		return true;
	}

	/** The request the same run filed for the same call, unless it did not succeed. */
	private GActionRequest filedBefore(ActionRequestFiling filing) {
		if (filing.runCode() == null) {
			return null;
		}
		return store.ofRun(filing.conversationCode(), filing.runCode(), filing.toolName()).stream()
				.filter(x -> x.getStatus() != ActionRequestStatus.FAILED && isSameCall(x, filing)).findFirst()
				.orElse(null);
	}

	/** By what is called and with what, so that arguments written in another order are the same call. */
	private static boolean isSameCall(GActionRequest request, ActionRequestFiling filing) {
		return Objects.equals(request.getToolInput(), filing.toolInput())
				|| valuesOf(request.getAttributes()).equals(valuesOf(filing.attributes()));
	}

	private static Map<String, String> valuesOf(List<ToolCallAttribute> attributes) {
		final Map<String, String> values = new HashMap<String, String>();
		for (ToolCallAttribute attribute : attributes != null ? attributes : List.<ToolCallAttribute>of()) {
			values.put(attribute.getKind() + ":" + attribute.getAttribute(), attribute.getValue());
		}
		return values;
	}

	private static String newOperationId() {
		final StringBuilder id = new StringBuilder(PREFIX);
		for (int i = 0; i < LENGTH; i++) {
			id.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
		}
		return id.toString();
	}

	@Override
	public List<ActionRequestState> ofConversation(String conversationCode) {
		return settled(store.ofConversation(conversationCode)).stream().map(ActionRequestsServiceImpl::stateOf).toList();
	}

	@Override
	public List<ActionRequestState> read(String conversationCode, Collection<String> operationIds) {
		final Set<String> asked = new LinkedHashSet<String>();
		for (String id : operationIds) {
			asked.add(id.strip().toUpperCase(Locale.ROOT));
		}
		final GUserChatSession session = sessionOf(conversationCode);
		final String owner = session != null ? session.getUsername() : null;
		final Map<String, GActionRequest> found = new HashMap<String, GActionRequest>();
		for (GActionRequest request : settled(store.findAll(asked))) {
			if (conversationCode.equals(request.getConversationCode())
					|| owner != null && owner.equals(request.getOwner())) {
				found.put(request.getCode(), request);
			}
		}
		return asked.stream().map(found::get).filter(Objects::nonNull).map(ActionRequestsServiceImpl::stateOf).toList();
	}

	private static ActionRequestState stateOf(GActionRequest request) {
		return new ActionRequestState(request.getCode(), actionOf(request), request.getStatus(),
				request.getRequestedAt(), request.getDecidedBy(), request.getDecidedAt(), request.getMessage(),
				request.getResult(), request.getFiles() != null ? List.copyOf(request.getFiles()) : List.of());
	}

	/** What it does, in a line. */
	static String actionOf(GActionRequest request) {
		return ToolCallAttributes.lineOf(request.getToolName(), request.getAttributes());
	}

	// ---- for the people ---------------------------------------------------------

	@Override
	public List<GActionRequest> waitingFor(String username) {
		if (username == null || username.isBlank()) {
			return List.of();
		}
		return store.waiting().stream()
				.filter(x -> username.equals(x.getOwner()) || mayDecide(x, username, false)).toList();
	}

	@Override
	public List<GActionRequest> allWaiting() {
		return store.waiting();
	}

	@Override
	public Optional<GActionRequest> waitingOne(String operationId, String username, boolean administrator) {
		return store.find(operationId)
				.filter(x -> x.getStatus() == ActionRequestStatus.WAITING && mayDecide(x, username, administrator));
	}

	/** Whoever may answer a human in the loop request of the conversation; its owner also once it is gone. */
	private boolean mayDecide(GActionRequest request, String username, boolean administrator) {
		final GUserChatSession session = sessionOf(request.getConversationCode());
		if (session == null && (request.getTarget() == null || !request.getTarget().isSet())) {
			return administrator || username != null && username.equals(request.getOwner());
		}
		return responders.mayAnswer(request.getTarget(), session, ConditionResponder.person(username, administrator));
	}

	@Override
	public Decision decide(String operationId, boolean allowed, String message, String decisionId, String username,
			boolean administrator) {
		final GActionRequest request = store.find(operationId).orElse(null);
		if (request == null) {
			return Decision.NOT_WAITING;
		}
		if (!mayDecide(request, username, administrator)) {
			return Decision.NOT_THE_USERS;
		}
		final String written = message != null && !message.isBlank() ? message.strip() : null;
		final GActionRequest decided = store
				.decide(operationId, allowed ? ActionRequestStatus.PERFORMING : ActionRequestStatus.REFUSED, username,
						new Date(clock.millis()), written, decisionId)
				.orElse(null);
		if (decided == null) {
			final GActionRequest now = store.find(operationId).orElse(request);
			return decisionId != null && decisionId.equals(now.getDecisionId()) ? Decision.TAKEN_BEFORE
					: Decision.NOT_WAITING;
		}
		LOGGER.info("Action request " + operationId + " " + (allowed ? "allowed" : "refused") + " by " + username);
		if (allowed) {
			performing.execute(() -> perform(decided));
		} else {
			performer.refused(decided);
			notifier.settled(decided, actionOf(decided));
		}
		return Decision.TAKEN;
	}

	private void perform(GActionRequest request) {
		final ActionRequestPerformer.Outcome outcome = performer.perform(request);
		request.setFiles(new ArrayList<GConversationFile>(outcome.files()));
		ended(request, outcome.performed(), outcome.result());
	}

	private void ended(GActionRequest request, boolean performed, String result) {
		final Date now = new Date(clock.millis());
		request.setStatus(performed ? ActionRequestStatus.PERFORMED : ActionRequestStatus.FAILED);
		request.setResult(result);
		request.setPerformedAt(now);
		request.setDateModified(now);
		store.save(request);
		LOGGER.info("Action request " + request.getCode() + (performed ? " performed" : " did not succeed"));
		notifier.settled(request, actionOf(request));
	}

	/** The requests as they are: the ones an instance that went down was performing did not succeed. */
	private List<GActionRequest> settled(List<GActionRequest> requests) {
		for (GActionRequest request : requests) {
			if (request.getStatus() == ActionRequestStatus.PERFORMING && request.getDecidedAt() != null
					&& clock.millis() - request.getDecidedAt().getTime() > INTERRUPTED_AFTER_MILLIS) {
				ended(request, false, INTERRUPTED);
			}
		}
		return requests;
	}

	@Override
	public List<ActionRequestView> decidedOf(String username) {
		return username == null || username.isBlank() ? List.of()
				: settled(store.decided(username, LISTED)).stream().map(x -> viewOf(x, username, false)).toList();
	}

	@Override
	public List<ActionRequestView> allDecided() {
		return settled(store.decided(null, LISTED)).stream().map(x -> viewOf(x, null, true)).toList();
	}

	@Override
	public List<ActionRequestView> ofConversation(String conversationCode, String username, boolean administrator) {
		final GUserChatSession session = sessionOf(conversationCode);
		if (session == null
				|| !responders.mayAnswer(null, session, ConditionResponder.person(username, administrator))) {
			return List.of();
		}
		return settled(store.ofConversation(conversationCode)).stream().map(x -> viewOf(x, username, administrator))
				.toList();
	}

	private ActionRequestView viewOf(GActionRequest request, String username, boolean administrator) {
		final GUserChatSession session = sessionOf(request.getConversationCode());
		final ActionRequestView view = new ActionRequestView();
		view.setOperationId(request.getCode());
		view.setStatus(request.getStatus());
		view.setAction(actionOf(request));
		view.setToolName(request.getToolName());
		view.setAttributes(request.getAttributes());
		view.setOwner(request.getOwner());
		view.setNetworkCode(request.getNetworkCode());
		view.setAskedBy(request.getAskedBy());
		view.setAwaited(request.isAwaited());
		view.setConversationCode(request.getConversationCode());
		view.setConversationAccessible(isAccessible(session, username, administrator));
		view.setDecidable(request.getStatus() == ActionRequestStatus.WAITING
				&& mayDecide(request, username, administrator));
		view.setRequestedAt(request.getRequestedAt());
		view.setDecidedBy(request.getDecidedBy());
		view.setDecidedAt(request.getDecidedAt());
		view.setMessage(request.getMessage());
		view.setResult(request.getResult());
		view.setPerformedAt(request.getPerformedAt());
		return view;
	}

	/** Whether the conversation is still there and the user may open it. */
	boolean isAccessible(GUserChatSession session, String username, boolean administrator) {
		return session != null
				&& responders.mayAnswer(null, session, ConditionResponder.person(username, administrator));
	}

	Optional<GActionRequest> find(String operationId) {
		return store.find(operationId);
	}

	GUserChatSession sessionOf(String conversationCode) {
		return conversationCode != null ? sessions.findById(conversationCode).orElse(null) : null;
	}
}
