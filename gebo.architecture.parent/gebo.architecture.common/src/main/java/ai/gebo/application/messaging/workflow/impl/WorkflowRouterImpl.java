package ai.gebo.application.messaging.workflow.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IGMessagePayloadType;
import ai.gebo.application.messaging.IMessageEnvelopeFactory;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GMessagingComponentRef;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowMessagesRouter;
import ai.gebo.application.messaging.workflow.IWorkflowMessagesRouterRepositoryPattern;
import ai.gebo.application.messaging.workflow.IWorkflowRouter;
import ai.gebo.application.messaging.workflow.model.WorkflowMessageContext;
import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class WorkflowRouterImpl implements IWorkflowRouter {
	private final IGMessageBroker broker;
	private final IWorkflowMessagesRouterRepositoryPattern workflowMessagesRouterRepositoryPattern;
	private final IMessageEnvelopeFactory envelopeFactory;
	private final static Logger LOGGER = LoggerFactory.getLogger(WorkflowRouterImpl.class);

	@Override
	public void routeToNextSteps(GWorkflowType workflowType, String currentWorkflowId, String currentWorkflowStepId,
			WorkflowMessageContext messageContext, IGMessageEmitter emitter) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin workflowRoute(....)");
		}
		List<IWorkflowMessagesRouter> routers = this.workflowMessagesRouterRepositoryPattern
				.findByWorkflowsTypeAndWorkflowId(workflowType, currentWorkflowId);
		List<GMessagingComponentRef> destinations = new ArrayList<GMessagingComponentRef>();
		for (IWorkflowMessagesRouter router : routers) {
			List<GMessagingComponentRef> _destinations = router.onProcessedRoutes(currentWorkflowId,
					currentWorkflowStepId, messageContext);
			if (_destinations != null)
				destinations.addAll(_destinations);
		}
		for (GMessagingComponentRef target : destinations) {
			try {
				// a step played in the sender's module, or by the sender itself, is
				// addressed to the sender's real module and component
				final String targetModule = resolve(target.getModuleId(),
						GStandardModulesConstraints.ROUTING_SENDER_MODULE,
						emitter != null ? emitter.getMessagingModuleId() : null);
				final String targetComponent = resolve(target.getComponentId(),
						GStandardModulesConstraints.ROUTING_SENDER_COMPONENT,
						emitter != null ? emitter.getMessagingSystemId() : null);
				if (targetModule == null || targetComponent == null) {
					LOGGER.error("No sender to address the step " + target.getWorkflowStepId() + " of "
							+ target.getWorkflowId() + " to: not routed");
					continue;
				}
				GMessageEnvelope<IGMessagePayloadType> envelope = envelopeFactory.newMessageFrom(emitter,
						messageContext.getPayload());
				envelope.setWorkflowType(workflowType);
				envelope.setWorkflowId(target.getWorkflowId());
				envelope.setWorkflowStepId(target.getWorkflowStepId());
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Routing " + currentWorkflowId + "/" + currentWorkflowStepId + " => "
							+ target.getWorkflowStepId() + " at " + targetModule + "/" + targetComponent);
				}
				envelope.setTargetModule(targetModule);
				envelope.setTargetComponent(targetComponent);
				broker.accept(envelope);
			} catch (Throwable th) {
				LOGGER.error("Error routing message", th);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End workflowRoute(....)");
		}
	}

	/**
	 * The real address part of a target: the sender's when the target names the
	 * sender marker, the target's own otherwise.
	 *
	 * @param targetPart the target's module or component
	 * @param marker     the marker standing for the sender's
	 * @param senderPart the sender's module or component, null when there is no
	 *                   sender
	 * @return the address part, null when the marker cannot be resolved
	 */
	private static String resolve(String targetPart, String marker, String senderPart) {
		return marker.equals(targetPart) ? senderPart : targetPart;
	}

}
