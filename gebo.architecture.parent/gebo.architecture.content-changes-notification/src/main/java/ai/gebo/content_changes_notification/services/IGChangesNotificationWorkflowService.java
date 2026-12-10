package ai.gebo.content_changes_notification.services;

import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IGMessageReceiver;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload.TriggeredEvent;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;

public interface IGChangesNotificationWorkflowService extends IGMessageEmitter, IGMessageReceiver {
	/**
	 * Polls a data source for the documents new or modified from a date on, as
	 * {@link #subscribeDataSourceDocumentsModificationsPolling(GObjectRef, Date, String, List, Consumer, long)}
	 * does, notified of both.
	 */
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String subscriptionId, Consumer<GChangedContentElement> consumer, long pollingPeriod) throws UnknownHandlerComponentException;

	/**
	 * Polls a data source for its changes: at once, then at every period until the
	 * subscription is removed. The subscriptions live in this process; what each has
	 * met is persisted under its id, so subscribing again with the same id after a
	 * restart goes on from there.
	 *
	 * @param dataSource       the data source
	 * @param minumalDate      the modification date from which a document is notified,
	 *                         null for every document
	 * @param subscriptionId   the id of the subscription
	 * @param triggeringEvents the changes the consumer is called for
	 * @param consumer         called with each change, on the thread that found it
	 * @param pollingPeriod    the milliseconds between a poll and the next; 0 or less
	 *                         polls once only
	 * @throws UnknownHandlerComponentException when no handler owns the data source
	 */
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String subscriptionId, List<TriggeredEvent> triggeringEvents,
			Consumer<GChangedContentElement> consumer, long pollingPeriod) throws UnknownHandlerComponentException;

	/**
	 * Removes a subscription: its polls stop, its consumer is not called any more, and
	 * what it had met is deleted, so subscribing again with the same id starts from
	 * nothing. A subscription whose data source is found deleted is removed by its next
	 * poll.
	 */
	public void unsunscribeDataSourceDocumentsModificationsPolling(String subscriptionId);
}
