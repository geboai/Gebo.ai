package ai.gebo.jobs.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload;
import ai.gebo.core.messages.GDataSourceToPollNotFoundPayload;
import ai.gebo.core.messages.PublishProjectEndpointAckMessagePayload;
import ai.gebo.jobs.services.GeboJobServiceException;
import ai.gebo.jobs.services.IGGeboIngestionJobQueueService;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.model.base.GObjectRef;

/**
 * A poll of a changes subscription starts, on its data source, a job of the
 * CHECK_DOCUMENTS_CHANGES workflow with the subscription's correlation id, and
 * acknowledges it to the sender; a data source already running a job skips the
 * poll.
 */
class ChangesPollJobLaunchTest {
	/** The date from which the subscription notifies the changes. */
	private static final Date GUARD = new Date(1_000_000l);
	private static final String SENDER_MODULE = GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_MODULE;
	private static final String SENDER_COMPONENT = GStandardModulesConstraints.CONTENT_CHANGES_NOTIFICATION_COMPONENT;

	private IGGeboIngestionJobQueueService jobs;
	private IGPersistentObjectManager persistence;
	private IGMessageBroker broker;
	private MonolithicJobLaunchManager launcher;
	private GProjectEndpoint endpoint;

	@BeforeEach
	void setUp() throws Exception {
		jobs = mock(IGGeboIngestionJobQueueService.class);
		persistence = mock(IGPersistentObjectManager.class);
		broker = mock(IGMessageBroker.class);
		launcher = new MonolithicJobLaunchManager(jobs, persistence, broker, mock(JobStatusRepository.class));
		endpoint = new GProjectEndpoint();
		endpoint.setCode("ds1");
		when(persistence.findById(GProjectEndpoint.class, "ds1")).thenReturn(endpoint);
	}

	private GMessageEnvelope<GDataSourceChangesPollingRequestPayload> poll(String correlationId) {
		GDataSourceChangesPollingRequestPayload payload = new GDataSourceChangesPollingRequestPayload();
		GObjectRef<GProjectEndpoint> dataSource = new GObjectRef<GProjectEndpoint>();
		dataSource.setClassName(GProjectEndpoint.class.getName());
		dataSource.setCode("ds1");
		payload.setDataSource(dataSource);
		payload.setCorrelationId(correlationId);
		payload.setMinimumModificationTimestamp(GUARD);
		GMessageEnvelope<GDataSourceChangesPollingRequestPayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(payload);
		envelope.setSourceModule(SENDER_MODULE);
		envelope.setSourceComponent(SENDER_COMPONENT);
		// whatever the envelope says, a poll starts a changes check
		envelope.setWorkflowType(GWorkflowType.STANDARD);
		envelope.setWorkflowId(GStandardWorkflow.INGESTION.name());
		return envelope;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Test
	void aPollStartsAChangesCheckJobWithItsCorrelationIdAndAcknowledgesIt() throws Exception {
		GJobStatus job = new GJobStatus();
		job.setCode("job-1");
		job.setStartDateTime(new Date());
		when(jobs.createNewAsyncJob(eq(endpoint), isNull(), eq(GWorkflowType.STANDARD.name()),
				eq(GStandardWorkflow.CHECK_DOCUMENTS_CHANGES.name()), eq("sub-1"), eq(GUARD))).thenReturn(job);

		launcher.accept(poll("sub-1"));

		ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker).accept(sent.capture());
		assertThat(sent.getValue().getTargetModule()).isEqualTo(SENDER_MODULE);
		assertThat(sent.getValue().getTargetComponent()).isEqualTo(SENDER_COMPONENT);
		PublishProjectEndpointAckMessagePayload ack = (PublishProjectEndpointAckMessagePayload) sent.getValue()
				.getPayload();
		assertThat(ack.getJobId()).isEqualTo("job-1");
		assertThat(ack.getCorrelationId()).isEqualTo("sub-1");
	}

	@Test
	void aDataSourceRunningAJobSkipsThePoll() throws Exception {
		when(jobs.isRunningSyncJob(endpoint)).thenReturn(true);

		launcher.accept(poll("sub-1"));

		verify(jobs, never()).createNewAsyncJob(any(), any(), any(), any(), any(), any());
		verify(broker, never()).accept(any());
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Test
	void aDataSourceNotFoundIsToldToTheSender() throws Exception {
		when(persistence.findById(GProjectEndpoint.class, "ds1")).thenReturn(null);

		launcher.accept(poll("sub-1"));

		ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker).accept(sent.capture());
		assertThat(sent.getValue().getTargetModule()).isEqualTo(SENDER_MODULE);
		GDataSourceToPollNotFoundPayload notFound = (GDataSourceToPollNotFoundPayload) sent.getValue().getPayload();
		assertThat(notFound.getCorrelationId()).isEqualTo("sub-1");
		assertThat(launcher.getEmittedPayloadTypes()).contains(GDataSourceToPollNotFoundPayload.class.getName());
	}

	@Test
	void aJobStartedMeanwhileSkipsThePollWithNoAck() throws Exception {
		when(jobs.createNewAsyncJob(any(), any(), any(), any(), any(), any()))
				.thenThrow(new GeboJobServiceException("Already running sync on ds1"));

		launcher.accept(poll("sub-1"));

		verify(broker, never()).accept(any());
	}

	@Test
	void aPollWithNoCorrelationIdStartsNothing() throws Exception {
		launcher.accept(poll(null));

		verify(jobs, never()).createNewAsyncJob(any(), any(), any(), any(), any(), any());
		verify(broker, never()).accept(any());
	}

	@Test
	void theLauncherAcceptsThePollPayload() {
		assertThat(launcher.getAcceptedPayloadTypes()).contains(GDataSourceChangesPollingRequestPayload.class.getName());
	}
}
