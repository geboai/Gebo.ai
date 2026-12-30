/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;

import ai.gebo.restintegration.abstraction.layer.GeboHttpClientObservations;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import io.micrometer.observation.ObservationRegistry;
import tools.jackson.databind.ObjectMapper;

/**
 * Calls an OAuth2 endpoint and gives back what it answered, an error answer
 * included: the code and the description of a refusal are what the caller acts
 * on. The client authenticates with its secret, in the way its configuration
 * states: a server refuses the other way for a client registered with one.
 */
@Service
public class GOauth2TokenEndpointClient {
	private static final Logger LOGGER = LoggerFactory.getLogger(GOauth2TokenEndpointClient.class);
	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
	private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	/**
	 * What an endpoint answered.
	 *
	 * @param status the HTTP status
	 * @param body   the JSON object of the answer; empty when the answer is not one
	 */
	public record Answer(int status, Map<String, Object> body) {

		/** Whether the answer is a success: a 2xx status and no error code. */
		public boolean ok() {
			return status >= 200 && status < 300 && error() == null;
		}

		/** The OAuth error code of a refusal. */
		public String error() {
			return string("error");
		}

		public String errorDescription() {
			return string("error_description");
		}

		public String string(String field) {
			Object value = body != null ? body.get(field) : null;
			return value != null ? value.toString() : null;
		}

		@Override
		public String toString() {
			// never the values: a success carries tokens
			return "Answer[status=" + status + ", error=" + error() + ", fields=" + (body != null ? body.keySet() : List.of())
					+ "]";
		}
	}

	private final RestClient restClient;

	@Autowired
	public GOauth2TokenEndpointClient(ObjectProvider<ObservationRegistry> observationRegistry) {
		this(GeboHttpClientObservations.registryOf(observationRegistry));
	}

	GOauth2TokenEndpointClient(ObservationRegistry observationRegistry) {
		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
		requestFactory.setReadTimeout(READ_TIMEOUT);
		this.restClient = GeboHttpClientObservations
				.observed(RestClient.builder().requestFactory(requestFactory), observationRegistry).build();
	}

	/**
	 * Posts a form to a token endpoint as a client.
	 *
	 * @param tokenEndpoint the address of the endpoint
	 * @param clientId      the client
	 * @param clientSecret  its secret
	 * @param method        how the client authenticates: in the form
	 *                      ({@code CLIENT_SECRET_POST}) or with HTTP Basic
	 *                      ({@code CLIENT_SECRET_BASIC}, and when null)
	 * @param form          the parameters of the request; not modified
	 * @return the answer, also when it is a refusal
	 * @throws IOException              when the endpoint does not answer
	 * @throws IllegalArgumentException for a way of authenticating that is not one
	 *                                  of the two with the client secret
	 */
	public Answer post(String tokenEndpoint, String clientId, String clientSecret, Oauth2ClientAuthMethod method,
			MultiValueMap<String, String> form) throws IOException {
		Oauth2ClientAuthMethod used = method != null ? method : Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC;
		MultiValueMap<String, String> sent = new LinkedMultiValueMap<>(form);
		HttpHeaders headers = new HttpHeaders();
		switch (used) {
		case CLIENT_SECRET_BASIC -> headers.set(HttpHeaders.AUTHORIZATION, basic(clientId, clientSecret));
		case CLIENT_SECRET_POST -> {
			sent.set("client_id", clientId);
			sent.set("client_secret", clientSecret);
		}
		default -> throw new IllegalArgumentException("The client " + clientId + " authenticates with " + used
				+ ": this request is made with the client secret, in the form or with HTTP Basic");
		}
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
		headers.setAccept(List.of(MediaType.APPLICATION_JSON));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Asking {} as client {} ({}), grant type {}", RestTemplateWrapperService.masked(tokenEndpoint),
					clientId, used, form.getFirst("grant_type"));
		}
		Answer answer = exchange(restClient.post().uri(URI.create(tokenEndpoint)).headers(h -> h.addAll(headers))
				.body(sent), tokenEndpoint);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{} answered {}", RestTemplateWrapperService.masked(tokenEndpoint), answer);
		}
		return answer;
	}

	/** Reads a JSON document published at an address, with no credential. */
	public Answer get(String address) throws IOException {
		return exchange(restClient.get().uri(URI.create(address)).accept(MediaType.APPLICATION_JSON), address);
	}

	private static Answer exchange(RestClient.RequestHeadersSpec<?> request, String address) throws IOException {
		try {
			return request.exchange((sentRequest, response) -> {
				byte[] body = StreamUtils.copyToByteArray(response.getBody());
				return new Answer(response.getStatusCode().value(), json(body));
			});
		} catch (RuntimeException e) {
			throw new IOException(RestTemplateWrapperService.masked(address) + " did not answer: " + e.getMessage(), e);
		}
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> json(byte[] body) {
		if (body == null || body.length == 0) {
			return Map.of();
		}
		try {
			Object value = OBJECT_MAPPER.readValue(body, Object.class);
			return value instanceof Map<?, ?> map ? (Map<String, Object>) map : Map.of();
		} catch (RuntimeException e) {
			return Map.of();
		}
	}

	/** HTTP Basic of a client: id and secret form-encoded first, as RFC 6749 §2.3.1 asks. */
	static String basic(String clientId, String clientSecret) {
		String pair = URLEncoder.encode(clientId, StandardCharsets.UTF_8) + ":"
				+ URLEncoder.encode(clientSecret != null ? clientSecret : "", StandardCharsets.UTF_8);
		return "Basic " + Base64.getEncoder().encodeToString(pair.getBytes(StandardCharsets.UTF_8));
	}
}
