/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.model.ui;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A first question suggested to the person: choosing it sends it as their own message. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationOpeningSuggestion {
	/**
	 * What tells the suggestion from the others of its opening: with the opening's id,
	 * the key its translations are found by. Null in a generated one.
	 */
	private String id = null;
	/** The short text the person chooses it by; the question itself when null. */
	private String label = null;
	/** The message sent, written as the person would write it. */
	@NotNull
	private String question = null;
}
