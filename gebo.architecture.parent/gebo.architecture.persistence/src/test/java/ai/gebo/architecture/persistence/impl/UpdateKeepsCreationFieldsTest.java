/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.persistence.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.architecture.persistence.IGBaseMongoDBRepository;
import ai.gebo.architecture.persistence.IGMongoRepositoriesImplementationRepositoryPattern;
import ai.gebo.model.base.GBaseObject;

/**
 * An update keeps the creation author and date of the stored record: an entity
 * editor sends back its form's value, and an editor without the creation controls
 * sends them null - which overwrote them in the stored record.
 */
class UpdateKeepsCreationFieldsTest {

	/** An entity edited through the manager. */
	public static class TestEntity extends GBaseObject {
		private static final long serialVersionUID = 1L;
	}

	private static final String CODE = "GLPI-1";
	private static final Date CREATED = new Date(1_700_000_000_000L);

	private IGBaseMongoDBRepository<TestEntity> repository;
	private GPersistentObjectManagerImpl manager;

	@SuppressWarnings("unchecked")
	@BeforeEach
	void setUp() throws Exception {
		repository = mock(IGBaseMongoDBRepository.class);
		when(repository.save(any(TestEntity.class))).thenAnswer(call -> call.getArgument(0));
		IGMongoRepositoriesImplementationRepositoryPattern repoPattern = mock(
				IGMongoRepositoriesImplementationRepositoryPattern.class);
		when(repoPattern.findByManagedType(TestEntity.class)).thenReturn(repository);
		manager = new GPersistentObjectManagerImpl(repoPattern, null);
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("editor", null));
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	private static TestEntity entity(String userCreated, Date dateCreated) {
		TestEntity e = new TestEntity();
		e.setCode(CODE);
		e.setDescription("edited");
		e.setUserCreated(userCreated);
		e.setDateCreated(dateCreated);
		return e;
	}

	private void stored(TestEntity entity) {
		when(repository.findById(CODE)).thenReturn(Optional.ofNullable(entity));
	}

	private static void assertModifiedNow(TestEntity saved, Date before) {
		assertEquals("editor", saved.getUserModified());
		assertNotNull(saved.getDateModified());
		assertTrue(!saved.getDateModified().before(before));
	}

	@Test
	void anUpdateWithoutCreationFieldsKeepsTheStoredOnes() throws Exception {
		stored(entity("creator", CREATED));
		Date before = new Date();

		TestEntity saved = manager.update(entity(null, null));

		verify(repository).save(saved);
		assertEquals("creator", saved.getUserCreated());
		assertEquals(CREATED, saved.getDateCreated());
		assertEquals("edited", saved.getDescription());
		assertModifiedNow(saved, before);
	}

	@Test
	void anUpdateSendingOtherCreationValuesKeepsTheStoredOnes() throws Exception {
		stored(entity("creator", CREATED));
		Date before = new Date();

		TestEntity saved = manager.update(entity("someone-else", new Date()));

		assertEquals("creator", saved.getUserCreated());
		assertEquals(CREATED, saved.getDateCreated());
		assertModifiedNow(saved, before);
	}

	@Test
	void aRecordStoredWithoutCreationFieldsSavesTheElementOnes() throws Exception {
		stored(entity(null, null));
		Date sent = new Date(1_600_000_000_000L);
		Date before = new Date();

		TestEntity saved = manager.update(entity("sender", sent));

		assertEquals("sender", saved.getUserCreated());
		assertEquals(sent, saved.getDateCreated());
		assertModifiedNow(saved, before);
	}

	@Test
	void noStoredRecordLeavesTheElementAsItIs() throws Exception {
		stored(null);
		Date before = new Date();

		TestEntity saved = manager.update(entity(null, null));

		verify(repository).save(saved);
		assertNull(saved.getUserCreated());
		assertNull(saved.getDateCreated());
		assertModifiedNow(saved, before);
	}
}
