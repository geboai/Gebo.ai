package ai.gebo.architecture.agents.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.architecture.agents.actions.IActionRequestsRegistry;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.model.RuntimeAgentInfos;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.security.services.ReactiveIdentityUtil;
import lombok.RequiredArgsConstructor;
import lombok.Getter;

@RequiredArgsConstructor
@Getter
public abstract class GAbstractAgentsNetworkServiceFactory<InputType, OutputType, ServiceType extends IGAgentsNetworkService>
		implements IGAgentsNetworkServiceFactory<InputType, OutputType, ServiceType> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GAbstractAgentsNetworkServiceFactory.class);
	private static final String NO_OUTPUT_NODES_COHERENT_WITH_OUTPUT_TYPE = "No output nodes coherent with outputType ";
	private static final String NO_INPUT_NODES_COHERENT_WITH_INPUT_TYPE = "No input nodes coherent with inputType ";
	private static final String THIS_NETWORK_NULL_AGENTS_OR_IS_NULL = "This network null agents or is null";
	private static final String THIS_NETWORK_HAS_ZERO_AGENTS = "This network has ZERO agents";
	protected final String id;
	protected final String description;
	protected final Class<ServiceType> serviceType;
	protected final IGRuntimeBinder runtimeBinder;
	/** Tells the type of the conditions of a suspended run, for the services built; null keeps none. */
	private volatile IWaitingConditionTypeResolver conditionTypeResolver;

	@Autowired(required = false)
	public void setConditionTypeResolver(IWaitingConditionTypeResolver conditionTypeResolver) {
		this.conditionTypeResolver = conditionTypeResolver;
	}

	public IWaitingConditionTypeResolver getConditionTypeResolver() {
		return conditionTypeResolver;
	}

	/** Tells when the conditions of a suspended run stop waiting, for the services built; null gives none. */
	private volatile IWaitingConditionExpiryPolicy conditionExpiryPolicy;

	@Autowired(required = false)
	public void setConditionExpiryPolicy(IWaitingConditionExpiryPolicy conditionExpiryPolicy) {
		this.conditionExpiryPolicy = conditionExpiryPolicy;
	}

	public IWaitingConditionExpiryPolicy getConditionExpiryPolicy() {
		return conditionExpiryPolicy;
	}

	/** Says who the human in the loop requests of a suspended run are waited from, for the services built. */
	private volatile IWaitingConditionTargetPolicy conditionTargetPolicy;

	@Autowired(required = false)
	public void setConditionTargetPolicy(IWaitingConditionTargetPolicy conditionTargetPolicy) {
		this.conditionTargetPolicy = conditionTargetPolicy;
	}

	public IWaitingConditionTargetPolicy getConditionTargetPolicy() {
		return conditionTargetPolicy;
	}

	/** Where the agents of the services built file the actions decided and performed later. */
	private volatile IActionRequestsRegistry actionRequestsRegistry;

	@Autowired(required = false)
	public void setActionRequestsRegistry(IActionRequestsRegistry actionRequestsRegistry) {
		this.actionRequestsRegistry = actionRequestsRegistry;
	}

	public IActionRequestsRegistry getActionRequestsRegistry() {
		return actionRequestsRegistry;
	}

	/** Gives a built service what this factory was given for its suspended runs. */
	protected void equipForSuspensions(GAbstractAgentsNetworkService<?, ?> built) {
		built.setConditionTypeResolver(getConditionTypeResolver());
		built.setConditionExpiryPolicy(getConditionExpiryPolicy());
		built.setConditionTargetPolicy(getConditionTargetPolicy());
		built.setActionRequestsRegistry(getActionRequestsRegistry());
	}

	@Override
	public boolean canHandle(Class<IGAgentsNetworkService> agentNetworkService) {
		final boolean handled = agentNetworkService.isAssignableFrom(serviceType)
				&& serviceType.isAssignableFrom(agentNetworkService);
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("canHandle(" + agentNetworkService.getName() + ") factory id:" + getId() + " serviceType:"
					+ serviceType.getName() + " -> " + handled);
		}
		return handled;
	}

	@Override
	public ServiceType create(GAgentsNetwork network, INotificationSink notificationSink, Class<InputType> inputType,
			Class<OutputType> outputType, ReactiveIdentityUtil runAs) throws NetworkOfAgentsException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin create(...) network service factory id:" + getId() + " network code:"
					+ (network != null ? network.getCode() : null) + " inputType:"
					+ (inputType != null ? inputType.getName() : null) + " outputType:"
					+ (outputType != null ? outputType.getName() : null));
		}
		if (network != null && network.getAgents() != null) {
			if (network.getAgents().isEmpty())
				throw new NetworkOfAgentsException(THIS_NETWORK_HAS_ZERO_AGENTS);
		} else
			throw new NetworkOfAgentsException(THIS_NETWORK_NULL_AGENTS_OR_IS_NULL);
		Map<String, RuntimeAgentInfos> agentsCache = new HashMap<String, RuntimeAgentInfos>();
		List<RuntimeAgentInfos> inputNode = new ArrayList<RuntimeAgentInfos>(),
				outputNode = new ArrayList<RuntimeAgentInfos>();
		for (AgentNetworkParticipant agent : network.getAgents()) {
			RuntimeAgentInfos agentInfos = this.createRuntimeAgentInfos(network, agent);
			agentsCache.put(agent.getNetworkAgentName(), agentInfos);
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("Network participant:" + agent.getNetworkAgentName() + " inputNode:" + agent.isInputNode()
						+ " outputNode:" + agent.isOutputNode() + " communicationList:" + agent.getCommunicationList());
			}
			if (agent.isInputNode()) {
				inputNode.add(agentInfos);
			}
			if (agent.isOutputNode()) {
				outputNode.add(agentInfos);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Allocated " + agentsCache.size() + " runtime agent(s); inputNodes:" + inputNode.size()
					+ " outputNodes:" + outputNode.size());
		}
		// at least one input node must be coherent with the inputType
		inputNode.stream().filter(x -> x.getService().getInputType().isAssignableFrom(inputType)).findFirst()
				.orElseThrow(() -> new NetworkOfAgentsException(
						NO_INPUT_NODES_COHERENT_WITH_INPUT_TYPE + inputType.getName()));
		// at least one input node must be coherent with the outputType
		outputNode.stream().filter(x -> outputType.isAssignableFrom(x.getService().getOutputType())).findFirst()
				.orElseThrow(() -> new NetworkOfAgentsException(
						NO_OUTPUT_NODES_COHERENT_WITH_OUTPUT_TYPE + outputType.getName()));

		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End create(...) network service factory id:" + getId() + " network code:" + network.getCode()
					+ " input/output node types validated, building the network service");
		}
		return createAgentsNetworkService(network, notificationSink, inputType, outputType, runAs, agentsCache);
	}

	protected abstract ServiceType createAgentsNetworkService(GAgentsNetwork network,
			INotificationSink notificationSink, Class<InputType> inputType, Class<OutputType> outputType,
			ReactiveIdentityUtil runAs, Map<String, RuntimeAgentInfos> agentsCache) throws NetworkOfAgentsException;

	/**
	 * The configuration this participant runs on: the one its code names, carrying
	 * what the participant adds to it in this network. Only the tool sources the
	 * participant mounts on top of its configuration's own
	 * ({@link AgentNetworkParticipant#getAdditionalToolSources()}) are added, and
	 * only onto the instance of this run: the configuration service answers every
	 * lookup with its own object, so the same agent in another network, or in a
	 * chat, is unaffected.
	 */
	protected GAgentConfig configurationOf(AgentNetworkParticipant agent) throws NetworkOfAgentsException {
		IAgentConfigDao agentConfigDao = runtimeBinder.getImplementationOf(IAgentConfigDao.class);
		GAgentConfig config = agentConfigDao.findByCode(agent.getAgentConfigCode());
		if (config == null)
			throw new NetworkOfAgentsException(
					"The agent config code:" + agent.getAgentConfigCode() + " does not exist");
		List<String> addedByTheNetwork = agent.getAdditionalToolSources();
		if (addedByTheNetwork != null && !addedByTheNetwork.isEmpty()) {
			List<String> mounted = new ArrayList<String>(
					config.getAdditionalToolSources() != null ? config.getAdditionalToolSources() : List.of());
			for (String sourceId : addedByTheNetwork) {
				if (sourceId != null && !sourceId.isBlank() && !mounted.contains(sourceId)) {
					mounted.add(sourceId);
				}
			}
			config.setAdditionalToolSources(mounted);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Participant:" + agent.getNetworkAgentName() + " mounts the tool source(s) "
						+ addedByTheNetwork + " on its agent config code:" + config.getCode()
						+ " for this network only");
			}
		}
		return config;
	}

	protected RuntimeAgentInfos createRuntimeAgentInfos(GAgentsNetwork network, AgentNetworkParticipant agent)
			throws NetworkOfAgentsException {
		IGAgentServiceRuntimeDao agentServiceRuntimeDao = runtimeBinder
				.getImplementationOf(IGAgentServiceRuntimeDao.class);
		GAgentConfig config = configurationOf(agent);
		IGGenericAgentService service = agentServiceRuntimeDao.findByCode(config.getAgentServiceId());
		if (service instanceof IGNetworkAgentService networkService) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Resolved runtime agent for participant:" + agent.getNetworkAgentName()
						+ " agentConfigCode:" + agent.getAgentConfigCode() + " serviceId:" + config.getAgentServiceId());
			}
			return new RuntimeAgentInfos(networkService, config, agent, 0, 0);
		} else
			throw new NetworkOfAgentsException(
					"The service with code:" + config.getAgentServiceId() + " is not an IGAgentsNetworkService");

	}

}
