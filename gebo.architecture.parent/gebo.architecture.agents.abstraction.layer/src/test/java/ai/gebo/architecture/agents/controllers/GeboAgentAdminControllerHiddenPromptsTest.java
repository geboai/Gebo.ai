/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;

/** The agent editor is offered the prompts of an agent service, but the hidden ones. */
public class GeboAgentAdminControllerHiddenPromptsTest {

	private static GPromptTemplateConfig agentPrompt(String code, String agentId, Boolean hidden) {
		final GPromptTemplateConfig prompt = new GPromptTemplateConfig();
		prompt.setCode(code);
		prompt.setAgentPrompt(true);
		prompt.setAgentId(agentId);
		prompt.setHidden(hidden);
		return prompt;
	}

	@SuppressWarnings("unchecked")
	@Test
	public void theHiddenPromptsOfTheAgentServiceAreNotOffered() {
		final List<GPromptTemplateConfig> prompts = List.of(agentPrompt("visible", "service", null),
				agentPrompt("hidden", "service", true), agentPrompt("other", "another-service", null));
		final IGPromptConfigDao dao = mock(IGPromptConfigDao.class);
		when(dao.findListByPredicate(any())).thenAnswer(
				call -> prompts.stream().filter(call.<Predicate<GPromptTemplateConfig>>getArgument(0)).toList());
		final GeboAgentAdminController controller = new GeboAgentAdminController(null, dao, null, null, null);

		final List<GPromptTemplateConfig> offered = controller.getPromptTemplatesByAgentId("service");

		assertEquals(List.of("visible"), offered.stream().map(GPromptTemplateConfig::getCode).toList());
	}
}
