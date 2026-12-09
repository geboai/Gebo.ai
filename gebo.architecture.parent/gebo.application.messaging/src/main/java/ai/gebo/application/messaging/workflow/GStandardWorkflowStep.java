package ai.gebo.application.messaging.workflow;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import ai.gebo.application.messaging.model.GMessagingComponentRef;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.application.messaging.workflow.model.WorkflowMessageContext;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum GStandardWorkflowStep {
	DOCUMENT_DISCOVERY(GStandardWorkflow.INGESTION,
			new GMessagingComponentRef("generical-endpoing-module", "generical-endpoint-component",
					GStandardWorkflow.INGESTION.name(), "document_discovery"),
			new DocumentDiscoveryForwards(), true, true, "Analyzing documents list"),
	/**
	 * The records of what the discovery found are saved by the dispatcher of the
	 * handler that found them, the sender of the discovery's messages: one
	 * component for each handler module, in the module (and the database) of the
	 * handler. It sends on to the tokenization what the discovery chose to ingest,
	 * and when the discovery ends deletes what the reading did not meet.
	 */
	REGISTRATION(GStandardWorkflow.INGESTION,
			new GMessagingComponentRef(GStandardModulesConstraints.ROUTING_SENDER_MODULE,
					GStandardModulesConstraints.ROUTING_SENDER_COMPONENT, GStandardWorkflow.INGESTION.name(),
					"registration"),
			new RegistrationForwards(), false, true, "Registering documents"),
	TOKENIZATION(GStandardWorkflow.INGESTION, new GMessagingComponentRef(GStandardModulesConstraints.TOKENIZER_MODULE,
			GStandardModulesConstraints.TOKENIZER_COMPONENT, GStandardWorkflow.INGESTION.name(), "tokenization"),
			new TokenizationForwards(), false, true, "Documents tokenization"),

	EMBEDDING(GStandardWorkflow.INGESTION, new GMessagingComponentRef(GStandardModulesConstraints.VECTORIZATOR_MODULE,
			GStandardModulesConstraints.VECTORIZATION_COMPONENT, GStandardWorkflow.INGESTION.name(), "embedding"),
			new VoidForwards(), false, false, "Semantic indexing (embedding for semantic rag)"),

	GRAPHEXTRACTION(GStandardWorkflow.INGESTION,
			new GMessagingComponentRef(GStandardModulesConstraints.KNOWLEDGE_GRAPH_MODULE,
					GStandardModulesConstraints.KNOWLEDGE_GRAPH_COMPONENT, GStandardWorkflow.INGESTION.name(),
					"graphextraction"),
			new VoidForwards(), false, false, "Entity/Relations/Events indexing (graphrag)"),
	FULLTEXT_INDEXING(GStandardWorkflow.INGESTION,
			new GMessagingComponentRef(GStandardModulesConstraints.FULLTEXT_MODULE,
					GStandardModulesConstraints.FULLTEXT_INDEXING_COMPONENT, GStandardWorkflow.INGESTION.name(),
					"fulltext_indexing"),
			new VoidForwards(), false, false, "Full text indexing"),
	DOCUMENTS_EXPLORATION_DISCOVERY(GStandardWorkflow.DOCUMENTS_EXPLORATION,
			new GMessagingComponentRef("generical-endpoing-module", "generical-endpoint-component",
					GStandardWorkflow.DOCUMENTS_EXPLORATION.name(), "documents_exploration_discovery"),
			new VoidForwards(), true, true, "Analyzing documents list"),
	CHECK_DOCUMENTS_CHANGES_DISCOVERY(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES,
			new GMessagingComponentRef("generical-endpoing-module", "generical-endpoint-component",
					GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name(), "check_documents_changes_discovery"),
			new CheckDocumentChangesDiscoveryForwards(), true, true, "Analyzing documents list"),
	CHECK_DOCUMENTS_CHANGES_TRIGGERING(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES,
			new GMessagingComponentRef(GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_MODULE,
					GStandardModulesConstraints.CONTENT_CHANGES_CHECK_COMPONENT,
					GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name(), "check_documents_changes_triggering"),
			new VoidForwards(), false, true, "Checking document changes");

	private final GStandardWorkflow workflow;
	private final GMessagingComponentRef targetComponent;
	private final BiFunction<WorkflowMessageContext, IGRuntimeBinder, List<GMessagingComponentRef>> onProcessedForwardComponents;
	private final boolean workflowStartStep;
	private final boolean mandatoryStep;
	private final String description;

	private static final List<GMessagingComponentRef> verifyEnabledModules(List<String> list, IGRuntimeBinder binder,
			WorkflowContext context) {

		final IWorkflowStepEnabledHandlerRepositoryPattern workflowStepEnablerRepoPattern = binder
				.getImplementationOf(IWorkflowStepEnabledHandlerRepositoryPattern.class);
		if (list == null)
			list = new ArrayList<String>();
		List<GStandardWorkflowStep> steps = list.stream().map(x -> GStandardWorkflowStep.valueOf(x)).toList();
		List<GMessagingComponentRef> out = steps.stream().filter(step -> {
			if (step.isMandatoryStep())
				return true;
			IWorkflowStepEnabledHandler handler = workflowStepEnablerRepoPattern
					.findByWorkflowsTypeAndWorkflowIdAndWorkflowStepId(GWorkflowType.STANDARD,
							GStandardWorkflow.INGESTION.name(), step.name());
			return handler != null && handler.isEnabled(GStandardWorkflow.INGESTION.name(), step.name(), context);
		}).map(y -> y.getTargetComponent()).toList();
		return out;

	}

	private static final class TokenizationForwards
			implements BiFunction<WorkflowMessageContext, IGRuntimeBinder, List<GMessagingComponentRef>> {
		@Override
		public List<GMessagingComponentRef> apply(WorkflowMessageContext t, IGRuntimeBinder binder) {
			return verifyEnabledModules(List.of("EMBEDDING", "GRAPHEXTRACTION", "FULLTEXT_INDEXING"), binder,
					t.getWorkflowContext());
		}
	};

	private static final class VoidForwards
			implements BiFunction<WorkflowMessageContext, IGRuntimeBinder, List<GMessagingComponentRef>> {
		@Override
		public List<GMessagingComponentRef> apply(WorkflowMessageContext t, IGRuntimeBinder binder) {
			return List.of();
		}
	};

	private static final class DocumentDiscoveryForwards
			implements BiFunction<WorkflowMessageContext, IGRuntimeBinder, List<GMessagingComponentRef>> {
		@Override
		public List<GMessagingComponentRef> apply(WorkflowMessageContext t, IGRuntimeBinder binder) {
			return List.of(getTargetOf("registration"));
		}
	};

	private static final class RegistrationForwards
			implements BiFunction<WorkflowMessageContext, IGRuntimeBinder, List<GMessagingComponentRef>> {
		@Override
		public List<GMessagingComponentRef> apply(WorkflowMessageContext t, IGRuntimeBinder binder) {
			return List.of(getTargetOf("tokenization"));
		}
	};

	private static final class CheckDocumentChangesDiscoveryForwards
			implements BiFunction<WorkflowMessageContext, IGRuntimeBinder, List<GMessagingComponentRef>> {
		@Override
		public List<GMessagingComponentRef> apply(WorkflowMessageContext t, IGRuntimeBinder binder) {
			return List.of(getTargetOf("check_documents_changes_triggering"));
		}
	};

	/**
	 * The step a workflow starts with: the one its documents discovery reports
	 * and routes from. Exactly one step of each workflow is its start step.
	 *
	 * @param workflow a standard workflow
	 * @return its start step
	 * @throws IllegalStateException if the workflow has none
	 */
	public static GStandardWorkflowStep startStepOf(GStandardWorkflow workflow) {
		for (GStandardWorkflowStep step : values()) {
			if (step.getWorkflow() == workflow && step.isWorkflowStartStep()) {
				return step;
			}
		}
		throw new IllegalStateException("The workflow " + workflow + " has no start step");
	}

	public static final GMessagingComponentRef getTargetOf(String id) {
		GStandardWorkflowStep found = valueOf(id.toUpperCase());
		return found.getTargetComponent();
	}

}
