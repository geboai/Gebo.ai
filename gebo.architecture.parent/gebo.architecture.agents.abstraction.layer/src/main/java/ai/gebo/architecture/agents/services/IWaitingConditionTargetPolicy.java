/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.services;

import ai.gebo.architecture.agents.model.ConditionTarget;

/**
 * Says who a human in the loop request is waited from, when the tool that asked did
 * not: who runs agents in a conversation of its own (a process, a robot) knows the
 * people who answer for it. Asked when the run suspends, of the conditions handled as
 * a human in the loop process only.
 */
public interface IWaitingConditionTargetPolicy {

	/**
	 * @param conversationCode the conversation the run is in; may be null
	 * @return who may answer, or null to leave it to the usual answerers
	 */
	ConditionTarget targetOf(String conversationCode);
}
