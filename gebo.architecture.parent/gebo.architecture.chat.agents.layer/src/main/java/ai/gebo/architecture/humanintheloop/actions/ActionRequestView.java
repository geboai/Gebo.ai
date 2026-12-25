/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import java.util.Date;
import java.util.List;

import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import lombok.Data;

/** An action request as the people who follow it read it, decided or not. */
@Data
public class ActionRequestView {
	/** The operation identifier, the one the agents were given. */
	private String operationId = null;
	private ActionRequestStatus status = null;
	/** What it does, in a line. */
	private String action = null;
	private String toolName = null;
	/** What is called and with what. */
	private List<ToolCallAttribute> attributes = null;
	/** Who the agents worked for. */
	private String owner = null;
	private String networkCode = null;
	/** What asked for it, in words, when it was no agent. */
	private String askedBy = null;
	/** Whether what asked for it goes on only with the outcome. */
	private boolean awaited = false;
	private String conversationCode = null;
	/** Whether who reads it may open the conversation, when it still exists. */
	private boolean conversationAccessible = false;
	/** Whether who reads it may decide on it, while it waits. */
	private boolean decidable = false;
	private Date requestedAt = null;
	private String decidedBy = null;
	private Date decidedAt = null;
	private String message = null;
	/** What the called system answered, or why it did not succeed. */
	private String result = null;
	private Date performedAt = null;
}
