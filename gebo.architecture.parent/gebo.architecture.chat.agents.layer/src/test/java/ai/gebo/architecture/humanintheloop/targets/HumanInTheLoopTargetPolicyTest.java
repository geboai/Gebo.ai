/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.targets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.agents.model.ConditionTarget;

/** Who a request asked of nobody in particular is waited from: the first resolver that names somebody says it. */
class HumanInTheLoopTargetPolicyTest {

	@Test
	@SuppressWarnings("unchecked")
	void theFirstResolverThatKnowsTheConversationNamesWhoAnswers() {
		final IHumanInTheLoopRequestTargetResolver failing = conversation -> {
			throw new IllegalStateException("The store is not there");
		};
		final IHumanInTheLoopRequestTargetResolver another = conversation -> null;
		final IHumanInTheLoopRequestTargetResolver knowing = conversation -> "conv-1".equals(conversation)
				? ConditionTarget.of(List.of("arossi"), List.of("buyers"), null)
				: null;
		final ObjectProvider<IHumanInTheLoopRequestTargetResolver> resolvers = mock(ObjectProvider.class);
		when(resolvers.orderedStream()).thenAnswer(call -> Stream.of(failing, another, knowing));
		final HumanInTheLoopTargetPolicy policy = new HumanInTheLoopTargetPolicy(resolvers);

		assertEquals(List.of("arossi"), policy.targetOf("conv-1").getUsers());
		assertEquals(List.of("buyers"), policy.targetOf("conv-1").getGroups());
		assertNull(policy.targetOf("conv-2"), "left to who can open the conversation");
		assertNull(policy.targetOf(null));
	}
}
