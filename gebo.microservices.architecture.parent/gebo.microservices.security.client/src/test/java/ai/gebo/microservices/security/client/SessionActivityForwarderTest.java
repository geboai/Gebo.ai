/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import reactor.core.publisher.Mono;

/**
 * A service that does not own the sessions records, on every authenticated request,
 * a touch of the request's session, without calling anybody, and forwards the
 * latest touch of each session to heimdall in one call an interval, with no token
 * in it; heimdall failing never reaches a request.
 */
class SessionActivityForwarderTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH + "/touchSessions";

	private HeimdallStub heimdall;
	private SessionActivityForwarder forwarder;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		heimdall.answers(null);
		forwarder = forwarderOf(heimdall.webClient(), Duration.ofMinutes(2), 100);
	}

	private static SessionActivityForwarder forwarderOf(WebClient webClient, Duration interval, int maxSessions) {
		return new SessionActivityForwarder(webClient, HeimdallStub.urlResolver(), () -> "service-token",
				HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, interval, maxSessions);
	}

	/** The claims of a login's token, as the token provider hands them to an observer. */
	private static Map<String, Object> sessionClaims(String sessionId) {
		Map<String, Object> claims = new HashMap<>();
		claims.put(LocalJwtTokenProvider.SESSION_ID_CLAIM, sessionId);
		claims.put("sub", "mario.rossi@example.org");
		claims.put(LocalJwtTokenProvider.AUTH_TYPE_CLAIM, "LOCAL_JWT");
		claims.put(LocalJwtTokenProvider.AUTH_PROVIDER_CLAIM, "local");
		claims.put(LocalJwtTokenProvider.INSTALLATION_ID_CLAIM, "installation-1");
		claims.put("roles", List.of("USER"));
		claims.put("exp", 1_900_000_000L);
		return claims;
	}

	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> touchesSent() {
		return (List<Map<String, Object>>) (List<?>) JsonParserFactory.getJsonParser()
				.parseList(heimdall.last().body());
	}

	private static Map<String, Object> touchOf(List<Map<String, Object>> touches, String tokenId) {
		return touches.stream().filter(touch -> tokenId.equals(touch.get("tokenId"))).findFirst().orElseThrow();
	}

	@Test
	void aRequestOnlyRecordsItsTouch() {
		for (int i = 0; i < 50; i++) {
			forwarder.onAuthenticated("jti-" + i, sessionClaims("session-" + (i % 5)), "192.168.1.10", "Firefox");
		}

		assertThat(heimdall.requests).isEmpty();
	}

	@Test
	void theLatestTouchOfEachSessionGoesInOneCallWithOnlyWhatTheStoreRecords() {
		long before = System.currentTimeMillis();
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");
		// a renewed token of the same login, from another address: the same session
		forwarder.onAuthenticated("jti-2", sessionClaims("session-1"), "192.168.1.11", "Chrome");
		forwarder.onAuthenticated("key-1", Map.of(LocalJwtTokenProvider.API_KEY_CLAIM, Boolean.TRUE, "sub", "bot"),
				"10.1.1.1", "curl");
		forwarder.onAuthenticated("hash-1", Map.of(LocalJwtTokenProvider.OAUTH2_TOKEN_CLAIM, Boolean.TRUE,
				LocalJwtTokenProvider.AUTH_PROVIDER_REGISTRATION_ID, "keycloak", "exp", new Date(1_900_000_000_000L)),
				"10.1.1.2", "Safari");

		forwarder.forward();

		assertThat(heimdall.requests).hasSize(1);
		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL);
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer service-token");
		List<Map<String, Object>> touches = touchesSent();
		assertThat(touches).hasSize(3);

		Map<String, Object> login = touchOf(touches, "jti-2");
		assertThat(login).containsOnlyKeys("tokenId", "claims", "clientIp", "userAgent", "seenAt")
				.containsEntry("clientIp", "192.168.1.11").containsEntry("userAgent", "Chrome");
		assertThat(((Number) login.get("seenAt")).longValue()).isBetween(before, System.currentTimeMillis());
		assertThat(login.get("claims")).isEqualTo(Map.of(LocalJwtTokenProvider.SESSION_ID_CLAIM, "session-1", "sub",
				"mario.rossi@example.org", LocalJwtTokenProvider.AUTH_TYPE_CLAIM, "LOCAL_JWT",
				LocalJwtTokenProvider.AUTH_PROVIDER_CLAIM, "local", "exp", 1_900_000_000));

		assertThat(touchOf(touches, "key-1").get("claims"))
				.isEqualTo(Map.of(LocalJwtTokenProvider.API_KEY_CLAIM, true, "sub", "bot"));
		// the provider's token goes by its hash, its expiration in seconds as the store reads it
		// (the JSON parser reads a number that fits as an int)
		assertThat(touchOf(touches, "hash-1").get("claims")).isEqualTo(Map.of(LocalJwtTokenProvider.OAUTH2_TOKEN_CLAIM,
				true, LocalJwtTokenProvider.AUTH_PROVIDER_REGISTRATION_ID, "keycloak", "exp", 1_900_000_000));
	}

	@Test
	void aCallFromAnotherServiceKeepsTheAddressAndUserAgentTheGatewayForwarded() {
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");
		// the same session, on a call from another service: no address, no user agent
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), null, null);
		// a session seen only through calls from other services has none
		forwarder.onAuthenticated("jti-2", sessionClaims("session-2"), null, null);

		forwarder.forward();

		List<Map<String, Object>> touches = touchesSent();
		assertThat(touchOf(touches, "jti-1")).containsEntry("clientIp", "192.168.1.10").containsEntry("userAgent",
				"Firefox");
		assertThat(touchOf(touches, "jti-2")).containsEntry("clientIp", null).containsEntry("userAgent", null);
	}

	@Test
	void aSessionIsForwardedAtMostOnceAnInterval() {
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");
		forwarder.forward();
		// nothing new: no call
		forwarder.forward();
		assertThat(heimdall.requests).hasSize(1);

		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");
		forwarder.forward();
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void aTokenTheServicesMintForEachOtherIsNeverRecorded() {
		Map<String, Object> serviceToken = Map.of("sub", "gebo-system", LocalJwtTokenProvider.AUTH_TYPE_CLAIM,
				"LOCAL_JWT");

		forwarder.onAuthenticated("jti-9", serviceToken, "10.0.0.5", "ReactorNetty");
		forwarder.onAuthenticated(null, sessionClaims("session-1"), "10.0.0.5", "ReactorNetty");
		forwarder.forward();

		assertThat(heimdall.requests).isEmpty();
	}

	@Test
	void heimdallFailingReachesNoRequestAndTheLatestTouchesAreKept() {
		heimdall.fails(HttpStatus.SERVICE_UNAVAILABLE);
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");
		forwarder.onAuthenticated("jti-2", sessionClaims("session-2"), "192.168.1.20", "Firefox");

		forwarder.forward();
		assertThat(heimdall.requests).hasSize(1);
		// requests keep being recorded meanwhile
		forwarder.onAuthenticated("jti-3", sessionClaims("session-1"), "192.168.1.11", "Chrome");

		heimdall.answers(null);
		forwarder.forward();

		assertThat(heimdall.requests).hasSize(2);
		List<Map<String, Object>> touches = touchesSent();
		assertThat(touches).extracting(touch -> touch.get("tokenId")).containsExactlyInAnyOrder("jti-3", "jti-2");
		assertThat(touchOf(touches, "jti-3")).containsEntry("clientIp", "192.168.1.11");
	}

	@Test
	void heimdallNotResolvableIsAFailureLikeAnother() {
		forwarder = new SessionActivityForwarder(heimdall.webClient(), HeimdallStub.urlResolver(), () -> null,
				"nobody_gebo_ai", HeimdallStub.BASE_PATH, Duration.ofMinutes(2), 100);
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");

		forwarder.forward();

		assertThat(heimdall.requests).isEmpty();
	}

	@Test
	void pastTheBoundTheTouchesOfFurtherSessionsAreDropped() {
		forwarder = forwarderOf(heimdall.webClient(), Duration.ofMinutes(2), 2);
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");
		forwarder.onAuthenticated("jti-2", sessionClaims("session-2"), "192.168.1.10", "Firefox");
		forwarder.onAuthenticated("jti-3", sessionClaims("session-3"), "192.168.1.10", "Firefox");
		// a session already kept still gets its latest touch
		forwarder.onAuthenticated("jti-4", sessionClaims("session-1"), "192.168.1.10", "Firefox");

		forwarder.forward();

		assertThat(touchesSent()).extracting(touch -> touch.get("tokenId")).containsExactlyInAnyOrder("jti-4",
				"jti-2");
	}

	@Test
	void onceStartedItForwardsEveryIntervalOnAThreadOfItsOwn() throws InterruptedException {
		CountDownLatch called = new CountDownLatch(1);
		Thread[] caller = new Thread[1];
		WebClient webClient = WebClient.builder().exchangeFunction(request -> {
			caller[0] = Thread.currentThread();
			called.countDown();
			return Mono.just(ClientResponse.create(HttpStatus.OK).build());
		}).build();
		forwarder = forwarderOf(webClient, Duration.ofMillis(50), 100);
		forwarder.onAuthenticated("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");

		forwarder.start();
		try {
			assertThat(called.await(10, TimeUnit.SECONDS)).isTrue();
			assertThat(caller[0].getName()).isEqualTo("gebo-session-activity-forwarder");
		} finally {
			forwarder.stop();
		}
	}
}
