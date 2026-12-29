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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.architect.agents.configmonster.services.ConfigMonsterPipelines;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.llms.chat.pipelines.config.ChatPipelinesConfiguration;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineConfiguration;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.llms.chat.pipelines.model.ui.PipelineChatMenu;

/** Pins that declaring a bean is all it takes: a hidden pipeline, by the shared steps. */
class ConfigMonsterPipelinesTest {

	record Declared(String getPipelineId, String getTitle, String getAgentsNetworkCode)
			implements IConfigurationMonsterPipeline {
	}

	@SuppressWarnings("unchecked")
	static ConfigMonsterPipelines pipelines(ChatPipelinesConfiguration configuration,
			IConfigurationMonsterPipeline... declared) {
		final ObjectProvider<IConfigurationMonsterPipeline> beans = mock(ObjectProvider.class);
		when(beans.orderedStream()).thenReturn(Stream.of(declared));
		return new ConfigMonsterPipelines(configuration, beans);
	}

	private static ChatPipelinesConfiguration empty() {
		final ChatPipelinesConfiguration configuration = new ChatPipelinesConfiguration();
		configuration.getPipelines().clear();
		return configuration;
	}

	@Test
	void aDeclaredPipelineIsRegisteredHidden() {
		final ChatPipelinesConfiguration configuration = empty();

		pipelines(configuration, new Declared("models", "Set up the models", "MODELS_NETWORK")).registerPipelines();

		assertEquals(1, configuration.getPipelines().size());
		final ChatPipelineConfiguration registered = configuration.getPipelines().get(0);
		assertEquals("models", registered.getCode());
		assertEquals("Set up the models", registered.getDescription());
		assertTrue(registered.getHidden());
		assertEquals(ConfigMonsterConstants.CONFIG_MONSTER_ROUTING_STEP, registered.getStepRouterId());
		assertEquals(ConfigMonsterConstants.CONFIG_MONSTER_NETWORK_RESPAWN_STEP, registered.getRespawnStepId());
	}

	@Test
	void theOpeningOfThePipelinesConversationsIsInItsConfiguration() {
		final ChatPipelinesConfiguration configuration = empty();
		final IConfigurationMonsterPipeline opening = new IConfigurationMonsterPipeline() {
			@Override
			public String getPipelineId() {
				return "opening";
			}

			@Override
			public String getTitle() {
				return "Opens by itself";
			}

			@Override
			public String getAgentsNetworkCode() {
				return "A";
			}

			@Override
			public ConversationOpeningMode getConversationOpeningMode() {
				return ConversationOpeningMode.GENERATED;
			}
		};

		pipelines(configuration, new Declared("models", "One", "A"), opening).registerPipelines();

		// a pipeline saying nothing opens with nothing
		assertNull(configuration.getPipelines().get(0).getConversationOpening());
		assertEquals(ConversationOpeningMode.GENERATED, configuration.getPipelines().get(1).getConversationOpening());
	}

	@Test
	void theIdOfAnotherPipelineIsRefused() {
		final ChatPipelinesConfiguration configuration = empty();
		final ConfigMonsterPipelines twins = pipelines(configuration, new Declared("models", "One", "A"),
				new Declared("models", "Two", "B"));

		assertThrows(IllegalStateException.class, twins::registerPipelines);
		assertThrows(IllegalStateException.class,
				pipelines(empty(), new Declared(" ", "No id", "A"))::registerPipelines);
	}

	@Test
	void anUndeclaredPipelineIsNotServed() {
		final ConfigMonsterPipelines one = pipelines(empty(), new Declared("models", "One", "A"));

		assertEquals("One", one.getPipeline("models").getTitle());
		assertThrows(IllegalArgumentException.class, () -> one.getPipeline("open-chat"));
	}

	@Test
	void theMenuOffersTheAgenticChatAlone() {
		final List<PipelineChatMenu> menu = new Declared("models", "One", "A").getUIMenu(null);

		assertEquals(1, menu.size());
		assertEquals(1, menu.get(0).getItems().size());
		assertTrue(menu.get(0).getItems().get(0).isDefaultOption());
		assertNull(menu.get(0).getItems().get(0).getRouteOption());
		assertEquals("models", menu.get(0).getItems().get(0).getPipelineId());
	}
}
