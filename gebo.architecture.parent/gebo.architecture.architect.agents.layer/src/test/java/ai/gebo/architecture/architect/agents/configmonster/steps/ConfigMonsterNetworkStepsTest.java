/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.services.IAgentsNetworkDao;
import ai.gebo.architecture.agents.services.IGAgentsNetworkServiceFactory;
import ai.gebo.architecture.architect.agents.configmonster.ConfigMonsterConstants;
import ai.gebo.architecture.architect.agents.configmonster.services.ConfigMonsterPipelines;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.llms.agent.chat.service.IGReactiveChatAgentsNetworkService;
import ai.gebo.llms.agent.chat.service.impl.NetworkRespawnPlanner;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineExecutionRuntimeData;
import ai.gebo.llms.chat.pipelines.model.RoutingDecision;
import ai.gebo.llms.chat.pipelines.service.ChatPipelineException;
import ai.gebo.security.services.IGSecurityService;

/** Pins who the network steps answer, and which network they run. */
class ConfigMonsterNetworkStepsTest {
	@SuppressWarnings("unchecked")
	private final IGAgentsNetworkServiceFactory<String, GeboChatMessageEnvelope, IGReactiveChatAgentsNetworkService> factory = mock(
			IGAgentsNetworkServiceFactory.class);
	private final ConfigMonsterPipelines pipelines = mock(ConfigMonsterPipelines.class);
	private final IAgentsNetworkDao networks = mock(IAgentsNetworkDao.class);
	private final IGSecurityService security = mock(IGSecurityService.class);
	private final NetworkRespawnPlanner planner = mock(NetworkRespawnPlanner.class);
	private final ChatPipelineExecutionRuntimeData run = mock(ChatPipelineExecutionRuntimeData.class);
	private final ConfigMonsterNetworkStreamingStepService streaming = new ConfigMonsterNetworkStreamingStepService(
			factory, pipelines, networks, security, mock(IGChatSessionLifeCycleService.class), null, null);
	private final ConfigMonsterNetworkRespawnStepService respawn = new ConfigMonsterNetworkRespawnStepService(factory,
			pipelines, networks, security, mock(IGChatSessionLifeCycleService.class), null, null, planner);

	@BeforeEach
	void aRunOfADeclaredPipeline() {
		final IConfigurationMonsterPipeline pipeline = mock(IConfigurationMonsterPipeline.class);
		when(pipeline.getPipelineId()).thenReturn("models");
		when(pipeline.getAgentsNetworkCode()).thenReturn("MODELS_NETWORK");
		when(pipelines.getPipeline("models")).thenReturn(pipeline);
		when(run.getPipelineCode()).thenReturn("models");
	}

	@Test
	void whoIsNotAnAdministratorIsRefusedBeforeAnythingRuns() {
		when(security.isCurrentUserAdmin()).thenReturn(false);

		assertThrows(SecurityException.class, () -> streaming.execute(run, null, null, null));
		assertThrows(SecurityException.class, () -> respawn.execute(run, null, null, null));
		verifyNoInteractions(networks, planner);
	}

	@Test
	void theNetworkOfThePipelineRuns() throws Exception {
		final GAgentsNetwork network = new GAgentsNetwork();
		when(networks.findByCode("MODELS_NETWORK")).thenReturn(network);

		assertSame(network, streaming.chooseNetwork(run));
	}

	@Test
	void aNetworkThatDoesNotExistIsSaid() {
		final ChatPipelineException refused = assertThrows(ChatPipelineException.class,
				() -> streaming.chooseNetwork(run));

		assertEquals("The config monster pipeline models names a network of agents that does not exist: MODELS_NETWORK",
				refused.getMessage());
	}

	@Test
	void theRespawnIsPlannedOnTheSuspendedBlock() throws Exception {
		respawn.planRun(run);

		verify(planner).planRespawn(any());
		assertEquals(ConfigMonsterConstants.CONFIG_MONSTER_NETWORK_RESPAWN_STEP, respawn.getStepId());
	}

	@Test
	void everyRequestIsRoutedToTheNetworkWhateverItAsksFor() {
		final GeboChatRequest request = new GeboChatRequest();
		request.setChatPipelineProcessId("RAG_LLM_RESPONSE");
		when(run.getCurrentRequest()).thenReturn(request);

		final RoutingDecision decision = new ConfigMonsterRoutingStepService().execute(run, null, null, null);

		assertEquals(List.of(ConfigMonsterConstants.CONFIG_MONSTER_NETWORK_STREAMING_STEP), decision.getFutureRoute());
		assertEquals(ConfigMonsterConstants.CONFIG_MONSTER_AGENTIC_ANSWER, decision.getPipelineRouterDecisionCode());
	}
}
