/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.searxngsearch.handler.impl;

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
import ai.gebo.model.OperationStatus;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.searxngsearch.handler.config.SearxngSearchHandlerConfig;
import ai.gebo.searxngsearch.handler.model.GSearxngSearchApiCredentials;
import ai.gebo.searxngsearch.handler.model.SearxngNativeSearchQuery;
import ai.gebo.searxngsearch.handler.repository.GSearxngSearchApiCredentialsRepository;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * Against a real SearXNG instance, the one at GEBO_LIVE_SEARXNG_BASE_URL (its API
 * key, when it asks for one, in GEBO_LIVE_SEARXNG_API_KEY): self-hosted, it has no
 * quota, but it must have the JSON format enabled. The public instances mostly do
 * not, and limit automated callers: run your own, e.g. the searxng/searxng image
 * with {@code search.formats: [html, json]} in its settings.yml.
 */
@EnabledIfEnvironmentVariable(named = "GEBO_LIVE_SEARXNG_BASE_URL", matches = ".+")
class SearxngSearchLiveTest {

	private static SearxngSearchApi realApi() {
		return new SearxngSearchApi(new SearchCallsConfig(), new RestTemplateWrapperService());
	}

	private static String baseUrl() {
		return System.getenv("GEBO_LIVE_SEARXNG_BASE_URL");
	}

	private static String apiKey() {
		return System.getenv("GEBO_LIVE_SEARXNG_API_KEY");
	}

	/** The search service on the real instance, its settings the address and key of the environment */
	private static SearxngSearchServiceImpl realService() throws Exception {
		GSearxngSearchApiCredentials credentials = new GSearxngSearchApiCredentials();
		credentials.setBaseUrl(baseUrl());
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		if (apiKey() != null && !apiKey().isBlank()) {
			credentials.setSecretCode("live-test-secret");
			GeboTokenContent token = new GeboTokenContent();
			token.setToken(apiKey());
			when(secrets.getSecretContentById("live-test-secret")).thenReturn(token);
		}
		GSearxngSearchApiCredentialsRepository repository = mock(GSearxngSearchApiCredentialsRepository.class);
		when(repository.findAll()).thenReturn(List.of(credentials));
		when(repository.count()).thenReturn(1L);
		return new SearxngSearchServiceImpl(realApi(), new SearxngSearchHandlerConfig(), repository, secrets);
	}

	@Test
	void theSettingsTestPasses() {
		OperationStatus<String> status = new SearxngSearchTestService(realApi(), null).test(baseUrl(), apiKey(),
				"settings");
		assertFalse(status.isHasErrorMessages(), status.getMessages().toString());
	}

	@Test
	void aSearchFindsCitablePages() throws Exception {
		SearxngSearchServiceImpl service = realService();
		SearchQuery query = new SearchQuery();
		query.setQueryText("open source large language models");
		assertCitable(service.search(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	@Test
	void aNativeSearchWithItsOptionsFindsCitablePages() throws Exception {
		SearxngSearchServiceImpl service = realService();
		SearxngNativeSearchQuery query = new SearxngNativeSearchQuery();
		query.setSearchedTexts(List.of("open source large language models"));
		query.setCategories("general");
		query.setLanguage("en");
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
