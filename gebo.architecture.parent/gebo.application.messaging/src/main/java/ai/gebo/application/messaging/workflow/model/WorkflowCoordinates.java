package ai.gebo.application.messaging.workflow.model;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * Where a message stands in a workflow: the workflow type, the workflow and the
 * step that processed it. The router forwards from these coordinates to the next
 * steps, and the step reports its status under them.
 */
@AllArgsConstructor
@Getter
@ToString
public class WorkflowCoordinates {
	private final GWorkflowType workflowType;
	private final String workflowId;
	private final String workflowStepId;

	/**
	 * The coordinates of the documents discovery of a job: the start step of the
	 * job's workflow. A job naming no workflow is an ingestion (type
	 * {@link GWorkflowType#STANDARD}, workflow {@link GStandardWorkflow#INGESTION}).
	 * A workflow that is not a standard one keeps
	 * {@link GStandardWorkflowStep#DOCUMENT_DISCOVERY} as the discovery step: its
	 * own router decides where its documents go from there.
	 *
	 * @param workflowType the job's workflow type name, null for STANDARD
	 * @param workflowId   the job's workflow id, null for INGESTION
	 * @return the coordinates the discovery of the job routes and reports with
	 */
	public static WorkflowCoordinates discoveryOf(String workflowType, String workflowId) {
		final GWorkflowType type = workflowType != null ? GWorkflowType.valueOf(workflowType) : GWorkflowType.STANDARD;
		final String id = workflowId != null ? workflowId : GStandardWorkflow.INGESTION.name();
		GStandardWorkflowStep step = GStandardWorkflowStep.DOCUMENT_DISCOVERY;
		if (type == GWorkflowType.STANDARD) {
			step = GStandardWorkflowStep.startStepOf(GStandardWorkflow.valueOf(id));
		}
		return new WorkflowCoordinates(type, id, step.name());
	}
}
