/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.content_changes_notification.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService.MessagingComponent;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.content_changes_notification.config.ContentChangesCheckConfig;
import ai.gebo.content_changes_notification.model.GDocumentsChangesSubscription;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangedContentEventPayload.ChangedEventType;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.core.messages.GChangesCheckEndedPayload;
import ai.gebo.core.messages.GChangesSubscriptionRemovedPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload.TriggeredEvent;
import ai.gebo.core.messages.GDataSourceToPollNotFoundPayload;
import ai.gebo.core.messages.PublishProjectEndpointAckMessagePayload;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;

/**
 * Pins the life of a subscription: its polls, the component its changes are sent to,
 * its end, and that nothing of it is only in the service.
 */
@SuppressWarnings("rawtypes")
class ChangesSubscriptionTest {
	/** The stored subscriptions, as the store's atomic operations leave them. */
	private static class StoreInMemory extends DocumentsChangesSubscriptionsStore {
		final Map<String, GDocumentsChangesSubscription> stored = new LinkedHashMap<>();

		StoreInMemory() {
			super(null);
		}

		@Override
		boolean add(GDocumentsChangesSubscription subscription) {
			return stored.putIfAbsent(subscription.getCorrelationId(), subscription) == null;
		}

		@Override
		GDocumentsChangesSubscription find(String correlationId) {
			return stored.get(correlationId);
		}

		@Override
		GDocumentsChangesSubscription remove(String correlationId) {
			return stored.remove(correlationId);
		}

		@Override
		void polled(String correlationId, String jobId, Date next) {
			stored.get(correlationId).setLastJobId(jobId);
			stored.get(correlationId).setNextPollAt(next);
		}

		@Override
		boolean changePeriod(String correlationId, long period, Date latestNext) {
			final GDocumentsChangesSubscription subscription = stored.get(correlationId);
			if (subscription == null) {
				return false;
			}
			subscription.setPollingPeriod(period);
			if (subscription.getNextPollAt().after(latestNext)) {
				subscription.setNextPollAt(latestNext);
			}
			return true;
		}

		@Override
		List<GDocumentsChangesSubscription> due(Date now) {
			return stored.values().stream().filter(x -> x.getNextPollAt() != null && !x.getNextPollAt().after(now))
					.toList();
		}

		@Override
		boolean claimPoll(GDocumentsChangesSubscription due, Date next) {
			if (stored.get(due.getCorrelationId()) == null) {
				return false;
			}
			stored.get(due.getCorrelationId()).setNextPollAt(next);
			return true;
		}
	}

	private static final long PERIOD = 10l;
	private final GObjectRef<GProjectEndpoint> dataSource = new GObjectRef<>();
	private final ContentChangesCheckConfig config = new ContentChangesCheckConfig();
	private final StoreInMemory store = new StoreInMemory();
	private IGMessageBroker broker;
	private IGDataSourceToMessagingComponentResolverService resolver;
	private GChangesNotificationWorkflowServiceImpl service;

	@BeforeEach
	void aService() throws Exception {
		broker = mock(IGMessageBroker.class);
		resolver = mock(IGDataSourceToMessagingComponentResolverService.class);
		MessagingComponent owner = mock(MessagingComponent.class);
		when(owner.getMessagingModuleId()).thenReturn("handler-module");
		when(owner.getMessagingComponentId()).thenReturn("launcher");
		when(resolver.retrieveOwnerComponent(any())).thenReturn(owner);
		service = start();
		dataSource.setClassName(GProjectEndpoint.class.getName());
		dataSource.setCode("ds1");
	}

	/** The service as an application starting finds it: with what is stored only. */
	private GChangesNotificationWorkflowServiceImpl start() {
		IGRuntimeBinder binder = mock(IGRuntimeBinder.class);
		when(binder.getImplementationOf(IGMessageBroker.class)).thenReturn(broker);
		return new GChangesNotificationWorkflowServiceImpl(binder, resolver, store, config);
	}

