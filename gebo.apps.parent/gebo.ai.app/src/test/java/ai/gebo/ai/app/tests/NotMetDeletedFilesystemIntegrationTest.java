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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowStatus;
import ai.gebo.filesystem.content.handler.GFilesystemContentManagementSystem;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.filesystem.content.handler.IGFilesystemContentManagementSystemHandler;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.workflows.compute.model.JobSummary;

/**
 * Certifies, over the whole ingestion workflow of a filesystem data source, that a
 * publication reading it with no error deletes what it did not meet: the files of a
 * folder taken out of its selection are logically deleted, their vectors erased, the
 * folders under it deleted too. A file the publication meets and does not vectorize
 * (its extension is not among the ones vectorized) stays, and a data source that
 * selects no folder deletes nothing.
 */
public class NotMetDeletedFilesystemIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String OTHER_DOCX = "TEST-CONTENTS-001/file-sample_1MB.docx";

	@Autowired
	IGFilesystemContentManagementSystemHandler filesystemHandler;

	@Test
	public void aDeselectedFolderLosesItsDocumentsAndTheirVectors() throws Exception {
		GFilesystemProjectEndpoint endpoint = createAndPersist("deselected folder", GFilesystemProjectEndpoint.class);
		final Path base = folderOf(endpoint);
		final Path kept = Files.createDirectories(base.resolve("kept"));
		final Path deselected = Files.createDirectories(base.resolve("deselected"));
		final Path inner = Files.createDirectories(deselected.resolve("inner"));
		Files.copy(extractResource(TEST_001_DOCX_FILE, ".docx"), kept.resolve("staying.docx"),
				StandardCopyOption.REPLACE_EXISTING);
		Files.copy(extractResource(TEST_001_ODT_FILE, ".odt"), deselected.resolve("leaving.odt"),
				StandardCopyOption.REPLACE_EXISTING);
		Files.copy(extractResource(OTHER_DOCX, ".docx"), inner.resolve("leaving-too.docx"),
				StandardCopyOption.REPLACE_EXISTING);
		endpoint.setPath(List.of(VFilesystemReference.from(kept), VFilesystemReference.from(deselected)));
		endpoint = persistentObjectManager.update(endpoint);
		ingest(endpoint);
		final String staying = codeOf(endpoint, "staying.docx");
		final String leaving = codeOf(endpoint, "leaving.odt");
		final String leavingToo = codeOf(endpoint, "leaving-too.docx");
		final Set<String> stayingVectors = awaitVectors(staying, true);
		awaitVectors(leaving, true);
		awaitVectors(leavingToo, true);

		endpoint.setPath(List.of(VFilesystemReference.from(kept)));
		endpoint = persistentObjectManager.update(endpoint);
		final ComputedWorkflowStatus publication = ingest(endpoint).getWorkflowStatus().getRootStatus();

		assertEquals(2, publication.getBatchDeletedDocuments(), "the two files of the folder deselected");
		assertEquals(Boolean.TRUE, documentReferenceRepository.findById(leaving).get().getDeleted());
		assertEquals(Boolean.TRUE, documentReferenceRepository.findById(leavingToo).get().getDeleted());
		assertTrue(awaitVectors(leaving, false).isEmpty(), "their vectors erased");
		assertTrue(awaitVectors(leavingToo, false).isEmpty());
		final String dataSource = endpoint.getCode();
		final GVirtualFolder innerFolder = persistentObjectManager.findAll(GVirtualFolder.class).stream()
				.filter(x -> x.getProjectEndpointReference() != null
						&& dataSource.equals(x.getProjectEndpointReference().getCode())
						&& "inner".equals(x.getName()))
				.findFirst().orElseThrow(() -> new AssertionError("no folder inner"));
		assertEquals(Boolean.TRUE, innerFolder.getDeleted(), "a folder not met is deleted as well");
		assertFalse(Boolean.TRUE.equals(documentReferenceRepository.findById(staying).get().getDeleted()));
		assertEquals(stayingVectors, vectorIds(staying), "the file still selected keeps its vectors");
		cleanPersistent(endpoint);
	}

	@Test
	public void aFileMetAndNotVectorizedStays() throws Exception {
		GFilesystemProjectEndpoint endpoint = createAndPersist("files not vectorized", GFilesystemProjectEndpoint.class);
		final Path folder = Files.createDirectories(folderOf(endpoint));
		Files.copy(extractResource(TEST_001_DOCX_FILE, ".docx"), folder.resolve("vectorized.docx"),
				StandardCopyOption.REPLACE_EXISTING);
		Files.copy(extractResource(TEST_001_ODT_FILE, ".odt"), folder.resolve("not-vectorized.odt"),
				StandardCopyOption.REPLACE_EXISTING);
		endpoint.setPath(List.of(VFilesystemReference.from(folder)));
		endpoint.setVectorizeOnlyExtensions(List.of(".docx"));
		endpoint = persistentObjectManager.update(endpoint);
		ingest(endpoint);
		final String skipped = codeOf(endpoint, "not-vectorized.odt");

		final ComputedWorkflowStatus again = ingest(endpoint).getWorkflowStatus().getRootStatus();

		assertEquals(0, again.getBatchDeletedDocuments());
		final GDocumentReference record = documentReferenceRepository.findById(skipped).get();
		assertFalse(Boolean.TRUE.equals(record.getDeleted()), "met, so not deleted");
		assertEquals(Boolean.TRUE, record.getSkippedVectorizationContent());
		assertFalse(Boolean.TRUE.equals(
				documentReferenceRepository.findById(codeOf(endpoint, "vectorized.docx")).get().getDeleted()));
		cleanPersistent(endpoint);
	}

	@Test
	public void aDataSourceSelectingNoFolderDeletesNothing() throws Exception {
		GFilesystemProjectEndpoint endpoint = createAndPersist("no folder selected", GFilesystemProjectEndpoint.class);
		final Path folder = Files.createDirectories(folderOf(endpoint));
		Files.copy(extractResource(TEST_001_DOCX_FILE, ".docx"), folder.resolve("left.docx"),
				StandardCopyOption.REPLACE_EXISTING);
		endpoint.setPath(List.of(VFilesystemReference.from(folder)));
		endpoint = persistentObjectManager.update(endpoint);
		ingest(endpoint);
		final String left = codeOf(endpoint, "left.docx");

		endpoint.setPath(null);
		endpoint = persistentObjectManager.update(endpoint);
		final ComputedWorkflowStatus nothingSelected = ingest(endpoint).getWorkflowStatus().getRootStatus();

		assertEquals(0, nothingSelected.getBatchDeletedDocuments());
		assertFalse(Boolean.TRUE.equals(documentReferenceRepository.findById(left).get().getDeleted()));
		cleanPersistent(endpoint);
	}

	private Path folderOf(GFilesystemProjectEndpoint endpoint) throws Exception {
		final GFilesystemContentManagementSystem system = filesystemHandler.getSystem(endpoint);
		return Path.of(localFolderDiscoveryService.getLocalPersistentFolder(system, endpoint));
	}

	/** Runs an ingestion of the endpoint and waits for its end. */
	private JobSummary ingest(GFilesystemProjectEndpoint endpoint) throws Exception {
		GJobStatus job = ingestionJobService.executeSyncJob(endpoint, null, GWorkflowType.STANDARD.name(),
				GStandardWorkflow.INGESTION.name(), null);
		JobSummary summary = null;
		int cycles = 0;
		Thread.sleep(5000);
		do {
			Thread.sleep(5000);
			summary = workflowStatsService.getJobSummary(job.getCode());
			printSummary(summary);
			cycles++;
		} while (!(summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished()) && cycles < 40);
		assertTrue(summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished(),
				"the ingestion has to end");
		assertFalse(summary.getWorkflowStatus().isHasErrors(), "the ingestion has no errors");
		return summary;
	}

	private String codeOf(GFilesystemProjectEndpoint endpoint, String name) {
		try (Stream<GDocumentReference> documents = documentReferenceRepository
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
						endpoint.getClass().getName(), endpoint.getCode(), "-")) {
			return documents.filter(x -> name.equals(x.getName())).map(GDocumentReference::getCode).findFirst()
					.orElseThrow(() -> new AssertionError("no document " + name));
		}
	}

	/** The ids of the document's vectors stored now (the deleted ones left out). */
	private Set<String> vectorIds(String code) {
		return getTestVectorStore().getAllData().stream()
				.filter(x -> x.getMetadata() != null && code.equals(x.getMetadata().get(DocumentMetaInfos.CONTENT_CODE)))
				.map(Document::getId).collect(Collectors.toCollection(HashSet::new));
	}

	/** Waits for the document to have vectors, or to have none, and gives the ones it has. */
	private Set<String> awaitVectors(String code, boolean present) throws InterruptedException {
		final long deadline = System.currentTimeMillis() + 60_000l;
		Set<String> now = vectorIds(code);
		while (System.currentTimeMillis() < deadline && now.isEmpty() == present) {
			Thread.sleep(1000);
			now = vectorIds(code);
		}
		assertEquals(present, !now.isEmpty(),
				present ? "the document " + code + " has to be indexed" : "the vectors of " + code + " have to go");
		return now;
	}
}
