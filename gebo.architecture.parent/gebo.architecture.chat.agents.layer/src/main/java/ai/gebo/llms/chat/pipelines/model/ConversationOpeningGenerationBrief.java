/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.model;

import lombok.Data;

/**
 * What a pipeline tells the model that writes its opening
 * ({@link ConversationOpeningMode#GENERATED}): who answers in the conversation, how
 * things stand now and what the first questions should lead to.
 */
@Data
public class ConversationOpeningGenerationBrief {
	/** How many suggestions are asked for when the brief does not say. */
	public static final int DEFAULT_MAX_SUGGESTIONS = 4;
	/** Who the person talks to in the conversation and what it is for. */
	private String assistant = null;
	/** How things stand now, as the opening is written: what the suggestions are fitted to. */
	private String situation = null;
	/** What the introduction says and what the suggested questions lead to. */
	private String guidance = null;
	private int maxSuggestions = DEFAULT_MAX_SUGGESTIONS;
}
