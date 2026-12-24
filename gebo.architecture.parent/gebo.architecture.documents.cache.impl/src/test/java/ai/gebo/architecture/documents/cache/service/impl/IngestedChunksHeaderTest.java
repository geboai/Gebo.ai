/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.documents.cache.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.document.Document;
import org.springframework.test.util.ReflectionTestUtils;

import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.documents.cache.config.GeboDocumentsCacheConfig;
import ai.gebo.architecture.documents.cache.model.ChunkingParams;
import ai.gebo.architecture.documents.cache.model.DocumentChunkingResponse;
import ai.gebo.architecture.documents.cache.model.TextChunkingSpecs;
import ai.gebo.architecture.documents.cache.repository.ChunkingSessionRepository;
import ai.gebo.architecture.documents.cache.repository.DocumentChunkOperationRepository;
import ai.gebo.architecture.documents.cache.service.IDocumentsCacheService;
import ai.gebo.architecture.documents.cache.service.impl.model.ChunkingSession;
import ai.gebo.architecture.documents.cache.service.impl.model.DocumentChunkOperation;
import ai.gebo.architecture.multithreading.IGeboThreadManager;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.search.service.IKeywordMatcherService;
import ai.gebo.config.service.IGGeboConfigService;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.model.base.TypedInputStream;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler.IngestionHandlerData;
import ai.gebo.system.ingestion.IGLanguageDetector;
import ai.gebo.system.ingestion.config.GeboContentReadingConfig;
import ai.gebo.system.ingestion.impl.GAIDocumentCatalogingEnricherImpl;
import ai.gebo.system.ingestion.model.IngestionFileType;
import ai.gebo.system.ingestion.model.IngestionHandlerConfig;
import reactor.core.scheduler.Schedulers;

/**
 * The header the chunks of an ingested document open with, on a service that stores
 * neither its knowledge base nor its project, and does not even have the class of its
 * data source: the ones of the ingestion message, read once when the publishing starts.
 */
class IngestedChunksHeaderTest {

	private static final String CRITERIA = "Category organization criteria: by customer";
	private static final String CATEGORY = "Category: customers/acme";
	private static final String KNOWLEDGE_BASE = "knowledge base: Contracts of the company";
	private static final String PROJECT = "project/item: Running contracts";

	@TempDir
	Path workDirectory;

	private final List<DocumentChunkOperation> records = new ArrayList<>();
	private IGPersistentObjectManager stored;
	private DocumentsChunkServiceImpl service;

	@BeforeEach
	void aServiceOfAnotherProcess() throws Exception {
		IDocumentsCacheService cacheService = mock(IDocumentsCacheService.class);
		when(cacheService.streamDocument(any(StreamingPurpose.class), any())).thenAnswer(
				call -> TypedInputStream.of(new ByteArrayInputStream("text".getBytes()), "text/plain", "txt"));
		IGDocumentReferenceIngestionHandler ingestionHandler = mock(IGDocumentReferenceIngestionHandler.class);
		when(ingestionHandler.handleContent(any(GDocumentReference.class), any(TypedInputStream.class)))
				.thenAnswer(call -> {
					IngestionHandlerData read = new IngestionHandlerData();
					read.setStream(Stream.of(new Document("The contract is renewed every year in March.",
							new HashMap<>(Map.of(DocumentMetaInfos.TITLE, "Renewal")))));
					return read;
				});
		IGGeboConfigService configService = mock(IGGeboConfigService.class);
		when(configService.getGeboWorkDirectory()).thenReturn(workDirectory.toString());
		IGeboThreadManager threads = mock(IGeboThreadManager.class);
		when(threads.getScheduler()).thenReturn(Schedulers.immediate());
		DocumentChunkOperationRepository operations = mock(DocumentChunkOperationRepository.class);
		when(operations.insert(any(DocumentChunkOperation.class))).thenAnswer(call -> {
			records.add(call.getArgument(0));
			return call.getArgument(0);
		});
		when(operations.findByOriginalDocumentCode(anyString())).thenAnswer(call -> List.copyOf(records));
		when(operations.findById(anyString())).thenAnswer(
				call -> records.stream().filter(op -> op.getId().equals(call.getArgument(0))).findFirst());
		ChunkingSessionRepository sessions = mock(ChunkingSessionRepository.class);
		when(sessions.findById(anyString())).thenReturn(Optional.of(new ChunkingSession()));
		when(sessions.existsById(anyString())).thenReturn(true);
		stored = mock(IGPersistentObjectManager.class);
		when(stored.findByReference(any(), any())).thenThrow(
				new GeboPersistenceException("Class not found", new ClassNotFoundException("not packed here")));

		service = new DocumentsChunkServiceImpl(cacheService, configService, operations, enricher(), ingestionHandler,
				mock(IGDocumentReferenceFactory.class), threads, stored, mock(GeboDocumentsCacheConfig.class),
				sessions, operations, mock(IKeywordMatcherService.class), mock(IGLanguageDetector.class));
	}

