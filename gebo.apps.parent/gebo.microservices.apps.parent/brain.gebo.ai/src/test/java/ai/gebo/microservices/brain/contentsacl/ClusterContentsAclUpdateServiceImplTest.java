/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.aclupdate.ContentsAclUpdateConfig;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateState;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.core.contents.security.services.impl.KnowledgeContentAclPolicy;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.microservices.topology.GeboDataSourceHandlerModules;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;

/** Brain divides an update among the content services and tells it as one. */
class ClusterContentsAclUpdateServiceImplTest {
	private static final Duration PATIENCE = Duration.ofSeconds(30);

	/** A content service with some contents to update, one more at each question. */
	private class Service {
		private final String name;
		private final int total;
		private int done = 0;
		private ContentsAclUpdateState state = ContentsAclUpdateState.RUNNING;
		private RuntimeException failure = null;
		private boolean restarted = false;

		private Service(String name, int total) {
			this.name = name;
			this.total = total;
			services.put(name, this);
		}

		private synchronized ContentsAclUpdatePartProgress progress() {
			if (failure != null) {
				throw failure;
			}
			if (restarted) {
				return null;
			}
			final ContentsAclUpdateProgress progress = new ContentsAclUpdateProgress();
			progress.setJobId("part of " + name);
			progress.setTotal(total);
			progress.setDone(state == ContentsAclUpdateState.RESTORED ? 0 : done);
			progress.setRestored(state == ContentsAclUpdateState.RESTORED ? done : 0);
			progress.setState(state);
			progress.setDataSources(1);
			return new ContentsAclUpdatePartProgress(progress, done == total);
		}
	}

	private final Map<String, Service> services = new LinkedHashMap<>();
	private final IGPersistentObjectManager persistence = mock(IGPersistentObjectManager.class);
	private final KnowledgeContentAclPolicy hierarchy = mock(KnowledgeContentAclPolicy.class);
	private final ContentsAclUpdatePartsClient client = mock(ContentsAclUpdatePartsClient.class);
	private final ContentsAclUpdateConfig config = new ContentsAclUpdateConfig();
	private final List<ContentsAclUpdateScope> scopes = new ArrayList<>();
	private final ClusterContentsAclUpdateServiceImpl update = new ClusterContentsAclUpdateServiceImpl(persistence,
			hierarchy, new GeboDataSourceHandlerModules(Map.of("a.JiraEndpoint", "jira-module")), client, config);

	private static GProject project(String code) {
		final GProject project = new GProject();
		project.setCode(code);
		return project;
	}

	private static GObjectRef<GBaseObject> ref(String className, String code) {
		final GObjectRef<GBaseObject> reference = new GObjectRef<>();
		reference.setClassName(className);
		reference.setCode(code);
		return reference;
	}

	private static GObjectRef<GBaseObject> knowledgeBase() {
		return ref(GKnowledgeBase.class.getName(), "kb");
	}

	@BeforeEach
	void setUp() throws Exception {
		final GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode("kb");
		final GProject parent = project("parent"), child = project("child"), alone = project("alone");
		when(persistence.findByReference(any(), any())).thenReturn(knowledgeBase);
		when(hierarchy.supports(any())).thenReturn(true);
		doReturn(List.of(parent, alone)).when(hierarchy).childrenOf(knowledgeBase);
		doReturn(List.of(child)).when(hierarchy).childrenOf(parent);
		when(client.contentServices()).thenAnswer(x -> List.copyOf(services.keySet()));
		when(client.contentServiceOf("jira-module")).thenReturn("jira");
		when(client.start(anyString(), any())).thenAnswer(x -> {
			scopes.add(x.getArgument(1));
			return services.get(x.<String>getArgument(0)).progress();
		});
		when(client.getProgress(anyString(), anyString())).thenAnswer(x -> {
			final Service service = services.get(x.<String>getArgument(0));
			synchronized (service) {
				service.done = Math.min(service.total, service.done + 1);
			}
			return service.progress();
		});
		when(client.complete(anyString(), anyString()))
				.thenAnswer(x -> ended(x.getArgument(0), ContentsAclUpdateState.COMPLETED));
		when(client.stop(anyString(), anyString(), anyBoolean())).thenAnswer(x -> ended(x.getArgument(0),
				x.<Boolean>getArgument(2) ? ContentsAclUpdateState.RESTORED : ContentsAclUpdateState.STOPPED));
	}

	private ContentsAclUpdatePartProgress ended(String name, ContentsAclUpdateState state) {
		services.get(name).state = state;
		return services.get(name).progress();
	}

