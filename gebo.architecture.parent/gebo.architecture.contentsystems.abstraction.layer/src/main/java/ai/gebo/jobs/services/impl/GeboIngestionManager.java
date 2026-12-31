/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.jobs.services.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.config.GeboConfig;
import ai.gebo.jobs.services.GeboJobServiceException;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus.JobType;
import ai.gebo.knlowledgebase.model.jobs.GJobStatusItem;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.knowledgebase.repositories.UserMessageRepository;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.systems.abstraction.layer.IGIOCModuleContentsDispatcher;
import ai.gebo.systems.abstraction.layer.IGIOCModuleContentsDispatcherRepositoryPattern;
import ai.gebo.systems.abstraction.layer.IGKnowledgeBaseHierarchyLookupService;

/**
 * AI generated comments
 * 
 * GeboIngestionManager is responsible for managing the ingestion process of
 * content from various project endpoints. It handles the creation, tracking,
 * and execution of content extraction and vectorization jobs.
 */
@Service
class GeboIngestionManager {
	/** Logger for this class */
	static Logger LOGGER = LoggerFactory.getLogger(GeboIngestionManager.class);

	/** Configuration for Gebo system */
	@Autowired
	GeboConfig geboConfig;

	/** Repository for job status records */
	@Autowired
	JobStatusRepository jobStatusRepository;

	/** Repository for user messages */
	@Autowired
	UserMessageRepository messagesRepository;

	/** Dispatcher for IOC module contents using repository pattern */
	@Autowired
	IGIOCModuleContentsDispatcherRepositoryPattern iocRepositoryPattern;

	/** Manager for persistent objects */
	@Autowired
	IGPersistentObjectManager persistentObjectManager;

	/** Looks up the GProject/GKnowledgeBase hierarchy a project endpoint hangs off of. */
	@Autowired
	IGKnowledgeBaseHierarchyLookupService knowledgeBaseHierarchyLookupService;

	/** The rules of the ACLs; optional: without the security module a data source keeps the one it has. */
	@Autowired(required = false)
	IGAclLifecycle aclLifecycle;

	/** Maximum number of messages to save in a single batch */
	public static final int BATCH_MESSAGES_SAVING = 1000;

	/** Maximum number of document reference IDs to search in a single batch */
	public static final int BATCH_DOCREFS_IDS_SEARCH = 1000;

	/** Map to track job status by endpoint key */
	static Map<String, GJobStatus> statusMap = new HashMap<String, GJobStatus>();

	/**
	 * Creates a new job status for content extraction and vectorization for a
	 * project endpoint
	 * 
	 * @param item The project endpoint for which to create the job
	 * @param correlationId TODO
	 * @return A new GJobStatus instance representing the created job
	 * @throws GeboPersistenceException
	 */
	<EndpointType extends GProjectEndpoint> GJobStatus internalCreateContentsExtractionAndVectorizationStatus(
			EndpointType item, String workflowType, String workflowId, String correlationId,
			Date minimumModificationTimestamp) throws GeboPersistenceException {
		takeProjectAcl(item);
		GJobStatus status = new GJobStatus();
		status.setCode(UUID.randomUUID().toString());
		status.setDescription("Job to complete reading and LLM embedding contents of " + item.getDescription() + " ["
				+ item.getCode() + "]");
		status.setProjectEndpointReference(GObjectRef.of(item));
		status.setProjectCode(item.getParentProjectCode());
		GProject project = knowledgeBaseHierarchyLookupService.findProjectByCode(item.getParentProjectCode());
		status.setKnowledgeBaseCode(project.getRootKnowledgeBaseCode());
		status.setStartDateTime(new Date());
		status.setWorkflowType(workflowType);
		status.setWorkflowId(workflowId);
		status.setError(false);
		status.setFinished(false);
		status.setProcessing(true);
		status.setJobType(JobType.CONTENTS_READING_VECTORIZING);
		status.setCorrelationId(correlationId);
		status.setMinimumModificationTimestamp(minimumModificationTimestamp);
		jobStatusRepository.save(status);
		GUserMessage message = GUserMessage.infoMessage("Start processing data source:" + item.getDescription(),
				"Contained new or updated documents will be inserted in the vector store to be used in retrieve augmented generation functionalities of Gebo.ai");
		message.setJobId(status.getCode());
		messagesRepository.save(message);
		return status;
	}

