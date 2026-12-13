/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.ai.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.ai.config.GPromptTemplateEditingConfig;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGPromptUseInfoDao;
import ai.gebo.model.OperationStatus;

/**
 * Pins the copy of a prompt template: stored under a prompt use not yet in the
 * system, with the texts, language and model of the original, editable and never
 * hidden; refused for a hidden or missing template, a prompt use already in the
 * system and when the editing is disabled.
 */
class GPromptTemplatesCopyServiceImplTest {
	private final Map<String, GPromptTemplateConfig> declared = new LinkedHashMap<>();
	private final Map<String, GPromptTemplateConfig> stored = new LinkedHashMap<>();
	private final List<GPromptUseInfo> useInfos = new ArrayList<>();
	private final GPromptTemplateEditingConfig editingConfig = new GPromptTemplateEditingConfig();
	private GPromptTemplatesCopyServiceImpl service;

	@SuppressWarnings("unchecked")
	@BeforeEach
	void setUp() {
		editingConfig.setEditingEnabled(true);
		IGPromptConfigDao dao = mock(IGPromptConfigDao.class);
		when(dao.findByCode(any())).thenAnswer(
				x -> stored.containsKey(x.getArgument(0)) ? stored.get(x.getArgument(0)) : declared.get(x.getArgument(0)));
		when(dao.getConfigurations()).thenAnswer(x -> {
			List<GPromptTemplateConfig> all = new ArrayList<>(declared.values());
			all.addAll(stored.values());
			return all;
		});
		when(dao.insert(any())).thenAnswer(x -> {
			GPromptTemplateConfig config = x.getArgument(0);
			if (stored.containsKey(config.getCode())) {
				throw new IllegalStateException("duplicate key " + config.getCode());
			}
			stored.put(config.getCode(), config);
			return config;
		});
		IGPromptUseInfoDao useInfoDao = mock(IGPromptUseInfoDao.class);
		when(useInfoDao.getConfigurations()).thenAnswer(x -> useInfos);
		when(useInfoDao.findByCode(any())).thenAnswer(
				x -> useInfos.stream().filter(u -> u.getCode().equals(x.getArgument(0))).findFirst().orElse(null));
		ObjectProvider<IGPromptConfigDao> daoProvider = mock(ObjectProvider.class);
		when(daoProvider.getIfAvailable()).thenReturn(dao);
		ObjectProvider<IGPromptUseInfoDao> useInfoProvider = mock(ObjectProvider.class);
		when(useInfoProvider.getIfAvailable()).thenReturn(useInfoDao);
		service = new GPromptTemplatesCopyServiceImpl(editingConfig, daoProvider, useInfoProvider);
	}

	/** A template of the library, of a use described by a prompt use info. */
	private GPromptTemplateConfig declaredTemplate() {
		GPromptTemplateConfig template = GPromptTemplateConfig.of("You are {role}", "Answer {query}", "standard-rag-prompt");
		template.setLangCode("it");
		template.setModelCode("gpt-5.2");
		template.setConfigDeclarated(true);
		declared.put(template.getCode(), template);
		GPromptUseInfo info = new GPromptUseInfo();
		info.setCode("standard-rag-prompt");
		info.setDescription("Standard RAG prompt");
		info.setModule("chat");
		useInfos.add(info);
		return template;
	}

	@Test
	void theCopyIsStoredUnderTheNewUseWithTheTextsLanguageAndModelOfTheOriginal() {
		GPromptTemplateConfig original = declaredTemplate();

		OperationStatus<GPromptTemplateConfig> status = service.copyPromptTemplate(original.getCode(), " my-rag-prompt ");

		GPromptTemplateConfig copy = status.getResult();
		assertNotNull(copy);
		assertFalse(status.isHasErrorMessages());
		assertEquals("my-rag-prompt", copy.getPromptUse());
		assertEquals("MY-RAG-PROMPT-IT--|--GPT-5.2", copy.getCode());
		assertEquals("You are {role}", copy.getSystemPromptTemplate());
		assertEquals("Answer {query}", copy.getUserPromptTemplate());
		assertEquals("it", copy.getLangCode());
		assertEquals("gpt-5.2", copy.getModelCode());
		assertEquals("Standard RAG prompt (copy)", copy.getDescription(), "named after the description of its use");
		assertNull(copy.getConfigDeclarated(), "stored and editable");
		assertNull(copy.getHidden());
		assertTrue(stored.containsKey(copy.getCode()));
		// the original is untouched
		assertEquals("standard-rag-prompt", original.getPromptUse());
		assertEquals(Boolean.TRUE, original.getConfigDeclarated());
	}

	@Test
	void theCopyOfACopyIsNamedAfterTheRootDescription() {
		GPromptTemplateConfig original = declaredTemplate();
		GPromptTemplateConfig first = service.copyPromptTemplate(original.getCode(), "first-copy").getResult();

		GPromptTemplateConfig second = service.copyPromptTemplate(first.getCode(), "second-copy").getResult();

		assertEquals("Standard RAG prompt (copy)", second.getDescription());
	}

	@Test
	void aPromptUseAlreadyInTheSystemIsRefusedWhateverItsCase() {
		GPromptTemplateConfig original = declaredTemplate();

		OperationStatus<GPromptTemplateConfig> sameUse = service.copyPromptTemplate(original.getCode(),
				"STANDARD-RAG-prompt");
		assertNull(sameUse.getResult());
		assertTrue(sameUse.isHasErrorMessages());

		// a use described by a prompt use info, even with no template
		GPromptUseInfo info = new GPromptUseInfo();
		info.setCode("documented-use");
		info.setDescription("Documented");
		info.setModule("chat");
		useInfos.add(info);
		OperationStatus<GPromptTemplateConfig> documented = service.copyPromptTemplate(original.getCode(),
				"Documented-Use");
		assertNull(documented.getResult());
		assertTrue(documented.isHasErrorMessages());
		assertTrue(stored.isEmpty(), "nothing is stored");
	}

	@Test
	void aHiddenTemplateIsNotCopied() {
		GPromptTemplateConfig original = declaredTemplate();
		original.setHidden(true);

		OperationStatus<GPromptTemplateConfig> status = service.copyPromptTemplate(original.getCode(), "my-use");

		assertNull(status.getResult());
		assertTrue(status.isHasErrorMessages());
		assertTrue(stored.isEmpty());
	}

	@Test
	void nothingIsCopiedWhenTheEditingIsDisabled() {
		GPromptTemplateConfig original = declaredTemplate();
		editingConfig.setEditingEnabled(false);

		OperationStatus<GPromptTemplateConfig> status = service.copyPromptTemplate(original.getCode(), "my-use");

		assertNull(status.getResult());
		assertTrue(status.isHasErrorMessages());
		assertTrue(stored.isEmpty());
	}

	@Test
	void aMissingTemplateOrUseIsRefused() {
		GPromptTemplateConfig original = declaredTemplate();

		assertTrue(service.copyPromptTemplate("missing", "my-use").isHasErrorMessages());
		assertTrue(service.copyPromptTemplate(null, "my-use").isHasErrorMessages());
		assertTrue(service.copyPromptTemplate(original.getCode(), " ").isHasErrorMessages());
		assertTrue(service.copyPromptTemplate(original.getCode(), null).isHasErrorMessages());
		assertTrue(stored.isEmpty());
	}
}
