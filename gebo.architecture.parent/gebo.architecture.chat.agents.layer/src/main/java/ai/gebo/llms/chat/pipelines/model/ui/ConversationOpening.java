/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.model.ui;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * What a pipeline shows in a conversation nobody wrote in yet: a short introduction
 * and the first questions it suggests. Nothing of it is part of the conversation: a
 * chosen suggestion is sent as any message of the person.
 */
@Data
public class ConversationOpening {
	private String pipelineId = null;
	/** The mode the pipeline is configured with; {@link ConversationOpeningMode#NONE} when it opens with nothing. */
	@NotNull
	private ConversationOpeningMode mode = ConversationOpeningMode.NONE;
	/**
	 * Which of its openings the provider chose (the state it found): with the
	 * suggestions' ids, the key the translations of a fixed opening are found by.
	 */
	private String openingId = null;
	/** Whether a model wrote the texts, in the language of the person: they are shown as they are. */
	private boolean generated = false;
	private String introduction = null;
	@NotNull
	private List<ConversationOpeningSuggestion> suggestions = new ArrayList<>();

	/** The opening of a pipeline that opens with nothing. */
	public static ConversationOpening none(String pipelineId) {
		final ConversationOpening opening = new ConversationOpening();
		opening.setPipelineId(pipelineId);
		return opening;
	}
}
