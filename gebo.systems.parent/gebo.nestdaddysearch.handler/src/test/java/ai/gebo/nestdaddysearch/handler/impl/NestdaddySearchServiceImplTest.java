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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.service.AbstractWebSearchServiceImpl;
import ai.gebo.nestdaddysearch.handler.config.NestdaddySearchHandlerConfig;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse.NestdaddyResult;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyNativeSearchQuery;
import ai.gebo.nestdaddysearch.handler.repository.GNestdaddySearchApiCredentialsRepository;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/** The NestDaddy search service: the answers mapped to search results, the native options sent. */
class NestdaddySearchServiceImplTest {

	private static NestdaddySearchServiceImpl service(NestdaddySearchApiTest.CapturingRest rest, boolean configured)
			throws Exception {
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
		return new NestdaddySearchServiceImpl(new NestdaddySearchApi(rest), new NestdaddySearchHandlerConfig(),
				new NestdaddyCredentials(repository, secrets));
	}

	@Test
	void theResultsAreMappedAndThoseWithoutUrlSkipped() throws Exception {
		NestdaddyApiResponse answer = NestdaddySearchApiTest.oneResult();
		NestdaddyResult noUrl = new NestdaddyResult();
		noUrl.setTitle("no link");
		answer.setResults(List.of(answer.getResults().get(0), noUrl));
		NestdaddySearchServiceImpl service = service(new NestdaddySearchApiTest.CapturingRest(answer), true);

		SearchQuery query = new SearchQuery();
		query.setQueryText("example");
		List<SearchResult> results = service.search(query, service.getSearchableSystems().get(0), 3);

		assertEquals(1, results.size());
		SearchResult result = results.get(0);
		assertEquals("https://example.org/page", result.getResultReference().getUri());
		assertEquals("Example title", result.getResultReference().getName());
		assertEquals("Example snippet", result.getDescriptiveText());
		assertEquals(NestdaddySearchServiceImpl.NESTDADDY_SEARCH_SERVICE, result.getSystemConfigurationCode());
	}

	@Test
	void theNativeOptionsAreSentWithEveryQuery() throws Exception {
		NestdaddySearchApiTest.CapturingRest rest = new NestdaddySearchApiTest.CapturingRest(
				NestdaddySearchApiTest.oneResult());
		NestdaddySearchServiceImpl service = service(rest, true);

		NestdaddyNativeSearchQuery query = new NestdaddyNativeSearchQuery();
		query.setSearchedTexts(List.of("first", "second"));
		query.setLang("it");
		query.setLocation("IT");
		List<SearchResult> results = service.nativeSearch(query, service.getSearchableSystems().get(0), 2);

		assertEquals(2, results.size());
		assertTrue(rest.capturedUrl.contains("q=second"), rest.capturedUrl);
		assertTrue(rest.capturedUrl.contains("lang=it"), rest.capturedUrl);
		assertTrue(rest.capturedUrl.contains("location=IT"), rest.capturedUrl);
	}

	@Test
	void withoutCredentialsItIsDisabledAndFindsNothing() throws Exception {
		NestdaddySearchApiTest.CapturingRest rest = new NestdaddySearchApiTest.CapturingRest(
				NestdaddySearchApiTest.oneResult());
		NestdaddySearchServiceImpl service = service(rest, false);

		SearchQuery query = new SearchQuery();
		query.setQueryText("example");
		assertEquals(false, service.isEnabled());
		assertTrue(service.search(query, service.getSearchableSystems().get(0), 3).isEmpty());
		assertEquals(null, rest.capturedUrl, "no call without credentials");
	}

	@Test
	void itIsPresentedAsTheGenericWebSearch() throws Exception {
		NestdaddySearchServiceImpl service = service(new NestdaddySearchApiTest.CapturingRest(null), false);
		assertEquals(AbstractWebSearchServiceImpl.WEB_SEARCH_DESCRIPTION, service.getDescription());
		assertEquals("nestdaddy", service.getProductId());
		assertEquals(NestdaddyNativeSearchQuery.class, service.getNativeSearchDataStructureType());
	}
}
