package ai.gebo.content_changes_notification.services;

import java.util.Date;
import java.util.function.Consumer;

import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IGMessageReceiver;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;

public interface IGChangesNotificationWorkflowService extends IGMessageEmitter, IGMessageReceiver {
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String subscriptionId, Consumer<GChangedContentElement> consumer, long pollingPeriod) throws UnknownHandlerComponentException;

	public void unsunscribeDataSourceDocumentsModificationsPolling(String subscriptionId);
}
