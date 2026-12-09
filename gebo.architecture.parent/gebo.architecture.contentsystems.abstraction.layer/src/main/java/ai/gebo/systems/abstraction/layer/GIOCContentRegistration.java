package ai.gebo.systems.abstraction.layer;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.application.messaging.GStoreDisposers;
import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload.ObjectType;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.IWorkflowRouter;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.application.messaging.workflow.model.WorkflowMessageContext;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumerFactory;
import ai.gebo.core.messages.GContentRegistrationEndPayload;
import ai.gebo.core.messages.GContentRegistrationPayload;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.VirtualFolderRepository;

/**
 * The REGISTRATION step of the ingestion, played by the dispatcher of the
 * handler whose discovery found the contents: it saves their records, sends on
 * to the tokenization what the discovery chose to ingest, and when the discovery
 * ends deletes what the reading tells deleted (what the source reported deleted,
 * and what a whole reading with no error did not meet).
 * <p>
 * The discovery runs in the dispatcher it routes to, and the broker delivers to
 * a local receiver on the sender's thread: every content of a session is saved
 * before its end is handled, as when the discovery saved them itself.
 */
class GIOCContentRegistration {
	private static final Logger LOGGER = LoggerFactory.getLogger(GIOCContentRegistration.class);
	private final IGMessageEmitter dispatcher;
	private final IGContentConsumerFactory consumerFactory;
	private final IGMessageBroker broker;
	private final IWorkflowRouter workflowRouter;
	private final IGContentDispatchingEvaluator evaluator;
	private final DocumentReferenceRepository documentReferenceRepository;
	private final VirtualFolderRepository virtualFolderRepository;
	/** The consumer saving the records of each job being registered, by job. */
	private final Map<String, IGContentConsumer> sessions = new ConcurrentHashMap<String, IGContentConsumer>();

	GIOCContentRegistration(IGMessageEmitter dispatcher, IGContentConsumerFactory consumerFactory,
			IGMessageBroker broker, IWorkflowRouter workflowRouter, IGContentDispatchingEvaluator evaluator,
			DocumentReferenceRepository documentReferenceRepository, VirtualFolderRepository virtualFolderRepository) {
		this.dispatcher = dispatcher;
		this.consumerFactory = consumerFactory;
		this.broker = broker;
		this.workflowRouter = workflowRouter;
		this.evaluator = evaluator;
		this.documentReferenceRepository = documentReferenceRepository;
		this.virtualFolderRepository = virtualFolderRepository;
	}

