/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


package ai.gebo.llms.openai_compat.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.abstraction.layer.services.impl.LLMTypeFiltrerImpl;
import ai.gebo.llms.abstraction.layer.services.impl.LLMTypeFiltrerRepositoryPatternImpl;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAIEmbeddingModelTypeConfig;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPIEmbeddingModelChoice;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPIEmbeddingModelConfig;
import ai.gebo.model.OperationStatus;

/**
 * A provider whose list tells the kind of each model (OpenRouter, regolo.ai) is
 * offered with all its embedding models, whatever their names.
 */
class EmbeddingModelsListedByKindTest {
	private final ModelsListProviderProxyService lists = mock(ModelsListProviderProxyService.class);
	private final GenericOpenAIAPIEmbeddingModelConfig config = new GenericOpenAIAPIEmbeddingModelConfig();

	@Test
	void anEmbeddingModelNotNamedSoIsOffered() {
		final List<String> listed = List.of("qwen/qwen3-embedding-8b", "baai/bge-m3", "mongodb/voyage-4",
				"intfloat/multilingual-e5-large");
		assertEquals(listed, lookup(OperationStatus.of(Stream.of(listed.toArray(String[]::new)).map(code -> {
			final GenericOpenAIAPIEmbeddingModelChoice choice = new GenericOpenAIAPIEmbeddingModelChoice();
			choice.setCode(code);
			return choice;
		}).toList())).getResult().stream().map(GenericOpenAIAPIEmbeddingModelChoice::getCode).toList());
	}

	@Test
	void aListThatCouldNotBeReadIsAnError() {
		assertTrue(lookup(OperationStatus.ofError("Problem retrieving models list", "401")).isHasErrorMessages());
	}

	private OperationStatus<List<GenericOpenAIAPIEmbeddingModelChoice>> lookup(
			OperationStatus<List<GenericOpenAIAPIEmbeddingModelChoice>> answered) {
		final GenericOpenAIEmbeddingModelTypeConfig type = new GenericOpenAIEmbeddingModelTypeConfig();
		type.setCode("embedding-openrouter.ai");
		type.setProviderId("openrouter.ai");
		type.setModelsListProvider("openrouter-ai-models-list");
		when(lists.geModels(eq("openrouter-ai-models-list"), eq(config), eq(GenericOpenAIAPIEmbeddingModelChoice.class),
				any())).thenReturn(answered);
		return new GenericOpenAIAPIEmbeddingModelConfigurationSupportService(type, null, null, null, null, lists, null,
				null, new LLMTypeFiltrerRepositoryPatternImpl(List.of(new LLMTypeFiltrerImpl())), null, null)
				.getModelChoices(config);
	}
}
