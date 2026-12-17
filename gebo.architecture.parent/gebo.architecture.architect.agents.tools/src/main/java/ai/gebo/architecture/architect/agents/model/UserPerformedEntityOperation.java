/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * What the user did: the value the run waits for. It is what the client told, so
 * whoever acts on the entity reads it again by its code, with the user's
 * permissions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPerformedEntityOperation {
	/** The entity worked on; null when the user skipped the operation. */
	private EntityReference reference = null;
	private UserEntityEventOperation performedOperation = null;

	/** Read by the model when the run goes on, after "It came: ". */
	@Override
	public String toString() {
		if (performedOperation == null || performedOperation == UserEntityEventOperation.SKIP) {
			return "the user skipped the operation: it was not done";
		}
		final StringBuilder text = new StringBuilder("the user completed the ").append(performedOperation);
		if (reference != null) {
			text.append(" of the entry with code: ").append(reference.getCode());
			if (reference.getDescription() != null) {
				text.append(", description: ").append(reference.getDescription());
			}
		}
		return text.toString();
	}
}
