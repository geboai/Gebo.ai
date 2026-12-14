/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.GPromptTemplateLibraryReference;
import ai.gebo.architecture.ai.repository.PromptConfigRepository;
import ai.gebo.architecture.ai.service.IGStaticPromptUseInfoProvider;
import ai.gebo.architecture.ai.service.IGStaticPromptsProvider;
import ai.gebo.architecture.ai.service.PromptTemplateProvidersImplementation;

/**
 * A prompts configuration registers its provider twice, as the handlers'
 * configurations do: once the twins exist, Spring gives both to whoever asks
 * for the prompts providers, and the declared prompts must still be listed once.
 */
class PromptProvidersTwinsTest {

	@Configuration
	static class TwinsPromptsConfig {
		final List<GPromptTemplateLibraryReference> library = List.of(reference("twins-first"),
				reference("twins-second"));

		@Bean
		protected IGStaticPromptsProvider twinsPromptsProvider() {
			return new PromptTemplateProvidersImplementation(this, library, List.of(), List.of());
		}

		@Bean
		protected IGStaticPromptUseInfoProvider twinsPromptsUseInfoProvider() {
			return new PromptTemplateProvidersImplementation(this, library, List.of(), List.of());
		}

		private static GPromptTemplateLibraryReference reference(String promptUse) {
			GPromptTemplateLibraryReference reference = new GPromptTemplateLibraryReference();
			reference.setPromptUse(promptUse);
			reference.setLangCode("en");
			reference.setSystemReference("/prompt-twins/system.txt");
			reference.setUserReference("/prompt-twins/user.txt");
			return reference;
		}
	}

	@Test
	void theTwinsOfOneConfigurationListTheirPromptsOnce() throws Exception {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
				TwinsPromptsConfig.class)) {
			List<IGStaticPromptsProvider> providers = context.getBeanProvider(IGStaticPromptsProvider.class)
					.orderedStream().toList();
			assertEquals(2, providers.size(), "both twins are prompts providers once created");

			GPromptConfigDaoImpl dao = new GPromptConfigDaoImpl(mock(PromptConfigRepository.class),
					new GStaticPromptsProviderRepositoryPatternImpl(providers), null);

			List<GPromptTemplateConfig> prompts = dao.getConfigurations();
			assertEquals(2, prompts.size(), prompts.toString());
		}
	}

	@Test
	void providersOfDifferentConfigurationsAreNotTwins() {
		TwinsPromptsConfig one = new TwinsPromptsConfig();
		TwinsPromptsConfig other = new TwinsPromptsConfig();
		assertEquals(one.twinsPromptsProvider(), one.twinsPromptsUseInfoProvider());
		assertNotEquals(one.twinsPromptsProvider(), other.twinsPromptsProvider());
		assertNotEquals(new PromptTemplateProvidersImplementation(one, one.library, List.of(), List.of()),
				new PromptTemplateProvidersImplementation(one, List.of(), List.of(), List.of()));
	}
}
