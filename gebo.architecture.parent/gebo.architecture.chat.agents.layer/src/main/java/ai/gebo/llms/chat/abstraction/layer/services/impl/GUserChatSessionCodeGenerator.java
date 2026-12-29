/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.abstraction.layer.services.impl;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.persistence.IGCodeGeneratorEntityHandler;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;

/**
 * The code of a chat: the one made from its description, always followed by a
 * random part. Without it the first chat of a description would take the bare code,
 * and take it again once deleted: what is kept of the deleted chat, its condition
 * events for one, would be found as the new chat's.
 */
@Service
public class GUserChatSessionCodeGenerator implements IGCodeGeneratorEntityHandler<GUserChatSession> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GUserChatSessionCodeGenerator.class);

	@Override
	public Class<GUserChatSession> getAffectedClass() {
		return GUserChatSession.class;
	}

	@Override
	public boolean isAppliedToExtendingClass() {
		return true;
	}

	@Override
	public String generateCode(GUserChatSession entity, String pregeneratedCode) {
		final String code = pregeneratedCode + "-" + UUID.randomUUID();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Code of a new chat:" + code);
		}
		return code;
	}
}
