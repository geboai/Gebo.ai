/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer;

import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload.ObjectType;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowRouter;
import ai.gebo.application.messaging.workflow.model.WorkflowCoordinates;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumerFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.core.messages.GAbstractContentMessageFragmentPayload.MessageFragmentType;
import ai.gebo.core.messages.GContentEmbeddingHandshakePayload;
import ai.gebo.core.messages.GContentRegistrationEndPayload;
import ai.gebo.core.messages.GContentRegistrationPayload;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.core.messages.GDocumentMessageFragmentPayload;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.core.messages.GRawContentMessageFragmentPayload;
import ai.gebo.core.messages.GUserMessagePayload;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.DocumentWorkflowReferenceSnapshotRepository;
import ai.gebo.knowledgebase.repositories.VirtualFolderRepository;
import ai.gebo.knowledgebase.repositories.uniqueid.VirtualFilesystemUniqueIds;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.systems.abstraction.layer.IGContentDispatchingEvaluator.SendEvaluationPolicy;
import ai.gebo.systems.abstraction.layer.IGDocumentReferenceEnricherMapFactory.EnricherMappers;

/**
 * This class is responsible for dispatching content from a project endpoint to
 * various modules for further processing such as embedding, vectorization, and
 * indexing.
 * 
 * It manages the entire lifecycle of the content dispatching process, ensuring
 * content consumers are properly initialized and used.
 * 
 * @param <SystemIntegrationType> the type of the content management system
 * @param <ProjectEndpointType>   the type of the project endpoint
 * 
 *                                AI generated comments
 */
