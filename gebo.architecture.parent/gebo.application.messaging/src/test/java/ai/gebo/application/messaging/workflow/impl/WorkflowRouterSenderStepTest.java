package ai.gebo.application.messaging.workflow.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GMessagingComponentRef;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowMessagesRouter;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.application.messaging.workflow.model.WorkflowMessageContext;
import ai.gebo.application.messaging.impl.DefaultMessageEnvelopeFactory;

/**
 * A workflow step addressed by the sender markers goes to the real module and
 * component of the sender: every envelope names one component of the topology.
 */
@SuppressWarnings({ "rawtypes" })
class WorkflowRouterSenderStepTest {
	private static final String SENDER_MODULE = "redmine-module";
	private static final String SENDER_COMPONENT = GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT;

	private final IGMessageBroker broker = mock(IGMessageBroker.class);

	private WorkflowRouterImpl routerTo(GMessagingComponentRef... targets) {
		IWorkflowMessagesRouter router = mock(IWorkflowMessagesRouter.class);
		when(router.getId()).thenReturn("test-router");
		when(router.getWorkflowType()).thenReturn(GWorkflowType.STANDARD);
		when(router.handleWorkflow("FLOW")).thenReturn(true);
		when(router.onProcessedRoutes(any(), any(), any())).thenReturn(List.of(targets));
		return new WorkflowRouterImpl(broker, new WorkflowMessagesRouterRepositoryPattern(List.of(router)),
				new DefaultMessageEnvelopeFactory());
	}

	private static IGMessageEmitter sender() {
		IGMessageEmitter emitter = mock(IGMessageEmitter.class);
		when(emitter.getMessagingModuleId()).thenReturn(SENDER_MODULE);
		when(emitter.getMessagingSystemId()).thenReturn(SENDER_COMPONENT);
		return emitter;
	}

	private static WorkflowMessageContext context() {
		return new WorkflowMessageContext(new WorkflowContext("kb", "project", null), new GBaseMessagePayload());
	}

	private List<GMessageEnvelope> sent() {
		ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker, org.mockito.Mockito.atLeast(0)).accept(sent.capture());
		return sent.getAllValues();
	}

	@Test
	void aStepPlayedByTheSenderGoesToTheSendersOwnComponent() {
		routerTo(new GMessagingComponentRef(GStandardModulesConstraints.ROUTING_SENDER_MODULE,
				GStandardModulesConstraints.ROUTING_SENDER_COMPONENT, "FLOW", "second")).routeToNextSteps(
						GWorkflowType.STANDARD, "FLOW", "first", context(), sender());

		assertThat(sent()).hasSize(1);
		assertThat(sent().get(0).getTargetModule()).isEqualTo(SENDER_MODULE);
		assertThat(sent().get(0).getTargetComponent()).isEqualTo(SENDER_COMPONENT);
		assertThat(sent().get(0).getWorkflowStepId()).isEqualTo("second");
	}

	@Test
	void aStepInTheSendersModuleKeepsItsOwnComponent() {
		routerTo(new GMessagingComponentRef(GStandardModulesConstraints.ROUTING_SENDER_MODULE, "other-component",
				"FLOW", "second")).routeToNextSteps(GWorkflowType.STANDARD, "FLOW", "first", context(), sender());

		assertThat(sent().get(0).getTargetModule()).isEqualTo(SENDER_MODULE);
		assertThat(sent().get(0).getTargetComponent()).isEqualTo("other-component");
	}

	@Test
	void aFixedStepIsAddressedAsItIs() {
		routerTo(new GMessagingComponentRef(GStandardModulesConstraints.TOKENIZER_MODULE,
				GStandardModulesConstraints.TOKENIZER_COMPONENT, "FLOW", "second")).routeToNextSteps(
						GWorkflowType.STANDARD, "FLOW", "first", context(), sender());

		assertThat(sent().get(0).getTargetModule()).isEqualTo(GStandardModulesConstraints.TOKENIZER_MODULE);
		assertThat(sent().get(0).getTargetComponent()).isEqualTo(GStandardModulesConstraints.TOKENIZER_COMPONENT);
	}

	@Test
	void aStepPlayedByTheSenderWithNoSenderIsNotRouted() {
		routerTo(new GMessagingComponentRef(GStandardModulesConstraints.ROUTING_SENDER_MODULE,
				GStandardModulesConstraints.ROUTING_SENDER_COMPONENT, "FLOW", "second"))
				.routeToNextSteps(GWorkflowType.STANDARD, "FLOW", "first", context(), null);

		// the marker is never sent as an address
		verify(broker, never()).accept(any());
	}
}
