/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.humanintheloop.requests;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.architecture.agents.conditionevents.model.ConditionEventAck;
import lombok.Data;

/** What an answer given in the human in the loop panel did. */
@Data
public class HumanInTheLoopAnswerAck {
	public static enum Outcome {
		/** At least one request took the answer. */
		ANSWERED,
		/** No run waiting with that code: it resumed, was abandoned, or never was. */
		NOT_FOUND,
		/** Nothing was delivered: {@link HumanInTheLoopAnswerAck#getReason()} says why. */
		REFUSED
	}

	private String blockCode = null;
	private Outcome outcome = null;
	private String reason = null;
	/** What each request did with its answer, in the order they were given. */
	private List<ConditionEventAck> answers = new ArrayList<ConditionEventAck>();
	/**
	 * What the run still waits for once the answer is in: its mandatory human in
	 * the loop requests none answered, said whom when waited from someone. None
	 * left, nor {@link #otherConditionsWaiting}, and the run resumes.
	 */
	private List<String> stillWaitingFor = new ArrayList<String>();
	/**
	 * How many of its other mandatory conditions none answered yet, counted, never
	 * said: such as a clarification, answered in the conversation.
	 */
	private int otherConditionsWaiting = 0;

	public static HumanInTheLoopAnswerAck of(String blockCode, Outcome outcome, String reason) {
		final HumanInTheLoopAnswerAck ack = new HumanInTheLoopAnswerAck();
		ack.setBlockCode(blockCode);
		ack.setOutcome(outcome);
		ack.setReason(reason);
		return ack;
	}
}
