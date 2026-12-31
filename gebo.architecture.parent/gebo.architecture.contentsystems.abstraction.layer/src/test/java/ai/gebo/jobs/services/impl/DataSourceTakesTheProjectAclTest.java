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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.knowledgebase.repositories.UserMessageRepository;
import ai.gebo.systems.abstraction.layer.IGKnowledgeBaseHierarchyLookupService;

/**
 * As an ingestion starts, a data source that inherits takes the ACL its project
 * has now, whoever starts it: the contents about to be read take it in turn.
 */
class DataSourceTakesTheProjectAclTest {
	private GeboIngestionManager manager;
	private GProjectEndpoint stored;
	private GProjectEndpoint asked;

	@BeforeEach
	void setUp() throws Exception {
		manager = new GeboIngestionManager();
		manager.jobStatusRepository = mock(JobStatusRepository.class);
		manager.messagesRepository = mock(UserMessageRepository.class);
		manager.persistentObjectManager = mock(IGPersistentObjectManager.class);
		manager.aclLifecycle = mock(IGAclLifecycle.class);
		manager.knowledgeBaseHierarchyLookupService = mock(IGKnowledgeBaseHierarchyLookupService.class);
		final GProject project = new GProject();
		project.setCode("project");
		project.setRootKnowledgeBaseCode("kb");
		when(manager.knowledgeBaseHierarchyLookupService.findProjectByCode(any())).thenReturn(project);
		stored = source();
		asked = source();
		when(manager.persistentObjectManager.findByReference(any(), eq(GProjectEndpoint.class))).thenReturn(stored);
	}

	private static GProjectEndpoint source() {
		final GProjectEndpoint endpoint = new GProjectEndpoint();
		endpoint.setCode("source");
		endpoint.setParentProjectCode("project");
		endpoint.setAclAliases(List.of(1));
		endpoint.setAclInherited(true);
		return endpoint;
	}

	private void theProjectAclIs(List<Integer> aliases) {
		doAnswer(call -> {
			call.<IAclGrantedResource>getArgument(0).setAclAliases(aliases);
			return null;
		}).when(manager.aclLifecycle).beforeUpdate(any(), any());
	}

	private void start() throws GeboPersistenceException {
		manager.internalCreateContentsExtractionAndVectorizationStatus(asked, "STANDARD", "INGESTION", null, null);
	}

	@Test
	void aChangedProjectAclIsStoredAndHandedToTheReading() throws Exception {
		theProjectAclIs(List.of(2));

		start();

		verify(manager.persistentObjectManager).update(stored);
		assertEquals(List.of(2), stored.getAclAliases());
		assertEquals(List.of(2), asked.getAclAliases(), "a session its caller feeds reads with the caller's instance");
	}

	@Test
	void anUnchangedAclStoresNothing() throws Exception {
		theProjectAclIs(List.of(1));

		start();

		verify(manager.persistentObjectManager, never()).update(any());
	}

	@Test
	void aProjectThatCannotBeReadStartsNothing() throws Exception {
		doThrow(new IllegalStateException("down")).when(manager.aclLifecycle).beforeUpdate(any(), any());

		assertThrows(GeboPersistenceException.class, this::start);

		verify(manager.jobStatusRepository, never()).save(any());
	}
}
