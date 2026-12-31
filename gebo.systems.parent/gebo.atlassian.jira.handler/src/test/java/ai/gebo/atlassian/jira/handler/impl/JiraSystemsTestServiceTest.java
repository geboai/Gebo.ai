/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.jira.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.HttpClientErrorException;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.atlassian.jira.handler.GJiraSystem;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * The test of a Jira connection asks Jira for one project through the paged search,
 * signed in with the credentials of the system: the unpaged list of the projects is
 * deprecated by Atlassian.
 */
class JiraSystemsTestServiceTest {
	private static final String NO_PROJECTS = "{\"maxResults\":1,\"startAt\":0,\"total\":0,\"isLast\":true,\"values\":[]}";
	private final List<String> asked = Collections.synchronizedList(new ArrayList<>());
	private final List<String> signedInAs = Collections.synchronizedList(new ArrayList<>());
	private int answer = 200;
	private HttpServer jira;
	private JiraSystemsTestService service;
	private GJiraSystem system;

	@BeforeEach
	void setUp() throws Exception {
		jira = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		jira.createContext("/", exchange -> {
			asked.add(exchange.getRequestURI().toString());
			signedInAs.add(exchange.getRequestHeaders().getFirst("Authorization"));
			final byte[] body = NO_PROJECTS.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(answer, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		jira.start();
		final GeboTokenContent token = new GeboTokenContent();
		token.setUser("reader@example.test");
		token.setToken("test-token");
		service = new JiraSystemsTestService();
		service.secretsService = mock(IGeboSecretsAccessService.class);
		when(service.secretsService.getSecretContentById("secret")).thenReturn(token);
		system = new GJiraSystem();
		system.setSecretCode("secret");
		system.setBaseUri("http://localhost:" + jira.getAddress().getPort());
	}

	@AfterEach
	void tearDown() {
		jira.stop(0);
	}

	@Test
	void asksForOneProjectWithThePagedSearch() {
		final OperationStatus<GJiraSystem> status = service.testJiraSystem(system);

		assertFalse(status.isHasErrorMessages(), "a site with no project to see is connected");
		assertEquals(1, asked.size(), asked.toString());
		assertTrue(asked.get(0).startsWith("/rest/api/3/project/search?"), asked.toString());
		assertTrue(asked.get(0).contains("maxResults=1"), asked.toString());
		assertEquals("Basic " + Base64.getEncoder().encodeToString("reader@example.test:test-token".getBytes(StandardCharsets.UTF_8)),
				signedInAs.get(0));
	}

	@Test
	void refusedCredentialsAreNotAConnection() {
		answer = 401;
		assertThrows(HttpClientErrorException.Unauthorized.class, () -> service.testJiraSystem(system));
	}
}