	private static GAIDocumentCatalogingEnricherImpl enricher() {
		IngestionFileType text = new IngestionFileType();
		text.setExtensions(List.of(".txt"));
		text.setContentTypes(List.of("text/plain"));
		text.setEnrichWithCatalogInfos(true);
		IngestionHandlerConfig handler = new IngestionHandlerConfig();
		handler.setFileTypes(List.of(text));
		GeboContentReadingConfig config = new GeboContentReadingConfig();
		config.setHandlers(List.of(handler));
		GAIDocumentCatalogingEnricherImpl enricher = new GAIDocumentCatalogingEnricherImpl();
		ReflectionTestUtils.setField(enricher, "contentsReadingConfig", config);
		return enricher;
	}

	private static GDocumentReferencePayload ingested(String projectDescription) {
		GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode("kb");
		knowledgeBase.setDescription("Contracts of the company");
		GProject project = new GProject();
		project.setCode("prj");
		project.setDescription(projectDescription);
		GCentralizedProjectEndpoint endpoint = new GCentralizedProjectEndpoint();
		endpoint.setCatalogingCriteria("by customer");
		GObjectRef<GProjectEndpoint> reference = new GObjectRef<>();
		reference.setClassName("ai.gebo.another.service.DataSource");
		reference.setCode("source");
		GDocumentReference document = new GDocumentReference();
		document.setCode("kb/prj/source/renewal.txt");
		document.setExtension(".txt");
		document.setRelativePath("customers/acme");
		document.setModificationDate(new Date(5_000L));
		document.setRootKnowledgebaseCode("kb");
		document.setParentProjectCode("prj");
		document.setProjectEndpointReference(reference);
		GDocumentReferencePayload payload = new GDocumentReferencePayload();
		payload.setDocumentReference(document);
		payload.setKnowledgeBase(knowledgeBase);
		payload.setProject(project);
		payload.setEndPoint(endpoint);
		return payload;
	}

	private static ChunkingParams params() {
		ChunkingParams params = new ChunkingParams();
		params.setEnrichWithMetaData(true);
		params.setChunkingSpecs(List.of(TextChunkingSpecs.of(512, 5, 100)));
		params.setTokensPerChunkSet(50000);
		return params;
	}

	private static String text(DocumentChunkingResponse response) {
		return response.getCurrentChunkSet().getChunks().get(0).getChunkData();
	}

	private static void assertContains(String text, String... expected) {
		for (String part : expected) {
			assertTrue(text.contains(part), "\"" + part + "\" missing in: " + text);
		}
	}

	@Test
	void theHeaderIsWrittenWithWhatTheMessageCarries() throws Exception {
		DocumentChunkingResponse response = service.prepareIngestedChunks(ingested("Running contracts"), params(),
				"job");

		assertContains(text(response), "Renewal", CRITERIA, CATEGORY, KNOWLEDGE_BASE, PROJECT,
				"The contract is renewed");
	}

	@Test
	void nothingIsLookedUpForADocumentBeingIngested() throws Exception {
		service.prepareIngestedChunks(ingested("Running contracts"), params(), "job");

		verifyNoInteractions(stored);
	}

	@Test
	void withoutAMessageOnlyWhatIsNotFoundIsMissing() throws Exception {
		String text = text(service.prepareChunks(ingested("Running contracts").getDocumentReference(), params(),
				"job"));

		assertContains(text, "Renewal", CATEGORY, "The contract is renewed");
		assertFalse(text.contains("Category organization criteria"), text);
	}

	@Test
	void chunksWithAnotherHeaderAreNotReused() throws Exception {
		// made without the message, as every record written before the header was recorded
		service.prepareChunks(ingested("Running contracts").getDocumentReference(), params(), "search");

		assertContains(text(service.prepareIngestedChunks(ingested("Running contracts"), params(), "job1")), PROJECT);
		assertContains(text(service.prepareIngestedChunks(ingested("Closed contracts"), params(), "job2")),
				"project/item: Closed contracts");
	}

	@Test
	void chunksWithTheSameHeaderAreReused() throws Exception {
		service.prepareIngestedChunks(ingested("Running contracts"), params(), "job1");
		service.prepareIngestedChunks(ingested("Running contracts"), params(), "job2");

		assertEquals(2, records.size());
		assertEquals(records.get(0).getChunkSetsList(), records.get(1).getChunkSetsList());
	}

	@Test
	void chunksProducedAgainHaveTheSameHeader() throws Exception {
		GDocumentReferencePayload ingested = ingested("Running contracts");
		service.prepareIngestedChunks(ingested, params(), "job");
		for (String set : records.get(0).getChunkSetsList()) {
			assertTrue(workDirectory.resolve(".CHCACHE").resolve(set).toFile().delete());
		}

		DocumentChunkingResponse again = service.getCachedChunkSet(ingested.getDocumentReference(), "job");

		assertContains(text(again), CRITERIA, CATEGORY, KNOWLEDGE_BASE, PROJECT);
	}
}
