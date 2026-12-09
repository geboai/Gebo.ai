package ai.gebo.application.messaging.workflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import ai.gebo.application.messaging.model.GMessagingComponentRef;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.impl.StandardWorkflowMessagesRouterImpl;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.application.messaging.workflow.model.WorkflowCoordinates;
import ai.gebo.application.messaging.workflow.model.WorkflowMessageContext;
import ai.gebo.architecture.patterns.IGRuntimeBinder;

/**
 * The standard workflows are found by name: the router and the status
 * computation look a step up by the step id a message carries, so each step's id
 * is its name, and each workflow starts from exactly one step.
 */
class StandardWorkflowStepsTest {

	@Test
	void everyStepIsAddressedByItsOwnNameInItsOwnWorkflow() {
		for (GStandardWorkflowStep step : GStandardWorkflowStep.values()) {
			GMessagingComponentRef target = step.getTargetComponent();
			assertThat(target.getWorkflowStepId()).as(step.name())
					.isEqualTo(step.name().toLowerCase(Locale.ROOT));
			assertThat(target.getWorkflowId()).as(step.name()).isEqualTo(step.getWorkflow().name());
		}
	}

	@Test
	void everyWorkflowStartsFromExactlyOneStep() {
		for (GStandardWorkflow workflow : GStandardWorkflow.values()) {
			List<GStandardWorkflowStep> starts = List.of(GStandardWorkflowStep.values()).stream()
					.filter(step -> step.getWorkflow() == workflow && step.isWorkflowStartStep()).toList();
			assertThat(starts).as(workflow.name()).hasSize(1);
			assertThat(GStandardWorkflowStep.startStepOf(workflow)).isEqualTo(starts.get(0));
		}
	}

	@Test
	void aChangesCheckDiscoveryGoesToTheChangesChecker() {
		StandardWorkflowMessagesRouterImpl router = new StandardWorkflowMessagesRouterImpl(mock(IGRuntimeBinder.class));
		List<GMessagingComponentRef> next = router.onProcessedRoutes(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name(),
				GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_DISCOVERY.name(),
				new WorkflowMessageContext(new WorkflowContext("kb", "project", null), null));

		assertThat(next).hasSize(1);
		assertThat(next.get(0).getModuleId()).isEqualTo(GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_MODULE);
		assertThat(next.get(0).getComponentId()).isEqualTo(GStandardModulesConstraints.CONTENT_CHANGES_CHECK_COMPONENT);
		assertThat(next.get(0).getWorkflowId()).isEqualTo(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name());
		// the step the routed message carries is a step of the workflow
		assertThat(GStandardWorkflowStep.valueOf(next.get(0).getWorkflowStepId().toUpperCase(Locale.ROOT)))
				.isEqualTo(GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_TRIGGERING);
	}

	private static List<GMessagingComponentRef> nextOf(GStandardWorkflow workflow, GStandardWorkflowStep step) {
		return new StandardWorkflowMessagesRouterImpl(mock(IGRuntimeBinder.class)).onProcessedRoutes(workflow.name(),
				step.name(), new WorkflowMessageContext(new WorkflowContext("kb", "project", null), null));
	}

	@Test
	void anIngestionRegistersWhatItFindsInTheSenderThenTokenizesIt() {
		List<GMessagingComponentRef> afterDiscovery = nextOf(GStandardWorkflow.INGESTION,
				GStandardWorkflowStep.DOCUMENT_DISCOVERY);
		assertThat(afterDiscovery).hasSize(1);
		assertThat(afterDiscovery.get(0).getWorkflowStepId())
				.isEqualToIgnoringCase(GStandardWorkflowStep.REGISTRATION.name());
		// played by the dispatcher that ran the discovery: the router addresses the sender
		assertThat(afterDiscovery.get(0).getModuleId()).isEqualTo(GStandardModulesConstraints.ROUTING_SENDER_MODULE);
		assertThat(afterDiscovery.get(0).getComponentId())
				.isEqualTo(GStandardModulesConstraints.ROUTING_SENDER_COMPONENT);

		List<GMessagingComponentRef> afterRegistration = nextOf(GStandardWorkflow.INGESTION,
				GStandardWorkflowStep.REGISTRATION);
		assertThat(afterRegistration).hasSize(1);
		assertThat(afterRegistration.get(0).getModuleId()).isEqualTo(GStandardModulesConstraints.TOKENIZER_MODULE);
		assertThat(afterRegistration.get(0).getWorkflowStepId())
				.isEqualToIgnoringCase(GStandardWorkflowStep.TOKENIZATION.name());
	}

	@Test
	void aChangesCheckHasNoRegistration() {
		assertThat(nextOf(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES,
				GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_DISCOVERY)).extracting(GMessagingComponentRef::getModuleId)
				.doesNotContain(GStandardModulesConstraints.ROUTING_SENDER_MODULE);
	}

	@Test
	void theChangesCheckerIsTheLastStep() {
		StandardWorkflowMessagesRouterImpl router = new StandardWorkflowMessagesRouterImpl(mock(IGRuntimeBinder.class));
		assertThat(router.onProcessedRoutes(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name(),
				GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_TRIGGERING.name(),
				new WorkflowMessageContext(new WorkflowContext("kb", "project", null), null))).isEmpty();
	}

	@Test
	void aJobIsDiscoveredFromTheStartStepOfItsWorkflow() {
		WorkflowCoordinates ingestion = WorkflowCoordinates.discoveryOf(null, null);
		assertThat(ingestion.getWorkflowType()).isEqualTo(GWorkflowType.STANDARD);
		assertThat(ingestion.getWorkflowId()).isEqualTo(GStandardWorkflow.INGESTION.name());
		assertThat(ingestion.getWorkflowStepId()).isEqualTo(GStandardWorkflowStep.DOCUMENT_DISCOVERY.name());

		WorkflowCoordinates check = WorkflowCoordinates.discoveryOf(GWorkflowType.STANDARD.name(),
				GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name());
		assertThat(check.getWorkflowType()).isEqualTo(GWorkflowType.STANDARD);
		assertThat(check.getWorkflowId()).isEqualTo(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name());
		assertThat(check.getWorkflowStepId())
				.isEqualTo(GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_DISCOVERY.name());

		WorkflowCoordinates custom = WorkflowCoordinates.discoveryOf(GWorkflowType.CUSTOM.name(), "MY_FLOW");
		assertThat(custom.getWorkflowType()).isEqualTo(GWorkflowType.CUSTOM);
		assertThat(custom.getWorkflowStepId()).isEqualTo(GStandardWorkflowStep.DOCUMENT_DISCOVERY.name());
	}

	@Test
	void anUnknownStandardWorkflowHasNoDiscovery() {
		assertThatThrownBy(() -> WorkflowCoordinates.discoveryOf(GWorkflowType.STANDARD.name(), "NOT_A_WORKFLOW"))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
