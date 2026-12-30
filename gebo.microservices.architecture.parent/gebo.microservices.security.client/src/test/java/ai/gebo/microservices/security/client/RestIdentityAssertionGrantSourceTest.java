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
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import ai.gebo.security.services.IGIdentityAssertionGrantSource.Grant;
import ai.gebo.security.services.IGIdentityAssertionGrantSource.GrantRequest;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;

/**
 * A service that holds no single sign-on session asks heimdall for the identity
 * assertion grant of a person: with the person's own token for the person whose
 * request it is, with a token of the platform for an owner who is not connected.
 */
class RestIdentityAssertionGrantSourceTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH
			+ "/issueIdentityAssertionGrant";
	private static final GrantRequest WANTED = new GrantRequest("janssen", "https://as.example",
			"https://mcp.example/mcp", "handbook");

	private HeimdallStub heimdall;
	private RestIdentityAssertionGrantSource source;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		source = new RestIdentityAssertionGrantSource(heimdall.webClient(), HeimdallStub.urlResolver(),
				() -> "token-of-the-platform", HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH);
	}

	@Test
	void theGrantOfThePersonIsAskedWithThePersonsOwnToken() throws Exception {
		Instant end = Instant.parse("2026-12-30T16:00:00Z");
		heimdall.answers("{\"assertion\":\"the-grant\",\"sessionId\":\"session-of-the-login\","
				+ "\"username\":\"alice@example.com\",\"expiresAt\":" + end.toEpochMilli() + "}");

		Grant grant = source.grantForPresentedToken("the-token-alice-presents", WANTED);

		assertThat(grant).isEqualTo(new Grant("the-grant", "session-of-the-login", "alice@example.com", end));
		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL);
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer the-token-alice-presents");
		// who the person is comes from the token alone: the body names nobody
		assertThat(sent.json()).containsOnlyKeys("loginRegistrationId", "audience", "resource", "scope")
				.containsEntry("loginRegistrationId", "janssen").containsEntry("audience", "https://as.example")
				.containsEntry("resource", "https://mcp.example/mcp").containsEntry("scope", "handbook");
	}

	@Test
	void theGrantOfAnOwnerWhoIsNotConnectedIsAskedWithATokenOfThePlatform() throws Exception {
		heimdall.answers("{\"assertion\":\"the-grant\",\"sessionId\":\"open-session-of-alice\","
				+ "\"username\":\"alice@example.com\",\"expiresAt\":null}");

		Grant grant = source.grantForOwner("alice@example.com",
				new GrantRequest("janssen", "https://as.example", null, " "));

		assertThat(grant).isEqualTo(new Grant("the-grant", "open-session-of-alice", "alice@example.com", null));
		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.url()).hasToString(URL);
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer token-of-the-platform");
		assertThat(sent.json()).containsOnlyKeys("owner", "loginRegistrationId", "audience")
				.containsEntry("owner", "alice@example.com");
	}

	@Test
	void whyThereIsNoGrantComesAsHeimdallAndTheIdentityProviderSaidIt() {
		heimdall.answers("{\"failureStep\":\"GRANT\",\"failureReason\":\"REFUSED\",\"failureCode\":\"access_denied\","
				+ "\"failureDescription\":\"not assigned to this application\","
				+ "\"failureMessage\":\"The identity provider of janssen refused the grant\"}");
		IdentityAssertionGrantException refused = catchThrowableOfType(IdentityAssertionGrantException.class,
				() -> source.grantForPresentedToken("the-token-carol-presents", WANTED));
		assertThat(refused.getStep()).isEqualTo(Step.GRANT);
		assertThat(refused.getReason()).isEqualTo(Reason.REFUSED);
		assertThat(refused.refusedWith("access_denied")).isTrue();
		assertThat(refused.getDescription()).isEqualTo("not assigned to this application");
		assertThat(refused).hasMessage("The identity provider of janssen refused the grant");

		heimdall.answers("{\"failureStep\":\"SESSION\",\"failureReason\":\"NO_OPEN_SESSION\","
				+ "\"failureMessage\":\"User alice@example.com has no open single sign-on session\"}");
		IdentityAssertionGrantException noSession = catchThrowableOfType(IdentityAssertionGrantException.class,
				() -> source.grantForOwner("alice@example.com", WANTED));
		assertThat(noSession.getStep()).isEqualTo(Step.SESSION);
		assertThat(noSession.getReason()).isEqualTo(Reason.NO_OPEN_SESSION);
		assertThat(noSession.getCode()).isNull();
	}

	@Test
	void whenHeimdallRefusesOrDoesNotAnswerThereIsNoGrant() {
		heimdall.fails(HttpStatus.FORBIDDEN);
		IdentityAssertionGrantException refused = catchThrowableOfType(IdentityAssertionGrantException.class,
				() -> source.grantForOwner("alice@example.com", WANTED));
		assertThat(refused.getStep()).isEqualTo(Step.SESSION);
		assertThat(refused.getReason()).isEqualTo(Reason.UNEXPECTED_ANSWER);
		assertThat(refused).hasMessageContaining("403");

		heimdall.answers("{}");
		IdentityAssertionGrantException empty = catchThrowableOfType(IdentityAssertionGrantException.class,
				() -> source.grantForPresentedToken("the-token-alice-presents", WANTED));
		assertThat(empty.getReason()).isEqualTo(Reason.UNEXPECTED_ANSWER);

		RestIdentityAssertionGrantSource nowhere = new RestIdentityAssertionGrantSource(heimdall.webClient(),
				HeimdallStub.urlResolver(), () -> "token-of-the-platform", "no_such_service", HeimdallStub.BASE_PATH);
		IdentityAssertionGrantException unreachable = catchThrowableOfType(IdentityAssertionGrantException.class,
				() -> nowhere.grantForPresentedToken("the-token-alice-presents", WANTED));
		assertThat(unreachable.getStep()).isEqualTo(Step.SESSION);
		assertThat(unreachable.getReason()).isEqualTo(Reason.UNREACHABLE);
	}

	@Test
	void withoutATokenNothingIsAsked() {
		IdentityAssertionGrantException nobody = catchThrowableOfType(IdentityAssertionGrantException.class,
				() -> source.grantForPresentedToken(" ", WANTED));
		assertThat(nobody.getReason()).isEqualTo(Reason.NOT_A_SINGLE_SIGN_ON_SESSION);

		RestIdentityAssertionGrantSource noPlatformToken = new RestIdentityAssertionGrantSource(heimdall.webClient(),
				HeimdallStub.urlResolver(), () -> null, HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH);
		IdentityAssertionGrantException noToken = catchThrowableOfType(IdentityAssertionGrantException.class,
				() -> noPlatformToken.grantForOwner("alice@example.com", WANTED));
		assertThat(noToken.getReason()).isEqualTo(Reason.CONFIGURATION);

		assertThat(heimdall.requests).isEmpty();
	}
}
