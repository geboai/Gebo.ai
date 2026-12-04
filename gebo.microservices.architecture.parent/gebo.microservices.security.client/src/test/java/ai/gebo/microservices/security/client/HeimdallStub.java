/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.client;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.boot.json.JsonParserFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.reactive.MockClientHttpRequest;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;
import reactor.core.publisher.Mono;

/**
 * Heimdall as the security clients see it, without a network: it keeps every
 * request it was sent, as it would have gone on the wire, and answers what the test
 * told it to.
 */
class HeimdallStub implements ExchangeFunction {

	static final String MICROSERVICE_ID = "heimdall_gebo_ai";
	static final String BASE_URL = "http://heimdall:13000/heimdall";
	static final String BASE_PATH = "api/cluster/SecurityController";

	/** One request as it left the client. */
	record Sent(HttpMethod method, URI url, HttpHeaders headers, String body) {

		/** The JSON body, read as heimdall's controller would. */
		Map<String, Object> json() {
			return JsonParserFactory.getJsonParser().parseMap(body);
		}
	}

	final List<Sent> requests = new ArrayList<>();
	private HttpStatus status = HttpStatus.OK;
	private String answer;

	/** The next requests are answered 200 with this JSON; {@code null} for no body. */
	void answers(String json) {
		this.status = HttpStatus.OK;
		this.answer = json;
	}

	void fails(HttpStatus status) {
		this.status = status;
		this.answer = null;
	}

	Sent last() {
		return requests.get(requests.size() - 1);
	}

	WebClient webClient() {
		return WebClient.builder().exchangeFunction(this).build();
	}

	static GeboMicroserviceUrlResolver urlResolver() {
		return GeboMicroserviceUrlResolver.direct(GeboMicroservicesTopology.of(List.of()),
				Map.of(MICROSERVICE_ID, BASE_URL));
	}

	@Override
	public Mono<ClientResponse> exchange(ClientRequest request) {
		// Written as the real connector would write it, so that the body kept is the
		// JSON heimdall would receive and not the object the client built.
		MockClientHttpRequest written = new MockClientHttpRequest(request.method(), request.url());
		request.writeTo(written, ExchangeStrategies.withDefaults()).block();
		requests.add(new Sent(request.method(), request.url(), written.getHeaders(),
				written.getBodyAsString().block()));
		ClientResponse.Builder response = ClientResponse.create(status);
		if (answer != null) {
			response.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE).body(answer);
		}
		return Mono.just(response.build());
	}
}
