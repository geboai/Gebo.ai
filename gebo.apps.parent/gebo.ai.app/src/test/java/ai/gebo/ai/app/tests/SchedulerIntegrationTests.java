/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.filesystem.content.handler.GFilesystemContentManagementSystem;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.filesystem.content.handler.IGFilesystemContentManagementSystemHandler;
import ai.gebo.filesystem.content.handler.controllers.FileSystemsController;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.scheduling.ReindexingFrequency;
import ai.gebo.knlowledgebase.model.scheduling.ReindexingProgrammedTable;
import ai.gebo.knlowledgebase.model.scheduling.ReindexingTime;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.workflows.compute.model.JobSummary;

/**
 * End-to-end proof that the centralized publish scheduler
 * (gebo.architecture.scheduling's AbstractCentralSchedulingService, the
 * MonolithicCentralSchedulingService flavor here) actually fires a job: a
 * project endpoint is programmed with a single one-shot run ~2 minutes in the
 * future (not launched directly), then the test waits for the scheduler's own
 * {@code @Scheduled} tick to dispatch it - proving the whole message chain
 * (controller -> GRescheduleProjectEndpointMessagePayload -> central
 * scheduler -> PublishProjectEndpointMessagePayload -> FilesystemJobLaunchManager)
 * works, not just that a job can be launched synchronously.
 * <p>
 * The endpoint is a filesystem one over a test resource file, like the other
 * ingestion tests: no network source that could fail the test for reasons
 * unrelated to the scheduler.
 */
public class SchedulerIntegrationTests extends AbstractBaseTestLLmsIntegrationTests {

	@Autowired
	private FileSystemsController fileSystemsController;

	@Autowired
	private IGFilesystemContentManagementSystemHandler filesystemHandler;

	@Test
	public void scheduledPublishIsLaunchedByCentralScheduler() throws InstantiationException, IllegalAccessException,
			GeboPersistenceException, GeboContentHandlerSystemException, IOException, InterruptedException {
		LOGGER.info("Start scheduled publish test");

		GFilesystemProjectEndpoint endpoint = createAndPersist("scheduler test filesystem data",
				GFilesystemProjectEndpoint.class);
		GFilesystemContentManagementSystem system = filesystemHandler.getSystem(endpoint);
		String baseFolder = localFolderDiscoveryService.getLocalPersistentFolder(system, endpoint);
		Files.createDirectories(Path.of(baseFolder));
		copyResource(TEST_001_DOCX_FILE, baseFolder);
		endpoint.setPath(List.of(VFilesystemReference.from(Path.of(baseFolder))));
		endpoint.setPublished(true);
		endpoint.setSynchPeriodically(true);

		long scheduledAt = System.currentTimeMillis() + Duration.ofMinutes(2).toMillis();
		ReindexingTime time = new ReindexingTime();
		time.setCreatedTime(System.currentTimeMillis());
		time.setTimeComponent(List.of(scheduledAt));
		ReindexingProgrammedTable table = new ReindexingProgrammedTable();
		table.setFrequency(ReindexingFrequency.DATES);
		table.setTimes(List.of(time));
		endpoint.setProgrammedTables(List.of(table));

		// Goes through the controller (not persistentObjectManager.update directly)
		// so GAbstractSystemsArchitectureController.processReschedule actually sends
		// the GRescheduleProjectEndpointMessagePayload to the central scheduler.
		endpoint = fileSystemsController.updateFilesystemEndpoint(endpoint);

		LOGGER.info("Endpoint " + endpoint.getCode() + " scheduled for " + scheduledAt
				+ " - waiting for the central scheduler to dispatch it");

		// The run is ~2 minutes out and the scheduler ticks every 60s, so give it
		// comfortable room either side rather than polling from the very start.
		Thread.sleep(Duration.ofSeconds(90).toMillis());

		List<GJobStatus> launched = List.of();
		int nCycles = 0;
		int NMAXCYCLES = 10;
		do {
			launched = statusRepo
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(endpoint.getClass().getName(),
							endpoint.getCode())
					.toList();
			LOGGER.info("On cycle=>" + nCycles + " jobs launched for endpoint so far:" + launched.size());
			if (!launched.isEmpty()) {
				break;
			}
			Thread.sleep(Duration.ofSeconds(20).toMillis());
			nCycles++;
		} while (nCycles < NMAXCYCLES);

		assertTrue(!launched.isEmpty(),
				"The central scheduler must have dispatched a publish for the scheduled endpoint by now");

		// the steps after the reading take the document in batches, some seconds later
		final String jobCode = launched.get(0).getCode();
		final long until = System.currentTimeMillis() + Duration.ofMinutes(3).toMillis();
		JobSummary summary = workflowStatsService.getJobSummary(jobCode);
		while (!(summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished())
				&& System.currentTimeMillis() < until) {
			Thread.sleep(1000);
			summary = workflowStatsService.getJobSummary(jobCode);
		}
		assertTrue(summary.getWorkflowStatus() != null && summary.getWorkflowStatus().isFinished(),
				"The publish the scheduler launched must come to its end");

		cleanPersistent(endpoint);
		LOGGER.info("End scheduled publish test");
	}
}
