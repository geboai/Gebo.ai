/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.architecture.ai.files.GConversationFile;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.model.base.GBaseObject;
import lombok.Data;
import lombok.EqualsAndHashCode;
import ai.gebo.model.annotations.EntityDescription;

/**
 * An action the agents asked for and did not perform: the call to a tool as the model
 * made it, who decides on it, what they decided and what came of it. Its code is the
 * operation identifier the agents were given.
 */
@Document
@Data
@EqualsAndHashCode(callSuper = true)
@EntityDescription(description = "An action the agents asked for and did not perform themselves, waiting for or holding a person's decision")
public class GActionRequest extends GBaseObject {
	private static final long serialVersionUID = 1L;

	private ActionRequestStatus status = ActionRequestStatus.WAITING;
	/** The conversation the agents worked in: it may be gone when the request is decided. */
	private String conversationCode = null;
	/** The owner of the conversation: the action is performed as them, with their rights. */
	private String owner = null;
	/** The run that asked, the same through its suspensions. */
	private String runCode = null;
	private String networkCode = null;
	private String agentName = null;
	/** What asked for it, in words, when it was no agent. */
	private String askedBy = null;
	/** Whether what asked for it goes on only with the outcome. */
	private boolean awaited = false;
	private String toolName = null;
	/** The arguments of the call, the JSON the model wrote. */
	private String toolInput = null;
	/** What is called and with what, as it was when it was asked for. */
	private List<ToolCallAttribute> attributes = new ArrayList<ToolCallAttribute>();
	/** Who decides; null for the owner, who the conversation is shared with, or an administrator. */
	private ConditionTarget target = null;
	private Date requestedAt = null;
	private String decidedBy = null;
	private Date decidedAt = null;
	/** What who decided wrote with the decision. */
	private String message = null;
	/** The identifier of the decision, told by its sender: sent again, it is the same decision. */
	private String decisionId = null;
	/** What the called system answered, or why it did not succeed. */
	private String result = null;
	/** The files the called system returned, kept in the conversation. */
	private List<GConversationFile> files = new ArrayList<GConversationFile>();
	private Date performedAt = null;
}
