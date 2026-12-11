/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.actions;

import java.util.List;

import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.architecture.ai.model.ToolCallAttribute;

/**
 * The call to a tool that is to be decided and performed later: an agent made it, or
 * something else of the installation that calls tools.
 *
 * @param conversationCode the conversation who asks works in
 * @param runCode          the run that asks, the same through its suspensions: a call made
 *                         again by an agent executed again is the same request
 * @param networkCode      the network of agents, null when no agent asks
 * @param agentName        the agent in the network, null when no agent asks
 * @param toolName         the tool called
 * @param toolInput        the arguments of the call, the JSON the model wrote
 * @param attributes       what is called and with what, as the person who decides reads it
 * @param askedBy          what asks, in words, when it is no agent; null otherwise
 * @param awaited          whether what asks goes on only with the outcome, which it reads
 *                         with the operation identifier
 * @param target           who decides; null for who answers the requests to a person of the
 *                         conversation
 */
public record ActionRequestFiling(String conversationCode, String runCode, String networkCode, String agentName,
		String toolName, String toolInput, List<ToolCallAttribute> attributes, String askedBy, boolean awaited,
		ConditionTarget target) {

	/** The call of an agent, which goes on meanwhile. */
	public static ActionRequestFiling ofAgent(String conversationCode, String runCode, String networkCode,
			String agentName, String toolName, String toolInput, List<ToolCallAttribute> attributes) {
		return new ActionRequestFiling(conversationCode, runCode, networkCode, agentName, toolName, toolInput,
				attributes, null, false, null);
	}

	/** The call of something that is no agent; it waits for the outcome, or goes on. */
	public static ActionRequestFiling askedBy(String askedBy, boolean awaited, ConditionTarget target,
			String conversationCode, String runCode, String toolName, String toolInput,
			List<ToolCallAttribute> attributes) {
		return new ActionRequestFiling(conversationCode, runCode, null, null, toolName, toolInput, attributes, askedBy,
				awaited, target);
	}
}
