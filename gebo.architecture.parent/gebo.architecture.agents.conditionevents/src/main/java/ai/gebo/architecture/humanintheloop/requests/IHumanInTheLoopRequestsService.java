/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.humanintheloop.requests;

import java.util.Optional;

import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;

/**
 * The human in the loop requests answered from the panel, away
 * from the conversation: only the requests handled as a process, each by whoever
 * may answer its condition (who or what its target lists, else the
 * conversation's owner and anyone it is shared with; an administrator always).
 * The answers go the way of any source's, as condition events, and the run
 * resumes as it does when another source answers it.
 */
public interface IHumanInTheLoopRequestsService {

	/**
	 * The run's requests the user may answer, when the run still waits for at
	 * least one human in the loop request handled as a process and the user may
	 * answer one, or is the run's owner.
	 *
	 * @param blockCode     the run waiting
	 * @param username      the account asking
	 * @param administrator whether the account is an administrator
	 */
	Optional<HumanInTheLoopRequestView> requestOf(String blockCode, String username, boolean administrator);

	/**
	 * Answers requests of the run, the way the chat's answer form gives them. The
	 * answer is checked whole first: refused, nothing of it is delivered.
	 *
	 * @param blockCode     the run waiting
	 * @param reaction      the answers, one per request
	 * @param requestId     the answer's own id, so that the same answer sent
	 *                      again is told apart from a new one; one is made up
	 *                      when null
	 * @param username      the account answering
	 * @param administrator whether the account is an administrator
	 */
	HumanInTheLoopAnswerAck answer(String blockCode, NetworkOfAgentsSuspendedStateReaction reaction, String requestId,
			String username, boolean administrator);
}
