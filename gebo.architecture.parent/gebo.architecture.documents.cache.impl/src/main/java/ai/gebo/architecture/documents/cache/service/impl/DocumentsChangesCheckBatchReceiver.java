/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.documents.cache.service.impl;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.application.messaging.IGBatchMessagesReceiver;
import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GMessagesBatchPayload;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.documents.cache.service.DocumentCacheAccessException;
import ai.gebo.architecture.documents.cache.service.IDocumentsCacheService;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangedContentEventPayload.ChangedEventType;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.core.messages.GChangesSubscriptionRemovedPayload;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.core.messages.GDeletedKnowledgeBasePayload;
import ai.gebo.core.messages.GDeletedProjectEndpointPayload;
import ai.gebo.core.messages.GDeletedProjectPayload;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot.DocumentWorkflowStepReference;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.DocumentWorkflowReferenceSnapshotRepository;
import ai.gebo.model.base.GObjectRef;
import lombok.RequiredArgsConstructor;

/**
 * Compares each document a changes check discovers with the snapshot its
 * subscription (workflow, step, correlation id) left of it, and notifies what is new
 * or modified from the date the subscription asks for. What is older only leaves its
 * date and size in the snapshot, without being read: a later change is told by them.
 * A document notified is read through the documents cache, so its snapshot carries the
 * hash of its content and who handles the change finds an up to date copy.
 */
@Service
@RequiredArgsConstructor
public class DocumentsChangesCheckBatchReceiver implements IGBatchMessagesReceiver {
	private static final Logger LOGGER = LoggerFactory.getLogger(DocumentsChangesCheckBatchReceiver.class);
	private final IDocumentsCacheService documentsCache;
	private final DocumentWorkflowReferenceSnapshotRepository snapshots;
	private final DocumentsChangesCheckReceiverFactoryComponent emitter;
	private final IGMessageBroker broker;
	/** The check jobs of subscriptions removed: what they still discover is discarded. */
	private final Set<String> jobsOfRemovedSubscriptions = ConcurrentHashMap.newKeySet();

	/** What the date and the size of a document tell, compared with its snapshot. */
	enum Comparison {
		/** As in its snapshot. */
		UNCHANGED,
		/** New or changed, before the date of the subscription: kept in the snapshot only. */
		BASELINE,
		/** Never met, from the date of the subscription on. */
		NEW,
		/** Date or size changed, from the date of the subscription on. */
		CHANGED
	}

	static Comparison compare(GDocumentReference document, GDocumentWorkflowReferenceSnapshot snapshot, Date from) {
		final Date date = document.getModificationDate();
		if (snapshot != null && sameTime(date, snapshot.getModifiedDate())
				&& Objects.equals(document.getFileSize(), snapshot.getFileSize())) {
			return Comparison.UNCHANGED;
		}
		// a document with no date cannot be told to be recent
		final boolean notifiable = from == null || (date != null && date.getTime() >= from.getTime());
		if (!notifiable) {
			return Comparison.BASELINE;
		}
		return snapshot == null ? Comparison.NEW : Comparison.CHANGED;
	}

	private static boolean sameTime(Date date, Date other) {
		return date == null || other == null ? date == other : date.getTime() == other.getTime();
	}

