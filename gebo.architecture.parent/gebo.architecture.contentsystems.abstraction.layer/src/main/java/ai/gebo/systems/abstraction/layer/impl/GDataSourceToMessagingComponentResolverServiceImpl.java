package ai.gebo.systems.abstraction.layer.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.environment.conditional.ConditionalOnMonolithic;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.jobs.services.impl.AbstractJobLaunchManager;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandlerRepositoryPattern;
import lombok.AllArgsConstructor;

/**
 * Resolves, in the monolith, the messaging component that starts the jobs of a
 * data source: the job launcher ({@link AbstractJobLaunchManager}), which creates
 * the job of the workflow named on the envelope it receives. Every handler runs
 * in this process, so the data source is read and its handler looked up to make
 * sure the job can be started; the job launcher is the one of this process.
 */
@Service
@ConditionalOnMonolithic
@AllArgsConstructor
public class GDataSourceToMessagingComponentResolverServiceImpl
		implements IGDataSourceToMessagingComponentResolverService {
	private static final Logger LOGGER = LoggerFactory
			.getLogger(GDataSourceToMessagingComponentResolverServiceImpl.class);
	private final IGContentManagementSystemHandlerRepositoryPattern contentManagementSystemHandlerRepositoryPattern;
	private final IGPersistentObjectManager persistentObjectManager;
	private final AbstractJobLaunchManager jobLaunchManager;

	@Override
	public MessagingComponent retrieveOwnerComponent(GObjectRef<GProjectEndpoint> reference)
			throws UnknownHandlerComponentException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin retrieveOwnerComponent(" + reference + ")");
		}
		if (reference == null) {
			throw new UnknownHandlerComponentException("No data source given");
		}
		final GProjectEndpoint endpoint;
		try {
			endpoint = persistentObjectManager.findByReference(reference, GProjectEndpoint.class);
		} catch (GeboPersistenceException | RuntimeException e) {
			throw new UnknownHandlerComponentException("Data source " + reference + " cannot be read", e);
		}
		if (endpoint == null) {
			throw new UnknownHandlerComponentException("Data source " + reference + " not found");
		}
		final IGContentManagementSystemHandler handler = contentManagementSystemHandlerRepositoryPattern
				.findByHandledEndpoint(endpoint);
		if (handler == null) {
			throw new UnknownHandlerComponentException("No content handler for the data source " + reference);
		}
		final MessagingComponent component = new MessagingComponent(jobLaunchManager.getMessagingModuleId(),
				jobLaunchManager.getMessagingSystemId());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End retrieveOwnerComponent(" + reference + ") => handler " + handler.getMessagingModuleId()
					+ ", jobs started by " + component.getMessagingModuleId() + "."
					+ component.getMessagingComponentId());
		}
		return component;
	}

}
