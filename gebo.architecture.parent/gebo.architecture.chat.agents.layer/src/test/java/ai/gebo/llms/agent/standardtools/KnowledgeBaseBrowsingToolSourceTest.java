/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.ai.service.ToolsTokenBudget;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.core.contents.security.services.VirtualFilesystemQuery;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.BrowseProjectEndpointsParam;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.BrowseDocumentsParam;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.BrowseVirtualFilesystemParam;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.CountDocumentsParam;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.DocumentContent;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.DocumentContentsParam;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.DocumentsCount;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.FindDocumentsParam;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.FoundDocumentItem;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.ListPage;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.PageParam;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseBrowsingToolSource.VirtualFilesystemItem;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseDocumentChunksReader.DocumentChunks;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.EmbedType;

/**
 * Pins the knowledge base browsing tools: limited to the chat's visible knowledge
 * bases, paged (50 by default, 200 at most), the folders and documents with their
 * uniqueId, the documents read whole from their chunks in the vector store within
 * the room.
 */
class KnowledgeBaseBrowsingToolSourceTest {

	private IGKnowledgebaseVisibilityService visibility;
	private KnowledgeBaseDocumentChunksReader reader;
	private KnowledgeBaseDocumentIdentitySearch identity;

	@SuppressWarnings("unchecked")
	private static <T> ObjectProvider<T> provider(T value) {
		ObjectProvider<T> provider = mock(ObjectProvider.class);
		when(provider.getObject()).thenReturn(value);
		when(provider.getIfAvailable()).thenReturn(value);
		return provider;
	}

	/** The knowledge bases of a chat, as its chat profile gives them (children included). */
	private static List<String> chat(String... codes) {
		return List.of(codes);
	}

	private static GDocumentReference document(long uniqueId, String code, String name) {
		GDocumentReference document = new GDocumentReference();
		document.setUniqueId(uniqueId);
		document.setCode(code);
		document.setName(name);
		return document;
	}

	private static Document chunk(String content) {
		return new Document(content);
	}

	@BeforeEach
	void setUp() {
		visibility = mock(IGKnowledgebaseVisibilityService.class);
		reader = mock(KnowledgeBaseDocumentChunksReader.class);
		identity = mock(KnowledgeBaseDocumentIdentitySearch.class);
	}

	private KnowledgeBaseBrowsingToolSource tools() {
		return new KnowledgeBaseBrowsingToolSource(provider(visibility), provider(reader), provider(identity),
				provider((ai.gebo.llms.chat.abstraction.layer.config.GeboRagSearchConfig) null));
	}

	@Test
	void theScopeIsTheKnowledgeBasesOfTheChat() {
		KnowledgeBaseBrowsingToolSource tools = tools();

		assertEquals(List.of("kb1", "kb1-child"), tools.scope(chat("kb1", "kb1-child"), null));
		assertEquals(List.of("kb1-child"), tools.scope(chat("kb1", "kb1-child"), "kb1-child"));
		assertEquals(List.of(), tools.scope(chat("kb1", "kb1-child"), "other"));
		// a chat without knowledge bases reads none, never all the visible ones
		assertEquals(List.of(), tools.scope(chat(), null));
		assertEquals(List.of(), tools.scope(null, null));
		verifyNoInteractions(visibility);
	}

	@Test
	void theToolsReadTheKnowledgeBasesOfTheChatTheyAreCalledFor() {
		when(visibility.countVisibleDocuments(any(VirtualFilesystemQuery.class))).thenReturn(4L);
		org.springframework.ai.tool.ToolCallback count = tools().getToolCallbacks().stream()
				.filter(x -> x.getToolDefinition().name().equals(KnowledgeBaseBrowsingToolSource.COUNT_DOCUMENTS_TOOL))
				.findFirst().orElseThrow();

		String answer = count.call("{}", new org.springframework.ai.chat.model.ToolContext(
				Map.of(ToolCallbackDeclarationUtil.CHAT_KNOWLEDGE_BASES_CONTEXT_KEY, List.of("kb-of-the-profile"))));

		assertTrue(answer.contains("kb-of-the-profile"), answer);
		ArgumentCaptor<VirtualFilesystemQuery> query = ArgumentCaptor.forClass(VirtualFilesystemQuery.class);
		verify(visibility).countVisibleDocuments(query.capture());
		assertEquals(List.of("kb-of-the-profile"), query.getValue().getKnowledgeBaseCodes());

		// called outside a chat: no knowledge base
		answer = count.call("{}", new org.springframework.ai.chat.model.ToolContext(Map.of()));
		assertTrue(answer.contains("This chat has no knowledge base."), answer);
		verify(visibility, org.mockito.Mockito.times(1)).countVisibleDocuments(any(VirtualFilesystemQuery.class));
	}

