/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.core.contents.security.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.KnowledgeBaseRepository;
import ai.gebo.knowledgebase.repositories.ProjectRepository;
import ai.gebo.systems.abstraction.layer.IGKnowledgeBaseHierarchyLookupService;

/**
 * The parent a data source and a project take their ACL from: the one stored by
 * this service, else the one the service that owns it answers. An owner that does
 * not answer is an error, not a missing parent.
 */
@SuppressWarnings("unchecked")
class KnowledgeContentAclPolicyTest {
	private final KnowledgeBaseRepository knowledgeBases = mock(KnowledgeBaseRepository.class);
	private final ProjectRepository projects = mock(ProjectRepository.class);
	private final IGKnowledgeBaseHierarchyLookupService owner = mock(IGKnowledgeBaseHierarchyLookupService.class);
	private final ObjectProvider<IGKnowledgeBaseHierarchyLookupService> hierarchy = mock(ObjectProvider.class);
	private KnowledgeContentAclPolicy policy;
	private GProject project;
	private GProjectEndpoint source;

	@BeforeEach
	void setUp() {
		when(hierarchy.getIfAvailable()).thenReturn(owner);
		when(projects.findById(any())).thenReturn(Optional.empty());
		when(knowledgeBases.findById(any())).thenReturn(Optional.empty());
		final ObjectProvider<IGPersistentObjectManager> persistence = mock(ObjectProvider.class);
		policy = new KnowledgeContentAclPolicy(knowledgeBases, projects, persistence, hierarchy);
		project = new GProject();
		project.setCode("project");
		project.setRootKnowledgeBaseCode("kb");
		project.setAclAliases(List.of(7));
		source = new GProjectEndpoint();
		source.setCode("source");
		source.setParentProjectCode("project");
	}

	@Test
	void aProjectStoredHereIsNotAskedToAnotherService() throws Exception {
		when(projects.findById("project")).thenReturn(Optional.of(project));

		assertSame(project, policy.parentOf(source));

		verify(owner, never()).readProjectByCode(any());
	}

	@Test
	void aProjectStoredElsewhereIsReadFromItsOwnerNotFromACache() throws Exception {
		when(owner.readProjectByCode("project")).thenReturn(project);

		assertSame(project, policy.parentOf(source));

		verify(owner, never()).findProjectByCode(any());
	}

	@Test
	void aKnowledgeBaseStoredElsewhereIsReadFromItsOwner() throws Exception {
		final GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode("kb");
		when(owner.readKnowledgeBaseByCode("kb")).thenReturn(knowledgeBase);

		assertSame(knowledgeBase, policy.parentOf(project));
	}

	@Test
	void aProjectThatExistsNowhereIsNoParent() {
		assertNull(policy.parentOf(source));
	}

	@Test
	void withNoOtherServiceAProjectNotStoredHereIsNoParent() {
		when(hierarchy.getIfAvailable()).thenReturn(null);

		assertNull(policy.parentOf(source));
	}

	@Test
	void anOwnerThatDoesNotAnswerIsAnErrorNamingTheProject() throws Exception {
		when(owner.readProjectByCode("project")).thenThrow(new GeboPersistenceException("down"));

		final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> policy.parentOf(source));

		assertEquals("Cannot read the project project to know its ACL", thrown.getMessage());
	}
}
