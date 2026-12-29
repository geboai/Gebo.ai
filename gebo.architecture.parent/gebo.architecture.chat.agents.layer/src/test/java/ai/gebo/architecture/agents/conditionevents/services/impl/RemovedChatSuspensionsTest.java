/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.conditionevents.services.impl;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension;
import ai.gebo.architecture.agents.repository.GNetworkOfAgentsSuspensionRepository;

class RemovedChatSuspensionsTest {
	private final GNetworkOfAgentsSuspensionRepository blocks = mock(GNetworkOfAgentsSuspensionRepository.class);
	private final WaitingConditionsNotifier notifier = mock(WaitingConditionsNotifier.class);
	private final RemovedChatSuspensions removed = new RemovedChatSuspensions(blocks, notifier);

	private static GNetworkOfAgentsSuspension block(String code) {
		GNetworkOfAgentsSuspension block = new GNetworkOfAgentsSuspension();
		block.setCode(code);
		return block;
	}

	@Test
	void theSuspendedRunsGoWithTheConversationTheirMessagesTakenBackFirst() {
		when(blocks.findCodesByConversationCode("conv-1")).thenReturn(List.of(block("b1"), block("b2")));

		removed.chatSessionRemoved("conv-1");

		InOrder order = inOrder(notifier, blocks);
		order.verify(notifier).settled("b1");
		order.verify(notifier).settled("b2");
		order.verify(blocks).deleteByConversationCode("conv-1");
	}

	@Test
	void theRunsOutsideAChatAreNotTouchedByAnEmptyCode() {
		removed.chatSessionRemoved(null);
		removed.chatSessionRemoved(" ");

		verifyNoInteractions(blocks, notifier);
	}
}
