/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.content_changes_notification.services.impl;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService.MessagingComponent;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.content_changes_notification.config.ContentChangesCheckConfig;
import ai.gebo.content_changes_notification.model.GDocumentsChangesSubscription;
import ai.gebo.content_changes_notification.services.IGChangesNotificationWorkflowService;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.core.messages.GChangesCheckEndedPayload;
import ai.gebo.core.messages.GChangesSubscriptionRemovedPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload.TriggeredEvent;
import ai.gebo.core.messages.GDataSourceToPollNotFoundPayload;
import ai.gebo.core.messages.PublishProjectEndpointAckMessagePayload;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import lombok.RequiredArgsConstructor;

/**
 * Keeps nothing of the subscriptions but what is stored: each instance polls the
 * ones it finds due and sends on the changes of any.
 */
@Service
@RequiredArgsConstructor
public class GChangesNotificationWorkflowServiceImpl implements IGChangesNotificationWorkflowService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GChangesNotificationWorkflowServiceImpl.class);
	/**
	 * When a poll is due again if no job is acknowledged for it: its data source was
	 * running another one, as the check of another subscription, or the poll failed.
	 */
	private static final long RETRY_MINUTES = 1l;
	private final IGRuntimeBinder runtimeBinder;
	private final IGDataSourceToMessagingComponentResolverService resolver;
	private final DocumentsChangesSubscriptionsStore subscriptions;
	private final ContentChangesCheckConfig config;

	@Override
	public List<String> getEmittedPayloadTypes() {

		return List.of(GDataSourceChangesPollingRequestPayload.class.getName(),
				GChangesSubscriptionRemovedPayload.class.getName(), GChangedContentEventPayload.class.getName(),
				GChangesCheckEndedPayload.class.getName());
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

		return List.of(GChangedContentEventPayload.class.getName(), GChangesCheckEndedPayload.class.getName(),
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
		} else if (t.getPayload() instanceof GChangesCheckEndedPayload ended) {
			notifyEnd(ended);
		} else if (t.getPayload() instanceof PublishProjectEndpointAckMessagePayload ack) {
			// the job launcher started the changes check of a poll
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Changes check job " + ack.getJobId() + " started on " + ack.getProjectEndpoint()
						+ " for correlationId=" + ack.getCorrelationId());
			}
			if (ack.getCorrelationId() != null) {
				final GDocumentsChangesSubscription subscription = subscriptions.find(ack.getCorrelationId());
				if (subscription != null) {
					subscriptions.polled(ack.getCorrelationId(), ack.getJobId(),
							inMinutes(subscription.getPollingPeriod()));
				}
			}
		} else if (t.getPayload() instanceof GDataSourceToPollNotFoundPayload notFound) {
			LOGGER.warn("The data source " + notFound.getDataSource() + " does not exist: its subscription correlationId="
					+ notFound.getCorrelationId() + " is removed");
			if (notFound.getCorrelationId() != null) {
				unsunscribeDataSourceDocumentsModificationsPolling(notFound.getCorrelationId());
			}
		}
	}

	/** Sends the end of a check on to the component its subscription names. */
	private void notifyEnd(GChangesCheckEndedPayload ended) {
		final GDocumentsChangesSubscription subscription = ended.getCorrelationId() != null
				? subscriptions.find(ended.getCorrelationId())
				: null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Changes check job " + ended.getJobId() + " on " + ended.getDataSource()
					+ " ended for correlationId=" + ended.getCorrelationId() + " => "
					+ (subscription == null ? "no subscription"
							: "told to " + subscription.getTargetModuleId() + "."
									+ subscription.getTargetComponentId()));
		}
		if (subscription != null) {
			send(ended, subscription.getTargetModuleId(), subscription.getTargetComponentId());
		}
	}

	/** Sends a change on to the component its subscription names. */
	private void notifyChange(GChangedContentEventPayload event) {
		final GChangedContentElement change = event.getEventData();
		final GDocumentsChangesSubscription subscription = event.getCorrelationId() != null
				? subscriptions.find(event.getCorrelationId())
				: null;
		final boolean notified = subscription != null && change != null && change.getEventType() != null
				&& subscription.isTriggeredBy(change.getEventType());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Change " + (change != null ? change.getEventType() : null) + " on " + event.getDataSource()
					+ " for correlationId=" + event.getCorrelationId() + " => "
					+ (subscription == null ? "no subscription"
							: (notified ? "sent to " + subscription.getTargetModuleId() + "."
									+ subscription.getTargetComponentId() : "not subscribed")));
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Change for correlationId=" + event.getCorrelationId() + ": " + change);
		}
		if (notified) {
			send(event, subscription.getTargetModuleId(), subscription.getTargetComponentId());
		}
	}

	@Override
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String subscriptionId, String messagingModuleId, String messagingComponentId,
			long pollingPeriod) throws UnknownHandlerComponentException {
		subscribeDataSourceDocumentsModificationsPolling(dataSource, minumalDate, subscriptionId,
				List.of(TriggeredEvent.values()), messagingModuleId, messagingComponentId, pollingPeriod);
	}

	@Override
	public void subscribeDataSourceDocumentsModificationsPolling(GObjectRef<GProjectEndpoint> dataSource,
			Date minumalDate, String subscriptionId, List<TriggeredEvent> triggeringEvents, String messagingModuleId,
			String messagingComponentId, long pollingPeriod) throws UnknownHandlerComponentException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin subscribe(" + dataSource + ", from=" + minumalDate + ", correlationId="
					+ subscriptionId + ", triggeringEvents=" + triggeringEvents + ", to=" + messagingModuleId + "."
					+ messagingComponentId + ", pollingPeriod=" + pollingPeriod + ")");
		}
		if (isBlank(subscriptionId) || isBlank(messagingModuleId) || isBlank(messagingComponentId))
			throw new IllegalArgumentException("A subscription needs its id and the component its changes are sent to");
		checkPollingPeriod(subscriptionId, pollingPeriod);
		final MessagingComponent handler = resolver.retrieveOwnerComponent(dataSource);
		final GDocumentsChangesSubscription subscription = new GDocumentsChangesSubscription();
		subscription.setCorrelationId(subscriptionId);
		subscription.setDataSource(dataSource);
		subscription.setMinimumModificationTimestamp(minumalDate);
		subscription.setTriggeringEvents(List.copyOf(triggeringEvents));
		subscription.setTargetModuleId(messagingModuleId);
		subscription.setTargetComponentId(messagingComponentId);
		subscription.setHandlerModuleId(handler.getMessagingModuleId());
		subscription.setHandlerComponentId(handler.getMessagingComponentId());
		subscription.setPollingPeriod(pollingPeriod);
		// the job acknowledged sets the one at the period
		subscription.setNextPollAt(inMinutes(RETRY_MINUTES));
		// stored before its first poll, whose job may notify at once
		if (!subscriptions.add(subscription))
			throw new IllegalStateException("Already registered events for: " + subscriptionId);
		try {
			poll(subscription);
		} catch (RuntimeException notPolled) {
			subscriptions.remove(subscriptionId);
			throw notPolled;
		}
	}

	private void checkPollingPeriod(String subscriptionId, long pollingPeriod) {
		if (pollingPeriod <= 0 || pollingPeriod < config.getMinPollingPeriod())
			throw new IllegalArgumentException("The polling period of the subscription " + subscriptionId + " is "
					+ pollingPeriod + " minutes, lower than the minimum of " + config.getMinPollingPeriod()
					+ " (ai.gebo.content-changes-check.minPollingPeriod)");
	}

	@Override
	public boolean changePollingPeriod(String subscriptionId, long pollingPeriod) {
		checkPollingPeriod(subscriptionId, pollingPeriod);
		final boolean found = subscriptions.changePeriod(subscriptionId, pollingPeriod, inMinutes(pollingPeriod));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Polling period of correlationId=" + subscriptionId + ": "
					+ (found ? pollingPeriod + " minutes" : "no such subscription"));
		}
		return found;
	}

	/** Sends the polls that are due, those of before a restart too. */
	@Scheduled(fixedDelayString = "${ai.gebo.content-changes-check.sweepPeriodMillis:5000}", initialDelayString = "${ai.gebo.content-changes-check.sweepInitialDelayMillis:30000}")
	public void pollDue() {
		for (GDocumentsChangesSubscription due : subscriptions.due(new Date())) {
			try {
				if (subscriptions.claimPoll(due, inMinutes(RETRY_MINUTES))) {
					poll(due);
				} else if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Poll of correlationId=" + due.getCorrelationId()
							+ " not sent: taken by another instance, or unsubscribed");
				}
			} catch (RuntimeException e) {
				LOGGER.error("Error polling " + due.getDataSource() + " (correlationId=" + due.getCorrelationId() + ")",
						e);
			}
		}
	}

	private static Date inMinutes(long minutes) {
		return new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(minutes));
	}

	private void poll(GDocumentsChangesSubscription subscription) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Polling the changes of " + subscription.getDataSource() + " (correlationId="
					+ subscription.getCorrelationId() + ")");
		}
		GDataSourceChangesPollingRequestPayload payload = new GDataSourceChangesPollingRequestPayload();
		payload.setDataSource(subscription.getDataSource());
		payload.setCorrelationId(subscription.getCorrelationId());
		payload.setMinimumModificationTimestamp(subscription.getMinimumModificationTimestamp());
		payload.setTriggeringEvents(subscription.getTriggeringEvents());
		GMessageEnvelope<GDataSourceChangesPollingRequestPayload> message = GMessageEnvelope.newMessageFrom(this,
				payload);
		// the job launcher starts the job of the workflow named here
		message.setWorkflowType(GWorkflowType.STANDARD);
		message.setWorkflowId(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name());
		send(message, subscription.getHandlerModuleId(), subscription.getHandlerComponentId());
	}

	@Override
	public void unsunscribeDataSourceDocumentsModificationsPolling(String subscriptionId) {
		final GDocumentsChangesSubscription subscription = subscriptions.remove(subscriptionId);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Unsubscribed correlationId=" + subscriptionId + ": "
					+ (subscription != null ? "polls stopped" : "no such subscription"));
		}
		send(new GChangesSubscriptionRemovedPayload(subscriptionId,
				subscription != null ? subscription.getLastJobId() : null),
				GStandardModulesConstraints.TOKENIZER_MODULE,
				GStandardModulesConstraints.DOCUMENTS_CHANGES_CHECK_COMPONENT);
	}

	private void send(GBaseMessagePayload payload, String module, String component) {
		send(GMessageEnvelope.newMessageFrom(this, payload), module, component);
	}

	private void send(GMessageEnvelope<?> message, String module, String component) {
		message.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
		message.setTargetModule(module);
		message.setTargetComponent(component);
		runtimeBinder.getImplementationOf(IGMessageBroker.class).accept(message);
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
