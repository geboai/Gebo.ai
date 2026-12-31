/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.tools;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * A field of a drafted entity holding the code of something the entity's class cannot
 * declare a reference to ({@link ai.gebo.model.annotations.GObjectReference}), as the
 * usernames of a users group: whoever declares the tool tells how that code is looked
 * for. A draft whose field, a code or a list of them, names one that is not there goes
 * back to the model.
 *
 * @param field what the field is called in the entity
 * @param named what its code is the one of, as the model reads it: "user"
 * @param there whether there is one with the code given the current user may name
 */
public record DraftedCode(String field, String named, Predicate<String> there) {
	public DraftedCode {
		Objects.requireNonNull(field, "The field is required");
		Objects.requireNonNull(named, "What the field names is required: the model reads it");
		Objects.requireNonNull(there, "Who tells whether the code is there is required: it comes from the model");
	}

	/**
	 * A field whose code no tool tells the model, as the one of a stored credential: any
	 * value the model gives was made up, and the user chooses it in the form.
	 */
	public static DraftedCode chosenByTheUser(String field, String named) {
		return new DraftedCode(field, named, code -> false);
	}
}
