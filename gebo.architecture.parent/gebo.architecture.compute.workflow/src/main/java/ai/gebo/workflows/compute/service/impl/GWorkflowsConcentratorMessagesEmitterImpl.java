/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.workflows.compute.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IMessageEnvelopeFactory;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.core.messages.GChangesCheckEndedPayload;
import ai.gebo.core.messages.GFinishedWorkflowPayload;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;

/**
 * Implementation of the IGMessageEmitter interface used by
 * {@link GComputeEndOfWorkflowReceiverFactory} to tag the
 * {@code GFinishedWorkflowPayload} broadcast it sends once a workflow
 * finishes. Identifies itself as the emitter side of the same
 * jobs-master-module / end-of-workflow-compute-service address its sibling
 * receiver factory registers as, rather than borrowing core-module's
 * {@code GCoreMessagesEmitterImpl} identity. It sends the end of a changes check to
 * the component of the subscriptions: an address every other service knows.
 */
@Component
@Scope("singleton")
public class GWorkflowsConcentratorMessagesEmitterImpl implements IGMessageEmitter {
	private static final Logger LOGGER = LoggerFactory.getLogger(GWorkflowsConcentratorMessagesEmitterImpl.class);
	@Autowired
	IGMessageBroker broker; // Broker for handling message acceptance and dispatch.

	@Autowired
	IMessageEnvelopeFactory envelopeFactory;

	/**
	 * Constructor for GWorkflowsConcentratorMessagesEmitterImpl. Initializes the component.
	 */
	public GWorkflowsConcentratorMessagesEmitterImpl() {

	}

	/**
	 * Retrieves the messaging module ID.
	 *
	 * @return the module ID for the jobs-master module.
	 */
	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.JOBS_MASTER;
	}

	/**
	 * Retrieves the messaging system ID.
	 *
	 * @return the system ID for the end-of-workflow compute service.
	 */
	@Override
	public String getMessagingSystemId() {
		return GStandardModulesConstraints.END_OF_WORKFLOW_COMPUTE_SERVICE;
	}

	/**
	 * Retrieves the component type.
	 * 
	 * @return the system component type as an application component.
	 */
	@Override
	public SystemComponentType getComponentType() {
		return SystemComponentType.APPLICATION_COMPONENT;
	}

	/**
	 * Retrieves the list of payload types that this emitter can emit.
	 *
	 * @return a list of class names of payloads.
	 */
	@Override
	public List<String> getEmittedPayloadTypes() {
		return List.of(GFinishedWorkflowPayload.class.getName(), GChangesCheckEndedPayload.class.getName());
	}

	/**
	 * Tells the subscriptions to the changes of the data sources that a job ended, when
	 * it is the check of one of them; any other job is not told. Sent after the job is
	 * closed, so after everything it found.
	 *
	 * @param job the job closed
	 */
	void tellChangesCheckEnded(GJobStatus job) {
		if (!GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name().equalsIgnoreCase(job.getWorkflowId())
				|| job.getCorrelationId() == null) {
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Changes check job " + job.getCode() + " ended (correlationId=" + job.getCorrelationId() + ")");
		}
		GMessageEnvelope<GChangesCheckEndedPayload> ended = GMessageEnvelope.newMessageFrom(this,
				new GChangesCheckEndedPayload(job.getProjectEndpointReference(), job.getCorrelationId(), job.getCode(),
						job.getStartDateTime()));
		ended.setTargetModule(GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_MODULE);
		ended.setTargetComponent(GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_COMPONENT);
		ended.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
		broker.accept(ended);
	}
}
