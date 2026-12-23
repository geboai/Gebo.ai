/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.agents.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.architecture.agents.actions.ActionRequestsOfTheRun;
import ai.gebo.architecture.agents.actions.IActionRequestsRegistry;
import ai.gebo.architecture.agents.model.AgentPrivateSessionContext;
import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.model.AgentsCollaborationSessionContext;
import ai.gebo.architecture.agents.model.AgentsExchangeMessage;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.AgentRuntimeState;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.ExchangeMessageRecord;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.FrozenDeliveries;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.SharedState;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.SuspendedAgentState;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.WaitingCondition;
import ai.gebo.architecture.agents.model.RuntimeAgentInfos;
import ai.gebo.architecture.agents.model.WaitingConditionDropReason;
import ai.gebo.architecture.agents.repository.GNetworkOfAgentsSuspensionRepository;
import ai.gebo.llms.abstraction.layer.model.GChatRunInfo;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.model.RequestContextType;

/**
 * The suspension handler of one run that keeps the cut in Mongo (see
 * {@link GNetworkOfAgentsSuspension}): one instance per run, since the
 * suspension state is the run's. The cut is consolidated in memory as the
 * handler is told it, from the first agent asking to suspend the run to the
 * shared state saved last, and written as one block when the network declares
 * the run finished; a run nobody asked to suspend writes nothing. A block that
 * cannot be written fails the run that was suspending: a suspension whose state
 * is lost must not look taken.
 * <p>
 * On a respawn the handler is given the block the run comes from and the
 * conditions resolved for it: the respawned agents ask it for theirs, and a
 * block this run suspends into says which block it was respawned from.
 * <p>
 * A block is bound to the conversation and the request of the run, and a
 * conversation holds one open block at most: writing a block drops the open ones
 * of its conversation.
 * <p>
 * The agents of a run call it from their own threads, a group of them at a time;
 * the handler is synchronized, so the cut is consistent whoever adds to it.
 */
public class GMongoNetworkOfAgentsSuspensionHandler implements IGNetworkOfAgentsSuspensionHandler {
	private static final Logger LOGGER = LoggerFactory.getLogger(GMongoNetworkOfAgentsSuspensionHandler.class);
	static final String NOT_INITIALIZED = "The suspension handler was not initialized for a network";
	static final String SAVE_FAILED = "The suspension of the run of network could not be saved: ";

	private final GNetworkOfAgentsSuspensionRepository repository;
	/** Tells the type of a condition, kept with it; null keeps none, as before. */
	private final IWaitingConditionTypeResolver conditionTypeResolver;
	/** Tells when a condition stops waiting, kept with it; null gives it no expiry. */
	private final IWaitingConditionExpiryPolicy expiryPolicy;
	/** Who a human in the loop request is waited from; null leaves it to the usual answerers. */
	private final IWaitingConditionTargetPolicy targetPolicy;
	/** Where the action requests are filed; null where there are none. */
	private final IActionRequestsRegistry actionRequests;
	private volatile GAgentsNetwork network = null;
	/** Whether the run is watched by nobody, from its request; a watched run otherwise. */
	private volatile boolean unwatched = false;
	/** What the request of the run says of who can be asked; a respawn keeps it non interactive. */
	private volatile RequestContextType requestContextType = RequestContextType.CHAT;
	/** The input the network was given, part of the cut. */
	private volatile Object networkInput = null;
	/** The conversation and the request of the run, from its request context; null outside a chat. */
	private volatile String conversationCode = null;
	private volatile String requestId = null;
	/** The request the run began with, which a respawn keeps: it tells the run apart. */
	private volatile String startedByRequestId = null;
	/** The rules the run was started with, from its request context: kept with the cut. */
	private volatile List<String> rulesOfTheRun = List.of();
	private volatile boolean suspensionState = false;
	/** The cut, consolidated from the first agent asking to suspend the run. */
	private GNetworkOfAgentsSuspension suspension = null;
	/** The conditions the suspended agents wait for, as they gave them. */
	private final List<AgentSuspendedWaitingCondition> conditions = new ArrayList<AgentSuspendedWaitingCondition>();
	/** On a respawn: the block the run comes from and the conditions resolved, by agent name. */
	private String respawnedFromSuspensionCode = null;
	private final Map<String, List<AgentSuspendedWaitingCondition>> resolvedConditionsByAgent = new HashMap<String, List<AgentSuspendedWaitingCondition>>();
	/**
	 * The turns that asked and are not over yet. A turn runs on one thread, which
	 * tells it from another turn of the same agent in a parallel group.
	 */
	private final Set<String> askedInTheirTurn = new HashSet<String>();

