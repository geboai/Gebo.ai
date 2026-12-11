/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ai.app.tests;

import ai.gebo.application.messaging.workflow.model.ComputedWorkflowStatus;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;

import tools.jackson.core.JacksonException;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowResult;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contentsystems.abstraction.layer.test.TestConstants;
import ai.gebo.architecture.contentsystems.abstraction.layer.test.TestProjectEndpoint;
import ai.gebo.architecture.contentsystems.abstraction.layer.test.TestProjectEndpoint.TestEndpointType;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.jobs.services.GeboJobServiceException;
import ai.gebo.jobs.services.IGGeboIngestionJobQueueService;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.jobs.WorkflowStatus;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.tests.TestChatModelConfiguration;
import ai.gebo.llms.abstraction.layer.tests.TestChatModelSupportServiceImpl;
import ai.gebo.llms.abstraction.layer.tests.TestEmbeddingModelConfiguration;
import ai.gebo.llms.abstraction.layer.tests.TestEmbeddingModelSupportServiceImpl;
import ai.gebo.llms.abstraction.layer.vectorstores.GAccountingExtendedVectorStoreAdapter;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.ragsystem.vectorstores.test.services.TestVectorStore;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandlerRepositoryPattern;
import ai.gebo.systems.abstraction.layer.IGLocalPersistentFolderDiscoveryService;
import ai.gebo.workflows.compute.model.JobSummary;

/**
 * Abstract class for integration tests involving Language Learning Models
 * (LLMs). Provides common functionality for running tests related to content
 * ingestion and processing. AI generated comments
 */
public abstract class AbstractBaseTestLLmsIntegrationTests extends AbstractBaseIntegrationTest {

