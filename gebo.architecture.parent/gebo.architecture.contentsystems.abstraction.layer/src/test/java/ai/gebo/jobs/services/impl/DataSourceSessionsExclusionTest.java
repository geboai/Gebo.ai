/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.jobs.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.application.messaging.workflow.IWorkflowStatusHandlerRepositoryPattern;
import ai.gebo.architecture.replicator.service.IEntityReplicationService;
import ai.gebo.jobs.services.GeboJobServiceException;
import ai.gebo.jobs.services.IGGeboIngestionJobService;
import ai.gebo.jobs.services.IGeboInversionOfControlIngestionService.GConsumers;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.knowledgebase.repositories.UserMessageRepository;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.systems.abstraction.layer.ChangedContentsConsumingSessionParam;
import ai.gebo.systems.abstraction.layer.IGIOCModuleContentsDispatcher;
import ai.gebo.systems.abstraction.layer.IGIOCModuleContentsDispatcherRepositoryPattern;
import ai.gebo.systems.abstraction.layer.IGKnowledgeBaseHierarchyLookupService;

/**
 * Two sessions never read the same data source together in an instance: a publication
 * and a session its caller feeds (the folder watcher's) each register on the data
 * source as they start, refused while another one is registered, the check and the
 * registration one step. A session that ends, or that could not start, lets the next
 * one start.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
class DataSourceSessionsExclusionTest {
	private GeboIngestionManager manager;
	private IGGeboIngestionJobService reading;
	private GGeboIngestionJobQueueServiceImpl jobs;
	private GeboInversionOfControlIngestionServiceImpl handOvers;
	private GProjectEndpoint endpoint;

	@BeforeEach
	void setUp() throws Exception {
		manager = new GeboIngestionManager();
		manager.jobStatusRepository = mock(JobStatusRepository.class);
		manager.messagesRepository = mock(UserMessageRepository.class);
		manager.knowledgeBaseHierarchyLookupService = mock(IGKnowledgeBaseHierarchyLookupService.class);
		final GProject project = new GProject();
		project.setCode("project");
		project.setRootKnowledgeBaseCode("kb");
		when(manager.knowledgeBaseHierarchyLookupService.findProjectByCode(any())).thenReturn(project);
		reading = mock(IGGeboIngestionJobService.class);
		jobs = new GGeboIngestionJobQueueServiceImpl(manager, reading, mock(JobStatusRepository.class),
				mock(IWorkflowStatusHandlerRepositoryPattern.class), mock(AbstractJobStatusEmitter.class),
				mock(IEntityReplicationService.class));
		handOvers = new GeboInversionOfControlIngestionServiceImpl();
		handOvers.ingestionManager = manager;
		handOvers.iocRepositoryPattern = mock(IGIOCModuleContentsDispatcherRepositoryPattern.class);
		final IGIOCModuleContentsDispatcher dispatcher = mock(IGIOCModuleContentsDispatcher.class);
		when(handOvers.iocRepositoryPattern.findByProjectEndpoint(any())).thenReturn(dispatcher);
		when(dispatcher.dispatchContentsConsumers(any(), any(), any()))
				.thenReturn(new IGIOCModuleContentsDispatcher.Consumers(null, null, null));
		endpoint = new GProjectEndpoint();
		endpoint.setCode("source-" + System.nanoTime());
		endpoint.setParentProjectCode("project");
	}

	@AfterEach
	void tearDown() {
		manager.internalEndSession(GObjectRef.of(endpoint));
	}

	private boolean running() {
		return manager.isJobRunning(GObjectRef.of(endpoint));
	}

	@Test
	void aPublicationIsRefusedWhileAHandOverRuns() throws Exception {
		final GConsumers handOver = handOvers.getConsumer(endpoint, new ChangedContentsConsumingSessionParam());
		assertTrue(running(), "the hand-over is a session of the data source");

		assertThrows(GeboJobServiceException.class, () -> jobs.createNewAsyncJob(endpoint, null, "STANDARD", "INGESTION", null));
		assertThrows(GeboJobServiceException.class, () -> jobs.executeSyncJob(endpoint, null, "STANDARD", "INGESTION", null));

		handOver.end();
		assertFalse(running(), "ended with its consumers");
		assertNotNull(jobs.createNewAsyncJob(endpoint, null, "STANDARD", "INGESTION", null),
				"a publication starts once the hand-over ended");
	}

	@Test
	void aHandOverIsRefusedWhileAPublicationRuns() throws Exception {
		// the reading is not run here: the publication stays registered as running
		final GJobStatus publication = jobs.createNewAsyncJob(endpoint, null, "STANDARD", "INGESTION", null);
		assertNotNull(publication);
		assertTrue(running(), "registered as it is created, before its reading starts");

		assertThrows(GeboJobServiceException.class,
				() -> handOvers.getConsumer(endpoint, new ChangedContentsConsumingSessionParam()));
		assertThrows(GeboJobServiceException.class, () -> jobs.createNewAsyncJob(endpoint, null, "STANDARD", "INGESTION", null),
				"nor does a second publication start");

		manager.internalEndSession(GObjectRef.of(endpoint));
		final GConsumers handOver = handOvers.getConsumer(endpoint, new ChangedContentsConsumingSessionParam());
		handOver.end();
		handOver.end();
		assertFalse(running(), "ending twice ends once");
	}

	@Test
	void aPublicationThatCouldNotStartLetsTheNextOneStart() throws Exception {
		doThrow(new GeboJobServiceException("no thread")).when(reading).completeAsyncJob(any(), any());

		assertThrows(GeboJobServiceException.class, () -> jobs.createNewAsyncJob(endpoint, null, "STANDARD", "INGESTION", null));

		assertFalse(running(), "its session ended");
	}

	@Test
	void ofSessionsStartingTogetherOneStarts() throws Exception {
		final int together = 8;
		final ExecutorService threads = Executors.newFixedThreadPool(together);
		try {
			final CountDownLatch start = new CountDownLatch(1);
			final List<Future<Boolean>> started = new ArrayList<>();
			for (int i = 0; i < together; i++) {
				final boolean publication = i % 2 == 0;
				started.add(threads.submit(() -> {
					start.await();
					try {
						if (publication) {
							jobs.createNewAsyncJob(endpoint, null, "STANDARD", "INGESTION", null);
						} else {
							handOvers.getConsumer(endpoint, new ChangedContentsConsumingSessionParam());
						}
						return true;
					} catch (GeboJobServiceException refused) {
						return false;
					}
				}));
			}
			start.countDown();
			int starts = 0;
			for (Future<Boolean> one : started) {
				if (one.get(10, TimeUnit.SECONDS)) {
					starts++;
				}
			}
			assertEquals(1, starts, "one session starts, the others are refused");
		} finally {
			threads.shutdownNow();
		}
	}
}
