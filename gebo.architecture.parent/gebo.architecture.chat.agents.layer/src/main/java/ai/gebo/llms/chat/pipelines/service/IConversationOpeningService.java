/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.service;

import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;

/**
 * What a conversation nobody wrote in yet opens with, by the mode the configuration of
 * its pipeline chooses ({@link ConversationOpeningMode}) and what the pipeline's
 * provider tells ({@link IPipelineConversationOpeningProviderService}).
 */
public interface IConversationOpeningService {
	/**
	 * The opening of the pipeline (the default one for a null code), at once and
	 * without a model call: the provider's fixed one, with the mode of the pipeline. A
	 * pipeline configured with no opening, or having no provider, opens with nothing
	 * ({@link ConversationOpeningMode#NONE}).
	 */
	public ConversationOpening getConversationOpening(String pipelineCode, String chatProfileCode)
			throws ChatPipelineException;

	/**
	 * The opening a model writes for a pipeline configured as
	 * {@link ConversationOpeningMode#GENERATED}, in the language of the code (the
	 * language of the interface of the person). What
	 * {@link #getConversationOpening(String, String)} gives in any other mode, and
	 * whenever the model gives nothing to show.
	 */
	public ConversationOpening generateConversationOpening(String pipelineCode, String chatProfileCode,
			String languageCode) throws ChatPipelineException;
}