	/** The consumer saving the records of a job, made at its first content. */
	private IGContentConsumer consumerOf(String jobId, GCentralizedProjectEndpoint endpoint) {
		return sessions.computeIfAbsent(jobId, id -> {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Job " + id + ": registration of the contents of " + endpoint.getRemoteProjectReference()
						+ " begins");
			}
			return consumerFactory.create(endpoint);
		});
	}

	private static WorkflowContext contextOf(String knowledgeBaseCode, String projectCode,
			GCentralizedProjectEndpoint endpoint) {
		return new WorkflowContext(knowledgeBaseCode, projectCode, endpoint.getRemoteProjectReference());
	}

	/**
	 * Saves the record of a content the discovery found and sends on to the
	 * tokenization what the discovery chose to ingest of it. The content is sent
	 * on even if its record could not be saved, as when the discovery saved it.
	 *
	 * @param envelope the content, routed from the discovery
	 */
	void register(GMessageEnvelope<GContentRegistrationPayload> envelope) {
		final GContentRegistrationPayload payload = envelope.getPayload();
		final String code = payload.getContent() != null ? payload.getContent().getCode() : null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin register(" + code + ") job " + payload.getJobId() + " to ingest: "
					+ (payload.getIngestionPayload() != null));
		}
		long processed = 0, errors = 0, sent = 0;
		try {
			consumerOf(payload.getJobId(), payload.getEndPoint()).accept(payload.getContent());
			processed = 1;
		} catch (Throwable th) {
			LOGGER.error("Error saving the record of:" + code, th);
			errors = 1;
		}
		if (payload.getIngestionPayload() != null) {
			WorkflowMessageContext messageContext = new WorkflowMessageContext(
					contextOf(payload.getKnowledgeBaseCode(), payload.getProjectCode(), payload.getEndPoint()),
					payload.getIngestionPayload());
			workflowRouter.routeToNextSteps(envelope.getWorkflowType(), envelope.getWorkflowId(),
					envelope.getWorkflowStepId(), messageContext, dispatcher);
			sent = 1;
		}
		sendStatus(envelope, payload.getJobId(), 1, processed, errors, sent, 0, false);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End register(" + code + ") saved: " + (processed == 1) + " sent on: " + (sent == 1));
		}
	}

	/**
	 * Ends the registration of a job: erases the stores of the documents their
	 * source reported deleted, and when the reading met everything the data source
	 * still holds deletes what it did not meet.
	 *
	 * @param envelope the end of the discovery, routed after all its contents
	 */
	void end(GMessageEnvelope<GContentRegistrationEndPayload> envelope) {
		final GContentRegistrationEndPayload payload = envelope.getPayload();
		final String jobId = payload.getJobId();
		final GCentralizedProjectEndpoint endpoint = payload.getEndPoint();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin end(" + jobId + ") deleting not met: " + payload.isDeletingNotMet()
					+ " reported deleted: " + payload.getDeletedBySource().size());
		}
		IGContentConsumer consumer = sessions.remove(jobId);
		if (consumer == null) {
			// a reading that found nothing still deletes what it did not meet
			consumer = consumerFactory.create(endpoint);
		}
		try {
			consumer.endConsuming();
		} catch (Throwable th) {
			LOGGER.error("Error ending the records consumer of job " + jobId, th);
		}
		// the documents deleted in this session: the ones their source reported and the
		// ones the deletions check below finds; counted on the step's last message
		final Set<String> deletedBySource = new LinkedHashSet<String>(payload.getDeletedBySource());
		long batchDeletedDocuments = deletedBySource.size();
		if (!deletedBySource.isEmpty()) {
			try {
				GInternalDeletionMessagePayload reportedDeletedPayload = new GInternalDeletionMessagePayload();
				reportedDeletedPayload.setCodes4deletion(new ArrayList<String>(deletedBySource));
				reportedDeletedPayload.setObjectsType(ObjectType.DOCUMENTREF);
				// as for the documents the deletions check below finds: every store holding
				// their contents erases them, their records stay, deleted
				GStoreDisposers.send(broker, () -> GMessageEnvelope.newMessageFrom(dispatcher, reportedDeletedPayload));
				// met again, they are ingested again: nothing of them is in the stores
				evaluator.forgetIngested(deletedBySource);
			} catch (Throwable th) {
				LOGGER.error("Error erasing the stores of the documents reported deleted", th);
			}
		}
		if (payload.isDeletingNotMet()) {
			final String endpointClass = endpoint.getRemoteProjectReference().getClassName();
			final IGContentConsumer records = consumer;
			// both streams are closed when the check is done: each holds an open cursor
			try (Stream<GDocumentReference> documentsToCheckStream = documentReferenceRepository
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
							endpointClass, endpoint.getCode(), jobId);
					Stream<GVirtualFolder> foltersToCheckStream = virtualFolderRepository
							.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
									endpointClass, endpoint.getCode(), jobId)) {
				Stream<GAbstractVirtualFilesystemObject> documents = documentsToCheckStream.map(x -> x);
				Stream<GAbstractVirtualFilesystemObject> folders = foltersToCheckStream.map(x -> x);
				final Map<String, Boolean> deletedDocsCodes = new HashMap<String, Boolean>();
				// a whole reading with no error met everything the data source still holds:
				// what it did not meet is gone from it (removed, moved, deselected, no longer
				// visible) and is deleted, a folder as a document (a folder has no stores)
				Stream.concat(documents, folders).forEach((x) -> {
					x.setLastesJobId(jobId);
					x.setDateModified(new Date());
					x.setDeleted(true);
					if (x instanceof GDocumentReference doc) {
						deletedDocsCodes.put(doc.getCode(), true);
						documentReferenceRepository.save(doc);
					} else {
						records.accept(x);
					}
				});
				batchDeletedDocuments += deletedDocsCodes.size();
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Job " + jobId + ": " + deletedDocsCodes.size() + " documents not met deleted");
				}
				if (LOGGER.isTraceEnabled()) {
					LOGGER.trace("Job " + jobId + ": documents not met deleted " + deletedDocsCodes.keySet());
				}
				if (!deletedDocsCodes.isEmpty()) {
					GInternalDeletionMessagePayload deletedDocumentPayload = new GInternalDeletionMessagePayload();
					deletedDocumentPayload.setCodes4deletion(new ArrayList<String>(deletedDocsCodes.keySet()));
					deletedDocumentPayload.setObjectsType(ObjectType.DOCUMENTREF);
					// every store holding the documents' contents erases them: the vector
					// store, the knowledge graph and the full-text index where deployed
					GStoreDisposers.send(broker,
							() -> GMessageEnvelope.newMessageFrom(dispatcher, deletedDocumentPayload));
					// met again, they are ingested again: nothing of them is in the stores
					evaluator.forgetIngested(deletedDocsCodes.keySet());
				}
			} catch (Throwable th) {
				LOGGER.error("Error in deletions check", th);
			}
		}
		// the end is no content: it is not counted among the step's input, nor are its
		// failures among the errors (the step is complete when it handled every content
		// the discovery sent it)
		sendStatus(envelope, jobId, 0, 0, 0, 0, batchDeletedDocuments, true);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End end(" + jobId + ") deleted documents: " + batchDeletedDocuments);
		}
	}

	/** Tells the jobs master what the step did with a message. */
	private void sendStatus(GMessageEnvelope<?> envelope, String jobId, long input, long processed, long errors,
			long sent, long deleted, boolean lastMessage) {
		try {
			GContentsProcessingStatusUpdatePayload payload = new GContentsProcessingStatusUpdatePayload();
			payload.setJobId(jobId);
			payload.setWorkflowType(envelope.getWorkflowType() != null ? envelope.getWorkflowType().name() : null);
			payload.setWorkflowId(envelope.getWorkflowId());
			payload.setWorkflowStepId(envelope.getWorkflowStepId());
			payload.setBatchDocumentsInput(input);
			payload.setBatchDocumentsProcessed(processed);
			payload.setBatchDocumentsProcessingErrors(errors);
			payload.setBatchSentToNextStep(sent);
			payload.setBatchDiscardedInput(0);
			payload.setBatchDeletedDocuments(deleted);
			payload.setLastMessage(lastMessage);
			payload.setTimestamp(new Date());
			GMessageEnvelope<GContentsProcessingStatusUpdatePayload> cmessage = GMessageEnvelope
					.newMessageFrom(dispatcher, payload);
			cmessage.setTargetModule(GStandardModulesConstraints.JOBS_MASTER);
			cmessage.setTargetComponent(GStandardModulesConstraints.USER_MESSAGES_CONCENTRATOR_COMPONENT);
			cmessage.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
			broker.accept(cmessage);
		} catch (Throwable th) {
			LOGGER.error("Error sending the registration status of job " + jobId, th);
		}
	}
}
