/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.chat.abstraction.layer.config.GeboPromptsLibrary;
import ai.gebo.llms.chat.pipelines.config.ChatPipelinesConfiguration;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineConfiguration;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningGenerationBrief;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpeningSuggestion;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderService;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderServiceRepositoryPattern;

/**
 * The opening of a pipeline's conversations: the mode comes from the configuration
 * of the pipeline, the texts from its provider or, in the generated mode, from the
 * model, the provider's own ones being kept whenever the model gives nothing.
 */
class ConversationOpeningServiceImplTest {
	private static final String PIPELINE = "opening-test-pipeline";
	private final ChatPipelinesConfiguration pipelines = new ChatPipelinesConfiguration();
	private final IPipelineConversationOpeningProviderServiceRepositoryPattern providers = mock(
			IPipelineConversationOpeningProviderServiceRepositoryPattern.class);
	private final IGPromptConfigDao promptsDao = mock(IGPromptConfigDao.class);
	private final IGChatModelRuntimeConfigurationDao chatModelsDao = mock(IGChatModelRuntimeConfigurationDao.class);
	private final IGConfigurableChatModel<?> model = mock(IGConfigurableChatModel.class);
	private final GPromptTemplateConfig prompt = new GPromptTemplateConfig();
	private final ConversationOpeningServiceImpl service = new ConversationOpeningServiceImpl(pipelines, providers,
			promptsDao, chatModelsDao, null);
	private ChatPipelineConfiguration pipeline;
	private ConversationOpeningGenerationBrief brief;

	@BeforeEach
	void aPipelineWithAnOpeningProvider() throws Exception {
		pipeline = new ChatPipelineConfiguration();
		pipeline.setCode(PIPELINE);
		pipelines.getPipelines().add(pipeline);
		brief = new ConversationOpeningGenerationBrief();
		brief.setAssistant("the test assistant");
		brief.setSituation("nothing is configured");
		brief.setGuidance("lead to the first step");
		brief.setMaxSuggestions(2);
		when(providers.findByCode(PIPELINE)).thenReturn(new IPipelineConversationOpeningProviderService() {
			@Override
			public String getPipelineId() {
				return PIPELINE;
			}

			@Override
			public ConversationOpening getFixedOpening(String chatProfileCode) {
				final ConversationOpening opening = new ConversationOpening();
				opening.setOpeningId("empty");
				opening.setIntroduction("Fixed introduction");
				opening.setSuggestions(List.of(new ConversationOpeningSuggestion("start", "Start", "How do I start?")));
				return opening;
			}

			@Override
			public ConversationOpeningGenerationBrief getGenerationBrief(String chatProfileCode) {
				return brief;
			}
		});
		when(promptsDao.findByPromptUse(GeboPromptsLibrary.CONVERSATION_OPENING_PROMPT)).thenReturn(prompt);
		when(chatModelsDao.findByUsesOrGetDefault(ChatModelsUses.INTERNAL_SERVICES)).thenReturn(model);
	}

	@Test
	void aPipelineConfiguredWithNoOpeningOpensWithNothing() throws Exception {
		final ConversationOpening opening = service.getConversationOpening(PIPELINE, null);
		assertEquals(ConversationOpeningMode.NONE, opening.getMode());
		assertEquals(PIPELINE, opening.getPipelineId());
		assertTrue(opening.getSuggestions().isEmpty());
		assertNull(opening.getIntroduction());
		assertEquals(ConversationOpeningMode.NONE, service.generateConversationOpening(PIPELINE, null, "it").getMode());
		verify(model, never()).textResponse(any(), anyMap(), any());
	}

	@Test
	void aPipelineNobodyDeclaredOrWithoutAProviderOpensWithNothing() {
		assertEquals(ConversationOpeningMode.NONE, service.getConversationOpening("unknown", null).getMode());
		final ChatPipelineConfiguration alone = new ChatPipelineConfiguration();
		alone.setCode("alone");
		alone.setConversationOpening(ConversationOpeningMode.FIXED);
		pipelines.getPipelines().add(alone);
		assertEquals(ConversationOpeningMode.NONE, service.getConversationOpening("alone", null).getMode());
	}

