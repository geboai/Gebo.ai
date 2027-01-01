/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.setup.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;

import ai.gebo.architecture.utils.GeboYamlPropertySourceFactory;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption;

/**
 * Pins the role a preset's thinking takes, and what the bundled library binds: a model
 * can think for chat and not for the internal services, and no preset writes a
 * temperature unless it says one.
 */
class PresetChoiceDefaultsTest {

	@Test
	void theInternalServicesTakeTheirOwnThinkingWhenThePresetGivesOne() {
		LLMModelPresetChoice choice = new LLMModelPresetChoice();
		choice.setThinking(ChatModelThinkingOption.MEDIUM_THINKING);
		choice.setInternalServicesThinking(ChatModelThinkingOption.NO_THINKING);

		assertEquals(ChatModelThinkingOption.NO_THINKING,
				choice.thinkingFor(List.of(ChatModelsUses.INTERNAL_SERVICES)));
		assertEquals(ChatModelThinkingOption.MEDIUM_THINKING, choice.thinkingFor(List.of(ChatModelsUses.CHAT)));
		assertEquals(ChatModelThinkingOption.MEDIUM_THINKING, choice.thinkingFor(null));

		choice.setInternalServicesThinking(null);
		assertEquals(ChatModelThinkingOption.MEDIUM_THINKING,
				choice.thinkingFor(List.of(ChatModelsUses.INTERNAL_SERVICES)), "no internal one: the thinking");
	}

	@Test
	void theBundledLibraryBindsTheRoleThinkingAndWritesNoTemperature() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		LLMModelPresetChoice deepseekFlash = library.getVendors().stream()
				.filter(v -> "deepseek".equals(v.getVendorInfo().getVendorId()))
				.flatMap(v -> v.getPresets().stream()).flatMap(p -> p.getChoices().stream())
				.filter(c -> "deepseek-flash".equals(c.getCode())).findFirst().orElseThrow();
		assertEquals(ChatModelThinkingOption.NO_THINKING,
				deepseekFlash.thinkingFor(List.of(ChatModelsUses.INTERNAL_SERVICES)));
		assertNull(deepseekFlash.thinkingFor(List.of(ChatModelsUses.CHAT)), "chat keeps the provider default");

