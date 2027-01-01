/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.core.contents.security.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedAccessor;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.services.VirtualFilesystemQuery;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.KnowledgeBaseRepository;
import ai.gebo.knowledgebase.repositories.ProjectRepository;
import ai.gebo.knowledgebase.repositories.VirtualFolderRepository;
import ai.gebo.knowledgebase.repositories.access.DocumentParentsAccess;
import ai.gebo.knowledgebase.repositories.access.DocumentsReadAccess;
import ai.gebo.security.services.IGSecurityService;

/**
 * Pins the paged queries of the visible folders and documents: always inside the
 * query's knowledge bases, never deleted, the user's ACL aliases when the platform
 * uses them, each other criterion only when set.
 */
class VisibleVirtualFilesystemBrowsingTest {

	private IGSecurityService security;
	private MongoOperations mongo;
	private DocumentReferenceRepository documents;
	private DocumentParentsAccess parents;
	private GKnowledgebaseVisibilityServiceImpl service;

	@BeforeEach
	void setUp() {
		security = mock(IGSecurityService.class);
		mongo = mock(MongoOperations.class);
		documents = mock(DocumentReferenceRepository.class);
		parents = mock(DocumentParentsAccess.class);
		// no parent hides anything unless a test says so
		when(parents.withReadableParents(any(), any())).thenAnswer(call -> call.getArgument(0));
		service = new GKnowledgebaseVisibilityServiceImpl(mock(KnowledgeBaseRepository.class), security,
				mock(ProjectRepository.class), mock(IGPersistentObjectManager.class), mock(VirtualFolderRepository.class),
				documents, mongo, parents, new DocumentsReadAccess(documents, parents));
	}

	private void aclBasedUser(List<Integer> aliases) {
		when(security.isCurrentUserAdmin()).thenReturn(false);
		// the one gate: not an administrator, no product bypass
		when(security.isContentAclEnforced()).thenReturn(true);
		IAclGrantedAccessor accessor = mock(IAclGrantedAccessor.class);
		when(accessor.getAllOwnedAclAliases()).thenReturn(aliases);
		when(security.getCurrentAclGrantedAccessor(AclGrantType.READ)).thenReturn(accessor);
	}

	@Test
	void theCriteriaKeepTheScopeTheAclAndTheGivenFilters() {
		aclBasedUser(List.of(3, 4));
		VirtualFilesystemQuery query = VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of("kb1"))
				.projectEndpointCode("ep").nameContains("a.b (c)").uniqueIds(List.of(7L)).codes(List.of("doc-7")).build();

		String json = new Query(service.visibleCriteria(query)).getQueryObject().toJson();