	@Test
	void theFixedModeShowsWhatTheProviderChoseWithoutCallingAModel() throws Exception {
		pipeline.setConversationOpening(ConversationOpeningMode.FIXED);
		final ConversationOpening opening = service.getConversationOpening(PIPELINE, null);
		assertEquals(ConversationOpeningMode.FIXED, opening.getMode());
		assertEquals("empty", opening.getOpeningId());
		assertEquals("Fixed introduction", opening.getIntroduction());
		assertFalse(opening.isGenerated());
		assertEquals("How do I start?", opening.getSuggestions().get(0).getQuestion());
		final ConversationOpening asked = service.generateConversationOpening(PIPELINE, null, "it");
		assertEquals(ConversationOpeningMode.FIXED, asked.getMode());
		assertEquals("How do I start?", asked.getSuggestions().get(0).getQuestion());
		verify(model, never()).textResponse(any(), anyMap(), any());
	}

	@Test
	void theDefaultPipelineIsTheOneOfARequestNamingNone() {
		pipelines.getPipelines().forEach(x -> x.setDefaultPipeline(false));
		pipeline.setDefaultPipeline(true);
		pipeline.setConversationOpening(ConversationOpeningMode.FIXED);
		final ConversationOpening opening = service.getConversationOpening(null, null);
		assertEquals(PIPELINE, opening.getPipelineId());
		assertEquals(ConversationOpeningMode.FIXED, opening.getMode());
	}

	@Test
	@SuppressWarnings("unchecked")
	void theGeneratedModeShowsTheFixedOpeningAtOnceAndThenWhatTheModelWrote() throws Exception {
		pipeline.setConversationOpening(ConversationOpeningMode.GENERATED);
		final ConversationOpening atOnce = service.getConversationOpening(PIPELINE, null);
		assertEquals(ConversationOpeningMode.GENERATED, atOnce.getMode());
		assertFalse(atOnce.isGenerated());
		assertEquals("Fixed introduction", atOnce.getIntroduction());
		verify(model, never()).textResponse(any(), anyMap(), any());

		when(model.textResponse(eq(prompt), anyMap(), any())).thenReturn("INTRODUCTION: Qui configuri la piattaforma.\n"
				+ "Si parte dalla tua azienda.\n" + "SUGGESTION: Parti dalla mia azienda || Come inizio?\n"
				+ "- SUGGESTION: Senza etichetta\n" + "SUGGESTION: Una di troppo || Non mostrata\n");
		final ConversationOpening generated = service.generateConversationOpening(PIPELINE, null, "it");
		assertEquals(ConversationOpeningMode.GENERATED, generated.getMode());
		assertTrue(generated.isGenerated());
		assertEquals(PIPELINE, generated.getPipelineId());
		assertEquals("empty", generated.getOpeningId());
		assertEquals("Qui configuri la piattaforma. Si parte dalla tua azienda.", generated.getIntroduction());
		// no more than the brief asks for
		assertEquals(2, generated.getSuggestions().size());
		assertEquals("Parti dalla mia azienda", generated.getSuggestions().get(0).getLabel());
		assertEquals("Come inizio?", generated.getSuggestions().get(0).getQuestion());
		assertNull(generated.getSuggestions().get(1).getLabel());
		assertEquals("Senza etichetta", generated.getSuggestions().get(1).getQuestion());

		final ArgumentCaptor<Map<String, Object>> params = ArgumentCaptor.forClass(Map.class);
		final ArgumentCaptor<IChatRequestContext> context = ArgumentCaptor.forClass(IChatRequestContext.class);
		verify(model).textResponse(eq(prompt), params.capture(), context.capture());
		assertEquals("the test assistant", params.getValue().get(ConversationOpeningServiceImpl.ASSISTANT_PARAM));
		assertEquals("nothing is configured", params.getValue().get(ConversationOpeningServiceImpl.SITUATION_PARAM));
		assertEquals("lead to the first step", params.getValue().get(ConversationOpeningServiceImpl.GUIDANCE_PARAM));
		assertEquals("2", params.getValue().get(ConversationOpeningServiceImpl.MAX_SUGGESTIONS_PARAM));
		// the language of the interface of the person, named as the prompts name it
		assertEquals("Italian", context.getValue().getUserLanguage());
	}

