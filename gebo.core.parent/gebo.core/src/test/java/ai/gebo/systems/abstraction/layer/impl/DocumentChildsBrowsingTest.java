/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.systems.abstraction.layer.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.model.virtualfs.BrowseParam;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.security.services.IGSecurityService;

/**
 * A document with childs is browsed as a folder is: its listing is its child
 * documents.
 */
class DocumentChildsBrowsingTest {
	private final IGKnowledgebaseVisibilityService visibility = mock(IGKnowledgebaseVisibilityService.class);
	private final IGPersistentObjectManager persistence = mock(IGPersistentObjectManager.class);
	private final IGSecurityService security = mock(IGSecurityService.class);
	private final GKnowledgeBaseBrowsingServiceImpl browsing = new GKnowledgeBaseBrowsingServiceImpl(visibility,
			persistence, security);
	private final GDocumentReference ticket = document("ticket", null);
	private final GDocumentReference attachment = document("attachment", "ticket");

	private static GDocumentReference document(String code, String parent) {
		GDocumentReference document = new GDocumentReference();
		document.setCode(code);
		document.setName(code);
		document.setParentDocumentCode(parent);
		document.setHasChilds(parent == null);
		return document;
	}

	@BeforeEach
	void aTicketWithAnAttachment() throws Exception {
		when(persistence.findById(GDocumentReference.class, "ticket")).thenReturn(ticket);
		when(visibility.getVisibleChildDocumentsOfDocument("ticket")).thenReturn(List.of(attachment));
	}

	private List<PathInfo> browse(String path) throws Exception {
		BrowseParam param = new BrowseParam();
		param.root = new GVirtualFilesystemRoot();
		param.root.setCode("knowledgebase:kb");
		param.path = new PathInfo();
		param.path.absolutePath = path;
		return browsing.browse(param, null).getResult();
	}

	@Test
	void aFolderTellsItsDocumentsWithChilds() throws Exception {
		GVirtualFolder folder = new GVirtualFolder();
		when(persistence.findById(GVirtualFolder.class, "folder")).thenReturn(folder);
		when(security.isCanReadContent(folder)).thenReturn(true);
		when(visibility.getVisibleChildVirtualFolders("folder")).thenReturn(List.of());
		when(visibility.getVisibleChildDocuments("folder")).thenReturn(List.of(ticket));

		List<PathInfo> listed = browse("vfolder:folder");

		assertEquals(1, listed.size());
		assertFalse(listed.get(0).folder, "a document with childs is still a document");
		assertTrue(listed.get(0).hasChilds);
	}

	@Test
	void aDocumentListsItsChildsNotDeleted() throws Exception {
		when(security.isCanReadContent(ticket)).thenReturn(true);
		assertEquals(List.of("document:attachment"), browse("document:ticket").stream().map(x -> x.absolutePath).toList());
		attachment.setDeleted(true);
		assertTrue(browse("document:ticket").isEmpty());
	}

	@Test
	void theDocumentsChosenInTheTreeAreFound() throws Exception {
		ai.gebo.model.virtualfs.VFilesystemReference chosen = new ai.gebo.model.virtualfs.VFilesystemReference();
		chosen.root = new GVirtualFilesystemRoot();
		chosen.root.setCode("knowledgebase:kb");
		chosen.path = new PathInfo();
		chosen.path.absolutePath = "document:ticket";
		assertEquals(List.of(ticket), browsing.getReferences(List.of(chosen)).getDocuments());
	}

	@Test
	void aDocumentTheUserCannotReadListsNothing() throws Exception {
		assertTrue(browse("document:ticket").isEmpty());
		assertTrue(browse("document:unknown").isEmpty());
		verify(visibility, never()).getVisibleChildDocumentsOfDocument(any());
	}
}
