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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.documents.cache.config.GeboDocumentsCacheConfig;
import ai.gebo.architecture.documents.cache.service.DocumentCacheAccessException;
import ai.gebo.architecture.documents.cache.service.IDocumentsCacheService;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangedContentEventPayload.ChangedEventType;
import ai.gebo.core.messages.GChangesSubscriptionRemovedPayload;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.core.messages.GDeletedKnowledgeBasePayload;
import ai.gebo.core.messages.GDeletedProjectEndpointPayload;
import ai.gebo.core.messages.GDeletedProjectPayload;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot.DocumentWorkflowStepReference;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.DocumentWorkflowReferenceSnapshotRepository;
import ai.gebo.model.base.GObjectRef;

/**
 * Pins what a changes check notifies of a document, and what it keeps in the
 * snapshot, by what the snapshot held and the date the subscription asks for.
 */
class DocumentsChangesCheckTest {
	private static final long GUARD = 1_000_000l;
	private static final String STEP = "check_documents_changes_triggering";

	private final Map<DocumentWorkflowStepReference, GDocumentWorkflowReferenceSnapshot> stored = new HashMap<>();
	private final List<GChangedContentEventPayload> events = new ArrayList<>();
	private final List<GContentsProcessingStatusUpdatePayload> statuses = new ArrayList<>();
	private IDocumentsCacheService cache;
	private DocumentWorkflowReferenceSnapshotRepository snapshots;
	private DocumentsChangesCheckBatchReceiver checker;
	/** The document the checked one is a child of. */
	private String parentDocumentCode;

	@BeforeEach
	void aChecker() throws Exception {
		cache = mock(IDocumentsCacheService.class);
		when(cache.cacheDocument(any(), any())).thenReturn("HASH-1");
		snapshots = mock(DocumentWorkflowReferenceSnapshotRepository.class);
		when(snapshots.findById(any())).thenAnswer(call -> Optional.ofNullable(stored.get(call.getArgument(0))));
		when(snapshots.save(any())).thenAnswer(call -> {
			GDocumentWorkflowReferenceSnapshot snapshot = call.getArgument(0);
			stored.put(snapshot.getId(), snapshot);
			return snapshot;
		});
		IGMessageBroker broker = new RecordingBroker().broker;
		checker = new DocumentsChangesCheckBatchReceiver(cache, snapshots,
				new DocumentsChangesCheckReceiverFactoryComponent(new GeboDocumentsCacheConfig(),
						mock(IGRuntimeBinder.class)),
				broker);
	}

	private class RecordingBroker {
		final IGMessageBroker broker = mock(IGMessageBroker.class);

		RecordingBroker() {
			org.mockito.Mockito.doAnswer(call -> {
				GMessageEnvelope<?> message = call.getArgument(0);
				if (message.getPayload() instanceof GChangedContentEventPayload event) {
					assertEquals(GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_MODULE,
							message.getTargetModule());
					events.add(event);
				} else if (message.getPayload() instanceof GContentsProcessingStatusUpdatePayload status) {
					statuses.add(status);
				}
				return null;
			}).when(broker).accept(any());
		}
	}

	private void check(String correlationId, Long modified, Long size) {
		events.clear();
		statuses.clear();
		GDocumentReference document = new GDocumentReference();
		document.setCode("doc");
		document.setModificationDate(modified != null ? new Date(modified) : null);
		document.setFileSize(size);
		document.setParentDocumentCode(parentDocumentCode);
		GDocumentReferencePayload payload = new GDocumentReferencePayload();
		payload.setDocumentReference(document);
		payload.setJobId("job");
		payload.setCorrelationId(correlationId);
		payload.setMinimumModificationTimestamp(new Date(GUARD));
		GMessageEnvelope<GDocumentReferencePayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(payload);
		envelope.setWorkflowType(GWorkflowType.STANDARD);
		envelope.setWorkflowId(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name());
		envelope.setWorkflowStepId(STEP);
		checker.acceptSingleMessage(envelope);
		// whatever happened, the document counts once: the job can end
		assertEquals(1, statuses.size());
		assertEquals(1, statuses.get(0).getBatchDocumentsProcessed() + statuses.get(0).getBatchDiscardedInput()
				+ statuses.get(0).getBatchDocumentsProcessingErrors());
	}

	private GDocumentWorkflowReferenceSnapshot snapshot() {
		assertEquals(1, stored.size());
		return stored.values().iterator().next();
	}

	private void assertNotified(ChangedEventType type) {
		assertEquals(1, events.size());
		assertEquals(type, events.get(0).getEventData().getEventType());
		assertEquals("sub", events.get(0).getCorrelationId());
		assertEquals("job", events.get(0).getJobId());
		assertEquals(1, statuses.get(0).getBatchDocumentsProcessed());
	}

	private void assertSilent() {
		assertTrue(events.isEmpty());
		assertEquals(1, statuses.get(0).getBatchDiscardedInput());
	}

	@Test
	void anUnknownOldDocumentLeavesItsDateAndSizeUnread() throws Exception {
		check("sub", GUARD - 1, 10l);
		assertSilent();
		assertEquals(GUARD - 1, snapshot().getModifiedDate().getTime());
		assertEquals(10l, snapshot().getFileSize());
		assertNull(snapshot().getHash());
		verify(cache, never()).cacheDocument(any(), any());
	}

