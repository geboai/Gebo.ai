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
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowStatusHandler;
import ai.gebo.application.messaging.workflow.IWorkflowStatusHandlerRepositoryPattern;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowResult;
import ai.gebo.knlowledgebase.model.jobs.ContentsBatchProcessedSummary;
import ai.gebo.knlowledgebase.model.jobs.GJobStatusItem;
import ai.gebo.knowledgebase.repositories.ContentsBatchProcessedRepository;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import lombok.AllArgsConstructor;

/**
 * AI generated comments
 * 
 * Implementation of the IGGeboScheduledSyncronizationService interface that
 * handles scheduled ingestion tasks. This singleton component manages
 * scheduling of content reading and vectorization for project endpoints, and
 * maintains job statuses in the system.
 */

@Component
@Scope("singleton")
@AllArgsConstructor
public class GWorkflowStatusDeamonServiceImpl {
	static Logger LOGGER = LoggerFactory.getLogger(GWorkflowStatusDeamonServiceImpl.class);
	private final JobStatusRepository jobStatusRepository;
	// closes a job and broadcasts its end once, whoever between this daemon and the
	// end of workflow receiver gets to it first
	private final GWorkflowJobCloser jobCloser;
	private final IWorkflowStatusHandlerRepositoryPattern workflowStatusRepoPattern;
	private final ContentsBatchProcessedRepository contentsBatchRepository;
	public static final int CHECK_JOB_STATUS_PERIOD = 1000 * 60 * 2;
	public static final int EXECUTION_TIMEOUT = 1000 * 60 * 120;
	/** How long a job that found nothing stays silent before it is closed. */
	public static final int EMPTY_JOB_SETTLING_TIME = 1000 * 60;

	@Scheduled(initialDelay = 10000, fixedRate = CHECK_JOB_STATUS_PERIOD)
	public void checkJobsStatus() {
		// closed when read: the stream holds an open cursor on the database
		try (Stream<GJobStatusItem> processingStream = jobStatusRepository.findByProcessingTrue()) {
			processingStream.forEach(status -> {
				long now = System.currentTimeMillis();
				// Every still-processing job is re-evaluated on every scheduled run, not just
				// ones started within the last CHECK_JOB_STATUS_PERIOD - that used to gate
				// entry into this block, but the batch-finished / timeout-passed checks below
				// need to keep running for as long as a job stays in "processing" state
				// (ingestion routinely takes longer than one CHECK_JOB_STATUS_PERIOD), and
				// timeoutPassed - checked against the much longer EXECUTION_TIMEOUT - could
				// never fire while gated behind the short recency window anyway.
				if (status.getStartDateTime() != null) {
					GWorkflowType wType = GWorkflowType.STANDARD;
					try {
						wType = GWorkflowType.valueOf(status.getWorkflowType());
					} catch (Throwable t) {
					}
					List<IWorkflowStatusHandler> handlers = workflowStatusRepoPattern
							.findByWorkflowsTypeAndWorkflowId(wType, status.getWorkflowId());
					if (!handlers.isEmpty()) {
						ComputedWorkflowResult measures = handlers.get(0).computeWorkflowStatus(status.getCode(),
								status.getWorkflowType(), status.getWorkflowId());
						if (measures == null) {
							// deleted after it was listed: nothing left to close, go on with the others
							return;
						}
						// a job that found only deleted documents has no input and did its work too
						boolean batchFinished = (measures.isFinished()
								&& (measures.getRootStatus().getBatchDocumentsInput() > 0
										|| handlers.get(0).deletedDocuments(measures) > 0
										|| endedWithNoContents(status, now)));
						boolean timeoutPassed = (status.getStartDateTime().getTime() + EXECUTION_TIMEOUT) <= now;
						if (batchFinished || timeoutPassed) {
							jobCloser.closeAndBroadcastEnded(status.getCode());
						}
					}
				}
			});
		}
	}

	/**
	 * Whether a finished job that found neither documents nor deletions (an empty data
	 * source, one that could not be read) has really ended. Its counters alone do not
	 * tell: they are the same while the count of a batch is still on its way, and while
	 * an ingestion is still deleting what it did not meet. So the registration, the
	 * last to speak in an ingestion that finds nothing, must have told its end, and
	 * nothing must have been told for {@link #EMPTY_JOB_SETTLING_TIME}.
	 */
	private boolean endedWithNoContents(GJobStatusItem job, long now) {
		final List<ContentsBatchProcessedSummary> steps = contentsBatchRepository.aggregateByJobId(job.getCode());
		final boolean registrationEnded = !GStandardWorkflow.INGESTION.name().equals(job.getWorkflowId())
				|| steps.stream().anyMatch(step -> step.isLastMessage()
						&& GStandardWorkflowStep.REGISTRATION.name().equalsIgnoreCase(step.getWorkflowStepId()));
		final boolean settled = !steps.isEmpty() && steps.stream().allMatch(step -> step.getTimestampMax() != null
				&& step.getTimestampMax().getTime() + EMPTY_JOB_SETTLING_TIME <= now);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Job " + job.getCode() + " found no contents, registration ended: " + registrationEnded
					+ " settled: " + settled);
		}
		return registrationEnded && settled;
	}
}
