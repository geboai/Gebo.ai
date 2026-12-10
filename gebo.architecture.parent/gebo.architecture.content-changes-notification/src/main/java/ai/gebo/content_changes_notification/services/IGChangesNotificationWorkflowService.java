/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.content_changes_notification.services;

import java.util.Date;
import java.util.List;

import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IGMessageReceiver;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload.TriggeredEvent;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;

/**
 * The subscriptions to the changes of the documents of the data sources. They are
 * stored: a subscription lasts until it is removed, across the restarts of the
 * application, and its subscriber does not subscribe again when it starts.
 */
public interface IGChangesNotificationWorkflowService extends IGMessageEmitter, IGMessageReceiver {
	/**
	 * Polls a data source for the documents new or modified from a date on, as
	 * {@link #subscribeDataSourceDocumentsModificationsPolling(GObjectRef, Date, String, List, String, String, long)}
	 * does, notifying both.
	 */
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String subscriptionId, String messagingModuleId, String messagingComponentId,
			long pollingPeriod) throws UnknownHandlerComponentException;

	/**
	 * Polls a data source for its changes: at once, then at every period until the
	 * subscription is removed. Each change is sent to a messaging component as a
	 * {@link GChangedContentEventPayload} whose correlation id is the subscription's:
	 * the component has to accept that payload type.
	 *
	 * @param dataSource           the data source
	 * @param minumalDate          the modification date from which a document is
	 *                             notified, null for every document
	 * @param subscriptionId       the id of the subscription, the correlation id of its
	 *                             events; one already subscribed is refused
	 * @param triggeringEvents     the changes that are notified
	 * @param messagingModuleId    the module of the component the changes are sent to
	 * @param messagingComponentId the component the changes are sent to
	 * @param pollingPeriod        the minutes between a poll and the next, not less
	 *                             than {@code ai.gebo.content-changes-check.minPollingPeriod}
	 * @throws UnknownHandlerComponentException when no handler owns the data source
	 * @throws IllegalArgumentException         when the polling period is lower than the
	 *                                          minimum
	 */
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String subscriptionId, List<TriggeredEvent> triggeringEvents, String messagingModuleId,
			String messagingComponentId, long pollingPeriod) throws UnknownHandlerComponentException;

	/**
	 * Removes a subscription: its polls stop, its changes are not sent any more, and
	 * what it had met is deleted, so subscribing again with the same id starts from
	 * nothing. A subscription whose data source is found deleted is removed by its next
	 * poll.
	 */
	public void unsunscribeDataSourceDocumentsModificationsPolling(String subscriptionId);
}