	public GMongoNetworkOfAgentsSuspensionHandler(GNetworkOfAgentsSuspensionRepository repository) {
		this(repository, null);
	}

	public GMongoNetworkOfAgentsSuspensionHandler(GNetworkOfAgentsSuspensionRepository repository,
			IWaitingConditionTypeResolver conditionTypeResolver) {
		this(repository, conditionTypeResolver, null);
	}

	public GMongoNetworkOfAgentsSuspensionHandler(GNetworkOfAgentsSuspensionRepository repository,
			IWaitingConditionTypeResolver conditionTypeResolver, IWaitingConditionExpiryPolicy expiryPolicy) {
		this(repository, conditionTypeResolver, expiryPolicy, null);
	}

	public GMongoNetworkOfAgentsSuspensionHandler(GNetworkOfAgentsSuspensionRepository repository,
			IWaitingConditionTypeResolver conditionTypeResolver, IWaitingConditionExpiryPolicy expiryPolicy,
			IWaitingConditionTargetPolicy targetPolicy) {
		this(repository, conditionTypeResolver, expiryPolicy, targetPolicy, null);
	}

	public GMongoNetworkOfAgentsSuspensionHandler(GNetworkOfAgentsSuspensionRepository repository,
			IWaitingConditionTypeResolver conditionTypeResolver, IWaitingConditionExpiryPolicy expiryPolicy,
			IWaitingConditionTargetPolicy targetPolicy, IActionRequestsRegistry actionRequests) {
		this.actionRequests = actionRequests;
		this.repository = repository;
		this.conditionTypeResolver = conditionTypeResolver;
		this.expiryPolicy = expiryPolicy;
		this.targetPolicy = targetPolicy;
	}

	/**
	 * Gives a human in the loop request who it is waited from, when the policy names
	 * somebody and the tool that asked did not. One that cannot be told is left to the
	 * usual answerers.
	 */
	private void targetOf(AgentSuspendedWaitingCondition condition) {
		if (condition == null || targetPolicy == null || !condition.isHumanInTheLoopProcessTreatment()
				|| condition.getTarget() != null && condition.getTarget().isSet()) {
			return;
		}
		try {
			condition.setTarget(targetPolicy.targetOf(conversationCode));
		} catch (RuntimeException notTold) {
			LOGGER.warn("Who condition:" + condition.getSuspendedConditionId()
					+ " is waited from could not be told: it is left to the usual answerers", notTold);
		}
	}

	@Override
	public RequestContextType getRequestContextType() {
		return requestContextType;
	}

	@Override
	public boolean canAskAPerson() {
		return conversationCode != null;
	}

	@Override
	public ActionRequestsOfTheRun getActionRequestsOf(AgentNetworkParticipant participant) {
		return actionRequests != null && conversationCode != null
				? new ActionRequestsOfTheRun(actionRequests, conversationCode, startedByRequestId,
						network != null ? network.getCode() : null,
						participant != null ? participant.getNetworkAgentName() : null)
				: null;
	}

