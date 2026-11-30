/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.bravesearch.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;

import ai.gebo.bravesearch.handler.model.BraveApiResponse;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;

/**
 * The request the Brave client sends, captured where it leaves for the wrapper,
 * which sends its URI as it is: no network.
 */
class BraveSearchApiTest {

	/** Captures the outgoing request and answers an empty response. */
	private static final class CapturingRest extends RestTemplateWrapperService {
		private RequestEntity<Object> captured;

		@SuppressWarnings("unchecked")
		@Override
		public <T> ResponseEntity<T> exchange(RequestEntity<Object> requestEntity,
				ParameterizedTypeReference<T> returnType) {
			this.captured = requestEntity;
			return (ResponseEntity<T>) ResponseEntity.ok(new BraveApiResponse());
		}
	}

	@Test
	void theQueryAndTheOptionsAreSentWithTheKeyInAHeader() throws Exception {
		CapturingRest rest = new CapturingRest();

		new BraveSearchApi(rest).callApi("BRAVE_KEY", "climate change", 4, "pm", "it", "strict");

		String url = rest.captured.getUrl().toString();
		assertEquals(HttpMethod.GET, rest.captured.getMethod());
		assertTrue(url.startsWith("https://api.search.brave.com/"), "unexpected URL: " + url);
		assertTrue(url.contains("q=climate%20change"), "query missing: " + url);
		assertTrue(url.contains("count=4"), "count missing: " + url);
		assertTrue(url.contains("freshness=pm") && url.contains("country=it") && url.contains("safesearch=strict"),
				"options missing: " + url);
		assertFalse(url.contains("BRAVE_KEY"), "the key belongs in a header, not in the URL: " + url);
		assertEquals("BRAVE_KEY", rest.captured.getHeaders().getFirst("X-Subscription-Token"));
	}

	/**
	 * The query reaches Brave as it was typed: a '+' as %2B (a query string reads a
	 * bare '+' as a space), everything encoded once.
	 */
	@Test
	void aPlusInTheQueryIsSentEncodedAndNothingIsEncodedTwice() throws Exception {
		CapturingRest rest = new CapturingRest();

		new BraveSearchApi(rest).callApi("BRAVE_KEY", "C++ & Java", 4);

		String url = rest.captured.getUrl().toString();
		assertTrue(url.contains("q=C%2B%2B%20%26%20Java"), "query not encoded strictly: " + url);
		assertFalse(url.contains("%25"), "encoded twice: " + url);
	}
}
