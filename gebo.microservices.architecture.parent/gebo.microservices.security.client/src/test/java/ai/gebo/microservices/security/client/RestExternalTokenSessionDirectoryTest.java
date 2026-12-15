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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import ai.gebo.microservices.cluster.cache.GeboTtlCache;

/**
 * What a service that does not complete the single sign-on logins does to know
 * the session of a provider token: asking heimdall, keeping the answer a short
 * time, "none" included, and taking the token for a session of its own when
 * heimdall does not answer.
 */
class RestExternalTokenSessionDirectoryTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH
			+ "/findSessionOfExternalToken";

	private HeimdallStub heimdall;
	private RestExternalTokenSessionDirectory directory;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		directory = new RestExternalTokenSessionDirectory(heimdall.webClient(), HeimdallStub.urlResolver(),
				() -> "service-token", HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH,
				new GeboTtlCache(Duration.ofMinutes(10), 100));
	}

	@Test
	void aTokenALoginHandedOutIsOfTheSessionOfThatLogin() {
		heimdall.answers("{\"tokenId\":\"hash-1\",\"sessionId\":\"session-of-the-login\"}");

		assertThat(directory.sessionIdOfToken("hash-1")).isEqualTo("session-of-the-login");

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL);
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer service-token");
		assertThat(sent.json()).containsOnlyKeys("tokenId").containsEntry("tokenId", "hash-1");
	}

	@Test
	void aTokenNoLoginHandedOutIsOfNoSession() {
		heimdall.answers("{\"tokenId\":\"hash-2\",\"sessionId\":null}");

		assertThat(directory.sessionIdOfToken("hash-2")).isNull();
		assertThat(directory.sessionIdOfToken(null)).isNull();
		assertThat(heimdall.requests).hasSize(1);
	}

	@Test
	void anAnswerIsKeptForItsTimeKnownOrNot() {
		heimdall.answers("{\"tokenId\":\"hash-1\",\"sessionId\":\"session-of-the-login\"}");
		directory.sessionIdOfToken("hash-1");
		directory.sessionIdOfToken("hash-1");
		heimdall.answers("{\"tokenId\":\"hash-2\"}");
		directory.sessionIdOfToken("hash-2");
		directory.sessionIdOfToken("hash-2");

		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void whenHeimdallDoesNotAnswerTheTokenIsASessionOfItsOwnAndIsAskedAgain() {
		heimdall.fails(HttpStatus.SERVICE_UNAVAILABLE);
		assertThat(directory.sessionIdOfToken("hash-1")).isNull();

		heimdall.answers("{\"tokenId\":\"hash-1\",\"sessionId\":\"session-of-the-login\"}");
		assertThat(directory.sessionIdOfToken("hash-1")).isEqualTo("session-of-the-login");
		assertThat(heimdall.requests).hasSize(2);
	}
}
