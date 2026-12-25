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
	/** The type of the notification of a request a process makes, waiting for a decision. */
	public static final String TYPE_REQUESTED = "action-request";
	/** The type of the notification of what came of a request a process made. */
	public static final String TYPE_OUTCOME = "action-request-outcome";
	/** Where the people asked decide on a request of a process: their notifications. */
	static final String NOTIFICATIONS_PAGE = "/ui/notifications";
	private final IGSystemMessagesService messages;
	private ai.gebo.notifications.services.IGNotificationsService notifications = null;

	public ActionRequestsNotifier(@Autowired(required = false) IGSystemMessagesService messages) {
		this.messages = messages;
	}

	/**
	 * The notifications: a request a process makes (no agent asked it) is told there,
	 * the "Human in the loop" panel being the AI's.
	 */
	@Autowired(required = false)
	public void setNotifications(ai.gebo.notifications.services.IGNotificationsService notifications) {
		this.notifications = notifications;
	}

	/** A request waits: the users named to decide on it are told, the owner when it names none. */
	void requested(GActionRequest request, String action) {
		final List<String> named = request.getTarget() != null && request.getTarget().getUsers() != null
				? request.getTarget().getUsers()
				: List.of();
		final List<String> people = named.isEmpty() ? List.of(request.getOwner()) : named;
		final boolean ofAProcess = ActionRequestsSource.isOfAProcess(request);
		publish(request, REQUESTED + request.getCode(), MsgServerity.info, "A requested action waits for your decision",
				(request.getAskedBy() != null ? capitalized(request.getAskedBy()) : "The agents") + " asked for an action: " + action
						+ ". It is performed only if you allow it, in " + (ofAProcess ? "your notifications" : "the human in the loop"
						+ " requests") + ". Operation " + request.getCode() + ".",
				people, TYPE_REQUESTED);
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
		publish(request, OUTCOME + request.getCode(), performed ? MsgServerity.info : MsgServerity.warn,
				performed ? "A requested action was performed"
						: refused ? "A requested action was refused" : "A requested action did not succeed",
				action + ". " + (refused ? "Refused" : "Allowed") + " by " + request.getDecidedBy()
						+ (request.getMessage() != null ? ", who wrote: " + request.getMessage() : "") + "."
						+ (result != null ? " Result: " + result : "") + " Operation " + request.getCode() + ".",
				List.of(request.getOwner()), TYPE_OUTCOME);
	}

	private static String capitalized(String words) {
		return words.isEmpty() ? words : Character.toUpperCase(words.charAt(0)) + words.substring(1);
	}

	/** Takes back what told of a request, as a message and as a notification, whichever it was. */
	private void retract(String key) {
		if (notifications != null) {
			try {
				notifications.retract(SOURCE, key);
			} catch (RuntimeException e) {
				LOGGER.warn("Cannot take back the notification " + key + ": " + e.getMessage(), e);
			}
		}
		if (messages == null) {
			return;
		}
		try {
			messages.retract(SOURCE, key);
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot take back the message " + key + ": " + e.getMessage(), e);
		}
	}

	/** Tells people: a notification for a request of a process, a system message for one of the agents. */
	private void publish(GActionRequest request, String key, MsgServerity severity, String summary, String detail,
			List<String> people, String notificationType) {
		final List<String> told = people.stream().filter(x -> x != null && !x.isBlank()).distinct().toList();
		if (told.isEmpty()) {
			return;
		}
		if (notifications != null && ActionRequestsSource.isOfAProcess(request)) {
			try {
				final ai.gebo.notifications.services.GNotificationPublication publication = ai.gebo.notifications.services.GNotificationPublication
						.of(notificationType, SOURCE, key, summary).setSeverity(severity).setDetail(detail)
						.setLink(NOTIFICATIONS_PAGE);
				publication.getData().put("operation", request.getCode());
				notifications.notify(told, publication);
				return;
			} catch (RuntimeException e) {
				LOGGER.warn("Cannot notify " + told + " of " + key + ": " + e.getMessage(), e);
			}
		}
		if (messages == null) {
			return;
		}
		try {
			messages.publish(SystemMessagePublication.forPeople(SOURCE, key, severity, summary, detail, true, null, told));
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot tell " + told + " of " + key + ": " + e.getMessage(), e);
		}
	}
}