	/**
	 * Gives the condition its expiry, when the policy has one for it: the tool's
	 * own stays, else the agent's configuration or the platform's default decides.
	 * An expiry that cannot be told leaves the condition waiting for good.
	 */
	private void expiryOf(GAgentConfig agentConfig, AgentSuspendedWaitingCondition condition) {
		if (condition == null || expiryPolicy == null) {
			return;
		}
		try {
			condition.setExpiry(expiryPolicy.expiryOf(condition.getExpiry(),
					agentConfig != null ? agentConfig.getConditionsExpiry() : null, new Date()));
		} catch (RuntimeException notTold) {
			LOGGER.warn("The expiry of condition:" + condition.getSuspendedConditionId()
					+ " could not be told: it waits for good", notTold);
		}
	}

	/**
	 * Gives the condition its type, unless it has one: it is kept with the condition,
	 * so that the answer is read by the translator the question is shown with. A
	 * type that cannot be told leaves the condition to be read by its kind.
	 */
	private void typeOf(AgentSuspendedWaitingCondition condition) {
		if (condition == null || condition.getConditionType() != null || conditionTypeResolver == null) {
			return;
		}
		try {
			condition.setConditionType(conditionTypeResolver.typeOf(condition));
		} catch (RuntimeException notTold) {
			LOGGER.warn("The type of condition:" + condition.getSuspendedConditionId()
					+ " could not be told: it is read by its kind", notTold);
		}
	}

