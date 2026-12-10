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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import ai.gebo.llms.abstraction.layer.vectorstores.IGExtendedVectorStore;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedAccessor;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.llms.chat.client.rest.controllers.GeboUserKnowledgeBaseSemanticSearchController.SemanticQueryParam;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.security.services.IGSecurityService;

/**
 * Pins that the users' semantic search searches only the asked knowledge bases
 * the user can see and, when the contents access control is enforced, only the
 * documents the user can read.
 */
class GeboUserKnowledgeBaseSemanticSearchControllerTest {
	private GeboUserKnowledgeBaseSemanticSearchController controller;
	private IGKnowledgebaseVisibilityService visibility;
	private IGSecurityService security;
	private IGExtendedVectorStore vectorStore;

	@BeforeEach
	void setUp() {
		controller = new GeboUserKnowledgeBaseSemanticSearchController();
		visibility = mock(IGKnowledgebaseVisibilityService.class);
		security = mock(IGSecurityService.class);
		vectorStore = mock(IGExtendedVectorStore.class);
		final IGEmbeddingModelRuntimeConfigurationDao models = mock(IGEmbeddingModelRuntimeConfigurationDao.class);
		final IGConfigurableEmbeddingModel model = mock(IGConfigurableEmbeddingModel.class);
		when(model.getVectorStore()).thenReturn(vectorStore);
		when(models.defaultHandler()).thenReturn(model);
		when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(
				new Document("text", Map.of(DocumentMetaInfos.CONTENT_CODE, "visible-kb/pj/ds/a.txt"))));
		controller.embeddingModelsDao = models;
		controller.visibilityService = visibility;
		controller.securityService = security;
	}

	private static GKnowledgeBase kb(String code) {
		final GKnowledgeBase kb = new GKnowledgeBase();
		kb.setCode(code);
		return kb;
	}

	private static SemanticQueryParam query(String... knowledgeBases) {
		final SemanticQueryParam param = new SemanticQueryParam();
		param.query = "relay limits";
		param.knowledgeBaseCodes = List.of(knowledgeBases);
		param.topK = 5;
		return param;
	}

	private String searchedFilter() {
		final ArgumentCaptor<SearchRequest> request = ArgumentCaptor.forClass(SearchRequest.class);
		verify(vectorStore).similaritySearch(request.capture());
		return request.getValue().getFilterExpression().toString();
	}

	@Test
	void knowledgeBasesTheUserCannotSeeAreNotSearched() throws Exception {
		when(visibility.getVisibleKnowledgeBaseByCodes(List.of("hidden-kb", "no-such-kb"))).thenReturn(List.of());

		assertTrue(controller.semanticSearch(query("hidden-kb", "no-such-kb")).isEmpty());
		verify(vectorStore, never()).similaritySearch(any(SearchRequest.class));
	}

	@Test
	void onlyTheVisibleKnowledgeBasesAreSearched() throws Exception {
		when(visibility.getVisibleKnowledgeBaseByCodes(List.of("visible-kb", "hidden-kb")))
				.thenReturn(List.of(kb("visible-kb")));

		assertEquals(List.of("visible-kb/pj/ds/a.txt"), controller.semanticSearch(query("visible-kb", "hidden-kb")));
		final String filter = searchedFilter();
		assertTrue(filter.contains("visible-kb"), filter);
		assertFalse(filter.contains("hidden-kb"), filter);
		assertFalse(filter.contains(DocumentMetaInfos.GEBO_ACL_ALIASES), filter);
		assertTrue(filter.contains("FILE_NAME"), "the contents' vectors only: " + filter);
	}

	@Test
	void withTheAccessControlEnforcedOnlyTheReadableDocumentsAreSearched() throws Exception {
		when(visibility.getVisibleKnowledgeBaseByCodes(List.of("visible-kb"))).thenReturn(List.of(kb("visible-kb")));
		when(security.isContentAclEnforced()).thenReturn(true);
		final IAclGrantedAccessor accessor = mock(IAclGrantedAccessor.class);
		when(accessor.getAllOwnedAclAliases()).thenReturn(List.of(4242, 4343));
		when(security.getCurrentAclGrantedAccessor(AclGrantType.READ)).thenReturn(accessor);

		// found by the store, and of a parent the user may not read: not given
		when(visibility.readableDocumentCodes(any())).thenReturn(java.util.Set.of());
		assertTrue(controller.semanticSearch(query("visible-kb")).isEmpty());
		final String filter = searchedFilter();
		assertTrue(filter.contains(DocumentMetaInfos.GEBO_ACL_ALIASES), filter);
		assertTrue(filter.contains("4242") && filter.contains("4343"), filter);
	}

	@Test
	void noKnowledgeBaseAskedSearchesNothing() throws Exception {
		assertTrue(controller.semanticSearch(query()).isEmpty());
		verify(vectorStore, never()).similaritySearch(any(SearchRequest.class));
	}
}
