/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.conditionevents.services.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension;
import ai.gebo.architecture.agents.repository.GNetworkOfAgentsSuspensionRepository;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionRemovalListener;

/**
 * Deletes the suspended runs of a conversation when the conversation is removed,
 * the respawned and the dropped ones too: nothing can respawn them any more. What
 * their owner was told of them is taken back first, since it is found by the block.
 * <p>
 * The condition events, the answers people and systems gave, are kept: they are the
 * record of what was answered and done, not a state of the conversation.
 */
@Service
public class RemovedChatSuspensions implements IGChatSessionRemovalListener {
	private static final Logger LOGGER = LoggerFactory.getLogger(RemovedChatSuspensions.class);
	private final GNetworkOfAgentsSuspensionRepository blocks;
	private final WaitingConditionsNotifier notifier;

	public RemovedChatSuspensions(GNetworkOfAgentsSuspensionRepository blocks, WaitingConditionsNotifier notifier) {
		this.blocks = blocks;
		this.notifier = notifier;
	}

	@Override
	public void chatSessionRemoved(String code) {
		if (code == null || code.isBlank()) {
			// the runs outside a chat have no conversation: they are not of this one
			return;
		}
		for (GNetworkOfAgentsSuspension block : blocks.findCodesByConversationCode(code)) {
			notifier.settled(block.getCode());
		}
		final long deleted = blocks.deleteByConversationCode(code);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Conversation:" + code + " removed: " + deleted
					+ " suspended run(s) of networks of agents deleted, their condition events kept");
		}
	}
}
