/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.heimdall.oauth2;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.ConnectException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;
import reactor.core.publisher.Mono;

/**
 * Heimdall asks brain what uses an OAuth2 configuration, as the platform's system
 * identity, and reports every use brain tells; when brain cannot tell, it reports
 * the uses brain keeps as not verifiable, so that the configuration is not deleted.
 */
class BrainOauth2ConfigurationUsageTest {

	private static final String MICROSERVICE_ID = "brain_gebo_ai";
	private static final String BASE_URL = "http://brain:13001/brain";
	private static final String BASE_PATH = "api/cluster/Oauth2ConfigurationUsesController";
	private static final String URL = BASE_URL + "/" + BASE_PATH + "/oauth2ConfigurationUses";

	private BrainStub brain;
	private BrainOauth2ConfigurationUsage usage;

	@BeforeEach
	void setUp() {
		brain = new BrainStub();
		usage = usage(() -> "service-token", Duration.ofSeconds(5));
	}

	private BrainOauth2ConfigurationUsage usage(Supplier<String> serviceToken, Duration timeout) {
		GeboMicroserviceUrlResolver urlResolver = GeboMicroserviceUrlResolver
				.direct(GeboMicroservicesTopology.of(List.of()), Map.of(MICROSERVICE_ID, BASE_URL));
		return new BrainOauth2ConfigurationUsage(WebClient.builder().exchangeFunction(brain).build(), urlResolver,
				serviceToken, MICROSERVICE_ID, "/" + BASE_PATH + "/", timeout);
	}

	@Test
	void theUsesBrainTellsAreTheUses() {
		brain.answers(HttpStatus.OK,
				"[\"the remote A2A agent Billing (billing)\",\"the MCP server Tickets (tickets)\"]");

		assertThat(usage.usesOf("keycloak-1")).containsExactly("the remote A2A agent Billing (billing)",
				"the MCP server Tickets (tickets)");

		ClientRequest sent = brain.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.GET);
		assertThat(sent.url()).hasToString(URL + "?registrationId=keycloak-1");
		assertThat(sent.headers().getFirst(HttpHeaders.AUTHORIZATION)).isEqualTo("Bearer service-token");
	}

	@Test
	void aConfigurationBrainKnowsNoUseOfHasNone() {
		brain.answers(HttpStatus.OK, "[]");

		assertThat(usage.usesOf("keycloak-1")).isEmpty();
	}

	@Test
	void theRegistrationIdIsSentEncoded() {
		brain.answers(HttpStatus.OK, "[]");

		usage.usesOf("a+b c");

		assertThat(brain.last().url().getRawQuery()).isEqualTo("registrationId=a%2Bb%20c");
	}

	@Test
	void aConfigurationWithNoIdIsNotAskedAbout() {
		assertThat(usage.usesOf(null)).isEmpty();
		assertThat(brain.requests).isEmpty();
	}

	@Test
	void whenBrainAnswersAnErrorItsUsesCannotBeVerified() {
		brain.answers(HttpStatus.INTERNAL_SERVER_ERROR, null);
		assertThat(usage.usesOf("keycloak-1")).containsExactly(BrainOauth2ConfigurationUsage.NOT_VERIFIABLE);

		// what the gateway or a stranger would be told: refused by brain's guard
		brain.answers(HttpStatus.FORBIDDEN, null);
		assertThat(usage.usesOf("keycloak-1")).containsExactly(BrainOauth2ConfigurationUsage.NOT_VERIFIABLE);
	}

	@Test
	void whenBrainCannotBeReachedItsUsesCannotBeVerified() {
		brain.unreachable();

		assertThat(usage.usesOf("keycloak-1")).containsExactly(BrainOauth2ConfigurationUsage.NOT_VERIFIABLE);
	}

	@Test
	void whenBrainDoesNotAnswerInTimeItsUsesCannotBeVerified() {
		usage = usage(() -> "service-token", Duration.ofMillis(200));
		brain.silent();

		long started = System.nanoTime();
		assertThat(usage.usesOf("keycloak-1")).containsExactly(BrainOauth2ConfigurationUsage.NOT_VERIFIABLE);
		assertThat(Duration.ofNanos(System.nanoTime() - started)).isLessThan(Duration.ofSeconds(5));
	}

	@Test
	void anEmptyAnswerIsNotTakenForNoUse() {
		brain.answers(HttpStatus.OK, null);

		assertThat(usage.usesOf("keycloak-1")).containsExactly(BrainOauth2ConfigurationUsage.NOT_VERIFIABLE);
	}

	@Test
	void whenNoServiceTokenCanBeMintedBrainIsNotAskedAndItsUsesCannotBeVerified() {
		usage = usage(() -> {
			throw new IllegalStateException("no signing key");
		}, Duration.ofSeconds(5));

		assertThat(usage.usesOf("keycloak-1")).containsExactly(BrainOauth2ConfigurationUsage.NOT_VERIFIABLE);
		assertThat(brain.requests).isEmpty();
	}

	@Test
	void whenBrainCannotBeResolvedItsUsesCannotBeVerified() {
		usage = new BrainOauth2ConfigurationUsage(WebClient.builder().exchangeFunction(brain).build(),
				GeboMicroserviceUrlResolver.direct(GeboMicroservicesTopology.of(List.of()), Map.of()),
				() -> "service-token", MICROSERVICE_ID, BASE_PATH, Duration.ofSeconds(5));

		assertThat(usage.usesOf("keycloak-1")).containsExactly(BrainOauth2ConfigurationUsage.NOT_VERIFIABLE);
		assertThat(brain.requests).isEmpty();
	}

	/**
	 * Brain as heimdall sees it, without a network: it keeps every request it was
	 * sent and answers what the test told it to.
	 */
	static class BrainStub implements ExchangeFunction {

		final List<ClientRequest> requests = new ArrayList<>();
		private Mono<ClientResponse> response = Mono.error(new IllegalStateException("no answer set"));

		void answers(HttpStatus status, String json) {
			ClientResponse.Builder builder = ClientResponse.create(status);
			if (json != null) {
				builder.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE).body(json);
			}
			ClientResponse built = builder.build();
			response = Mono.just(built);
		}

		void unreachable() {
			response = Mono.error(new ConnectException("Connection refused: brain/10.0.0.5:13001"));
		}

		void silent() {
			response = Mono.never();
		}

		ClientRequest last() {
			return requests.get(requests.size() - 1);
		}

		@Override
		public Mono<ClientResponse> exchange(ClientRequest request) {
			requests.add(request);
			return response;
		}
	}
}
