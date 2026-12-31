/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.acl.AclGrantType;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.core.contents.security.services.VirtualFilesystemQuery;
import ai.gebo.core.controllers.ContentController;
import ai.gebo.core.controllers.ContentMetaInfosController;
import ai.gebo.core.controllers.ContentMetaInfosController.SearchDocumentByNamePagedParam;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import ai.gebo.knowledgebase.repositories.access.DocumentParentsAccess;
import ai.gebo.architecture.utils.DataPage;
import ai.gebo.security.services.IGSecurityService;

/**
 * The childs of a document a user may not read are not readable, whatever their own
 * ACL says: not listed, not found, not opened by their code. Asked of the database
 * with a user who is not an administrator.
 */
public class ChildDocumentsAccessIntegrationTest extends AbstractBaseIntegrationTest {
	private static final String READER = "childs-reader@gebo.ai";
	private static final String OTHER = "childs-other@gebo.ai";

	@Autowired
	private MongoOperations mongo;
	@Autowired
	private IGKnowledgebaseVisibilityService visibility;
	@Autowired
	private IGSecurityService security;
	@Autowired
	private DocumentParentsAccess parentsAccess;
	@Autowired
	private ContentMetaInfosController metaInfos;
	@Autowired
	private ContentController contents;

	private String kb;
	private String folder;
	private List<Integer> readers;
	private List<Integer> others;

	/**
	 * A folder with: an open ticket and its attachment; a closed ticket with an
	 * attachment the reader is named on, which is the parent of another one (the files
	 * of an attached zip); the childs of a closed parent that was deleted and of one
	 * that was never stored; a document alone.
	 */
	@BeforeEach
	public void aFolderOfDocumentsWithChilds() {
		kb = "childs-kb-" + UUID.randomUUID();
		folder = kb + "/folder";
		readers = aclOf(List.of(READER), null, AclGrantType.READ);
		others = aclOf(List.of(OTHER), null, AclGrantType.READ);
		final GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode(kb);
		knowledgeBase.setDescription("Documents with childs");
		knowledgeBase.setAclAliases(new ArrayList<>(readers));
		mongo.save(knowledgeBase);
		document("open", null, true, false, readers);
		document("open-file", "open", false, false, readers);
		document("open-secret", "open", false, false, others);
		document("closed", null, true, false, others);
		document("closed-file", "closed", true, false, readers);
		document("closed-file-entry", "closed-file", false, false, readers);
		document("deleted", null, true, true, others);
		document("deleted-file", "deleted", false, false, readers);
		document("orphan-file", "never-stored", false, false, readers);
		document("alone", null, false, false, readers);
	}

	private String code(String name) {
		return kb + "/" + name;
	}

	private void document(String name, String parent, boolean hasChilds, boolean deleted, List<Integer> acl) {
		final GDocumentReference document = new GDocumentReference();
		document.setCode(code(name));
		document.setName(name);
		document.setRootKnowledgebaseCode(kb);
		document.setParentVirtualFolderCode(folder);
		document.setParentDocumentCode(parent != null ? code(parent) : null);
		document.setHasChilds(hasChilds);
		document.setDeleted(deleted);
		document.setContentType("text/plain");
		document.setArtificiallyGeneratedContent("Text of " + name);
		document.setAclAliases(new ArrayList<>(acl));
		mongo.save(document);
	}

