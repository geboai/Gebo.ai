/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.reactive.function.client.WebClient;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;

/** Brain keeps no document: it finds their records in the content services. */
class ClusterDocumentsLookupTest {
	private static final String BASE = "/api/cluster/DocumentsLookupController/";
	private final Map<String, String> requests = new ConcurrentHashMap<>();
	private final Map<String, String> answers = new ConcurrentHashMap<>();
	private HttpServer services;
	private ClusterDocumentsLookup lookup;

	@BeforeEach
	void setUp() throws Exception {
		services = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		services.createContext("/", exchange -> {
			final String path = exchange.getRequestURI().getPath();
			final String service = path.split("/")[1];
			requests.put(service, path.substring(path.lastIndexOf('/') + 1) + " "
					+ exchange.getRequestHeaders().getFirst("Authorization") + " "
					+ new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			final byte[] answer = path.startsWith("/" + service + BASE)
					? answers.getOrDefault(service, "").getBytes(StandardCharsets.UTF_8)
					: new byte[0];
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(answer.length == 0 ? 503 : 200, answer.length == 0 ? -1 : answer.length);
			if (answer.length > 0) {
				exchange.getResponseBody().write(answer);
			}
			exchange.close();
		});
		services.start();
		final String url = "http://localhost:" + services.getAddress().getPort() + "/";
		final ContentsAclUpdatePartsClient contentServices = mock(ContentsAclUpdatePartsClient.class);
		when(contentServices.contentServices()).thenReturn(List.of("jira_gebo_ai", "git_gebo_ai"));
		lookup = new ClusterDocumentsLookup(new ContentServicesQuestions(WebClient.create(),
				GeboMicroserviceUrlResolver.direct(GeboMicroservicesTopology.defaults(),
						Map.of("jira_gebo_ai", url + "jira", "git_gebo_ai", url + "git")),
				contentServices, () -> "a-token"), "api/cluster/DocumentsLookupController");
	}

	@AfterEach
	void tearDown() {
		services.stop(0);
	}

	@Test
	void theDocumentsAreFoundInTheServicesThatKeepThem() {
		answers.put("jira", "[{\"code\":\"ticket\",\"aclAliases\":[7],\"parentDocumentCode\":\"epic\"}]");
		answers.put("git", "[]");

		final GDocumentReference ticket = lookup.findByCode("ticket").orElseThrow();

		assertEquals(List.of(7), ticket.getAclAliases());
		assertEquals("epic", ticket.getParentDocumentCode());
		assertTrue(requests.get("git").startsWith("findDocumentsByCodes Bearer a-token {"), requests.get("git"));
		assertTrue(requests.get("git").contains("\"documentCodes\":[\"ticket\"]"), requests.get("git"));
	}

	/** Those of the others are found. */
	@Test
	void theDocumentsOfAServiceThatDoesNotAnswerAreNotFound() {
		answers.put("git", "[{\"code\":\"source\"}]");

		assertEquals(List.of("source"),
				lookup.findByCodes(List.of("ticket", "source")).stream().map(GDocumentReference::getCode).toList());
	}

	@Test
	void theReaderIsToldToTheServices() {
		answers.putAll(Map.of("jira", page(0), "git", page(0)));

		lookup.findViewsByCodes(List.of("ticket"), List.of(3));
		assertTrue(requests.get("jira").contains("\"readerAliases\":[3]"), requests.get("jira"));
		assertTrue(requests.get("jira").contains("\"readsEverything\":false"), requests.get("jira"));
		lookup.findViewsByCodes(List.of("ticket"), null);
		assertTrue(requests.get("jira").contains("\"readsEverything\":true"), requests.get("jira"));
	}

	/** The second page has documents of both services, and the total counts those of both. */
	@Test
	void thePagesArePutTogetherInTheOrderAsked() {
		answers.putAll(Map.of("jira", page(3, "a", "d", "e"), "git", page(5, "b", "c", "f", "g")));

		final Page<DocumentReferenceView> second = lookup.searchViewsByName(List.of("kb"), "x", List.of(3),
				PageRequest.of(1, 2, Sort.by("name")));

		assertEquals(List.of("c", "d"), second.stream().map(DocumentReferenceView::getName).toList());
		assertEquals(8, second.getTotalElements());
		assertTrue(requests.get("git").contains("\"limit\":4"), requests.get("git"));
		assertTrue(requests.get("git").contains("\"property\":\"name\""), requests.get("git"));
	}

	@Test
	void withNoOrderEachPageFollowsTheOneBefore() {
		answers.putAll(Map.of("jira", page(3, "z", "d", "e"), "git", page(2, "b", "c")));

		assertEquals(List.of("z", "d"), names(0));
		assertEquals(List.of("e", "b"), names(1));
		assertEquals(List.of("c"), names(2));
	}

	@Test
	void nothingIsAskedWithoutCodesOrKnowledgeBases() {
		assertEquals(List.of(), lookup.findByCodes(List.of()));
		assertEquals(List.of(), lookup.findViewsByCodes(null, List.of(3)));
		assertEquals(List.of(), lookup.searchViewsByName(List.of(), "x", List.of(3)));
		assertTrue(requests.isEmpty());
	}

	private List<String> names(int page) {
		return lookup.searchViewsByName(List.of("kb"), "x", null, PageRequest.of(page, 2)).stream()
				.map(DocumentReferenceView::getName).toList();
	}

	private static String page(int total, String... names) {
		return "{\"total\":" + total + ",\"documents\":["
				+ String.join(",", List.of(names).stream().map(x -> "{\"code\":\"" + x + "\",\"name\":\"" + x + "\"}").toList())
				+ "]}";
	}
}
