/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.service;

import ai.gebo.llms.chat.pipelines.model.ConversationOpeningGenerationBrief;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;

/**
 * What a pipeline opens its conversations with: a bean for each pipeline that has
 * something to say before the person writes. Whether it is used, and how, is in the
 * configuration of the pipeline
 * ({@link ai.gebo.llms.chat.pipelines.model.ChatPipelineConfiguration#getConversationOpening()}).
 * <p>
 * Both methods are called as the person opening the conversation: what they tell is
 * what that person may know.
 */
public interface IPipelineConversationOpeningProviderService {
	public String getPipelineId();

	/**
	 * The introduction and the suggestions chosen by the provider's own code, in
	 * English, with the ids their translations are found by. Shown as they are in
	 * {@link ConversationOpeningMode#FIXED}; in {@link ConversationOpeningMode#GENERATED}
	 * its introduction is shown while the model writes, and the whole of it when the
	 * model gives nothing. Null when there is nothing to open with for the person asking.
	 */
	public ConversationOpening getFixedOpening(String chatProfileCode);

	/**
	 * What the model is told to write the opening from; null when the provider has
	 * nothing to tell, the fixed opening being the one shown then.
	 */
	public default ConversationOpeningGenerationBrief getGenerationBrief(String chatProfileCode) {
		return null;
	}
}
