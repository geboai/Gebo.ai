/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/ 
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.architecture.architect.agents.configmonster;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.architect.agents.configmonster.controllers.ConfigMonsterController;
import ai.gebo.architecture.architect.agents.configmonster.model.ConfigMonsterPipelineInfo;
import ai.gebo.architecture.architect.agents.configmonster.services.ConfigMonsterPipelines;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;

/** The config monster pipelines are offered once the chat model they run on is configured. */
class ConfigMonsterControllerTest {

	record Declared(String getPipelineId, String getTitle, String getSubtitle, String getAgentsNetworkCode)
			implements IConfigurationMonsterPipeline {
	}

	private final ConfigMonsterPipelines pipelines = mock(ConfigMonsterPipelines.class);
	private final IGChatModelRuntimeConfigurationDao chatModelsDao = mock(IGChatModelRuntimeConfigurationDao.class);
	private final ConfigMonsterController controller = new ConfigMonsterController(pipelines, null, chatModelsDao,
			null, null);

	private void declared() {
		when(pipelines.getPipelines())
				.thenReturn(List.of(new Declared("models", "Set up the models", "Say what you need.", "MODELS_NETWORK")));
	}

	@Test
	void theDeclaredPipelinesAreOfferedWhenTheirChatModelIsConfigured() {
		declared();
		when(chatModelsDao.findByUsesOrGetDefault(ChatModelsUses.ARCHITECT))
				.thenReturn(mock(IGConfigurableChatModel.class));

		final List<ConfigMonsterPipelineInfo> offered = controller.getConfigMonsterPipelines();

		assertEquals(1, offered.size());
		assertEquals("models", offered.get(0).getPipelineId());
		assertEquals("Set up the models", offered.get(0).getTitle());
		assertEquals("Say what you need.", offered.get(0).getSubtitle());
	}

	@Test
	void noneIsOfferedUntilAChatModelIsConfiguredForThem() {
		declared();
		when(chatModelsDao.findByUsesOrGetDefault(ChatModelsUses.ARCHITECT)).thenReturn(null);

		assertTrue(controller.getConfigMonsterPipelines().isEmpty(),
				"with no model to run on, the application shows no config monster");
	}
}
