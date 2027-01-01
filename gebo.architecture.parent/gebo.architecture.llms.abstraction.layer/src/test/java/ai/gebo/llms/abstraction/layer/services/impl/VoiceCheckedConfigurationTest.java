/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.abstraction.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelInputModality;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck.Outcome;
import ai.gebo.llms.abstraction.layer.services.GChatModelInputModalitiesResolver;
import ai.gebo.llms.abstraction.layer.services.GModelVoiceTests;
import ai.gebo.model.OperationStatus;

/** What the test of the voice of a model changes in its configuration. */
class VoiceCheckedConfigurationTest {

	private static GModelVoiceCheck check(Outcome outcome) {
		GModelVoiceCheck check = new GModelVoiceCheck();
		check.setOutcome(outcome);
		return check;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static List<GModelInputModality> inputs(Outcome outcome, List<GModelInputModality> published,
			List<GModelInputModality> declared) {
		GChatModelInputModalitiesResolver resolver = mock(GChatModelInputModalitiesResolver.class);
		when(resolver.of(any(), any())).thenReturn(published);
		ObjectProvider provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(resolver);
		GChatModelRuntimeConfigurationDaoImpl dao = new GChatModelRuntimeConfigurationDaoImpl();
		dao.inputModalitiesResolver = provider;
		GBaseChatModelConfig config = new GBaseChatModelConfig();
		config.setVoiceCheck(check(outcome));
		config.setInputModalities(declared);
		dao.voiceChecked(config, true);
		return config.getInputModalities();
	}

	@Test
	void aChatModelThatHearsAcceptsAudioUnlessSomeoneSaidOtherwise() {
		GModelInputModality text = GModelInputModality.TEXT, image = GModelInputModality.IMAGE,
				audio = GModelInputModality.AUDIO;
		assertEquals(List.of(text, audio), inputs(Outcome.PASSED, null, null));
		assertEquals(List.of(text, image, audio), inputs(Outcome.PASSED, List.of(text, image), null));
		// what the editor filled in by itself is nobody's choice
		assertEquals(List.of(text, image, audio), inputs(Outcome.PASSED, List.of(text, image), List.of(image, text)));
		assertEquals(List.of(text), inputs(Outcome.PASSED, List.of(text, image), List.of(text)));
		assertEquals(List.of(text), inputs(Outcome.PASSED, null, List.of(text)));
		assertEquals(null, inputs(Outcome.FAILED, null, null));
	}

	@Test
	void aNewTranscriptionModelIsTheDefaultOnlyWhenItHeard() {
		for (Outcome outcome : Outcome.values()) {
			for (boolean added : new boolean[] { true, false }) {
				GBaseTranscriptModelConfig config = new GBaseTranscriptModelConfig();
				config.setDefaultModel(true);
				config.setVoiceCheck(check(outcome));
				new GTranscriptModelRuntimeConfigurationDaoimpl().voiceChecked(config, added);
				boolean kept = !added || outcome == Outcome.PASSED;
				assertEquals(kept, config.getDefaultModel(), outcome + " new=" + added);
				OperationStatus<GBaseTranscriptModelConfig> saved = GModelVoiceTests.saved(config, true);
				assertEquals(!kept, saved.isHasWarnMessages());
				assertFalse(saved.isHasErrorMessages());
				assertTrue(saved.getResult() == config);
			}
		}
	}
}
