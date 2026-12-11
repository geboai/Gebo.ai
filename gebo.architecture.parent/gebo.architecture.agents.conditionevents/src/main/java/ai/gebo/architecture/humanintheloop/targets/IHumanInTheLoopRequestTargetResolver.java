/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.humanintheloop.targets;

import ai.gebo.architecture.agents.model.ConditionTarget;

/**
 * Says who a human in the loop request is waited from, for the conversations it
 * knows: what runs agents in a conversation of its own, with nobody in it, names
 * here the people who answer for it, instead of leaving the request to who can
 * open the conversation.
 * <p>
 * The tools that ask a person call every resolver of the installation with the
 * conversation they are called in, also when the run was resumed after an
 * earlier answer; the first that names somebody decides. Decided by code,
 * never by the model.
 */
public interface IHumanInTheLoopRequestTargetResolver {

	/**
	 * Who a request asked in a conversation is waited from.
	 *
	 * @param conversationCode the conversation the tool is called in
	 * @return the users and groups that may answer, or null when the conversation
	 *         is none of this resolver's business
	 */
	ConditionTarget targetOf(String conversationCode);
}
