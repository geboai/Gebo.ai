/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.steps;

import ai.gebo.architecture.agents.services.IAgentsNetworkDao;
import ai.gebo.architecture.agents.services.IGAgentsNetworkServiceFactory;
import ai.gebo.architecture.architect.agents.configmonster.ConfigMonsterConstants;
import ai.gebo.architecture.architect.agents.configmonster.services.ConfigMonsterPipelines;
import ai.gebo.llms.agent.chat.service.IGReactiveChatAgentsNetworkService;
import ai.gebo.llms.agent.chat.service.impl.NetworkRespawnPlanner;
import ai.gebo.llms.agent.standard.services.GConversationAgentsSessionFactory;
import ai.gebo.llms.agent.standard.services.GNetworkEnvironmentBuilder;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineExecutionRuntimeData;
import ai.gebo.llms.chat.pipelines.service.ChatPipelineException;
import ai.gebo.security.services.IGSecurityService;

/**
 * The config monster's respawner: the suspended network of the conversation, for
 * example one that asked the administrator to fill in an entity, respawned with the
 * answer (see {@link NetworkRespawnPlanner}); for the administrators only, as the
 * streaming step.
 */
public class ConfigMonsterNetworkRespawnStepService extends ConfigMonsterNetworkStreamingStepService {
	private final NetworkRespawnPlanner planner;

	public ConfigMonsterNetworkRespawnStepService(
			IGAgentsNetworkServiceFactory<String, GeboChatMessageEnvelope, IGReactiveChatAgentsNetworkService> factory,
			ConfigMonsterPipelines pipelines, IAgentsNetworkDao networks, IGSecurityService securityService,
			IGChatSessionLifeCycleService lifeCycleService, GNetworkEnvironmentBuilder environmentBuilder,
			GConversationAgentsSessionFactory conversationMemory, NetworkRespawnPlanner planner) {
		super(ConfigMonsterConstants.CONFIG_MONSTER_NETWORK_RESPAWN_STEP, factory, pipelines, networks, securityService,
				lifeCycleService, environmentBuilder, conversationMemory);
		this.planner = planner;
	}

	@Override
	protected RunPlan planRun(ChatPipelineExecutionRuntimeData runtimeData) throws ChatPipelineException {
		return planner.planRespawn(runtimeData);
	}
}
