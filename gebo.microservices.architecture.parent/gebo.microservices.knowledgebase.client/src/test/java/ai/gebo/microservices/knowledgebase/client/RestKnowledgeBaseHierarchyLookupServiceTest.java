/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.knowledgebase.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;

/**
 * The lookup against a stand-in of the service that owns the projects: what is
 * cached and what never is, the ACL that comes with the project, and a missing
 * project told apart from an owner that refuses.
 */
class RestKnowledgeBaseHierarchyLookupServiceTest {
	private final List<String> authorizations = new ArrayList<>();
	private HttpServer owner;
	private volatile int status = 200;
	private volatile String body = "";
	private RestKnowledgeBaseHierarchyLookupService lookup;

	@BeforeEach
	void setUp() throws IOException {
		owner = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		owner.createContext("/brain/projects/findProjectByCode", exchange -> {
			authorizations.add(exchange.getRequestHeaders().getFirst("Authorization"));
			final byte[] answer = body.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(status, answer.length == 0 ? -1 : answer.length);
			if (answer.length > 0) {
				exchange.getResponseBody().write(answer);
			}
			exchange.close();
		});
		owner.start();
		final String url = "http://" + owner.getAddress().getAddress().getHostAddress() + ":"
				+ owner.getAddress().getPort() + "/brain";
		lookup = new RestKnowledgeBaseHierarchyLookupService(WebClient.create(),
				GeboMicroserviceUrlResolver.direct(mock(GeboMicroservicesTopology.class), Map.of("brain_gebo_ai", url)),
				() -> "a-token", "brain_gebo_ai", "projects", "knowledgebases",
				new GeboTtlCache(Duration.ofMinutes(1), 10));
	}

	@AfterEach
	void tearDown() {
		owner.stop(0);
	}

	private static String project(int alias) {
		return "{\"code\":\"p\",\"rootKnowledgeBaseCode\":\"kb\",\"aclAliases\":[" + alias
				+ "],\"aclInherited\":true}";
	}

	@Test
	void theProjectComesWithItsAclUnderTheTokenOfTheCall() throws Exception {
		body = project(7);

		final GProject found = lookup.readProjectByCode("p");

		assertEquals(List.of(7), found.getAclAliases());
		assertEquals(Boolean.TRUE, found.getAclInherited());
		assertEquals(List.of("Bearer a-token"), authorizations);
	}

	@Test
	void aReadingSeesAChangeTheCachedLookupDoesNotSeeYet() throws Exception {
		body = project(7);
		lookup.findProjectByCode("p");
		body = project(8);

		assertEquals(List.of(7), lookup.findProjectByCode("p").getAclAliases());
		assertEquals(List.of(8), lookup.readProjectByCode("p").getAclAliases());
	}

	@Test
	void aProjectThatDoesNotExistIsNull() throws Exception {
		assertNull(lookup.readProjectByCode("p"));
	}

	@Test
	void anOwnerThatRefusesIsAnErrorNotAMissingProject() {
		status = 403;

		assertThrows(GeboPersistenceException.class, () -> lookup.readProjectByCode("p"));
	}
}
