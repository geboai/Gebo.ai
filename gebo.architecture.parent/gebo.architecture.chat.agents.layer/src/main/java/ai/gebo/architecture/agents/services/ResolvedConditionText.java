/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.agents.services;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.model.UnansweredBecause;
import ai.gebo.architecture.agents.tools.ConfirmingToolCallback;
import ai.gebo.architecture.agents.tools.GAbstractAskUserChoiceQuestionTool;

/**
 * What a respawned agent tells its model about the conditions it waited for: the
 * answer, for a question the user answered (see
 * {@link GAbstractAskUserChoiceQuestionTool#answered}); for any other condition, what was
 * waited for and the value that came; and, for a condition the user declined,
 * that the work goes on without it. The notes the agent wrote to itself when it
 * stopped follow, whichever of these it is.
 * <p>
 * A value is told in the words of the translator of its condition when it has some
 * (see {@link AgentSuspendedWaitingCondition#getResolutionText()}), else in these.
 * <p>
 * The other agents of the network read the same condition told from outside
 * ({@link #renderForPeers}), as settled, and never the notes.
 */
public final class ResolvedConditionText {
	private ResolvedConditionText() {
	}

	/** The text the model is given before the message it is re-executed on; null for no condition. */
	public static String render(AgentSuspendedWaitingCondition<?, ?> condition) {
		if (condition == null) {
			return null;
		}
		final String notes = condition.getNotesForLater();
		return notes != null && !notes.isBlank()
				? outcomeOf(condition) + "\nYour notes from before you stopped: " + notes.strip()
				: outcomeOf(condition);
	}

	/**
	 * What the other agents of the network read of a condition an agent waited for:
	 * who waited, for what, why, and how it ended, as settled so that nobody asks for
	 * it again. The notes of the agent stay private. Null for no condition.
	 */
	public static String renderForPeers(String agent, AgentSuspendedWaitingCondition<?, ?> condition) {
		if (condition == null) {
			return null;
		}
		final StringBuilder text = new StringBuilder();
		text.append("Already settled, do not ask for it again. Agent ").append(agent).append(" waited for: ")
				.append(condition.getWaitingConditionStatement());
		final String why = condition.getWaitedConditionInstanceLLMExplanation();
		if (why != null && !why.isBlank()) {
			text.append("\nWhy it was needed: ").append(why.strip());
		}
		if (condition.getInstanceValue() == null) {
			text.append("\n").append(declinedBy(condition));
		} else if (inItsOwnWords(condition)) {
			text.append("\n").append(condition.getResolutionText().strip());
		} else {
			final String answer = GAbstractAskUserChoiceQuestionTool.answerOf(condition);
			text.append(answer != null ? answer : "\n" + cameOf(condition));
		}
		return text.toString();
	}

	/** Whether the translator of the condition says how it ended; a condition left unanswered is the platform's. */
	private static boolean inItsOwnWords(AgentSuspendedWaitingCondition<?, ?> condition) {
		return condition.getInstanceValue() != null && condition.getResolutionText() != null
				&& !condition.getResolutionText().isBlank();
	}

	private static String outcomeOf(AgentSuspendedWaitingCondition<?, ?> condition) {
		if (inItsOwnWords(condition)) {
			return "You were waiting for: " + condition.getWaitingConditionStatement() + "\n"
					+ condition.getResolutionText().strip();
		}
		final String confirmation = ConfirmingToolCallback.answered(condition);
		if (confirmation != null) {
			// a tool call put to a person: allowed, refused or left unanswered
			return confirmation;
		}
		if (condition.getInstanceValue() == null) {
			return "You were waiting for: " + condition.getWaitingConditionStatement() + "\n" + declinedBy(condition);
		}
		final String clarification = GAbstractAskUserChoiceQuestionTool.answered(condition);
		if (clarification != null) {
			return clarification;
		}
		return "You were waiting for: " + condition.getWaitingConditionStatement() + "\n" + cameOf(condition);
	}

	/**
	 * A condition left unanswered: declined by the user or by the source that solved
	 * it, expired, or gone on without by whoever chose so.
	 */
	private static String declinedBy(AgentSuspendedWaitingCondition<?, ?> condition) {
		if (condition.getUnansweredBecause() == UnansweredBecause.EXPIRED) {
			return UnansweredConditionText.expiredLine(condition);
		}
		if (condition.getUnansweredBecause() == UnansweredBecause.GONE_ON_WITHOUT) {
			return UnansweredConditionText.goneOnWithoutLine(condition);
		}
		return GAbstractAskUserChoiceQuestionTool.whoAnswered(condition) + " chose not to answer: "
				+ UnansweredConditionText.GO_ON;
	}

	/** The value that came, and from which source when it is not the conversation's user. */
	private static String cameOf(AgentSuspendedWaitingCondition<?, ?> condition) {
		return GAbstractAskUserChoiceQuestionTool.answeredByOther(condition)
				? "It came from " + condition.getSolvedBy().label() + ": " + condition.getInstanceValue()
				: "It came: " + condition.getInstanceValue();
	}

	/** The message a respawned agent is re-executed on, the resolved conditions told first. */
	@SuppressWarnings("rawtypes")
	public static String prepend(List<AgentSuspendedWaitingCondition> conditions, String message) {
		final List<String> rendered = new ArrayList<String>();
		if (conditions != null) {
			for (AgentSuspendedWaitingCondition<?, ?> condition : conditions) {
				final String told = render(condition);
				if (told != null) {
					rendered.add(told);
				}
			}
		}
		if (rendered.isEmpty()) {
			return message;
		}
		final String told = String.join("\n\n", rendered);
		return message != null && !message.isBlank() ? told + "\n\n" + message : told;
	}
}