	/**
	 * Executes a test for ingesting a single content file and ensures the expected
	 * number of files are vectorized. Logs the process and validates the
	 * vectorization and storage of document references.
	 *
	 * @param bundleFile       the file to be ingested
	 * @param extension        the file extension
	 * @param description      description of the test
	 * @param howManyFilesWait expected number of files to be vectorized
	 * @throws GeboJobServiceException           if an error occurs in the job
	 *                                           service
	 * @throws GeboPersistenceException          if an error occurs in persistence
	 * @throws GeboContentHandlerSystemException if an error occurs in content
	 *                                           handling
	 * @throws IOException                       if an I/O error occurs
	 * @throws InterruptedException              if the thread is interrupted
	 * @throws InstantiationException            if instantiation of an object fails
	 * @throws IllegalAccessException            if access to a class or field is
	 *                                           illegal
	 */
	protected void runSingleContentIngestionTest(String bundleFile, String extension, String description,
			long howManyFilesWait)
			throws GeboJobServiceException, GeboPersistenceException, GeboContentHandlerSystemException, IOException,
			InterruptedException, InstantiationException, IllegalAccessException {
		LOGGER.info(
				"*******************************************************************************************************");
		LOGGER.info("Running=>" + description);
		LOGGER.info(
				"*******************************************************************************************************");
		TestProjectEndpoint endpoint = createAndPersist(description, TestProjectEndpoint.class);
		endpoint.setOpenZips(true);
		endpoint.setTestType(TestEndpointType.CONTAINED_CONTENTS);
		endpoint = persistentObjectManager.update(endpoint);
		GProject pj = getProject(endpoint);
		GVirtualFolder folder = new GVirtualFolder();
		folder.setParentProjectCode(endpoint.getParentProjectCode());
		folder.setRootKnowledgebaseCode(pj.getRootKnowledgeBaseCode());
		folder.setCode("runSinglePDFContentsReadingAndEmbedding");
		folder.setDescription("Test runSinglePDFContentsReadingAndEmbedding");
		folder.setProjectEndpointReference(GObjectRef.of(endpoint));
		Path file = extractResource(bundleFile, extension);
		endpoint.getTestVirtualFolders().add(folder);
		// Create a document reference for the file using the reference factory
		GDocumentReference document = docreferenceFactory.createReference(file,
				"runSinglePDFContentsReadingAndEmbedding", null, null, endpoint, folder,
				TestConstants.TEST_CONTENT_SYSTEM_MODULE, TestConstants.TEST_CONTENT_SYSTEM_MODULE);
		endpoint.getTestDocumentReferences().add(document);
		persistentObjectManager.update(endpoint);
		// Execute the ingestion synchronously and obtain job status
		GJobStatus syncJobStatus = ingestionJobService.executeSyncJob(endpoint, null, GWorkflowType.STANDARD.name(),
				GStandardWorkflow.INGESTION.name(), null);
		JobSummary summary = workflowStatsService.getJobSummary(syncJobStatus.getCode());

		int NMAXCYCLES = 20;
		int nCycles = 0;
		do {
			Thread.sleep(10000);
			summary = workflowStatsService.getJobSummary(syncJobStatus.getCode());
			nCycles++;
			LOGGER.info("Cycle " + nCycles);
			printSummary(summary);
		} while ((!(summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished()))
				&& nCycles < NMAXCYCLES);
		summary = workflowStatsService.getJobSummary(syncJobStatus.getCode());
		LOGGER.info("Summary=" + mapper.writeValueAsString(summary));
		assertTrue(summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished(),
				"Contents read have to be terminated in this point");
		/*
		 * assertTrue(summary.getVectorizationTerminated(),
		 * "Vectorization have to be terminated in this point");
		 * assertEquals(howManyFilesWait,
		 * summary.getCurrentBatchDocumentVectorizedCounter(),
		 * "Expected a single resource to be vectorized");
		 */
		IGConfigurableEmbeddingModel embeddingModel = embeddingModelRuntimeDao
				.findByCode(DEFAULT_TEST_EMBEDDING_MODEL_CODE);
		TestVectorStore usedTestVectorStore = getTestVectorStore();
		List<Document> documents = usedTestVectorStore.getStoredForMetaAttributeAndValue(DocumentMetaInfos.CONTENT_CODE,
				document.getCode());
		assertNotNull(documents, "Documents have to be stored in vector store with meta info with key=>"
				+ DocumentMetaInfos.CONTENT_CODE + " coherent with the single ingested document");
		org.junit.jupiter.api.Assertions.assertFalse(documents.isEmpty(), "Documents list cannot be empty");
		Map<Object, List<Document>> splittedForCodes = usedTestVectorStore
				.getStoredForMetaAttribute(DocumentMetaInfos.CONTENT_CODE);
		Assertions.assertFalse(splittedForCodes.isEmpty(), "The vector store has received 0 values splitted by code");
		Assertions.assertEquals(splittedForCodes.size(), howManyFilesWait,
				"The number of received files must be equal to the expected value");

		LOGGER.info(
				"*******************************************************************************************************");
		LOGGER.info("Exiting=>" + description);
		LOGGER.info(
				"*******************************************************************************************************");
		cleanPersistent(endpoint);
	}

