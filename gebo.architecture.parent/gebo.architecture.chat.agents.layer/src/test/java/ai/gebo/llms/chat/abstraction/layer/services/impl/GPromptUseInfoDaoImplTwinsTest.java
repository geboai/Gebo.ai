/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.abstraction.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.IGStaticPromptUseInfoProvider;
import ai.gebo.architecture.ai.service.IGStaticPromptsProvider;
import ai.gebo.architecture.ai.service.PromptTemplateProvidersImplementation;

/**
 * A prompts configuration registers its provider twice, as the handlers'
 * configurations do: once the twins exist, Spring gives both to whoever asks
 * for the prompt uses providers, and each use must still be listed once.
 */
class GPromptUseInfoDaoImplTwinsTest {

	@Configuration
	static class TwinsPromptsConfig {
		final List<GPromptUseInfo> uses = List.of(use("twins-first"), use("twins-second"));

		@Bean
		protected IGStaticPromptsProvider twinsPromptsProvider() {
			return new PromptTemplateProvidersImplementation(this, List.of(), List.of(), uses);
		}

		@Bean
		protected IGStaticPromptUseInfoProvider twinsPromptsUseInfoProvider() {
			return new PromptTemplateProvidersImplementation(this, List.of(), List.of(), uses);
		}

		private static GPromptUseInfo use(String code) {
			GPromptUseInfo use = new GPromptUseInfo();
			use.setCode(code);
			use.setModule("twins");
			return use;
		}
	}

	@Test
	void theTwinsOfOneConfigurationListTheirUsesOnce() {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				TwinsPromptsConfig.class)) {
			List<IGStaticPromptUseInfoProvider> providers = context
					.getBeanProvider(IGStaticPromptUseInfoProvider.class).orderedStream().toList();
			assertEquals(2, providers.size(), "both twins are prompt uses providers once created");

			GPromptUseInfoDaoImpl dao = new GPromptUseInfoDaoImpl(providers);

			assertEquals(2, dao.getConfigurations().size());
			assertEquals(2, dao.findByModule("twins").size());
		}
	}
}
