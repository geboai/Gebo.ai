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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateState;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.core.controllers.ContentsAclUpdateController;
import ai.gebo.core.controllers.ContentsAclUpdateController.ContentsAclUpdateJobParam;
import ai.gebo.core.controllers.KnowledgeBaseController;
import ai.gebo.filesystem.content.handler.GFilesystemContentManagementSystem;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.filesystem.content.handler.IGFilesystemContentManagementSystemHandler;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.workflows.compute.model.JobSummary;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;

/**
 * The ACL of a knowledge base is changed after its data source was published: its
 * documents and their chunks keep the one of before until the administrator asks to
 * update them, and then have the new one without being ingested again.
 */
public class ContentsAclUpdateIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	@Autowired
	private IGFilesystemContentManagementSystemHandler filesystemHandler;
	@Autowired
	private KnowledgeBaseController knowledgeBases;
	@Autowired
	private ContentsAclUpdateController updates;

	@Test
	public void theDocumentsAlreadyIngestedTakeTheNewAclWithoutBeingIngestedAgain() throws Exception {
		final List<Integer> first = aclOf(List.of("acl-update-first@gebo.ai"), null, AclGrantType.READ);
		final List<Integer> second = aclOf(List.of("acl-update-second@gebo.ai"), null, AclGrantType.READ);
		GFilesystemProjectEndpoint endpoint = createAndPersist("contents ACL update",
				GFilesystemProjectEndpoint.class);
		final GFilesystemContentManagementSystem system = filesystemHandler.getSystem(endpoint);
		final Path folder = Path.of(localFolderDiscoveryService.getLocalPersistentFolder(system, endpoint));
		Files.createDirectories(folder.resolve("inner"));
		Files.copy(extractResource(TEST_001_DOCX_FILE, ".docx"), folder.resolve("one.docx"),
				StandardCopyOption.REPLACE_EXISTING);
		Files.copy(extractResource(TEST_001_ODT_FILE, ".odt"), folder.resolve("inner").resolve("two.odt"),
				StandardCopyOption.REPLACE_EXISTING);
		endpoint.setPath(List.of(VFilesystemReference.from(folder)));
		persistentObjectManager.update(endpoint);
		final GProject project = getProject(endpoint);
		final GObjectRef<GBaseObject> knowledgeBase = reference(GKnowledgeBase.class, project.getRootKnowledgeBaseCode());

		// nothing was ingested: there is nothing to ask
		setAclOfTheKnowledgeBase(knowledgeBase.getCode(), first);
		assertFalse(updates.getContentsAclUpdateStatus(knowledgeBase).isUpdateNeeded());

		ingest(endpoint);
		final Set<String> vectors = awaitVectorsWith(endpoint, first);
		assertFalse(updates.getContentsAclUpdateStatus(knowledgeBase).isUpdateNeeded());

		// the change is saved: the contents have the ACL of before
		setAclOfTheKnowledgeBase(knowledgeBase.getCode(), second);
		assertAcl(second, persistentObjectManager.findById(GFilesystemProjectEndpoint.class, endpoint.getCode())
				.getAclAliases());
		documentsOf(endpoint).forEach(x -> assertAcl(first, x.getAclAliases()));
		for (GObjectRef<GBaseObject> changed : List.of(knowledgeBase, reference(GProject.class, project.getCode()),
				reference(GFilesystemProjectEndpoint.class, endpoint.getCode()))) {
			final ContentsAclUpdateStatus status = updates.getContentsAclUpdateStatus(changed);
			assertTrue(status.isUpdateNeeded(), changed.getClassName());
			assertEquals(1, status.getDataSources());
			assertNull(status.getRunningJobId());
		}

		final OperationStatus<ContentsAclUpdateProgress> started = updates.startContentsAclUpdate(knowledgeBase);
		assertNotNull(started.getResult(), () -> "not started: " + started.getMessages());
		final ContentsAclUpdateJobParam job = new ContentsAclUpdateJobParam();
		job.setJobId(started.getResult().getJobId());
		final ServerSentEvent<ContentsAclUpdateProgress> last = updates.streamContentsAclUpdateProgress(job)
				.blockLast(Duration.ofSeconds(60));

		assertEquals(ContentsAclUpdateState.COMPLETED, last.data().getState(), () -> last.data().toString());
		assertEquals(0, last.data().getFailed(), () -> last.data().toString());
		assertEquals(last.data().getTotal(), last.data().getDone());
		documentsOf(endpoint).forEach(x -> assertAcl(second, x.getAclAliases()));
		assertEquals(vectors, vectorsWith(endpoint, second), "the same chunks, with the new ACL");
		assertFalse(updates.getContentsAclUpdateStatus(knowledgeBase).isUpdateNeeded());

		// nothing is left for the next publication
		final JobSummary again = ingest(endpoint);
		assertFalse(again.getWorkflowStatus().isHasErrors());
		assertEquals(vectors, vectorsWith(endpoint, second), "the unchanged documents were not ingested again");
		cleanPersistent(endpoint);
	}

	private static GObjectRef<GBaseObject> reference(Class<? extends GBaseObject> type, String code) {
		final GObjectRef<GBaseObject> reference = new GObjectRef<>();
		reference.setClassName(type.getName());
		reference.setCode(code);
		return reference;
	}

	private void setAclOfTheKnowledgeBase(String code, List<Integer> acl) throws Exception {
		final GKnowledgeBase knowledgeBase = persistentObjectManager.findById(GKnowledgeBase.class, code);
		knowledgeBase.setAclAliases(acl);
		knowledgeBases.updateKnowledgeBase(knowledgeBase);
	}

	private static void assertAcl(List<Integer> expected, List<Integer> acl) {
		assertTrue(IGAclLifecycle.sameAcl(expected, acl), () -> "expected " + expected + " and not " + acl);
	}

	private List<GDocumentReference> documentsOf(GFilesystemProjectEndpoint endpoint) {
		try (Stream<GDocumentReference> documents = documentReferenceRepository
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
						endpoint.getClass().getName(), endpoint.getCode(), "-")) {
			final List<GDocumentReference> found = documents.toList();
			assertEquals(2, found.size());
			return found;
		}
	}

	private Stream<Document> chunksOf(GFilesystemProjectEndpoint endpoint) {
		return getTestVectorStore().getAllData().stream().filter(x -> x.getMetadata() != null
				&& endpoint.getCode().equals(x.getMetadata().get(DocumentMetaInfos.PROJECT_ENDPOINT_CODE)));
	}

	/** The chunks of the data source, that must all have this ACL. */
	@SuppressWarnings("unchecked")
	private Set<String> vectorsWith(GFilesystemProjectEndpoint endpoint, List<Integer> acl) {
		return chunksOf(endpoint).peek(x -> {
			assertAcl(acl, ((java.util.Collection<Number>) x.getMetadata().get(DocumentMetaInfos.GEBO_ACL_ALIASES))
					.stream().map(Number::intValue).toList());
			assertEquals(GFilesystemProjectEndpoint.class.getName(),
					x.getMetadata().get(DocumentMetaInfos.PROJECT_ENDPOINT_CLASS));
		}).map(Document::getId).collect(Collectors.toCollection(HashSet::new));
	}

	private Set<String> awaitVectorsWith(GFilesystemProjectEndpoint endpoint, List<Integer> acl)
			throws InterruptedException {
		final long deadline = System.currentTimeMillis() + 60_000l;
		while (System.currentTimeMillis() < deadline && chunksOf(endpoint)
				.map(x -> x.getMetadata().get(DocumentMetaInfos.CONTENT_CODE)).distinct().count() < 2) {
			Thread.sleep(1000);
		}
		final Set<String> found = vectorsWith(endpoint, acl);
		assertFalse(found.isEmpty(), "the documents have to be indexed");
		return found;
	}

	/** Runs an ingestion of the data source and waits for its end. */
	private JobSummary ingest(GFilesystemProjectEndpoint endpoint) throws Exception {
		final GJobStatus job = ingestionJobService.executeSyncJob(
				persistentObjectManager.findById(GFilesystemProjectEndpoint.class, endpoint.getCode()), null,
				GWorkflowType.STANDARD.name(), GStandardWorkflow.INGESTION.name(), null);
		final long deadline = System.currentTimeMillis() + 200_000l;
		JobSummary summary;
		boolean ended;
		do {
			Thread.sleep(3000);
			summary = workflowStatsService.getJobSummary(job.getCode());
			final GJobStatus stored = persistentObjectManager.findById(GJobStatus.class, job.getCode());
			ended = summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished()
					&& !Boolean.TRUE.equals(stored.getProcessing());
		} while (!ended && System.currentTimeMillis() < deadline);
		assertTrue(ended, "the ingestion has to end");
		return summary;
	}
}
