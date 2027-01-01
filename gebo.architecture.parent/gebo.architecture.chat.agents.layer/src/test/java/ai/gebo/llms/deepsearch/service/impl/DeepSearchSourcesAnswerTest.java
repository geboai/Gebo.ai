/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.deepsearch.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.documents.cache.service.IDocumentsChunkService;
import ai.gebo.architecture.multithreading.IGeboThreadManager;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.llms.abstraction.layer.model.GChatAnswerChunk;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.chat.abstraction.layer.session.model.CSSConsolidatedChatHistory;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMChatRequestResources;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineExecutionRuntimeData;
import ai.gebo.llms.chat.pipelines.service.ISinkUIEmitter;
import ai.gebo.llms.deepsearch.config.DeepSearchDefaultConfig;
import ai.gebo.llms.deepsearch.service.IGDeepSearchConfigProvider;
import ai.gebo.llms.deepsearch.service.IGInternalKnlowledgeBaseRagDeepSearchService;
import ai.gebo.llms.deepsearch.service.IGReactiveDeepSearchDataSourceService;
import ai.gebo.llms.deepsearch.service.IGReactiveDeepSearchDataSourceService.DocumentWithSearchResult;
import ai.gebo.llms.deepsearch.service.IGReactiveEnabledDeepSearchDataSourceLookupService;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

/** The answer of a deep search: written once, and over more sources asked as the person asking. */
class DeepSearchSourcesAnswerTest {
	private final IGReactiveEnabledDeepSearchDataSourceLookupService sources = mock(
			IGReactiveEnabledDeepSearchDataSourceLookupService.class);
	private final IGPromptConfigDao prompts = mock(IGPromptConfigDao.class);
	private final DeepSearchDefaultConfig config = new DeepSearchDefaultConfig();
	private final IGConfigurableChatModel model = mock(IGConfigurableChatModel.class);
	/** Who each answer of the model was asked as. */
	private final List<String> askedAs = new CopyOnWriteArrayList<>();
	/** What the final answer was given. */
	private final List<String> contributions = new CopyOnWriteArrayList<>();

	@BeforeEach
	void setUp() throws Exception {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken("ann", null, List.of()));
		when(model.getContextLength()).thenReturn(100_000);
		when(prompts.findByPromptUse(any())).thenAnswer(call -> {
			final GPromptTemplateConfig prompt = new GPromptTemplateConfig();
			prompt.setPromptUse(call.getArgument(0));
			return prompt;
		});
		when(model.streamStringResponse(any(), any(), any())).thenReturn(Flux.just("partial"));
		when(model.streamAnswer(any(), any(), any())).thenAnswer(call -> {
			final Authentication who = SecurityContextHolder.getContext().getAuthentication();
			askedAs.add(who != null ? who.getName() : "nobody");
			if (call.<Map<String, Object>>getArgument(1).get(IChatRequestContext.DOCUMENTS_PROMPT_PARAM) instanceof List<?> l) {
				l.forEach(told -> contributions.add(told.toString()));
			}
			return Flux.just(new GChatAnswerChunk("written", "", false, null, List.of(), null, List.of()))
					.publishOn(Schedulers.parallel());
		});
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void nothingFoundInOneSourceIsToldOnce() throws Exception {
		assertEquals("written", deepSearch(source("one")));
		assertEquals(1, askedAs.size());
	}

	@Test
	void nothingFoundInOneSourceIsToldOnceWithoutTheSufficiencyCheck() throws Exception {
		config.setSufficiencyCheckEnabled(false);

		assertEquals("written", deepSearch(source("one")));
		assertEquals(1, askedAs.size());
	}

	@Test
	void theAnswerOverMoreSourcesIsAskedAsThePersonAsking() throws Exception {
		assertEquals("written", deepSearch(source("one", "text"), source("two", "text")));
		assertEquals(Set.of("ann"), Set.copyOf(askedAs));
	}

	@Test
	void theAnswerIsToldWhichSourceGaveNothing() throws Exception {
		deepSearch(source("one", "text"), source("two"));

		assertEquals(1, askedAs.size());
		assertEquals(2, contributions.size());
		assertTrue(contributions.contains("partial"));
		assertTrue(contributions.stream().anyMatch(told -> told.contains("Source searched: two search. ")
				&& told.contains("gave no document")));
	}

	@Test
	void theAnswerIsToldWhichSearchFailed() throws Exception {
		final IGReactiveDeepSearchDataSourceService failing = source("two");
		when(failing.streamSearchResults(any(), any(), any(), any(), any(), anyInt()))
				.thenReturn(Flux.error(new IllegalStateException("refused")));
		deepSearch(source("one", "text"), failing);

		assertEquals(1, askedAs.size());
		assertTrue(contributions.stream().anyMatch(told -> told.contains("Source searched: two search. ")
				&& told.contains("could not be completed")));
	}

	@Test
	void nothingFoundInMoreSourcesIsToldOnceByTheModel() throws Exception {
		assertEquals("written", deepSearch(source("one"), source("two")));
		assertEquals(List.of("ann"), askedAs);
	}

	private static IGReactiveDeepSearchDataSourceService source(String id, String... texts) throws Exception {
		final IGReactiveDeepSearchDataSourceService source = mock(IGReactiveDeepSearchDataSourceService.class);
		when(source.getHandlerId()).thenReturn(id);
		when(source.getDescription(any())).thenReturn(id + " search");
		when(source.streamSearchResults(any(), any(), any(), any(), any(), anyInt())).thenReturn(
				Flux.fromArray(texts).map(text -> new DocumentWithSearchResult(new SearchResult(), new Document(text)))
						.publishOn(Schedulers.parallel()));
		return source;
	}

	/** The answer of a search of the sources, each ending on a thread that knows nobody. */
	private String deepSearch(IGReactiveDeepSearchDataSourceService... searched) throws Exception {
		when(sources.enabledDataSources(any())).thenReturn(List.of(searched));
		final IGeboThreadManager threads = mock(IGeboThreadManager.class);
		when(threads.getScheduler()).thenReturn(Schedulers.parallel());
		final GeboChatRequest request = new GeboChatRequest();
		request.setId("request-1");
		request.setQuery("question");
		// the real one: the sources read it at once, and mocks made on demand are not for more threads
		final LLMChatRequestResources resources = new LLMChatRequestResources();
		resources.setCurrentRequest(request);
		resources.setChathistory(new CSSConsolidatedChatHistory());
		final ChatPipelineExecutionRuntimeData runtime = new ChatPipelineExecutionRuntimeData(null, 10_000, resources,
				null, null, true, null);
		runtime.setChatResponse(new GeboChatResponse());
		new FullReactiveDeepsearchWorker(mock(IGChatModelRuntimeConfigurationDao.class),
				mock(IGEmbeddingModelRuntimeConfigurationDao.class), threads, prompts,
				mock(IGInternalKnlowledgeBaseRagDeepSearchService.class), config, null, null,
				sources, mock(IDocumentsChunkService.class), mock(IGDeepSearchConfigProvider.class),
				new DeepSearchAnalysis(mock(IGChatModelRuntimeConfigurationDao.class),
						mock(IGEmbeddingModelRuntimeConfigurationDao.class), prompts, config))
				.streamDeepSearch(runtime, mock(ISinkUIEmitter.class), model, model,
						Arrays.stream(searched).map(IGReactiveDeepSearchDataSourceService::getHandlerId).toList(), 5, 5)
				.blockLast(Duration.ofSeconds(10));
		return runtime.getChatResponse().getQueryResponse();
	}
}
