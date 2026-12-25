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

import ai.gebo.architecture.agents.actions.IActionRequestsRegistry.Filed;
import ai.gebo.architecture.ai.model.ToolCallAttribute;

/** The action requests as an agent of a run files and reads them. */
public final class ActionRequestsOfTheRun {
	private final IActionRequestsRegistry registry;
	private final String conversationCode;
	private final String runCode;
	private final String networkCode;
	private final String agentName;

	public ActionRequestsOfTheRun(IActionRequestsRegistry registry, String conversationCode, String runCode,
			String networkCode, String agentName) {
		this.registry = registry;
		this.conversationCode = conversationCode;
		this.runCode = runCode;
		this.networkCode = networkCode;
		this.agentName = agentName;
	}

	/** Whether the agent can file one. */
	public boolean canFile() {
		return conversationCode != null && registry.canFile(conversationCode);
	}

	/** Files the call of a tool (see {@link IActionRequestsRegistry#file(ActionRequestFiling)}). */
	public Filed file(String toolName, String toolInput, List<ToolCallAttribute> attributes) {
		return registry.file(ActionRequestFiling.ofAgent(conversationCode, runCode, networkCode, agentName, toolName,
				toolInput, attributes));
	}

	/** The requests of the conversation, the latest first. */
	public List<ActionRequestState> all() {
		return conversationCode != null ? registry.ofConversation(conversationCode) : List.of();
	}

	/** The requests with the operation identifiers given. */
	public List<ActionRequestState> read(Collection<String> operationIds) {
		return conversationCode != null ? registry.read(conversationCode, operationIds) : List.of();
	}
}