public class GIOCModuleContentsDispatcher<SystemIntegrationType extends GContentManagementSystem, ProjectEndpointType extends GProjectEndpoint, ContentConsumingSessionParamType extends AbstractContentConsumingSessionParam>
		implements
		IGIOCModuleContentsDispatcher<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> {

	protected final Logger LOGGER = LoggerFactory.getLogger(getClass());
	protected final IGContentManagementSystemHandler<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType> handler;
	protected final IGMessageBroker broker;
	protected final IGContentConsumerFactory consumerFactory;
	protected final IGContentDispatchingEvaluator evaluator;
	protected SendEvaluationPolicy evaluationPolicy = SendEvaluationPolicy.TIMESTAMP_HASH_POLICY;
	protected final IGDocumentReferenceEnricherMapFactory mapperFactory;
	protected final DocumentWorkflowReferenceSnapshotRepository documentsReferenceSnapshotRepository;
	protected final DocumentReferenceRepository documentReferenceRepository;
	protected final VirtualFolderRepository virtualFolderRepository;
	/** Gives the documents found their uniqueId before they are sent on, null when absent. */
	protected VirtualFilesystemUniqueIds uniqueIds = null;

	@Autowired(required = false)
	public void setUniqueIds(VirtualFilesystemUniqueIds uniqueIds) {
		this.uniqueIds = uniqueIds;
	}
	protected final IWorkflowRouter workflowRouter;
	/**
	 * The REGISTRATION step of the ingestions of this handler's data sources: their
	 * discovery routes what it finds to this dispatcher, the sender of its messages.
	 */
	private final GIOCContentRegistration registration;

	/**
	 * Builder for creating a singleton instance of the dispatcher with the
	 * specified dependencies.
	 * 
	 * @param <SystemIntegrationType> the type of the content management system
	 * @param <ProjectEndpointType>   the type of the project endpoint
	 */
	public static class SingletonBuilder<SystemIntegrationType extends GContentManagementSystem, ProjectEndpointType extends GProjectEndpoint, ContentConsumingSessionParamType extends AbstractContentConsumingSessionParam> {
		protected GIOCModuleContentsDispatcher<SystemIntegrationType, ProjectEndpointType,ContentConsumingSessionParamType> dispatcher = null;

		/**
		 * Constructs the builder with the given components required for the dispatcher.
		 */
		public SingletonBuilder(IGContentManagementSystemHandler<SystemIntegrationType, ProjectEndpointType,ContentConsumingSessionParamType> handler,
				IGMessageBroker broker, IGContentConsumerFactory consumerFactory,
				IGContentDispatchingEvaluator evaluator, IGDocumentReferenceEnricherMapFactory mapperFactory,
				DocumentWorkflowReferenceSnapshotRepository documentsReferenceSnapshotRepository,
				DocumentReferenceRepository documentReferenceRepository,
				VirtualFolderRepository virtualFolderRepository, IWorkflowRouter workflowRouter) {
			this.dispatcher = new GIOCModuleContentsDispatcher(handler, broker, consumerFactory, evaluator,
					mapperFactory, documentsReferenceSnapshotRepository, documentReferenceRepository,
					virtualFolderRepository, workflowRouter);
		}

		/**
		 * Returns the dispatcher instance.
		 * 
		 * @return the dispatcher instance
		 */
		protected GIOCModuleContentsDispatcher<SystemIntegrationType, ProjectEndpointType,ContentConsumingSessionParamType> getDispatcher() {
			return dispatcher;
		}
	}

	/**
	 * Constructs an instance of the dispatcher with the specified components.
	 */
	public GIOCModuleContentsDispatcher(
			IGContentManagementSystemHandler<SystemIntegrationType, ProjectEndpointType,ContentConsumingSessionParamType> handler,
			IGMessageBroker broker, IGContentConsumerFactory consumerFactory, IGContentDispatchingEvaluator evaluator,
			IGDocumentReferenceEnricherMapFactory mapperFactory,
			DocumentWorkflowReferenceSnapshotRepository documentsReferenceSnapshotRepository,
			DocumentReferenceRepository documentReferenceRepository, VirtualFolderRepository virtualFolderRepository,
			IWorkflowRouter workflowRouter) {
		this.handler = handler;
		this.broker = broker;
		this.consumerFactory = consumerFactory;
		this.evaluator = evaluator;
		this.mapperFactory = mapperFactory;
		this.documentsReferenceSnapshotRepository = documentsReferenceSnapshotRepository;
		this.workflowRouter = workflowRouter;
		this.documentReferenceRepository = documentReferenceRepository;
		this.virtualFolderRepository = virtualFolderRepository;
		this.registration = new GIOCContentRegistration(this, consumerFactory, broker, workflowRouter, evaluator,
				documentReferenceRepository, virtualFolderRepository);
	}

	/**
	 * Returns a list of payload type names that this dispatcher can emit.
	 */
	@Override
	public List<String> getEmittedPayloadTypes() {
		return List.of(GDocumentMessageFragmentPayload.class.getName(),
				GRawContentMessageFragmentPayload.class.getName(), GUserMessagePayload.class.getName(),
				GContentsProcessingStatusUpdatePayload.class.getName(), GDocumentReferencePayload.class.getName(),
				GInternalDeletionMessagePayload.class.getName(), GContentRegistrationPayload.class.getName(),
				GContentRegistrationEndPayload.class.getName());
	}

	/**
	 * Returns the identifier of the messaging module used by this dispatcher.
	 */
	@Override
	public String getMessagingModuleId() {
		return handler.getMessagingModuleId();
	}

	/**
	 * Returns the identifier of the messaging system used by this dispatcher.
	 */
	@Override
	public String getMessagingSystemId() {
		return GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT;
	}

	/**
	 * Returns the type of system component corresponding to this dispatcher.
	 */
	@Override
	public SystemComponentType getComponentType() {
		return SystemComponentType.APPLICATION_COMPONENT;
	}

	/**
	 * Returns a list of payload type names that this dispatcher can accept.
	 */
	@Override
	public List<String> getAcceptedPayloadTypes() {
		return List.of(GContentEmbeddingHandshakePayload.class.getName(), GContentRegistrationPayload.class.getName(),
				GContentRegistrationEndPayload.class.getName());
	}

	/**
	 * Determines whether this dispatcher is set to accept every payload type or
	 * not.
	 */
	@Override
	public boolean isAcceptEveryPayloadType() {
		return false;
	}

	/**
	 * Processes an incoming message envelope. Checks for a specific payload type
	 * and evaluates it.
	 * 
	 * @param t the message envelope being accepted
	 */
	@Override
	public void accept(GMessageEnvelope t) {
		if (t.getPayload() instanceof GContentEmbeddingHandshakePayload) {
			evaluator.evaluateContentHandshake((GContentEmbeddingHandshakePayload) t.getPayload());
		} else if (t.getPayload() instanceof GContentRegistrationPayload) {
			registration.register(t);
		} else if (t.getPayload() instanceof GContentRegistrationEndPayload) {
			registration.end(t);
		}
	}

	/**
	 * Dispatches the contents for the given endpoint and job status, initializing
	 * required consumers and ensuring the dispatch lifecycle is correctly
	 * completed.
	 * 
	 * @param endpoint  the project endpoint from which to dispatch content
	 * @param jobStatus the job status associated with the dispatch action
	 * @throws GeboContentHandlerSystemException if any content handling system
	 *                                           error occurs
	 */
	@Override
	public void dispatchContents(ProjectEndpointType endpoint, ContentConsumingSessionParamType sessionParam, GJobStatus jobStatus)
			throws GeboContentHandlerSystemException {
		Consumers consumers = dispatchContentsConsumers(endpoint, sessionParam, jobStatus);
		try {
			this.handler.consume(endpoint, sessionParam, consumers.getContentConsumer(),
					consumers.getUserMessagesConsumer(), consumers.getErrorConsumer());
		} catch (Throwable failure) {
			// a reading that failed did not get to the contents it did not meet: they are
			// not gone. The failure, an Error too, is among the errors of the session, so
			// the session does not end by telling them deleted
			consumers.getErrorConsumer().accept(ContentsAccessError.of(failure,
					ContentsAccessError.ContentsAccessedObjectType.FOLDER, endpoint != null ? endpoint.getCode() : null));
			throw failure;
		} finally {
			consumers.getContentConsumer().endConsuming();
			consumers.getUserMessagesConsumer().endConsuming();
		}
	}

	static private final long NBATCH_DOCS_STATSMESSAGE = 50;

	/**
	 * Creates the content consumers required for dispatching, also handling
	 * logging, counters, and messaging for the dispatcher system. Implements
	 * strategies based on configuration for processing the content.
	 * 
	 * @param endpoint  the project endpoint
	 * @param jobStatus the job status
	 * @return the Consumers object containing the document, user message, and error
	 *         consumers
	 * @throws GeboContentHandlerSystemException if any content handling system
	 *                                           error occurs
	 */
	@Override
	public Consumers dispatchContentsConsumers(final ProjectEndpointType endpoint, ContentConsumingSessionParamType sessionParam, final GJobStatus jobStatus)
			throws GeboContentHandlerSystemException {
		final IGContentsAccessErrorConsumer heldErrors = IGContentsAccessErrorConsumer.defaultImplementation();
		final boolean indexingServiceOnline = broker.checkReceivingComponentPresent(
				GStandardModulesConstraints.FULLTEXT_MODULE, GStandardModulesConstraints.FULLTEXT_INDEXING_COMPONENT);
		final IGUserMessagesConsumer userMessagesConsumer = new IGUserMessagesConsumer() {

			@Override
			public void accept(GUserMessage t) {
				t.setJobId(jobStatus.getCode());
				GMessageEnvelope<GUserMessagePayload> message = GMessageEnvelope
						.newMessageFrom(GIOCModuleContentsDispatcher.this, new GUserMessagePayload());
				message.getPayload().setUserMessage(t);
				message.setTargetModule(GStandardModulesConstraints.JOBS_MASTER);
				message.setTargetComponent(GStandardModulesConstraints.USER_MESSAGES_CONCENTRATOR_COMPONENT);
				broker.accept(message);
			}

			@Override
			public void endConsuming() {

			}
		};
		// a content that could not be read is told to whoever follows the job, as an
		// error, besides being held for the end of the session (which counts it among
		// the session's errors and does not tell deleted what was not met)
		final IGContentsAccessErrorConsumer errorConsumer = new IGContentsAccessErrorConsumer() {

			@Override
			public void accept(ContentsAccessError error) {
				heldErrors.accept(error);
				userMessagesConsumer.accept(GUserMessage.errorMessage(
						"Contents not read"
								+ (error.getObjectType() != null
										? " (" + error.getObjectType().name().toLowerCase() + ")"
										: "")
								+ (error.getResourceCode() != null ? ": " + error.getResourceCode() : ""),
						error.getMsg() != null ? error.getMsg() : "No detail given"));
			}

			@Override
			public List<ContentsAccessError> getErrors() {
				return heldErrors.getErrors();
			}
		};

		final EnricherMappers enrichers = mapperFactory.mappers(endpoint);

		final IGContentConsumer documentSenderConsumerWrapper = new GIOCContentConsumer<SystemIntegrationType, ProjectEndpointType,ContentConsumingSessionParamType>(
				enrichers, jobStatus, evaluator, handler, endpoint, workflowRouter, this, userMessagesConsumer,
				errorConsumer, broker, uniqueIds,
				// only a reading of the whole data source tells deleted what it did not meet:
				// not a session fed with what its caller found changed (it tells its own
				// deletions), not one reading the items its operations add, not one of a
				// data source that selects nothing (it meets nothing of what it holds), and
				// not one of a handler whose data sources keep what their source no longer has
				handler.isDeletingNotMetContents()
						&& !(sessionParam instanceof ChangedContentsConsumingSessionParam)
						&& !(sessionParam instanceof RemoteVirtualFileSystemContentConsumingSessionParam incremental
								&& incremental.getOperations() != null && !incremental.getOperations().isEmpty())
						&& !handler.isNothingSelected(endpoint),
				discoveryOf(jobStatus), isRegistering(jobStatus));

		return new Consumers(documentSenderConsumerWrapper, userMessagesConsumer, errorConsumer);
	}

	/**
	 * The coordinates the documents of a job's session are routed from and
	 * reported under: the start step of the job's workflow (an ingestion's
	 * DOCUMENT_DISCOVERY, a changes check's CHECK_DOCUMENTS_CHANGES_DISCOVERY).
	 *
	 * @param jobStatus the job the session reads for
	 * @return the discovery coordinates of the job's workflow
	 * @throws GeboContentHandlerSystemException if the job names a standard
	 *                                           workflow that does not exist
	 */
	protected WorkflowCoordinates discoveryOf(GJobStatus jobStatus) throws GeboContentHandlerSystemException {
		try {
			WorkflowCoordinates discovery = WorkflowCoordinates.discoveryOf(jobStatus.getWorkflowType(),
					jobStatus.getWorkflowId());
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Job " + jobStatus.getCode() + " of workflow " + jobStatus.getWorkflowType() + "/"
						+ jobStatus.getWorkflowId() + " => discovery " + discovery);
			}
			return discovery;
		} catch (IllegalArgumentException | IllegalStateException e) {
			throw new GeboContentHandlerSystemException("Job " + jobStatus.getCode() + " names an unknown workflow "
					+ jobStatus.getWorkflowType() + "/" + jobStatus.getWorkflowId(), e);
		}
	}

	/**
	 * Whether the discovery of a job routes what it finds to the REGISTRATION
	 * step, which saves the records and deletes what the reading tells deleted:
	 * an ingestion does. Any other workflow (a changes check) reads without
	 * changing the records.
	 *
	 * @param jobStatus the job the session reads for
	 * @return true for a job of the workflow with the REGISTRATION step
	 */
	protected boolean isRegistering(GJobStatus jobStatus) {
		final GStandardWorkflowStep step = GStandardWorkflowStep.REGISTRATION;
		final String workflowType = jobStatus.getWorkflowType() != null ? jobStatus.getWorkflowType()
				: GWorkflowType.STANDARD.name();
		final String workflowId = jobStatus.getWorkflowId() != null ? jobStatus.getWorkflowId()
				: GStandardWorkflow.INGESTION.name();
		final boolean registering = GWorkflowType.STANDARD.name().equals(workflowType)
				&& step.getWorkflow().name().equals(workflowId);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Job " + jobStatus.getCode() + " of workflow " + workflowType + "/" + workflowId
					+ (registering ? " registers what it finds" : " reads without changing the records"));
		}
		return registering;
	}

	/**
	 * Determines if the given endpoint is managed by this handler.
	 * 
	 * @param endpoint the project endpoint to check
	 * @return true if the handler manages the endpoint, false otherwise
	 */
	@Override
	public boolean isManagedEndpoint(GProjectEndpoint endpoint) {
		return handler.isManagedEndpoint(endpoint);
	}

}