	@Test
	void everyContentServiceDoesItsPartOnAllTheProjectsAndTheyEndTogether() throws Exception {
		new Service("filesystem", 1);
		new Service("jira", 3);

		final String jobId = update.start(knowledgeBase()).getJobId();
		final List<ContentsAclUpdateProgress> told = update.getProgress(jobId).collectList().block(PATIENCE);

		assertEquals(List.of("parent", "child", "alone"), scopes.get(0).getProjectCodes());
		assertEquals(2, scopes.size());
		final ContentsAclUpdateProgress last = told.get(told.size() - 1);
		assertTrue(told.stream().limit(told.size() - 1).allMatch(x -> !x.isLastMessage()));
		assertTrue(last.isLastMessage());
		assertEquals(jobId, last.getJobId());
		assertEquals(ContentsAclUpdateState.COMPLETED, last.getState());
		assertEquals(4, last.getTotal());
		assertEquals(4, last.getDone());
		assertEquals(2, last.getDataSources());
	}

	@Test
	void aStopRestoresAlsoTheServiceThatWasDoneBefore() throws Exception {
		final Service filesystem = new Service("filesystem", 1);
		new Service("jira", 1000);
		final String jobId = update.start(knowledgeBase()).getJobId();
		update.getProgress(jobId).filter(x -> x.getDone() >= 3).blockFirst(PATIENCE);
		assertEquals(1, filesystem.done);
		verify(client, never()).complete(anyString(), anyString());

		assertEquals(ContentsAclUpdateState.STOPPING, update.stop(jobId, true).getState());

		final ContentsAclUpdateProgress last = update.getProgress(jobId).blockLast(PATIENCE);
		assertEquals(ContentsAclUpdateState.RESTORED, last.getState());
		assertEquals(0, last.getDone());
		assertEquals(ContentsAclUpdateState.RESTORED, filesystem.state);
	}

	@Test
	void aDataSourceIsUpdatedByTheServiceThatKeepsIt() throws Exception {
		new Service("filesystem", 1);
		new Service("jira", 1);

		update.getProgress(update.start(ref("a.JiraEndpoint", "issues")).getJobId()).blockLast(PATIENCE);

		assertEquals(1, scopes.size());
		assertEquals("issues", scopes.get(0).getDataSource().getCode());
		verify(client, never()).start(org.mockito.ArgumentMatchers.eq("filesystem"), any());
	}

	@Test
	void theStatusIsTheSumAndTellsTheUpdateRunning() throws Exception {
		new Service("filesystem", 1000);
		new Service("jira", 1000);
		new Service("down", 1);
		when(client.getStatus(anyString(), any())).thenAnswer(x -> {
			final String name = x.getArgument(0);
			if (name.equals("down")) {
				throw new IllegalArgumentException("no answer");
			}
			final ContentsAclUpdateStatus one = new ContentsAclUpdateStatus();
			one.setDataSources(2);
			one.setRunningJobId(name.equals("jira") ? "part of jira" : null);
			return one;
		});
		final String jobId = update.start(knowledgeBase()).getJobId();

		final ContentsAclUpdateStatus status = update.getStatus(knowledgeBase());

		assertTrue(status.isUpdateNeeded());
		assertEquals(4, status.getDataSources());
		assertEquals(jobId, status.getRunningJobId());
		update.stop(jobId, false);
		assertEquals(ContentsAclUpdateState.STOPPED, update.getProgress(jobId).blockLast(PATIENCE).getState());
	}

	@Test
	void aRefusedPartUndoesTheOthers() {
		new Service("filesystem", 5);
		new Service("jira", 5).failure = new IllegalStateException("being updated already");

		final IllegalStateException refused = assertThrows(IllegalStateException.class,
				() -> update.start(knowledgeBase()));

		assertEquals("being updated already", refused.getMessage());
		verify(client).stop("filesystem", "part of filesystem", true);
	}

	@Test
	void aServiceThatRestartedOrDidNotStartIsToldAndTheOthersGoOn() throws Exception {
		new Service("filesystem", 3);
		final Service jira = new Service("jira", 1000);
		new Service("down", 1).failure = new IllegalArgumentException("no answer");
		final String jobId = update.start(knowledgeBase()).getJobId();
		jira.restarted = true;

		final ContentsAclUpdateProgress last = update.getProgress(jobId).blockLast(PATIENCE);

		assertEquals(ContentsAclUpdateState.FAILED, last.getState());
		assertEquals(ContentsAclUpdateState.COMPLETED, services.get("filesystem").state);
		assertNotNull(last.getErrorMessage());
	}
}
