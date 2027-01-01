/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.opening;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.config.architect.oss.services.IGSystemConfigurationCatalogService;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatProfileManagementService;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningGenerationBrief;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpeningSuggestion;
import ai.gebo.security.services.IGSecurityService;

/**
 * What a conversation with the configuration architect opens with: chosen by how far
 * the configuration is, told to the administrators only.
 */
public class OssConfigurationArchitectOpeningProviderTest {
	private final IGSecurityService securityService = mock(IGSecurityService.class);
	private final IGKnowledgebaseVisibilityService knowledgeBases = mock(IGKnowledgebaseVisibilityService.class);
	private final IGChatProfileManagementService chatProfiles = mock(IGChatProfileManagementService.class);
	private final IGSystemConfigurationCatalogService catalog = mock(IGSystemConfigurationCatalogService.class);
	private final OssConfigurationArchitectOpeningProvider provider = new OssConfigurationArchitectOpeningProvider(
			securityService, knowledgeBases, chatProfiles, catalog);

	@BeforeEach
	public void anAdministratorOnAnInstallationWithNothingConfigured() throws Exception {
		when(securityService.isCurrentUserAdmin()).thenReturn(true);
		when(knowledgeBases.allVisibleKnowledgebases()).thenReturn(List.of());
		when(chatProfiles.getAccessibleChatprofiles()).thenReturn(List.of());
		when(catalog.getSystemsCatalog()).thenReturn("# Content systems\n");
		when(catalog.getKnowledgeBasesCatalog()).thenReturn("# Knowledge bases\n");
		when(catalog.getChatProfilesCatalog()).thenReturn("# Chat profiles\n");
	}

	@Test
	public void itOpensTheConversationsOfTheArchitectsPipeline() {
		assertEquals(OssConfigurationArchitectPipeline.OSS_CONFIGURATION_ARCHITECT_PIPELINE, provider.getPipelineId());
	}

	@Test
	public void withNothingConfiguredItSaysWhatTheSystemIsForAndStartsFromTheCompany() {
		final ConversationOpening opening = provider.getFixedOpening(null);

		assertEquals(OssConfigurationArchitectOpeningProvider.NOTHING_CONFIGURED, opening.getOpeningId());
		assertTrue(opening.getIntroduction().startsWith("Gebo.ai lets the people of a company ask questions"),
				opening.getIntroduction());
		assertTrue(opening.getIntroduction().contains("tell me about your company"), opening.getIntroduction());
		final ConversationOpeningSuggestion first = opening.getSuggestions().get(0);
		assertEquals("company", first.getId());
		assertTrue(first.getQuestion().contains("ask me about my company"), first.getQuestion());
	}

	@Test
	public void theOpeningFollowsHowFarTheConfigurationIs() throws Exception {
		when(knowledgeBases.allVisibleKnowledgebases()).thenReturn(List.of(new GKnowledgeBase()));
		ConversationOpening opening = provider.getFixedOpening(null);
		assertEquals(OssConfigurationArchitectOpeningProvider.NO_CHAT_PROFILE, opening.getOpeningId());
		assertEquals("chat-profile", opening.getSuggestions().get(0).getId());

		when(chatProfiles.getAccessibleChatprofiles()).thenReturn(List.of(new GChatProfileConfiguration()));
		opening = provider.getFixedOpening(null);
		assertEquals(OssConfigurationArchitectOpeningProvider.CONFIGURED, opening.getOpeningId());
		assertEquals("review", opening.getSuggestions().get(0).getId());
	}

	@Test
	public void everySuggestionHasItsIdItsLabelAndAQuestionWrittenAsThePersonWould() throws Exception {
		for (int state = 0; state < 3; state++) {
			when(knowledgeBases.allVisibleKnowledgebases())
					.thenReturn(state > 0 ? List.of(new GKnowledgeBase()) : List.of());
			when(chatProfiles.getAccessibleChatprofiles())
					.thenReturn(state > 1 ? List.of(new GChatProfileConfiguration()) : List.of());
			final ConversationOpening opening = provider.getFixedOpening(null);
			assertNotNull(opening.getIntroduction());
			assertEquals(OssConfigurationArchitectOpeningProvider.MAX_SUGGESTIONS, opening.getSuggestions().size());
			final Set<String> ids = new HashSet<>();
			for (ConversationOpeningSuggestion suggestion : opening.getSuggestions()) {
				assertTrue(ids.add(suggestion.getId()), "an id twice in " + opening.getOpeningId());
				assertFalse(suggestion.getLabel().isBlank());
				assertTrue(suggestion.getLabel().split(" ").length <= 6, suggestion.getLabel());
				assertTrue(suggestion.getQuestion().matches(".*\\b(I|me|my|our)\\b.*"), suggestion.getQuestion());
			}
		}
	}

	@Test
	public void theModelIsToldTheStateAndTheConfigurationWithoutThePeople() {
		ConversationOpeningGenerationBrief brief = provider.getGenerationBrief(null);

		assertTrue(brief.getAssistant().contains("AI Implementation Consultant"), brief.getAssistant());
		assertTrue(brief.getSituation().startsWith("The installation has no knowledge base yet"), brief.getSituation());
		assertTrue(brief.getSituation().contains("# Content systems") && brief.getSituation().contains("# Knowledge bases")
				&& brief.getSituation().contains("# Chat profiles"), brief.getSituation());
		assertTrue(brief.getGuidance().contains("starts from knowing the company"), brief.getGuidance());
		assertEquals(OssConfigurationArchitectOpeningProvider.MAX_SUGGESTIONS, brief.getMaxSuggestions());
		// an opening names no person
		verify(catalog, never()).getUsersGroupsCatalog();

		when(knowledgeBases.allVisibleKnowledgebases()).thenReturn(List.of(new GKnowledgeBase()));
		brief = provider.getGenerationBrief(null);
		assertTrue(brief.getSituation().startsWith("The installation has knowledge bases and no chat profile yet"),
				brief.getSituation());
	}

	@Test
	public void whoIsNotAnAdministratorIsToldNothing() {
		when(securityService.isCurrentUserAdmin()).thenReturn(false);

		assertNull(provider.getFixedOpening(null));
		assertNull(provider.getGenerationBrief(null));
		verify(catalog, never()).getSystemsCatalog();
		verify(knowledgeBases, never()).allVisibleKnowledgebases();
	}
}
