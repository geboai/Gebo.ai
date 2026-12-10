/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.jobs.services.impl;

/**
 * This class implements the IGeboInversionOfControlIngestionService interface to manage content consumption
 * for different project endpoints through an inversion of control approach.
 * AI generated comments
 */
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.jobs.services.GeboJobServiceException;
import ai.gebo.jobs.services.IGeboInversionOfControlIngestionService;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.systems.abstraction.layer.IGIOCModuleContentsDispatcher;
import ai.gebo.systems.abstraction.layer.IGIOCModuleContentsDispatcher.Consumers;
import ai.gebo.systems.abstraction.layer.IGIOCModuleContentsDispatcherRepositoryPattern;

@Service
public class GeboInversionOfControlIngestionServiceImpl implements IGeboInversionOfControlIngestionService {

	/**
	 * Manager responsible for handling ingestion processes
	 */
	@Autowired
	GeboIngestionManager ingestionManager;

	/**
	 * Repository pattern implementation for IOC module contents dispatchers
	 */
	@Autowired
	IGIOCModuleContentsDispatcherRepositoryPattern iocRepositoryPattern;

	/**
	 * Default constructor
	 */
	public GeboInversionOfControlIngestionServiceImpl() {

	}

	/**
	 * Internal class that extends GConsumers to handle specific content consumption
	 * needs
	 */
	static class InternalGConsumers extends GConsumers {
		/** Ends the session of the consumers on their data source, run once. */
		private Runnable ending = null;

		/**
		 * Method called when consumption process completes: the session ends, and
		 * another one can start on the data source
		 */
		@Override
		public void end() {
			final Runnable once = ending;
			ending = null;
			if (once != null) {
				once.run();
			}
		}

		/**
		 * Factory method to create an InternalGConsumers instance from a Consumers
		 * object
		 * 
		 * @param c The source Consumers object
		 * @return A new InternalGConsumers instance with properties copied from the
		 *         input
		 */
		static InternalGConsumers of(Consumers c, Runnable ending) {
			InternalGConsumers ic = new InternalGConsumers();
			ic.contentConsumer = c.getContentConsumer();
			ic.messagesConsumer = c.getUserMessagesConsumer();
			ic.errorConsumer = c.getErrorConsumer();
			ic.ending = ending;
			return ic;
		}
	}

	/**
	 * Retrieves a consumer for the specified project endpoint
	 * 
	 * @param endpoint The project endpoint for which to get a consumer
	 * @return A GConsumers instance for the specified endpoint
	 * @throws GeboJobServiceException If the required handler is not found or
	 *                                 dispatcher throws an exception
	 */
	@Override
	public <EndpointType extends GProjectEndpoint, SessionParameterType extends AbstractContentConsumingSessionParam> GConsumers getConsumer(
			EndpointType endpoint, SessionParameterType sessionParam) throws GeboJobServiceException {
		IGIOCModuleContentsDispatcher handler = iocRepositoryPattern.findByProjectEndpoint(endpoint);
		if (handler == null)
			throw new GeboJobServiceException("Required IGIOCModuleContentsDispatcher not found");

		Consumers consumers;
		final GJobStatus jobStatus;
		try {
			// a session its caller feeds, as the folder watcher does, is a session on the
			// data source as a publication is: refused while one runs on it, registered
			// until its consumers end
			jobStatus = ingestionManager.internalStartSession(endpoint, GWorkflowType.STANDARD.name(),
					GStandardWorkflow.INGESTION.name(), null, null);
		} catch (GeboPersistenceException e) {
			throw new GeboJobServiceException("Exception in  handler.dispatchContentsConsumers(...)", e);
		}
		final GObjectRef<EndpointType> session = GObjectRef.of(endpoint);
		try {
			consumers = handler.dispatchContentsConsumers(endpoint, sessionParam, jobStatus);
		} catch (GeboContentHandlerSystemException e) {
			ingestionManager.internalEndSession(session);
			throw new GeboJobServiceException("Exception in  handler.dispatchContentsConsumers(...)", e);
		} catch (RuntimeException e) {
			ingestionManager.internalEndSession(session);
			throw e;
		}

		return InternalGConsumers.of(consumers, () -> ingestionManager.internalEndSession(session));
	}

}