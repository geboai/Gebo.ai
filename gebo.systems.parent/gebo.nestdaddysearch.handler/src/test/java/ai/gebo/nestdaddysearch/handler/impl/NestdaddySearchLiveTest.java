/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.nestdaddysearch.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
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
import ai.gebo.nestdaddysearch.handler.config.NestdaddySearchHandlerConfig;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyFeedNativeQuery;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyNativeSearchQuery;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyNewsNativeSearchQuery;
import ai.gebo.nestdaddysearch.handler.repository.GNestdaddySearchApiCredentialsRepository;

/**
 * Against the real NestDaddy service. The wrong key, which needs no account, is
 * tested in the application (WebSearchProvidersRefuseAWrongKeyIntegrationTest). The search cases need an API
 * key in GEBO_LIVE_NESTDADDY_API_KEY: they search as the platform does, through
 * each searcher (web search, news search, news feeds), one search each of the plan.
 */
class NestdaddySearchLiveTest {
	private static final String KEY_VARIABLE = "GEBO_LIVE_NESTDADDY_API_KEY";

	private static NestdaddySearchApi realApi() {
		return new NestdaddySearchApi(new SearchCallsConfig(), new RestTemplateWrapperService());
	}

	/** The web search service on the real API, its settings the key of the environment */
	private static NestdaddySearchServiceImpl realService() throws Exception {
		return new NestdaddySearchServiceImpl(realApi(), new NestdaddySearchHandlerConfig(), realCredentials());
	}


	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void aSearchFindsCitablePages() throws Exception {
		NestdaddySearchServiceImpl service = realService();
		SearchQuery query = new SearchQuery();
		query.setQueryText("open source large language models");
		assertCitable(service.search(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void aNativeSearchWithItsOptionsFindsCitablePages() throws Exception {
		NestdaddySearchServiceImpl service = realService();
		NestdaddyNativeSearchQuery query = new NestdaddyNativeSearchQuery();
		query.setSearchedTexts(List.of("open source large language models"));
		query.setLang("en");
		query.setLocation("US");
		assertCitable(service.nativeSearch(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	/** The settings of the environment's key, shared by every NestDaddy searcher */
	private static NestdaddyCredentials realCredentials() throws Exception {
		GNestdaddySearchApiCredentials credentials = new GNestdaddySearchApiCredentials();
		credentials.setSecretCode("live-test-secret");
		GNestdaddySearchApiCredentialsRepository repository = mock(GNestdaddySearchApiCredentialsRepository.class);
		when(repository.findAll()).thenReturn(List.of(credentials));
		when(repository.count()).thenReturn(1L);
		GeboTokenContent token = new GeboTokenContent();
		token.setToken(System.getenv(KEY_VARIABLE));
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		when(secrets.getSecretContentById("live-test-secret")).thenReturn(token);
		return new NestdaddyCredentials(repository, secrets);
	}

	/** The undocumented news search: its answer read whatever list it comes in */
	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void aNewsSearchFindsCitableArticles() throws Exception {
		NestdaddyNewsSearchServiceImpl service = new NestdaddyNewsSearchServiceImpl(realApi(), realCredentials());
		NestdaddyNewsNativeSearchQuery query = new NestdaddyNewsNativeSearchQuery();
		query.setSearchedTexts(List.of("artificial intelligence"));
		query.setCountry("US");
		query.setDays(7);
		assertCitable(service.nativeSearch(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void theWorldNewsFeedGivesCitableArticles() throws Exception {
		NestdaddyFeedNativeQuery query = new NestdaddyFeedNativeQuery();
		query.setKeywords(List.of("news"));
		query.setCountry("US");
		NestdaddyWorldNewsFeedServiceImpl service = new NestdaddyWorldNewsFeedServiceImpl(realApi(), realCredentials());
		assertCitable(service.nativeSearch(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void theFinancialNewsFeedGivesCitableArticles() throws Exception {
		NestdaddyFeedNativeQuery query = new NestdaddyFeedNativeQuery();
		query.setKeywords(List.of("markets"));
		NestdaddyFinancialNewsFeedServiceImpl service = new NestdaddyFinancialNewsFeedServiceImpl(realApi(),
				realCredentials());
		assertCitable(service.nativeSearch(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void theTechNewsFeedGivesCitableArticles() throws Exception {
		NestdaddyFeedNativeQuery query = new NestdaddyFeedNativeQuery();
		query.setKeywords(List.of("software"));
		NestdaddyTechNewsFeedServiceImpl service = new NestdaddyTechNewsFeedServiceImpl(realApi(), realCredentials());
		assertCitable(service.nativeSearch(query, service.getSearchableSystems().get(0), 3), service.getId());
	}

	/**
	 * Whether the language option is honoured, which decides whether NestDaddy is
	 * worth a native query of its own: lang and location appear only in an example of
	 * its documentation. A result telling no language cannot tell: skipped, not passed.
	 */
	@Test
	@EnabledIfEnvironmentVariable(named = KEY_VARIABLE, matches = ".+")
	void theLanguageOptionIsHonoured() throws Exception {
		NestdaddyApiResponse answer = realApi().callApi(System.getenv(KEY_VARIABLE), "intelligenza artificiale", 5, "it",
				"IT");
		assertNotNull(answer);
		assertFalse(answer.getResults().isEmpty(), "no results: " + answer);
		final List<String> languages = answer.getResults().stream().map(NestdaddyApiResponse.NestdaddyResult::getLanguage)
				.filter(l -> l != null && !l.isBlank()).toList();
		assumeTrue(!languages.isEmpty(), "the results tell no language: the option cannot be checked");
		languages.forEach(l -> assertTrue(l.toLowerCase().startsWith("it"), "lang=it gave a result in " + l + ": " + answer));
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
