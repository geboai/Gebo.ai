/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.steps;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.services.IAgentsNetworkDao;
import ai.gebo.architecture.agents.services.IGAgentsNetworkServiceFactory;
import ai.gebo.architecture.architect.agents.configmonster.ConfigMonsterConstants;
import ai.gebo.architecture.architect.agents.configmonster.services.ConfigMonsterPipelines;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.agent.chat.service.IGReactiveChatAgentsNetworkService;
import ai.gebo.llms.agent.chat.service.impl.ReactiveChatAgentsNetworkStreamingOutputChatPipelineService;
import ai.gebo.llms.agent.standard.services.GConversationAgentsSessionFactory;
import ai.gebo.llms.agent.standard.services.GNetworkEnvironmentBuilder;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatException;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineExecutionRuntimeData;
import ai.gebo.llms.chat.pipelines.service.ChatPipelineException;
import ai.gebo.llms.chat.pipelines.service.ISinkUIEmitter;
import ai.gebo.security.services.IGSecurityService;
import reactor.core.publisher.Flux;

/**
 * The streaming responder of every config monster pipeline: the network of agents the
 * pipeline of the run names, streamed as any chat network is. It answers the
 * administrators only, whichever endpoint the request came through.
 */
public class ConfigMonsterNetworkStreamingStepService
		extends ReactiveChatAgentsNetworkStreamingOutputChatPipelineService {
	static final String ADMINISTRATORS_ONLY = "The config monster answers the administrators only";
	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigMonsterNetworkStreamingStepService.class);
	private final ConfigMonsterPipelines pipelines;
	private final IAgentsNetworkDao networks;
	private final IGSecurityService securityService;

	public ConfigMonsterNetworkStreamingStepService(
			IGAgentsNetworkServiceFactory<String, GeboChatMessageEnvelope, IGReactiveChatAgentsNetworkService> factory,
			ConfigMonsterPipelines pipelines, IAgentsNetworkDao networks, IGSecurityService securityService,
			IGChatSessionLifeCycleService lifeCycleService, GNetworkEnvironmentBuilder environmentBuilder,
			GConversationAgentsSessionFactory conversationMemory) {
		this(ConfigMonsterConstants.CONFIG_MONSTER_NETWORK_STREAMING_STEP, factory, pipelines, networks, securityService,
				lifeCycleService, environmentBuilder, conversationMemory);
	}

	protected ConfigMonsterNetworkStreamingStepService(String stepId,
			IGAgentsNetworkServiceFactory<String, GeboChatMessageEnvelope, IGReactiveChatAgentsNetworkService> factory,
			ConfigMonsterPipelines pipelines, IAgentsNetworkDao networks, IGSecurityService securityService,
			IGChatSessionLifeCycleService lifeCycleService, GNetworkEnvironmentBuilder environmentBuilder,
			GConversationAgentsSessionFactory conversationMemory) {
		// no data source and no pipeline type: the network is the one the pipeline names
		super(factory, null, lifeCycleService, stepId, null, null, environmentBuilder, conversationMemory);
		this.pipelines = pipelines;
		this.networks = networks;
		this.securityService = securityService;
	}

	@Override
	public Flux<GeboChatMessageEnvelope> execute(ChatPipelineExecutionRuntimeData runtimeData,
			ISinkUIEmitter sinkUIEmitter, IGConfigurableChatModel chatModel, IGConfigurableChatModel serviceModel)
			throws ChatPipelineException, LLMConfigException, GeboChatException, IOException {
		if (!securityService.isCurrentUserAdmin()) {
			LOGGER.warn("Config monster pipeline:{} refused to a user who is not an administrator",
					runtimeData.getPipelineCode());
			throw new SecurityException(ADMINISTRATORS_ONLY);
		}
		return super.execute(runtimeData, sinkUIEmitter, chatModel, serviceModel);
	}

	/** The network of agents the pipeline of the run names. */
	@Override
	protected GAgentsNetwork chooseNetwork(ChatPipelineExecutionRuntimeData runtimeData) throws ChatPipelineException {
		final IConfigurationMonsterPipeline pipeline = pipelines.getPipeline(runtimeData.getPipelineCode());
		final GAgentsNetwork network = networks.findByCode(pipeline.getAgentsNetworkCode());
		if (network == null) {
			throw new ChatPipelineException("The config monster pipeline " + pipeline.getPipelineId()
					+ " names a network of agents that does not exist: " + pipeline.getAgentsNetworkCode());
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Config monster pipeline:" + pipeline.getPipelineId() + " runs network:" + network.getCode());
		}
		return network;
	}
}
