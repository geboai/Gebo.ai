package ai.gebo.systems.abstraction.layer;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.IWorkflowRouter;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.application.messaging.workflow.model.WorkflowCoordinates;
import ai.gebo.application.messaging.workflow.model.WorkflowMessageContext;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.core.messages.GContentRegistrationEndPayload;
import ai.gebo.core.messages.GContentRegistrationPayload;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.core.messages.GAbstractContentMessageFragmentPayload.MessageFragmentType;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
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
	 * watched folder, a user's space) and did not hand over again live: the
	 * registration erases their stores when the session ends, as those of the
	 * documents its deletions check finds.
	 */
	private final java.util.Set<String> deletedBySource = new java.util.LinkedHashSet<String>();
	private final Map<String, Object> handlerCache = new HashMap<String, Object>();
	private final IGContentsAccessErrorConsumer errorConsumer;
	private final IGUserMessagesConsumer userMessagesConsumer;
	private final IGMessageBroker broker;
	private final VirtualFilesystemUniqueIds uniqueIds;
	/**
	 * Whether what the session finds is routed to the REGISTRATION step, which saves
	 * the records and deletes what the reading tells deleted (an ingestion). When
	 * not (a changes check) the session reads without changing any record.
	 */
	private final boolean registering;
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
	/**
	 * Where the documents of this session stand in their job's workflow: its
	 * discovery step, which they are routed from and reported under.
	 */
	private final WorkflowCoordinates discovery;
	/**
	 * Whether a change of a document's ACL alone makes it ingested again (ACL mode),
	 * decided once for the whole publication.
	 */
	private final boolean aclChangeReingests;

	GIOCContentConsumer(EnricherMappers enrich, GJobStatus jobStatus, IGContentDispatchingEvaluator evaluator,
			IGContentManagementSystemHandler<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> handler,
			ProjectEndpointType endpoint, IWorkflowRouter workflowRouter,
			GIOCModuleContentsDispatcher<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> dispatcher,
			IGUserMessagesConsumer userMessagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			IGMessageBroker broker, VirtualFilesystemUniqueIds uniqueIds, boolean checksWhatWasNotMet,
			WorkflowCoordinates discovery, boolean registering) {
		this.checksWhatWasNotMet = checksWhatWasNotMet;
		this.discovery = discovery;
		this.registering = registering;
		this.enrichers = enrich;
		this.jobStatus = jobStatus;
		this.evaluator = evaluator;
		this.handler = handler;
		this.endpoint = endpoint;
		this.workflowRouter = workflowRouter;
		this.dispatcher = dispatcher;
		this.userMessagesConsumer = userMessagesConsumer;
		this.errorConsumer = errorConsumer;
		this.broker = broker;
		this.uniqueIds = uniqueIds;
		this.workflowContext = new WorkflowContext(jobStatus.getKnowledgeBaseCode(), jobStatus.getProjectCode(),
				jobStatus.getProjectEndpointReference());
		this.aclChangeReingests = evaluator.isAclChangeReingesting();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Job " + jobStatus.getCode() + ": documents routed from " + discovery
					+ (registering ? ", registered" : ", records left unchanged"));
			LOGGER.debug("Job " + jobStatus.getCode() + ": an ACL change "
					+ (aclChangeReingests ? "makes a document ingested again" : "does not make a document ingested again"));
		}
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
		// a document its source reports deleted: its record is registered deleted, and
		// nothing of it goes to the ingestion - there is nothing left to read
		final boolean reportedDeleted = t instanceof GDocumentReference reported && reported.getCode() != null
				&& Boolean.TRUE.equals(reported.getDeleted());
		if (reportedDeleted) {
			deletedBySource.add(t.getCode());
		}
		// what is sent on to the ingestion of the document, null when nothing is
		GDocumentReferencePayload ingestionPayload = null;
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
							payload.setLastIngestedAclAliases(lastIngested.getAclAliases());
						}
						// in ACL mode the chunks must carry the document's current ACL: a change of it
						// alone makes the chunker ingest the document again
						payload.setAclChangeReingests(aclChangeReingests);
						payload.setJobId(jobStatus.getCode());
						payload.setCorrelationId(jobStatus.getCorrelationId());
						payload.setMinimumModificationTimestamp(jobStatus.getMinimumModificationTimestamp());
						enrichers.getContentPayloadMapper().apply(payload);
						if (registering) {
							// sent on by the registration, once the record is saved
							ingestionPayload = payload;
						} else {
							WorkflowMessageContext messageContext = new WorkflowMessageContext(workflowContext,
									payload);
							workflowRouter.routeToNextSteps(discovery.getWorkflowType(), discovery.getWorkflowId(),
									discovery.getWorkflowStepId(), messageContext, dispatcher);
							batchSentToNextStep++;
						}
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
			if (registering && t != null) {
				// every content found is registered: its record saved, and what is to be
				// ingested of it sent on from there
				routeToRegistration(t, ingestionPayload);
				batchSentToNextStep++;
			}
		} catch (Throwable throwable) {
			LOGGER.error("Error routing to the registration the element:" + t.getCode(), throwable);
			batchDocumentsProcessingErrors++;
		} finally {
			try {
				GContentsProcessingStatusUpdatePayload payload = new GContentsProcessingStatusUpdatePayload();
				payload.setJobId(jobStatus.getCode());
				payload.setWorkflowType(discovery.getWorkflowType().name());
				payload.setWorkflowId(discovery.getWorkflowId());
				payload.setWorkflowStepId(discovery.getWorkflowStepId());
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

	/** Routes a content found to the REGISTRATION step, the dispatcher itself. */
	private void routeToRegistration(GBaseVersionableObject content, GDocumentReferencePayload ingestionPayload) {
		GContentRegistrationPayload registration = new GContentRegistrationPayload();
		registration.setJobId(jobStatus.getCode());
		registration.setEndPoint(GCentralizedProjectEndpoint.of(endpoint));
		registration.setKnowledgeBaseCode(jobStatus.getKnowledgeBaseCode());
		registration.setProjectCode(jobStatus.getProjectCode());
		registration.setContent(content);
		registration.setIngestionPayload(ingestionPayload);
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Job " + jobStatus.getCode() + ": registering " + content.getCode() + " to ingest: "
					+ (ingestionPayload != null));
		}
		workflowRouter.routeToNextSteps(discovery.getWorkflowType(), discovery.getWorkflowId(),
				discovery.getWorkflowStepId(), new WorkflowMessageContext(workflowContext, registration), dispatcher);
	}

	@Override
	public void endConsuming() {
		if (registering) {
			// after every content found, so after they are all saved: the registration
			// deletes what the reading tells deleted
			try {
				GContentRegistrationEndPayload end = new GContentRegistrationEndPayload();
				end.setJobId(jobStatus.getCode());
				end.setEndPoint(GCentralizedProjectEndpoint.of(endpoint));
				end.setKnowledgeBaseCode(jobStatus.getKnowledgeBaseCode());
				end.setProjectCode(jobStatus.getProjectCode());
				end.setDeletingNotMet(checksWhatWasNotMet && !errorConsumer.hasErrors());
				end.setDeletedBySource(new ArrayList<String>(deletedBySource));
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Job " + jobStatus.getCode() + ": discovery ended, deleting what was not met: "
							+ end.isDeletingNotMet() + ", reported deleted: " + deletedBySource.size());
				}
				workflowRouter.routeToNextSteps(discovery.getWorkflowType(), discovery.getWorkflowId(),
						discovery.getWorkflowStepId(), new WorkflowMessageContext(workflowContext, end), dispatcher);
			} catch (Throwable th) {
				LOGGER.error("Error routing the end of the discovery of job " + jobStatus.getCode(), th);
			}
		}
		try {
			GContentsProcessingStatusUpdatePayload payload = new GContentsProcessingStatusUpdatePayload();
			payload.setJobId(jobStatus.getCode());
			payload.setWorkflowType(discovery.getWorkflowType().name());
			payload.setWorkflowId(discovery.getWorkflowId());
			payload.setWorkflowStepId(discovery.getWorkflowStepId());
			payload.setBatchDocumentsInput(batchDocumentInput);
			// what could not be read is among the errors of the session, so the job shows
			// them; the earlier stats messages never carry these, they are counted once here
			final List<ContentsAccessError> accessErrors = errorConsumer.getErrors();
			payload.setBatchDocumentsProcessingErrors(
					batchDocumentsProcessingErrors + (accessErrors != null ? accessErrors.size() : 0));
			payload.setBatchDocumentsProcessed(batchDocumentsProcessed);
			payload.setBatchSentToNextStep(batchSentToNextStep);
			payload.setBatchDiscardedInput(batchDiscardedInput);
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
