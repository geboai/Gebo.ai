package ai.gebo.workflows.compute.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowStatusHandlerRepositoryPattern;
import ai.gebo.application.messaging.workflow.IWorkflowStepEnabledHandlerRepositoryPattern;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowResult;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.jobs.ContentsBatchProcessedSummary;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.jobs.GJobStatusItem;
import ai.gebo.knowledgebase.repositories.ContentsBatchProcessedRepository;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;

/**
 * A job that finds nothing, its data source empty or unreadable, is closed by the
 * status daemon once its registration told its end and nothing was told for a while:
 * it used to stay processing until its timeout, two hours. The status is computed by
 * the real handler from the counters of the steps.
 */
class EmptyJobClosedTest {

	private static final String TYPE = GWorkflowType.STANDARD.name();
	private static final String JOB = "empty-job";
	private static final long SETTLED = GWorkflowStatusDeamonServiceImpl.EMPTY_JOB_SETTLING_TIME + 1000l;

	private final ContentsBatchProcessedRepository batches = mock(ContentsBatchProcessedRepository.class);
	private final GWorkflowJobCloser closer = mock(GWorkflowJobCloser.class);

	/** The counters of a step, its last count told {@code age} milliseconds ago. */
	private static ContentsBatchProcessedSummary step(GStandardWorkflowStep step, long input, long processed,
			long sent, long errors, long deleted, boolean lastMessage, long age) {
		final ContentsBatchProcessedSummary summary = mock(ContentsBatchProcessedSummary.class);
		when(summary.getWorkflowStepId()).thenReturn(step.name());
		when(summary.getBatchDocumentsInput()).thenReturn(input);
		when(summary.getBatchDocumentsProcessed()).thenReturn(processed);
		when(summary.getBatchSentToNextStep()).thenReturn(sent);
		when(summary.getBatchDocumentsProcessingErrors()).thenReturn(errors);
		when(summary.getBatchDeletedDocuments()).thenReturn(deleted);
		when(summary.isLastMessage()).thenReturn(lastMessage);
		when(summary.getTimestampMax()).thenReturn(new Date(System.currentTimeMillis() - age));
		return summary;
	}

	/** An empty folder: the folder itself is found and registered, no document. */
	private static ContentsBatchProcessedSummary emptyDiscovery(long age) {
		return step(GStandardWorkflowStep.DOCUMENT_DISCOVERY, 0, 0, 1, 0, 0, true, age);
	}

	private static ContentsBatchProcessedSummary registration(boolean ended, long age) {
		return step(GStandardWorkflowStep.REGISTRATION, 1, 1, 0, 0, 0, ended, age);
	}

	private GStandardWorkflowStatusHandlerImpl handler() throws Exception {
		final IGRuntimeBinder binder = mock(IGRuntimeBinder.class);
		final IWorkflowStepEnabledHandlerRepositoryPattern enabled = mock(
				IWorkflowStepEnabledHandlerRepositoryPattern.class);
		when(binder.getImplementationOf(IWorkflowStepEnabledHandlerRepositoryPattern.class)).thenReturn(enabled);
		final IGPersistentObjectManager persistence = mock(IGPersistentObjectManager.class);
		when(persistence.findById(GJobStatus.class, JOB)).thenReturn(new GJobStatus());
		return new GStandardWorkflowStatusHandlerImpl(batches, binder, enabled, persistence);
	}

	/** A round of the daemon on the job, started {@code startedAgo} milliseconds ago. */
	private void daemonRound(GStandardWorkflow workflow, long startedAgo, ContentsBatchProcessedSummary... steps)
			throws Exception {
		when(batches.aggregateByJobId(JOB)).thenReturn(List.of(steps));
		final GStandardWorkflowStatusHandlerImpl handler = handler();
		final IWorkflowStatusHandlerRepositoryPattern handlers = mock(IWorkflowStatusHandlerRepositoryPattern.class);
		when(handlers.findByWorkflowsTypeAndWorkflowId(GWorkflowType.STANDARD, workflow.name()))
				.thenReturn(List.of(handler));
		final GJobStatusItem job = mock(GJobStatusItem.class);
		when(job.getCode()).thenReturn(JOB);
		when(job.getStartDateTime()).thenReturn(new Date(System.currentTimeMillis() - startedAgo));
		when(job.getWorkflowType()).thenReturn(TYPE);
		when(job.getWorkflowId()).thenReturn(workflow.name());
		final JobStatusRepository jobs = mock(JobStatusRepository.class);
		when(jobs.findByProcessingTrue()).thenReturn(Stream.of(job));
		new GWorkflowStatusDeamonServiceImpl(jobs, closer, handlers, batches).checkJobsStatus();
	}

