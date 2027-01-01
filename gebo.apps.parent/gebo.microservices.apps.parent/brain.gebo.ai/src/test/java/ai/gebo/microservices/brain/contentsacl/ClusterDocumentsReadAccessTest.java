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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;

/** Brain keeps no document: which ones may be read is what the content services say. */
class ClusterDocumentsReadAccessTest {
	private static final String PATH = "/api/cluster/DocumentsReadAccessController/findReadableDocuments";
	private final Map<String, String> requests = new ConcurrentHashMap<>();
	private final Map<String, String> answers = new ConcurrentHashMap<>(
			Map.of("jira", "[\"ticket\"]", "git", "[\"source\",\"never asked\"]"));
	private HttpServer services;
	private ClusterDocumentsReadAccess access;

	@BeforeEach
	void setUp() throws Exception {
		services = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		services.createContext("/", exchange -> {
			final String service = exchange.getRequestURI().getPath().split("/")[1];
			requests.put(service,
					exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath() + " "
							+ exchange.getRequestHeaders().getFirst("Authorization") + " "
							+ new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			final byte[] answer = answers.getOrDefault(service, "").getBytes(StandardCharsets.UTF_8);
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
		access = new ClusterDocumentsReadAccess(new ContentServicesQuestions(WebClient.create(),
				GeboMicroserviceUrlResolver.direct(GeboMicroservicesTopology.defaults(),
						Map.of("jira_gebo_ai", url + "jira", "git_gebo_ai", url + "git")),
				contentServices, () -> "a-token"), "api/cluster/DocumentsReadAccessController");
	}

	@AfterEach
	void tearDown() {
		services.stop(0);
	}

	@Test
	void theContentServicesAreAskedAndTheirAnswersPutTogether() {
		final List<String> found = List.of("ticket", "attachment", "source");

		assertEquals(Set.of("ticket", "source"), access.readable(found, List.of(3)));
		assertEquals(Set.of("attachment"), access.hiddenFromSearch(found, List.of(3)));

		final String asked = requests.get("jira");
		assertTrue(asked.startsWith("POST /jira" + PATH + " Bearer a-token {"), asked);
		assertTrue(asked.contains("\"documentCodes\":[\"ticket\",\"attachment\",\"source\"]"), asked);
		assertTrue(asked.contains("\"readerAliases\":[3]"), asked);
		assertTrue(requests.get("git").startsWith("POST /git" + PATH), requests.get("git"));
	}

	/** Whether they may be read is not known: they are left out, those of the others are not. */
	@Test
	void theDocumentsOfAServiceThatDoesNotAnswerAreLeftOut() {
		answers.remove("jira");

		assertEquals(Set.of("source"), access.readable(List.of("ticket", "source"), List.of(3)));
		assertEquals(Set.of("ticket"), access.hiddenFromSearch(List.of("ticket", "source"), List.of(3)));
	}

	/** An attachment carries its own ACL only: whether its parents may be read, its service knows. */
	@Test
	void theParentsOfADocumentAreLookedAtByTheServiceThatKeepsThem() {
		final GDocumentReference readable = child("ticket"), hidden = child("attachment"), alone = child("alone");
		alone.setParentDocumentCode(null);

		assertTrue(access.areParentsReadable(readable, List.of(3)));
		assertFalse(access.areParentsReadable(hidden, List.of(3)));
		requests.clear();
		assertTrue(access.areParentsReadable(alone, List.of(3)));
		assertTrue(requests.isEmpty());
	}

	private static GDocumentReference child(String code) {
		final GDocumentReference document = new GDocumentReference();
		document.setCode(code);
		document.setParentDocumentCode("parent");
		return document;
	}

	@Test
	void nothingIsAskedWithoutDocumentsOrWithoutAReader() {
		assertEquals(Set.of(), access.readable(List.of(), List.of(3)));
		assertEquals(Set.of(), access.readable(List.of("ticket"), List.of()));
		assertEquals(Set.of("ticket"), access.hiddenFromSearch(List.of("ticket"), null));
		assertTrue(requests.isEmpty());
	}
}
