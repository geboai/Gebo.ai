/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.actions;

import java.util.Collection;
import java.util.List;

/**
 * Where the action requests of the agents are kept: the calls to a tool that are not
 * made when the agent makes them, but decided on by a person and performed by the
 * platform later, while the agents go on.
 */
public interface IActionRequestsRegistry {

	/** What filing a request gives: the request, and whether the run had made it before. */
	record Filed(ActionRequestState request, boolean alreadyFiled) {
	}

	/** Whether a request can be filed for the conversation: whoever decides must know for whom it is performed. */
	boolean canFile(String conversationCode);

	/**
	 * Files a request, or gives the one the same run filed for the same call: an agent
	 * executed again, or one that insists, does not ask twice for the same action. One
	 * that did not succeed is filed again.
	 */
	Filed file(ActionRequestFiling filing);

	/**
	 * Takes back a request nobody decided on yet: what asked for it does not need it any
	 * more, and nobody is asked for nothing.
	 *
	 * @return whether it was taken back; false when it was decided on, or is not of the
	 *         conversation
	 */
	boolean withdraw(String conversationCode, String operationId);

	/** The requests of a conversation, the latest first. */
	List<ActionRequestState> ofConversation(String conversationCode);

	/**
	 * The requests with the operation identifiers given, in their order: of the
	 * conversation, or of another one of its same owner; the others are not told.
	 */
	List<ActionRequestState> read(String conversationCode, Collection<String> operationIds);
}