	/**
	 * Executes a test for ingesting multiple content files and ensures the expected
	 * number of files are vectorized. Logs the process and validates the results.
	 *
	 * @param bundleFiles      list of files to be ingested
	 * @param description      description of the test
	 * @param howManyFilesWait expected number of files to be vectorized
	 * @throws GeboJobServiceException           if an error occurs in the job
	 *                                           service
	 * @throws GeboPersistenceException          if an error occurs in persistence
	 * @throws GeboContentHandlerSystemException if an error occurs in content
	 *                                           handling
	 * @throws IOException                       if an I/O error occurs
	 * @throws InterruptedException              if the thread is interrupted
	 * @throws InstantiationException            if instantiation of an object fails
	 * @throws IllegalAccessException            if access to a class or field is
	 *                                           illegal
	 */
	protected void runContentsIngestionTest(List<String> bundleFiles, String description, long howManyFilesWait)
			throws GeboJobServiceException, GeboPersistenceException, GeboContentHandlerSystemException, IOException,
			InterruptedException, InstantiationException, IllegalAccessException {
		LOGGER.info(
				"*******************************************************************************************************");
		LOGGER.info("Running=>" + description);
		LOGGER.info(
				"*******************************************************************************************************");
		TestProjectEndpoint endpoint = createAndPersist(description, TestProjectEndpoint.class);
		endpoint.setOpenZips(true);
		endpoint.setTestType(TestEndpointType.PATH_CONTENTS);
		endpoint = persistentObjectManager.update(endpoint);
		GProject pj = getProject(endpoint);
		GVirtualFolder folder = new GVirtualFolder();
		folder.setParentProjectCode(endpoint.getParentProjectCode());
		folder.setRootKnowledgebaseCode(pj.getRootKnowledgeBaseCode());
		folder.setCode("runContentsIngestionTest");
		folder.setDescription("Test runContentsIngestionTest");
		for (String bundled : bundleFiles) {
			String extension = bundled.substring(bundled.lastIndexOf("."));
			Path file = extractResource(bundled, extension);
			endpoint.getTestFilesystemPaths().add(file.toString());
		}
		endpoint.getTestVirtualFolders().add(folder);

		persistentObjectManager.update(endpoint);
		// Run the test and wait for results checking based on the expected number of
		// files
		runAndWaitDoneCheckingResults(endpoint, howManyFilesWait, true);
		cleanPersistent(endpoint);
		LOGGER.info(
				"*******************************************************************************************************");
		LOGGER.info("Exiting=>" + description);
		LOGGER.info(
				"*******************************************************************************************************");
	}

	/**
	 * The documents a job deleted, in every step of its workflow: an ingestion
	 * counts them on its REGISTRATION step, which deletes them.
	 */
	protected static long deletedDocuments(ComputedWorkflowStatus step) {
		if (step == null) {
			return 0;
		}
		long deleted = step.getBatchDeletedDocuments();
		for (ComputedWorkflowStatus child : step.getChilds()) {
			deleted += deletedDocuments(child);
		}
		return deleted;
	}

	/** The status of a workflow step of a job, found among the steps after the given one. */
	protected static ComputedWorkflowStatus stepOf(ComputedWorkflowStatus step, GStandardWorkflowStep wanted) {
		if (step == null) {
			return null;
		}
		if (wanted.name().equalsIgnoreCase(step.getWorkflowStepId())) {
			return step;
		}
		for (ComputedWorkflowStatus child : step.getChilds()) {
			ComputedWorkflowStatus found = stepOf(child, wanted);
			if (found != null) {
				return found;
			}
		}
		return null;
	}

	@Autowired
	IGContentManagementSystemHandlerRepositoryPattern contentHandlers;

	/**
	 * Checks, on every document an ingestion registered for a data source, that its
	 * handler reads its tree again from the source as the whole reading gave it: the
	 * root first, with the same codes, names, dates, parents, ACL and knowledge base,
	 * and without the tickets or pages under it, which are trees of their own.
	 *
	 * @param endpoint      The data source ingested.
	 * @param expectedSizes How many documents each tree of more than one document has,
	 *                      in ascending order.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	protected void assertEveryTreeIsReadAgain(GProjectEndpoint endpoint, List<Integer> expectedSizes)
			throws Exception {
		final IGContentManagementSystemHandler handler = contentHandlers.findByHandledEndpoint(endpoint);
		final List<GDocumentReference> registered;
		try (Stream<GDocumentReference> all = documentReferenceRepository
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(endpoint.getClass().getName(),
						endpoint.getCode())) {
			registered = all.toList();
		}
		final Map<String, Integer> found = new java.util.TreeMap<String, Integer>();
		for (GDocumentReference document : registered) {
			final String root = document.getTreeRoot() != null ? document.getTreeRoot().getDocumentCode()
					: document.getCode();
			final List<GDocumentReference> whole = registered.stream()
					.filter(d -> root.equals(d.getTreeRoot() != null ? d.getTreeRoot().getDocumentCode() : d.getCode()))
					.toList();
			final List<GDocumentReference> read = handler.readDocumentTree(endpoint, document);
			assertEquals(root, read.get(0).getCode(), "the root comes first in the tree of " + document.getCode());
			assertEquals(describedByCode(whole), describedByCode(read), "the tree of " + document.getCode());
			final List<String> before = new ArrayList<String>();
			for (GDocumentReference part : read) {
				assertTrue(part == read.get(0) || before.contains(part.getParentDocumentCode()),
						part.getCode() + " comes after its parent " + part.getParentDocumentCode());
				before.add(part.getCode());
			}
			if (read.size() > 1) {
				found.put(root, read.size());
			}
		}
		assertEquals(expectedSizes, found.values().stream().sorted().toList(),
				"the trees of more than one document: " + found);
	}

	/** The zip the tests of the ticket systems attach to a ticket: two files with the same name, in two folders. */
	protected static final String EVIDENCE_ZIP = "evidence.zip";
	private static final Map<String, String> EVIDENCE = Map.of("before/steps.txt",
			"The steps taken before the failure: the large mail was composed.", "after/steps.txt",
			"The steps taken after the failure: the queue was emptied by hand.");
	/** The files of that zip: what of it is read into the vectors. */
	protected static final int EVIDENCE_FILES = EVIDENCE.size();
	/** The documents that zip is when it is opened: itself and its files. */
	protected static final int EVIDENCE_DOCUMENTS = 1 + EVIDENCE_FILES;