	@Test
	void pagesAre50ByDefaultAndAtMost200() {
		PageParam param = new PageParam();
		assertEquals(50, KnowledgeBaseBrowsingToolSource.pageSizeOf(param));
		param.setPageSize(500);
		assertEquals(200, KnowledgeBaseBrowsingToolSource.pageSizeOf(param));
		param.setPageSize(20);
		param.setPage(-3);
		assertEquals(20, KnowledgeBaseBrowsingToolSource.pageSizeOf(param));
		assertEquals(0, KnowledgeBaseBrowsingToolSource.pageOf(param));
	}

	@SuppressWarnings("unchecked")
	@Test
	void documentsAreListedWithTheirUniqueIdInTheChatScope() {
		GDocumentReference document = document(12L, "doc-12", "senses.pdf");
		document.setDescription("A book");
		document.setParentVirtualFolderCode("folder-1");
		document.setCustomMetaInfos(Map.of(DocumentMetaInfos.TITLE, "The twelve senses", "author", "Archiati"));
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document), PageRequest.of(1, 50), 120));
		BrowseVirtualFilesystemParam param = new BrowseVirtualFilesystemParam();
		param.setProjectEndpointCode("ep");
		param.setNameContains("sens");
		param.setPage(1);

		ListPage<VirtualFilesystemItem> page = tools().browseDocuments(param, chat("kb1", "kb1-child"), null);

		assertEquals(120, page.total());
		assertTrue(page.hasMorePages());
		VirtualFilesystemItem item = page.items().get(0);
		assertEquals(12L, item.uniqueId());
		assertEquals("senses.pdf", item.name());
		assertEquals("The twelve senses", item.title());
		assertEquals("A book", item.description());
		assertEquals("doc-12", item.code());
		assertEquals("folder-1", item.parentCode());
		assertEquals("Archiati", item.customMetaData().get("author"));
		ArgumentCaptor<VirtualFilesystemQuery> query = ArgumentCaptor.forClass(VirtualFilesystemQuery.class);
		ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
		verify(visibility).browseVisibleDocuments(query.capture(), pageable.capture());
		assertEquals(List.of("kb1", "kb1-child"), query.getValue().getKnowledgeBaseCodes());
		assertEquals("ep", query.getValue().getProjectEndpointCode());
		assertEquals("sens", query.getValue().getNameContains());
		assertEquals(1, pageable.getValue().getPageNumber());
		assertEquals(50, pageable.getValue().getPageSize());
	}

	@Test
	void documentsWithoutATitleFromTheirSourceAreListedWithTheOneTheirContentsTell() {
		GDocumentReference untitled = document(4L, "doc-4", "v4man.pdf");
		GDocumentReference titled = document(12L, "doc-12", "senses.pdf");
		titled.setCustomMetaInfos(Map.of(DocumentMetaInfos.TITLE, "The twelve senses"));
		GDocumentReference unknown = document(13L, "doc-13", "data.xlsx");
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(untitled, titled, unknown), PageRequest.of(0, 50), 3));
		when(reader.identities(any())).thenReturn(Map.of(
				"doc-4", new KnowledgeBaseDocumentChunksReader.ContentIdentity("UNIX Programmer's Manual", "K. Thompson"),
				"doc-12", new KnowledgeBaseDocumentChunksReader.ContentIdentity("Another title", null)));

		ListPage<VirtualFilesystemItem> page = tools().browseDocuments(new BrowseVirtualFilesystemParam(),
				chat("kb1"), null);

		assertEquals("UNIX Programmer's Manual", page.items().get(0).title(), "the title the contents tell");
		assertEquals("The twelve senses", page.items().get(1).title(), "the source's title comes first");
		assertEquals(null, page.items().get(2).title(), "no title known");
		// one lookup for the page
		verify(reader).identities(List.of("doc-4", "doc-12", "doc-13"));
	}

	@Test
	void theDocumentsAttachedToOneAreListedAndTellIt() {
		GDocumentReference attachment = document(5L, "ticket/attachment-1", "q3.pdf");
		attachment.setParentDocumentCode("ticket");
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(attachment), PageRequest.of(0, 50), 1));
		BrowseDocumentsParam param = new BrowseDocumentsParam();
		param.setParentDocumentCode("ticket");

		ListPage<VirtualFilesystemItem> page = tools().browseDocuments(param, chat("kb1"), null);

		assertEquals("ticket", page.items().get(0).parentDocumentCode());
		ArgumentCaptor<VirtualFilesystemQuery> query = ArgumentCaptor.forClass(VirtualFilesystemQuery.class);
		verify(visibility).browseVisibleDocuments(query.capture(), any(Pageable.class));
		assertEquals("ticket", query.getValue().getParentDocumentCode());
	}

	@Test
	void foldersAreListedWithoutLookingUpContentTitles() {
		when(visibility.browseVisibleVirtualFolders(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 50), 0));

		tools().browseFolders(new BrowseVirtualFilesystemParam(), chat("kb1"), null);

		verify(reader, never()).identities(any());
	}

	@Test
	void aKnowledgeBaseOutsideTheChatIsNotBrowsed() {
		BrowseVirtualFilesystemParam param = new BrowseVirtualFilesystemParam();
		param.setKnowledgeBaseCode("other");

		ListPage<VirtualFilesystemItem> page = tools().browseFolders(param, chat("kb1", "kb1-child"), null);

		assertTrue(page.items().isEmpty());
		assertTrue(page.message().contains("not among this chat's knowledge bases"), page.message());
		verify(visibility, never()).browseVisibleVirtualFolders(any(), any());
	}

	@Test
	void documentsAreCountedByKnowledgeBase() {
		when(visibility.countVisibleDocuments(any(VirtualFilesystemQuery.class))).thenReturn(7L, 3L);
		CountDocumentsParam param = new CountDocumentsParam();

		DocumentsCount count = tools().countDocuments(param, chat("kb1", "kb1-child"));

		assertEquals(10L, count.total());
		assertEquals(Map.of("kb1", 7L, "kb1-child", 3L), count.byKnowledgeBase());
	}

	@Test
	void theEndpointsOfAProjectOutsideTheChatAreNotListed() {
		GProject project = new GProject();
		project.setCode("p1");
		when(visibility.getVisibleProjectsByKnowledgeBaseCode(any())).thenReturn(List.of(project));
		BrowseProjectEndpointsParam param = new BrowseProjectEndpointsParam();
		param.setProjectCode("p-elsewhere");

		ListPage<?> page = tools().browseProjectEndpoints(param, chat("kb1", "kb1-child"), null);

		assertTrue(page.items().isEmpty());
		verify(visibility, never()).getVisibleProjectsEndpointByParentProjectCode(any());
	}

	@Test
	void documentsAreReadWholeFromTheirChunksInOrder() throws Exception {
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document(5L, "doc-5", "a.pdf"))));
		when(reader.read(any(GDocumentReference.class)))
				.thenReturn(new DocumentChunks(List.of(chunk("first part"), chunk("second part")), "embedding-1"));
		DocumentContentsParam param = new DocumentContentsParam();
		param.setUniqueIds(List.of(5L, 99L));

		List<DocumentContent> contents = tools().documentContents(param, chat("kb1", "kb1-child"), null);

		assertEquals(2, contents.size());
		assertEquals("first part\nsecond part\n", contents.get(0).content());
		assertTrue(contents.get(0).complete());
		assertNull(contents.get(1).content());
		assertTrue(contents.get(1).message().contains("No document with this uniqueId"), contents.get(1).message());
	}

	@Test
	void theDocumentsReadAndTheDocumentsListedAreSharedWithTheCallingAgent() throws Exception {
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document(5L, "doc-5", "a.pdf"), document(6L, "doc-6", "b.pdf"))));
		when(reader.read(any(GDocumentReference.class)))
				.thenReturn(new DocumentChunks(List.of(chunk("text of a")), "embedding-1"))
				.thenReturn(new DocumentChunks(List.of(), null));
		DocumentContentsParam param = new DocumentContentsParam();
		param.setUniqueIds(List.of(5L, 6L));
		ToolsFoundDocuments collector = new ToolsFoundDocuments();

		tools().documentContents(param, chat("kb1", "kb1-child"), null, collector);

		// only the document whose text was read: b.pdf is not vectorized
		assertEquals(List.of("doc-5"), collector.getDocuments().stream().map(x -> x.getDocumentCode()).toList());
		assertEquals("a.pdf", collector.getDocuments().get(0).getName());
		assertTrue(collector.getDocuments().get(0).isKnowledgeBaseDocument());
		// named without its text: citable by name, not a document found
		assertEquals(List.of("b.pdf"), collector.getListedNames());

		tools().browseDocuments(new BrowseVirtualFilesystemParam(), chat("kb1", "kb1-child"), null, collector);

		assertEquals(List.of("b.pdf", "a.pdf"), collector.getListedNames());
		// listed, not read: not among the documents found
		assertEquals(1, collector.getDocuments().size());
	}

	@Test
	void aDocumentLargerThanTheRoomIsCut() throws Exception {
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document(5L, "doc-5", "big.pdf"))));
		List<Document> chunks = new ArrayList<>();
		for (int i = 0; i < 50; i++) {
			chunks.add(chunk(("word" + i + " ").repeat(100)));
		}
		when(reader.read(any(GDocumentReference.class))).thenReturn(new DocumentChunks(chunks, "embedding-1"));
		DocumentContentsParam param = new DocumentContentsParam();
		param.setUniqueIds(List.of(5L));

		DocumentContent content = tools().documentContents(param, chat("kb1", "kb1-child"), new ToolsTokenBudget(2000)).get(0);

		assertFalse(content.complete());
		assertTrue(content.content().length() < 50 * 700, String.valueOf(content.content().length()));
		assertTrue(content.message().contains("Only the beginning"), content.message());
	}

	@Test
	void aDocumentNotVectorizedYetHasNoText() {
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document(5L, "doc-5", "a.pdf"))));
		when(reader.read(any(GDocumentReference.class))).thenReturn(new DocumentChunks(List.of(), null));
		DocumentContentsParam param = new DocumentContentsParam();
		param.setUniqueIds(List.of(5L));

		DocumentContent content = tools().documentContents(param, chat("kb1", "kb1-child"), null).get(0);

		assertNull(content.content());
		assertTrue(content.message().contains("not vectorized"), content.message());
	}

	@Test
	void aFailingReadIsReportedForThatDocumentOnly() {
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document(5L, "doc-5", "a.pdf"), document(6L, "doc-6", "b.pdf"))));
		when(reader.read(any(GDocumentReference.class))).thenThrow(new IllegalStateException("store down"))
				.thenReturn(new DocumentChunks(List.of(chunk("text of b")), "embedding-1"));
		DocumentContentsParam param = new DocumentContentsParam();
		param.setUniqueIds(List.of(5L, 6L));

		List<DocumentContent> contents = tools().documentContents(param, chat("kb1", "kb1-child"), null);

		assertTrue(contents.get(0).message().contains("could not be read"), contents.get(0).message());
		assertEquals("text of b\n", contents.get(1).content());
	}

	@Test
	void documentsAreFoundByTitleAmongThoseTheUserCanReadTheMostSimilarFirst() {
		when(identity.search(any(), any(), any(), org.mockito.ArgumentMatchers.anyInt(),
				org.mockito.ArgumentMatchers.anyDouble())).thenReturn(List.of(
						new KnowledgeBaseDocumentIdentitySearch.FoundDocument(7L, "The Secret Doctrine", 0.92, "embedding-1"),
						new KnowledgeBaseDocumentIdentitySearch.FoundDocument(5L, "Isis Unveiled", 0.71, "embedding-1"),
						new KnowledgeBaseDocumentIdentitySearch.FoundDocument(9L, "Hidden", 0.65, "embedding-1")));
		ArgumentCaptor<VirtualFilesystemQuery> query = ArgumentCaptor.forClass(VirtualFilesystemQuery.class);
		// 9 is not readable by the user; the visibility service gives them in its own order
		when(visibility.browseVisibleDocuments(query.capture(), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document(5L, "doc-5", "isis.pdf"), document(7L, "doc-7", "sd.pdf"))));
		FindDocumentsParam param = new FindDocumentsParam();
		param.setText("secret doctrine");
		param.setMaxResults(500);
		ToolsFoundDocuments collector = new ToolsFoundDocuments();

		ListPage<FoundDocumentItem> found = tools().findDocuments(param, EmbedType.TITLE, chat("kb1", "kb1-child"), null,
				collector);

		verify(identity).search("secret doctrine", EmbedType.TITLE, List.of("kb1", "kb1-child"),
				KnowledgeBaseBrowsingToolSource.MAX_PAGE_SIZE, 0.0);
		assertEquals(List.of(7L, 5L),
				found.items().stream().map(FoundDocumentItem::uniqueId).toList());
		assertEquals("The Secret Doctrine", found.items().get(0).title());
		assertEquals("sd.pdf", found.items().get(0).name());
		assertEquals(0.92, found.items().get(0).similarity());
		assertEquals(List.of(7L, 5L, 9L), query.getValue().getUniqueIds());
		assertEquals(List.of("sd.pdf", "isis.pdf"), collector.getListedNames());
	}

	@Test
	void documentsAreFoundByFileNameOnlyInTheChatsKnowledgeBasesAndWithAText() {
		FindDocumentsParam param = new FindDocumentsParam();
		param.setText("v4man");
		param.setKnowledgeBaseCode("other-kb");
		ListPage<FoundDocumentItem> outside = tools().findDocuments(param, EmbedType.FILE_NAME, chat("kb1"), null, null);
		assertTrue(outside.items().isEmpty());
		assertTrue(outside.message().contains("other-kb"), outside.message());

		param.setText(" ");
		param.setKnowledgeBaseCode(null);
		ListPage<FoundDocumentItem> noText = tools().findDocuments(param, EmbedType.FILE_NAME, chat("kb1"), null, null);
		assertTrue(noText.message().contains("file name"), noText.message());
		verifyNoInteractions(identity);

		param.setText("v4man");
		when(identity.search(any(), any(), any(), org.mockito.ArgumentMatchers.anyInt(),
				org.mockito.ArgumentMatchers.anyDouble())).thenReturn(List.of());
		ListPage<FoundDocumentItem> none = tools().findDocuments(param, EmbedType.FILE_NAME, chat("kb1"), null, null);
		assertTrue(none.items().isEmpty());
		assertTrue(none.message().contains("No document"), none.message());
		verify(identity).search("v4man", EmbedType.FILE_NAME, List.of("kb1"), KnowledgeBaseBrowsingToolSource.DEFAULT_PAGE_SIZE,
				0.0);
	}

	@Test
	void documentsAreFoundByAuthorWithTheAuthorVectors() {
		when(identity.search(any(), any(), any(), org.mockito.ArgumentMatchers.anyInt(),
				org.mockito.ArgumentMatchers.anyDouble())).thenReturn(List.of(
						new KnowledgeBaseDocumentIdentitySearch.FoundDocument(7L, "H. P. Blavatsky", 0.95, "embedding-1")));
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(document(7L, "doc-7", "sd.pdf"))));
		FindDocumentsParam param = new FindDocumentsParam();
		param.setText("Blavatsky");

		ListPage<FoundDocumentItem> found = tools().findDocuments(param, EmbedType.AUTHOR, chat("kb1"), null, null);

		verify(identity).search("Blavatsky", EmbedType.AUTHOR, List.of("kb1"), KnowledgeBaseBrowsingToolSource.DEFAULT_PAGE_SIZE,
				0.0);
		assertEquals("H. P. Blavatsky", found.items().get(0).matched());
		assertEquals("sd.pdf", found.items().get(0).name());
	}

	@Test
	void theTenToolsAreDeclaredWithTheirDataFlows() {
		KnowledgeBaseBrowsingToolSource tools = tools();

		assertEquals(KnowledgeBaseBrowsingToolSource.TOOLS,
				new java.util.HashSet<>(tools.getToolCallbacks().stream().map(x -> x.getToolDefinition().name()).toList()));
		String schema = tools.getToolCallbacks().stream()
				.filter(x -> x.getToolDefinition().name().equals(KnowledgeBaseBrowsingToolSource.BROWSE_DOCUMENTS_TOOL))
				.findFirst().orElseThrow().getToolDefinition().inputSchema();
		assertTrue(schema.contains("\"pageSize\"") && schema.contains("\"parentFolderCode\""), schema);
		assertEquals(
				List.of(ai.gebo.architecture.ai.model.ToolDataFlowTarget.Kind.KNOWLEDGE_BASE_VECTOR_STORE,
						ai.gebo.architecture.ai.model.ToolDataFlowTarget.Kind.EMBEDDING_MODEL),
				tools.getDataFlowTargets(KnowledgeBaseBrowsingToolSource.DOCUMENT_CONTENTS_TOOL).stream()
						.map(x -> x.kind()).toList());
		assertEquals(ai.gebo.architecture.ai.model.ToolDataFlowTarget.Kind.PLATFORM_DATA,
				tools.getDataFlowTargets(KnowledgeBaseBrowsingToolSource.COUNT_DOCUMENTS_TOOL).get(0).kind());
	}

	private static GProject project(String code, String knowledgeBase) {
		GProject project = new GProject();
		project.setCode(code);
		project.setRootKnowledgeBaseCode(knowledgeBase);
		return project;
	}

	/** The chat has kb1, with the project p1 and its source ep1, and kb2 with the project p2: nothing is in them. */
	private void twoKnowledgeBasesWithNothingFound() {
		ai.gebo.knlowledgebase.model.projects.GProjectEndpoint endpoint = new ai.gebo.knlowledgebase.model.projects.GProjectEndpoint();
		endpoint.setCode("ep1");
		when(visibility.getVisibleProjectsByKnowledgeBaseCode("kb1")).thenReturn(List.of(project("p1", "kb1")));
		when(visibility.getVisibleProjectsByKnowledgeBaseCode("kb2")).thenReturn(List.of(project("p2", "kb2")));
		when(visibility.getVisibleProjectsEndpointByParentProjectCode("p1")).thenReturn(List.of(endpoint));
		when(visibility.browseVisibleDocuments(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of()));
		when(visibility.browseVisibleVirtualFolders(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of()));
	}

	@Test
	void aWrongProjectOrSourceIsToldNotTakenForAnEmptyOne() {
		twoKnowledgeBasesWithNothingFound();
		CountDocumentsParam count = new CountDocumentsParam();
		count.setProjectCode("p1");
		assertNull(tools().countDocuments(count, chat("kb1", "kb2")).message(), "the project is there, and empty");

		count.setProjectCode("kb1");
		String told = tools().countDocuments(count, chat("kb1", "kb2")).message();
		assertTrue(told.contains("The project kb1 is not among") && told.contains("browseKnowledgeBaseProjects")
				&& told.contains("give it as knowledgeBaseCode"), told);

		count.setProjectCode(null);
		count.setProjectEndpointCode("p1");
		told = tools().countDocuments(count, chat("kb1", "kb2")).message();
		assertTrue(told.contains("The project endpoint p1 is not among") && told.contains("give it as projectCode"), told);

		count.setProjectCode("p2");
		count.setProjectEndpointCode("ep1");
		told = tools().countDocuments(count, chat("kb1", "kb2")).message();
		assertEquals("The project endpoint ep1 is of the project p1, not of the one given.", told);

		count.setKnowledgeBaseCode("kb1");
		count.setProjectEndpointCode(null);
		told = tools().countDocuments(count, chat("kb1", "kb2")).message();
		assertEquals("The project p2 is in the knowledge base kb2, not in the one given.", told);
	}

	@Test
	void aWrongParentIsToldByEveryListTakingIt() {
		twoKnowledgeBasesWithNothingFound();
		KnowledgeBaseBrowsingToolSource.BrowseProjectsParam projects = new KnowledgeBaseBrowsingToolSource.BrowseProjectsParam();
		projects.setParentProjectCode("p9");
		String told = tools().browseProjects(projects, chat("kb1", "kb2"), null).message();
		assertTrue(told.contains("The project p9 is not among"), told);
		projects.setParentProjectCode("p1");
		assertNull(tools().browseProjects(projects, chat("kb1", "kb2"), null).message(), "a project with none under it");

		BrowseDocumentsParam documents = new BrowseDocumentsParam();
		documents.setParentFolderCode("folder-9");
		documents.setParentDocumentCode("ticket-9");
		told = tools().browseDocuments(documents, chat("kb1", "kb2"), null).message();
		assertTrue(told.contains("The folder folder-9 is not among") && told.contains("The document ticket-9 is not among"),
				told);

		when(visibility.browseVisibleVirtualFolders(any(VirtualFilesystemQuery.class), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(new ai.gebo.knlowledgebase.model.contents.GVirtualFolder())));
		documents.setParentDocumentCode(null);
		assertNull(tools().browseDocuments(documents, chat("kb1", "kb2"), null).message(), "the folder is there, and empty");
	}

	@Test
	void whenTheCodesCannotBeCheckedTheCallIsAnsweredAsItIs() {
		when(visibility.countVisibleDocuments(any(VirtualFilesystemQuery.class))).thenReturn(0L);
		when(visibility.getVisibleProjectsByKnowledgeBaseCode(any())).thenThrow(new IllegalStateException("down"));
		CountDocumentsParam count = new CountDocumentsParam();
		count.setProjectCode("p1");

		assertNull(tools().countDocuments(count, chat("kb1")).message());
	}
}
