/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.architecture.agents.services.IAgentsNetworkDao;
import ai.gebo.architecture.agents.services.IGAgentsNetworkServiceFactoryRepositoryPattern;
import ai.gebo.architecture.architect.agents.configmonster.services.ConfigMonsterPipelines;
import ai.gebo.architecture.architect.agents.configmonster.steps.ConfigMonsterNetworkRespawnStepService;
import ai.gebo.architecture.architect.agents.configmonster.steps.ConfigMonsterNetworkStreamingStepService;
import ai.gebo.llms.agent.chat.service.IGReactiveChatAgentsNetworkService;
import ai.gebo.llms.agent.chat.service.impl.NetworkRespawnPlanner;
import ai.gebo.llms.agent.standard.services.GConversationAgentsSessionFactory;
import ai.gebo.llms.agent.standard.services.GNetworkEnvironmentBuilder;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.security.services.IGSecurityService;

/** The network steps the config monster pipelines share: the streaming one and the respawner. */
@Configuration
public class ConfigMonsterStepsConfiguration {

	@Bean
	public ConfigMonsterNetworkStreamingStepService configMonsterNetworkStreamingStep(
			IGAgentsNetworkServiceFactoryRepositoryPattern agentsNetworkServiceFactory, ConfigMonsterPipelines pipelines,
			IAgentsNetworkDao networks, IGSecurityService securityService, IGChatSessionLifeCycleService lifeCycleService,
			GNetworkEnvironmentBuilder environmentBuilder, GConversationAgentsSessionFactory conversationMemory) {
		return new ConfigMonsterNetworkStreamingStepService(
				agentsNetworkServiceFactory.getFactory(IGReactiveChatAgentsNetworkService.class), pipelines, networks,
				securityService, lifeCycleService, environmentBuilder, conversationMemory);
	}

	@Bean
	public ConfigMonsterNetworkRespawnStepService configMonsterNetworkRespawnStep(
			IGAgentsNetworkServiceFactoryRepositoryPattern agentsNetworkServiceFactory, ConfigMonsterPipelines pipelines,
			IAgentsNetworkDao networks, IGSecurityService securityService, IGChatSessionLifeCycleService lifeCycleService,
			GNetworkEnvironmentBuilder environmentBuilder, GConversationAgentsSessionFactory conversationMemory,
			NetworkRespawnPlanner planner) {
		return new ConfigMonsterNetworkRespawnStepService(
				agentsNetworkServiceFactory.getFactory(IGReactiveChatAgentsNetworkService.class), pipelines, networks,
				securityService, lifeCycleService, environmentBuilder, conversationMemory, planner);
	}
}
