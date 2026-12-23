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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.service.AbstractOpenNetworkSearchServiceImpl;
import ai.gebo.architecture.search.service.AbstractWebSearchServiceImpl;
import ai.gebo.architecture.search.service.INativeSearchService;
import ai.gebo.nestdaddysearch.handler.config.NestdaddySearchHandlerConfig;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse.NestdaddyResult;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyFeed;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyFeedNativeQuery;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyNewsNativeSearchQuery;
import ai.gebo.nestdaddysearch.handler.repository.GNestdaddySearchApiCredentialsRepository;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * The NestDaddy news searchers: the news search and the news feeds called as their
 * endpoints want, their articles mapped, each a search source of its own and not
 * "the web".
 */
class NestdaddyNewsSourcesTest {

	/** Answers the same articles to every call, recording the urls called */
	static final class RecordingRest extends RestTemplateWrapperService {
		final List<String> urls = new ArrayList<>();
		private final NestdaddyApiResponse toReturn;

		RecordingRest(NestdaddyApiResponse toReturn) {
			this.toReturn = toReturn;
		}

		@SuppressWarnings("unchecked")
		@Override
		public <T> ResponseEntity<T> exchange(URI url, HttpMethod method, HttpEntity<?> requestEntity,
				Class<T> responseType) {
			urls.add(url.toString());
			return (ResponseEntity<T>) ResponseEntity.ok(toReturn);
		}
	}

	static NestdaddyApiResponse twoArticles() {
		NestdaddyApiResponse answer = new NestdaddyApiResponse();
		answer.setStatus("success");
		NestdaddyResult first = new NestdaddyResult();
		first.setTitle("First headline");
		first.setUrl("https://news.example.org/first");
		first.setSource("Example News");
		first.setPublished_at("2026-12-12T08:00:00Z");
		NestdaddyResult second = new NestdaddyResult();
		second.setTitle("Second headline");
		second.setUrl("https://news.example.org/second");
		answer.setArticles(List.of(first, second));
		return answer;
	}

	static NestdaddyCredentials credentials(boolean configured) throws Exception {
		GNestdaddySearchApiCredentialsRepository repository = mock(GNestdaddySearchApiCredentialsRepository.class);
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		List<GNestdaddySearchApiCredentials> stored = new ArrayList<>();
		if (configured) {
			GNestdaddySearchApiCredentials credentials = new GNestdaddySearchApiCredentials();
			credentials.setSecretCode("secret-1");
			stored.add(credentials);
			GeboTokenContent token = new GeboTokenContent();
			token.setToken("SECRET_KEY");
			when(secrets.getSecretContentById("secret-1")).thenReturn(token);
		}
		when(repository.findAll()).thenReturn(stored);
		when(repository.count()).thenReturn((long) stored.size());
		return new NestdaddyCredentials(repository, secrets);
	}

	/** Every NestDaddy searcher, on the same client and settings */
	static List<INativeSearchService<?, ?>> allSearchers(RestTemplateWrapperService rest, boolean configured)
			throws Exception {
		NestdaddySearchApi api = new NestdaddySearchApi(rest);
		NestdaddyCredentials credentials = credentials(configured);
		return List.of(new NestdaddySearchServiceImpl(api, new NestdaddySearchHandlerConfig(), credentials),
				new NestdaddyNewsSearchServiceImpl(api, credentials), new NestdaddyWorldNewsFeedServiceImpl(api, credentials),
				new NestdaddyFinancialNewsFeedServiceImpl(api, credentials),
				new NestdaddyTechNewsFeedServiceImpl(api, credentials));
	}

