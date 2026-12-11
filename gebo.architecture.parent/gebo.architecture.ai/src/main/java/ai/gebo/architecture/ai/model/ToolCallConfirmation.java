/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.model;

/** What comes before a call to a tool, as who registered or configured the tool decided. */
public enum ToolCallConfirmation {
	/** Nothing: the call is made as the model makes it. */
	NOT_NEEDED,
	/** A person allows it, and the agents stop until they answer. */
	AGENTS_WAIT,
	/**
	 * It is an action request: the agents go on, told its operation identifier; a person
	 * decides on it later, and the platform performs it once it is allowed.
	 */
	ACTION_REQUEST;
}
