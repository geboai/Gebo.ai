/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.acl.IGIngestedChunksAclUpdater;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.aclupdate.ContentsAclUpdateConfig;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdateVeto;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePage;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateState;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.core.contents.security.services.impl.KnowledgeContentAclPolicy;
import ai.gebo.jobs.services.IGGeboIngestionJobQueueService;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.jobs.GJobStatusItem;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.systems.abstraction.layer.IGDataSourceContentsAclContributor;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;

/**
 * Updates the ACL of ingested contents on a real MongoDB, with stores of chunks in
 * memory. Skipped where docker is not available.
 */
@Tag("containers")
@Testcontainers(disabledWithoutDocker = true)
@SuppressWarnings({ "unchecked", "rawtypes" })
class ContentsAclUpdateOnMongoTest {
	private static final List<Integer> OLD = List.of(3, 7);
	private static final List<Integer> NEW = List.of(9);
	private static final int DOCUMENTS = 25;

	@Container
	static final GenericContainer<?> MONGO = new GenericContainer<>(DockerImageName.parse("mongo:8.2"))
			.withExposedPorts(27017);
	private static MongoClient client;
	private static MongoTemplate mongo;

	/** Keeps the ACL of the chunks of each document, one chunk per document. */
	private static class ChunksInMemory implements IGIngestedChunksAclUpdater {
		private final StoreKind kind;
		private final Map<String, List<Integer>> acls = new ConcurrentHashMap<>();
		private Consumer<List<String>> before = codes -> {
		};

		private ChunksInMemory(StoreKind kind) {
			this.kind = kind;
		}

		@Override
		public StoreKind getStoreKind() {
			return kind;
		}

		@Override
		public void setAcl(List<String> documentCodes, List<Integer> aclAliases) {
			before.accept(documentCodes);
			documentCodes.forEach(code -> acls.computeIfPresent(code, (k, v) -> aclAliases));
		}