	@Test
	void theNewsSearchSendsItsWordsCountryAndDays() throws Exception {
		RecordingRest rest = new RecordingRest(twoArticles());
		new NestdaddySearchApi(rest).callNewsSearch("SECRET_KEY", "central bank rates", 7, "US", 7);
		final String url = rest.urls.get(0);
		assertTrue(url.startsWith("https://nestdaddy.com/api/v1/news/search?"), url);
		assertTrue(url.contains("q=central%20bank%20rates"), url);
		assertTrue(url.contains("country=US"), url);
		assertTrue(url.contains("days=7"), url);
		assertTrue(url.contains("limit=7"), url);
		assertFalse(url.contains("SECRET_KEY"), url);

		new NestdaddySearchApi(rest).callNewsSearch("SECRET_KEY", "rates", 7, null, 0);
		assertFalse(rest.urls.get(1).contains("days="), rest.urls.get(1));
		assertFalse(rest.urls.get(1).contains("country="), rest.urls.get(1));
	}

	@Test
	void eachFeedIsCalledAtItsPathTheCountryOnlyWhereTaken() throws Exception {
		RecordingRest rest = new RecordingRest(twoArticles());
		NestdaddySearchApi api = new NestdaddySearchApi(rest);
		api.callFeed("SECRET_KEY", NestdaddyFeed.WORLD, 3, "IT");
		api.callFeed("SECRET_KEY", NestdaddyFeed.FINANCIAL, 3, "IT");
		api.callFeed("SECRET_KEY", NestdaddyFeed.TECH, 3, null);

		assertTrue(rest.urls.get(0).startsWith("https://nestdaddy.com/api/v1/news/global?"), rest.urls.get(0));
		assertTrue(rest.urls.get(0).contains("country=IT"), rest.urls.get(0));
		assertTrue(rest.urls.get(1).startsWith("https://nestdaddy.com/api/v1/news/financial?"), rest.urls.get(1));
		assertFalse(rest.urls.get(1).contains("country="), "the financial feed takes no country: " + rest.urls.get(1));
		assertTrue(rest.urls.get(2).startsWith("https://nestdaddy.com/api/v1/news/tech?limit=3"), rest.urls.get(2));
	}

	@Test
	void theNewsSearchRunsEachTextAndMapsTheArticles() throws Exception {
		RecordingRest rest = new RecordingRest(twoArticles());
		NestdaddyNewsSearchServiceImpl service = new NestdaddyNewsSearchServiceImpl(new NestdaddySearchApi(rest),
				credentials(true));
		NestdaddyNewsNativeSearchQuery query = new NestdaddyNewsNativeSearchQuery();
		query.setSearchedTexts(List.of("first words", "second words"));
		query.setCountry("IT");
		query.setDays(3);

		List<SearchResult> results = service.nativeSearch(query, service.getSearchableSystems().get(0), 5);

		assertEquals(2, rest.urls.size(), "one call per text");
		assertTrue(rest.urls.get(1).contains("q=second%20words") && rest.urls.get(1).contains("days=3")
				&& rest.urls.get(1).contains("country=IT"), rest.urls.get(1));
		assertEquals(4, results.size());
		SearchResult first = results.get(0);
		assertEquals("https://news.example.org/first", first.getResultReference().getUri());
		assertEquals("First headline", first.getResultReference().getName());
		assertEquals("Example News, 2026-12-12T08:00:00Z", first.getDescriptiveText());
		assertEquals(NestdaddyNewsSearchServiceImpl.NESTDADDY_NEWS_SEARCH_SERVICE, first.getSystemConfigurationCode());
		assertEquals(NestdaddyNewsSearchServiceImpl.NESTDADDY_NEWS_SEARCH_SERVICE,
				first.getOriginComponent().getMessagingComponentId());
	}

	@Test
	void aFeedIsCalledOnceWhateverTheKeywordsWhichRankTheArticles() throws Exception {
		RecordingRest rest = new RecordingRest(twoArticles());
		NestdaddyTechNewsFeedServiceImpl service = new NestdaddyTechNewsFeedServiceImpl(new NestdaddySearchApi(rest),
				credentials(true));
		NestdaddyFeedNativeQuery query = new NestdaddyFeedNativeQuery();
		query.setKeywords(List.of("chips", "export", "rules"));

		List<SearchResult> results = service.nativeSearch(query, service.getSearchableSystems().get(0), 1);

		assertEquals(1, rest.urls.size(), "a feed is not searched by words: one call");
		assertTrue(rest.urls.get(0).startsWith("https://nestdaddy.com/api/v1/news/tech?"), rest.urls.get(0));
		assertEquals(1, results.size(), "at most the limit");
		assertEquals(List.of("chips", "export", "rules"), query.relevantKeywords());
	}

