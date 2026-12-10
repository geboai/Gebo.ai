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
import java.nio.file.attribute.FileTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageReceiver;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.content_changes_notification.model.GDocumentsChangesSubscription;
import ai.gebo.content_changes_notification.services.IGChangesNotificationWorkflowService;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangesCheckEndedPayload;
import ai.gebo.core.messages.GChangedContentEventPayload.ChangedEventType;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.filesystem.content.handler.GFilesystemContentManagementSystem;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.filesystem.content.handler.IGFilesystemContentManagementSystemHandler;
import ai.gebo.filesystem.content.handler.controllers.FileSystemsController;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.DocumentWorkflowReferenceSnapshotRepository;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.workflows.compute.service.impl.GWorkflowStatusDeamonServiceImpl;

/**
 * Certifies a subscription to the changes of a data source from its polls to the
 * component it names: the jobs they start, the snapshots they leave, the events they notify.
 */
public class DocumentsChangesSubscriptionIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	@Autowired
	IGFilesystemContentManagementSystemHandler filesystemHandler;
	@Autowired
	FileSystemsController fileSystemsController;
	@Autowired
	IGChangesNotificationWorkflowService changes;
	@Autowired
	DocumentWorkflowReferenceSnapshotRepository snapshots;

	@Autowired
	IGMessageBroker broker;
	@Autowired
	MongoTemplate mongo;
	@Autowired
	GWorkflowStatusDeamonServiceImpl daemon;

	private final List<GChangedContentElement> received = new CopyOnWriteArrayList<>();
	private final List<GChangesCheckEndedPayload> ends = new CopyOnWriteArrayList<>();
	/** The changes and the ends in the order they arrived, each with its job. */
	private final List<String> told = new CopyOnWriteArrayList<>();
	private final Subscriber subscriber = new Subscriber();

	/** The messaging component the changes are sent to, one per test. */
	private class Subscriber implements IGMessageReceiver {
		private final String component = "changes-subscriber-" + UUID.randomUUID();

		@Override
		public String getMessagingModuleId() {
			return "changes-subscribers-test-module";
		}

		@Override
		public String getMessagingSystemId() {
			return component;
		}

		@Override
		public SystemComponentType getComponentType() {
			return SystemComponentType.APPLICATION_COMPONENT;
		}

		@Override
		public List<String> getAcceptedPayloadTypes() {
			return List.of(GChangedContentEventPayload.class.getName(), GChangesCheckEndedPayload.class.getName());
		}

		@Override
		public boolean isAcceptEveryPayloadType() {
			return false;
		}

		@Override
		@SuppressWarnings("rawtypes")
		public void accept(GMessageEnvelope message) {
			if (message.getPayload() instanceof GChangesCheckEndedPayload end) {
				told.add("end of " + end.getJobId());
				ends.add(end);
				return;
			}
			final GChangedContentEventPayload change = (GChangedContentEventPayload) message.getPayload();
			told.add("change of " + change.getJobId());
			received.add(change.getEventData());
		}
	}

	@BeforeEach
	public void registerTheSubscriber() {
		broker.addSystemComponent(subscriber);
	}

	private void subscribe(GObjectRef<GProjectEndpoint> dataSource, Date from, String subscription) throws Exception {
		changes.subscribeDataSourceDocumentsModificationsPolling(dataSource, from, subscription,
				subscriber.getMessagingModuleId(), subscriber.getMessagingSystemId(), 10l);
	}

	/** Its period is elapsed: the next look finds its poll due. */
	private void periodElapses(String subscription) {
		mongo.updateFirst(Query.query(Criteria.where("_id").is(subscription)), Update.update("nextPollAt", new Date(0l)),
				GDocumentsChangesSubscription.class);
	}

	private GDocumentsChangesSubscription stored(String subscription) {
		return mongo.findById(subscription, GDocumentsChangesSubscription.class);
	}

	@Test
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void theChangesOfAFolderReachTheirSubscription() throws Exception {
		GFilesystemProjectEndpoint endpoint = createAndPersist("changes of a folder", GFilesystemProjectEndpoint.class);
		final GFilesystemContentManagementSystem system = filesystemHandler.getSystem(endpoint);
		final Path folder = Files
				.createDirectories(Path.of(localFolderDiscoveryService.getLocalPersistentFolder(system, endpoint)));
		final long from = System.currentTimeMillis() - 60_000l;
		final Path old = write(folder.resolve("old.txt"), "an old file", from - 3_600_000l);
		final Path recent = write(folder.resolve("recent.txt"), "a recent file", from + 10_000l);
		endpoint.setPath(List.of(VFilesystemReference.from(folder)));
		endpoint = persistentObjectManager.update(endpoint);
		final GObjectRef<GProjectEndpoint> dataSource = (GObjectRef) GObjectRef.of(endpoint);
		final String subscription = "changes-" + UUID.randomUUID();

		subscribe(dataSource, new Date(from), subscription);
		try {
			await("the recent file is new", () -> received.size() == 1);
			assertChange(0, ChangedEventType.NEW_ELEMENT, "recent.txt");
			await("both have a snapshot", () -> snapshotOf(subscription, "old.txt") != null
					&& snapshotOf(subscription, "recent.txt") != null);
			assertNull(snapshotOf(subscription, "old.txt").getHash(), "an old file is not read");
			assertNotNull(snapshotOf(subscription, "recent.txt").getHash());
			// the end comes after the change, with its job
			awaitEnd(1);
			final String firstJob = stored(subscription).getLastJobId();
			assertEquals(List.of("change of " + firstJob, "end of " + firstJob), told);
			assertEquals(dataSource.getCode(), ends.get(0).getDataSource().getCode());
			assertEquals(subscription, ends.get(0).getCorrelationId());
			assertNotNull(ends.get(0).getJobStartDateTime());

			write(old, "an old file, changed", from + 20_000l);
			periodElapses(subscription);
			await("the old file is modified", () -> received.size() == 2);
			assertChange(1, ChangedEventType.MODIFIED, "old.txt");
			awaitEnd(2);
			final String secondJob = stored(subscription).getLastJobId();
			assertEquals(List.of("change of " + secondJob, "end of " + secondJob), told.subList(2, 4));

			// touched, the same content: its snapshot moves on, nothing is notified
			final long touched = from + 30_000l;
			Files.setLastModifiedTime(recent, FileTime.fromMillis(touched));
			periodElapses(subscription);
			await("the snapshot of the file touched is updated",
					() -> snapshotOf(subscription, "recent.txt").getModifiedDate().getTime() == touched);

			write(recent, "a recent file with another text", from + 40_000l);
			periodElapses(subscription);
			await("the recent file is modified", () -> received.size() == 3);
			assertChange(2, ChangedEventType.MODIFIED, "recent.txt");
			assertNotNull(stored(subscription).getLastJobId());

			// polled at another period: what it met is not told again
			final String jobBefore = stored(subscription).getLastJobId();
			assertTrue(changes.changePollingPeriod(subscription, 30l));
			assertEquals(30l, stored(subscription).getPollingPeriod());
			assertFalse(changes.changePollingPeriod("changes-" + UUID.randomUUID(), 30l), "no such subscription");
			periodElapses(subscription);
			await("another check started", () -> !jobBefore.equals(stored(subscription).getLastJobId()));
			assertTrue(stored(subscription).getNextPollAt().getTime() > System.currentTimeMillis() + 25 * 60_000l);
			// its end is told also when nothing changed
			final String quietJob = stored(subscription).getLastJobId();
			await("the end of a check with no change", () -> {
				daemon.checkJobsStatus();
				return told.contains("end of " + quietJob);
			});
			assertEquals(3, received.size(), "nothing changed");
			assertFalse(told.contains("change of " + quietJob));
		} finally {
			changes.unsunscribeDataSourceDocumentsModificationsPolling(subscription);
		}
		assertNull(stored(subscription));
		assertTrue(documentReferenceRepository.findAll().stream()
				.noneMatch(x -> "old.txt".equals(x.getName()) || "recent.txt".equals(x.getName())),
				"a check saves no document");
		await("the check jobs end", () -> {
			final List<GJobStatus> jobs = jobsOf(subscription);
			return !jobs.isEmpty() && jobs.stream().allMatch(x -> {
				try {
					return workflowStatsService.getJobSummary(x.getCode()).getWorkflowStatus().isFinished();
				} catch (Exception e) {
					return false;
				}
			});
		});
		for (GJobStatus job : jobsOf(subscription)) {
			assertFalse(workflowStatsService.getJobSummary(job.getCode()).getWorkflowStatus().isHasErrors());
		}
		await("its snapshots are deleted", () -> snapshotOf(subscription, "old.txt") == null
				&& snapshotOf(subscription, "recent.txt") == null);
		cleanPersistent(endpoint);
	}

	@Test
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void theSnapshotsGoWithTheirDataSource() throws Exception {
		GFilesystemProjectEndpoint endpoint = createAndPersist("polled then deleted", GFilesystemProjectEndpoint.class);
		final GFilesystemContentManagementSystem system = filesystemHandler.getSystem(endpoint);
		final Path folder = Files
				.createDirectories(Path.of(localFolderDiscoveryService.getLocalPersistentFolder(system, endpoint)));
		write(folder.resolve("polled.txt"), "a file", System.currentTimeMillis());
		endpoint.setPath(List.of(VFilesystemReference.from(folder)));
		endpoint = persistentObjectManager.update(endpoint);
		final GObjectRef<GProjectEndpoint> dataSource = (GObjectRef) GObjectRef.of(endpoint);
		final String once = "once-" + UUID.randomUUID();
		final String polling = "polling-" + UUID.randomUUID();
		subscribe(dataSource, null, once);
		await("a snapshot of the first", () -> snapshotOf(once, "polled.txt") != null);
		subscribe(dataSource, null, polling);
		await("a snapshot of the second", () -> snapshotOf(polling, "polled.txt") != null);

		fileSystemsController.deleteFilesystemEndpoint(endpoint);

		await("the snapshots of the data source are deleted", () -> snapshotOf(once, "polled.txt") == null
				&& snapshotOf(polling, "polled.txt") == null);
		// the poll of a data source deleted ends its subscription
		periodElapses(polling);
		await("the subscription polling a data source deleted ends", () -> stored(polling) == null);
		assertNotNull(stored(once), "its poll is not due yet");
		assertNull(snapshotOf(polling, "polled.txt"));
		changes.unsunscribeDataSourceDocumentsModificationsPolling(once);
	}

	/**
	 * Awaits the end of a check; the jobs are looked at now, not at their period, as a
	 * check whose last documents are unchanged is found ended then.
	 */
	private void awaitEnd(int count) throws InterruptedException {
		await("the end of the check " + count, () -> {
			daemon.checkJobsStatus();
			return ends.size() >= count;
		});
		assertEquals(count, ends.size());
	}

	private void assertChange(int index, ChangedEventType type, String name) {
		assertEquals(type, received.get(index).getEventType());
		assertEquals(name, received.get(index).getContent().getName());
	}

	private List<GJobStatus> jobsOf(String subscription) {
		try {
			return persistentObjectManager.findAll(GJobStatus.class).stream()
					.filter(x -> subscription.equals(x.getCorrelationId())).toList();
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private GDocumentWorkflowReferenceSnapshot snapshotOf(String subscription, String name) {
		return snapshots.findAll().stream().filter(x -> subscription.equals(x.getId().getCorrelationId())
				&& x.getId().getDocumentCode().endsWith(name)).findFirst().orElse(null);
	}

	private static Path write(Path file, String text, long modified) throws Exception {
		Files.writeString(file, text);
		return Files.setLastModifiedTime(file, FileTime.fromMillis(modified));
	}

	private static void await(String what, BooleanSupplier condition) throws InterruptedException {
		final long deadline = System.currentTimeMillis() + 120_000l;
		while (!condition.getAsBoolean()) {
			assertTrue(System.currentTimeMillis() < deadline, "timed out waiting: " + what);
			Thread.sleep(500);
		}
	}
}
