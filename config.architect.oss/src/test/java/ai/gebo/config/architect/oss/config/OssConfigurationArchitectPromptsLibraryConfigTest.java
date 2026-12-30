/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;

import ai.gebo.security.services.IGAclSupport;
import ai.gebo.architecture.agents.services.AgentPromptTemplateParams;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.PromptTemplateProvidersImplementation;
import ai.gebo.config.architect.oss.agents.OssConfigurationArchitectAgentService;

/**
 * The prompt library of the configuration architect, bound from its yml as the
 * application does: its prompt loads, is hidden, is the agent's main loop prompt and
 * names only the placeholders its use declares.
 */
public class OssConfigurationArchitectPromptsLibraryConfigTest {
	private static final Pattern PLACEHOLDER = Pattern.compile("\\{([A-Za-z_][A-Za-z0-9_]*)\\}");

	private static OssConfigurationArchitectPromptsLibraryConfig bound() throws Exception {
		final List<PropertySource<?>> sources = new YamlPropertySourceLoader().load("config-architect-oss-prompts",
				new ClassPathResource("config-architect-oss-prompt-library/config-architect-oss-prompt-library.yml"));
		final StandardEnvironment environment = new StandardEnvironment();
		sources.forEach(environment.getPropertySources()::addFirst);
		return new Binder(ConfigurationPropertySources.get(environment))
				.bind("ai.gebo.config.architect.oss.prompts", OssConfigurationArchitectPromptsLibraryConfig.class)
				.get();
	}

	private static Set<String> placeholdersOf(String template) {
		final Set<String> found = new HashSet<>();
		if (template != null) {
			final Matcher matcher = PLACEHOLDER.matcher(template);
			while (matcher.find()) {
				found.add(matcher.group(1));
			}
		}
		return found;
	}

	@Test
	public void theAgentsPromptLoadsHiddenAndNamesOnlyItsDeclaredPlaceholders() throws Exception {
		final OssConfigurationArchitectPromptsLibraryConfig config = bound();
		final PromptTemplateProvidersImplementation provider = new PromptTemplateProvidersImplementation(config,
				config.getLibrary(), List.of(), config.getUses());

		final List<GPromptTemplateConfig> prompts = provider.promptsList();
		assertEquals(1, prompts.size());
		final GPromptTemplateConfig prompt = prompts.get(0);
		assertEquals(OssConfigurationArchitectPromptsLibraryConfig.OSS_CONFIGURATION_ARCHITECT_AGENT_PROMPT,
				prompt.getPromptUse());
		assertEquals(OssConfigurationArchitectConfiguration
				.createAgentConfig((type, code) -> false, Mockito.mock(IGAclSupport.class), List.of(), code -> false,
						code -> false, Mockito.mock(ai.gebo.config.architect.oss.services.IMcpServersRegistryService.class))
				.getMainLoopPromptUseCode(),
				prompt.getPromptUse(), "the agent's main loop prompt");
		assertEquals(OssConfigurationArchitectAgentService.OSS_CONFIGURATION_ARCHITECT_AGENT_SERVICE,
				prompt.getAgentId());
		assertTrue(prompt.getHidden(), "left out of the prompts lists, as the network");
		assertFalse(prompt.getSystemPromptTemplate().isBlank());
		assertFalse(prompt.getUserPromptTemplate().isBlank());
		assertNotNull(prompt.getToolsResultsPromptTemplate());

		final List<GPromptUseInfo> uses = provider.uses();
		assertEquals(1, uses.size());
		assertEquals(prompt.getPromptUse(), uses.get(0).getCode());
		final Set<String> declared = uses.get(0).getPlaceholders().stream().map(x -> x.getPlaceholder())
				.collect(Collectors.toSet());
		final Set<String> used = new HashSet<>();
		used.addAll(placeholdersOf(prompt.getSystemPromptTemplate()));
		used.addAll(placeholdersOf(prompt.getUserPromptTemplate()));
		used.addAll(placeholdersOf(prompt.getToolsResultsPromptTemplate()));
		// the slot the libraries of the agent speak in is filled by the agent itself
		used.remove(AgentPromptTemplateParams.ADDITIONAL_RULES_SLOT_TEMPLATE_PARAM);
		assertTrue(declared.containsAll(used), "undeclared placeholders: "
				+ used.stream().filter(x -> !declared.contains(x)).toList());
	}

	@Test
	public void thePromptDescribesWhatTheSoftwareOffersAndHowToSpeakOfIt() throws Exception {
		final OssConfigurationArchitectPromptsLibraryConfig config = bound();
		final String prompt = new PromptTemplateProvidersImplementation(config, config.getLibrary(), List.of(),
				config.getUses()).promptsList().get(0).getSystemPromptTemplate();

		// what the software offers is read at every call, with no tool
		final String offers = prompt.substring(prompt.indexOf("# What this installation of Gebo.ai offers"),
				prompt.indexOf("# How your tools configure the platform"));
		assertTrue(offers.contains("## What Gebo.ai is") && offers.contains("## Where the administrator works")
				&& offers.contains("## How a use case is configured") && offers.contains("Enterprise integrations"),
				offers);
		assertFalse(offers.contains("### 1."), "the practical use cases are read with their tool");
		assertTrue(prompt.contains("# How you speak of the platform and of each step"));
		// the page of a step is shown under the window of the conversation
		assertTrue(prompt.substring(prompt.indexOf("# How your tools configure the platform"),
				prompt.indexOf("# Building the contents and who reads them")).contains("showAdministrationPage"));
		assertTrue(prompt.contains("Say what a step does and what comes after it, never what it does not do."));
		assertTrue(prompt.contains("Never advise to disable"));
	}

	@Test
	public void thePromptTellsASkippedOperationIsNotAskedAgain() throws Exception {
		final OssConfigurationArchitectPromptsLibraryConfig config = bound();
		final String prompt = new PromptTemplateProvidersImplementation(config, config.getLibrary(), List.of(),
				config.getUses()).promptsList().get(0).getSystemPromptTemplate();

		final String skips = prompt.substring(prompt.indexOf("# When the administrator skips an operation"),
				prompt.indexOf("# What you receive"));
		// the tools by the beginning of their names, and the message a skip comes back with (see
		// AskUserEntityOperationToolConditionTransportTranslator)
		assertTrue(skips.contains("askUserInsert") && skips.contains("askUserUpdate")
				&& skips.contains("askUserDelete"), skips);
		assertTrue(skips.contains("\"The user skipped it: the"), skips);
		assertTrue(skips.contains("explicitly") && skips.contains("implicitly"), skips);
	}
}
