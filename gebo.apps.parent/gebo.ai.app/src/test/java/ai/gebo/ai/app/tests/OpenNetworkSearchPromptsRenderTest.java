/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.architecture.ai.model.ContextContentRequired;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.search.service.AbstractOpenNetworkSearchServiceImpl;
import ai.gebo.architecture.search.service.INativeSearchService;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.services.IGPromptContextProviders;

/**
 * The query planning templates of the services searching the open network (the
 * web search providers, the news searches and feeds) are rendered by the native
 * search callers - the deep search and the search agents of the networks - with
 * only {@code format}, the service's own template parameters, what the prompt
 * context providers fill and, in the user template, the question. A placeholder
 * none of them fills makes Spring AI refuse the template ("Not all variables
 * were replaced"), so the native query is never planned: this test renders each
 * template exactly with what those callers give.
 */
public class OpenNetworkSearchPromptsRenderTest extends AbstractBaseTestLLmsIntegrationTests {
	@Autowired
	IGPromptConfigDao promptsDao;
	@Autowired
	IGPromptContextProviders contextProviders;
	@Autowired
	List<ISearchService> searchServices;

	@Test
	public void theOpenNetworkQueryTemplatesRenderWithWhatTheNativeCallersFill() throws Exception {
		int checked = 0;
		for (ISearchService service : searchServices) {
			if (!(service instanceof AbstractOpenNetworkSearchServiceImpl<?>)
					|| !(service instanceof INativeSearchService<?, ?> nativeSearch)) {
				continue;
			}
			final String use = nativeSearch.getNativePromptTemplateUseCode();
			final GPromptTemplateConfig prompt = promptsDao.findByPromptUse(use);
			assertNotNull(prompt, "No template for the prompt use " + use + " of " + service.getId());
			// what the native callers give: the format, the service's own parameters
			final Map<String, Object> params = new HashMap<>();
			params.put("format", "THE FORMAT");
			params.putAll(nativeSearch.createCustomTemplateParamsMap(null, List.of()));
			// then the chat model: the context providers, the language, and in the user
			// template the question, the documents and the consolidated chat history
			final Map<String, Object> completed = new HashMap<>(contextProviders.complete(prompt, params, null));
			completed.put(IChatRequestContext.USER_LANGUAGE_PROMPT_PARAM, "en");
			assertDoesNotThrow(() -> new PromptTemplate(prompt.getSystemPromptTemplate()).render(completed),
					"The system template of " + use + " names a placeholder its callers do not fill");
			final Map<String, Object> user = new HashMap<>(completed);
			user.put(IChatRequestContext.USER_QUESTION_PROMPT_PARAM, "the question");
			user.put(IChatRequestContext.DOCUMENTS_PROMPT_PARAM, "");
			user.put(IChatRequestContext.CONSOLIDATED_HISTORY_PROMPT_PARAM, "");
			assertDoesNotThrow(() -> new PromptTemplate(prompt.getUserPromptTemplate()).render(user),
					"The user template of " + use + " names a placeholder its callers do not fill");
			// a query is planned from the question: no knowledge base documents are given to it
			assertFalse(prompt.getContextDocuments() == null
					|| prompt.getContextDocuments() == ContextContentRequired.REQUIRED,
					"The template of " + use + " asks for context documents it does not use");
			LOGGER.info("The query template " + use + " of " + service.getId() + " renders with what its callers fill");
			checked++;
		}
		final int found = checked;
		assertFalse(found == 0, "No open network search service was found to check");
	}
}
