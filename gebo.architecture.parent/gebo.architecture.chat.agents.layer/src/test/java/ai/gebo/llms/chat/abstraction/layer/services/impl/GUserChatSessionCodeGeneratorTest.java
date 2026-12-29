/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.abstraction.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.persistence.impl.GCodeGeneratorEntityHandlerRepositoryPatternImpl;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;

class GUserChatSessionCodeGeneratorTest {
	private static final String UUID_PATTERN = "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}";
	private final GUserChatSessionCodeGenerator generator = new GUserChatSessionCodeGenerator();

	@Test
	void theFirstChatOfADescriptionHasARandomPartAndNoTwoShareIt() {
		String first = generator.generateCode(new GUserChatSession(), "chat-with-a-model");
		String second = generator.generateCode(new GUserChatSession(), "chat-with-a-model");

		assertTrue(first.matches("chat-with-a-model-" + UUID_PATTERN), first);
		assertNotEquals(first, second);
	}

	@Test
	void thePersistenceLayerPicksItForAChat() {
		assertSame(generator, new GCodeGeneratorEntityHandlerRepositoryPatternImpl(List.of(generator))
				.getAppliableFor(new GUserChatSession()));
	}
}
