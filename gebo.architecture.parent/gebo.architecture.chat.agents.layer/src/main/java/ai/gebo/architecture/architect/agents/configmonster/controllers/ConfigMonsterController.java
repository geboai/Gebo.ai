/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.architect.agents.configmonster.ConfigMonsterConstants;
import ai.gebo.architecture.architect.agents.configmonster.model.ConfigMonsterPipelineInfo;
import ai.gebo.architecture.architect.agents.configmonster.services.ConfigMonsterPipelines;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.chat.abstraction.layer.model.GUserChatInfo;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.security.services.IGSecurityService;
import lombok.AllArgsConstructor;

/**
 * The config monster: the chats of the administrators with the networks of agents that
 * assist in the configuration of the software, one pipeline for each
 * {@link IConfigurationMonsterPipeline} bean.
 * <p>
 * A conversation opened here is pinned to its pipeline and kept, by its context code,
 * apart from the chats of the user. Its messages go through the chat pipelines'
 * endpoints as any other chat's, with the code of its pipeline.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/ConfigMonsterController")
@AllArgsConstructor
public class ConfigMonsterController {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigMonsterController.class);
	private final ConfigMonsterPipelines pipelines;
	private final IGChatSessionLifeCycleService sessionLifeCycleService;
	private final IGChatModelRuntimeConfigurationDao chatModelsDao;
	private final GUserChatSessionRepository sessionRepository;
	private final IGSecurityService securityService;

	/**
	 * The pipelines to choose from; none when no bean declares one. They are offered
	 * once the chat model they run on is configured (the one the administrator gave the
	 * system architect role to, or the default one): until then there is none to choose,
	 * and the application shows no config monster.
	 */
	@GetMapping(value = "getConfigMonsterPipelines", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<ConfigMonsterPipelineInfo> getConfigMonsterPipelines() {
		if (chatModelsDao.findByUsesOrGetDefault(ChatModelsUses.ARCHITECT) == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No chat model is configured for the config monster pipelines: none is offered");
			}
			return List.of();
		}
		return pipelines.getPipelines().stream()
				.map(x -> new ConfigMonsterPipelineInfo(x.getPipelineId(), x.getTitle(), x.getSubtitle())).toList();
	}

	/**
	 * Opens a conversation with a pipeline, on the model the administrator gave the
	 * system architect role to, or on the default one when none has it. With no chat
	 * profile, it has no knowledge base.
	 */
	@PostMapping(value = "createConfigMonsterChat", produces = MediaType.APPLICATION_JSON_VALUE)
	public GUserChatInfo createConfigMonsterChat(@RequestParam("pipelineId") String pipelineId)
			throws GeboPersistenceException {
		final IConfigurationMonsterPipeline pipeline = pipelines.getPipeline(pipelineId);
		final IGConfigurableChatModel model = chatModelsDao.findByUsesOrGetDefault(ChatModelsUses.ARCHITECT);
		if (model == null) {
			throw new IllegalStateException("No default chat model is configured");
		}
		final GUserChatInfo chat = sessionLifeCycleService.createCleanChatByModel(model,
				ConfigMonsterConstants.CONFIG_MONSTER_CONTEXT, pipeline.getPipelineId());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Config monster conversation:" + chat.getCode() + " opened with pipeline:"
					+ pipeline.getPipelineId() + " on model:" + model.getCode());
		}
		return chat;
	}

	/** The config monster conversations of the current administrator, whatever their pipeline. */
	@GetMapping(value = "getMyConfigMonsterChats", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GUserChatInfo> getMyConfigMonsterChats() {
		// the last used first
		return sessionRepository.findByUsernameAndContextCodeAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
				securityService.getCurrentUser().getUsername(), ConfigMonsterConstants.CONFIG_MONSTER_CONTEXT, Boolean.TRUE);
	}
}