	@Test
	void theCountersOfAnEmptyDataSourceComputeFinished() throws Exception {
		final List<ContentsBatchProcessedSummary> steps = List.of(emptyDiscovery(SETTLED),
				registration(true, SETTLED));
		when(batches.aggregateByJobId(JOB)).thenReturn(steps);

		final ComputedWorkflowResult status = handler().computeWorkflowStatus(JOB, TYPE,
				GStandardWorkflow.INGESTION.name());

		assertTrue(status.isFinished());
		assertEquals(0, status.getRootStatus().getBatchDocumentsInput());
	}

	@Test
	void anEmptyJobIsClosedOnceSettled() throws Exception {
		daemonRound(GStandardWorkflow.INGESTION, SETTLED, emptyDiscovery(SETTLED), registration(true, SETTLED));

		verify(closer).closeAndBroadcastEnded(JOB);
	}

	@Test
	void aJobThatCouldNotReadItsDataSourceIsClosedToo() throws Exception {
		daemonRound(GStandardWorkflow.INGESTION, SETTLED,
				step(GStandardWorkflowStep.DOCUMENT_DISCOVERY, 0, 0, 0, 1, 0, true, SETTLED),
				step(GStandardWorkflowStep.REGISTRATION, 0, 0, 0, 0, 0, true, SETTLED));

		verify(closer).closeAndBroadcastEnded(JOB);
	}

	@Test
	void anEmptyJobThatHasJustSpokenIsNotClosedYet() throws Exception {
		daemonRound(GStandardWorkflow.INGESTION, SETTLED, emptyDiscovery(SETTLED), registration(true, 1000l));

		verify(closer, never()).closeAndBroadcastEnded(any());
	}

	@Test
	void anIngestionStillDeletingWhatItDidNotMeetIsNotClosed() throws Exception {
		// the check of the deletions can take longer than the settling time
		daemonRound(GStandardWorkflow.INGESTION, 10 * SETTLED, emptyDiscovery(5 * SETTLED),
				registration(false, 5 * SETTLED));

		verify(closer, never()).closeAndBroadcastEnded(any());
	}

	@Test
	void aJobWhoseReadingHasNotEndedIsNotClosed() throws Exception {
		daemonRound(GStandardWorkflow.INGESTION, 10 * SETTLED,
				step(GStandardWorkflowStep.DOCUMENT_DISCOVERY, 0, 0, 1, 0, 0, false, 5 * SETTLED),
				registration(true, 5 * SETTLED));

		verify(closer, never()).closeAndBroadcastEnded(any());
	}

	@Test
	void theTimeoutStillClosesAJobThatNeverEnds() throws Exception {
		daemonRound(GStandardWorkflow.INGESTION, GWorkflowStatusDeamonServiceImpl.EXECUTION_TIMEOUT + 1000l,
				step(GStandardWorkflowStep.DOCUMENT_DISCOVERY, 0, 0, 1, 0, 0, false, SETTLED));

		verify(closer).closeAndBroadcastEnded(JOB);
	}

	@Test
	void aChangesCheckThatFoundNothingIsClosed() throws Exception {
		// it registers nothing: it has no registration to wait for
		daemonRound(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES, SETTLED,
				step(GStandardWorkflowStep.CHECK_DOCUMENTS_CHANGES_DISCOVERY, 0, 0, 0, 0, 0, true, SETTLED));

		verify(closer).closeAndBroadcastEnded(JOB);
	}

	@Test
	void documentsAndDeletionsCloseTheJobWithoutSettling() throws Exception {
		daemonRound(GStandardWorkflow.INGESTION, 1000l, emptyDiscovery(10l),
				step(GStandardWorkflowStep.REGISTRATION, 1, 1, 0, 0, 2, true, 10l));

		verify(closer).closeAndBroadcastEnded(JOB);
	}
}