	@Override
	public synchronized void initialize(GAgentsNetwork agentsNetwork, Object networkInput,
			IChatRequestContext chatRequestContext) throws AgentException {
		if (agentsNetwork == null) {
			throw new AgentException(NOT_INITIALIZED);
		}
		this.network = agentsNetwork;
		this.networkInput = networkInput;
		this.conversationCode = chatRequestContext != null ? chatRequestContext.getSessionID() : null;
		this.requestId = chatRequestContext != null ? chatRequestContext.getRequestID() : null;
		this.startedByRequestId = this.requestId;
		final GChatRunInfo run = chatRequestContext != null ? chatRequestContext.getRunInfo() : null;
		this.unwatched = run != null && !run.isAttended();
		this.requestContextType = RequestContextType.orChat(run != null ? run.contextType() : null);
		final List<String> ofTheRun = chatRequestContext != null ? chatRequestContext.getRulesOfThisRun() : null;
		this.rulesOfTheRun = ofTheRun != null ? List.copyOf(ofTheRun) : List.of();
		this.suspensionState = false;
		this.suspension = null;
		this.conditions.clear();
		this.askedInTheirTurn.clear();
		this.respawnedFromSuspensionCode = null;
		this.resolvedConditionsByAgent.clear();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Suspension handler initialized for network:" + agentsNetwork.getCode() + " conversation:"
					+ conversationCode + " request:" + requestId);
		}
	}

	@Override
	public synchronized void respawnFrom(GNetworkOfAgentsSuspension suspension,
			Map<String, List<AgentSuspendedWaitingCondition>> resolvedConditionsByAgent) throws AgentException {
		this.respawnedFromSuspensionCode = suspension != null ? suspension.getCode() : null;
		if (suspension != null) {
			this.startedByRequestId = suspension.getStartedByRequestId() != null ? suspension.getStartedByRequestId()
					: suspension.getRequestId();
		}
		if (suspension != null && suspension.getRequestContextType() == RequestContextType.NON_INTERACTIVE_SERVICE) {
			// answered by a person, and still the run of a service that nobody follows
			this.requestContextType = RequestContextType.NON_INTERACTIVE_SERVICE;
		}
		this.resolvedConditionsByAgent.clear();
		if (resolvedConditionsByAgent != null) {
			this.resolvedConditionsByAgent.putAll(resolvedConditionsByAgent);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Suspension handler of network:" + (network != null ? network.getCode() : null)
					+ " respawns from suspension:" + respawnedFromSuspensionCode + " with "
					+ this.resolvedConditionsByAgent.size() + " resolved condition(s) for agent(s): "
					+ this.resolvedConditionsByAgent.keySet());
		}
	}

	@Override
	public List<AgentSuspendedWaitingCondition> takeResolvedConditionsOf(AgentNetworkParticipant participant) {
		final String name = participant != null ? participant.getNetworkAgentName() : null;
		if (name == null) {
			return List.of();
		}
		synchronized (this) {
			final List<AgentSuspendedWaitingCondition> resolved = resolvedConditionsByAgent.remove(name);
			return resolved != null ? resolved : List.of();
		}
	}

	@Override
	public synchronized void enterSuspensionState(GAgentsNetwork agentsNetwork, GAgentConfig agentConfig,
			AgentNetworkParticipant participant, AgentPrivateSessionContext privateContext,
			AgentSuspendedWaitingCondition waitForCondition) throws AgentException {
		typeOf(waitForCondition);
		expiryOf(agentConfig, waitForCondition);
		targetOf(waitForCondition);
		final GNetworkOfAgentsSuspension cut = cutOf(agentsNetwork, privateContext);
		if (!suspensionState) {
			cut.setSuspendedAt(new Date());
			suspensionState = true;
			if (LOGGER.isInfoEnabled()) {
				LOGGER.info("Network:" + cut.getNetworkCode() + " is being suspended, asked by agent:"
						+ (participant != null ? participant.getNetworkAgentName() : null) + " suspension:"
						+ cut.getCode());
			}
		}
		// one entry per agent: asking again adds to what the agent waits for
		final String name = participant != null ? participant.getNetworkAgentName() : null;
		final SuspendedAgentState asked = entryOf(cut, name);
		if (asked == null) {
			cut.getSuspendedAgents().add(SuspendedAgentState.of(agentConfig, participant, privateContext, waitForCondition));
		} else if (waitForCondition != null) {
			asked.getWaitingConditions().add(WaitingCondition.of(waitForCondition));
		}
		if (name != null) {
			askedInTheirTurn.add(turnOf(name));
		}
		if (waitForCondition != null) {
			conditions.add(waitForCondition);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent:" + (participant != null ? participant.getNetworkAgentName() : null)
					+ " suspended waiting for:"
					+ (waitForCondition != null ? waitForCondition.getWaitingConditionStatement() : null)
					+ " in suspension:" + cut.getCode());
		}
	}

	@Override
	public synchronized void setSuspendedAgentTurn(AgentNetworkParticipant participant,
			AgentsExchangeMessage inputMessage, int contributionNr) throws AgentException {
		if (!suspensionState || suspension == null || participant == null) {
			return;
		}
		final String name = participant.getNetworkAgentName();
		final SuspendedAgentState asked = entryOf(suspension, name);
		if (asked == null || !askedInTheirTurn.remove(turnOf(name))) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Agent:" + name + " did not ask to suspend the run: its turn is not kept");
			}
			return;
		}
		if (asked.getInputMessage() != null) {
			// the agent asked in another turn too, on another message of a parallel group:
			// its entry is re-executed on the first one, and this one is delivered after it,
			// the agent knowing the answers by then
			suspension.getFrozenDeliveries().add(FrozenDeliveries.of(asked.getAgentConfig(), participant, null,
					List.<AgentsExchangeMessage<?>>of(inputMessage)));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Agent:" + name + " asked to suspend the run in a further turn, " + contributionNr
						+ ": the message it was executing is frozen");
			}
			return;
		}
		asked.setInputMessage(ExchangeMessageRecord.of(inputMessage));
		asked.setContributionNr(contributionNr);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent:" + name + " asked to suspend the run in turn " + contributionNr
					+ ": the message it was executing is kept for the respawn");
		}
	}

	/** The turn the agent is executing on this thread. */
	private static String turnOf(String name) {
		return name + "@" + Thread.currentThread().threadId();
	}

	/** The entry of the agent in the cut; null when it did not ask, or it has no name to tell it by. */
	private static SuspendedAgentState entryOf(GNetworkOfAgentsSuspension cut, String name) {
		if (name == null) {
			return null;
		}
		for (SuspendedAgentState state : cut.getSuspendedAgents()) {
			if (state.getParticipant() != null && name.equals(state.getParticipant().getNetworkAgentName())) {
				return state;
			}
		}
		return null;
	}

	@Override
	public synchronized void setSuspendingMessagesNotYetDelivered(GAgentsNetwork agentsNetwork,
			GAgentConfig agentConfig, AgentNetworkParticipant participant, AgentPrivateSessionContext privateContext,
			List<AgentsExchangeMessage> messages) throws AgentException {
		if (!suspensionState) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No agent asked to suspend the run: nothing is frozen");
			}
			return;
		}
		final GNetworkOfAgentsSuspension cut = cutOf(agentsNetwork, privateContext);
		final List<AgentsExchangeMessage<?>> frozen = new ArrayList<AgentsExchangeMessage<?>>();
		if (messages != null) {
			for (AgentsExchangeMessage message : messages) {
				frozen.add(message);
			}
		}
		cut.getFrozenDeliveries().add(FrozenDeliveries.of(agentConfig, participant, privateContext, frozen));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Frozen " + frozen.size() + " undelivered message(s) produced by agent:"
					+ (participant != null ? participant.getNetworkAgentName() : null) + " in suspension:"
					+ cut.getCode());
		}
	}

	@Override
	public synchronized void setSuspendingAgentsRuntimeState(List<RuntimeAgentInfos> agentsRuntime)
			throws AgentException {
		if (!suspensionState) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No agent asked to suspend the run: the agents' runtime is not kept");
			}
			return;
		}
		final GNetworkOfAgentsSuspension cut = cutOf(network, null);
		cut.getAgentsRuntime().clear();
		if (agentsRuntime != null) {
			for (RuntimeAgentInfos runtime : agentsRuntime) {
				final AgentRuntimeState state = AgentRuntimeState.of(runtime);
				if (state != null) {
					cut.getAgentsRuntime().add(state);
				}
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Kept the runtime of " + cut.getAgentsRuntime().size() + " agent(s) in suspension:"
					+ cut.getCode());
		}
	}

	@Override
	public boolean isSuspensionState() {
		return suspensionState;
	}

	@Override
	public synchronized void setSuspendingNetworkOfAgentsSharedState(AgentsCollaborationSessionContext sharedContext)
			throws AgentException {
		if (!suspensionState) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No agent asked to suspend the run: the shared state is not kept");
			}
			return;
		}
		final GNetworkOfAgentsSuspension cut = cutOf(network, null);
		if (sharedContext != null) {
			cut.setCollaborationSessionId(sharedContext.getId());
		}
		cut.setSharedState(SharedState.of(sharedContext));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Kept the shared state of session:" + (sharedContext != null ? sharedContext.getId() : null)
					+ " with " + (cut.getSharedState() != null ? cut.getSharedState().getContributions().size() : 0)
					+ " contribution(s) in suspension:" + cut.getCode());
		}
	}

	/**
	 * Writes the cut as one block, when an agent asked to suspend the run; nothing
	 * otherwise. A block that cannot be written fails with an
	 * {@link IllegalStateException}, since this is the only write and the run must
	 * not look suspended: the network treats it as the failure of the run.
	 */
	@Override
	public synchronized void networkExecutionFinished() {
		if (!suspensionState || suspension == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The run of network:" + (network != null ? network.getCode() : null)
						+ " finished without suspension: nothing kept");
			}
			return;
		}
		suspension.setFinishedAt(new Date());
		suspension.setDateModified(suspension.getFinishedAt());
		suspension.setUnwatched(unwatched);
		suspension.setRequestContextType(requestContextType);
		suspension.setEarliestExpiryAt(suspension.earliestExpiryOfConditions());
		try {
			dropOpenBlocksOf(suspension.getConversationCode(), suspension.getCode());
			repository.save(suspension);
		} catch (RuntimeException e) {
			LOGGER.error(SAVE_FAILED + suspension.getNetworkCode() + " suspension:" + suspension.getCode()
					+ "; values the mapping may not write: " + SuspensionBlockDiagnostics.foreignValues(suspension), e);
			throw new IllegalStateException(SAVE_FAILED + suspension.getNetworkCode(), e);
		}
		if (LOGGER.isInfoEnabled()) {
			LOGGER.info("Network:" + suspension.getNetworkCode() + " suspended, suspension:" + suspension.getCode()
					+ " saved with " + suspension.getSuspendedAgents().size() + " suspended agent(s), "
					+ suspension.getFrozenDeliveries().size() + " frozen deliver(y/ies)"
					+ (respawnedFromSuspensionCode != null ? ", respawned from:" + respawnedFromSuspensionCode : ""));
		}
	}

	/**
	 * A conversation holds one open block at most: the ones still open when a new
	 * block of the same conversation is written are dropped, the respawn of the
	 * block they belonged to being the one that led here, or a run that went on
	 * without them.
	 */
	private void dropOpenBlocksOf(String conversationCode, String exceptCode) {
		if (conversationCode == null) {
			return;
		}
		for (GNetworkOfAgentsSuspension open : repository
				.findByConversationCodeAndRespawnedAtIsNullAndDroppedAtIsNull(conversationCode)) {
			if (open == null || open.getCode() == null || open.getCode().equals(exceptCode)) {
				continue;
			}
			open.setDroppedAt(new Date());
			open.setDroppedReason(WaitingConditionDropReason.SUSPENDED_AGAIN);
			open.setDateModified(open.getDroppedAt());
			repository.save(open);
			if (LOGGER.isInfoEnabled()) {
				LOGGER.info("Suspension:" + open.getCode() + " of conversation:" + conversationCode
						+ " dropped: the conversation suspended again into suspension:" + exceptCode);
			}
		}
	}

	@Override
	public synchronized List<AgentSuspendedWaitingCondition> suspensionConditions() {
		return List.copyOf(conditions);
	}

	@Override
	public synchronized String suspensionId() {
		return suspension != null ? suspension.getCode() : null;
	}

	/**
	 * The cut, opened at the first call that adds to it: for the network given, or
	 * the one this handler was initialized for.
	 */
	private GNetworkOfAgentsSuspension cutOf(GAgentsNetwork agentsNetwork, AgentPrivateSessionContext privateContext)
			throws AgentException {
		final GAgentsNetwork of = agentsNetwork != null ? agentsNetwork : network;
		if (of == null) {
			throw new AgentException(NOT_INITIALIZED);
		}
		if (suspension == null) {
			suspension = new GNetworkOfAgentsSuspension();
			suspension.setCode(UUID.randomUUID().toString());
			suspension.setDateCreated(new Date());
			suspension.setNetworkCode(of.getCode());
			suspension.setNetwork(of);
			suspension.setNetworkInput(networkInput);
			suspension.setNetworkInputClass(networkInput != null ? networkInput.getClass().getName() : null);
			suspension.setConversationCode(conversationCode);
			suspension.setRequestId(requestId);
			suspension.setStartedByRequestId(startedByRequestId);
			suspension.setRulesOfTheRun(rulesOfTheRun.isEmpty() ? null : new ArrayList<String>(rulesOfTheRun));
			suspension.setRespawnedFromSuspensionCode(respawnedFromSuspensionCode);
			suspension.setDescription("Suspension of the run of network: " + of.getCode());
		}
		if (suspension.getCollaborationSessionId() == null && privateContext != null) {
			suspension.setCollaborationSessionId(privateContext.getCollaborationContextId());
		}
		return suspension;
	}
}
