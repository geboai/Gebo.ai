/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.actions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import lombok.Data;

/**
 * The tool with which the agents read what was decided on the action requests, by
 * their operation identifiers, and what came of them. The agents of a conversation have
 * it from the first request on: its description names the ones of the conversation, so
 * that an identifier is known also when the answer it was given with is long gone.
 */
public final class ActionRequestDecisionTool {
	private static final Logger LOGGER = LoggerFactory.getLogger(ActionRequestDecisionTool.class);
	public static final String TOOL_NAME = "getActionRequestDecision";
	/** How many requests the description names, the latest. */
	static final int NAMED = 20;
	/** How much of what the called system answered is given to the model. */
	static final int MAX_RESULT = 8000;
	private static final int MAX_ACTION = 200;
	static final String DESCRIPTION = "Reads what was decided on the action requests of this conversation, by their"
			+ " operation identifiers, and what came of them. An action request is a call to a tool that was not made"
			+ " when an agent made it: a person allows or refuses it later, and the platform performs it once it is"
			+ " allowed. Use this tool whenever it matters whether such an action was allowed, done, or what it gave;"
			+ " never say that it was done without having read it here. The action requests of this conversation,"
			+ " the latest first:";

	@Data
	public static class Param {
		@JsonPropertyDescription("The operation identifiers of the action requests to read, such as OP-7F3K9Q2MXA; leave it out to read all the ones of this conversation")
		private List<String> operationIds = null;
	}

	private final ActionRequestsOfTheRun requests;

	private ActionRequestDecisionTool(ActionRequestsOfTheRun requests) {
		this.requests = requests;
	}

	/** The tool for an agent of the run; null when the conversation has no action request. */
	public static ToolCallback of(ActionRequestsOfTheRun requests) {
		final List<ActionRequestState> all;
		try {
			all = requests != null ? requests.all() : List.of();
		} catch (RuntimeException notRead) {
			LOGGER.warn("The action requests of the conversation cannot be read: the agent goes on without them",
					notRead);
			return null;
		}
		if (all.isEmpty()) {
			return null;
		}
		final StringBuilder description = new StringBuilder(DESCRIPTION);
		for (ActionRequestState request : all.subList(0, Math.min(NAMED, all.size()))) {
			description.append("\n- ").append(request.operationId()).append(": ").append(actionOf(request))
					.append(", requested ").append(at(request.requestedAt()));
		}
		if (all.size() > NAMED) {
			description.append("\n- and ").append(all.size() - NAMED).append(" older");
		}
		return ToolCallbackDeclarationUtil.declare(new ActionRequestDecisionTool(requests)::read, TOOL_NAME,
				description.toString(), Param.class, String.class);
	}

	private String read(Param param, ToolContext context) {
		final Set<String> asked = new LinkedHashSet<String>();
		for (String id : param != null && param.getOperationIds() != null ? param.getOperationIds()
				: List.<String>of()) {
			if (id != null && !id.isBlank()) {
				asked.add(id.strip());
			}
		}
		final List<ActionRequestState> found = asked.isEmpty() ? requests.all() : requests.read(asked);
		final List<String> told = new ArrayList<String>();
		for (ActionRequestState request : found) {
			told.add(describe(request));
			asked.removeIf(id -> id.equalsIgnoreCase(request.operationId()));
		}
		for (String unknown : asked) {
			told.add("Operation " + unknown + ": no action request of this conversation has this identifier.");
		}
		return told.isEmpty() ? "There is no action request." : String.join("\n\n", told);
	}

	/** An action request in words: what it is, what was decided and what came of it. */
	public static String describe(ActionRequestState request) {
		final StringBuilder text = new StringBuilder("Operation ").append(request.operationId()).append(" (")
				.append(actionOf(request)).append("), requested ").append(at(request.requestedAt())).append(": ");
		final String decided = (request.decidedBy() != null ? " by " + request.decidedBy() : "")
				+ (request.decidedAt() != null ? " on " + at(request.decidedAt()) : "");
		switch (request.status()) {
		case WAITING:
			return text.append("nobody decided on it yet, it is not performed.").toString();
		case PERFORMING:
			text.append("allowed").append(decided).append(", it is being performed now: its result is not known yet.");
			break;
		case PERFORMED:
			text.append("allowed").append(decided).append(" and performed.");
			break;
		case FAILED:
			text.append("allowed").append(decided).append(", and it did not succeed.");
			break;
		case REFUSED:
			text.append("refused").append(decided).append(": it was not performed.");
			break;
		default:
			text.append(request.status());
		}
		if (request.message() != null && !request.message().isBlank()) {
			text.append(" Their message: ").append(request.message().strip());
		}
		if (request.result() != null && !request.result().isBlank()) {
			text.append("\nResult: ").append(cut(request.result(), MAX_RESULT));
		}
		return text.toString();
	}

	private static String actionOf(ActionRequestState request) {
		return request.action() != null ? cut(request.action().replaceAll("\\s+", " "), MAX_ACTION) : "an action";
	}

	private static String at(Date moment) {
		return moment != null ? new SimpleDateFormat("yyyy-MM-dd HH:mm").format(moment) : "at an unknown time";
	}

	private static String cut(String text, int max) {
		return text.length() > max ? text.substring(0, max - 1) + "…" : text;
	}
}
