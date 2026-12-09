/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.virtualremotefs.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import ai.gebo.ai.app.tests.AbstractBaseTestLLmsIntegrationTests;
import ai.gebo.ai.app.virtualremotefs.tests.architecture.TestRootHolder;
import ai.gebo.ai.app.virtualremotefs.tests.architecture.TestVirtualRemoteProjectEndpoint;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.integration.tests.model.TestVirtualFilesystemNode;
import ai.gebo.jobs.services.GeboJobServiceException;
import ai.gebo.jobs.services.IGeboInversionOfControlIngestionService;
import ai.gebo.jobs.services.IGeboInversionOfControlIngestionService.GConsumers;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.monolithic.app.Main;
import ai.gebo.systems.abstraction.layer.ChangedContentsConsumingSessionParam;
import ai.gebo.systems.abstraction.layer.RemoteVirtualFileSystemContentConsumingSessionParam;
import ai.gebo.systems.abstraction.layer.RemoteVirtualFileSystemContentConsumingSessionParam.OperationType;
import ai.gebo.systems.abstraction.layer.RemoteVirtualFileSystemContentConsumingSessionParam.VirtualFileSystemOperation;
import ai.gebo.workflows.compute.model.JobSummary;

/**
 * Certifies, on a remote virtual filesystem, what a publication reading the whole data
 * source with no error deletes: what it did not meet. A folder taken out of the
 * selection goes with its documents and folders; an item moved leaves its old copy
 * deleted and its new one live. A publication whose listing failed, a session reading
 * only what its operations add and a data source selecting nothing delete nothing. Two
 * sessions never read the data source together: a publication is refused while a
 * session its caller feeds (the folder watcher's kind) runs, and such a session is
 * refused while a publication runs.
 */
