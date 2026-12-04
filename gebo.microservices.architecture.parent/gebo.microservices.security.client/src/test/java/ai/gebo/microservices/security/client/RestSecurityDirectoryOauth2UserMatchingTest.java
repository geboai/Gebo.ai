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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * The directory of a service that does not own the user store asks heimdall for the
 * users of the OAuth2 user matching: the whole identity of a sign-in travels, the
 * user comes back with its e-mail, login configuration and permanent id, and none of
 * the new lookups is answered from a cache.
 */
class RestSecurityDirectoryOauth2UserMatchingTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH + "/";
	private static final String SUBJECT = "f3a1c0de-0000-4000-8000-1234567890ab";
	private static final String USER = "{\"username\":\"mario.rossi\",\"name\":\"Mario\",\"sourname\":\"Rossi\","
			+ "\"roles\":[\"USER\"],\"disabled\":false,\"email\":\"mario.rossi+gebo@example.org\","
			+ "\"oauth2RegistrationId\":\"keycloak-main\",\"oauth2Subject\":\"" + SUBJECT + "\"}";

	private HeimdallStub heimdall;
	private IGSecurityAuditLoggerService audit;
	private RestSecurityDirectory directory;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		audit = mock(IGSecurityAuditLoggerService.class);
		when(audit.newSecurityEvent())
				.thenAnswer(x -> new SecurityEvent(null, null, null, null, null, null, null, null, null));
		// One credential for every call and a long TTL: whatever this directory caches
		// is found again by the second call of a test.
		directory = new RestSecurityDirectory(heimdall.webClient(), HeimdallStub.urlResolver(), () -> "caller-token",
				HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, new GeboTtlCache(Duration.ofMinutes(10), 100),
				audit);
	}

	@Test
	void theOnboardingSendsTheWholeIdentityOfTheSignIn() {
		heimdall.answers(USER);

		UserInfos created = directory.createUserIfNotExists(new Oauth2UserIdentity("Mario.Rossi",
				AuthProvider.keycloak, "keycloak-main", SUBJECT, "Mario.Rossi+Gebo@Example.org"));

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL + "createUserIfNotExists");
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer caller-token");
		assertThat(sent.json()).containsOnlyKeys("username", "authProvider", "oauth2RegistrationId", "oauth2Subject",
				"email").containsEntry("username", "mario.rossi").containsEntry("authProvider", "keycloak")
				.containsEntry("oauth2RegistrationId", "keycloak-main").containsEntry("oauth2Subject", SUBJECT)
				.containsEntry("email", "mario.rossi+gebo@example.org");
		assertThat(created.getUsername()).isEqualTo("mario.rossi");
		assertThat(created.getEmail()).isEqualTo("mario.rossi+gebo@example.org");
		assertThat(created.getOauth2RegistrationId()).isEqualTo("keycloak-main");
		assertThat(created.getOauth2Subject()).isEqualTo(SUBJECT);
	}

	@Test
	void theOnboardingIsAuditedWithItsLoginConfigurationAndWithoutThePermanentId() {
		heimdall.answers(USER);

		directory.createUserIfNotExists(
				new Oauth2UserIdentity("mario.rossi", AuthProvider.keycloak, "keycloak-main", SUBJECT, null));

		ArgumentCaptor<SecurityEvent> event = ArgumentCaptor.forClass(SecurityEvent.class);
		verify(audit).log(event.capture());
		assertThat(event.getValue().getAction()).isEqualTo(SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION);
		assertThat(event.getValue().getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(event.getValue().getResourceId()).isEqualTo("mario.rossi");
		assertThat(event.getValue().getDetails()).containsEntry("oauth2RegistrationId", "keycloak-main");
		assertThat(event.getValue().getDetails().toString()).doesNotContain(SUBJECT);
	}

	@Test
	void theUserOfAPermanentIdIsAskedInABodyAndComesBackWithItsOauth2Fields() {
		heimdall.answers(USER);

		UserInfos found = directory.findUserByOauth2Subject("keycloak-main", SUBJECT);

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		// Not in the url: the permanent id is not for the access logs.
		assertThat(sent.url()).hasToString(URL + "findUserByOauth2Subject");
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer caller-token");
		assertThat(sent.json()).containsOnlyKeys("oauth2RegistrationId", "oauth2Subject")
				.containsEntry("oauth2RegistrationId", "keycloak-main").containsEntry("oauth2Subject", SUBJECT);
		assertThat(found.getUsername()).isEqualTo("mario.rossi");
		assertThat(found.getRoles()).containsExactly("USER");
		assertThat(found.getDisabled()).isFalse();
		assertThat(found.getEmail()).isEqualTo("mario.rossi+gebo@example.org");
		assertThat(found.getOauth2RegistrationId()).isEqualTo("keycloak-main");
		assertThat(found.getOauth2Subject()).isEqualTo(SUBJECT);
		verify(audit, never()).log(any());
	}

	@Test
	void nobodyCarryingThePermanentIdIsNoUser() {
		heimdall.answers(null);

		assertThat(directory.findUserByOauth2Subject("keycloak-main", SUBJECT)).isNull();
	}

	@Test
	void severalUsersCarryingThePermanentIdAreAnErrorAndNotOneOfThem() {
		// What heimdall answers when its directory throws the IllegalStateException.
		heimdall.fails(HttpStatus.INTERNAL_SERVER_ERROR);

		assertThatThrownBy(() -> directory.findUserByOauth2Subject("keycloak-main", SUBJECT))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("findUserByOauth2Subject");
	}

	@Test
	void theUsersOfAnEmailAreAskedInABody() {
		heimdall.answers("[" + USER + "," + USER.replace("mario.rossi\"", "m.rossi\"") + "]");

		List<UserInfos> found = directory.findUsersByEmail("mario.rossi+gebo@example.org", "keycloak-main");

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL + "findUsersByEmail");
		// The '+' as it was given: in a query string it would have been read as a space.
		assertThat(sent.json()).containsOnlyKeys("email", "oauth2RegistrationId")
				.containsEntry("email", "mario.rossi+gebo@example.org")
				.containsEntry("oauth2RegistrationId", "keycloak-main");
		assertThat(found).extracting(UserInfos::getUsername).containsExactly("mario.rossi", "m.rossi");
		assertThat(found).extracting(UserInfos::getEmail).containsOnly("mario.rossi+gebo@example.org");
	}

	@Test
	void anEmailOfNobodyIsAnEmptyList() {
		heimdall.answers("[]");
		assertThat(directory.findUsersByEmail("nobody@example.org", null)).isEmpty();
		assertThat(heimdall.last().json()).containsEntry("email", "nobody@example.org")
				.containsEntry("oauth2RegistrationId", null);

		heimdall.answers(null);
		assertThat(directory.findUsersByEmail("nobody@example.org", null)).isEmpty();
	}

	@Test
	void theUsersOfAConfigurationAreCountedByHeimdall() {
		heimdall.answers("3");

		long users = directory.countUsersOfOauth2Configuration("keycloak-main", AuthProvider.keycloak);

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL + "countUsersOfOauth2Configuration");
		assertThat(sent.json()).containsOnlyKeys("oauth2RegistrationId", "provider")
				.containsEntry("oauth2RegistrationId", "keycloak-main").containsEntry("provider", "keycloak");
		assertThat(users).isEqualTo(3);
	}

	@Test
	void aCountThatIsNotAnsweredIsAnErrorAndNotZeroUsers() {
		// On zero the guards let a configuration be deleted.
		heimdall.answers(null);
		assertThatThrownBy(() -> directory.countUsersOfOauth2Configuration("keycloak-main", null))
				.isInstanceOf(IllegalStateException.class);

		heimdall.fails(HttpStatus.SERVICE_UNAVAILABLE);
		assertThatThrownBy(() -> directory.countUsersOfOauth2Configuration("keycloak-main", null))
				.isInstanceOf(IllegalStateException.class);
	}

	@Test
	void theOauth2LookupsAreNeverAnsweredFromACacheWhileTheUserOfAUsernameIs() {
		// Both layers on: the call chain's memo and the cache across calls.
		RestSecurityDirectory.runCached(() -> {
			heimdall.answers(USER);
			directory.findUserByUsername("mario.rossi");
			directory.findUserByUsername("mario.rossi");
			assertThat(heimdall.requests).hasSize(1);

			directory.findUserByOauth2Subject("keycloak-main", SUBJECT);
			directory.findUserByOauth2Subject("keycloak-main", SUBJECT);
			assertThat(heimdall.requests).hasSize(3);

			heimdall.answers("[]");
			directory.findUsersByEmail("mario.rossi+gebo@example.org", null);
			directory.findUsersByEmail("mario.rossi+gebo@example.org", null);
			assertThat(heimdall.requests).hasSize(5);

			// A configuration that got its first user between two questions.
			heimdall.answers("0");
			assertThat(directory.countUsersOfOauth2Configuration("keycloak-main", null)).isZero();
			heimdall.answers("1");
			assertThat(directory.countUsersOfOauth2Configuration("keycloak-main", null)).isEqualTo(1);
		});
	}
}
