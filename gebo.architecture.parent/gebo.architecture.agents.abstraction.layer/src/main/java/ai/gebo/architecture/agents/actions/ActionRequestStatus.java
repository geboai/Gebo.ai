/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.actions;

/** Where an action request is. */
public enum ActionRequestStatus {
	/** Nobody decided on it yet. */
	WAITING,
	/** A person allowed it, and the platform is performing it. */
	PERFORMING,
	/** Performed: what the called system answered is its result. */
	PERFORMED,
	/** Allowed, and it did not succeed: its result says why. */
	FAILED,
	/** A person refused it: nothing was called. */
	REFUSED
}
