/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import ai.gebo.architecture.agents.model.ConditionTarget;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import ai.gebo.architecture.agents.actions.ActionRequestStatus;

/** Where the action requests are kept. */
public interface IActionRequestsStore {

	/** Keeps a new one; false when its code is taken. */
	boolean insert(GActionRequest request);

	GActionRequest save(GActionRequest request);

	Optional<GActionRequest> find(String code);

	List<GActionRequest> findAll(Collection<String> codes);

	/** The ones a run filed for the call of a tool. */
	List<GActionRequest> ofRun(String conversationCode, String runCode, String toolName);

	/** The ones of a conversation, the latest first. */
	List<GActionRequest> ofConversation(String conversationCode);

	/** The ones nobody decided on yet, the latest first. */
	List<GActionRequest> waiting();

	/**
	 * The decided ones, the latest decision first.
	 *
	 * @param username of who the agents worked for, or who decided; null for every user
	 */
	List<GActionRequest> decided(String username, int limit);

	/** Takes away a request that still waits; false when it was decided on, or there is none. */
	boolean withdraw(String code);

	/**
	 * Changes who a request that still waits is waited from.
	 *
	 * @return the request as it is now; empty when it was decided on, or there is none
	 */
	default Optional<GActionRequest> waitFrom(String code, ConditionTarget target, Date at) {
		final GActionRequest request = find(code).orElse(null);
		if (request == null || request.getStatus() != ActionRequestStatus.WAITING) {
			return Optional.empty();
		}
		request.setTarget(target);
		request.setDateModified(at);
		return Optional.of(save(request));
	}

	/**
	 * Decides on a request that still waits: one decision wins, whoever else decides at
	 * the same moment.
	 *
	 * @return the request decided; empty when it did not wait any more
	 */
	Optional<GActionRequest> decide(String code, ActionRequestStatus status, String decidedBy, Date decidedAt,
			String message, String decisionId);
}