	/**
	 * A data source that inherits takes the ACL its project has now, before its
	 * contents are read and take it in turn. A change of the project's ACL is copied
	 * to the data sources stored with it; one kept by another service, one declared in
	 * the configuration and one read by the scheduler are not saved again before they
	 * are read, and would hand out the ACL of before.
	 *
	 * @throws GeboPersistenceException when the project cannot be read: the contents
	 *                                  are not read with an ACL that may be too wide
	 */
	private <EndpointType extends GProjectEndpoint> void takeProjectAcl(EndpointType item)
			throws GeboPersistenceException {
		if (aclLifecycle == null) {
			return;
		}
		// the record as it is stored: the caller's may be older, and is not written back
		final GProjectEndpoint stored = persistentObjectManager.findByReference(GObjectRef.of(item),
				GProjectEndpoint.class);
		final List<Integer> before = stored.getAclAliases();
		try {
			aclLifecycle.beforeUpdate(stored, stored);
		} catch (IllegalStateException e) {
			throw new GeboPersistenceException("Cannot know the ACL of the data source " + item.getCode(), e);
		}
		if (!IGAclLifecycle.sameAcl(before, stored.getAclAliases())) {
			persistentObjectManager.update(stored);
			LOGGER.info("Data source " + item.getCode() + ": the ACL of its project " + item.getParentProjectCode()
					+ " changed, it is taken before reading the contents");
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("Data source " + item.getCode() + " ACL before:" + before + " now:"
						+ stored.getAclAliases());
			}
		}
		item.setAclAliases(stored.getAclAliases());
		item.setAclInherited(stored.getAclInherited());
	}

	/**
	 * Starts a session on a data source: creates its job and registers it as running
	 * on the data source, unless a session runs on it already. The check and the
	 * registration are one step, so two sessions never read the same data source
	 * together in this instance: each one ends what the other met as not met. The
	 * session is registered until {@link #internalEndSession} or the end of
	 * {@link #internalReadAndVectorizeContents}.
	 * @param correlationId TODO
	 *
	 * @throws GeboJobServiceException when a session runs on the data source
	 */
	<EndpointType extends GProjectEndpoint> GJobStatus internalStartSession(EndpointType item, String workflowType,
			String workflowId, String correlationId, Date minimumModificationTimestamp)
			throws GeboJobServiceException, GeboPersistenceException {
		final GObjectRef<EndpointType> endpoint = GObjectRef.of(item);
		synchronized (statusMap) {
			if (isJobRunning(endpoint))
				throw new GeboJobServiceException("Already running sync on " + item.getCode());
			final GJobStatus status = internalCreateContentsExtractionAndVectorizationStatus(item, workflowType,
					workflowId, correlationId, minimumModificationTimestamp);
			statusMap.put(key(endpoint), status);
			return status;
		}
	}

	/** Ends the session started on a data source: another one can start. */
	<EndpointType extends GProjectEndpoint> void internalEndSession(GObjectRef<EndpointType> endpoint) {
		synchronized (statusMap) {
			statusMap.remove(key(endpoint));
		}
	}

	/**
	 * Executes the content reading and vectorization process for a given job status
	 * 
	 * @param status The job status to process
	 * @return The updated job status after processing
	 * @throws GeboJobServiceException If an error occurs during processing
	 */
	<SessionParam extends AbstractContentConsumingSessionParam, EndpointType extends GProjectEndpoint> GJobStatus internalReadAndVectorizeContents(
			GJobStatus status, SessionParam sessionParam) throws GeboJobServiceException {
		long ts = System.currentTimeMillis();
		LOGGER.info("Start read & vectorize contents "
				+ (status.getProjectEndpointReference() != null ? status.getProjectEndpointReference().toString()
						: ""));
		try {
			synchronized (statusMap) {
				statusMap.put(key(status.getProjectEndpointReference()), status);
			}
			EndpointType endpoint = (EndpointType) persistentObjectManager
					.findByReference(status.getProjectEndpointReference(), GProjectEndpoint.class);
			IGIOCModuleContentsDispatcher<?, EndpointType, SessionParam> handler = iocRepositoryPattern
					.findByProjectEndpoint(endpoint);
			if (handler == null)
				throw new GeboJobServiceException("Required IGIOCModuleContentsDispatcher not found");
			handler.dispatchContents(endpoint, sessionParam, status);
		} catch (GeboContentHandlerSystemException | GeboPersistenceException e) {
			throw new GeboJobServiceException(
					"exception streaming with endpoint=>" + status.getProjectEndpointReference(), e);
		} finally {
			synchronized (statusMap) {
				statusMap.remove(key(status.getProjectEndpointReference()));
			}

		}
		LOGGER.info(
				"End (in " + (System.currentTimeMillis() - ts) + " milliseconds) read & send to vectorization contents "
						+ (status.getProjectEndpointReference() != null
								? status.getProjectEndpointReference().toString()
								: ""));
		return status;
	}

	/**
	 * Checks if a job is currently running for the specified project endpoint
	 * 
	 * @param endpoint The project endpoint reference to check
	 * @return true if a job is running for the endpoint, false otherwise
	 */
	<EndpointType extends GProjectEndpoint> boolean isJobRunning(GObjectRef<EndpointType> endpoint) {
		if (geboConfig != null && geboConfig.getClustered() != null && geboConfig.getClustered()) {
			// For clustered environments, check the repository for active jobs
			List<GJobStatusItem> stream = jobStatusRepository
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndProcessingTrue(
							endpoint.getClassName(), endpoint.getCode());
			return !stream.isEmpty();
		} else
			// For non-clustered environments, check the in-memory status map
			synchronized (statusMap) {
				return statusMap.containsKey(key(endpoint));
			}
	}

	/**
	 * Generates a unique key for a project endpoint reference
	 * 
	 * @param endpoint The project endpoint reference
	 * @return A string key composed of className and code
	 */
	static private <EndpointType extends GProjectEndpoint> String key(GObjectRef<EndpointType> endpoint) {
		return endpoint.getClassName() + "-" + endpoint.getCode();
	}

	/**
	 * Creates a content extraction and vectorization job for a project endpoint
	 * reference
	 * 
	 * @param endpoint     The project endpoint reference
	 * @param workflowType
	 * @param correlationId TODO
	 * @param workflowI
	 * @return The created job status
	 * @throws GeboPersistenceException If an error occurs while retrieving the
	 *                                  endpoint
	 * @throws ClassNotFoundException
	 */
	<EndpointType extends GProjectEndpoint> GJobStatus internalCreateContentsExtractionAndVectorizationStatus(
			GObjectRef<EndpointType> endpoint, String workflowType, String workflowId, String correlationId)
			throws GeboPersistenceException, ClassNotFoundException {
		Class<EndpointType> type = (Class<EndpointType>) Class.forName(endpoint.getClassName());
		EndpointType ep = persistentObjectManager.findByReference(endpoint, type);
		return internalCreateContentsExtractionAndVectorizationStatus(ep, workflowType, workflowId, correlationId, null);
	}

}