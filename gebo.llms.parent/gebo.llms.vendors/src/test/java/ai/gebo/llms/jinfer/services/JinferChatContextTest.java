/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.qxotic.jinfer.ContentKey;
import com.qxotic.jinfer.ContextConfiguration;
import com.qxotic.jinfer.LanguageModel;
import com.qxotic.jinfer.chat.LoadedModel;
import com.qxotic.toknroll.Tokenizer;

/** The context window a chat pipeline really gets, resolved as jinfer resolves it. */
class JinferChatContextTest {

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static LoadedModel<?> modelOfMaximum(int max) {
		final ContextConfiguration configuration = mock(ContextConfiguration.class);
		when(configuration.maxContextLength()).thenReturn(max);
		final LanguageModel model = mock(LanguageModel.class);
		when(model.configuration()).thenReturn(configuration);
		return new LoadedModel(model, mock(Tokenizer.class), "", Set.of(), new ContentKey("test"), Optional.empty(),
				LoadedModel.SamplingDefaults.NONE);
	}

	@Test
	void minusOneIsTheModelsMaximum() {
		assertEquals(32768, JinferChatModelConfigurationSupportService.resolvedContext(-1, modelOfMaximum(32768)));
	}

	@Test
	void notSetIsTheDefaultCappedByTheModel() {
		assertEquals(4096, JinferChatModelConfigurationSupportService.resolvedContext(null, modelOfMaximum(32768)));
		assertEquals(2048, JinferChatModelConfigurationSupportService.resolvedContext(null, modelOfMaximum(2048)));
	}

	@Test
	void anExplicitCapacityIsItself() {
		assertEquals(16000, JinferChatModelConfigurationSupportService.resolvedContext(16000, modelOfMaximum(32768)));
	}

	@Test
	void weightsThatDoNotSayTheirMaximum() {
		assertEquals(4096, JinferChatModelConfigurationSupportService.resolvedContext(null, new Object()));
		assertEquals(8000, JinferChatModelConfigurationSupportService.resolvedContext(8000, null));
		// the maximum is unknown: no window is claimed, the configured fallback applies
		assertNull(JinferChatModelConfigurationSupportService.resolvedContext(-1, null));
	}
}
