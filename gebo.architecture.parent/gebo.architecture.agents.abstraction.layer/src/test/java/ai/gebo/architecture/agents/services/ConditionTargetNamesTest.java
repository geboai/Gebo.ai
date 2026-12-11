/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGSecurityDirectory;

/** What the groups a condition is waited from are called, for who reads it. */
@SuppressWarnings("unchecked")
class ConditionTargetNamesTest {
	private final IGSecurityDirectory directory = mock(IGSecurityDirectory.class);
	private final ObjectProvider<IGSecurityDirectory> provider = mock(ObjectProvider.class);
	private final ConditionTargetNames names = new ConditionTargetNames(provider);

	private static UsersGroup group(String code, String description) {
		final UsersGroup group = new UsersGroup();
		group.setCode(code);
		group.setDescription(description);
		return group;
	}

	@Test
	void aGroupIsSaidByItsNameAndOneNobodyKnowsByItsCode() {
		when(provider.getIfAvailable()).thenReturn(directory);
		when(directory.findAllGroups()).thenReturn(List.of(group("6b16", "Managers"), group("77aa", " ")));
		final ConditionTarget target = ConditionTarget.of(List.of("anna"), List.of("6b16", "gone", "77aa"), null);

		final ConditionTarget named = names.naming().apply(target);

		assertEquals(List.of("Managers", "gone", "77aa"), named.getGroupNames());
		assertEquals("users anna; groups Managers, gone, 77aa", named.label());
		assertEquals(List.of("6b16", "gone", "77aa"), named.getGroups(), "who may answer is told by the codes");
		assertTrue(named.listsAnyGroup(List.of("6b16")));
		assertEquals(target, named, "the names are no part of who may answer");
		assertNull(target.getGroupNames(), "the one that is kept is left as it was");
		assertNull(named.copy().getGroupNames(), "a copy to keep has no names");
	}

	@Test
	void theGroupsAreReadOnceForAnAnswerAndOnlyWhenATargetListsOne() {
		when(provider.getIfAvailable()).thenReturn(directory);
		when(directory.findAllGroups()).thenReturn(List.of(group("6b16", "Managers")));
		final UnaryOperator<ConditionTarget> naming = names.naming();
		final ConditionTarget users = ConditionTarget.of(List.of("anna"), null, null);

		assertNull(naming.apply(null));
		assertSame(users, naming.apply(users));
		verifyNoInteractions(directory);

		naming.apply(ConditionTarget.of(null, List.of("6b16"), null));
		naming.apply(ConditionTarget.of(null, List.of("6b16"), null));
		verify(directory, times(1)).findAllGroups();
	}

	@Test
	void aDirectoryThatIsNotThereOrFailsLeavesTheCodes() {
		final ConditionTarget target = ConditionTarget.of(null, List.of("6b16"), null);
		assertEquals("groups 6b16", names.naming().apply(target).label());

		when(provider.getIfAvailable()).thenReturn(directory);
		when(directory.findAllGroups()).thenThrow(new IllegalStateException("The directory is not there"));
		assertEquals("groups 6b16", names.naming().apply(target).label());
	}
}
