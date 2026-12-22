/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import ai.gebo.architecture.ai.model.GPromptTemplateLibraryReference;
import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.IGStaticPromptUseInfoProvider;
import ai.gebo.architecture.ai.service.IGStaticPromptsProvider;
import ai.gebo.architecture.ai.service.PromptTemplateProvidersImplementation;
import ai.gebo.architecture.utils.GeboYamlPropertySourceFactory;
import ai.gebo.llms.chat.abstraction.layer.config.GeboOverriddenPromptsLibrary;
import lombok.Data;

/**
 * Prompt library of the main configuration architect of the community version: the
 * main loop prompt of its agent. Mirrors {@code StandardAgentsPromptsLibraryConfig}:
 * the prompts are declared in {@code config-architect-oss-prompt-library.yml}, their
 * texts in its {@code en} folder, and an installation may override them through the
 * overridden prompts library.
 * <p>
 * The prompt is declared hidden, as the network it serves: it is left out of the
 * prompts lists of the UI and cannot be copied, and the agent still finds it by its use.
 */
@Configuration
@ConfigurationProperties(value = "ai.gebo.config.architect.oss.prompts")
@Data
@PropertySource(value = "classpath:/config-architect-oss-prompt-library/config-architect-oss-prompt-library.yml", factory = GeboYamlPropertySourceFactory.class)
public class OssConfigurationArchitectPromptsLibraryConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger(OssConfigurationArchitectPromptsLibraryConfig.class);
	/** The main loop prompt of the configuration architect agent. */
	public static final String OSS_CONFIGURATION_ARCHITECT_AGENT_PROMPT = "oss-configuration-architect-agent-prompt";
	private List<GPromptTemplateLibraryReference> library = null;
	private List<GPromptUseInfo> uses = null;

	@Bean
	public IGStaticPromptsProvider ossConfigurationArchitectPromptsProvider(
			GeboOverriddenPromptsLibrary overridenLibrary) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Publishing the configuration architect prompts provider with "
					+ (library != null ? library.size() : 0) + " library reference(s) and "
					+ (overridenLibrary.getLibrary() != null ? overridenLibrary.getLibrary().size() : 0)
					+ " override(s)");
		}
		return new PromptTemplateProvidersImplementation(this, library, overridenLibrary.getLibrary(), uses);
	}

	@Bean
	public IGStaticPromptUseInfoProvider ossConfigurationArchitectPromptsUseInfoProvider(
			GeboOverriddenPromptsLibrary overridenLibrary) {
		return new PromptTemplateProvidersImplementation(this, library, overridenLibrary.getLibrary(), uses);
	}
}
