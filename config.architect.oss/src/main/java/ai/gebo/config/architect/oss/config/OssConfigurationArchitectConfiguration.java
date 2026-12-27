/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.services.IDynamicAgentsNetworkDataSource;
import ai.gebo.architecture.agents.services.IGDynamicAgentConfigDataSource;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.config.architect.oss.agents.OssConfigurationArchitectAgentService;
import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.agent.chat.service.impl.GReactiveChatAgentsNetworkServiceFactoryImpl;
import ai.gebo.llms.agent.standard.services.ChatRuntimeDataQueryAdapterAgentService;
import ai.gebo.llms.agent.standardlibraries.UserQuestionsLibrarySource;

/**
 * The main configuration architect of the community version: its admin-level
 * pipeline ({@link OssConfigurationArchitectPipeline}), which the administrators
 * choose to be helped in the configuration of the platform, over its own hidden
 * network of agents.
 * <p>
 * The network has the shape of the standard agentic loop
 * ({@link ai.gebo.llms.agent.standard.config.AgenticLoopAgentsInitialization}): the
 * chat input adapter feeding a single agent that works in a loop with its tools,
 * controller and output node of the network. The agent runs its own service
 * ({@link OssConfigurationArchitectAgentService}), the pure chat agentic loop (the
 * config monster conversations having no chat profile and so no knowledge base)
 * that is told, at each iteration, the configuration of the platform as it is then.
 * <p>
 * As every config monster assistant, the agent runs on the system architect model
 * ({@link ChatModelsUses#ARCHITECT}) and its configuration tools are written inline in
 * its configuration ({@code GAgentConfig.inlineTools}), so that no other agent, chat or
 * catalogue has them.
 * <p>
 * The agent's main loop prompt is its own, hidden
 * ({@link OssConfigurationArchitectPromptsLibraryConfig#OSS_CONFIGURATION_ARCHITECT_AGENT_PROMPT}).
 * Skeleton: no inline tool is declared yet; the agent can only ask the administrator
 * questions (user questions library).
 */
@Configuration
public class OssConfigurationArchitectConfiguration {
	private static final Logger LOGGER = LoggerFactory.getLogger(OssConfigurationArchitectConfiguration.class);
	/** The hidden network every request of the pipeline is handed to. */
	public static final String OSS_CONFIGURATION_ARCHITECT_NETWORK = "OSS_CONFIGURATION_ARCHITECT_NETWORK";
	/** The configuration of the single agent of the network. */
	public static final String OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG = "ossConfigurationArchitectAgent";
	/** The loop runs inside the agent: the limit is its cycles, as in the standard agentic loop. */
	public static final int MAX_LOOP_ITERATION = 5;
	private static final String AGENT_ROLE = "CONFIGURATION_ARCHITECT_AGENT";
	private static final String AGENT_DESCRIPTION = "Single agent helping the administrator to configure the platform";
	private static final String NETWORK_DESCRIPTION = "Main configuration architect of the platform";
	private static final String NETWORK_SCENARIO = "A single agent helps the administrator to configure the platform:"
			+ " it operates the available tools as many times as needed and decides by itself when the work is done.";

	@Bean
	public IGDynamicAgentConfigDataSource ossConfigurationArchitectAgentConfigDataSource() {
		return IGDynamicAgentConfigDataSource.of(createAgentConfig());
	}

	@Bean
	public IDynamicAgentsNetworkDataSource ossConfigurationArchitectNetworkDataSource() {
		final GAgentsNetwork network = createNetwork();
		return () -> List.of(network);
	}

	@Bean
	public IConfigurationMonsterPipeline ossConfigurationArchitectPipeline() {
		return new OssConfigurationArchitectPipeline();
	}

	/** The single agent of the network, working in a loop on the configuration architect's own service. */
	static GAgentConfig createAgentConfig() {
		final GAgentConfig config = new GAgentConfig();
		config.setCode(OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG);
		config.setDescription(AGENT_DESCRIPTION);
		config.setAgentServiceId(
				OssConfigurationArchitectAgentService.OSS_CONFIGURATION_ARCHITECT_AGENT_SERVICE);
		config.setMainLoopPromptUseCode(OssConfigurationArchitectPromptsLibraryConfig.OSS_CONFIGURATION_ARCHITECT_AGENT_PROMPT);
		config.setAgentRoleCode(AGENT_ROLE);
		config.setAccessibleToAll(true);
		// the system architect model, else the default chat model
		config.setUseChatModelWithUse(ChatModelsUses.ARCHITECT);
		// the agent may ask the administrator a question the work waits for: the tools
		// are mounted only on the agents naming their library
		config.setLibraryTypeIds(List.of(UserQuestionsLibrarySource.TYPE_ID));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Declaring the configuration architect agent config code:" + config.getCode() + " service:"
					+ config.getAgentServiceId() + " on prompt use:" + config.getMainLoopPromptUseCode()
					+ " model use:" + config.getUseChatModelWithUse() + " libraries:" + config.getLibraryTypeIds());
		}
		return config;
	}

	/** The hidden network: the chat input adapter feeding the single agent, its controller and output node. */
	static GAgentsNetwork createNetwork() {
		final GAgentsNetwork network = new GAgentsNetwork();
		network.setCode(OSS_CONFIGURATION_ARCHITECT_NETWORK);
		network.setDescription(NETWORK_DESCRIPTION);
		network.setScenarioDescription(NETWORK_SCENARIO);
		// neither listed nor copied in the administration screens
		network.setHidden(true);
		network.setReadOnly(true);
		network.setAccessibleToAll(true);
		network.setAgentsNetworkServiceFactoryId(
				GReactiveChatAgentsNetworkServiceFactoryImpl.REACTIVE_CHAT_AGENTS_NETWORK);
		network.setMaxLoopIteration(MAX_LOOP_ITERATION);
		final AgentNetworkParticipant input = new AgentNetworkParticipant();
		input.setAgentConfigCode(ChatRuntimeDataQueryAdapterAgentService.CHAT_RUNTIME_DATA_QUERY_ADAPTER);
		input.setInputNode(true);
		input.setOutputNode(false);
		final AgentNetworkParticipant agent = new AgentNetworkParticipant();
		agent.setAgentConfigCode(OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG);
		agent.setInputNode(false);
		agent.setOutputNode(true);
		agent.setController(true);
		input.setCommunicationList(List.of(agent.getNetworkAgentName()));
		agent.setCommunicationList(List.of());
		network.setAgents(List.of(input, agent));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Created the configuration architect network code:" + network.getCode() + " hidden:"
					+ network.getHidden() + " input:" + input.getNetworkAgentName() + " -> agent:"
					+ agent.getNetworkAgentName());
		}
		return network;
	}
}
