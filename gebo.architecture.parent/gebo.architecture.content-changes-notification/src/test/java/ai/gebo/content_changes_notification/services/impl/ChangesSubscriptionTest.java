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
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService.MessagingComponent;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangedContentEventPayload.ChangedEventType;
import ai.gebo.core.messages.GChangedContentEventPayload.GChangedContentElement;
import ai.gebo.core.messages.GChangesSubscriptionRemovedPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload.TriggeredEvent;
import ai.gebo.core.messages.GDataSourceToPollNotFoundPayload;
import ai.gebo.core.messages.PublishProjectEndpointAckMessagePayload;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;

/** Pins the life of a subscription: its polls, the events it is called for, its end. */
class ChangesSubscriptionTest {
	private final GObjectRef<GProjectEndpoint> dataSource = new GObjectRef<>();
	private final List<GChangedContentElement> received = new ArrayList<>();
	private IGMessageBroker broker;
	private GChangesNotificationWorkflowServiceImpl service;

	@BeforeEach
	void aService() throws Exception {
		broker = mock(IGMessageBroker.class);
		IGRuntimeBinder binder = mock(IGRuntimeBinder.class);
		when(binder.getImplementationOf(IGMessageBroker.class)).thenReturn(broker);
		IGDataSourceToMessagingComponentResolverService resolver = mock(
				IGDataSourceToMessagingComponentResolverService.class);
		MessagingComponent owner = mock(MessagingComponent.class);
		when(owner.getMessagingModuleId()).thenReturn("handler-module");
		when(owner.getMessagingComponentId()).thenReturn("launcher");
		when(resolver.retrieveOwnerComponent(any())).thenReturn(owner);
		service = new GChangesNotificationWorkflowServiceImpl(binder, resolver);
		dataSource.setClassName(GProjectEndpoint.class.getName());
		dataSource.setCode("ds1");
	}

	@AfterEach
	void stop() {
		service.stopPolls();
	}

	private void change(String subscription, ChangedEventType type) {
		GMessageEnvelope<GChangedContentEventPayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(new GChangedContentEventPayload(dataSource, subscription,
				GChangedContentElement.of(new GDocumentReference(), type, new Date())));
		service.accept(envelope);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void aSubscriptionPollsAtOnceThenAtEveryPeriodUntilItsEnd() throws Exception {
		Date from = new Date(1000l);
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, from, "sub", received::add, 50l);
		ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker, timeout(5000).atLeast(3)).accept(sent.capture());
		GDataSourceChangesPollingRequestPayload poll = (GDataSourceChangesPollingRequestPayload) sent.getValue()
				.getPayload();
		assertThat(poll.getMinimumModificationTimestamp()).isEqualTo(from);
		assertThat(poll.getCorrelationId()).isEqualTo("sub");
		assertThat(poll.getTriggeringEvents()).containsExactlyInAnyOrder(TriggeredEvent.values());
		assertThat(sent.getValue().getTargetModule()).isEqualTo("handler-module");

		service.unsunscribeDataSourceDocumentsModificationsPolling("sub");
		Thread.sleep(200);
		clearInvocations(broker);
		verify(broker, after(300).never()).accept(any());
		change("sub", ChangedEventType.MODIFIED);
		assertThat(received).isEmpty();
	}

	@Test
	void aPollThatFailsDoesNotStopTheFollowing() throws Exception {
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub", received::add, 50l);
		org.mockito.Mockito.doThrow(new IllegalStateException("broker down")).when(broker).accept(any());
		clearInvocations(broker);
		verify(broker, timeout(5000).atLeast(2)).accept(any());
	}

	@Test
	void noPeriodPollsOnce() throws Exception {
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub", received::add, 0l);
		verify(broker, after(200).times(1)).accept(any());
	}

	@Test
	void onlyTheChangesSubscribedToAreNotified() throws Exception {
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub",
				List.of(TriggeredEvent.NEW_CONTENT), received::add, 0l);
		change("sub", ChangedEventType.MODIFIED);
		change("other", ChangedEventType.NEW_ELEMENT);
		assertThat(received).isEmpty();
		change("sub", ChangedEventType.NEW_ELEMENT);
		assertThat(received).hasSize(1);
	}

	@Test
	void aFirstPollThatFailsLeavesNoSubscription() throws Exception {
		org.mockito.Mockito.doThrow(new IllegalStateException("broker down")).doNothing().when(broker).accept(any());
		assertThatThrownBy(() -> service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub",
				received::add, 0l)).isInstanceOf(IllegalStateException.class);
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub", received::add, 0l);
		assertThatThrownBy(() -> service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub",
				received::add, 0l)).isInstanceOf(RuntimeException.class).hasMessageContaining("Already registered");
		verify(broker, times(2)).accept(any());
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private GChangesSubscriptionRemovedPayload removalSent() {
		ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker).accept(sent.capture());
		assertThat(sent.getValue().getTargetModule()).isEqualTo(GStandardModulesConstraints.TOKENIZER_MODULE);
		assertThat(sent.getValue().getTargetComponent())
				.isEqualTo(GStandardModulesConstraints.DOCUMENTS_CHANGES_CHECK_COMPONENT);
		return (GChangesSubscriptionRemovedPayload) sent.getValue().getPayload();
	}

	@Test
	void aRemovedSubscriptionHasItsSnapshotsDeleted() throws Exception {
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub", received::add, 0l);
		PublishProjectEndpointAckMessagePayload ack = new PublishProjectEndpointAckMessagePayload();
		ack.setCorrelationId("sub");
		ack.setJobId("job-7");
		GMessageEnvelope<PublishProjectEndpointAckMessagePayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(ack);
		service.accept(envelope);
		clearInvocations(broker);

		service.unsunscribeDataSourceDocumentsModificationsPolling("sub");
		assertThat(removalSent()).isEqualTo(new GChangesSubscriptionRemovedPayload("sub", "job-7"));
	}

	@Test
	void aDataSourceThatDoesNotExistEndsItsSubscription() throws Exception {
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub", received::add, 0l);
		clearInvocations(broker);
		GMessageEnvelope<GDataSourceToPollNotFoundPayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(new GDataSourceToPollNotFoundPayload(dataSource, "sub"));
		service.accept(envelope);
		assertThat(removalSent().getCorrelationId()).isEqualTo("sub");
		// the id is free again
		service.subscribeDataSourceDocumentsModificationsPolling(dataSource, null, "sub", received::add, 0l);
	}
}
