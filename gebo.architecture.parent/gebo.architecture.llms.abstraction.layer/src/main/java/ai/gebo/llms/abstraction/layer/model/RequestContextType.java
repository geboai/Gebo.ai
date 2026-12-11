/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.abstraction.layer.model;

/**
 * In what context a request is answered: whether the agents that answer it can put a
 * question to the person who wrote it. A request that does not say is a
 * {@link #CHAT}.
 */
public enum RequestContextType {
	/** A person is in the conversation: what needs a confirmation is asked there. */
	CHAT,
	/**
	 * A service asked, with nobody in the conversation: what needs a confirmation is
	 * validated by a human in the loop, among the requests that wait for them.
	 */
	NON_INTERACTIVE_SERVICE;

	/** The type, {@link #CHAT} when it is not said. */
	public static RequestContextType orChat(RequestContextType type) {
		return type != null ? type : CHAT;
	}
}
