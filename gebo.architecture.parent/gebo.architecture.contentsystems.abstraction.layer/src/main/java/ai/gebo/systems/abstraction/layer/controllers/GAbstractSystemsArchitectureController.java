/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.GStoreDisposers;
import ai.gebo.application.messaging.IMessageEnvelopeFactory;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.multithreading.IGEntityProcessingRunnableFactoryRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.replicator.service.IEntityReplicationService;
import ai.gebo.core.messages.GDeletedProjectEndpointPayload;
import ai.gebo.core.messages.GRescheduleProjectEndpointMessagePayload;
import ai.gebo.jobs.services.IGGeboIngestionJobQueueService;
import ai.gebo.jobs.services.impl.AbstractJobLaunchManager;
import ai.gebo.knlowledgebase.model.contents.ObjectSpaceType;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import io.micrometer.observation.annotation.Observed;

/**
 * AI generated comments Abstract controller for system architectures,
 * responsible for managing operations related to systems and endpoints.
 *
 * @param <SystemType>   The type of the content management system.
 * @param <EndpointType> The type of the project endpoint.
 */
@Observed(name = "gebo.systems.integration")
public class GAbstractSystemsArchitectureController<SystemType extends GContentManagementSystem, EndpointType extends GProjectEndpoint> {
	// Logger for logging messages
	protected Logger LOGGER = LoggerFactory.getLogger(getClass());
	// Manager for handling persistence of objects
	protected final IGPersistentObjectManager persistentObjectManager;
	// Broker for handling messaging
	protected final IGMessageBroker messageBroker;
	// Emitter for handling nested messaging
	protected final ControllerNestedEmitter controllerEmitter;
	// Service for handling security checks
	protected final IGSecurityService securityService;
	// Factory for runnable processing of entities
	protected final IGEntityProcessingRunnableFactoryRepositoryPattern entityProcessingRunnableFactory;
	protected final IGGeboIngestionJobQueueService jobQueueService;
	protected final IEntityReplicationService replicationService;
	// Field-injected rather than threaded through the constructor: this base class
	// already has 8 constructor params and ~10 per-system subclasses that would
	// all need updating; @Autowired works here since every concrete subclass is a
	// Spring-managed @RestController.
	@Autowired
	protected IMessageEnvelopeFactory envelopeFactory;
	// Used as the "from" emitter when requesting a reschedule (see
	// processReschedule): exactly one AbstractJobLaunchManager subclass is
	// active per JVM (@ConditionalOnMonolithic/@ConditionalOnMicroservices), so
	// its own getMessagingModuleId() is always wherever this deployment's
	// publish-job receiver actually lives - unlike controllerEmitter, which
	// stays per-handler-scoped even on the monolith, where the publish-job
	// receiver is registered under the single shared ASYNC_PUBLISHING_JOB_MODULE
	// constant instead. Using it as the emitter makes the resulting envelope's
	// sourceModule the correct address for the central scheduler to target when
	// the run comes due.
	@Autowired
	protected AbstractJobLaunchManager jobLaunchManager;
	// Same field-injection rationale as envelopeFactory/jobLaunchManager above.
	@Autowired
	protected IGSecurityAuditLoggerService securityAuditLoggerService;

	// Takes an already-created SecurityEvent (never calls newSecurityEvent()
	// itself) so newSecurityEvent()'s caller-stack capture points at the real
	// public API method (insertEndpoint/deleteSystem/...), not at this helper.
	private void logIntegrationEvent(SecurityEvent event, String action, GBaseObject resource, String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.INTEGRATION_CONFIGURATION);
		event.setCategory(SecurityAuditTaxonomy.Category.INTEGRATION_CONFIGURATION);
		event.setAction(action);
		event.setResourceId(resource != null ? resource.getCode() : null);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}

	/**
	 * Nested emitter class for handling messaging from the controller.
	 */
	public static abstract class ControllerNestedEmitter implements IGMessageEmitter {
		@Override
		public String getMessagingSystemId() {
			return GStandardModulesConstraints.SYSTEM_SETTINGS_CONTROLLER_COMPONENT;
		}

		@Override
		public SystemComponentType getComponentType() {
			return SystemComponentType.APPLICATION_COMPONENT;
		}

		@Override
		public List<String> getEmittedPayloadTypes() {
			return List.of(GDeletedProjectEndpointPayload.class.getName());
		}
	}

	/**
	 * Constructor to initialize the controller with necessary dependencies.
	 * 
	 * @param persistentObjectManager         Manager for persistent objects.
	 * @param messageBroker                   Broker for messaging.
	 * @param controllerEmitter               Emitter for controller messages.
	 * @param securityService                 Service for security operations.
	 * @param entityProcessingRunnableFactory Factory for processing entities.
	 */