	/** The content of {@link #EVIDENCE_ZIP}. */
	protected static byte[] evidenceZip() throws IOException {
		final ByteArrayOutputStream content = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(content)) {
			for (Map.Entry<String, String> file : EVIDENCE.entrySet()) {
				zip.putNextEntry(new ZipEntry(file.getKey()));
				zip.write(file.getValue().getBytes(StandardCharsets.UTF_8));
				zip.closeEntry();
			}
		}
		return content.toByteArray();
	}

	/**
	 * Checks that the zip attached to a ticket was opened: each of its files is a
	 * document under it, of the tree of the ticket, with its words in the vectors.
	 */
	protected void assertTheEvidenceIsOpened(GProjectEndpoint endpoint, List<Document> stored) {
		final List<GDocumentReference> registered;
		try (Stream<GDocumentReference> all = documentReferenceRepository
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(endpoint.getClass().getName(),
						endpoint.getCode())) {
			registered = all.toList();
		}
		final GDocumentReference zip = registered.stream().filter(d -> EVIDENCE_ZIP.equals(d.getName())).findFirst()
				.orElseThrow(() -> new AssertionError("No " + EVIDENCE_ZIP + " among "
						+ registered.stream().map(GDocumentReference::getCode).toList()));
		assertEquals(Boolean.TRUE, zip.getHasChilds(), "the zip is a document with child documents");
		EVIDENCE.forEach((path, words) -> {
			final GDocumentReference file = registered.stream().filter(d -> path.equals(d.getName())).findFirst()
					.orElseThrow(() -> new AssertionError("No " + path + " of the zip was registered"));
			assertEquals(zip.getCode() + "#" + path, file.getCode());
			assertEquals(zip.getCode(), file.getParentDocumentCode());
			assertEquals(zip.getTreeRoot().getDocumentCode(), file.getTreeRoot().getDocumentCode());
			assertTrue(stored.stream().anyMatch(d -> d.getText() != null && d.getText().contains(words)),
					"The words of " + path + " of the zip must be in the vectors");
		});
	}

	private static List<String> describedByCode(List<GDocumentReference> documents) {
		return documents.stream()
				.map(d -> d.getCode() + " | " + d.getName() + " | in " + d.getParentVirtualFolderCode() + " | under "
						+ d.getParentDocumentCode() + " | " + d.getHasChilds() + " | "
						+ (d.getModificationDate() != null ? d.getModificationDate().getTime() : null) + " | "
						+ d.getFileSize() + " | " + d.getAclAliases() + " | " + d.getRootKnowledgebaseCode() + " | "
						+ d.getParentProjectCode() + " | "
						+ d.getProjectEndpointReference().getCode() + " | "
						+ (d.getTreeRoot() != null ? d.getTreeRoot().getDocumentCode() + " at "
								+ d.getTreeRoot().getPosition() : "alone"))
				.sorted().toList();
	}
}
