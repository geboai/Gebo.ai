package ai.gebo.application.messaging.workflow;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.application.messaging.workflow.model.ComputedWorkflowItem;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowResult;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowStatus;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowStructure;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;

public interface IWorkflowStatusHandler {

	public String getId();

	public GWorkflowType getWorkflowType();

	public boolean handleWorkflow(String workFlowId);

	/**
	 * @return the job's status, or null when the job no longer exists (a job can be
	 *         deleted, with its endpoint or project or from the jobs log, while its
	 *         contents are still in flight)
	 */
	public ComputedWorkflowResult computeWorkflowStatus(String jobId, String workflowType, String workflowId);

	public ComputedWorkflowStructure getWorkflowStructure(String workflowType, String workflowId,
			WorkflowContext context);

	public default List<ComputedWorkflowItem> items(ComputedWorkflowItem rootStep) {
		List<ComputedWorkflowItem> data = new ArrayList<ComputedWorkflowItem>();
		if (rootStep != null) {
			data.add(rootStep);
			rootStep.getChilds().forEach(child -> {
				data.addAll(items(child));
			});
		}
		return data.stream().filter(x -> x.isEnabledStep()).toList();
	}

	/**
	 * The documents a job deleted, in every step of its workflow: an ingestion
	 * counts them on its REGISTRATION step, which deletes them.
	 *
	 * @param result the computed status of the job, may be null
	 * @return the documents deleted
	 */
	public default long deletedDocuments(ComputedWorkflowResult result) {
		if (result == null || result.getRootStatus() == null) {
			return 0;
		}
		return items(result.getRootStatus()).stream().mapToLong(ComputedWorkflowStatus::getBatchDeletedDocuments)
				.sum();
	}

	public default List<ComputedWorkflowStatus> items(ComputedWorkflowStatus rootStep) {
		List<ComputedWorkflowStatus> data = new ArrayList<ComputedWorkflowStatus>();
		if (rootStep != null) {
			data.add(rootStep);
			rootStep.getChilds().forEach(child -> {
				data.addAll(items(child));
			});
		}
		return data.stream().filter(x -> x.isEnabledStep()).toList();
	}
}
