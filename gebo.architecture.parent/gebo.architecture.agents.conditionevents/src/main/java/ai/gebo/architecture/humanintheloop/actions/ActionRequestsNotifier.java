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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.SystemMessagePublication;

/**
 * The system messages about the action requests: to who decides, that one waits for
 * them, taken back once it is decided; to who the agents worked for, what came of it.
 * Without the system messages service it tells nobody.
 */
@Service
public class ActionRequestsNotifier {
	private static final Logger LOGGER = LoggerFactory.getLogger(ActionRequestsNotifier.class);
	/** The source of the messages, as the system messages service keys them. */
	public static final String SOURCE = "AGENTS-ACTION-REQUESTS";
	static final String REQUESTED = "requested:";
	static final String OUTCOME = "outcome:";
	private static final int MAX_RESULT = 1000;
	private final IGSystemMessagesService messages;

	public ActionRequestsNotifier(@Autowired(required = false) IGSystemMessagesService messages) {
		this.messages = messages;
	}

	/** A request waits: the users named to decide on it are told, the owner when it names none. */
	void requested(GActionRequest request, String action) {
		final List<String> named = request.getTarget() != null && request.getTarget().getUsers() != null
				? request.getTarget().getUsers()
				: List.of();
		final List<String> people = named.isEmpty() ? List.of(request.getOwner()) : named;
		publish(REQUESTED + request.getCode(), MsgServerity.info, "A requested action waits for your decision",
				(request.getAskedBy() != null ? capitalized(request.getAskedBy()) : "The agents") + " asked for an action: " + action + ". It is performed only if you allow it, in the human in the loop"
						+ " requests. Operation " + request.getCode() + ".",
				people);
	}

	/** It is not needed any more: nobody is asked for it. */
	void withdrawn(GActionRequest request) {
		retract(REQUESTED + request.getCode());
	}

	/**
	 * It is decided, and performed when it was allowed. What waits for the outcome goes
	 * on with it, and tells it where it tells the rest of its work.
	 */
	void settled(GActionRequest request, String action) {
		retract(REQUESTED + request.getCode());
		if (request.isAwaited()) {
			return;
		}
		final boolean performed = request.getStatus() == ActionRequestStatus.PERFORMED;
		final boolean refused = request.getStatus() == ActionRequestStatus.REFUSED;
		final String result = request.getResult() != null && request.getResult().length() > MAX_RESULT
				? request.getResult().substring(0, MAX_RESULT - 1) + "…"
				: request.getResult();
		publish(OUTCOME + request.getCode(), performed ? MsgServerity.info : MsgServerity.warn,
				performed ? "A requested action was performed"
						: refused ? "A requested action was refused" : "A requested action did not succeed",
				action + ". " + (refused ? "Refused" : "Allowed") + " by " + request.getDecidedBy()
						+ (request.getMessage() != null ? ", who wrote: " + request.getMessage() : "") + "."
						+ (result != null ? " Result: " + result : "") + " Operation " + request.getCode() + ".",
				List.of(request.getOwner()));
	}

	private static String capitalized(String words) {
		return words.isEmpty() ? words : Character.toUpperCase(words.charAt(0)) + words.substring(1);
	}

	private void retract(String key) {
		if (messages == null) {
			return;
		}
		try {
			messages.retract(SOURCE, key);
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot take back the message " + key + ": " + e.getMessage(), e);
		}
	}

	private void publish(String key, MsgServerity severity, String summary, String detail, List<String> people) {
		final List<String> told = people.stream().filter(x -> x != null && !x.isBlank()).distinct().toList();
		if (messages == null || told.isEmpty()) {
			return;
		}
		try {
			messages.publish(SystemMessagePublication.forPeople(SOURCE, key, severity, summary, detail, true, null, told));
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot tell " + told + " of " + key + ": " + e.getMessage(), e);
		}
	}
}