@SpringBootTest(classes = Main.class)
public class NotMetDeletedRemoteIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	@Autowired
	IGeboInversionOfControlIngestionService handOvers;

	@AfterEach
	void openTheRemoteSystem() {
		TestRootHolder.failingListings.clear();
		final CountDownLatch gate = TestRootHolder.listingGate;
		TestRootHolder.listingGate = null;
		if (gate != null) {
			gate.countDown();
		}
	}

	/** A node of the remote system; top folders have no parent, so each is selected as a root. */
	private static TestVirtualFilesystemNode node(String id, TestVirtualFilesystemNode... childs) {
		final TestVirtualFilesystemNode node = new TestVirtualFilesystemNode();
		node.setId(id);
		node.setName(id);
		node.setFolder(childs.length > 0 || id.contains("folder"));
		node.setResource(!node.isFolder());
		node.setUrl("http://remote.example/" + id);
		node.setContent(node.isResource() ? "The content of " + id + ", for the knowledge base." : null);
		node.setChilds(new ArrayList<TestVirtualFilesystemNode>(List.of(childs)));
		for (TestVirtualFilesystemNode child : childs) {
			child.parent = node;
		}
		return node;
	}

	private static TestVirtualFilesystemNode remote(TestVirtualFilesystemNode... tops) {
		final TestVirtualFilesystemNode root = node("remote-root", tops);
		for (TestVirtualFilesystemNode top : tops) {
			top.parent = null;
		}
		TestRootHolder.rootNode = root;
		return root;
	}

	private static VFilesystemReference selected(String id) {
		final GVirtualFilesystemRoot root = new GVirtualFilesystemRoot();
		root.setAbsolutePath("/");
		root.setCode(id);
		final VFilesystemReference reference = new VFilesystemReference();
		reference.root = root;
		return reference;
	}

	private TestVirtualRemoteProjectEndpoint select(TestVirtualRemoteProjectEndpoint endpoint, String... ids)
			throws Exception {
		final List<VFilesystemReference> paths = new ArrayList<>();
		for (String id : ids) {
			paths.add(selected(id));
		}
		endpoint.setPaths(paths);
		return persistentObjectManager.update(endpoint);
	}

	/** A session on the data source and the wait for its workflow to end. */
	private JobSummary publish(TestVirtualRemoteProjectEndpoint endpoint, AbstractContentConsumingSessionParam param)
			throws Exception {
		final GJobStatus job = ingestionJobService.executeSyncJob(endpoint, param, GWorkflowType.STANDARD.name(),
				GStandardWorkflow.INGESTION.name(), null);
		JobSummary summary = null;
		final long deadline = System.currentTimeMillis() + 120_000l;
		do {
			Thread.sleep(2000);
			summary = workflowStatsService.getJobSummary(job.getCode());
		} while (!(summary != null && summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished())
				&& System.currentTimeMillis() < deadline);
		return summary;
	}

	/** The record of a node in the data source: the one whose code ends with its id. */
	private <T extends GAbstractVirtualFilesystemObject> T record(Class<T> type,
			TestVirtualRemoteProjectEndpoint endpoint, String path) throws Exception {
		return persistentObjectManager.findAll(type).stream()
				.filter(x -> x.getProjectEndpointReference() != null
						&& endpoint.getCode().equals(x.getProjectEndpointReference().getCode())
						&& x.getCode().endsWith("/" + path))
				.findFirst().orElseThrow(() -> new AssertionError("no record of " + path));
	}

	private boolean deleted(TestVirtualRemoteProjectEndpoint endpoint, String path) throws Exception {
		return Boolean.TRUE.equals(record(GDocumentReference.class, endpoint, path).getDeleted());
	}

	private boolean deletedFolder(TestVirtualRemoteProjectEndpoint endpoint, String path) throws Exception {
		return Boolean.TRUE.equals(record(GVirtualFolder.class, endpoint, path).getDeleted());
	}

	@Test
	public void aDeselectedFolderIsDeletedWithItsDocumentsAndFolders() throws Exception {
		remote(node("folder-a", node("a1"), node("a2")),
				node("folder-b", node("b1"), node("folder-b2", node("b2"))));
		TestVirtualRemoteProjectEndpoint endpoint = createAndPersist("remote deselected folder",
				TestVirtualRemoteProjectEndpoint.class);
		endpoint = select(endpoint, "folder-a", "folder-b");
		publish(endpoint, null);
		assertFalse(deleted(endpoint, "folder-b/b1"));

		endpoint = select(endpoint, "folder-a");
		final JobSummary deselection = publish(endpoint, null);

		assertTrue(deleted(endpoint, "folder-b/b1"));
		assertTrue(deleted(endpoint, "folder-b/folder-b2/b2"));
		assertTrue(deletedFolder(endpoint, "folder-b"), "the folder deselected");
		assertTrue(deletedFolder(endpoint, "folder-b/folder-b2"), "and the folder in it");
		assertFalse(deleted(endpoint, "folder-a/a1"));
		assertFalse(deleted(endpoint, "folder-a/a2"));
		assertFalse(deletedFolder(endpoint, "folder-a"));
		assertEquals(2, deselection.getWorkflowStatus().getRootStatus().getBatchDeletedDocuments());
		cleanPersistent(endpoint);
	}

	@Test
	public void aMovedItemLeavesItsOldCopyDeletedAndItsNewOneLive() throws Exception {
		final TestVirtualFilesystemNode moving = node("moving");
		final TestVirtualFilesystemNode from = node("folder-from", node("still"), moving);
		final TestVirtualFilesystemNode to = node("folder-to", node("there"));
		remote(from, to);
		TestVirtualRemoteProjectEndpoint endpoint = createAndPersist("remote moved item",
				TestVirtualRemoteProjectEndpoint.class);
		endpoint = select(endpoint, "folder-from", "folder-to");
		publish(endpoint, null);

		from.getChilds().remove(moving);
		to.getChilds().add(moving);
		publish(endpoint, null);

		assertTrue(deleted(endpoint, "folder-from/moving"), "the old copy");
		assertFalse(deleted(endpoint, "folder-to/moving"), "the new one");
		assertFalse(deleted(endpoint, "folder-from/still"));
		cleanPersistent(endpoint);
	}

	@Test
	public void aPublicationWhoseListingFailedDeletesNothing() throws Exception {
		remote(node("folder-fine", node("fine")), node("folder-refused", node("unlisted")));
		TestVirtualRemoteProjectEndpoint endpoint = createAndPersist("remote listing refused",
				TestVirtualRemoteProjectEndpoint.class);
		endpoint = select(endpoint, "folder-fine", "folder-refused");
		publish(endpoint, null);

		TestRootHolder.failingListings.add("folder-refused");
		final JobSummary refused = publish(endpoint, null);

		assertTrue(refused.getWorkflowStatus().isHasErrors(), "the listing refused is an error of the job");
		assertFalse(deleted(endpoint, "folder-refused/unlisted"), "not met, but not gone");
		assertFalse(deleted(endpoint, "folder-fine/fine"));
		cleanPersistent(endpoint);
	}

	@Test
	public void aSessionReadingWhatItsOperationsAddDeletesNothing() throws Exception {
		remote(node("folder-one", node("one")), node("folder-two", node("two")),
				node("folder-added", node("added")));
		TestVirtualRemoteProjectEndpoint endpoint = createAndPersist("remote incremental session",
				TestVirtualRemoteProjectEndpoint.class);
		endpoint = select(endpoint, "folder-one", "folder-two");
		publish(endpoint, null);

		endpoint = select(endpoint, "folder-one");
		final RemoteVirtualFileSystemContentConsumingSessionParam incremental = new RemoteVirtualFileSystemContentConsumingSessionParam();
		incremental.getOperations().add(new VirtualFileSystemOperation(OperationType.ADD, selected("folder-added")));
		publish(endpoint, incremental);

		assertFalse(deleted(endpoint, "folder-two/two"), "an incremental session deletes nothing");
		assertFalse(deleted(endpoint, "folder-added/added"), "what it adds is read");
		cleanPersistent(endpoint);
	}

	@Test
	public void aDataSourceSelectingNothingDeletesNothing() throws Exception {
		remote(node("folder-archive", node("archived")));
		TestVirtualRemoteProjectEndpoint endpoint = createAndPersist("remote nothing selected",
				TestVirtualRemoteProjectEndpoint.class);
		endpoint = select(endpoint, "folder-archive");
		publish(endpoint, null);

		endpoint = select(endpoint);
		publish(endpoint, null);

		assertFalse(deleted(endpoint, "folder-archive/archived"));
		assertFalse(deletedFolder(endpoint, "folder-archive"));
		cleanPersistent(endpoint);
	}

	@Test
	public void aPublicationIsRefusedWhileAHandOverRuns() throws Exception {
		remote(node("folder-handed", node("handed")));
		TestVirtualRemoteProjectEndpoint endpoint = createAndPersist("remote publication during a hand-over",
				TestVirtualRemoteProjectEndpoint.class);
		endpoint = select(endpoint, "folder-handed");
		final TestVirtualRemoteProjectEndpoint dataSource = endpoint;

		final GConsumers handOver = handOvers.getConsumer(endpoint, new ChangedContentsConsumingSessionParam());
		try {
			assertTrue(ingestionJobService.isRunningSyncJob(endpoint), "the hand-over runs on the data source");
			assertThrows(GeboJobServiceException.class, () -> ingestionJobService.executeSyncJob(dataSource, null,
					GWorkflowType.STANDARD.name(), GStandardWorkflow.INGESTION.name(), null));
			assertThrows(GeboJobServiceException.class, () -> ingestionJobService.createNewAsyncJob(dataSource, null,
					GWorkflowType.STANDARD.name(), GStandardWorkflow.INGESTION.name(), null));
		} finally {
			handOver.getContentConsumer().endConsuming();
			handOver.getMessagesConsumer().endConsuming();
			handOver.end();
		}
		assertFalse(ingestionJobService.isRunningSyncJob(endpoint));
		assertNotNull(publish(endpoint, null), "the publication starts once the hand-over ended");
		assertFalse(deleted(endpoint, "folder-handed/handed"));
		cleanPersistent(endpoint);
	}

	@Test
	public void aHandOverIsRefusedWhileAPublicationRuns() throws Exception {
		remote(node("folder-held", node("held")));
		TestVirtualRemoteProjectEndpoint endpoint = createAndPersist("remote hand-over during a publication",
				TestVirtualRemoteProjectEndpoint.class);
		final TestVirtualRemoteProjectEndpoint dataSource = select(endpoint, "folder-held");
		final CountDownLatch gate = new CountDownLatch(1);
		TestRootHolder.listingGate = gate;

		final CompletableFuture<JobSummary> publication = CompletableFuture.supplyAsync(() -> {
			try {
				return publish(dataSource, null);
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		});
		final long deadline = System.currentTimeMillis() + 30_000l;
		while (!ingestionJobService.isRunningSyncJob(dataSource) && System.currentTimeMillis() < deadline) {
			Thread.sleep(200);
		}
		assertTrue(ingestionJobService.isRunningSyncJob(dataSource), "the publication runs, held at its listing");
		assertThrows(GeboJobServiceException.class,
				() -> handOvers.getConsumer(dataSource, new ChangedContentsConsumingSessionParam()));

		TestRootHolder.listingGate = null;
		gate.countDown();
		publication.get(3, TimeUnit.MINUTES);
		assertFalse(deleted(dataSource, "folder-held/held"));
		final GConsumers handOver = handOvers.getConsumer(dataSource, new ChangedContentsConsumingSessionParam());
		handOver.getContentConsumer().endConsuming();
		handOver.end();
		cleanPersistent(dataSource);
	}
}