	@Test
	void theFixedOpeningIsKeptWheneverTheModelGivesNothingToShow() throws Exception {
		pipeline.setConversationOpening(ConversationOpeningMode.GENERATED);
		when(model.textResponse(eq(prompt), anyMap(), any())).thenReturn("I cannot help with that.");
		ConversationOpening opening = service.generateConversationOpening(PIPELINE, null, "en");
		assertFalse(opening.isGenerated());
		assertEquals(ConversationOpeningMode.GENERATED, opening.getMode());
		assertEquals("How do I start?", opening.getSuggestions().get(0).getQuestion());

		when(model.textResponse(eq(prompt), anyMap(), any())).thenThrow(new IllegalStateException("provider down"));
		opening = service.generateConversationOpening(PIPELINE, null, "en");
		assertFalse(opening.isGenerated());
		assertEquals("Fixed introduction", opening.getIntroduction());

		when(chatModelsDao.findByUsesOrGetDefault(ChatModelsUses.INTERNAL_SERVICES)).thenReturn(null);
		assertFalse(service.generateConversationOpening(PIPELINE, null, "en").isGenerated());
	}

	@Test
	void aProviderWithNothingToTellTheModelKeepsItsFixedOpening() throws Exception {
		pipeline.setConversationOpening(ConversationOpeningMode.GENERATED);
		brief = null;
		final ConversationOpening opening = service.generateConversationOpening(PIPELINE, null, "en");
		assertFalse(opening.isGenerated());
		assertEquals("Fixed introduction", opening.getIntroduction());
		verify(model, never()).textResponse(any(), anyMap(), any());
	}

	@Test
	void aProviderThatFailsOrHasNothingForThePersonOpensWithNothing() {
		pipeline.setConversationOpening(ConversationOpeningMode.FIXED);
		final IPipelineConversationOpeningProviderService failing = mock(
				IPipelineConversationOpeningProviderService.class);
		when(providers.findByCode(PIPELINE)).thenReturn(failing);
		when(failing.getFixedOpening(any())).thenThrow(new IllegalStateException("not readable"));
		assertEquals(ConversationOpeningMode.NONE, service.getConversationOpening(PIPELINE, null).getMode());
		final IPipelineConversationOpeningProviderService silent = mock(
				IPipelineConversationOpeningProviderService.class);
		when(providers.findByCode(PIPELINE)).thenReturn(silent);
		assertEquals(ConversationOpeningMode.NONE, service.getConversationOpening(PIPELINE, null).getMode());
	}

	@Test
	void whatTheModelWroteIsReadLineByLine() {
		assertNull(ConversationOpeningServiceImpl.parse(null, 4));
		assertNull(ConversationOpeningServiceImpl.parse("INTRODUCTION: only an introduction", 4));
		final ConversationOpening opening = ConversationOpeningServiceImpl.parse(
				"Sure!\n**introduction:** One.\n\n1. suggestion: A || First?\n2) Suggestion: A again || First?\nSUGGESTION: || \n",
				4);
		assertEquals("One.", opening.getIntroduction());
		// the same question twice is one suggestion, one without a question is none
		assertEquals(1, opening.getSuggestions().size());
		assertEquals("A", opening.getSuggestions().get(0).getLabel());
		assertEquals("First?", opening.getSuggestions().get(0).getQuestion());
		assertSame(null, opening.getSuggestions().get(0).getId());
		assertEquals("English", ConversationOpeningServiceImpl.languageOf(null));
		assertEquals("Italian", ConversationOpeningServiceImpl.languageOf("it"));
	}
}
