/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.chat.abstraction.layer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;

/**
 * The chat model of a chat profile, as a chat of the profile resolves it when the
 * chat has no model of its own: the model the profile chooses, else (none chosen,
 * or the chosen one no longer configured) the default chat model.
 */
public final class ChatProfileModels {
	private static final Logger LOGGER = LoggerFactory.getLogger(ChatProfileModels.class);

	private ChatProfileModels() {
	}

	/**
	 * The model answering the chats of the profile; null when the profile chooses
	 * none that is configured and the system has no default chat model.
	 */
	public static IGConfigurableChatModel modelOf(GChatProfileConfiguration profile,
			IGChatModelRuntimeConfigurationDao chatModels) {
		if (chatModels == null) {
			return null;
		}
		IGConfigurableChatModel model = null;
		if (profile != null && profile.getChatModelReference() != null) {
			model = chatModels.findByModelReference(profile.getChatModelReference());
			if (model == null && LOGGER.isDebugEnabled()) {
				LOGGER.debug("modelOf(...) chat profile:" + profile.getCode() + " chooses the chat model:"
						+ profile.getChatModelReference().getCode() + " that is not configured, the default is used");
			}
		}
		if (model == null) {
			model = chatModels.defaultHandler();
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("modelOf(...) chat profile:" + (profile != null ? profile.getCode() : null) + " => "
					+ (model != null ? model.getCode() : null));
		}
		return model;
	}
}
