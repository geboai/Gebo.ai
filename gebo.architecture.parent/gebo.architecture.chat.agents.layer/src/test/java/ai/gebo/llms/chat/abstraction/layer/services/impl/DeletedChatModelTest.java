/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.chat.abstraction.layer.model.GeboChatUserInfo;
import ai.gebo.llms.chat.abstraction.layer.repository.LLMGeneratedResourceRepository;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatResponseParsingFixerServiceRepository;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatStorageAreaService;
import ai.gebo.llms.chat.pipelines.service.IPipelineStepModelsService;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityService;

/**
 * A chat opened again after its model was deleted: its messages are answered by the
 * default chat model, and what the chat shows of its model is of that one.
 */
class DeletedChatModelTest {

	private final IGChatModelRuntimeConfigurationDao models = mock(IGChatModelRuntimeConfigurationDao.class);

	private GChatServiceImpl service() {
		return new GChatServiceImpl(models, mock(IGToolCallbackSourceRepositoryPattern.class),
				mock(IGPersistentObjectManager.class), mock(IGPromptConfigDao.class),
				mock(InteractionsContextService.class), mock(IGSecurityService.class),
				mock(IGChatResponseParsingFixerServiceRepository.class), mock(IGChatStorageAreaService.class),
				mock(LLMGeneratedResourceRepository.class), mock(IGKnowledgebaseVisibilityService.class),
				mock(IGChatSessionLifeCycleService.class), mock(IGTextToSpeechModelRuntimeConfigurationDao.class),
				mock(IGTranscriptModelRuntimeConfigurationDao.class), mock(IGSecurityAuditLoggerService.class), null,
				null, mock(IPipelineStepModelsService.class));
	}

	private static IGConfigurableChatModel model(String code) {
		final GBaseChatModelChoice choice = new GBaseChatModelChoice();
		choice.setCode(code + "-choice");
		final GBaseChatModelConfig config = new GBaseChatModelConfig();
		config.setModelTypeCode(code + "-type");
		config.setChoosedModel(choice);
		final IGConfigurableChatModel model = mock(IGConfigurableChatModel.class);
		when(model.getCode()).thenReturn(code);
		when(model.getConfig()).thenReturn(config);
		return model;
	}

	@Test
	void theModelOfTheChatIsShownWhileThereIsOne() throws Exception {
		final IGConfigurableChatModel own = model("own");
		final IGConfigurableChatModel byDefault = model("default");
		when(models.findByCode("own")).thenReturn(own);
		when(models.defaultHandler()).thenReturn(byDefault);

		assertEquals("own-choice", service().getChatModelUserInfo("own", null).getChatModelChoice().getCode());
		assertEquals("own-choice", service().getChatModelMetaInfo("own").getCode());
		assertEquals("own", service().getProviderCapabilities("own", null).configurationCode);
	}

	@Test
	void theDefaultModelIsShownOnceTheOneOfTheChatIsDeleted() throws Exception {
		final IGConfigurableChatModel byDefault = model("default");
		when(models.defaultHandler()).thenReturn(byDefault);

		final GeboChatUserInfo infos = service().getChatModelUserInfo("deleted", null);
		assertEquals("default-type", infos.getProviderId());
		assertSame(byDefault.getConfig().getChoosedModel(), infos.getChatModelChoice());
		assertSame(byDefault.getConfig().getChoosedModel(), service().getChatModelMetaInfo("deleted"));
		assertEquals("default", service().getProviderCapabilities("deleted", null).configurationCode);
	}

	@Test
	void withNoModelAtAllTheChatStillOpens() throws Exception {
		final GeboChatUserInfo infos = service().getChatModelUserInfo("deleted", null);

		assertNotNull(infos);
		assertNull(infos.getProviderId());
		assertNull(infos.getChatModelChoice());
		assertNull(service().getChatModelMetaInfo("deleted"));
		assertNull(service().getProviderCapabilities("deleted", null));
	}
}
