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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityAuditLoggerService;

/**
 * The lookups this service makes of heimdall are kept for the TTL under the token the
 * caller presented, never under the token this service sends to heimdall: that one is
 * minted anew for every call while a request is being authenticated, so an entry kept
 * under it was never found again and every request cost a call to heimdall.
 */
class RestSecurityDirectoryPresentedTokenCacheTest {

	private static final String MARIO = "{\"username\":\"mario.rossi\",\"name\":\"Mario\",\"sourname\":\"Rossi\","
			+ "\"roles\":[\"USER\"],\"disabled\":false}";
	private static final String ANNA = "{\"username\":\"anna.bianchi\",\"name\":\"Anna\",\"sourname\":\"Bianchi\","
			+ "\"roles\":[\"ADMIN\"],\"disabled\":false}";

	private HeimdallStub heimdall;
	/** How many system-identity tokens the propagator minted: one per call, as in a service. */
	private AtomicInteger minted;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		minted = new AtomicInteger();
	}

	@AfterEach
	void tearDown() {
		RequestContextHolder.resetRequestAttributes();
		SecurityContextHolder.clearContext();
	}

	private RestSecurityDirectory directoryWithTtl(Duration ttl) {
		// The token the service sends to heimdall while a request is being
		// authenticated: the system identity's, a new one for every call.
		return new RestSecurityDirectory(heimdall.webClient(), HeimdallStub.urlResolver(),
				() -> "minted-system-token-" + minted.incrementAndGet(), HeimdallStub.MICROSERVICE_ID,
				HeimdallStub.BASE_PATH, new GeboTtlCache(ttl, 100), mock(IGSecurityAuditLoggerService.class));
	}

	/**
	 * Runs {@code lookup} in a request of its own that presents {@code token}, while it
	 * is being authenticated: the token is in the request's header and nothing is bound
	 * to the thread yet.
	 */
	private static <T> T inRequestPresenting(String token, Supplier<T> lookup) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/anything");
		if (token != null) {
			request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
		}
		ServletRequestAttributes attributes = new ServletRequestAttributes(request);
		RequestContextHolder.setRequestAttributes(attributes);
		try {
			return lookup.get();
		} finally {
			attributes.requestCompleted();
			RequestContextHolder.resetRequestAttributes();
		}
	}

	/** Runs {@code lookup} on a thread that carries {@code authentication} and no request. */
	private static <T> T asAuthenticated(Authentication authentication, Supplier<T> lookup) {
		SecurityContextHolder.getContext().setAuthentication(authentication);
		try {
			return lookup.get();
		} finally {
			SecurityContextHolder.clearContext();
		}
	}

	/** What the LOCAL_JWT authentication builds: the presented token as the credentials. */
	private static Authentication localJwtAuthentication(String username, String token) {
		return new UsernamePasswordAuthenticationToken(username, token,
				List.of(new SimpleGrantedAuthority("ROLE_USER")));
	}

	@Test
	void theSameTokenWithinTheTtlAsksHeimdallOnce() {
		RestSecurityDirectory directory = directoryWithTtl(Duration.ofMinutes(10));
		heimdall.answers(MARIO);

		UserInfos first = inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));
		UserInfos second = inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));

		assertThat(heimdall.requests).hasSize(1);
		assertThat(first.getUsername()).isEqualTo("mario.rossi");
		assertThat(second.getUsername()).isEqualTo("mario.rossi");
		// What goes to heimdall is still the service's own token, never the caller's.
		assertThat(heimdall.last().headers().getFirst(HttpHeaders.AUTHORIZATION))
				.isEqualTo("Bearer minted-system-token-1");

		heimdall.answers("[]");
		inRequestPresenting("mario-token", () -> directory.findGroupsOfUser("mario.rossi"));
		inRequestPresenting("mario-token", () -> directory.findGroupsOfUser("mario.rossi"));
		inRequestPresenting("mario-token", () -> directory.findAllGroups());
		inRequestPresenting("mario-token", () -> directory.findAllGroups());
		assertThat(heimdall.requests).hasSize(3);
	}

	@Test
	void theRequestBeingAuthenticatedAndItsAuthenticationShareTheEntry() {
		RestSecurityDirectory directory = directoryWithTtl(Duration.ofMinutes(10));
		heimdall.answers(MARIO);

		inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));
		// Later, on a thread the caller's identity was carried to (no request bound):
		// the LOCAL_JWT authentication keeps the presented token as its credentials.
		UserInfos carried = asAuthenticated(localJwtAuthentication("mario.rossi", "mario-token"),
				() -> directory.findUserByUsername("mario.rossi"));
		assertThat(carried.getUsername()).isEqualTo("mario.rossi");
		assertThat(heimdall.requests).hasSize(1);

		// A provider's token: the validated token is the one its authentication holds.
		Jwt jwt = Jwt.withTokenValue("provider-token").header("alg", "RS256").subject("mario.rossi").build();
		inRequestPresenting("provider-token", () -> directory.findUserByUsername("mario.rossi"));
		asAuthenticated(new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_USER"))),
				() -> directory.findUserByUsername("mario.rossi"));
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void anotherTokenAsksHeimdallAgain() {
		RestSecurityDirectory directory = directoryWithTtl(Duration.ofMinutes(10));
		heimdall.answers(MARIO);

		inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));
		// The same user with a renewed token.
		inRequestPresenting("mario-renewed-token", () -> directory.findUserByUsername("mario.rossi"));

		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void pastTheTtlHeimdallIsAskedAgain() throws InterruptedException {
		Duration ttl = Duration.ofMillis(100);
		RestSecurityDirectory directory = directoryWithTtl(ttl);
		heimdall.answers(MARIO);

		inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));
		Thread.sleep(ttl.toMillis() * 2);
		// Disabled on heimdall in the meantime: seen once the entry expired.
		heimdall.answers(MARIO.replace("\"disabled\":false", "\"disabled\":true"));
		UserInfos again = inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));

		assertThat(heimdall.requests).hasSize(2);
		assertThat(again.getDisabled()).isTrue();
	}

	@Test
	void withoutAPresentedTokenNothingIsKept() {
		RestSecurityDirectory directory = directoryWithTtl(Duration.ofMinutes(10));
		heimdall.answers(MARIO);

		// A job or a consumer: no request, no authentication.
		directory.findUserByUsername("mario.rossi");
		directory.findUserByUsername("mario.rossi");
		assertThat(heimdall.requests).hasSize(2);

		// A request that presents no token.
		inRequestPresenting(null, () -> directory.findUserByUsername("mario.rossi"));
		inRequestPresenting(null, () -> directory.findUserByUsername("mario.rossi"));
		assertThat(heimdall.requests).hasSize(4);

		// An identity made up without a token, off a request.
		Authentication madeUp = new UsernamePasswordAuthenticationToken("mario.rossi", null,
				List.of(new SimpleGrantedAuthority("ROLE_USER")));
		asAuthenticated(madeUp, () -> directory.findUserByUsername("mario.rossi"));
		asAuthenticated(madeUp, () -> directory.findUserByUsername("mario.rossi"));
		assertThat(heimdall.requests).hasSize(6);

		// What a caller's token kept is not handed to a lookup without one.
		inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));
		assertThat(heimdall.requests).hasSize(7);
		directory.findUserByUsername("mario.rossi");
		assertThat(heimdall.requests).hasSize(8);
	}

	@Test
	void oneUsersLookupNeverAnswersAnothers() {
		RestSecurityDirectory directory = directoryWithTtl(Duration.ofMinutes(10));
		heimdall.answers(MARIO);
		inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"));
		heimdall.answers(ANNA);
		inRequestPresenting("anna-token", () -> directory.findUserByUsername("anna.bianchi"));
		assertThat(heimdall.requests).hasSize(2);

		// From here on only what was kept can answer: heimdall fails.
		heimdall.fails(HttpStatus.INTERNAL_SERVER_ERROR);
		assertThat(inRequestPresenting("mario-token", () -> directory.findUserByUsername("mario.rossi"))
				.getUsername()).isEqualTo("mario.rossi");
		assertThat(inRequestPresenting("anna-token", () -> directory.findUserByUsername("anna.bianchi"))
				.getUsername()).isEqualTo("anna.bianchi");

		// Another user's token, or another user asked for with one's own token: never the
		// entry kept for someone else.
		assertThatThrownBy(
				() -> inRequestPresenting("anna-token", () -> directory.findUserByUsername("mario.rossi")))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("findUserByUsername");
		assertThatThrownBy(
				() -> inRequestPresenting("mario-token", () -> directory.findUserByUsername("anna.bianchi")))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("findUserByUsername");
		assertThatThrownBy(
				() -> inRequestPresenting("mario-token", () -> directory.findGroupsOfUser("mario.rossi")))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("findGroupsOfUser");
		assertThat(heimdall.requests).hasSize(5);
	}
}
