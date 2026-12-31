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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.rag.support.layer.model.SemanticSearchMetaDataFilter;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.core.contents.security.services.VirtualFilesystemQuery;
import ai.gebo.core.controllers.ContentController;
import ai.gebo.core.controllers.ContentMetaInfosController;
import ai.gebo.core.controllers.KnowledgeBaseController;
import ai.gebo.core.controllers.UserKnowledgeBaseBrowsingController;
import ai.gebo.filesystem.content.handler.GFilesystemContentManagementSystem;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.filesystem.content.handler.IGFilesystemContentManagementSystemHandler;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.llms.chat.client.rest.controllers.GeboUserKnowledgeBaseSemanticSearchController;
import ai.gebo.llms.chat.client.rest.controllers.GeboUserKnowledgeBaseSemanticSearchController.SemanticQueryParam;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.virtualfs.BrowseParam;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.workflows.compute.model.JobSummary;

/**
 * Contents readable by one user only are ingested: another user finds them neither
 * in the hierarchy (knowledge base, project, data source, folders, documents) nor in
 * the vectors, written with a fake embedding model in the embedded store, which
 * answers real searches. What the first user reads is checked each time: the second
 * one is not refused what nobody can find.
 */
public class IngestedContentsAccessIntegrationTest extends AbstractMongoOnlyBaseIntegrationTest {
	private static final String READER = "ingested-reader@gebo.ai";
	private static final String OTHER = "ingested-other@gebo.ai";
	/** In no ACL at all. */
	private static final String STRANGER = "ingested-stranger@gebo.ai";
	private static final String QUERY = "maintenance of the harbour crane";
	private static final Set<String> FILES = Set.of("crane.txt", "ropes.txt");

	@Autowired
	private IGFilesystemContentManagementSystemHandler filesystemHandler;
	@Autowired
	private IGSecurityService security;
	@Autowired
	private IGKnowledgebaseVisibilityService visibility;
	@Autowired
	private KnowledgeBaseController knowledgeBases;
	@Autowired
	private UserKnowledgeBaseBrowsingController browsing;
	@Autowired
	private GeboUserKnowledgeBaseSemanticSearchController searches;
	@Autowired
	private ContentMetaInfosController metaInfos;
	@Autowired
	private ContentController contents;

	/** The ACL is on the knowledge base, everything below takes it. */
	@Test
	public void aKnowledgeBaseOfOneUserIsClosedToTheOthers() throws Exception {
		final List<Integer> reader = readableBy(READER);
		final GFilesystemProjectEndpoint closed = dataSourceIn("closed knowledge base", reader);
		final GFilesystemProjectEndpoint others = dataSourceIn("knowledge base of the other", readableBy(OTHER));
		ingest(closed);
		ingest(others);
		final String kb = knowledgeBaseOf(closed);
		final String othersKb = knowledgeBaseOf(others);
		final Set<String> documents = assertStoredWith(closed, reader);
		final Set<String> othersDocuments = assertStoredWith(others, readableBy(OTHER));

		as(READER);
		final GVirtualFilesystemRoot root = browsing.getKnowledgeBaseRoots(List.of(kb)).getResult().get(0);
		final List<PathInfo> tree = browse(root, kb);
		assertTheTreeIsWhole(tree);
		assertTrue(accessibleKnowledgeBases().contains(kb));
		assertFalse(accessibleKnowledgeBases().contains(othersKb));
		assertReads(documents);
		assertEquals(documents, search(kb, othersKb));

		// the other user has a knowledge base of theirs, and sees nothing but it
		as(OTHER);
		assertTrue(accessibleKnowledgeBases().contains(othersKb));
		assertReads(othersDocuments);
		assertEquals(othersDocuments, search(kb, othersKb));
		assertChunksOf(kb, Set.of());
		assertChunksOf(othersKb, othersDocuments);

		for (String user : List.of(OTHER, STRANGER)) {
			as(user);
			assertFalse(accessibleKnowledgeBases().contains(kb), user);
			assertEquals(List.of(), browsing.getKnowledgeBaseRoots(List.of(kb)).getResult(), user);
			assertEquals(List.of(), browsing.getVisibleKnowledgeBaseByCodes(List.of(kb)), user);
			assertEquals(List.of(), visibility.getVisibleProjectsByKnowledgeBaseCode(kb), user);
			assertEquals(Set.of(), search(kb), user);
			assertNothingBelow(user, root, kb, tree);
			assertReadsNothing(user, closed, documents);
		}
		as(STRANGER);
		assertEquals(Set.of(), search(kb, othersKb));

		impersonateAdminUser();
		cleanPersistent(closed);
		cleanPersistent(others);
	}

