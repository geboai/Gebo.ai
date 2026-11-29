/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.search.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.restintegration.abstraction.layer.GeboInvalidAccessException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;

class WebSearchConnectionCheckTest {
	private static final String HINT = "check the API key";

	private static GUserMessage onlyMessage(OperationStatus<?> status) {
		assertEquals(1, status.getMessages().size(), "one message expected: " + status.getMessages());
		return status.getMessages().get(0);
	}

	@Test
	void aSearchAnsweredIsASuccess() {
		final String subject = "settings";
		OperationStatus<String> status = WebSearchConnectionCheck.check("Tavily", subject, () -> {
		}, HINT);
		assertFalse(status.isHasErrorMessages());
		assertSame(subject, status.getResult());
		assertEquals("Tavily connected", onlyMessage(status).getSummary());
	}

	@Test
	void aRefusedKeyIsToldWithTheHint() {
		// the REST wrapper's own exception, its message the status
		OperationStatus<String> status = WebSearchConnectionCheck.check("Brave Search", null, () -> {
			throw new GeboInvalidAccessException("401 UNAUTHORIZED");
		}, HINT);
		assertTrue(status.isHasErrorMessages());
		GUserMessage message = onlyMessage(status);
		assertEquals("Brave Search refused the settings", message.getSummary());
		assertTrue(message.getDetail().contains("401") && message.getDetail().contains(HINT), message.getDetail());
	}

	@Test
	void theHttpClientsStatusIsReadInTheCauses() {
		OperationStatus<String> status = WebSearchConnectionCheck.check("SerpApi", null, () -> {
			throw new GeboRestIntegrationException("Exception accessing => https://serpapi.com",
					HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests",
							HttpHeaders.EMPTY, new byte[0], StandardCharsets.UTF_8));
		}, HINT);
		assertEquals("SerpApi quota used up", onlyMessage(status).getSummary());
	}

	@Test
	void anUnreachableServerIsTold() {
		OperationStatus<String> status = WebSearchConnectionCheck.check("SearXNG", null, () -> {
			throw new GeboRestIntegrationException("Error working with url:http://searxng:8080",
					new ResourceAccessException("Connection refused"));
		}, HINT);
		assertEquals("Cannot reach SearXNG", onlyMessage(status).getSummary());
	}

	@Test
	void aMissingValueIsTold() {
		OperationStatus<String> status = WebSearchConnectionCheck.check("Tavily", null, () -> {
			throw new IllegalArgumentException("apiKey must be provided");
		}, HINT);
		GUserMessage message = onlyMessage(status);
		assertEquals("Missing value", message.getSummary());
		assertEquals("apiKey must be provided", message.getDetail());
	}

	@Test
	void aStatusIsReadFromAMessageOnlyWhenItStartsWithOne() {
		assertEquals(404, WebSearchConnectionCheck.statusCodeOf(new GeboRestIntegrationException("404 NOT_FOUND")));
		assertNull(WebSearchConnectionCheck.statusCodeOf(new GeboRestIntegrationException("4040 results")));
		assertNull(WebSearchConnectionCheck.statusCodeOf(new GeboRestIntegrationException("200 OK")));
	}

	@Test
	void savedSettingsCarryTheTestsMessage() {
		OperationStatus<String> tested = WebSearchConnectionCheck.check("Tavily", null, () -> {
		}, HINT);
		OperationStatus<String> saved = WebSearchConnectionCheck.saved(tested, "stored");
		assertEquals("stored", saved.getResult());
		assertEquals("Tavily connected", onlyMessage(saved).getSummary());
	}

	@Test
	void aKeyInTheUrlIsNeverShown() {
		assertEquals("https://serpapi.com/search.json?engine=google&q=x&api_key=***",
				WebSearchConnectionCheck.masked("https://serpapi.com/search.json?engine=google&q=x&api_key=SECRET1"));
		assertEquals("https://www.googleapis.com/customsearch/v1?key=***&cx=abc",
				WebSearchConnectionCheck.masked("https://www.googleapis.com/customsearch/v1?key=SECRET2&cx=abc"));
		OperationStatus<String> status = WebSearchConnectionCheck.check("SerpApi", null, () -> {
			throw new GeboRestIntegrationException("Exception accessing => https://serpapi.com/search.json?api_key=SECRET3",
					new IllegalStateException("https://serpapi.com/search.json?api_key=SECRET3 answered 302"));
		}, HINT);
		GUserMessage message = onlyMessage(status);
		assertFalse(message.getDetail().contains("SECRET3"), message.getDetail());
	}
}
