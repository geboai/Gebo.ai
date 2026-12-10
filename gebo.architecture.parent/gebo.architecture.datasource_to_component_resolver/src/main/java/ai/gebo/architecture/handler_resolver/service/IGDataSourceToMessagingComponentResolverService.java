package ai.gebo.architecture.handler_resolver.service;

import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import lombok.AllArgsConstructor;
import lombok.Data;

public interface IGDataSourceToMessagingComponentResolverService {
	@Data
	@AllArgsConstructor
	public static class MessagingComponent {
		private String messagingModuleId = null;
		private String messagingComponentId = null;
	}

	public MessagingComponent retrieveOwnerComponent(GObjectRef<GProjectEndpoint> reference)
			throws UnknownHandlerComponentException;
}
