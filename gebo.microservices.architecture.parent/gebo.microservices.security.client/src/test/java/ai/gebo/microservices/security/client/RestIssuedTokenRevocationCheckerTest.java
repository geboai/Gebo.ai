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
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * A service that does not own the users asks heimdall whether a token was revoked:
 * for the tokens something can revoke, with only the claims that tell it, keeping
 * the answer a short time per session, and refusing the token when heimdall does
 * not answer.
 */
class RestIssuedTokenRevocationCheckerTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH + "/isTokenRevoked";

	private HeimdallStub heimdall;
	private RestIssuedTokenRevocationChecker checker;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		checker = checkerWithTtl(Duration.ofMinutes(10));
	}

	private RestIssuedTokenRevocationChecker checkerWithTtl(Duration ttl) {
		return new RestIssuedTokenRevocationChecker(heimdall.webClient(), HeimdallStub.urlResolver(),
				() -> "service-token", HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, new GeboTtlCache(ttl, 100));
	}

	/** The claims of a login's token, as the token provider hands them to a checker. */
	private static Map<String, Object> sessionClaims(String sessionId) {
		Map<String, Object> claims = new HashMap<>();
		claims.put(LocalJwtTokenProvider.SESSION_ID_CLAIM, sessionId);
		claims.put("sub", "mario.rossi@example.org");
		claims.put(LocalJwtTokenProvider.AUTH_TYPE_CLAIM, "LOCAL_JWT");
		claims.put(LocalJwtTokenProvider.INSTALLATION_ID_CLAIM, "installation-1");
		claims.put("exp", new Date());
		return claims;
	}

	@Test
	void aSessionHeimdallRevokedIsRevokedHere() {
		heimdall.answers("true");

		assertThat(checker.isRevoked("jti-1", sessionClaims("session-1"))).isTrue();

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL);
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer service-token");
	}

	@Test
	void onlyTheClaimsARevocationIsToldBySaveTheTokenId() {
		heimdall.answers("false");

		assertThat(checker.isRevoked("jti-1", sessionClaims("session-1"))).isFalse();

		Map<String, Object> body = heimdall.last().json();
		assertThat(body).containsOnlyKeys("tokenId", "claims").containsEntry("tokenId", "jti-1");
		assertThat(body.get("claims")).isEqualTo(
				Map.of(LocalJwtTokenProvider.SESSION_ID_CLAIM, "session-1", "sub", "mario.rossi@example.org"));
	}

	@Test
	void theTokensOfOneSessionShareTheAnswerForItsTime() {
		heimdall.answers("false");

		assertThat(checker.isRevoked("jti-1", sessionClaims("session-1"))).isFalse();
		// a renewed token of the same login: the same session
		assertThat(checker.isRevoked("jti-2", sessionClaims("session-1"))).isFalse();
		assertThat(heimdall.requests).hasSize(1);

		assertThat(checker.isRevoked("jti-3", sessionClaims("session-2"))).isFalse();
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void withNoCacheTimeHeimdallIsAskedEveryTime() {
		checker = checkerWithTtl(Duration.ZERO);
		heimdall.answers("false");
		checker.isRevoked("jti-1", sessionClaims("session-1"));
		heimdall.answers("true");

		assertThat(checker.isRevoked("jti-2", sessionClaims("session-1"))).isTrue();
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void anApiKeyAndAProviderTokenAreAskedAboutByTheirOwnId() {
		heimdall.answers("true");

		assertThat(checker.isRevoked("key-1", Map.of(LocalJwtTokenProvider.API_KEY_CLAIM, Boolean.TRUE))).isTrue();
		assertThat(heimdall.last().json()).containsEntry("tokenId", "key-1");
		assertThat(heimdall.last().json().get("claims")).isEqualTo(Map.of(LocalJwtTokenProvider.API_KEY_CLAIM, true));

		assertThat(checker.isRevoked("hash-1", Map.of(LocalJwtTokenProvider.OAUTH2_TOKEN_CLAIM, Boolean.TRUE)))
				.isTrue();
		assertThat(heimdall.last().json()).containsEntry("tokenId", "hash-1");
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void aTokenTheServicesMintForEachOtherIsNeverAskedAbout() {
		// no session, not an API key, not a provider token: nothing revokes it, on
		// heimdall either
		Map<String, Object> serviceToken = Map.of("sub", "gebo-system", LocalJwtTokenProvider.AUTH_TYPE_CLAIM,
				"LOCAL_JWT");

		assertThat(checker.isRevoked("jti-9", serviceToken)).isFalse();
		assertThat(checker.isRevoked(null, sessionClaims("session-1"))).isFalse();
		assertThat(heimdall.requests).isEmpty();
	}

	@Test
	void whenHeimdallDoesNotAnswerTheTokenIsRefusedAndNothingIsKept() {
		heimdall.fails(HttpStatus.SERVICE_UNAVAILABLE);

		assertThat(checker.isRevoked("jti-1", sessionClaims("session-1"))).isTrue();

		heimdall.answers("false");
		assertThat(checker.isRevoked("jti-1", sessionClaims("session-1"))).isFalse();
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void anEmptyAnswerIsNotTakenForNotRevoked() {
		heimdall.answers(null);

		assertThat(checker.isRevoked("jti-1", sessionClaims("session-1"))).isTrue();
	}
}
