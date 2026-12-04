/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.application.messaging.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.context.SmartLifecycle;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IGMessageReceiver;
import ai.gebo.application.messaging.external.IGExternalMessageEmitterSourceProviderRepositoryPattern;
import ai.gebo.application.messaging.external.IGExternalMessageReceiverProviderSourceRepositoryPattern;
import ai.gebo.application.messaging.orchestration.MultiThreadedMessagesOrchestrator;

/**
 * Pins that the broker is assembled before the web server takes requests (an earlier
 * lifecycle phase), once.
 */
class MessageBrokeringAssemblerTest {

	/** Spring Boot's web server start phase (WebServerStartStopLifecycle). */
	private static final int WEB_SERVER_PHASE = SmartLifecycle.DEFAULT_PHASE - 2048;

	@Test
	void theBrokerIsAssembledBeforeTheWebServerAndTheListenerContainersStart() {
		final MessageBrokeringAssembler assembler = assembler(mock(IGMessageBroker.class), List.of(), List.of());

		assertTrue(assembler.getPhase() < WEB_SERVER_PHASE, "before the web server starts");
		assertTrue(assembler.getPhase() < SmartLifecycle.DEFAULT_PHASE, "before the message listener containers");
		assertTrue(assembler.isAutoStartup());
	}

	@Test
	void theComponentsAreRegisteredOnceAtTheFirstStart() {
		final IGMessageBroker broker = mock(IGMessageBroker.class);
		final IGMessageReceiver receiver = mock(IGMessageReceiver.class);
		final IGMessageEmitter emitter = mock(IGMessageEmitter.class);
		final MessageBrokeringAssembler assembler = assembler(broker, List.of(receiver), List.of(emitter));
		assertFalse(assembler.isRunning());

		assembler.start();
		assembler.stop();
		assembler.start();

		assertTrue(assembler.isRunning(), "assembled");
		verify(broker, times(1)).addSystemComponent(receiver);
		verify(broker, times(1)).addSystemComponent(emitter);
	}

	private static MessageBrokeringAssembler assembler(IGMessageBroker broker, List<IGMessageReceiver> receivers,
			List<IGMessageEmitter> emitters) {
		final IGExternalMessageEmitterSourceProviderRepositoryPattern emitterSources = mock(
				IGExternalMessageEmitterSourceProviderRepositoryPattern.class);
		when(emitterSources.getImplementations()).thenReturn(List.of());
		final IGExternalMessageReceiverProviderSourceRepositoryPattern receiverSources = mock(
				IGExternalMessageReceiverProviderSourceRepositoryPattern.class);
		when(receiverSources.getImplementations()).thenReturn(List.of());
		when(broker.getSystemsInfo()).thenReturn(List.of());
		return new MessageBrokeringAssembler(broker, new ArrayList<>(receivers), new ArrayList<>(emitters),
				new MultiThreadedMessagesOrchestrator(), emitterSources, receiverSources);
	}
}
