/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import java.util.List;
import java.util.Optional;

/** The action requests for the people who follow and decide on them. */
public interface IActionRequestsService {

	/** The ones waiting for the user's decision, and their own ones waiting for somebody else's. */
	List<GActionRequest> waitingFor(String username);

	/** Every one waiting for a decision. */
	List<GActionRequest> allWaiting();

	/** One that still waits and the user may decide on. */
	Optional<GActionRequest> waitingOne(String operationId, String username, boolean administrator);

	/** What deciding on one gave. */
	enum Decision {
		/** It is taken: an action allowed is being performed. */
		TAKEN,
		/** It is the same decision, sent again. */
		TAKEN_BEFORE,
		/** Somebody else decided on it first, or it does not exist. */
		NOT_WAITING,
		/** The user may not decide on it. */
		NOT_THE_USERS
	}

	/**
	 * Allows a request, which is then performed, or refuses it.
	 *
	 * @param message    what who decides wants to say, null for nothing
	 * @param decisionId the identifier of the decision, given by who sends it, so that it
	 *                   is told for the same when it is sent again; null for none
	 */
	Decision decide(String operationId, boolean allowed, String message, String decisionId, String username,
			boolean administrator);

	/** The decided ones the user follows: the agents worked for them, or they decided. The latest first. */
	List<ActionRequestView> decidedOf(String username);

	/** The decided ones of every user, the latest first. */
	List<ActionRequestView> allDecided();

	/** The ones of a conversation the user may open, the latest first; none for another conversation. */
	List<ActionRequestView> ofConversation(String conversationCode, String username, boolean administrator);
}
