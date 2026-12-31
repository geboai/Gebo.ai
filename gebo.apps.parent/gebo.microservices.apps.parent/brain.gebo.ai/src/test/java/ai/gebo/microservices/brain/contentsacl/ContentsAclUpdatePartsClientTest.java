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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.reactive.function.client.WebClient;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;

/** What brain sends to a content service, and what it makes of the answers. */
class ContentsAclUpdatePartsClientTest {
	private final List<String> requests = new ArrayList<>();
	private HttpServer service;
	private volatile int status = 200;
	private volatile String body = "";
	private ContentsAclUpdatePartsClient client;

	@BeforeEach
	void setUp() throws Exception {
		service = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		service.createContext("/jira/", exchange -> {
			requests.add(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " "
					+ exchange.getRequestHeaders().getFirst("Authorization") + " "
					+ new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			final byte[] answer = body.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", status == 200 ? "application/json" : "text/plain");
			exchange.sendResponseHeaders(status, answer.length == 0 ? -1 : answer.length);
			if (answer.length > 0) {
				exchange.getResponseBody().write(answer);
			}
			exchange.close();
		});
		service.start();
		final String url = "http://localhost:" + service.getAddress().getPort() + "/jira";
		client = new ContentsAclUpdatePartsClient(WebClient.create(),
				GeboMicroserviceUrlResolver.direct(GeboMicroservicesTopology.defaults(), Map.of("jira_gebo_ai", url)),
				mock(DiscoveryClient.class), () -> "a-token", "api/cluster/ContentsAclUpdatePartController");
	}

	@AfterEach
	void tearDown() {
		service.stop(0);
	}

	@Test
	void aPartIsStartedFollowedAndStopped() {
		body = "{\"progress\":{\"jobId\":\"j\",\"state\":\"RUNNING\",\"total\":7},\"contentsDone\":true}";
		final ContentsAclUpdateScope scope = new ContentsAclUpdateScope();
		scope.setProjectCodes(List.of("p"));

		final ContentsAclUpdatePartProgress started = client.start("jira_gebo_ai", scope);
		client.getProgress("jira_gebo_ai", "a+b");
		client.stop("jira_gebo_ai", "j", true);
		client.complete("jira_gebo_ai", "j");

		assertEquals(7, started.getProgress().getTotal());
		assertTrue(started.isContentsDone());
		final String base = "/jira/api/cluster/ContentsAclUpdatePartController/";
		assertTrue(requests.get(0).startsWith("POST " + base + "startContentsAclUpdatePart Bearer a-token {"));
		assertTrue(requests.get(0).contains("\"projectCodes\":[\"p\"]"));
		assertEquals("GET " + base + "getContentsAclUpdatePartProgress?jobId=a%2Bb Bearer a-token ", requests.get(1));
		assertEquals("POST " + base + "stopContentsAclUpdatePart?jobId=j&restore=true Bearer a-token ",
				requests.get(2));
		assertEquals("POST " + base + "completeContentsAclUpdatePart?jobId=j Bearer a-token ", requests.get(3));
	}

	@Test
	void aRefusalAndAnUnknownPartAreToldApart() {
		assertNull(client.getProgress("jira_gebo_ai", "unknown"));
		status = 409;
		body = "being updated already";

		assertEquals("being updated already", assertThrows(IllegalStateException.class,
				() -> client.start("jira_gebo_ai", new ContentsAclUpdateScope())).getMessage());
	}

	@Test
	void onlyTheContentServicesRunningAreAsked() {
		final DiscoveryClient discovery = mock(DiscoveryClient.class);
		when(discovery.getInstances(anyString())).thenAnswer(x -> List.of("jira-gebo-ai", "tyr-gebo-ai")
				.contains(x.getArgument(0)) ? List.of(new DefaultServiceInstance("i", "s", "h", 1, false)) : List.of());
		final ContentsAclUpdatePartsClient clustered = new ContentsAclUpdatePartsClient(WebClient.create(),
				GeboMicroserviceUrlResolver.loadBalanced(GeboMicroservicesTopology.defaults()), discovery, () -> null,
				"base");

		assertEquals(List.of("jira_gebo_ai"), clustered.contentServices());
		assertEquals("jira_gebo_ai", clustered.contentServiceOf("jira-module"));
	}
}