		assertTrue(library.getVendors().stream().flatMap(v -> v.getPresets().stream())
				.filter(p -> p.getChoices() != null).flatMap(p -> p.getChoices().stream())
				.allMatch(c -> c.getTemperature() == null), "no preset writes a temperature");
	}

	@Test
	void theOpenAIChatPresetsReasonForTheAgenticChatNotForTheInternalServices() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		List<LLMModelPresetChoice> chat = library.getVendors().stream()
				.filter(v -> "openai".equals(v.getVendorInfo().getVendorId()))
				.flatMap(v -> v.getPresets().stream()).filter(p -> p.getType() == ModelType.CHAT)
				.flatMap(p -> p.getChoices().stream()).toList();

		assertEquals(List.of("gpt-6.2-sol", "gpt-6-luna", "gpt-6.3-astra"),
				chat.stream().map(LLMModelPresetChoice::getCode).toList(),
				"gpt-5.2 and gpt-5.4-mini with EU data residency shut down on 2027-01-11; gpt-6.3-astra is the"
						+ " system architect model");
		LLMModelPresetChoice main = chat.get(0);
		assertTrue(main.isDefaultChoice());
		assertEquals(List.of(ChatModelsUses.CHAT), main.getUses());
		assertEquals(ChatModelThinkingOption.MEDIUM_THINKING, main.thinkingFor(main.getUses()),
				"a chat model thinks medium");
		LLMModelPresetChoice services = chat.get(1);
		assertEquals(List.of(ChatModelsUses.INTERNAL_SERVICES), services.getUses());
		assertEquals(ChatModelThinkingOption.NO_THINKING, services.thinkingFor(services.getUses()),
				"short judgement calls, no reasoning");
		LLMModelPresetChoice architect = chat.get(2);
		assertEquals(List.of(ChatModelsUses.ARCHITECT), architect.getUses());
		assertEquals(ChatModelThinkingOption.MEDIUM_THINKING, architect.thinkingFor(architect.getUses()),
				"the architect model thinks as a chat model");
		for (LLMModelPresetChoice choice : chat) {
			assertEquals(922000, choice.getContextWindow(), choice.getCode() + ": the input OpenAI accepts");
		}
	}

	@Test
	void everyPresetThinkingFollowsThePlatformRule() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		// a service model does not think or thinks low, a chat model thinks medium (or keeps
		// its provider's default where the preset names no level)
		library.getVendors().stream().flatMap(v -> v.getPresets().stream()).filter(p -> p.getType() == ModelType.CHAT)
				.filter(p -> p.getChoices() != null).flatMap(p -> p.getChoices().stream()).forEach(choice -> {
					final ChatModelThinkingOption service = choice.thinkingFor(List.of(ChatModelsUses.INTERNAL_SERVICES));
					final boolean servesInternals = choice.getUses() != null
							&& choice.getUses().contains(ChatModelsUses.INTERNAL_SERVICES);
					if (servesInternals && service != null) {
						assertTrue(service == ChatModelThinkingOption.NO_THINKING
								|| service == ChatModelThinkingOption.LOW_THINKING, choice.getCode() + ": " + service);
					}
					final ChatModelThinkingOption chat = choice.thinkingFor(List.of(ChatModelsUses.CHAT));
					if (choice.getUses() != null && choice.getUses().equals(List.of(ChatModelsUses.CHAT))) {
						assertTrue(chat == null || chat == ChatModelThinkingOption.MEDIUM_THINKING,
								choice.getCode() + ": " + chat);
					}
				});
	}

	@Test
	void anthropicOffersTheClaude56ModelsBesideItsDefault() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		List<LLMModelPresetChoice> chat = library.getVendors().stream()
				.filter(v -> "anthropic".equals(v.getVendorInfo().getVendorId()))
				.flatMap(v -> v.getPresets().stream()).filter(p -> p.getType() == ModelType.CHAT)
				.flatMap(p -> p.getChoices().stream()).toList();
		assertTrue(chat.stream().map(LLMModelPresetChoice::getCode).toList()
				.containsAll(List.of("claude-sonnet-5-6", "claude-opus-5-6")));
		assertEquals(List.of("claude-sonnet-5-5"),
				chat.stream().filter(LLMModelPresetChoice::isDefaultChoice).map(LLMModelPresetChoice::getCode).toList());
	}

	@Test
	void theArchitectModelIsPresetOncePerVendorServingOneAndThinksAsAChatModel() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		final java.util.Map<String, String> architects = new java.util.TreeMap<>();
		for (LLMSVendor vendor : library.getVendors()) {
			final List<LLMModelPresetChoice> presets = vendor.getPresets().stream()
					.filter(p -> p.getType() == ModelType.CHAT).filter(p -> p.getChoices() != null)
					.flatMap(p -> p.getChoices().stream())
					.filter(c -> c.getUses() != null && c.getUses().contains(ChatModelsUses.ARCHITECT)).toList();
			assertTrue(presets.size() <= 1, vendor.getVendorInfo().getVendorId() + " presets one architect model: "
					+ presets.stream().map(LLMModelPresetChoice::getCode).toList());
			for (LLMModelPresetChoice preset : presets) {
				architects.put(vendor.getVendorInfo().getVendorId(), preset.getCode());
				final ChatModelThinkingOption thinking = preset.thinkingFor(List.of(ChatModelsUses.ARCHITECT));
				if ("glm5.3".equals(preset.getCode())) {
					// at medium it uses its output tokens reasoning, before any text
					assertEquals(ChatModelThinkingOption.LOW_THINKING, thinking, preset.getCode());
				} else {
					assertTrue(thinking == null || thinking == ChatModelThinkingOption.MEDIUM_THINKING,
							preset.getCode() + ": " + thinking);
				}
				assertFalse(preset.getUses().contains(ChatModelsUses.INTERNAL_SERVICES),
						preset.getCode() + ": a frontier model is not the service model");
			}
		}
		// the vendors presetting a model the models library tells fit for the role: NVidia
		// serves the flash variant of GLM 5.3 only, which is not a frontier model
		assertEquals(java.util.Map.of("openai", "gpt-6.3-astra", "anthropic", "claude-fable-5-2", "aws-bedrock",
				"global.anthropic.claude-opus-5-5", "google-vertex", "gemini-4-hydrogen", "mistral.ai", "zai-glm-5-3",
				"regolo.ai", "glm5.3", "openrouter.ai", "google/gemini-4-hydrogen"), architects);
	}

	@Test
	void openRouterPresetsAModelForEveryRoleOfTheChatModels() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		List<LLMModelPresetChoice> chat = library.getVendors().stream()
				.filter(v -> "openrouter.ai".equals(v.getVendorInfo().getVendorId()))
				.flatMap(v -> v.getPresets().stream()).filter(p -> p.getType() == ModelType.CHAT)
				.flatMap(p -> p.getChoices().stream()).toList();

		assertEquals(List.of("z-ai/glm-5.3-flash", "anthropic/claude-sonnet-5.6", "mistralai/mistral-large-4-0",
				"deepseek/deepseek-v4.1-flash", "openai/gpt-6-luna", "google/gemini-4-hydrogen"),
				chat.stream().map(LLMModelPresetChoice::getCode).toList());
		assertEquals(List.of("z-ai/glm-5.3-flash"),
				chat.stream().filter(LLMModelPresetChoice::isDefaultChoice).map(LLMModelPresetChoice::getCode).toList());
		LLMModelPresetChoice services = chat.get(4);
		assertEquals(List.of(ChatModelsUses.INTERNAL_SERVICES), services.getUses());
		assertEquals(ChatModelThinkingOption.NO_THINKING, services.thinkingFor(services.getUses()));
	}

	@Test
	void openAIPresetsTheVoiceModelItsSpeechHandlerCalls() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		List<LLMModelPresetChoice> voices = library.getVendors().stream()
				.filter(v -> "openai".equals(v.getVendorInfo().getVendorId()))
				.flatMap(v -> v.getPresets().stream()).filter(p -> p.getType() == ModelType.TTS)
				.peek(p -> assertEquals("openai-tts", p.getServiceHandler())).flatMap(p -> p.getChoices().stream())
				.toList();
		assertEquals(List.of("gpt-audio-1.5"), voices.stream().map(LLMModelPresetChoice::getCode).toList(),
				"tts-1, tts-1-hd and gpt-4o-mini-tts shut down on 2027-01-06");
		assertTrue(voices.get(0).isDefaultChoice());
	}

	@Test
	void theCloudVendorsDeclareTheCredentialsTheyTake() throws Exception {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(new GeboYamlPropertySourceFactory().createPropertySource(null,
				new EncodedResource(new ClassPathResource("llms-fast-setup-library/library.yml"))));
		LLMSVendorsSetupConfig library = Binder.get(environment)
				.bind("ai.gebo.llms.vendors.setup.config", LLMSVendorsSetupConfig.class).get();

		LLMSVendor bedrock = library.getVendors().stream()
				.filter(v -> "aws-bedrock".equals(v.getVendorInfo().getVendorId())).findFirst().orElseThrow();
		assertEquals(List.of(ai.gebo.secrets.model.GeboSecretType.AWS_CONNECTION), bedrock.getVendorInfo().getSecretTypes());
		assertEquals("aws-bedrock", bedrock.getVendorInfo().getApiKeySecretContext(), "the model editors' context");
		LLMSVendor vertex = library.getVendors().stream()
				.filter(v -> "google-vertex".equals(v.getVendorInfo().getVendorId())).findFirst().orElseThrow();
		assertEquals(List.of(ai.gebo.secrets.model.GeboSecretType.GOOGLE_CLOUD_JSON_CREDENTIALS, ai.gebo.secrets.model.GeboSecretType.OAUTH2_GOOGLE),
				vertex.getVendorInfo().getSecretTypes());
		assertTrue(library.getVendors().stream().filter(v -> "openai".equals(v.getVendorInfo().getVendorId()))
				.allMatch(v -> v.getVendorInfo().getSecretTypes().equals(List.of(ai.gebo.secrets.model.GeboSecretType.TOKEN))),
				"an api key vendor keeps TOKEN");
	}
}
