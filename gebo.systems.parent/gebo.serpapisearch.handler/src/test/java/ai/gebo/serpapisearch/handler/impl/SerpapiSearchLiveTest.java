/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.serpapisearch.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import ai.gebo.architecture.search.config.SearchCallsConfig;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.serpapisearch.handler.config.SerpapiSearchHandlerConfig;
import ai.gebo.serpapisearch.handler.model.GSerpapiSearchApiCredentials;
import ai.gebo.serpapisearch.handler.model.SerpapiNativeSearchQuery;
import ai.gebo.serpapisearch.handler.repository.GSerpapiSearchApiCredentialsRepository;

/**
 * Against the real SerpApi service. The wrong key, which needs no account, is
 * tested in the application (WebSearchProvidersRefuseAWrongKeyIntegrationTest). The search cases need an API
 * key in GEBO_LIVE_SERPAPI_API_KEY: they search as the platform does, through the search service,
 * one search each of the plan.
 */
class SerpapiSearchLiveTest {
	private static final String KEY_VARIABLE = "GEBO_LIVE_SERPAPI_API_KEY";

	private static SerpapiSearchApi realApi() {
		return new SerpapiSearchApi(new SearchCallsConfig(), new RestTemplateWrapperService());
	}

	/** The search service on the real API, its settings the key of the environment */
	private static SerpapiSearchServiceImpl realService() throws Exception {
		GSerpapiSearchApiCredentials credentials = new GSerpapiSearchApiCredentials();
		credentials.setSecretCode("live-test-secret");
		GSerpapiSearchApiCredentialsRepository repository = mock(GSerpapiSearchApiCredentialsRepository.class);
		when(repository.findAll()).thenReturn(List.of(credentials));
		when(repository.count()).thenReturn(1L);
		GeboTokenContent token = new GeboTokenContent();
		token.setToken(System.getenv(KEY_VARIABLE));
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		when(secrets.getSecretContentById("live-test-secret")).thenReturn(token);
		return new SerpapiSearchServiceImpl(realApi(), new SerpapiSearchHandlerConfig(), repository, secrets);
	}


	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void aSearchFindsCitablePages() throws Exception {
		SerpapiSearchServiceImpl service = realService();
		SearchQuery query = new SearchQuery();
		query.setQueryText("open source large language models");
		assertCitable(service.search(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void aNativeSearchWithItsOptionsFindsCitablePages() throws Exception {
		SerpapiSearchServiceImpl service = realService();
		SerpapiNativeSearchQuery query = new SerpapiNativeSearchQuery();
		query.setSearchedTexts(List.of("open source large language models"));
		query.setGl("us");
		query.setHl("en");
		assertCitable(service.nativeSearch(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	/** What the chat cites and reads: a web link, a name, the system and the component it came from */
	private static void assertCitable(List<SearchResult> results, String serviceId) {
		assertNotNull(results);
		assertFalse(results.isEmpty(), "no results");
		for (SearchResult r : results) {
			final String uri = r.getResultReference().getUri();
			assertTrue(uri != null && uri.startsWith("http"), "result without link: " + uri);
			assertTrue(r.getResultReference().getName() != null && !r.getResultReference().getName().isBlank(),
					"result without name: " + uri);
			assertEquals(serviceId, r.getSystemConfigurationCode(), uri);
			assertNotNull(r.getOriginComponent(), "result without origin: " + uri);
		}
	}
}
