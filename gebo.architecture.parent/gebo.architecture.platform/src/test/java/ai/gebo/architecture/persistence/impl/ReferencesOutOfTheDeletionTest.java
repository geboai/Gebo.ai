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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.persistence.IGBaseMongoDBRepository;
import ai.gebo.architecture.persistence.IGMongoRepositoriesImplementationRepositoryPattern;
import ai.gebo.model.annotations.GObjectReference;
import ai.gebo.model.base.GBaseObject;

/**
 * A reference that does not guard the deletion only tells what its field holds the code
 * of: it may name an object of its own type or be a list, and what it names can go.
 */
class ReferencesOutOfTheDeletionTest {
	public static class Node extends GBaseObject {
		@GObjectReference(referencedType = Node.class, guardsDeletion = false)
		private String parentCode = null;
		@GObjectReference(referencedType = Node.class, guardsDeletion = false)
		private List<String> relatedCodes = null;

		public String getParentCode() {
			return parentCode;
		}

		public void setParentCode(String parentCode) {
			this.parentCode = parentCode;
		}
	}

	@Test
	void anObjectNamedByOneIsDeletable() throws Exception {
		final Map<Class<? extends GBaseObject>, GPersistentObjectManagerImpl.DependencyTreeItem> known = new HashMap<>(
				GPersistentObjectManagerImpl.descriptors);
		GPersistentObjectManagerImpl.descriptors.clear();
		try {
			final IGBaseMongoDBRepository repository = mock(IGBaseMongoDBRepository.class);
			when(repository.getManagedType()).thenReturn(Node.class);
			final IGMongoRepositoriesImplementationRepositoryPattern repositories = mock(
					IGMongoRepositoriesImplementationRepositoryPattern.class);
			when(repositories.getImplementations()).thenReturn(List.of(repository));
			final GPersistentObjectManagerImpl manager = new GPersistentObjectManagerImpl(repositories, null);
			final Node node = new Node();
			node.setCode("n");

			assertTrue(manager.isDeletable(node));
			assertEquals(List.of(), GPersistentObjectManagerImpl.descriptors.get(Node.class).dependencies);
		} finally {
			GPersistentObjectManagerImpl.descriptors.clear();
			GPersistentObjectManagerImpl.descriptors.putAll(known);
		}
	}
}
