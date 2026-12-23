/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.security.services.IGSecurityService;

/** Pins who may be asked to change an entity: an administrator, its creator, whoever its ACL lets write. */
class EntityOperationAccessServiceImplTest {
	static class Plain extends GBaseObject {
	}

	static class Granted extends GBaseObject implements IAclGrantedResource {
		@Override
		public List<Integer> getAclAliases() {
			return List.of();
		}

		@Override
		public void setAclAliases(List<Integer> acl) {
		}
	}

	private final IGPersistentObjectManager persistence = mock(IGPersistentObjectManager.class);
	private final IGSecurityService security = mock(IGSecurityService.class);
	private final EntityOperationAccessServiceImpl access = new EntityOperationAccessServiceImpl(persistence, security);

	@BeforeEach
	void aUserWithNoGrant() throws GeboPersistenceException {
		when(persistence.findById(Plain.class, "p")).thenReturn(new Plain());
		when(persistence.findById(Granted.class, "g")).thenReturn(new Granted());
		doThrow(new SecurityException("not the owner")).when(security).checkBeingCreator(any());
	}

	@Test
	void aUserWithNoGrantMayChangeNothing() {
		assertFalse(access.isCanChange(Plain.class, "p"));
		assertFalse(access.isCanChange(Granted.class, "g"));
	}

	@Test
	void anAdministratorMayChangeWhatExists() {
		when(security.isCurrentUserAdmin()).thenReturn(true);

		assertTrue(access.isCanChange(Plain.class, "p"));
		assertFalse(access.isCanChange(Plain.class, "missing"));
	}

	@Test
	void theCreatorMay() {
		final IGSecurityService owner = mock(IGSecurityService.class);

		assertTrue(new EntityOperationAccessServiceImpl(persistence, owner).isCanChange(Plain.class, "p"));
	}

	@Test
	void theWriteGrantOfTheAclLets() {
		when(security.isCanDoAction(any(), eq(true), eq(AclGrantType.WRITE))).thenReturn(true);

		assertTrue(access.isCanChange(Granted.class, "g"));
		assertFalse(access.isCanChange(Plain.class, "p"), "no ACL to grant it");
	}

	@Test
	void anEntityThatCannotBeReadIsNotChanged() throws GeboPersistenceException {
		when(persistence.findById(Plain.class, "p")).thenThrow(new GeboPersistenceException("no handler"));

		assertFalse(access.isCanChange(Plain.class, "p"));
	}
}