		assertTrue(json.contains("\"rootKnowledgebaseCode\": {\"$in\": [\"kb1\"]}"), json);
		assertTrue(json.contains("\"deleted\": {\"$ne\": true}"), json);
		assertTrue(json.contains("\"projectEndpointReference.code\": \"ep\""), json);
		assertTrue(json.contains("\"aclAliases\": {\"$in\": [3, 4]}"), json);
		assertTrue(json.contains("\"uniqueId\": {\"$in\": [7]}"), json);
		assertTrue(json.contains("\"code\": {\"$in\": [\"doc-7\"]}"), json);
		// the name part is quoted, not a pattern
		assertTrue(json.contains("\\\\Qa.b (c)\\\\E"), json);
		assertFalse(json.contains("parentProjectCode"), json);
		assertFalse(json.contains("parentVirtualFolderCode"), json);
	}

	@Test
	void anAdminHasNoAclCriterionAndRootsOnlyMeansInNoFolder() {
		when(security.isCurrentUserAdmin()).thenReturn(true);
		VirtualFilesystemQuery query = VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of("kb1")).rootsOnly(true)
				.build();

		String json = new Query(service.visibleCriteria(query)).getQueryObject().toJson();

		assertFalse(json.contains("aclAliases"), json);
		assertTrue(json.contains("\"parentVirtualFolderCode\": null"), json);
	}

	@Test
	void aFolderListsAChildOnlyWhenItsParentIsNotThere() {
		GDocumentReference ticket = new GDocumentReference();
		ticket.setCode("ticket");
		ticket.setHasChilds(true);
		GDocumentReference attachment = new GDocumentReference();
		attachment.setCode("attachment");
		attachment.setParentDocumentCode("ticket");
		when(documents.findByParentVirtualFolderCode("folder"))
				.thenAnswer(call -> java.util.stream.Stream.of(attachment, ticket));
		assertEquals(List.of(ticket), service.getVisibleChildDocuments("folder"));
		ticket.setDeleted(true);
		assertEquals(List.of(attachment, ticket), service.getVisibleChildDocuments("folder"));
		// the user may not read the ticket: its attachment is not readable either
		aclBasedUser(List.of(3));
		when(documents.findByParentVirtualFolderCodeAndAclAliasesIn("folder", List.of(3)))
				.thenReturn(java.util.stream.Stream.of(attachment));
		when(parents.withReadableParents(List.of(attachment), List.of(3))).thenReturn(List.of());
		assertEquals(List.of(), service.getVisibleChildDocuments("folder"));
	}

	@Test
	void thePagesLeaveOutTheChildsOfTheParentsTheUserCannotRead() {
		aclBasedUser(List.of(3));
		when(parents.unreadableParents(any(), eq(List.of(3)))).thenReturn(Set.of("ticket"));
		VirtualFilesystemQuery query = VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of("kb1")).build();

		String json = new Query(service.visibleDocumentsCriteria(query)).getQueryObject().toJson();

		assertTrue(json.contains("\"parentDocumentCode\": {\"$nin\": [\"ticket\"]}"), json);
		assertTrue(json.contains("\"aclAliases\": {\"$in\": [3]}"), json);
	}

	@Test
	void onlyWhatAFolderListsIsAHierarchyASearchInItIsNot() {
		assertTrue(VirtualFilesystemQuery.builder().parentVirtualFolderCode("folder").build().isFolderListing());
		assertTrue(VirtualFilesystemQuery.builder().rootsOnly(true).build().isFolderListing());
		assertFalse(VirtualFilesystemQuery.builder().build().isFolderListing());
		assertFalse(VirtualFilesystemQuery.builder().parentVirtualFolderCode("folder").nameContains("a").build()
				.isFolderListing());
		assertFalse(VirtualFilesystemQuery.builder().parentVirtualFolderCode("folder").parentDocumentCode("ticket")
				.build().isFolderListing());
	}

	@Test
	void theChildsOfADocumentAreReadWithTheAclOfTheUser() {
		GDocumentReference child = new GDocumentReference();
		when(documents.findByParentDocumentCode("ticket")).thenReturn(java.util.stream.Stream.of(child, child));
		when(documents.findByParentDocumentCodeAndAclAliasesIn("ticket", List.of(3)))
				.thenReturn(java.util.stream.Stream.of(child));
		assertEquals(2, service.getVisibleChildDocumentsOfDocument("ticket").size());
		aclBasedUser(List.of(3));
		assertEquals(1, service.getVisibleChildDocumentsOfDocument("ticket").size());

		String json = new Query(service.visibleCriteria(VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of("kb1"))
				.parentDocumentCode("ticket").build())).getQueryObject().toJson();
		assertTrue(json.contains("\"parentDocumentCode\": \"ticket\""), json);
	}

	@Test
	void withoutKnowledgeBasesNothingIsQueried() {
		assertNull(service.visibleCriteria(VirtualFilesystemQuery.builder().build()));
		Page<GDocumentReference> page = service.browseVisibleDocuments(new VirtualFilesystemQuery(), PageRequest.of(0, 50));
		assertEquals(0, page.getTotalElements());
		assertEquals(0, service.countVisibleDocuments(new VirtualFilesystemQuery()));
		verifyNoInteractions(mongo);
	}

	@Test
	void aPageIsReadWithItsTotal() {
		when(security.isCurrentUserAdmin()).thenReturn(true);
		GDocumentReference document = new GDocumentReference();
		document.setCode("d1");
		when(mongo.count(any(Query.class), eq(GDocumentReference.class))).thenReturn(200L);
		when(mongo.find(any(Query.class), eq(GDocumentReference.class))).thenReturn(List.of(document));

		Page<GDocumentReference> page = service.browseVisibleDocuments(
				VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of("kb1")).build(), PageRequest.of(2, 50));

		assertEquals(200L, page.getTotalElements());
		assertEquals(List.of(document), page.getContent());
		ArgumentCaptor<Query> read = ArgumentCaptor.forClass(Query.class);
		verify(mongo).find(read.capture(), eq(GDocumentReference.class));
		assertEquals(100L, read.getValue().getSkip());
		assertEquals(50, read.getValue().getLimit());
	}
}
