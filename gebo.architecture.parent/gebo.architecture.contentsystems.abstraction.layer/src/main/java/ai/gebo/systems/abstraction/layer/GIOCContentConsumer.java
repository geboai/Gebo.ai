package ai.gebo.systems.abstraction.layer;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.application.messaging.GStoreAclUpdaters;
import ai.gebo.application.messaging.GStoreDisposers;
import ai.gebo.application.messaging.model.GContentAclChangePayload;
import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload.ObjectType;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowRouter;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.application.messaging.workflow.model.WorkflowMessageContext;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.core.messages.GAbstractContentMessageFragmentPayload.MessageFragmentType;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GDocumentReferenceSnapshot;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.VirtualFolderRepository;
import ai.gebo.knowledgebase.repositories.uniqueid.VirtualFilesystemUniqueIds;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.systems.abstraction.layer.IGContentDispatchingEvaluator.SendEvaluationPolicy;
import ai.gebo.systems.abstraction.layer.IGDocumentReferenceEnricherMapFactory.EnricherMappers;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;

/********************************************************************************************************************
 * Consumer that implements the IOC on the infrastructure via content system
 * handler streaming
 * 
 * @param <SystemIntegrationType>
 * @param <ProjectEndpointType>
 */
class GIOCContentConsumer<SystemIntegrationType extends GContentManagementSystem, ProjectEndpointType extends GProjectEndpoint, ContentConsumingSessionParamType extends AbstractContentConsumingSessionParam>
		implements IGContentConsumer {
	private final IWorkflowRouter workflowRouter;
	private final IGContentManagementSystemHandler<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> handler;
	private final SendEvaluationPolicy evaluationPolicy = SendEvaluationPolicy.TIMESTAMP_HASH_POLICY;
	private final IGContentDispatchingEvaluator evaluator;
	private final ProjectEndpointType endpoint;
	private final EnricherMappers enrichers;
	private final GJobStatus jobStatus;
	private final Map<String, Integer> docsCounters = new HashMap<String, Integer>();
	/**
	 * The codes of the documents their source reported deleted in this session (a
	 * watched folder, a user's space) and did not hand over again live: their stores are
	 * erased when the session ends, as those of the documents its deletions check finds.
	 */
	private final java.util.Set<String> deletedBySource = new java.util.LinkedHashSet<String>();
	private final Map<String, Object> handlerCache = new HashMap<String, Object>();
	private final IGContentsAccessErrorConsumer errorConsumer;
	private final IGUserMessagesConsumer userMessagesConsumer;
	private final IGContentConsumer documentConsumer;
	private final IGMessageBroker broker;
	private final DocumentReferenceRepository documentReferenceRepository;
	private final VirtualFolderRepository virtualFolderRepository;
	private final VirtualFilesystemUniqueIds uniqueIds;
	/**
	 * Whether the session, when it read with no error, ends by deleting every content
	 * of the data source it did not meet. A session reading the whole data source does;
	 * one fed with what its caller found changed ({@link ChangedContentsConsumingSessionParam})
	 * tells its own deletions and does not, nor does one reading only what its
	 * operations add, nor one of a data source that selects nothing.
	 */
	private final boolean checksWhatWasNotMet;
	private long batchDocumentInput = 0l, batchSentToNextStep = 0l, batchDocumentsProcessingErrors = 0l,
			batchDocumentsProcessed = 0l, batchDiscardedInput = 0l;
	private final WorkflowContext workflowContext;

	GIOCContentConsumer(EnricherMappers enrich, GJobStatus jobStatus, IGContentDispatchingEvaluator evaluator,
			IGContentManagementSystemHandler<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> handler,
			ProjectEndpointType endpoint, IWorkflowRouter workflowRouter,
			GIOCModuleContentsDispatcher<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> dispatcher,
			IGUserMessagesConsumer userMessagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			IGContentConsumer documentConsumer, IGMessageBroker broker,
			DocumentReferenceRepository documentReferenceRepository, VirtualFolderRepository virtualFolderRepository,
			VirtualFilesystemUniqueIds uniqueIds, boolean checksWhatWasNotMet) {
		this.checksWhatWasNotMet = checksWhatWasNotMet;
		this.enrichers = enrich;
		this.jobStatus = jobStatus;
		this.evaluator = evaluator;
		this.handler = handler;
		this.endpoint = endpoint;
		this.workflowRouter = workflowRouter;
		this.dispatcher = dispatcher;
		this.userMessagesConsumer = userMessagesConsumer;
		this.errorConsumer = errorConsumer;
		this.documentConsumer = documentConsumer;
		this.broker = broker;
		this.documentReferenceRepository = documentReferenceRepository;
		this.virtualFolderRepository = virtualFolderRepository;
		this.uniqueIds = uniqueIds;
		this.workflowContext = new WorkflowContext(jobStatus.getKnowledgeBaseCode(), jobStatus.getProjectCode(),
				jobStatus.getProjectEndpointReference());
	}

	private final GIOCModuleContentsDispatcher<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> dispatcher;

	protected static final Logger LOGGER = LoggerFactory.getLogger(GIOCContentConsumer.class);

	@Override
	public void accept(GBaseVersionableObject t) {
		enrichers.getContentItemMapper().apply(t);
		if (t != null && t instanceof GAbstractVirtualFilesystemObject) {
			GAbstractVirtualFilesystemObject jobObject = (GAbstractVirtualFilesystemObject) t;
			jobObject.setLastesJobId(jobStatus.getCode());
			// the uniqueId set before the document is sent on to its ingestion, so the
			// contents ingested carry it (the save would set it only afterwards)
			if (uniqueIds != null) {
				try {
					uniqueIds.ensureUniqueId(jobObject);
				} catch (RuntimeException e) {
					LOGGER.warn("Cannot give a uniqueId to:" + jobObject.getCode() + ", it gets one when saved", e);
				}
			}
		}
		// a document its source reports deleted: its record is saved deleted, as below,
		// and nothing of it goes to the ingestion - there is nothing left to read
		final boolean reportedDeleted = t instanceof GDocumentReference reported && reported.getCode() != null
				&& Boolean.TRUE.equals(reported.getDeleted());
		if (reportedDeleted) {
			deletedBySource.add(t.getCode());
		}
		if (t instanceof GDocumentReference && !reportedDeleted) {
			GDocumentReference docref = (GDocumentReference) t;
			// handed over live after being reported deleted in this session: it is there
			deletedBySource.remove(docref.getCode());
			batchDocumentInput++;
			// a document this session already met (the same code): it was sent to the
			// ingestion at its first arrival, this one is input the session discards
			boolean alreadyMet = false;
			if (docref.getCode() != null) {
				if (!docsCounters.containsKey(docref.getCode())) {
					docsCounters.put(docref.getCode(), 1);
				} else {
					Integer count = docsCounters.get(docref.getCode());
					count = count.intValue() + 1;
					docsCounters.put(docref.getCode(), count);
					alreadyMet = true;
					LOGGER.warn("Duplicated code:" + docref.getCode() + " count=" + count
							+ ", not sent to the ingestion again");
				}
			}

			// skipped vectorization contents are not sent to vectorization or indexing
			if (!alreadyMet && (docref.getSkippedVectorizationContent() == null
					|| !docref.getSkippedVectorizationContent())) {
				try {

					boolean forwardIngestionHandling = evaluator.isProcessable(evaluationPolicy, docref, handler,
							handlerCache);
					if (forwardIngestionHandling) {
						batchDocumentsProcessed++;
						final GDocumentReferenceSnapshot snapshot = new GDocumentReferenceSnapshot();
						snapshot.setCode(docref.getCode());
						snapshot.setModifiedDate(docref.getModificationDate());
						snapshot.setTokensCount(0);
						snapshot.setFileSize(docref.getFileSize());
						GDocumentReferencePayload payload = new GDocumentReferencePayload();
						payload.setDocumentReference(docref);
						payload.setEndPoint(GCentralizedProjectEndpoint.of(endpoint));
						payload.setFragmentType(MessageFragmentType.SINGLE_FRAGMENT);
						payload.setRequiresEmbeddingHandshake(true);
						// what the document was when last ingested: the chunker reads it again
						// only if it changed since
						ContentHandshakeData lastIngested = evaluator.lastIngested(docref.getCode());
						if (lastIngested != null) {
							payload.setLastIngestedHash(lastIngested.getHash());
							payload.setLastIngestedModificationDate(lastIngested.getModificationDate());
							payload.setLastIngestedFileSize(lastIngested.getFileSize());
						}
						payload.setJobId(jobStatus.getCode());
						enrichers.getContentPayloadMapper().apply(payload);
						WorkflowMessageContext messageContext = new WorkflowMessageContext(workflowContext, payload);
						workflowRouter.routeToNextSteps(
								this.jobStatus.getWorkflowType() != null
										? GWorkflowType.valueOf(this.jobStatus.getWorkflowType())
										: null,
								this.jobStatus.getWorkflowId(), GStandardWorkflowStep.DOCUMENT_DISCOVERY.name(),
								messageContext, dispatcher);
						batchSentToNextStep++;
						sendFullTextAclChange(docref, lastIngested);
					} else {
						batchDiscardedInput++;
					}

				} catch (Throwable throwable) {
					batchDocumentsProcessingErrors++;
					LOGGER.error("Error handling document:" + t.getCode(), throwable);
					userMessagesConsumer.accept(
							GUserMessage.errorMessage("Content: " + docref.getName() + " handling error", throwable));
				}
			} else {
				batchDiscardedInput++;
			}
		}
		try {
			documentConsumer.accept(t);
			if (t instanceof GDocumentReference) {

			}
		} catch (Throwable throwable) {
			LOGGER.error("Error handling standard consumer for element:" + t.getCode(), throwable);
			batchDocumentsProcessingErrors++;
		} finally {
			try {
				GContentsProcessingStatusUpdatePayload payload = new GContentsProcessingStatusUpdatePayload();
				payload.setJobId(jobStatus.getCode());
				payload.setWorkflowType(jobStatus.getWorkflowType());
				payload.setWorkflowId(jobStatus.getWorkflowId());
				payload.setWorkflowStepId(GStandardWorkflowStep.DOCUMENT_DISCOVERY.name());
				payload.setBatchDocumentsInput(batchDocumentInput);
				payload.setBatchDocumentsProcessingErrors(batchDocumentsProcessingErrors);
				payload.setBatchDocumentsProcessed(batchDocumentsProcessed);
				payload.setBatchSentToNextStep(batchSentToNextStep);
				payload.setBatchDiscardedInput(batchDiscardedInput);
				payload.setLastMessage(false);
				payload.setTimestamp(new Date());
				GMessageEnvelope<GContentsProcessingStatusUpdatePayload> cmessage = GMessageEnvelope
						.newMessageFrom(this.dispatcher, payload);
				cmessage.setTargetModule(GStandardModulesConstraints.JOBS_MASTER);
				cmessage.setTargetComponent(GStandardModulesConstraints.USER_MESSAGES_CONCENTRATOR_COMPONENT);
				cmessage.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
				batchDocumentInput = 0l;
				batchSentToNextStep = 0l;
				batchDocumentsProcessingErrors = 0l;
				batchDocumentsProcessed = 0l;
				batchDiscardedInput = 0l;
				broker.accept(cmessage);
			} catch (Throwable exc) {
			}
		}

	}

	/**
	 * Sends the ACL the source reports for a content to the full-text store, to be set
	 * in place on the content's chunks, when it is not the one the store last confirmed
	 * (decided by the evaluator: ACL mode only). The content goes on through the
	 * ingestion all the same; a failure here costs the ACL change, which the next
	 * crawl sends again, never the content.
	 */
	private void sendFullTextAclChange(GDocumentReference docref, ContentHandshakeData lastIngested) {
		try {
			if (!evaluator.isFullTextAclToUpdate(docref, lastIngested, workflowContext)) {
				return;
			}
			final GContentAclChangePayload change = new GContentAclChangePayload(docref.getCode(),
					docref.getAclAliases() != null ? new ArrayList<Integer>(docref.getAclAliases())
							: new ArrayList<Integer>(),
					jobStatus.getCode());
			final int sent = GStoreAclUpdaters.send(broker,
					() -> GMessageEnvelope.newMessageFrom(this.dispatcher, change));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("ACL change of " + docref.getCode() + " sent to " + sent + " store(s)");
			}
		} catch (Throwable th) {
			LOGGER.error("Error sending the ACL change of " + docref.getCode() + " to the stores", th);
		}
	}

	@Override
	public void endConsuming() {
		documentConsumer.endConsuming();
		// the documents deleted in this session: the ones their source reported and the
		// ones the deletions check below finds; counted on the session's last message
		long batchDeletedDocuments = deletedBySource.size();
		if (!deletedBySource.isEmpty()) {
			try {
				GInternalDeletionMessagePayload reportedDeletedPayload = new GInternalDeletionMessagePayload();
				reportedDeletedPayload.setCodes4deletion(new ArrayList<String>(deletedBySource));
				reportedDeletedPayload.setObjectsType(ObjectType.DOCUMENTREF);
				// as for the documents the deletions check below finds: every store holding
				// their contents erases them, their records stay, deleted
				GStoreDisposers.send(broker,
						() -> GMessageEnvelope.newMessageFrom(this.dispatcher, reportedDeletedPayload));
				// met again, they are ingested again: nothing of them is in the stores
				evaluator.forgetIngested(deletedBySource);
			} catch (Throwable th) {
				LOGGER.error("Error erasing the stores of the documents reported deleted", th);
			}
		}
		if (checksWhatWasNotMet && !errorConsumer.hasErrors()) {
			// both streams are closed when the check is done: each holds an open cursor
			try (Stream<GDocumentReference> documentsToCheckStream = documentReferenceRepository
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
							endpoint.getClass().getName(), endpoint.getCode(), jobStatus.getCode());
					Stream<GVirtualFolder> foltersToCheckStream = virtualFolderRepository
							.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
									endpoint.getClass().getName(), endpoint.getCode(), jobStatus.getCode())) {
				Stream<GAbstractVirtualFilesystemObject> documents = documentsToCheckStream.map(x -> x);
				Stream<GAbstractVirtualFilesystemObject> folders = foltersToCheckStream.map(x -> x);
				final Map<String, Boolean> deletedDocsCodes = new HashMap<String, Boolean>();
				// a whole reading with no error met everything the data source still holds:
				// what it did not meet is gone from it (removed, moved, deselected, no longer
				// visible) and is deleted, a folder as a document (a folder has no stores)
				Stream.concat(documents, folders).forEach((x) -> {

					x.setLastesJobId(jobStatus.getCode());
					x.setDateModified(new Date());
					x.setDeleted(true);
					if (x instanceof GDocumentReference) {
						GDocumentReference doc = (GDocumentReference) x;
						deletedDocsCodes.put(doc.getCode(), true);
						documentReferenceRepository.save(doc);

					} else {
						accept(x);
					}
				});
				batchDeletedDocuments += deletedDocsCodes.size();
				if (!deletedDocsCodes.isEmpty()) {
					GInternalDeletionMessagePayload deletedDocumentPayload = new GInternalDeletionMessagePayload();
					deletedDocumentPayload.setCodes4deletion(new ArrayList<String>(deletedDocsCodes.keySet()));
					deletedDocumentPayload.setObjectsType(ObjectType.DOCUMENTREF);
					// every store holding the documents' contents erases them: the vector
					// store, the knowledge graph and the full-text index where deployed
					GStoreDisposers.send(broker,
							() -> GMessageEnvelope.newMessageFrom(this.dispatcher, deletedDocumentPayload));
					// met again, they are ingested again: nothing of them is in the stores
					evaluator.forgetIngested(deletedDocsCodes.keySet());
				}
			} catch (Throwable th) {
				LOGGER.error("Error in deletions check", th);
			}
		}
		try {
			GContentsProcessingStatusUpdatePayload payload = new GContentsProcessingStatusUpdatePayload();
			payload.setJobId(jobStatus.getCode());
			payload.setWorkflowType(jobStatus.getWorkflowType());
			payload.setWorkflowId(jobStatus.getWorkflowId());
			payload.setWorkflowStepId(GStandardWorkflowStep.DOCUMENT_DISCOVERY.name());
			payload.setBatchDocumentsInput(batchDocumentInput);
			// what could not be read is among the errors of the session, so the job shows
			// them; the earlier stats messages never carry these, they are counted once here
			final List<ContentsAccessError> accessErrors = errorConsumer.getErrors();
			payload.setBatchDocumentsProcessingErrors(
					batchDocumentsProcessingErrors + (accessErrors != null ? accessErrors.size() : 0));
			payload.setBatchDocumentsProcessed(batchDocumentsProcessed);
			payload.setBatchSentToNextStep(batchSentToNextStep);
			payload.setBatchDiscardedInput(batchDiscardedInput);
			payload.setBatchDeletedDocuments(batchDeletedDocuments);
			payload.setLastMessage(true);
			payload.setTimestamp(new Date());
			GMessageEnvelope<GContentsProcessingStatusUpdatePayload> cmessage = GMessageEnvelope
					.newMessageFrom(this.dispatcher, payload);
			cmessage.setTargetModule(GStandardModulesConstraints.JOBS_MASTER);
			cmessage.setTargetComponent(GStandardModulesConstraints.USER_MESSAGES_CONCENTRATOR_COMPONENT);
			cmessage.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
			batchDocumentInput = 0l;
			batchSentToNextStep = 0l;
			batchDocumentsProcessingErrors = 0l;
			batchDocumentsProcessed = 0l;
			batchDiscardedInput = 0l;
			broker.accept(cmessage);
		} catch (Throwable exc) {
		}
		if (LOGGER.isDebugEnabled()) {
			// Debug logging of received document information for the dispatcher
			LOGGER.debug("CONTENT-HANDLER-RECEIVED-DOCUMENTS:" + docsCounters.keySet());
		}

	}

}