		@Override
		public long countWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases) {
			return documentCodes.stream().filter(x -> acls.containsKey(x) && !acls.get(x).equals(aclAliases)).count();
		}
	}

	private final ChunksInMemory vectors = new ChunksInMemory(IGIngestedChunksAclUpdater.StoreKind.VECTORS);
	private final ChunksInMemory fullText = new ChunksInMemory(IGIngestedChunksAclUpdater.StoreKind.FULL_TEXT);
	private final List<IGIngestedChunksAclUpdater> stores = new ArrayList<>(List.of(vectors, fullText));
	private final List<IGContentsAclUpdateVeto> vetoes = new ArrayList<>();
	private final List<IGDataSourceContentsAclContributor> contributors = new ArrayList<>();
	private final JobStatusRepository jobStatuses = mock(JobStatusRepository.class);
	private final KnowledgeContentAclPolicy hierarchy = mock(KnowledgeContentAclPolicy.class);
	private final IGPersistentObjectManager persistence = mock(IGPersistentObjectManager.class);
	private final GProject project = new GProject();
	private final GProjectEndpoint one = dataSource("one");
	private final GProjectEndpoint two = dataSource("two");
	private final IGAclLifecycle lifecycle = mock(IGAclLifecycle.class);
	private final ContentsAclUpdateConfig config = new ContentsAclUpdateConfig();
	private ContentsAclUpdateServiceImpl service;

	@BeforeAll
	static void connect() {
		client = MongoClients.create("mongodb://" + MONGO.getHost() + ":" + MONGO.getMappedPort(27017));
		mongo = new MongoTemplate(client, "test");
	}

	@AfterAll
	static void disconnect() {
		if (client != null) {
			client.close();
		}
	}

	private static GProjectEndpoint dataSource(String code) {
		final GProjectEndpoint dataSource = new GProjectEndpoint();
		dataSource.setCode(code);
		dataSource.setDescription("Source " + code);
		dataSource.setParentProjectCode("p");
		dataSource.setAclAliases(NEW);
		return dataSource;
	}

	private static <T> ObjectProvider<T> provider(List<T> beans) {
		final ObjectProvider<T> provider = mock(ObjectProvider.class);
		when(provider.stream()).thenAnswer(x -> beans.stream());
		when(provider.iterator()).thenAnswer(x -> beans.iterator());
		when(provider.getIfAvailable()).thenAnswer(x -> beans.isEmpty() ? null : beans.get(0));
		return provider;
	}

	@BeforeEach
	void ingested() throws Exception {
		for (Class<?> kind : List.of(GVirtualFolder.class, GDocumentReference.class, ContentHandshakeData.class,
				ContentsAclUpdatePage.class)) {
			mongo.remove(new Query(), kind);
		}
		project.setCode("p");
		when(hierarchy.supports(any())).thenReturn(true);
		doReturn(List.of(one, two)).when(hierarchy).childrenOf(project);
		when(persistence.findByReference(any(), any())).thenAnswer(x -> {
			final String code = ((GObjectRef) x.getArgument(0)).getCode();
			return code.equals("p") ? project : code.equals("one") ? one : two;
		});
		config.setPageSize(10);
		service = new ContentsAclUpdateServiceImpl(persistence, hierarchy, mongo, jobStatuses,
				provider(List.of(mock(IGGeboIngestionJobQueueService.class))), provider(stores),
				provider(contributors), provider(vetoes), provider(List.of(lifecycle)), config);
		for (GProjectEndpoint dataSource : List.of(one, two)) {
			final String root = "kb/p/" + dataSource.getCode();
			final GVirtualFolder rootFolder = save(new GVirtualFolder(), root, null, dataSource, OLD);
			rootFolder.setName(".");
			mongo.save(rootFolder);
			save(new GVirtualFolder(), root + "/folder", root, dataSource, OLD);
			save(new GVirtualFolder(), root + "/private", root, dataSource, List.of(1));
			for (int i = 0; i < DOCUMENTS; i++) {
				// the order of the numbers does not count
				document(root + "/folder/" + i + ".pdf", dataSource, i % 2 == 0 ? OLD : List.of(7, 3));
			}
			document(root + "/private/own.pdf", dataSource, List.of(1));
		}
	}

	private void document(String code, GProjectEndpoint dataSource, List<Integer> acl) {
		save(new GDocumentReference(), code, code.substring(0, code.lastIndexOf('/')), dataSource, acl);
		vectors.acls.put(code, acl);
		fullText.acls.put(code, acl);
		final ContentHandshakeData ack = new ContentHandshakeData();
		ack.setId("ack of " + code);
		ack.setContentCode(code);
		ack.setProcessed(true);
		// the one of 0.pdf was recorded before the ACL was
		ack.setAclAliases(code.endsWith("/0.pdf") ? null : acl.stream().sorted().toList());
		mongo.save(ack);
	}

	private static <T extends GAbstractVirtualFilesystemObject> T save(T content, String code, String parent,
			GProjectEndpoint dataSource, List<Integer> acl) {
		content.setCode(code);
		content.setName(code.substring(code.lastIndexOf('/') + 1));
		content.setParentVirtualFolderCode(parent);
		content.setParentProjectCode("p");
		content.setProjectEndpointReference(GObjectRef.of(dataSource));
		content.setAclAliases(acl);
		return mongo.save(content);
	}

	private static GObjectRef<GBaseObject> ref(String code) {
		final GObjectRef<GBaseObject> reference = new GObjectRef<>();
		reference.setClassName(code.equals("p") ? GProject.class.getName() : GProjectEndpoint.class.getName());
		reference.setCode(code);
		return reference;
	}

	private ContentsAclUpdateProgress end(String jobId) {
		return service.getProgress(jobId).blockLast(Duration.ofSeconds(30));
	}

	private static List<Integer> aclOf(String code) {
		final GDocumentReference document = mongo.findById(code, GDocumentReference.class);
		return document != null ? document.getAclAliases() : mongo.findById(code, GVirtualFolder.class).getAclAliases();
	}

	private static List<Integer> acknowledgedAclOf(String code) {
		return mongo.findById("ack of " + code, ContentHandshakeData.class).getAclAliases();
	}

	private long chunksWith(ChunksInMemory store, List<Integer> acl) {
		return store.acls.values().stream().filter(acl::equals).count();
	}

	@Test
	void theContentsOfEveryDataSourceBelowTakeTheNewAcl() throws Exception {
		final ContentsAclUpdateStatus status = service.getStatus(ref("p"));
		assertTrue(status.isUpdateNeeded());
		assertEquals(2, status.getDataSources());

		final ContentsAclUpdateProgress end = end(service.start(ref("p")).getJobId());

		assertEquals(ContentsAclUpdateState.COMPLETED, end.getState());
		assertTrue(end.isLastMessage());
		// the root folder, the folder below and the documents
		assertEquals(2 * (DOCUMENTS + 2), end.getTotal());
		assertEquals(end.getTotal(), end.getDone());
		assertEquals(0, end.getFailed());
		assertEquals(4, end.getKept(), "a folder and a document of their own per data source");
		assertEquals(2, end.getDataSourcesDone());
		for (String code : List.of("kb/p/one", "kb/p/one/folder", "kb/p/one/folder/1.pdf", "kb/p/two/folder/24.pdf")) {
			assertEquals(NEW, aclOf(code), code);
		}
		assertEquals(List.of(1), aclOf("kb/p/one/private/own.pdf"));
		assertEquals(List.of(1), aclOf("kb/p/one/private"));
		assertEquals(2 * DOCUMENTS, chunksWith(vectors, NEW));
		assertEquals(2 * DOCUMENTS, chunksWith(fullText, NEW));
		assertEquals(List.of(1), vectors.acls.get("kb/p/one/private/own.pdf"));
		assertEquals(NEW, acknowledgedAclOf("kb/p/one/folder/1.pdf"));
		assertNull(acknowledgedAclOf("kb/p/one/folder/0.pdf"), "still asks for an ingestion");
		assertEquals(0, mongo.count(new Query(), ContentsAclUpdatePage.class));
		assertFalse(service.getStatus(ref("p")).isUpdateNeeded());
	}

	@Test
	void aDataSourceAloneIsUpdatedWithWhatTheModulesAddToItsAcl() throws Exception {
		contributors.add(dataSource -> List.of(20));

		end(service.start(ref("one")).getJobId());

		assertEquals(List.of(9, 20), aclOf("kb/p/one/folder/1.pdf"));
		assertEquals(OLD, aclOf("kb/p/two/folder/0.pdf"));
		assertFalse(service.getStatus(ref("one")).isUpdateNeeded());
	}

	/** Asks to stop while the second page of documents is written. */
	private ContentsAclUpdateProgress stopInTheSecondPage(boolean restore) throws Exception {
		final String[] jobId = new String[1];
		final java.util.concurrent.CountDownLatch started = new java.util.concurrent.CountDownLatch(1);
		final int[] page = new int[1];
		vectors.before = codes -> {
			try {
				started.await();
			} catch (InterruptedException e) {
				throw new IllegalStateException(e);
			}
			if (++page[0] == 2) {
				service.stop(jobId[0], restore);
			}
		};
		jobId[0] = service.start(ref("p")).getJobId();
		started.countDown();
		return end(jobId[0]);
	}

	@Test
	void aStoppedUpdateKeepsWhatItDidAndTheNextOneCompletesIt() throws Exception {
		final ContentsAclUpdateProgress stopped = stopInTheSecondPage(false);

		assertEquals(ContentsAclUpdateState.STOPPED, stopped.getState());
		assertEquals(21, stopped.getDone(), "a folder and two pages of documents");
		assertEquals(20, chunksWith(vectors, NEW));
		assertEquals(OLD, aclOf("kb/p/one"), "the root folder tells that it is not complete");
		vectors.before = codes -> {
		};
		assertTrue(service.getStatus(ref("p")).isUpdateNeeded());

		final ContentsAclUpdateProgress completed = end(service.start(ref("p")).getJobId());

		assertEquals(ContentsAclUpdateState.COMPLETED, completed.getState());
		assertEquals(2 * (DOCUMENTS + 2) - 21, completed.getDone());
		assertEquals(2 * DOCUMENTS, chunksWith(vectors, NEW));
		assertEquals(4, completed.getKept(), "the ones updated before are not counted as own");
	}

	@Test
	void aStoppedUpdateRestoresOnlyWhatItDid() throws Exception {
		// has the new ACL as its own, before the update
		document("kb/p/one/private/open.pdf", one, NEW);

		final ContentsAclUpdateProgress end = stopInTheSecondPage(true);

		assertEquals(ContentsAclUpdateState.RESTORED, end.getState());
		assertEquals(21, end.getRestored());
		assertEquals(0, end.getDone());
		assertEquals(1, chunksWith(vectors, NEW));
		assertEquals(1, chunksWith(fullText, NEW));
		assertEquals(NEW, aclOf("kb/p/one/private/open.pdf"));
		assertEquals(NEW, vectors.acls.get("kb/p/one/private/open.pdf"));
		assertEquals(OLD, aclOf("kb/p/one/folder"));
		assertEquals(OLD, acknowledgedAclOf("kb/p/one/folder/1.pdf"));
		assertEquals(0, mongo.count(new Query(), ContentsAclUpdatePage.class));
	}

	@Test
	void whatAStoreCouldNotWriteIsCountedAndTakenByTheNextUpdate() throws Exception {
		fullText.before = codes -> {
			if (codes.contains("kb/p/one/folder/3.pdf")) {
				throw new IllegalStateException("the index is down");
			}
		};

		final ContentsAclUpdateProgress end = end(service.start(ref("p")).getJobId());

		assertEquals(ContentsAclUpdateState.COMPLETED, end.getState());
		assertEquals(10, end.getFailed());
		assertEquals("the index is down", end.getErrorMessage());
		assertTrue(IGAclLifecycle.sameAcl(OLD, aclOf("kb/p/one/folder/3.pdf")));
		assertEquals(OLD, acknowledgedAclOf("kb/p/one/folder/3.pdf"), "the next publication ingests it again");
		assertEquals(OLD, aclOf("kb/p/one"));
		assertEquals(NEW, aclOf("kb/p/two"));

		fullText.before = codes -> {
		};
		assertEquals(1, service.getStatus(ref("p")).getDataSources());
		// the ten documents and the root folder
		assertEquals(11, end(service.start(ref("p")).getJobId()).getDone());
		assertEquals(2 * DOCUMENTS, chunksWith(fullText, NEW));
	}

	@Test
	void aDataSourceBeingIngestedIsLeftToItsPublication() throws Exception {
		doAnswer(x -> x.getArgument(1).equals("two") ? List.of(mock(GJobStatusItem.class)) : List.of()).when(jobStatuses)
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndProcessingTrue(anyString(),
						anyString());

		final ContentsAclUpdateStatus status = service.getStatus(ref("p"));
		assertEquals(1, status.getDataSources());
		assertEquals(List.of("Source two"), status.getDataSourcesBeingIngested());

		final ContentsAclUpdateProgress end = end(service.start(ref("p")).getJobId());

		assertEquals(List.of("Source two"), end.getDataSourcesBeingIngested());
		assertEquals(NEW, aclOf("kb/p/one/folder/1.pdf"));
		assertEquals(OLD, aclOf("kb/p/two/folder/0.pdf"));
	}

	@Test
	void anotherUpdateOfTheSameContentsIsRefusedWhileOneRuns() throws Exception {
		final java.util.concurrent.CountDownLatch go = new java.util.concurrent.CountDownLatch(1);
		vectors.before = codes -> {
			try {
				go.await();
			} catch (InterruptedException e) {
				throw new IllegalStateException(e);
			}
		};
		final String jobId = service.start(ref("p")).getJobId();

		assertThrows(IllegalStateException.class, () -> service.start(ref("one")));
		assertEquals(jobId, service.getStatus(ref("one")).getRunningJobId());

		go.countDown();
		assertEquals(ContentsAclUpdateState.COMPLETED, end(jobId).getState());
	}

	@Test
	void nothingIsOfferedWhereItCannotBeDone() throws Exception {
		vetoes.add(dataSource -> dataSource.getCode().equals("one"));
		assertEquals(1, service.getStatus(ref("p")).getDataSources());
		vetoes.clear();
		// a service that keeps its data sources apart from the vector stores
		stores.remove(vectors);
		assertFalse(service.getStatus(ref("p")).isUpdateNeeded());
		assertThrows(IllegalStateException.class, () -> service.start(ref("p")));
		assertNull(service.stop("unknown", true));
		assertEquals(0, service.getProgress("unknown").count().block());
	}

	/** The projects are kept by another service, the data sources here. */
	private ContentsAclUpdateScope ofTheProject() throws Exception {
		when(persistence.findAllByQbeSettingFunction(any(), any())).thenAnswer(x -> {
			final GProjectEndpoint example = new GProjectEndpoint();
			((Consumer<GProjectEndpoint>) x.getArgument(1)).accept(example);
			return example.getParentProjectCode().equals("p") ? List.of(one, two) : List.of();
		});
		final ContentsAclUpdateScope scope = new ContentsAclUpdateScope();
		scope.setProjectCodes(List.of("p", "elsewhere"));
		return scope;
	}

	private ContentsAclUpdatePartProgress contentsDone(String jobId) throws Exception {
		for (int i = 0; i < 300; i++) {
			final ContentsAclUpdatePartProgress part = service.getPartProgress(jobId);
			if (part.isContentsDone()) {
				return part;
			}
			Thread.sleep(100);
		}
		throw new AssertionError("The contents are not done");
	}

	@Test
	void aPartTakesTheAclOfTheProjectAndWaitsForTheOthersToComplete() throws Exception {
		// the ACL of before, until the service that has the project is asked for the present one
		one.setAclAliases(OLD);
		two.setAclAliases(OLD);
		final List<Integer> ofTheProjectNow = new ArrayList<>(NEW);
		doAnswer(x -> {
			((GProjectEndpoint) x.getArgument(0)).setAclAliases(List.copyOf(ofTheProjectNow));
			return null;
		}).when(lifecycle).beforeUpdate(any(), any());
		final ContentsAclUpdateScope scope = ofTheProject();
		assertEquals(2, service.getPartStatus(scope).getDataSources());

		final String jobId = service.startPart(scope).getProgress().getJobId();
		final ContentsAclUpdatePartProgress done = contentsDone(jobId);

		assertEquals(ContentsAclUpdateState.RUNNING, done.getProgress().getState());
		assertEquals(2 * (DOCUMENTS + 2), done.getProgress().getDone());
		assertEquals(2 * DOCUMENTS, chunksWith(vectors, NEW));
		// changed again meanwhile
		ofTheProjectNow.set(0, 11);
		assertThrows(IllegalStateException.class, () -> service.startPart(scope));

		service.completePart(jobId);

		assertEquals(ContentsAclUpdateState.COMPLETED, end(jobId).getState());
		assertTrue(service.getPartProgress(jobId).isContentsDone(), "still told to who coordinates it");
		assertEquals(0, mongo.count(new Query(), ContentsAclUpdatePage.class));
	}

	@Test
	void aPartThatIsDoneIsStillRestoredWithTheOthers() throws Exception {
		final String jobId = service.startPart(ofTheProject()).getProgress().getJobId();
		contentsDone(jobId);

		service.stopPart(jobId, true);

		final ContentsAclUpdateProgress end = end(jobId);
		assertEquals(ContentsAclUpdateState.RESTORED, end.getState());
		assertEquals(2 * (DOCUMENTS + 2), end.getRestored());
		assertEquals(0, chunksWith(vectors, NEW));
		assertEquals(OLD, aclOf("kb/p/one"));
	}

	@Test
	void aPartNobodyAsksForCompletesByItself() throws Exception {
		config.setOtherServicePatience(Duration.ofMillis(300));

		final String jobId = service.startPart(ofTheProject()).getProgress().getJobId();

		assertEquals(ContentsAclUpdateState.COMPLETED, end(jobId).getState());
		assertEquals(NEW, aclOf("kb/p/two"));
	}

	@Test
	void aServiceWithoutDataSourcesOfTheProjectHasNothingToDo() throws Exception {
		final ContentsAclUpdateScope scope = ofTheProject();
		scope.setProjectCodes(List.of("elsewhere"));
		assertFalse(service.getPartStatus(scope).isUpdateNeeded());

		final ContentsAclUpdatePartProgress done = contentsDone(service.startPart(scope).getProgress().getJobId());

		assertEquals(0, done.getProgress().getTotal());
		assertNull(service.getPartProgress("unknown"));
		assertNull(service.completePart("unknown"));
		assertNull(service.stopPart("unknown", false));
	}
}
