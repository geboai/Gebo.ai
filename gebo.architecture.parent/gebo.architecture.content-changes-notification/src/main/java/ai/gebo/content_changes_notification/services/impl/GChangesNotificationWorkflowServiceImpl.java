package ai.gebo.content_changes_notification.services.impl;

import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService.MessagingComponent;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.content_changes_notification.services.IGChangesNotificationWorkflowService;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload;
import ai.gebo.core.messages.PublishProjectEndpointAckMessagePayload;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class GChangesNotificationWorkflowServiceImpl implements IGChangesNotificationWorkflowService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GChangesNotificationWorkflowServiceImpl.class);
	private static final Map<String, Consumer<GChangedContentElement>> consumers = new Hashtable<>();
	private final IGRuntimeBinder runtimeBinder;
	private final IGDataSourceToMessagingComponentResolverService resolver;

	@Override
	public List<String> getEmittedPayloadTypes() {

		return List.of(GDataSourceChangesPollingRequestPayload.class.getName());
	}

	@Override
	public String getMessagingModuleId() {

		return GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_MODULE;
	}

	@Override
	public String getMessagingSystemId() {

		return GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_COMPONENT;
	}

	@Override
	public SystemComponentType getComponentType() {

		return SystemComponentType.APPLICATION_COMPONENT;
	}

	@Override
	public List<String> getAcceptedPayloadTypes() {

		return List.of(GChangedContentEventPayload.class.getName(),
				PublishProjectEndpointAckMessagePayload.class.getName());
	}

	@Override
	public boolean isAcceptEveryPayloadType() {
		return false;
	}

	@Override
	public void accept(GMessageEnvelope t) {
		if (t.getPayload() instanceof GChangedContentEventPayload contentEvent) {
			if (contentEvent.getCorrelationId() != null && consumers.containsKey(contentEvent.getCorrelationId())) {
				consumers.get(contentEvent.getCorrelationId()).accept(contentEvent.getEventData());
			}
		} else if (t.getPayload() instanceof PublishProjectEndpointAckMessagePayload ack) {
			// the job launcher started the changes check of a poll
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Changes check job " + ack.getJobId() + " started on " + ack.getProjectEndpoint()
						+ " for correlationId=" + ack.getCorrelationId());
			}
		}
	}

	@Override
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String correlationId, Consumer<GChangedContentElement> consumer, long pollingPeriod)
			throws UnknownHandlerComponentException {
		if (consumers.containsKey(correlationId))
			throw new RuntimeException("Already registered events for: " + correlationId);
		MessagingComponent targetComponent = resolver.retrieveOwnerComponent(dataSource);
		consumers.put(correlationId, consumer);
		GDataSourceChangesPollingRequestPayload payload = new GDataSourceChangesPollingRequestPayload();
		payload.setDataSource(dataSource);
		payload.setCorrelationId(correlationId);
		payload.setMinimumModificationTimestamp(minumalDate);
		GMessageEnvelope<GDataSourceChangesPollingRequestPayload> message = GMessageEnvelope.newMessageFrom(this,
				payload);
		message.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
		// the job launcher starts the job of the workflow named here
		message.setWorkflowType(GWorkflowType.STANDARD);
		message.setWorkflowId(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name());
		message.setTargetModule(targetComponent.getMessagingModuleId());
		message.setTargetComponent(targetComponent.getMessagingComponentId());
		IGMessageBroker broker = runtimeBinder.getImplementationOf(IGMessageBroker.class);
		broker.accept(message);

	}

	@Override
	public void unsunscribeDataSourceDocumentsModificationsPolling(String subscriptionId) {
		consumers.remove(subscriptionId);
	}

}