	/**
	 * Both users read the knowledge base, one of them only the data source: the
	 * search of the other reaches the vectors, which only their own ACL closes.
	 */
	@Test
	public void aDataSourceOfOneUserIsClosedInAKnowledgeBaseOfBoth() throws Exception {
		final List<Integer> reader = readableBy(READER);
		final List<Integer> both = security.acl().aliasesFor(false, List.of(READER, OTHER), null, AclGrantType.READ);
		GFilesystemProjectEndpoint endpoint = dataSourceIn("knowledge base of both", both);
		endpoint.setAclInherited(false);
		endpoint.setAclAliases(new ArrayList<>(reader));
		endpoint = persistentObjectManager.update(endpoint);
		ingest(endpoint);
		final String kb = knowledgeBaseOf(endpoint);
		final Set<String> documents = assertStoredWith(endpoint, reader);

		as(READER);
		final GVirtualFilesystemRoot root = browsing.getKnowledgeBaseRoots(List.of(kb)).getResult().get(0);
		final List<PathInfo> tree = browse(root, kb);
		assertTheTreeIsWhole(tree);
		assertReads(documents);
		assertEquals(documents, search(kb));
		assertChunksOf(kb, documents);

		as(OTHER);
		assertTrue(accessibleKnowledgeBases().contains(kb));
		final List<PathInfo> seen = browse(root, kb);
		assertEquals(1, seen.size(), () -> "the project, with nothing in it: " + paths(seen));
		assertTrue(seen.get(0).absolutePath.endsWith(endpoint.getParentProjectCode()), () -> paths(seen).toString());
		assertEquals(List.of(),
				visibility.getVisibleProjectsEndpointByParentProjectCode(endpoint.getParentProjectCode()));
		assertEquals(Set.of(), search(kb));
		assertChunksOf(kb, Set.of());
		assertNothingBelow(OTHER, root, kb, tree);
		assertReadsNothing(OTHER, endpoint, documents);

		impersonateAdminUser();
		cleanPersistent(endpoint);
	}