	private void subscribe(Date from, long period) throws Exception {
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, from, "sub", "my-module", "my-component",
				period);
	}

	private void periodElapses() {
		store.stored.get("sub").setNextPollAt(new Date(0l));
	}

	private void tell(GBaseMessagePayload payload) {
		GMessageEnvelope<GBaseMessagePayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(payload);
		service.accept(envelope);
	}

	private void jobStarted(String jobId) {
		PublishProjectEndpointAckMessagePayload ack = new PublishProjectEndpointAckMessagePayload();
		ack.setCorrelationId("sub");
		ack.setJobId(jobId);
		tell(ack);
	}

	private void assertNextPollInMinutes(long minutes) {
		assertThat(store.stored.get("sub").getNextPollAt()).isCloseTo(
				new Date(System.currentTimeMillis() + minutes * 60_000l), 10_000l);
	}

	private void change(String subscription, ChangedEventType type) {
		tell(new GChangedContentEventPayload(dataSource, subscription, "job-1",
				GChangedContentElement.of(new GDocumentReference(), type, new Date())));
	}

	/** What was sent since the last call. */
	private List<GMessageEnvelope> sent() {
		ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker, atLeast(0)).accept(sent.capture());
		clearInvocations(broker);
		return sent.getAllValues();
	}

	private static void assertTarget(GMessageEnvelope<?> message, String module, String component) {
		assertThat(message.getTargetModule()).isEqualTo(module);
		assertThat(message.getTargetComponent()).isEqualTo(component);
	}

	@Test
	void aSubscriptionPollsAtOnceThenAtEveryPeriodUntilItsEnd() throws Exception {
		Date from = new Date(1000l);
		subscribe(from, PERIOD);
		List<GMessageEnvelope> polls = sent();
		assertThat(polls).hasSize(1);
		assertTarget(polls.get(0), "handler-module", "launcher");
		GDataSourceChangesPollingRequestPayload poll = (GDataSourceChangesPollingRequestPayload) polls.get(0)
				.getPayload();
		assertThat(poll.getMinimumModificationTimestamp()).isEqualTo(from);
		assertThat(poll.getCorrelationId()).isEqualTo("sub");
		assertThat(poll.getTriggeringEvents()).containsExactlyInAnyOrder(TriggeredEvent.values());

		service.pollDue();
		assertThat(sent()).as("not due yet").isEmpty();
		periodElapses();
		service.pollDue();
		service.pollDue();
		assertThat(sent()).hasSize(1);

		service.unsunscribeDataSourceDocumentsModificationsPolling("sub");
		sent();
		service.pollDue();
		change("sub", ChangedEventType.MODIFIED);
		assertThat(sent()).isEmpty();
	}

	@Test
	void aSubscriptionGoesOnWhenTheApplicationRestarts() throws Exception {
		subscribe(new Date(1000l), PERIOD);
		Object before = sent().get(0).getPayload();

		service = start();
		periodElapses();
		service.pollDue();
		List<GMessageEnvelope> polls = sent();
		assertThat(polls).hasSize(1);
		assertTarget(polls.get(0), "handler-module", "launcher");
		assertThat(polls.get(0).getPayload()).isEqualTo(before);
		change("sub", ChangedEventType.MODIFIED);
		assertThat(sent()).hasSize(1);
		assertThatThrownBy(() -> subscribe(null, PERIOD)).hasMessageContaining("Already registered");
	}

	@Test
	void aPollTakenByAnotherInstanceIsNotSent() throws Exception {
		subscribe(null, PERIOD);
		sent();
		GDocumentsChangesSubscription read = store.stored.remove("sub");
		read.setNextPollAt(new Date(0l));
		DocumentsChangesSubscriptionsStore raced = mock(DocumentsChangesSubscriptionsStore.class);
		when(raced.due(any())).thenReturn(List.of(read));
		when(raced.claimPoll(any(), any())).thenReturn(false);
		new GChangesNotificationWorkflowServiceImpl(mock(IGRuntimeBinder.class), resolver, raced, config).pollDue();
		assertThat(sent()).isEmpty();
	}

	@Test
	void aPollThatFailsDoesNotStopTheFollowing() throws Exception {
		subscribe(null, PERIOD);
		sent();
		doThrow(new IllegalStateException("broker down")).doNothing().when(broker).accept(any());
		periodElapses();
		service.pollDue();
		periodElapses();
		service.pollDue();
		assertThat(sent()).hasSize(2);
	}

	@Test
	void thePeriodIsInMinutesAndNotLowerThanTheMinimum() throws Exception {
		for (long tooShort : new long[] { 9l, 0l, -1l }) {
			assertThatThrownBy(() -> subscribe(null, tooShort)).isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("minPollingPeriod");
		}
		assertThat(store.stored).isEmpty();
		assertThat(sent()).isEmpty();

		subscribe(null, 10l);
		jobStarted("job-1");
		assertNextPollInMinutes(10);

		service.unsunscribeDataSourceDocumentsModificationsPolling("sub");
		config.setMinPollingPeriod(30l);
		assertThatThrownBy(() -> subscribe(null, 29l)).isInstanceOf(IllegalArgumentException.class);
		config.setMinPollingPeriod(0l);
		assertThatThrownBy(() -> subscribe(null, 0l)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void thePeriodOfASubscriptionChangesWithoutSubscribingAgain() throws Exception {
		assertThat(service.changePollingPeriod("sub", 20l)).as("no subscription yet").isFalse();
		assertThat(store.stored).isEmpty();
		subscribe(null, 60l);
		jobStarted("job-1");
		assertNextPollInMinutes(60);
		sent();

		assertThat(service.changePollingPeriod("sub", 20l)).isTrue();

		assertThat(sent()).as("nothing it met is forgotten, and it is not polled now").isEmpty();
		assertNextPollInMinutes(20);
		assertThat(store.stored.get("sub").getLastJobId()).isEqualTo("job-1");
		jobStarted("job-2");
		assertNextPollInMinutes(20);

		// longer: the poll already set stays, the next ones follow the new period
		assertThat(service.changePollingPeriod("sub", 120l)).isTrue();
		assertNextPollInMinutes(20);
		jobStarted("job-3");
		assertNextPollInMinutes(120);
		assertThatThrownBy(() -> service.changePollingPeriod("sub", 9l)).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("minPollingPeriod");
		assertThat(store.stored.get("sub").getPollingPeriod()).isEqualTo(120l);
	}

	@Test
	void aPollWithNoJobStartedIsTriedAgainBeforeItsPeriod() throws Exception {
		// its data source is busy: the launcher skips it and answers nothing
		subscribe(null, 30l);
		assertNextPollInMinutes(1);
		periodElapses();
		service.pollDue();
		assertThat(sent()).hasSize(2);
		assertNextPollInMinutes(1);
		jobStarted("job-1");
		assertNextPollInMinutes(30);
		assertThat(store.stored.get("sub").getLastJobId()).isEqualTo("job-1");
	}

	@Test
	void theJobOfASubscriptionRemovedMeanwhileIsIgnored() {
		jobStarted("job-1");
		assertThat(store.stored).isEmpty();
	}

	@Test
	void theChangesSubscribedToAreSentToTheirComponent() throws Exception {
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub",
				List.of(TriggeredEvent.NEW_CONTENT), "my-module", "my-component", PERIOD);
		sent();
		change("sub", ChangedEventType.MODIFIED);
		change("other", ChangedEventType.NEW_ELEMENT);
		assertThat(sent()).isEmpty();

		change("sub", ChangedEventType.NEW_ELEMENT);
		List<GMessageEnvelope> events = sent();
		assertThat(events).hasSize(1);
		assertTarget(events.get(0), "my-module", "my-component");
		// the broker refuses a type its emitter does not declare
		assertThat(service.getEmittedPayloadTypes()).contains(events.get(0).getPayloadType());
		GChangedContentEventPayload event = (GChangedContentEventPayload) events.get(0).getPayload();
		assertThat(event.getCorrelationId()).isEqualTo("sub");
		assertThat(event.getJobId()).isEqualTo("job-1");
		assertThat(event.getDataSource()).isEqualTo(dataSource);
		assertThat(event.getEventData().getEventType()).isEqualTo(ChangedEventType.NEW_ELEMENT);
	}

	@Test
	void theEndOfACheckIsToldToTheComponentOfItsSubscription() throws Exception {
		// whatever the changes subscribed to: what ends is the check
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub",
				List.of(TriggeredEvent.NEW_CONTENT), "my-module", "my-component", PERIOD);
		sent();
		GChangesCheckEndedPayload end = new GChangesCheckEndedPayload(dataSource, "sub", "job-1", new Date(1000l));
		tell(new GChangesCheckEndedPayload(dataSource, "other", "job-9", new Date()));
		assertThat(sent()).isEmpty();

		change("sub", ChangedEventType.NEW_ELEMENT);
		tell(end);

		List<GMessageEnvelope> messages = sent();
		assertThat(messages).extracting(x -> x.getPayload().getClass().getSimpleName())
				.containsExactly("GChangedContentEventPayload", "GChangesCheckEndedPayload");
		assertTarget(messages.get(1), "my-module", "my-component");
		assertThat(messages.get(1).getPayload()).isEqualTo(end);
		assertThat(service.getEmittedPayloadTypes()).contains(messages.get(1).getPayloadType());
		assertThat(service.getAcceptedPayloadTypes()).contains(messages.get(1).getPayloadType());

		service.unsunscribeDataSourceDocumentsModificationsPolling("sub");
		sent();
		tell(end);
		assertThat(sent()).as("unsubscribed meanwhile").isEmpty();
	}

	@Test
	void aSubscriptionWithNoComponentIsRefused() {
		assertThatThrownBy(() -> service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub",
				"my-module", " ", PERIOD)).isInstanceOf(IllegalArgumentException.class);
		assertThat(store.stored).isEmpty();
	}

	@Test
	void aFirstPollThatFailsLeavesNoSubscription() throws Exception {
		doThrow(new IllegalStateException("broker down")).doNothing().when(broker).accept(any());
		assertThatThrownBy(() -> subscribe(null, PERIOD)).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("broker down");
		subscribe(null, PERIOD);
		assertThatThrownBy(() -> subscribe(null, PERIOD)).hasMessageContaining("Already registered");
		assertThat(sent()).hasSize(2);
	}

	private void assertRemovalSent(String lastJobId) {
		List<GMessageEnvelope> removals = sent();
		assertThat(removals).hasSize(1);
		assertTarget(removals.get(0), GStandardModulesConstraints.TOKENIZER_MODULE,
				GStandardModulesConstraints.DOCUMENTS_CHANGES_CHECK_COMPONENT);
		assertThat(removals.get(0).getPayload()).isEqualTo(new GChangesSubscriptionRemovedPayload("sub", lastJobId));
	}

	@Test
	void aRemovedSubscriptionHasItsSnapshotsDeleted() throws Exception {
		subscribe(null, PERIOD);
		jobStarted("job-7");
		sent();
		service.unsunscribeDataSourceDocumentsModificationsPolling("sub");
		assertRemovalSent("job-7");
	}

	@Test
	void aDataSourceThatDoesNotExistEndsItsSubscription() throws Exception {
		subscribe(null, PERIOD);
		sent();
		tell(new GDataSourceToPollNotFoundPayload(dataSource, "sub"));
		assertRemovalSent(null);
		assertThat(store.stored).isEmpty();
	}
}
