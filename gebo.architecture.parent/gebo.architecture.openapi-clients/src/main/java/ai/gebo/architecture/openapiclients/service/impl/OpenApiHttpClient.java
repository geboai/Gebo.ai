/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.net.ssl.SSLContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.restintegration.abstraction.layer.GeboHttpClientObservations;
import io.micrometer.observation.ObservationRegistry;

/**
 * Sends the calls to the registered web services. A call goes to the address it was
 * written for and to no other: an answer that sends elsewhere is followed only when
 * a resource is read and it stays on the same host, so that neither the credentials
 * nor the data of a call reach a host nobody registered.
 */
@Component
public class OpenApiHttpClient {
	private static final Logger LOGGER = LoggerFactory.getLogger(OpenApiHttpClient.class);
	private static final int MAX_REDIRECTIONS = 3;

	/** What a web service answered. */
	public record Answer(int status, HttpHeaders headers, byte[] body, boolean tooLarge) {
		public boolean isError() {
			return status >= 400;
		}

		public boolean isRedirection() {
			return status >= 300 && status < 400 && status != 304;
		}
	}

	/** The most clients kept for the client certificates: past it, they are made again. */
	private static final int MAX_CERTIFIED_CLIENTS = 64;

	private final OpenApiClientsConfig settings;
	private final ObservationRegistry observations;
	private final HttpClient client;
	/** A client for each TLS context with a client certificate: its connections are its own. */
	private final Map<SSLContext, HttpClient> certified = new ConcurrentHashMap<>();

	public OpenApiHttpClient(OpenApiClientsConfig settings, ObjectProvider<ObservationRegistry> observations) {
		this.settings = settings;
		this.observations = GeboHttpClientObservations.registryOf(observations);
		this.client = builder().build();
	}

	private HttpClient.Builder builder() {
		return HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER)
				.connectTimeout(Duration.ofSeconds(Math.max(1, settings.getRequestTimeoutSeconds())));
	}

	/** The time, in seconds, a call waits for its answer when its service sets none. */
	public int defaultTimeoutSeconds() {
		return settings.getRequestTimeoutSeconds();
	}

	/**
	 * Sends a request and reads its answer, whatever its status.
	 *
	 * @param timeoutSeconds the time it waits, null for the one of the installation
	 * @param maxBytes       what is longer is not read
	 */
	public Answer send(OpenApiRequest request, Integer timeoutSeconds, int maxBytes) throws IOException {
		return send(request, timeoutSeconds, maxBytes, null);
	}

	/**
	 * Sends a request and reads its answer, whatever its status.
	 *
	 * @param timeoutSeconds the time it waits, null for the one of the installation
	 * @param maxBytes       what is longer is not read
	 * @param tls            the TLS context with the client certificate the
	 *                       connection presents (mutual TLS); null: none is presented
	 */
	public Answer send(OpenApiRequest request, Integer timeoutSeconds, int maxBytes, SSLContext tls)
			throws IOException {
		final JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
				tls != null ? certifiedClient(tls) : client);
		factory.setReadTimeout(
				Duration.ofSeconds(timeoutSeconds != null ? timeoutSeconds : settings.getRequestTimeoutSeconds()));
		final RestClient rest = GeboHttpClientObservations
				.observed(RestClient.builder().requestFactory(factory), observations).build();
		URI at = request.uri();
		Answer answer = exchange(rest, request, at, maxBytes);
		for (int i = 0; i < MAX_REDIRECTIONS && answer.isRedirection() && "GET".equals(request.method()); i++) {
			final URI next = answer.headers().getLocation() != null ? at.resolve(answer.headers().getLocation()) : null;
			if (next == null || !sameHost(at, next)) {
				break;
			}
			at = next;
			answer = exchange(rest, request, at, maxBytes);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug(request + ": " + answer.status() + ", " + answer.body().length + " byte(s)");
		}
		return answer;
	}

	private HttpClient certifiedClient(SSLContext tls) {
		if (certified.size() >= MAX_CERTIFIED_CLIENTS && !certified.containsKey(tls)) {
			certified.clear();
		}
		return certified.computeIfAbsent(tls, x -> {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("A new HTTP client presenting a client certificate");
			}
			return builder().sslContext(x).build();
		});
	}

	private static boolean sameHost(URI one, URI other) {
		return one.getScheme().equalsIgnoreCase(other.getScheme()) && one.getHost() != null
				&& one.getHost().equalsIgnoreCase(other.getHost()) && one.getPort() == other.getPort();
	}

	private static Answer exchange(RestClient rest, OpenApiRequest request, URI at, int maxBytes) {
		final RestClient.RequestBodySpec call = rest.method(HttpMethod.valueOf(request.method())).uri(at);
		for (Map.Entry<String, String> header : request.headers().entrySet()) {
			call.header(header.getKey(), header.getValue());
		}
		if (request.body() != null) {
			call.body(request.body());
		}
		return call.exchange((sent, received) -> {
			final HttpHeaders headers = new HttpHeaders();
			headers.putAll(received.getHeaders());
			try (InputStream content = received.getBody()) {
				final byte[] body = content.readNBytes(maxBytes + 1);
				final boolean tooLarge = body.length > maxBytes;
				return new Answer(received.getStatusCode().value(), headers, tooLarge ? new byte[0] : body, tooLarge);
			}
		});
	}
}
