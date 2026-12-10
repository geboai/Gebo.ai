package ai.gebo.content_changes_notification.services.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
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
import ai.gebo.core.messages.GChangedContentEventPayload.ChangedEventType;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.core.messages.GChangesSubscriptionRemovedPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload.TriggeredEvent;
import ai.gebo.core.messages.GDataSourceToPollNotFoundPayload;
import ai.gebo.core.messages.PublishProjectEndpointAckMessagePayload;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GChangesNotificationWorkflowServiceImpl implements IGChangesNotificationWorkflowService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GChangesNotificationWorkflowServiceImpl.class);
	/** The subscriptions by id. */
	private final Map<String, Subscription> subscriptions = new ConcurrentHashMap<>();
	/** Sends the polls: it only starts the jobs, which run on their own threads. */
	private final ScheduledExecutorService polls = Executors.newSingleThreadScheduledExecutor(task -> {
		final Thread thread = new Thread(task, "content-changes-polls");
		thread.setDaemon(true);
		return thread;
	});
	private final IGRuntimeBinder runtimeBinder;
	private final IGDataSourceToMessagingComponentResolverService resolver;

	private static final class Subscription {
		final Consumer<GChangedContentElement> consumer;
		final List<TriggeredEvent> triggeringEvents;
		/** The polls following the first, null when there is none. */
		volatile ScheduledFuture<?> polling = null;
		/** The last check job started for it, null when none was acknowledged. */
		volatile String lastJobId = null;

		Subscription(Consumer<GChangedContentElement> consumer, List<TriggeredEvent> triggeringEvents) {
			this.consumer = consumer;
			this.triggeringEvents = triggeringEvents;
		}

		boolean isTriggeredBy(ChangedEventType type) {
			return switch (type) {
			case NEW_ELEMENT -> triggeringEvents.contains(TriggeredEvent.NEW_CONTENT);
			case MODIFIED -> triggeringEvents.contains(TriggeredEvent.MODIFIED_CONTENT);
			case DELETED -> false;
			};
		}
	}

	@PreDestroy
	void stopPolls() {
		polls.shutdownNow();
	}

	@Override
	public List<String> getEmittedPayloadTypes() {

		return List.of(GDataSourceChangesPollingRequestPayload.class.getName(),
				GChangesSubscriptionRemovedPayload.class.getName());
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
				PublishProjectEndpointAckMessagePayload.class.getName(), GDataSourceToPollNotFoundPayload.class.getName());
	}

	@Override
	public boolean isAcceptEveryPayloadType() {
		return false;
	}

	@Override
	public void accept(GMessageEnvelope t) {
		if (t.getPayload() instanceof GChangedContentEventPayload contentEvent) {
			notifyChange(contentEvent);
		} else if (t.getPayload() instanceof PublishProjectEndpointAckMessagePayload ack) {
			// the job launcher started the changes check of a poll
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Changes check job " + ack.getJobId() + " started on " + ack.getProjectEndpoint()
						+ " for correlationId=" + ack.getCorrelationId());
			}
			final Subscription subscription = ack.getCorrelationId() != null
					? subscriptions.get(ack.getCorrelationId())
					: null;
			if (subscription != null) {
				subscription.lastJobId = ack.getJobId();
			}
		} else if (t.getPayload() instanceof GDataSourceToPollNotFoundPayload notFound) {
			LOGGER.warn("The data source " + notFound.getDataSource() + " does not exist: its subscription correlationId="
					+ notFound.getCorrelationId() + " is removed");
			if (notFound.getCorrelationId() != null) {
				unsunscribeDataSourceDocumentsModificationsPolling(notFound.getCorrelationId());
			}
		}
	}

	private void notifyChange(GChangedContentEventPayload event) {
		final GChangedContentElement change = event.getEventData();
		final Subscription subscription = event.getCorrelationId() != null
				? subscriptions.get(event.getCorrelationId())
				: null;
		final boolean notified = subscription != null && change != null && change.getEventType() != null
				&& subscription.isTriggeredBy(change.getEventType());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Change " + (change != null ? change.getEventType() : null) + " on " + event.getDataSource()
					+ " for correlationId=" + event.getCorrelationId() + " => "
					+ (subscription == null ? "no subscription" : (notified ? "notified" : "not subscribed")));
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Change for correlationId=" + event.getCorrelationId() + ": " + change);
		}
		if (!notified) {
			return;
		}
		try {
			subscription.consumer.accept(change);
		} catch (RuntimeException e) {
			LOGGER.error("The consumer of the subscription " + event.getCorrelationId() + " failed on a change of "
					+ event.getDataSource(), e);
		}
	}

	@Override
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String correlationId, Consumer<GChangedContentElement> consumer, long pollingPeriod)
			throws UnknownHandlerComponentException {
		subscribeDataSourceDocumentsModificationsPolling(dataSource, minumalDate, correlationId,
				List.of(TriggeredEvent.values()), consumer, pollingPeriod);
	}

	@Override
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String correlationId, List<TriggeredEvent> triggeringEvents,
			Consumer<GChangedContentElement> consumer, long pollingPeriod) throws UnknownHandlerComponentException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin subscribe(" + dataSource + ", from=" + minumalDate + ", correlationId=" + correlationId
					+ ", triggeringEvents=" + triggeringEvents + ", pollingPeriod=" + pollingPeriod + ")");
		}
		final MessagingComponent targetComponent = resolver.retrieveOwnerComponent(dataSource);
		final Subscription subscription = new Subscription(consumer, List.copyOf(triggeringEvents));
		if (subscriptions.putIfAbsent(correlationId, subscription) != null)
			throw new RuntimeException("Already registered events for: " + correlationId);
		try {
			poll(dataSource, minumalDate, correlationId, subscription, targetComponent);
		} catch (RuntimeException notPolled) {
			subscriptions.remove(correlationId, subscription);
			throw notPolled;
		}
		if (pollingPeriod > 0) {
			subscription.polling = polls.scheduleWithFixedDelay(() -> {
				try {
					poll(dataSource, minumalDate, correlationId, subscription, targetComponent);
				} catch (RuntimeException e) {
					// an exception leaving this task would end the following polls
					LOGGER.error("Error polling " + dataSource + " (correlationId=" + correlationId + ")", e);
				}
			}, pollingPeriod, pollingPeriod, TimeUnit.MILLISECONDS);
			if (subscriptions.get(correlationId) != subscription) {
				// unsubscribed meanwhile
				subscription.polling.cancel(false);
			}
		}
	}

	private void poll(GObjectRef<GProjectEndpoint> dataSource, Date minumalDate, String correlationId,
			Subscription subscription, MessagingComponent targetComponent) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Polling the changes of " + dataSource + " (correlationId=" + correlationId + ")");
		}
		GDataSourceChangesPollingRequestPayload payload = new GDataSourceChangesPollingRequestPayload();
		payload.setDataSource(dataSource);
		payload.setCorrelationId(correlationId);
		payload.setMinimumModificationTimestamp(minumalDate);
		payload.setTriggeringEvents(subscription.triggeringEvents);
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
		final Subscription subscription = subscriptions.remove(subscriptionId);
		if (subscription != null && subscription.polling != null) {
			subscription.polling.cancel(false);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Unsubscribed correlationId=" + subscriptionId + ": "
					+ (subscription != null ? "polls stopped" : "no such subscription"));
		}
		// also with no subscription here: one of a previous run left its snapshots
		final GMessageEnvelope<GChangesSubscriptionRemovedPayload> message = GMessageEnvelope.newMessageFrom(this,
				new GChangesSubscriptionRemovedPayload(subscriptionId,
						subscription != null ? subscription.lastJobId : null));
		message.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
		message.setTargetModule(GStandardModulesConstraints.TOKENIZER_MODULE);
		message.setTargetComponent(GStandardModulesConstraints.DOCUMENTS_CHANGES_CHECK_COMPONENT);
		runtimeBinder.getImplementationOf(IGMessageBroker.class).accept(message);
	}

}
