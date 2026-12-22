/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.agent.chat.service.impl.AgenticLoopPureChatReactiveAgentServiceImpl;
import ai.gebo.llms.agent.standard.services.ChatRuntimeDataQueryAdapterAgentService;

/**
 * The configuration architect is a config monster pipeline over a hidden network
 * shaped as the standard agentic loop: the chat input adapter feeding one agent.
 */
public class OssConfigurationArchitectConfigurationTest {
	private final OssConfigurationArchitectConfiguration configuration = new OssConfigurationArchitectConfiguration();

	@Test
	public void thePipelineGoesToTheHiddenNetwork() {
		final IConfigurationMonsterPipeline pipeline = configuration.ossConfigurationArchitectPipeline();
		final List<GAgentsNetwork> networks = configuration.ossConfigurationArchitectNetworkDataSource()
				.getConfigurations();

		assertEquals(OssConfigurationArchitectPipeline.OSS_CONFIGURATION_ARCHITECT_PIPELINE,
				pipeline.getPipelineId());
		assertEquals(1, networks.size());
		final GAgentsNetwork network = networks.get(0);
		assertEquals(pipeline.getAgentsNetworkCode(), network.getCode());
		assertTrue(network.getHidden(), "neither listed nor copied in the administration screens");
		assertEquals(1, pipeline.getUIMenu(null).size(), "the agentic chat alone");
	}

	@Test
	public void theNetworkIsTheInputAdapterFeedingASingleLoopAgent() {
		final GAgentsNetwork network = OssConfigurationArchitectConfiguration.createNetwork();
		final GAgentConfig agentConfig = OssConfigurationArchitectConfiguration.createAgentConfig();

		assertEquals(2, network.getAgents().size());
		final AgentNetworkParticipant input = network.getAgents().get(0);
		final AgentNetworkParticipant agent = network.getAgents().get(1);
		assertEquals(ChatRuntimeDataQueryAdapterAgentService.CHAT_RUNTIME_DATA_QUERY_ADAPTER,
				input.getAgentConfigCode());
		assertTrue(input.isInputNode());
		assertFalse(input.isOutputNode());
		assertEquals(List.of(agent.getNetworkAgentName()), input.getCommunicationList());
		assertEquals(agentConfig.getCode(), agent.getAgentConfigCode());
		assertTrue(agent.isOutputNode());
		assertTrue(agent.isController());
		assertTrue(agent.getCommunicationList().isEmpty());
		assertEquals(AgenticLoopPureChatReactiveAgentServiceImpl.AGENTIC_LOOP_PURE_CHAT_NETWORK_AGENT_SERVICE,
				agentConfig.getAgentServiceId());
		assertEquals(ChatModelsUses.ARCHITECT, agentConfig.getUseChatModelWithUse());
	}
}
