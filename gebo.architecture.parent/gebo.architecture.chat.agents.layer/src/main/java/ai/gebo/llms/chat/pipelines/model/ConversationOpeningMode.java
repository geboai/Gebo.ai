/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.model;

/**
 * How a pipeline opens a conversation nobody wrote in yet, chosen in the configuration
 * of the pipeline ({@link ChatPipelineConfiguration#getConversationOpening()}).
 */
public enum ConversationOpeningMode {
	/** Nothing is shown: the person writes the first message. */
	NONE,
	/**
	 * The introduction and the suggested first questions are the ones the pipeline's
	 * provider chooses by its own code: no model is called.
	 */
	FIXED,
	/**
	 * The introduction and the suggested first questions are written by a model, from
	 * what the pipeline's provider tells of the situation, in the language of the
	 * interface of the person. The provider's own introduction is shown while the model
	 * writes, and its own suggestions when the model gives none.
	 */
	GENERATED
}
