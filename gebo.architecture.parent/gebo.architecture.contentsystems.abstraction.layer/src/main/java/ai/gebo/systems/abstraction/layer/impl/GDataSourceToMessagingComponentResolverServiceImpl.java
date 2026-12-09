package ai.gebo.systems.abstraction.layer.impl;

import org.springframework.stereotype.Service;

import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandlerRepositoryPattern;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class GDataSourceToMessagingComponentResolverServiceImpl
		implements IGDataSourceToMessagingComponentResolverService {
	private final IGContentManagementSystemHandlerRepositoryPattern contentManagementSystemHandlerRepositoryPattern;
	private final IGPersistentObjectManager persistentObjectManager;

	@Override
	public MessagingComponent retrieveOwnerComponent(GObjectRef<GProjectEndpoint> reference)
			throws UnknownHandlerComponentException {
		try {
			GProjectEndpoint endpoint = persistentObjectManager.findByReference(reference, GProjectEndpoint.class);
			IGContentManagementSystemHandler handler = contentManagementSystemHandlerRepositoryPattern
					.findByHandledEndpoint(endpoint);
			if (handler == null)
				throw new UnknownHandlerComponentException();
			return new MessagingComponent(handler.getMessagingModuleId(), handler.getMessagingSystemId());
		} catch (Throwable th) {
			throw new UnknownHandlerComponentException("Data source not found", th);
		}

	}

}
