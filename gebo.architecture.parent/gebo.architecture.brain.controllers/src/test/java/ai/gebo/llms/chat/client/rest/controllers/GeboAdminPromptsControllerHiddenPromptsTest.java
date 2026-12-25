/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.client.rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;

/** The prompts of an agent service are listed but the hidden ones, found by their use only. */
public class GeboAdminPromptsControllerHiddenPromptsTest {

	private static GPromptTemplateConfig agentPrompt(String code, Boolean hidden) {
		final GPromptTemplateConfig prompt = new GPromptTemplateConfig();
		prompt.setCode(code);
		prompt.setAgentPrompt(true);
		prompt.setAgentId("service");
		prompt.setHidden(hidden);
		return prompt;
	}

	@Test
	public void theHiddenPromptsOfTheAgentServiceAreNotListed() {
		final IGPromptConfigDao dao = mock(IGPromptConfigDao.class);
		when(dao.findByAgentId("service"))
				.thenReturn(List.of(agentPrompt("visible", false), agentPrompt("hidden", true)));
		final GeboAdminPromptsController controller = new GeboAdminPromptsController(dao, null, null, null, null);

		final List<GPromptTemplateConfig> listed = controller.findPromptConfigByAgentId("service");

		assertEquals(List.of("visible"), listed.stream().map(GPromptTemplateConfig::getCode).toList());
	}
}
