/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;

/**
 * The gateway, with its own configuration, writes in {@code X-Forwarded-For} the
 * address it is called from and drops the {@code X-Forwarded-*} a client sends: the
 * services record that address as a session's, and only for the requests that carry
 * it.
 */
@SpringBootTest(classes = { GatewayApplication.class,
		GatewayForwardedForTest.ProbeRoute.class }, webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
				"eureka.client.enabled=false", "eureka.client.register-with-eureka=false",
				"eureka.client.fetch-registry=false" })
class GatewayForwardedForTest {

	/** The backend behind the probe route: keeps the headers of the last request. */
	private static final HttpServer BACKEND;
	private static final AtomicReference<Headers> RECEIVED = new AtomicReference<>();

	static {
		try {
			BACKEND = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
		BACKEND.createContext("/", exchange -> {
			RECEIVED.set(exchange.getRequestHeaders());
			byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		BACKEND.start();
	}

	@AfterAll
	static void stopBackend() {
		BACKEND.stop(0);
	}

	@Value("${local.server.port}")
	int gatewayPort;

	@BeforeEach
	void clear() {
		RECEIVED.set(null);
	}

	/** A route to the probe backend, next to the gateway's own. */
	@TestConfiguration
	static class ProbeRoute {

		@Bean
		RouteLocator probeRoute(RouteLocatorBuilder routes) {
			return routes.routes().route("forwarded-for-probe",
					route -> route.path("/forwarded-for-probe/**")
							.uri("http://127.0.0.1:" + BACKEND.getAddress().getPort()))
					.build();
		}
	}

	private Headers send(String... headers) throws Exception {
		HttpRequest.Builder request = HttpRequest
				.newBuilder(URI.create("http://127.0.0.1:" + gatewayPort + "/forwarded-for-probe/anything"));
		if (headers.length > 0) {
			request.headers(headers);
		}
		HttpResponse<String> response = HttpClient.newHttpClient().send(request.build(),
				HttpResponse.BodyHandlers.ofString());
		assertThat(response.statusCode()).isEqualTo(200);
		return RECEIVED.get();
	}

	@Test
	void theGatewayWritesTheAddressItIsCalledFrom() throws Exception {
		Headers received = send();

		assertThat(received.getFirst("X-Forwarded-For")).isEqualTo("127.0.0.1");
	}

	@Test
	void whatAClientSendsIsReplaced() throws Exception {
		Headers received = send("X-Forwarded-For", "203.0.113.9", "X-Forwarded-Host", "forged.example.org");

		assertThat(received.get("X-Forwarded-For")).containsExactly("127.0.0.1");
		assertThat(String.valueOf(received.get("X-Forwarded-Host"))).doesNotContain("forged.example.org");
	}
}
