/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.application.messaging.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.Configuration;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IGMessageReceiver;
import ai.gebo.application.messaging.external.IGExternalMessageEmitterProvider;
import ai.gebo.application.messaging.external.IGExternalMessageEmitterProviderSource;
import ai.gebo.application.messaging.external.IGExternalMessageEmitterSourceProviderRepositoryPattern;
import ai.gebo.application.messaging.external.IGExternalMessageReceiverProvider;
import ai.gebo.application.messaging.external.IGExternalMessageReceiverProviderSource;
import ai.gebo.application.messaging.external.IGExternalMessageReceiverProviderSourceRepositoryPattern;
import ai.gebo.application.messaging.model.ComponentMetaInfo;
import ai.gebo.application.messaging.model.GModuleMetaInfo;
import ai.gebo.application.messaging.orchestration.MultiThreadedMessagesOrchestrator;

/**
 * AI generated comments
 * MessageBrokeringAssembler is responsible for assembling the message brokering components and initializing
 * them at startup. It integrates both internal and external message emitters and receivers.
 * <p>
 * The broker is assembled when the application context starts its lifecycle beans, in
 * a phase before the web server starts ({@link #PHASE}) and before the message listener
 * containers: a request or an inbound message always finds the components registered.
 * Assembled on the context refresh event instead, it was assembled seconds after the web
 * server took requests, and the envelopes a request sent meanwhile (a publication) were
 * not routed ("impossible to be routed"): its job never ended.
 * </p>
 */
@Configuration
public class MessageBrokeringAssembler implements SmartLifecycle {

	/**
	 * Before the web server starts (Spring Boot's phase {@code SmartLifecycle.DEFAULT_PHASE - 2048})
	 * and before the message listener containers ({@code SmartLifecycle.DEFAULT_PHASE}).
	 */
	public static final int PHASE = SmartLifecycle.DEFAULT_PHASE - 4096;
    
    // Logger for logging information and warnings
	private final static Logger LOGGER = LoggerFactory.getLogger(MessageBrokeringAssembler.class);
	
	// Message broker instance for handling message components
	IGMessageBroker broker;
	
	// List of message receivers
	List<IGMessageReceiver> receivers = null;
	
	// List of message emitters
	List<IGMessageEmitter> emitters = null;
	
	// Orchestrator for managing multi-threaded message operations
	MultiThreadedMessagesOrchestrator threadOrchestrator = null;
	
	// Repository pattern to manage external message emitter sources
	IGExternalMessageEmitterSourceProviderRepositoryPattern externalMessageEmitterProviderSourceRepositoryPattern = null;
	
	// Repository pattern to manage external message receiver sources
	IGExternalMessageReceiverProviderSourceRepositoryPattern externalMessageReceiverProviderSourceRepositoryPattern = null;

	// Whether the broker was assembled: once, at the first start
	private volatile boolean assembled = false;

    /**
     * Constructs a new MessageBrokeringAssembler with the specified dependencies.
     *
     * @param broker the message broker to use
     * @param receivers the list of message receivers, may be null
     * @param emitters the list of message emitters, may be null
     * @param threadOrchestrator the orchestrator for threaded message operations
     * @param externalMessageEmitterSourceRepositoryPattern repository for external message emitter sources
     * @param externalMessageReceiverSourceRepositoryPattern repository for external message receiver sources
     */
	public MessageBrokeringAssembler(@Autowired IGMessageBroker broker,
			@Autowired(required = false) List<IGMessageReceiver> receivers,
			@Autowired(required = false) List<IGMessageEmitter> emitters,
			MultiThreadedMessagesOrchestrator threadOrchestrator,
			IGExternalMessageEmitterSourceProviderRepositoryPattern externalMessageEmitterSourceRepositoryPattern,
			IGExternalMessageReceiverProviderSourceRepositoryPattern externalMessageReceiverSourceRepositoryPattern) {
		this.broker = broker;
		this.receivers = receivers != null ? receivers : new ArrayList<IGMessageReceiver>();
		this.emitters = emitters != null ? emitters : new ArrayList<IGMessageEmitter>();
		this.threadOrchestrator = threadOrchestrator;
		this.externalMessageEmitterProviderSourceRepositoryPattern = externalMessageEmitterSourceRepositoryPattern;
		this.externalMessageReceiverProviderSourceRepositoryPattern = externalMessageReceiverSourceRepositoryPattern;
	}

	@Override
	public int getPhase() {
		return PHASE;
	}

	@Override
	public boolean isRunning() {
		return assembled;
	}

