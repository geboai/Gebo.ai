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
import java.util.Date;
import java.util.List;

import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import lombok.Data;

/**
 * A run of agents waiting for a human in the loop answer, as the panel
 * shows it to answer it: the requests the user may answer in the
 * very state the chat's answer form reads, each marked once some source
 * already answered it.
 */
@Data
public class HumanInTheLoopRequestView {
	private String blockCode = null;
	private String conversationCode = null;
	/** Whether the user may open the conversation: its owner, or shared with them. */
	private boolean conversationAccessible = false;
	/**
	 * The conversation's description, to tell it from the owner's other ones;
	 * only to who may open the conversation.
	 */
	private String conversationDescription = null;
	private String networkCode = null;
	private Date suspendedAt = null;
	private Date earliestExpiryAt = null;
	/**
	 * The human in the loop requests handled as a process the user may answer,
	 * the chat's answer form's input: only them, a clarification being answered
	 * in the conversation alone, a request waited from others by them.
	 */
	private NetworkOfAgentsSuspendedState state = null;
	/**
	 * The other requests handled as a process the run waits for and nobody
	 * answered yet, waited from others, said whom; the run resumes only once the
	 * mandatory ones are answered.
	 */
	private List<String> alsoWaitingFor = new ArrayList<String>();
	/**
	 * How many conditions the run still waits for that the view does not list: the
	 * ones not handled as a human in the loop process, such as a clarification
	 * answered in the conversation.
	 */
	private int otherConditionsWaiting = 0;
}
