/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.architect.agents.configmonster.ConfigMonsterConstants;
import ai.gebo.llms.chat.pipelines.config.ChatPipelinesConfiguration;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineConfiguration;
import ai.gebo.llms.chat.pipelines.service.defaultsteps.impl.DefaultInputChatPipelineStepServiceImpl;
import jakarta.annotation.PostConstruct;

/**
 * The config monster pipelines declared by the {@link IConfigurationMonsterPipeline}
 * beans, each registered, hidden, into the shared {@link ChatPipelinesConfiguration}:
 * the default input step, then the config monster's router, which goes straight to the
 * network of agents, and its respawner.
 */
@Component
public class ConfigMonsterPipelines {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigMonsterPipelines.class);
	private final ChatPipelinesConfiguration chatPipelinesConfiguration;
	private final List<IConfigurationMonsterPipeline> pipelines;

	public ConfigMonsterPipelines(ChatPipelinesConfiguration chatPipelinesConfiguration,
			ObjectProvider<IConfigurationMonsterPipeline> pipelines) {
		this.chatPipelinesConfiguration = chatPipelinesConfiguration;
		this.pipelines = pipelines.orderedStream().toList();
	}

	/** Every declared pipeline, in the order of their beans. */
	public List<IConfigurationMonsterPipeline> getPipelines() {
		return pipelines;
	}

	/** The declared pipeline with the code; an {@link IllegalArgumentException} when there is none. */
	public IConfigurationMonsterPipeline getPipeline(String pipelineId) {
		return pipelines.stream().filter(x -> x.getPipelineId().equals(pipelineId)).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Unknown config monster pipeline: " + pipelineId));
	}

	@PostConstruct
	public void registerPipelines() {
		final Set<String> codes = new HashSet<>();
		chatPipelinesConfiguration.getPipelines().forEach(x -> codes.add(x.getCode()));
		for (IConfigurationMonsterPipeline pipeline : pipelines) {
			if (pipeline.getPipelineId() == null || pipeline.getPipelineId().isBlank()) {
				throw new IllegalStateException(
						"The config monster pipeline " + pipeline.getClass().getName() + " has no pipeline id");
			}
			if (!codes.add(pipeline.getPipelineId())) {
				throw new IllegalStateException("The config monster pipeline " + pipeline.getClass().getName()
						+ " takes the id of another chat pipeline: " + pipeline.getPipelineId());
			}
			final ChatPipelineConfiguration configuration = new ChatPipelineConfiguration();
			configuration.setCode(pipeline.getPipelineId());
			configuration.setDescription(pipeline.getTitle());
			configuration.setDefaultPipeline(false);
			configuration.setHidden(true);
			configuration.setStepInputId(DefaultInputChatPipelineStepServiceImpl.DEFAULT_INPUT_STEP);
			configuration.setStepRouterId(ConfigMonsterConstants.CONFIG_MONSTER_ROUTING_STEP);
			configuration.setRespawnStepId(ConfigMonsterConstants.CONFIG_MONSTER_NETWORK_RESPAWN_STEP);
			configuration.setConversationOpening(pipeline.getConversationOpeningMode());
			chatPipelinesConfiguration.getPipelines().add(configuration);
			LOGGER.info("Registered config monster pipeline '{}' over the network of agents '{}', conversation opening: {}",
					pipeline.getPipelineId(), pipeline.getAgentsNetworkCode(), pipeline.getConversationOpeningMode());
		}
		if (pipelines.isEmpty() && LOGGER.isDebugEnabled()) {
			LOGGER.debug("No config monster pipeline is declared");
		}
	}
}
