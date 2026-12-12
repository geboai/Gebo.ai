/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.googlesearch.handler.impl;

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
import ai.gebo.architecture.search.model.WebSearchQueryObject;
import ai.gebo.googlesearch.handler.model.GoogleSearchConfig;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;

/**
 * Against the real Google Custom Search JSON API. The wrong key, which needs no account,
 * is tested in the application (WebSearchProvidersRefuseAWrongKeyIntegrationTest). The search cases
 * need an API key in GEBO_LIVE_GOOGLE_API_KEY and the Programmable Search Engine id
 * in GEBO_LIVE_GOOGLE_CX: they search as the platform does, through the search
 * service, one query each of the daily quota.
 */
class GoogleSearchLiveTest {

	private static GoogleSearchApi realApi() {
		// no observation registry: the calls are not observed
		return new GoogleSearchApi(new SearchCallsConfig(), null);
	}

	/** The search service on the real API, its settings the key and engine id of the environment */
	private static GoogleSearchServiceImpl realService() {
		GoogleSearchConfig config = new GoogleSearchConfig();
		config.setApiKey(System.getenv("GEBO_LIVE_GOOGLE_API_KEY"));
		config.setCustomSearchEngineId(System.getenv("GEBO_LIVE_GOOGLE_CX"));
		config.setEnabled(true);
		GoogleSearchConfigDaoImpl configDao = mock(GoogleSearchConfigDaoImpl.class);
		when(configDao.getConfigurations()).thenReturn(List.of(config));
		return new GoogleSearchServiceImpl(configDao, realApi(), new RestTemplateWrapperService());
	}


	@Test
	@EnabledIfEnvironmentVariable(named = "GEBO_LIVE_GOOGLE_API_KEY", matches = ".+")
	@EnabledIfEnvironmentVariable(named = "GEBO_LIVE_GOOGLE_CX", matches = ".+")
	void aSearchFindsCitablePages() throws Exception {
		GoogleSearchServiceImpl service = realService();
		SearchQuery query = new SearchQuery();
		query.setQueryText("open source large language models");
		assertCitable(service.search(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	/** Google has no options of its own: its native query is the plain query strings */
	@Test
	@EnabledIfEnvironmentVariable(named = "GEBO_LIVE_GOOGLE_API_KEY", matches = ".+")
	@EnabledIfEnvironmentVariable(named = "GEBO_LIVE_GOOGLE_CX", matches = ".+")
	void aNativeSearchFindsCitablePages() throws Exception {
		GoogleSearchServiceImpl service = realService();
		WebSearchQueryObject query = new WebSearchQueryObject();
		query.setSearchedTexts(List.of("open source large language models"));
		assertCitable(service.nativeSearch(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	/** What the chat cites and reads: a web link, a name, the system and the component it came from */
	private static void assertCitable(List<SearchResult> results, String serviceId) {
		assertNotNull(results);
		assertFalse(results.isEmpty(), "no results");
		for (SearchResult r : results) {
			final String uri = r.getResultReference().getUri();
			assertTrue(uri != null && uri.startsWith("http"), "result without link: " + uri);
			assertTrue(r.getResultReference().getTitle() != null && !r.getResultReference().getTitle().isBlank(),
					"result without title: " + uri);
			assertEquals(serviceId, r.getSystemConfigurationCode(), uri);
			assertNotNull(r.getOriginComponent(), "result without origin: " + uri);
		}
	}
}