	@Test
	void aPlainSearchOfAFeedMakesItsWordsTheKeywords() throws Exception {
		RecordingRest rest = new RecordingRest(twoArticles());
		NestdaddyWorldNewsFeedServiceImpl service = new NestdaddyWorldNewsFeedServiceImpl(new NestdaddySearchApi(rest),
				credentials(true));
		SearchQuery query = new SearchQuery();
		query.setQueryText("elections  europe");
		assertEquals(2, service.search(query, service.getSearchableSystems().get(0), 5).size());
		assertEquals(List.of("elections", "europe"), service.queryOf("elections  europe").getKeywords());
	}

	@Test
	void everySearcherIsASourceOfItsOwnAndOnlyTheWebSearchIsTheWeb() throws Exception {
		List<INativeSearchService<?, ?>> searchers = allSearchers(new RecordingRest(twoArticles()), true);
		Set<String> ids = new HashSet<>();
		Set<String> products = new HashSet<>();
		int web = 0;
		for (INativeSearchService<?, ?> searcher : searchers) {
			assertTrue(ids.add(searcher.getId()), "id used twice: " + searcher.getId());
			// the agents and the tools generated for a searcher are named from its product
			assertTrue(products.add(searcher.getProductId()), "product used twice: " + searcher.getProductId());
			assertTrue(searcher instanceof AbstractOpenNetworkSearchServiceImpl, searcher.getId());
			assertTrue(searcher.isEnabled(), searcher.getId());
			assertEquals(1, searcher.getSearchableSystems().size(), searcher.getId());
			assertEquals(searcher.getSearchableSystems().get(0), searcher.findSystemById(searcher.getId()));
			assertTrue(searcher.getDescription() != null && !searcher.getDescription().isBlank(), searcher.getId());
			if (searcher instanceof AbstractWebSearchServiceImpl) {
				web++;
				assertEquals(AbstractWebSearchServiceImpl.WEB_SEARCH_DESCRIPTION, searcher.getDescription());
			}
		}
		assertEquals(5, ids.size());
		assertEquals(1, web, "only the web search is the web");
	}

	@Test
	void withoutSettingsNoSearcherIsEnabledNorCallsTheApi() throws Exception {
		RecordingRest rest = new RecordingRest(twoArticles());
		for (INativeSearchService<?, ?> searcher : allSearchers(rest, false)) {
			assertFalse(searcher.isEnabled(), searcher.getId());
			SearchQuery query = new SearchQuery();
			query.setQueryText("anything");
			assertTrue(searcher.search(query, searcher.getSearchableSystems().get(0), 3).isEmpty(), searcher.getId());
		}
		assertTrue(rest.urls.isEmpty(), "no call without settings: " + rest.urls);
	}

	@Test
	void everySearcherHasItsPlannerPromptRegistered() throws Exception {
		NestdaddySearchHandlerConfig config = new NestdaddySearchHandlerConfig();
		Set<String> registered = new HashSet<>();
		config.promptsList().forEach(p -> registered.add(p.getPromptUse()));
		Set<String> described = new HashSet<>();
		config.uses().forEach(u -> described.add(u.getCode()));
		for (INativeSearchService<?, ?> searcher : allSearchers(new RecordingRest(twoArticles()), true)) {
			assertTrue(registered.contains(searcher.getNativePromptTemplateUseCode()), searcher.getId());
			assertTrue(described.contains(searcher.getNativePromptTemplateUseCode()), searcher.getId());
		}
	}
}
