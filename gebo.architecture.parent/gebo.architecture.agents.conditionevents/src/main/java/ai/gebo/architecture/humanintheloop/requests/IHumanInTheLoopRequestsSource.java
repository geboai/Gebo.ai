/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.requests;

import java.util.List;
import java.util.Optional;

import ai.gebo.architecture.agents.conditionevents.model.WaitingBlockView;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;

/**
 * Requests to a person that are not the ones of a suspended run of agents, shown and
 * answered in the human in the loop panel beside them. What has a request of its own
 * to a person declares a bean of this type: it keeps the requests, says who may answer
 * each, and goes on with the answer.
 * <p>
 * A block it lists names its source ({@link WaitingBlockView#getSource()}) and what
 * asks ({@link WaitingBlockView#getTitle()}), has a code no other block has, and is not
 * gone on without nor abandoned from the panel
 * ({@link WaitingBlockView#isOnlyAnswered()}).
 */
public interface IHumanInTheLoopRequestsSource {

	/** Which source it is, for who reads the list or adds to the panel. */
	String getSourceCode();

	/** The requests the user may answer, or follows. */
	List<WaitingBlockView> waitingFor(String username);

	/** Every request still waiting: what an administrator sees. */
	List<WaitingBlockView> allWaiting();

	/**
	 * A request as it is shown to who answers it; empty when the code is of no waiting
	 * request of this source, or the user may not answer it.
	 */
	Optional<HumanInTheLoopRequestView> requestOf(String blockCode, String username, boolean administrator);

	/**
	 * Takes the answer to a request; empty when the code is of no request of this
	 * source, so that another is asked. A refusal says why in the acknowledgement.
	 */
	Optional<HumanInTheLoopAnswerAck> answer(String blockCode, NetworkOfAgentsSuspendedStateReaction reaction,
			String requestId, String username, boolean administrator);
}
