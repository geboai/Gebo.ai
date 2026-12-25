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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse.NestdaddyResult;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;

/**
 * No-network unit test of the NestDaddy client: the query and the options land in
 * the url, the key only in the X-API-Key header, an answer not telling success is
 * a failure.
 */
class NestdaddySearchApiTest {

	static final class CapturingRest extends RestTemplateWrapperService {
		String capturedUrl;
		HttpEntity<?> capturedEntity;
		private final NestdaddyApiResponse toReturn;

		CapturingRest(NestdaddyApiResponse toReturn) {
			this.toReturn = toReturn;
		}

		@SuppressWarnings("unchecked")
		@Override
		public <T> ResponseEntity<T> exchange(URI url, HttpMethod method, HttpEntity<?> requestEntity,
				Class<T> responseType) {
			this.capturedUrl = url.toString();
			this.capturedEntity = requestEntity;
			return (ResponseEntity<T>) ResponseEntity.ok(toReturn);
		}
	}

	static NestdaddyApiResponse oneResult() {
		NestdaddyApiResponse resp = new NestdaddyApiResponse();
		resp.setStatus("success");
		NestdaddyResult r = new NestdaddyResult();
		r.setTitle("Example title");
		r.setUrl("https://example.org/page");
		r.setSnippet("Example snippet");
		resp.setResults(List.of(r));
		return resp;
	}

	@Test
	void theKeyTravelsInTheHeaderNotInTheUrl() throws Exception {
		CapturingRest rest = new CapturingRest(oneResult());
		NestdaddyApiResponse out = new NestdaddySearchApi(rest).callApi("SECRET_KEY", "climate change", 4);

		assertTrue(rest.capturedUrl.startsWith("https://nestdaddy.com/api/v1/search?"), rest.capturedUrl);
		assertTrue(rest.capturedUrl.contains("q=climate%20change"), "query not encoded: " + rest.capturedUrl);
		assertTrue(rest.capturedUrl.contains("limit=4"), rest.capturedUrl);
		assertFalse(rest.capturedUrl.contains("SECRET_KEY"), "the key is in the url: " + rest.capturedUrl);
		assertEquals("SECRET_KEY", rest.capturedEntity.getHeaders().getFirst("X-API-Key"));
		assertEquals(1, out.getResults().size());
	}

	@Test
	void languageAndCountryAreAddedOnlyWhenGiven() throws Exception {
		CapturingRest rest = new CapturingRest(oneResult());
		NestdaddySearchApi api = new NestdaddySearchApi(rest);

		api.callApi("SECRET_KEY", "quantum computing", 5, "en", "US");
		assertTrue(rest.capturedUrl.contains("lang=en"), rest.capturedUrl);
		assertTrue(rest.capturedUrl.contains("location=US"), rest.capturedUrl);

		api.callApi("SECRET_KEY", "quantum computing", 5);
		assertFalse(rest.capturedUrl.contains("lang="), rest.capturedUrl);
		assertFalse(rest.capturedUrl.contains("location="), rest.capturedUrl);
	}

	@Test
	void theLimitIsTheDefaultWhenNoneAndAtMostFifty() {
		assertEquals(5, NestdaddySearchApi.limitOf(null));
		assertEquals(5, NestdaddySearchApi.limitOf(0));
		assertEquals(12, NestdaddySearchApi.limitOf(12));
		assertEquals(50, NestdaddySearchApi.limitOf(500));
	}

	/** The query reaches NestDaddy as it was typed: a '+' as %2B, everything encoded once. */
	@Test
	void aPlusInTheQueryIsSentEncodedAndNothingIsEncodedTwice() throws Exception {
		CapturingRest rest = new CapturingRest(oneResult());
		new NestdaddySearchApi(rest).callApi("SECRET_KEY", "C++ & Java", 5);

		assertTrue(rest.capturedUrl.contains("q=C%2B%2B%20%26%20Java"), "query not encoded strictly: " + rest.capturedUrl);
		assertFalse(rest.capturedUrl.contains("%25"), "encoded twice: " + rest.capturedUrl);
	}

	@Test
	void anAnswerNotTellingSuccessIsAFailure() {
		NestdaddyApiResponse error = new NestdaddyApiResponse();
		error.setStatus("error");
		error.setMessage("quota exceeded");
		NestdaddySearchApi api = new NestdaddySearchApi(new CapturingRest(error));

		GeboRestIntegrationException e = assertThrows(GeboRestIntegrationException.class,
				() -> api.callApi("SECRET_KEY", "anything", 5));
		assertTrue(e.getMessage().contains("quota exceeded"), e.getMessage());
	}

	@Test
	void anAnswerWithoutStatusIsAccepted() throws Exception {
		NestdaddyApiResponse noStatus = oneResult();
		noStatus.setStatus(null);
		assertEquals(1, new NestdaddySearchApi(new CapturingRest(noStatus)).callApi("SECRET_KEY", "x", 1).getResults()
				.size());
	}

	@Test
	void noQueryOrNoKeyIsRefusedBeforeAnyCall() {
		CapturingRest rest = new CapturingRest(oneResult());
		NestdaddySearchApi api = new NestdaddySearchApi(rest);
		assertThrows(IllegalArgumentException.class, () -> api.callApi("SECRET_KEY", " ", 5));
		assertThrows(IllegalArgumentException.class, () -> api.callApi(null, "query", 5));
		assertEquals(null, rest.capturedUrl);
	}
}