	@Test
	void aDocumentWithNoDateIsNotToldRecent() throws Exception {
		check("sub", null, 10l);
		assertSilent();
		check("sub", null, 10l);
		assertSilent();
		verify(cache, never()).cacheDocument(any(), any());
	}

	@Test
	void anUnknownRecentDocumentIsNew() {
		check("sub", GUARD, 10l);
		assertNotified(ChangedEventType.NEW_ELEMENT);
		assertEquals("HASH-1", snapshot().getHash());
		check("sub", GUARD, 10l);
		assertSilent();
	}

	@Test
	void aChangeTellsTheDocumentTheChangedOneIsAChildOf() throws Exception {
		check("sub", GUARD, 10l);
		assertNull(events.get(0).getEventData().getParentDocumentCode());
		parentDocumentCode = "ticket-1";
		when(cache.cacheDocument(any(), any())).thenReturn("HASH-2");
		check("sub", GUARD + 1, 20l);
		assertEquals("ticket-1", events.get(0).getEventData().getParentDocumentCode());
	}

	@Test
	void aBaselineDocumentTouchedIsModified() {
		check("sub", GUARD - 1, 10l);
		check("sub", GUARD + 1, 10l);
		assertNotified(ChangedEventType.MODIFIED);
		assertEquals("HASH-1", snapshot().getHash());
	}

	@Test
	void aNewDateOnTheSameContentOnlyUpdatesTheSnapshot() {
		check("sub", GUARD, 10l);
		check("sub", GUARD + 5, 10l);
		assertSilent();
		assertEquals(GUARD + 5, snapshot().getModifiedDate().getTime());
		assertEquals("HASH-1", snapshot().getHash());
	}

	@Test
	void anotherContentIsModified() throws Exception {
		check("sub", GUARD, 10l);
		when(cache.cacheDocument(any(), any())).thenReturn("HASH-2");
		check("sub", GUARD + 5, 10l);
		assertNotified(ChangedEventType.MODIFIED);
		assertEquals("HASH-2", snapshot().getHash());
	}

	@Test
	void aChangeBeforeTheDateClearsTheHash() {
		check("sub", GUARD, 10l);
		check("sub", GUARD - 5, 20l);
		assertSilent();
		assertNull(snapshot().getHash());
		assertEquals(20l, snapshot().getFileSize());
	}

	@Test
	void aDocumentThatCannotBeReadIsMetAgain() throws Exception {
		when(cache.cacheDocument(any(), any())).thenThrow(new DocumentCacheAccessException("unreachable"));
		check("sub", GUARD, 10l);
		assertEquals(1, statuses.get(0).getBatchDocumentsProcessingErrors());
		assertTrue(events.isEmpty());
		assertTrue(stored.isEmpty());
		org.mockito.Mockito.doReturn("HASH-1").when(cache).cacheDocument(any(), any());
		check("sub", GUARD, 10l);
		assertNotified(ChangedEventType.NEW_ELEMENT);
	}

	@Test
	void eachSubscriptionHasItsSnapshot() {
		check("other", GUARD, 10l);
		check("sub", GUARD, 10l);
		assertNotified(ChangedEventType.NEW_ELEMENT);
		assertEquals(2, stored.size());
	}

	private void tell(ai.gebo.application.messaging.model.GBaseMessagePayload payload) {
		GMessageEnvelope<ai.gebo.application.messaging.model.GBaseMessagePayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(payload);
		checker.acceptSingleMessage(envelope);
	}

	@Test
	void aRemovedSubscriptionLosesItsSnapshotsAndItsRunningJobLeavesNone() {
		tell(new GChangesSubscriptionRemovedPayload("sub", "job"));
		verify(snapshots).deleteByIdWorkflowTypeAndIdWorkflowIdAndIdCorrelationId(GWorkflowType.STANDARD.name(),
				GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name(), "sub");
		// still discovered by its last job: counted, so the job ends, and not kept
		check("sub", GUARD, 10l);
		assertSilent();
		assertTrue(stored.isEmpty());
	}

	@Test
	void theSnapshotsGoWithTheirDataSourceProjectOrKnowledgeBase() {
		GObjectRef<GProjectEndpoint> reference = new GObjectRef<>();
		reference.setClassName("DataSource");
		reference.setCode("ds");
		GCentralizedProjectEndpoint dataSource = new GCentralizedProjectEndpoint();
		dataSource.setRemoteProjectReference(reference);
		tell(new GDeletedProjectEndpointPayload(dataSource));
		verify(snapshots).deleteByDataSource("DataSource", "ds");

		GProject project = new GProject();
		project.setCode("project");
		GDeletedProjectPayload deletedProject = new GDeletedProjectPayload();
		deletedProject.setProject(project);
		tell(deletedProject);
		verify(snapshots).deleteByParentProjectCode("project");

		GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode("kb");
		GDeletedKnowledgeBasePayload deletedKnowledgeBase = new GDeletedKnowledgeBasePayload();
		deletedKnowledgeBase.setKnowledgeBase(knowledgeBase);
		tell(deletedKnowledgeBase);
		verify(snapshots).deleteByRootKnowledgebaseCode("kb");
		assertTrue(statuses.isEmpty(), "a deletion is no document of a job");
	}
}
