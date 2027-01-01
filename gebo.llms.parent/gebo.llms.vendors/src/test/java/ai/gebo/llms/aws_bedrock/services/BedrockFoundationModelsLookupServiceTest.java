package ai.gebo.llms.aws_bedrock.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.abstraction.layer.model.GModelInputModality;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.llms.aws_bedrock.config.BedrockModelsLibrary;
import ai.gebo.llms.aws_bedrock.model.GBedrockChatModelChoice;
import ai.gebo.llms.aws_bedrock.model.GBedrockChatModelConfig;
import ai.gebo.llms.models.metainfos.GProviderModelsLibrary;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;
import ai.gebo.llms.models.metainfos.config.ModelsLibraryConfig;
import ai.gebo.llms.models.metainfos.impl.GModelsLibraryDaoImpl;
import software.amazon.awssdk.services.bedrock.model.FoundationModelLifecycle;
import software.amazon.awssdk.services.bedrock.model.FoundationModelSummary;
import software.amazon.awssdk.services.bedrock.model.InferenceProfileModel;
import software.amazon.awssdk.services.bedrock.model.InferenceProfileSummary;

class BedrockFoundationModelsLookupServiceTest {

	static FoundationModelSummary model(String id, String name, String lifecycle, String... inferenceTypes) {
		return FoundationModelSummary.builder().modelId(id).modelName(name).providerName("Anthropic")
				.modelArn("arn:aws:bedrock:us-east-1::foundation-model/" + id)
				.inputModalitiesWithStrings("TEXT", "IMAGE").outputModalitiesWithStrings("TEXT")
				.inferenceTypesSupportedWithStrings(inferenceTypes)
				.modelLifecycle(FoundationModelLifecycle.builder().status(lifecycle)
						.endOfLifeTime("LEGACY".equals(lifecycle) ? Instant.parse("2026-12-01T00:00:00Z") : null)
						.build())
				.build();
	}

	static InferenceProfileSummary profile(String id, String modelId) {
		return InferenceProfileSummary.builder().inferenceProfileId(id).status("ACTIVE")
				.models(InferenceProfileModel.builder()
						.modelArn("arn:aws:bedrock:us-east-1::foundation-model/" + modelId).build(),
						InferenceProfileModel.builder()
								.modelArn("arn:aws:bedrock:us-west-2::foundation-model/" + modelId).build())
				.build();
	}

	static IGModelsLibraryDao library() throws Exception {
		return new GModelsLibraryDaoImpl(new ModelsLibraryConfig(), List.of(GProviderModelsLibrary
				.load(BedrockModelsLibrary.YML, BedrockModelsLibrary.PREFIX, BedrockModelsLibrary.class)));
	}

	static GBedrockChatModelConfig configuredWith(GBedrockChatModelChoice choice) {
		GBedrockChatModelConfig config = new GBedrockChatModelConfig();
		config.setChoosedModel(choice);
		return config;
	}

	@Test
	void aModelHasTheContextWindowOfTheLibraryWhateverProfileInvokesIt() throws Exception {
		List<GBedrockChatModelChoice> choices = BedrockFoundationModelsLookupService.toChoices(
				List.of(model("anthropic.claude-opus-5-6", "Claude Opus 5.6", "ACTIVE", "INFERENCE_PROFILE"),
						model("meta.llama3-3-70b-instruct-v1:0", "Llama 3.3", "ACTIVE", "ON_DEMAND"),
						model("acme.unknown-v1:0", "Unknown", "ACTIVE", "ON_DEMAND")),
				List.of(profile("us.anthropic.claude-opus-5-6", "anthropic.claude-opus-5-6"),
						profile("global.anthropic.claude-opus-5-6", "anthropic.claude-opus-5-6")),
				GBedrockChatModelChoice::new, library());

		assertEquals(4, choices.size());
		for (GBedrockChatModelChoice claude : choices.subList(0, 2)) {
			assertEquals(1000000, claude.getContextLength(), claude.getCode());
			assertEquals(claude.getCode(), claude.getMetaInfos().getModelId());
			assertEquals(10240, BedrockChatModelConfigurationSupportService.maxTokensOf(configuredWith(claude)));
		}
		GBedrockChatModelConfig llama = configuredWith(choices.get(2));
		assertEquals(128000, llama.getChoosedModel().getContextLength());
		assertEquals(4000, BedrockChatModelConfigurationSupportService.maxTokensOf(llama),
				"the default cap is within what the model can generate");
		llama.setMaxGeneratedTokens(6000);
		assertEquals(6000, BedrockChatModelConfigurationSupportService.maxTokensOf(llama), "a configured cap is kept");
		assertNull(choices.get(3).getContextLength(), "a model the library does not know");
		assertNull(BedrockChatModelConfigurationSupportService.maxTokensOf(configuredWith(choices.get(3))));
	}

	@Test
	void profileOnlyModelsAreOfferedByTheirProfilesAndProvisionedOnlyOnesNotAtAll() throws Exception {
		List<GBaseChatModelChoice> choices = BedrockFoundationModelsLookupService.toChoices(
				List.of(model("anthropic.claude-sonnet-5-5", "Claude Sonnet 5.5", "ACTIVE", "INFERENCE_PROFILE"),
						model("amazon.titan-text-express-v1", "Titan Text Express", "ACTIVE", "ON_DEMAND"),
						model("amazon.titan-text-express-v1:0:8k", "Titan Text Express 8k", "ACTIVE", "PROVISIONED")),
				List.of(profile("us.anthropic.claude-sonnet-5-5", "anthropic.claude-sonnet-5-5"),
						profile("global.anthropic.claude-sonnet-5-5", "anthropic.claude-sonnet-5-5")),
				GBaseChatModelChoice::new, library());

		assertEquals(List.of("amazon.titan-text-express-v1", "us.anthropic.claude-sonnet-5-5",
				"global.anthropic.claude-sonnet-5-5").stream().sorted().toList(),
				choices.stream().map(GBaseChatModelChoice::getCode).sorted().toList());
		GBaseChatModelChoice us = choices.stream().filter(c -> c.getCode().startsWith("us.")).findFirst().get();
		assertEquals("Claude Sonnet 5.5 (Anthropic, us inference profile)", us.getDescription());
		assertTrue(us.getMetaInfos().getSupportsVision());
		assertEquals(List.of(GModelInputModality.TEXT, GModelInputModality.IMAGE), us.getMetaInfos().getInputModalities());
	}

	@Test
	void aLegacyModelSaysWhenItsLifeEnds() throws Exception {
		List<GBaseChatModelChoice> choices = BedrockFoundationModelsLookupService.toChoices(
				List.of(model("anthropic.claude-v2", "Claude 2", "LEGACY", "ON_DEMAND")), List.of(),
				GBaseChatModelChoice::new, library());

		assertEquals("Claude 2 (Anthropic) (legacy, end of life 2026-12-01)", choices.get(0).getDescription());
		assertTrue(choices.get(0).getMetaInfos().getDeprecated());
	}
}