	private static void asTheReader() {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(READER,
				"NOPASSWORD", List.of(new SimpleGrantedAuthority("USER"))));
	}

	private static List<String> names(List<GDocumentReference> documents) {
		return documents.stream().map(GDocumentReference::getName).sorted().toList();
	}

	private Page<GDocumentReference> page(int number, int size) {
		return visibility.browseVisibleDocuments(VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of(kb))
				.parentVirtualFolderCode(folder).build(), PageRequest.of(number, size));
	}

	@Test
	public void aFolderListsNoChildAndNothingOfAClosedParent() {
		asTheReader();
		assertEquals(List.of("alone", "open", "orphan-file"), names(visibility.getVisibleChildDocuments(folder)));

		final Page<GDocumentReference> first = page(0, 2);
		assertEquals(3, first.getTotalElements());
		assertEquals(List.of("alone", "open"), first.getContent().stream().map(GDocumentReference::getName).toList());
		assertEquals(List.of("orphan-file"), names(page(1, 2).getContent()));

		assertEquals(List.of("open-file"), names(visibility.getVisibleChildDocumentsOfDocument(code("open"))));
		assertEquals(List.of(), visibility.getVisibleChildDocumentsOfDocument(code("closed")));
		assertEquals(List.of(), visibility.getVisibleChildDocumentsOfDocument(code("closed-file")));
	}

	@Test
	public void anAdministratorSeesEveryParentAndEveryChildUnderIt() {
		assertEquals(List.of("alone", "closed", "open"),
				names(page(0, 50).getContent()).stream().filter(x -> !x.endsWith("-file")).toList());
		// the childs of what is not there stay in the folder, the others are under their parent
		assertEquals(List.of("deleted-file", "orphan-file"),
				names(page(0, 50).getContent()).stream().filter(x -> x.endsWith("-file")).toList());
		assertEquals(5, page(0, 2).getTotalElements());
		assertEquals(List.of("open-file", "open-secret"),
				names(visibility.getVisibleChildDocumentsOfDocument(code("open"))));
		assertEquals(List.of("closed-file-entry"),
				names(visibility.getVisibleChildDocumentsOfDocument(code("closed-file"))));
		assertTrue(security.isCanReadContent(mongo.findById(code("closed-file-entry"), GDocumentReference.class)));
	}

	@Test
	public void aChildOfAClosedParentIsNotFound() {
		asTheReader();
		final List<String> all = List.of("open", "open-file", "open-secret", "closed", "closed-file",
				"closed-file-entry", "deleted-file", "orphan-file", "alone").stream().map(this::code).toList();
		final Set<String> readable = Set.of(code("open"), code("open-file"), code("orphan-file"), code("alone"));
		assertEquals(readable, Set.copyOf(visibility.readableDocumentCodes(all)));
		assertEquals(readable, Set.copyOf(metaInfos.findDocumentReferenceViewByCode(all).stream()
				.map(DocumentReferenceView::getCode).toList()));
		// what the searches leave out of what the stores found
		assertEquals(Set.of(code("closed-file"), code("closed-file-entry"), code("deleted-file")),
				parentsAccess.hiddenByParents(
						List.of(code("open-file"), code("closed-file"), code("closed-file-entry"), code("deleted-file"),
								code("orphan-file"), code("alone")),
						security.getCurrentAclGrantedAccessor(AclGrantType.READ).getAllOwnedAclAliases()));

		final SearchDocumentByNamePagedParam byName = new SearchDocumentByNamePagedParam();
		byName.name = "-file";
		byName.knowledgeBaseCodes = List.of(kb);
		byName.page = new DataPage();
		byName.page.setPage(0);
		byName.page.setPageSize(10);
		final Page<DocumentReferenceView> found = metaInfos.searchByDocumentNamePaged(byName);
		assertEquals(Set.of(code("open-file"), code("orphan-file")),
				Set.copyOf(found.getContent().stream().map(DocumentReferenceView::getCode).toList()));
		assertEquals(2, found.getTotalElements());
		assertEquals(2, metaInfos.searchByDocumentName(byName).size());

		final VirtualFilesystemQuery search = VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of(kb))
				.nameContains("-file").build();
		assertEquals(List.of("open-file", "orphan-file"),
				names(visibility.browseVisibleDocuments(search, PageRequest.of(0, 50)).getContent()));
		assertEquals(2, visibility.countVisibleDocuments(search));

		// by their codes, only the ones the reader may read
		final VirtualFilesystemQuery byCodes = VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of(kb))
				.codes(List.of(code("alone"), code("closed"), code("never-stored"))).build();
		assertEquals(List.of("alone"), names(visibility.browseVisibleDocuments(byCodes, PageRequest.of(0, 50)).getContent()));
	}

	@Test
	public void aChildOfAClosedParentIsNotOpenedByItsCode() throws Exception {
		asTheReader();
		for (String name : List.of("open", "open-file", "orphan-file", "alone")) {
			assertTrue(security.isCanReadContent(mongo.findById(code(name), GDocumentReference.class)), name);
			assertEquals(code(name), metaInfos.getContentMetaInfos(code(name)).code);
			assertEquals("Text of " + name, download(name).getContentAsString());
		}
		for (String name : List.of("open-secret", "closed", "closed-file", "closed-file-entry", "deleted-file")) {
			assertFalse(security.isCanReadContent(mongo.findById(code(name), GDocumentReference.class)), name);
			assertNull(metaInfos.getContentMetaInfos(code(name)), name);
			final MockHttpServletResponse refused = download(name);
			assertEquals(404, refused.getStatus(), name);
			assertEquals("", refused.getContentAsString(), name);
		}
	}

	private MockHttpServletResponse download(String name) throws Exception {
		final MockHttpServletRequest request = new MockHttpServletRequest();
		request.setParameter("code", code(name));
		final MockHttpServletResponse response = new MockHttpServletResponse();
		contents.get(request, response);
		return response;
	}
}
