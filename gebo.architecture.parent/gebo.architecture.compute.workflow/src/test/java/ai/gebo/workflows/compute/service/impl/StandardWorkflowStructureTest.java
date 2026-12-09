package ai.gebo.workflows.compute.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowStepEnabledHandlerRepositoryPattern;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowItem;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowStructure;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knowledgebase.repositories.ContentsBatchProcessedRepository;

/**
 * A job's status follows the structure of its workflow: a step is complete when
 * the step before it is and it handled everything that step sent it.
 */
class StandardWorkflowStructureTest {

	private static ComputedWorkflowStructure structureOf(GStandardWorkflow workflow) {
		IGRuntimeBinder binder = mock(IGRuntimeBinder.class);
		// no optional step enabled: the mandatory ones only
		when(binder.getImplementationOf(IWorkflowStepEnabledHandlerRepositoryPattern.class))
				.thenReturn(mock(IWorkflowStepEnabledHandlerRepositoryPattern.class));
		GStandardWorkflowStatusHandlerImpl handler = new GStandardWorkflowStatusHandlerImpl(
				mock(ContentsBatchProcessedRepository.class), binder,
				mock(IWorkflowStepEnabledHandlerRepositoryPattern.class), mock(IGPersistentObjectManager.class));
		return handler.getWorkflowStructure(GWorkflowType.STANDARD.name(), workflow.name(),
				new WorkflowContext("kb", "project", null));
	}

	@Test
	void aChangesCheckIsItsDiscoveryThenTheCheck() {
		ComputedWorkflowItem root = structureOf(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES).getRootStep();
		assertThat(root.getWorkflowStepId()).isEqualTo(GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_DISCOVERY.name());
		assertThat(root.isEnabledStep()).isTrue();
		assertThat(root.getChilds()).hasSize(1);
		ComputedWorkflowItem check = root.getChilds().get(0);
		assertThat(check.getWorkflowStepId()).isEqualTo(GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_TRIGGERING.name());
		assertThat(check.isEnabledStep()).isTrue();
		assertThat(check.getChilds()).isEmpty();
	}

	@Test
	void anIngestionRegistersWhatItDiscoversBeforeTokenizingIt() {
		ComputedWorkflowItem root = structureOf(GStandardWorkflow.INGESTION).getRootStep();
		assertThat(root.getWorkflowStepId()).isEqualTo(GStandardWorkflowStep.DOCUMENT_DISCOVERY.name());
		assertThat(root.getChilds()).hasSize(1);
		ComputedWorkflowItem registration = root.getChilds().get(0);
		assertThat(registration.getWorkflowStepId()).isEqualTo(GStandardWorkflowStep.REGISTRATION.name());
		assertThat(registration.isEnabledStep()).isTrue();
		assertThat(registration.getChilds()).hasSize(1);
		assertThat(registration.getChilds().get(0).getWorkflowStepId())
				.isEqualTo(GStandardWorkflowStep.TOKENIZATION.name());
	}
}