	private static void as(String user) {
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user,
				"NOPASSWORD", List.of(new SimpleGrantedAuthority("USER"))));
	}

	/** The users are in the directory: an ACL names only who exists. */
	private List<Integer> readableBy(String user) {
		for (String known : List.of(READER, OTHER, STRANGER)) {
			if (getUser(known) == null) {
				createUser(known, List.of("USER"));
			}
		}
		return security.acl().aliasesFor(false, List.of(user), null, AclGrantType.READ);
	}

	/** A data source with a file and another one in a folder, in a knowledge base with this ACL. */
	private GFilesystemProjectEndpoint dataSourceIn(String description, List<Integer> acl) throws Exception {
		final GFilesystemProjectEndpoint endpoint = createAndPersist(description, GFilesystemProjectEndpoint.class);
		final GFilesystemContentManagementSystem system = filesystemHandler.getSystem(endpoint);
		final Path folder = Path.of(localFolderDiscoveryService.getLocalPersistentFolder(system, endpoint));
		Files.createDirectories(folder.resolve("inner"));
		Files.writeString(folder.resolve("crane.txt"),
				"The maintenance of the harbour crane is due every spring, before the first ships.");
		Files.writeString(folder.resolve("inner").resolve("ropes.txt"),
				"The ropes of the harbour crane are changed at every maintenance.");
		endpoint.setPath(List.of(VFilesystemReference.from(folder)));
		persistentObjectManager.update(endpoint);
		final GKnowledgeBase knowledgeBase = persistentObjectManager.findById(GKnowledgeBase.class,
				knowledgeBaseOf(endpoint));
		knowledgeBase.setAclAliases(new ArrayList<>(acl));
		knowledgeBases.updateKnowledgeBase(knowledgeBase);
		final GFilesystemProjectEndpoint stored = stored(endpoint);
		assertAcl(acl, stored.getAclAliases());
		return stored;
	}

	private GFilesystemProjectEndpoint stored(GFilesystemProjectEndpoint endpoint) throws Exception {
		return persistentObjectManager.findById(GFilesystemProjectEndpoint.class, endpoint.getCode());
	}

	private String knowledgeBaseOf(GFilesystemProjectEndpoint endpoint) throws Exception {
		final GProject project = getProject(endpoint);
		return project.getRootKnowledgeBaseCode();
	}

	private static void assertAcl(List<Integer> expected, List<Integer> acl) {
		assertTrue(IGAclLifecycle.sameAcl(expected, acl), () -> "expected " + expected + " and not " + acl);
	}

	/** The documents of the data source, which have this ACL on their records and on their vectors. */
	private Set<String> assertStoredWith(GFilesystemProjectEndpoint endpoint, List<Integer> acl) throws Exception {
		final Set<String> codes;
		try (Stream<GDocumentReference> documents = documentReferenceRepository
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(endpoint.getClass().getName(),
						endpoint.getCode())) {
			codes = documents.peek(x -> assertAcl(acl, x.getAclAliases())).map(GDocumentReference::getCode)
					.collect(Collectors.toSet());
		}
		assertEquals(FILES.size(), codes.size());
		// the last vectors are written a little after the end of the ingestion
		final long deadline = System.currentTimeMillis() + 60_000l;
		List<Document> chunks = chunks(knowledgeBaseOf(endpoint), null);
		while (System.currentTimeMillis() < deadline && !codes.equals(codesOf(chunks))) {
			Thread.sleep(500);
			chunks = chunks(knowledgeBaseOf(endpoint), null);
		}
		assertEquals(codes, codesOf(chunks), "every document has to be in the vector store");
		chunks.forEach(x -> assertAcl(acl, ((java.util.Collection<?>) x.getMetadata()
				.get(DocumentMetaInfos.GEBO_ACL_ALIASES)).stream().map(n -> ((Number) n).intValue()).toList()));
		return codes;
	}

	/** What the vector store itself answers, for these ACL aliases or for anybody. */
	private List<Document> chunks(String kb, List<Integer> aliases) {
		final SemanticSearchMetaDataFilter filter = new SemanticSearchMetaDataFilter();
		filter.setKnowledgeBasesCodes(List.of(kb));
		filter.setAclAliases(aliases);
		return embeddingModelRuntimeDao.findByCode(DEFAULT_TEST_EMBEDDING_MODEL_CODE).getVectorStore()
				.similaritySearch(SearchRequest.builder().query(QUERY).topK(1000).filterExpression(filter.build())
						.build());
	}

	private static Set<String> codesOf(List<Document> chunks) {
		return chunks.stream().map(x -> String.valueOf(x.getMetadata().get(DocumentMetaInfos.CONTENT_CODE)))
				.collect(Collectors.toSet());
	}

	/** What the vector store finds for the ACL aliases of the current user. */
	private void assertChunksOf(String kb, Set<String> expected) {
		final List<Integer> aliases = security.getCurrentAclGrantedAccessor(AclGrantType.READ).getAllOwnedAclAliases();
		// without aliases the store is not filtered at all
		assertNotEquals(List.of(), aliases);
		assertEquals(expected, codesOf(chunks(kb, aliases)));
	}

	/** The documents the semantic search of the current user finds. */
	private Set<String> search(String... kbs) throws Exception {
		final SemanticQueryParam param = new SemanticQueryParam();
		param.query = QUERY;
		param.knowledgeBaseCodes = List.of(kbs);
		param.topK = 1000;
		return Set.copyOf(searches.semanticSearch(param));
	}

	private Set<String> accessibleKnowledgeBases() {
		return browsing.getAccessibleRootKnowledgeBases().stream().map(GBaseObject::getCode)
				.collect(Collectors.toSet());
	}

	private List<PathInfo> list(GVirtualFilesystemRoot root, PathInfo path, String kb) throws Exception {
		final BrowseParam param = new BrowseParam();
		param.root = root;
		param.path = path;
		return browsing.browseKnowledgeBasePath(param, List.of(kb)).getResult();
	}

	/** Everything the current user is shown below a knowledge base. */
	private List<PathInfo> browse(GVirtualFilesystemRoot root, String kb) throws Exception {
		final List<PathInfo> found = new ArrayList<>(list(root, null, kb));
		for (int i = 0; i < found.size(); i++) {
			if (found.get(i).folder) {
				found.addAll(list(root, found.get(i), kb));
			}
		}
		return found;
	}

	private static List<String> paths(List<PathInfo> tree) {
		return tree.stream().map(x -> x.absolutePath).toList();
	}

	/** The project, the data source, its folders and its documents. */
	private static void assertTheTreeIsWhole(List<PathInfo> tree) {
		for (String kind : List.of("project:", "endpoint:", "vfolder:", "document:")) {
			assertTrue(tree.stream().anyMatch(x -> x.absolutePath.startsWith(kind)),
					() -> "no " + kind + " in " + paths(tree));
		}
		assertEquals(new TreeSet<>(FILES), tree.stream().filter(x -> x.absolutePath.startsWith("document:"))
				.map(x -> x.name).collect(Collectors.toCollection(TreeSet::new)));
	}

	/** Not even who knows the paths is shown what they hold. */
	private void assertNothingBelow(String user, GVirtualFilesystemRoot root, String kb, List<PathInfo> tree)
			throws Exception {
		for (PathInfo path : tree) {
			assertEquals(List.of(), paths(list(root, path, kb)), user + " " + path.absolutePath);
		}
	}

	/** Each document is found and opened by its code. */
	private void assertReads(Set<String> documents) throws Exception {
		assertEquals(documents, visibility.readableDocumentCodes(documents));
		for (String code : documents) {
			assertEquals(code, metaInfos.getContentMetaInfos(code).code);
			assertTrue(open(code).getContentAsString().contains("harbour crane"), code);
		}
	}

	/** No folder and no document of the data source, however it is asked for. */
	private void assertReadsNothing(String user, GFilesystemProjectEndpoint endpoint, Set<String> documents)
			throws Exception {
		final String kb = knowledgeBaseOf(endpoint);
		final VirtualFilesystemQuery everything = VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of(kb))
				.build();
		assertEquals(0, visibility.browseVisibleVirtualFolders(everything, PageRequest.of(0, 50)).getTotalElements(),
				user);
		assertEquals(0, visibility.browseVisibleDocuments(everything, PageRequest.of(0, 50)).getTotalElements(), user);
		assertEquals(0, visibility.countVisibleDocuments(everything), user);
		assertEquals(List.of(), visibility.getVisibleProjectEndpointRootsByParentEndpoint(endpoint.getCode(),
				endpoint.getClass().getName()), user);
		assertEquals(Set.of(), visibility.readableDocumentCodes(documents), user);
		assertEquals(List.of(), metaInfos.findDocumentReferenceViewByCode(List.copyOf(documents)), user);
		for (String code : documents) {
			assertNull(metaInfos.getContentMetaInfos(code), user + " " + code);
			final MockHttpServletResponse refused = open(code);
			assertEquals(404, refused.getStatus(), user + " " + code);
			assertEquals("", refused.getContentAsString(), user + " " + code);
		}
	}

	private MockHttpServletResponse open(String code) throws Exception {
		final MockHttpServletRequest request = new MockHttpServletRequest();
		request.setParameter("code", code);
		final MockHttpServletResponse response = new MockHttpServletResponse();
		contents.get(request, response);
		return response;
	}

	/** Runs an ingestion of the data source and waits for its end. */
	private void ingest(GFilesystemProjectEndpoint endpoint) throws Exception {
		final GJobStatus job = ingestionJobService.executeSyncJob(stored(endpoint), null,
				GWorkflowType.STANDARD.name(), GStandardWorkflow.INGESTION.name(), null);
		final long deadline = System.currentTimeMillis() + 200_000l;
		JobSummary summary;
		boolean ended;
		do {
			Thread.sleep(1000);
			summary = workflowStatsService.getJobSummary(job.getCode());
			ended = summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished();
		} while (!ended && System.currentTimeMillis() < deadline);
		assertTrue(ended, "the ingestion has to end");
		assertFalse(summary.getWorkflowStatus().isHasErrors(), "the ingestion has to succeed");
	}
}