	@Override
	public void acceptMessages(GMessageEnvelope<GMessagesBatchPayload> messages) {
		final List<GMessageEnvelope> envelopes = messages.getPayload();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin acceptMessages(...) with msg cardinality of:" + envelopes.size());
		}
		for (GMessageEnvelope envelope : envelopes) {
			acceptSingleMessage(envelope);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End acceptMessages(...)");
		}
	}

	void acceptSingleMessage(GMessageEnvelope envelope) {
		if (!(envelope.getPayload() instanceof GDocumentReferencePayload payload)) {
			try {
				deleteSnapshots(envelope);
			} catch (RuntimeException e) {
				LOGGER.error("Error deleting the documents snapshots for " + envelope, e);
			}
			return;
		}
		final GContentsProcessingStatusUpdatePayload status = new GContentsProcessingStatusUpdatePayload();
		status.setWorkflowType(envelope.getWorkflowType() != null ? envelope.getWorkflowType().name() : null);
		status.setWorkflowId(envelope.getWorkflowId());
		status.setWorkflowStepId(envelope.getWorkflowStepId());
		status.setJobId(payload.getJobId());
		status.setBatchDocumentsInput(1);
		try {
			if (check(envelope, payload)) {
				status.setBatchDocumentsProcessed(1);
			} else {
				status.setBatchDiscardedInput(1);
			}
		} catch (Throwable e) {
			// its snapshot stays as it was: the next check meets the same change
			LOGGER.error("Error checking the changes of the document "
					+ (payload.getDocumentReference() != null ? payload.getDocumentReference().getCode() : null)
					+ " (correlationId=" + payload.getCorrelationId() + ")", e);
			status.setBatchDocumentsProcessingErrors(1);
		} finally {
			status.setTimestamp(new Date());
			send(status, GStandardModulesConstraints.JOBS_MASTER,
					GStandardModulesConstraints.USER_MESSAGES_CONCENTRATOR_COMPONENT);
		}
	}

	/** Deletes the snapshots of what is removed or deleted. */
	private void deleteSnapshots(GMessageEnvelope envelope) {
		final long deleted;
		final String of;
		if (envelope.getPayload() instanceof GChangesSubscriptionRemovedPayload removed) {
			if (removed.getCorrelationId() == null) {
				LOGGER.warn("Subscription removed with no correlation id, no snapshot deleted: " + envelope);
				return;
			}
			of = "subscription " + removed.getCorrelationId();
			if (removed.getLastJobId() != null) {
				jobsOfRemovedSubscriptions.add(removed.getLastJobId());
			}
			deleted = snapshots.deleteByIdWorkflowTypeAndIdWorkflowIdAndIdCorrelationId(GWorkflowType.STANDARD.name(),
					GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name(), removed.getCorrelationId());
		} else if (envelope.getPayload() instanceof GDeletedProjectEndpointPayload dataSource) {
			final GObjectRef<GProjectEndpoint> reference = dataSource.getEndpoint().getRemoteProjectReference();
			of = "data source " + reference;
			deleted = snapshots.deleteByDataSource(reference.getClassName(), reference.getCode());
		} else if (envelope.getPayload() instanceof GDeletedProjectPayload project) {
			of = "project " + project.getProject().getCode();
			deleted = snapshots.deleteByParentProjectCode(project.getProject().getCode());
		} else if (envelope.getPayload() instanceof GDeletedKnowledgeBasePayload knowledgeBase) {
			of = "knowledge base " + knowledgeBase.getKnowledgeBase().getCode();
			deleted = snapshots.deleteByRootKnowledgebaseCode(knowledgeBase.getKnowledgeBase().getCode());
		} else {
			// documents deleted by an ingestion: their snapshots tell what the
			// subscriptions met, not what is ingested
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No snapshot to delete for " + envelope.getPayloadType());
			}
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug(deleted + " documents snapshot(s) deleted of the " + of);
		}
	}

	/** Checks a document; true when its change was notified. */
	private boolean check(GMessageEnvelope envelope, GDocumentReferencePayload payload)
			throws DocumentCacheAccessException, IOException {
		final GDocumentReference document = payload.getDocumentReference();
		if (payload.getJobId() != null && jobsOfRemovedSubscriptions.contains(payload.getJobId())) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Document " + document.getCode() + " not checked: the subscription "
						+ payload.getCorrelationId() + " is removed");
			}
			return false;
		}
		final DocumentWorkflowStepReference id = new DocumentWorkflowStepReference();
		id.setDocumentCode(document.getCode());
		id.setWorkflowType(envelope.getWorkflowType() != null ? envelope.getWorkflowType().name() : null);
		id.setWorkflowId(envelope.getWorkflowId());
		id.setWorkflowStepId(envelope.getWorkflowStepId());
		id.setCorrelationId(payload.getCorrelationId());
		final GDocumentWorkflowReferenceSnapshot snapshot = snapshots.findById(id).orElse(null);
		final Comparison comparison = compare(document, snapshot, payload.getMinimumModificationTimestamp());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Document " + document.getCode() + " (correlationId=" + payload.getCorrelationId() + ") => "
					+ comparison);
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Document " + document.getCode() + " modificationDate:" + document.getModificationDate()
					+ " fileSize:" + document.getFileSize() + " notified from:"
					+ payload.getMinimumModificationTimestamp() + " snapshot:" + snapshot);
		}
		if (comparison == Comparison.UNCHANGED) {
			return false;
		}
		String hash = null;
		boolean notified = false;
		if (comparison != Comparison.BASELINE) {
			hash = documentsCache.cacheDocument(StreamingPurpose.INGESTING, document);
			if (hash == null) {
				throw new DocumentCacheAccessException(
						"The content of the document " + document.getCode() + " cannot be read");
			}
			// a baseline snapshot has no hash to compare: its first change is a modification
			final boolean sameContent = snapshot != null && hash.equals(snapshot.getHash());
			if (sameContent) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Document " + document.getCode() + " has another date, the same content");
				}
			} else {
				notifyChange(payload, document,
						comparison == Comparison.NEW ? ChangedEventType.NEW_ELEMENT : ChangedEventType.MODIFIED);
				notified = true;
			}
		}
		final GDocumentWorkflowReferenceSnapshot current = snapshot != null ? snapshot
				: new GDocumentWorkflowReferenceSnapshot();
		current.setId(id);
		current.setModifiedDate(document.getModificationDate());
		current.setFileSize(document.getFileSize());
		current.setHash(hash);
		// the data source as its deletion will name it
		current.setProjectEndpointReference(payload.getEndPoint() != null
				? payload.getEndPoint().getRemoteProjectReference()
				: document.getProjectEndpointReference());
		current.setParentProjectCode(document.getParentProjectCode());
		current.setRootKnowledgebaseCode(document.getRootKnowledgebaseCode());
		snapshots.save(current);
		return notified;
	}

	private void notifyChange(GDocumentReferencePayload payload, GDocumentReference document, ChangedEventType type) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Document " + document.getCode() + " notified as " + type + " (correlationId="
					+ payload.getCorrelationId() + ")");
		}
		final GChangedContentEventPayload event = new GChangedContentEventPayload();
		event.setDataSource(
				payload.getEndPoint() != null ? payload.getEndPoint().getRemoteProjectReference() : null);
		event.setCorrelationId(payload.getCorrelationId());
		event.setJobId(payload.getJobId());
		event.setEventData(GChangedContentElement.of(document, type, document.getModificationDate()));
		send(event, GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_MODULE,
				GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_COMPONENT);
	}

	private <PayloadType extends GBaseMessagePayload> void send(PayloadType payload, String module, String component) {
		final GMessageEnvelope<PayloadType> message = GMessageEnvelope.newMessageFrom(emitter, payload);
		message.setTargetModule(module);
		message.setTargetComponent(component);
		message.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
		broker.accept(message);
	}
}