public GAbstractSystemsArchitectureController(IGPersistentObjectManager persistentObjectManager,
			IGMessageBroker messageBroker, ControllerNestedEmitter controllerEmitter, IGSecurityService securityService,
			IGEntityProcessingRunnableFactoryRepositoryPattern entityProcessingRunnableFactory,
			IGGeboIngestionJobQueueService jobQueueService,
			IEntityReplicationService replicationService) {
		this.persistentObjectManager = persistentObjectManager;
		this.messageBroker = messageBroker;
		this.controllerEmitter = controllerEmitter;
		this.securityService = securityService;
		this.entityProcessingRunnableFactory = entityProcessingRunnableFactory;
		this.jobQueueService = jobQueueService;
		this.replicationService = replicationService;
	}
	/**
	 * Whether the given data source belongs to this deployment's configuration
	 * rather than to the admin UI.
	 *
	 * <p>
	 * A declared data source IS a stored record - the seeder writes it into the
	 * module's repository at startup, which is what lets publishing, the scheduler
	 * and the job launcher resolve it - so the two are told apart by the
	 * {@code readonly} marker rather than by asking a DAO. The STORED record is
	 * what decides: the marker on the incoming object came from a client and can be
	 * anything, while the one on the record was written by the seeder.
	 * </p>
	 *
	 * @param endpoint The data source a write is being attempted on.
	 * @return true when the data source belongs to the configuration.
	 */
	protected boolean isDeclaredDataSource(EndpointType endpoint) {
		if (endpoint == null || endpoint.getCode() == null) {
			return false;
		}
		try {
			@SuppressWarnings("unchecked")
			Class<EndpointType> type = (Class<EndpointType>) endpoint.getClass();
			EndpointType stored = persistentObjectManager.findById(type, endpoint.getCode());
			return stored != null && Boolean.TRUE.equals(stored.getReadonly());
		} catch (GeboPersistenceException | RuntimeException e) {
			LOGGER.debug("Cannot tell whether the data source {} is configuration owned", endpoint.getCode(), e);
			return false;
		}
	}

	/**
	 * Refuses a write addressing a data source the configuration owns, for the same
	 * reason a declared system is refused: the next startup would write the
	 * declaration back over it, so the change would not survive a restart.
	 *
	 * @param endpoint The data source a write is being attempted on.
	 * @throws GeboPersistenceException When the data source is declared in the
	 *                                  configuration.
	 */
	private void refuseIfDeclaredDataSource(EndpointType endpoint) throws GeboPersistenceException {
		if (endpoint != null && isDeclaredDataSource(endpoint)) {
			throw new GeboPersistenceException("The data source '" + endpoint.getCode()
					+ "' is declared in this deployment's configuration and cannot be changed from the UI: edit it in application.yml instead");
		}
	}

	/**
	 * Deletes the given endpoint after performing security checks and sends
	 * appropriate messages.
	 * 
	 * @param endpoint The endpoint to be deleted.
	 * @throws GeboPersistenceException If the current user is not an admin or if
	 *                                  deletion fails.
	 */
	protected void deleteEndpoint(EndpointType endpoint) throws GeboPersistenceException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			deleteEndpointInternal(endpoint);
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_ENDPOINT_DELETE, endpoint,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboPersistenceException e) {
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_ENDPOINT_DELETE, endpoint,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Whether the current user may delete the data source: an administrator. A
	 * module whose data sources belong to the persons who made them (the userspace)
	 * lets their owner delete them too.
	 *
	 * @param endpoint the data source to delete
	 * @return true when the current user may delete it
	 */
	protected boolean isCurrentUserAllowedToDelete(EndpointType endpoint) {
		return securityService.isCurrentUserAdmin();
	}

	private void deleteEndpointInternal(EndpointType endpoint) throws GeboPersistenceException {
		refuseIfDeclaredDataSource(endpoint);
		if (!isCurrentUserAllowedToDelete(endpoint))
			throw new GeboPersistenceException("User without ADMIN role cannot delete contents and endpoints");
		String userid = securityService.getCurrentUser().getUsername();

		// Flatten the concrete endpoint into a shareable centralized view BEFORE
		// deletion so the
		// dispatched messages can be deserialized in every module. The originating
		// content management
		// system code is resolved while the concrete endpoint is still available, since
		// it can no
		// longer be reconstructed once the object is removed from persistence.
		GCentralizedProjectEndpoint centralized = GCentralizedProjectEndpoint.of(endpoint);
		String contentManagementSystemCode = resolveContentManagementSystemCode(endpoint);
		replicationService.replicate(centralized, true);

		// persistentObjectManager.delete(endpoint);

		// Create and send messages to indicate deletion
		GMessageEnvelope<GDeletedProjectEndpointPayload> message = envelopeFactory.newMessageFrom(controllerEmitter,
				newDeletedEndpointPayload(centralized, contentManagementSystemCode), userid);
		message.setTargetModule(controllerEmitter.getMessagingModuleId());
		message.setTargetComponent(GStandardModulesConstraints.RESOURCES_DISPOSE_COMPONENT);
		messageBroker.accept(message);

		message = envelopeFactory.newMessageFrom(controllerEmitter,
				newDeletedEndpointPayload(centralized, contentManagementSystemCode), userid);
		message.setTargetModule(GStandardModulesConstraints.CORE_MODULE);
		message.setTargetComponent(GStandardModulesConstraints.MONGO_DISPOSE_DOCUMENTS_COMPONENT);
		messageBroker.accept(message);

		// every store holding the data source's contents erases them: the vector store,
		// the knowledge graph and the full-text index where deployed
		GStoreDisposers.send(messageBroker, () -> envelopeFactory.newMessageFrom(controllerEmitter,
				newDeletedEndpointPayload(centralized, contentManagementSystemCode), userid));
	}

	/**
	 * Builds a deletion payload carrying the shareable centralized endpoint and the
	 * originating content management system code.
	 *
	 * @param centralized                 the centralized endpoint view.
	 * @param contentManagementSystemCode the originating content management system
	 *                                    code (may be null).
	 * @return a new deletion payload.
	 */
	private GDeletedProjectEndpointPayload newDeletedEndpointPayload(GCentralizedProjectEndpoint centralized,
			String contentManagementSystemCode) {
		GDeletedProjectEndpointPayload payload = new GDeletedProjectEndpointPayload(centralized);
		payload.setContentManagementSystemCode(contentManagementSystemCode);
		return payload;
	}

	/**
	 * Resolves the content management system code for the given concrete endpoint.
	 * The base implementation returns {@code null}; concrete controllers whose
	 * endpoints reference a specific content management system (e.g. Git) should
	 * override this so disposal can resolve the system without the concrete
	 * endpoint being available.
	 *
	 * @param endpoint the concrete endpoint being deleted.
	 * @return the content management system code, or {@code null} when not
	 *         applicable.
	 */
	protected String resolveContentManagementSystemCode(EndpointType endpoint) {
		return null;
	}

	/**
	 * Inserts the given endpoint into the persistent storage and reschedules if
	 * necessary.
	 * 
	 * @param endpoint The endpoint to be inserted.
	 * @return The inserted endpoint.
	 * @throws GeboPersistenceException If insertion fails.
	 */
	protected EndpointType insertEndpoint(EndpointType endpoint) throws GeboPersistenceException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			EndpointType outdata = insertEndpointInternal(endpoint);
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_ENDPOINT_INSERT, outdata,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			return outdata;
		} catch (RuntimeException | GeboPersistenceException e) {
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_ENDPOINT_INSERT, endpoint,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	private EndpointType insertEndpointInternal(EndpointType endpoint) throws GeboPersistenceException {
		refuseIfDeclaredDataSource(endpoint);
		if (endpoint.getObjectSpaceType() == null) {
			endpoint.setObjectSpaceType(ObjectSpaceType.COMPANY);
		}
		EndpointType outdata = persistentObjectManager.insert(endpoint);
		GCentralizedProjectEndpoint centralized = GCentralizedProjectEndpoint.of(outdata);
		processReschedule(centralized);
		replicationService.replicate(centralized);
		return outdata;
	}

	/**
	 * Sends a reschedule request for the given endpoint to the central scheduler
	 * (scheduler-module.scheduler-component, hosted by the monolith or by tyr
	 * under microservices), carrying the flattened endpoint so the scheduler
	 * doesn't need to reach back into this service's own persistence.
	 *
	 * @param centralized The flattened view of the endpoint to (re)schedule.
	 */
	private void processReschedule(GCentralizedProjectEndpoint centralized) {
		GRescheduleProjectEndpointMessagePayload payload = new GRescheduleProjectEndpointMessagePayload();
		payload.setCentralizedProjectEndpoint(centralized);
		GMessageEnvelope<GRescheduleProjectEndpointMessagePayload> envelope = envelopeFactory
				.newMessageFrom(jobLaunchManager, payload);
		envelope.setTargetModule(GStandardModulesConstraints.SCHEDULER_MODULE);
		envelope.setTargetComponent(GStandardModulesConstraints.SCHEDULER_COMPONENT);
		messageBroker.accept(envelope);
	}

	/**
	 * Updates the given endpoint in the persistent storage and reschedules if
	 * necessary.
	 * 
	 * @param endpoint The endpoint to be updated.
	 * @return The updated endpoint.
	 * @throws GeboPersistenceException If update fails.
	 */
	protected EndpointType updateEndpoint(EndpointType endpoint) throws GeboPersistenceException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			EndpointType outdata = updateEndpointInternal(endpoint);
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_ENDPOINT_UPDATE, outdata,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			return outdata;
		} catch (RuntimeException | GeboPersistenceException e) {
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_ENDPOINT_UPDATE, endpoint,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	private EndpointType updateEndpointInternal(EndpointType endpoint) throws GeboPersistenceException {
		refuseIfDeclaredDataSource(endpoint);
		if (endpoint.getObjectSpaceType() == null) {
			endpoint.setObjectSpaceType(ObjectSpaceType.COMPANY);
		}
		EndpointType outdata = persistentObjectManager.update(endpoint);
		GCentralizedProjectEndpoint centralized = GCentralizedProjectEndpoint.of(outdata);
		processReschedule(centralized);
		replicationService.replicate(centralized);
		return outdata;
	}

	/**
	 * Whether the given system is declared in this deployment's configuration,
	 * under {@code ai.gebo.<content handler>.systems}, rather than created through
	 * the admin UI. The base implementation answers false; a concrete controller
	 * whose handler can carry declarations overrides it, usually by delegating to
	 * {@code IGContentManagementSystemHandler#isDeclaredInConfiguration(String)}.
	 *
	 * @param system The system a write is being attempted on.
	 * @return true when the system belongs to the configuration.
	 */
	protected boolean isDeclaredInConfiguration(SystemType system) {
		return false;
	}

	/**
	 * Refuses a write addressing a code the configuration declares. Such a record
	 * would be persisted and then never read - the declaration always wins - so the
	 * only honest answer is to say the system is not the UI's to change, and point
	 * at the file that owns it.
	 *
	 * @param system The system a write is being attempted on.
	 * @throws GeboPersistenceException When the system is declared in the
	 *                                  configuration.
	 */
	private void refuseIfDeclaredInConfiguration(SystemType system) throws GeboPersistenceException {
		if (system != null && isDeclaredInConfiguration(system)) {
			throw new GeboPersistenceException("The content management system '" + system.getCode()
					+ "' is declared in this deployment's configuration and cannot be changed from the UI: edit it in application.yml instead");
		}
	}

	/**
	 * Deletes the given system from the persistent storage.
	 * 
	 * @param system The system to be deleted.
	 * @throws GeboPersistenceException If deletion fails.
	 */
	protected void deleteSystem(SystemType system) throws GeboPersistenceException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			refuseIfDeclaredInConfiguration(system);
			persistentObjectManager.delete(system);
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_SYSTEM_DELETE, system,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboPersistenceException e) {
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_SYSTEM_DELETE, system,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Inserts the given system into the persistent storage.
	 * 
	 * @param endpoint The system to be inserted.
	 * @return The inserted system.
	 * @throws GeboPersistenceException If insertion fails.
	 */
	protected SystemType insertSystem(SystemType endpoint) throws GeboPersistenceException {
		return insertSystem(endpoint, false);
	}

	/**
	 * Inserts the given system into the persistent storage, saying in its security
	 * event whether it comes from a fast setup (the system and its secret made in
	 * one step) rather than from the system editor.
	 * 
	 * @param endpoint  The system to be inserted.
	 * @param fastSetup Whether a fast setup inserts it.
	 * @return The inserted system.
	 * @throws GeboPersistenceException If insertion fails.
	 */
	protected SystemType insertSystem(SystemType endpoint, boolean fastSetup) throws GeboPersistenceException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		if (fastSetup) {
			event.getDetails().put("fastSetup", true);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Inserting the system " + endpoint.getDescription() + (fastSetup ? " from a fast setup" : ""));
		}
		try {
			refuseIfDeclaredInConfiguration(endpoint);
			SystemType outdata = persistentObjectManager.insert(endpoint);
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_SYSTEM_INSERT, outdata,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			return outdata;
		} catch (RuntimeException | GeboPersistenceException e) {
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_SYSTEM_INSERT, endpoint,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Updates the given system in the persistent storage.
	 * 
	 * @param endpoint The system to be updated.
	 * @return The updated system.
	 * @throws GeboPersistenceException If update fails.
	 */
	protected SystemType updateSystem(SystemType endpoint) throws GeboPersistenceException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			refuseIfDeclaredInConfiguration(endpoint);
			SystemType outdata = persistentObjectManager.update(endpoint);
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_SYSTEM_UPDATE, outdata,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			return outdata;
		} catch (RuntimeException | GeboPersistenceException e) {
			logIntegrationEvent(event, SecurityAuditTaxonomy.Action.INTEGRATION_SYSTEM_UPDATE, endpoint,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Finds systems by query-by-example (QBE) matching.
	 * 
	 * @param system The system example to match.
	 * @return A list of systems matching the query example.
	 * @throws GeboPersistenceException If querying fails.
	 */
	protected List<SystemType> findSystemByQbe(SystemType system) throws GeboPersistenceException {
		return persistentObjectManager.findByQbe(system);
	}

	/**
	 * Finds endpoints by query-by-example (QBE) matching.
	 * 
	 * @param endpoint The endpoint example to match.
	 * @return A list of endpoints matching the query example.
	 * @throws GeboPersistenceException If querying fails.
	 */
	protected List<EndpointType> findEndpointByQbe(EndpointType endpoint) throws GeboPersistenceException {
		return persistentObjectManager.findByQbe(endpoint);
	}

	protected OperationStatus<GJobStatus> publish(EndpointType endpoint) {
		try {
			if (endpoint.getObjectSpaceType() == null) {
				endpoint.setObjectSpaceType(ObjectSpaceType.COMPANY);
			}
			// A read-only data source is not persisted - the configuration owns it, and a
			// record written here could never be read back, since the DAO answers from the
			// declaration first. Publishing it is still meaningful: it is what registers
			// the source with the central scheduler and queues the first ingestion, the two
			// things a declaration alone cannot do (the scheduler is driven by reschedule
			// requests, which only a write path emits).
			//
			// The marker is checked first, since it is what the client was served and what
			// disabled save in its UI; the stored record is consulted as well, so a caller
			// that clears the marker on the way back still cannot write over a declared
			// source here - this is a persisting path, and it does not pass through
			// updateEndpoint's guard.
			EndpointType outdata = Boolean.TRUE.equals(endpoint.getReadonly()) || isDeclaredDataSource(endpoint)
					? endpoint
					: persistentObjectManager.update(endpoint);
			processReschedule(GCentralizedProjectEndpoint.of(outdata));
			// A publish reads the whole data source: no session parameter, as the job
			// launcher and the scheduler send. A NoContentConsumingSessionParam here broke
			// every handler typed on RemoteVirtualFileSystemContentConsumingSessionParam
			// (uploads, filesystem, the remote virtual filesystems) with a
			// ClassCastException, while those handlers read a null one as "no operation".
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Publishing data source " + outdata.getCode() + " with no session parameter");
			}
			GJobStatus job = jobQueueService.createNewAsyncJob(outdata, null, GWorkflowType.STANDARD.name(),
					GStandardWorkflow.INGESTION.name(), null);
			return OperationStatus.of(job);
		} catch (Throwable exc) {
			LOGGER.error("Error publishing", exc);
			return OperationStatus.of(exc);
		}
	}

}