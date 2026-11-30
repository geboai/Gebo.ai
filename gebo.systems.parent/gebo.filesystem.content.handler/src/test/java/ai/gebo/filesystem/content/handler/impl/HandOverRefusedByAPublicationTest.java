/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.filesystem.content.handler.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.filesystem.content.handler.GFilesystemChangesQueueEntry;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.filesystem.content.handler.IGFilesystemContentManagementSystemHandler;
import ai.gebo.filesystem.content.handler.repositories.FilesystemChangesQueueRepository;
import ai.gebo.jobs.services.GeboJobServiceException;
import ai.gebo.jobs.services.IGGeboIngestionJobQueueService;
import ai.gebo.jobs.services.IGeboInversionOfControlIngestionService;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.virtualfs.VFilesystemReference;

/**
 * A publication that begins between the folder watcher's look at a data source and the
 * start of its hand-over refuses the hand-over: the changes stay stored, with no
 * attempt spent, and are handed over after the publication, as when the look finds it
 * running. A hand-over that fails for another reason spends an attempt, as before.
 */
class HandOverRefusedByAPublicationTest {
	private IGGeboIngestionJobQueueService jobs;
	private IGeboInversionOfControlIngestionService handOvers;
	private FilesystemChangesQueueRepository stored;
	private GFilesystemChangesHandlingService service;
	private GFilesystemProjectEndpoint endpoint;

	@BeforeEach
	void setUp(@TempDir Path folder) throws Exception {
		jobs = mock(IGGeboIngestionJobQueueService.class);
		handOvers = mock(IGeboInversionOfControlIngestionService.class);
		stored = mock(FilesystemChangesQueueRepository.class);
		final IGRuntimeBinder binder = mock(IGRuntimeBinder.class);
		when(binder.getImplementationOf(IGGeboIngestionJobQueueService.class)).thenReturn(jobs);
		when(binder.getImplementationOf(IGeboInversionOfControlIngestionService.class)).thenReturn(handOvers);
		when(binder.getImplementationOf(FilesystemChangesQueueRepository.class)).thenReturn(stored);
		when(binder.getImplementationOf(IGFilesystemContentManagementSystemHandler.class))
				.thenReturn(mock(IGFilesystemContentManagementSystemHandler.class));
		service = new GFilesystemChangesHandlingService(binder, 1, 1, 0);
		endpoint = new GFilesystemProjectEndpoint();
		endpoint.setCode("followed");
		endpoint.setPublished(true);
		endpoint.setPath(List.of(VFilesystemReference.from(folder)));
		final GFilesystemChangesQueueEntry entry = new GFilesystemChangesQueueEntry();
		entry.setEndpointCode("followed");
		entry.setFolder(folder.toString());
		entry.setDetectedAt(new Date(System.currentTimeMillis() - 60_000l));
		entry.setAdded(new ArrayList<String>(List.of("new.txt")));
		when(stored.findByEndpointCodeOrderByDetectedAtAscPartAsc("followed")).thenReturn(List.of(entry));
		when(handOvers.getConsumer(any(), any())).thenThrow(new GeboJobServiceException("Already running sync"));
	}

	@Test
	void theChangesWaitForAPublicationThatBeganAfterTheLook() throws Exception {
		// not running at the look, running when the hand-over is refused
		when(jobs.isRunningSyncJob(any(GProjectEndpoint.class))).thenReturn(false, true);

		service.visit(endpoint);

		verify(stored, never()).saveAll(anyList());
		verify(stored, never()).deleteAll(anyList());
	}

	@Test
	void aHandOverThatFailsOtherwiseSpendsAnAttempt() throws Exception {
		when(jobs.isRunningSyncJob(any(GProjectEndpoint.class))).thenReturn(false);

		service.visit(endpoint);

		verify(stored).saveAll(anyList());
		verify(stored, never()).deleteAll(anyList());
	}
}