	/**
	 * Assembles the broker, once: a start again (a context stopped and started again)
	 * finds it assembled. Only this bean's own context starts it: the short-lived child
	 * contexts (Spring Cloud LoadBalancer's, the RabbitMQ bridge's) never assemble the
	 * broker a second time ({@code addSystemComponent} rejects a second, distinct
	 * instance under an identity already taken, and the external providers mint a new
	 * instance per call).
	 */
	@Override
	public synchronized void start() {
		if (assembled) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Message brokering already initialized: nothing to do");
			}
			return;
		}
		assemble();
		assembled = true;
	}

	/**
	 * The components stay registered: a stopped context sends and receives nothing,
	 * and a start again finds the broker as it was.
	 */
	@Override
	public void stop() {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Message brokering stop: the components stay registered");
		}
	}

	/**
	 * Initializes the message brokering process: adds both internal and external
	 * message emitters and receivers to the broker.
	 */
	void assemble() {
		if (LOGGER.isInfoEnabled()) {
			LOGGER.info("Begin initializing message brokering");
		}
		
		// Retrieve threaded receivers and add them to the receivers list
		List<IGMessageReceiver> threadedReceivers = threadOrchestrator.getReceivers();
		if (threadedReceivers != null) {
			receivers.addAll(threadedReceivers);
		}
		
		// Warn if no receivers are available; otherwise, log and add each receiver to the broker
		if (receivers.isEmpty())
			LOGGER.warn("No receivers reachable");
		else {
			for (IGMessageReceiver recvr : receivers) {
				if (LOGGER.isInfoEnabled()) {
					LOGGER.info("IGMessageReceiver [" + recvr.getClass().getName() + "] " + recvr.getCompleteId()
							+ " accepts all messages: " + recvr.isAcceptEveryPayloadType() + " accepted payloads: "
							+ recvr.getAcceptedPayloadTypes());
				}
				broker.addSystemComponent(recvr);
			}
		}
		
		// Warn if no emitters are available; otherwise, log and add each emitter to the broker
		if (emitters.isEmpty())

			LOGGER.warn("No emitters reachable");
		else {
			for (IGMessageEmitter emit : emitters) {
				if (LOGGER.isInfoEnabled()) {
					LOGGER.info("IGMessageEmitter [" + emit.getClass().getName() + "] " + emit.getCompleteId()
							+ " sends payloads: " + emit.getEmittedPayloadTypes());
				}
				broker.addSystemComponent(emit);

			}
		}

		if (LOGGER.isInfoEnabled()) {
			LOGGER.info("Begin Integrating remote emitters and receivers");
		}
		
		// Add external message emitters to the broker
		List<IGExternalMessageEmitterProviderSource> emitterSources = externalMessageEmitterProviderSourceRepositoryPattern
				.getImplementations();
		for (IGExternalMessageEmitterProviderSource emitterSource : emitterSources) {
			List<IGExternalMessageEmitterProvider> emittersList = emitterSource.getExternalEmitters();
			for (IGExternalMessageEmitterProvider emitter : emittersList) {
				broker.addSystemComponent(emitter.getEmitter());
			}
		}
		
		// Add external message receivers to the broker
		List<IGExternalMessageReceiverProviderSource> receiverSources = externalMessageReceiverProviderSourceRepositoryPattern
				.getImplementations();
		for (IGExternalMessageReceiverProviderSource receiverSource : receiverSources) {
			List<IGExternalMessageReceiverProvider> receiversList = receiverSource.getExternalReceivers();
			for (IGExternalMessageReceiverProvider receiver : receiversList) {
				broker.addSystemComponent(receiver.getReceiver());
			}
		}
		if (LOGGER.isInfoEnabled()) {
			LOGGER.info("End Integrating remote emitters and receivers");
		}
		
		// Log information regarding system components
		List<GModuleMetaInfo> systemInfos = broker.getSystemsInfo();
		if (LOGGER.isInfoEnabled()) {
			for (GModuleMetaInfo moduleMetaInfo : systemInfos) {

				LOGGER.info("-Module: " + moduleMetaInfo.getMessagingModuleId());
				LOGGER.info(" Components: ");

				List<ComponentMetaInfo> components = moduleMetaInfo.getComponents();
				for (ComponentMetaInfo component : components) {
					LOGGER.info("   - Component: " + component.getMessagingSystemId());
				}
			}
		}
		if (LOGGER.isInfoEnabled()) {
			LOGGER.info("End initializing message brokering");
		}
	}

}