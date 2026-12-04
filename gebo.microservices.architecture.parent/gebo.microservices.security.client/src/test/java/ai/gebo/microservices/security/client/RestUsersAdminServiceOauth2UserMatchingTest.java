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

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * The users admin service of a service that does not own the user store asks
 * heimdall what the sign-in rule ({@code Oauth2UserResolver}) needs: the user of a
 * permanent id, the creation of the user of a whole identity, and the recording of
 * what a sign-in learned.
 */
class RestUsersAdminServiceOauth2UserMatchingTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH + "/UsersAdmin/";
	private static final String SUBJECT = "f3a1c0de-0000-4000-8000-1234567890ab";
	private static final String USER = "{\"username\":\"mario.rossi\",\"name\":\"Mario\",\"sourname\":\"Rossi\","
			+ "\"roles\":[\"USER\"],\"disabled\":false,\"authProvider\":\"keycloak\","
			+ "\"email\":\"mario.rossi+gebo@example.org\",\"oauth2RegistrationId\":\"keycloak-main\","
			+ "\"oauth2Subject\":\"" + SUBJECT + "\"}";
	private static final Oauth2UserIdentity IDENTITY = new Oauth2UserIdentity("Mario.Rossi", AuthProvider.keycloak,
			"keycloak-main", SUBJECT, "Mario.Rossi+Gebo@Example.org");

	private HeimdallStub heimdall;
	private IGSecurityAuditLoggerService audit;
	private RestUsersAdminService users;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		audit = mock(IGSecurityAuditLoggerService.class);
		when(audit.newSecurityEvent())
				.thenAnswer(x -> new SecurityEvent(null, null, null, null, null, null, null, null, null));
		users = new RestUsersAdminService(heimdall.webClient(), HeimdallStub.urlResolver(), () -> "caller-token",
				HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, audit);
	}

	private SecurityEvent theOnlyEvent() {
		ArgumentCaptor<SecurityEvent> event = ArgumentCaptor.forClass(SecurityEvent.class);
		verify(audit).log(event.capture());
		return event.getValue();
	}

	private void assertTheWholeIdentityWasSent(String endpoint) {
		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL + endpoint);
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer caller-token");
		assertThat(sent.json()).containsOnlyKeys("username", "authProvider", "oauth2RegistrationId", "oauth2Subject",
				"email").containsEntry("username", "mario.rossi").containsEntry("authProvider", "keycloak")
				.containsEntry("oauth2RegistrationId", "keycloak-main").containsEntry("oauth2Subject", SUBJECT)
				.containsEntry("email", "mario.rossi+gebo@example.org");
	}

	@Test
	void theOnboardingSendsTheWholeIdentityOfTheSignIn() {
		heimdall.answers(null);

		users.createUserIfNotExists(IDENTITY);

		assertTheWholeIdentityWasSent("createUserIfNotExists");
		SecurityEvent event = theOnlyEvent();
		assertThat(event.getAction()).isEqualTo(SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION);
		assertThat(event.getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(event.getResourceId()).isEqualTo("mario.rossi");
		assertThat(event.getDetails()).containsEntry("oauth2RegistrationId", "keycloak-main");
		assertThat(event.getDetails().toString()).doesNotContain(SUBJECT);
	}

	@Test
	void whatASignInLearnedIsSentWholeAndAnswersTheStoredUser() {
		heimdall.answers(USER);

		EditableUser stored = users.recordOauth2Identity(IDENTITY);

		assertTheWholeIdentityWasSent("recordOauth2Identity");
		assertThat(stored.getUsername()).isEqualTo("mario.rossi");
		assertThat(stored.getAuthProvider()).isEqualTo(AuthProvider.keycloak);
		assertThat(stored.getEmail()).isEqualTo("mario.rossi+gebo@example.org");
		assertThat(stored.getOauth2RegistrationId()).isEqualTo("keycloak-main");
		assertThat(stored.getOauth2Subject()).isEqualTo(SUBJECT);
		SecurityEvent event = theOnlyEvent();
		assertThat(event.getAction()).isEqualTo(SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD);
		assertThat(event.getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(event.getResourceId()).isEqualTo("mario.rossi");
		assertThat(event.getDetails()).containsEntry("remote", true).containsEntry("oauth2RegistrationId",
				"keycloak-main");
		assertThat(event.getDetails().toString()).doesNotContain(SUBJECT);
	}

	@Test
	void aRecordingHeimdallRefusesIsAnErrorAndIsAuditedAsFailed() {
		// What heimdall answers when the user carries another permanent id.
		heimdall.fails(HttpStatus.INTERNAL_SERVER_ERROR);

		assertThatThrownBy(() -> users.recordOauth2Identity(IDENTITY)).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("recordOauth2Identity");

		SecurityEvent event = theOnlyEvent();
		assertThat(event.getAction()).isEqualTo(SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD);
		assertThat(event.getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
		assertThat(event.getDetails().toString()).doesNotContain(SUBJECT);
	}

	@Test
	void theUserOfAPermanentIdIsAskedInABodyAndComesBackAsTheSignInRuleReadsIt() {
		heimdall.answers(USER);

		EditableUser found = users.findUserByOauth2Subject("keycloak-main", SUBJECT);

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		// Not in the url: the permanent id is not for the access logs.
		assertThat(sent.url()).hasToString(URL + "findUserByOauth2Subject");
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer caller-token");
		assertThat(sent.json()).containsOnlyKeys("oauth2RegistrationId", "oauth2Subject")
				.containsEntry("oauth2RegistrationId", "keycloak-main").containsEntry("oauth2Subject", SUBJECT);
		assertThat(found.getUsername()).isEqualTo("mario.rossi");
		assertThat(found.getAuthProvider()).isEqualTo(AuthProvider.keycloak);
		assertThat(found.getDisabled()).isFalse();
		assertThat(found.getEmail()).isEqualTo("mario.rossi+gebo@example.org");
		assertThat(found.getOauth2RegistrationId()).isEqualTo("keycloak-main");
		assertThat(found.getOauth2Subject()).isEqualTo(SUBJECT);
		// A read, asked for every request of a provider's token: never audited.
		verify(audit, never()).log(any());
	}

	@Test
	void nobodyCarryingThePermanentIdIsNoUser() {
		heimdall.answers(null);

		assertThat(users.findUserByOauth2Subject("keycloak-main", SUBJECT)).isNull();
	}

	@Test
	void severalUsersCarryingThePermanentIdAreAnErrorAndNotOneOfThem() {
		// What heimdall answers when its service throws the IllegalStateException the
		// sign-in rule refuses the login on.
		heimdall.fails(HttpStatus.INTERNAL_SERVER_ERROR);

		assertThatThrownBy(() -> users.findUserByOauth2Subject("keycloak-main", SUBJECT))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("findUserByOauth2Subject");
	}

	@Test
	void theUserOfAPermanentIdIsAskedOfHeimdallEveryTime() {
		heimdall.answers(USER);
		assertThat(users.findUserByOauth2Subject("keycloak-main", SUBJECT).getDisabled()).isFalse();

		// An administrator clears the permanent id of the user in between.
		heimdall.answers(null);
		assertThat(users.findUserByOauth2Subject("keycloak-main", SUBJECT)).isNull();
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void theUsersOfAnEmailAreAskedInABody() {
		heimdall.answers("[" + USER + "," + USER.replace("mario.rossi\"", "m.rossi\"") + "]");

		List<EditableUser> found = users.findUsersByEmail("mario.rossi+gebo@example.org", "keycloak-main");

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL + "findUsersByEmail");
		assertThat(sent.json()).containsOnlyKeys("email", "oauth2RegistrationId")
				.containsEntry("email", "mario.rossi+gebo@example.org")
				.containsEntry("oauth2RegistrationId", "keycloak-main");
		assertThat(found).extracting(EditableUser::getUsername).containsExactly("mario.rossi", "m.rossi");

		heimdall.answers(null);
		assertThat(users.findUsersByEmail("nobody@example.org", null)).isEmpty();
	}

	@Test
	void theUsersOfAConfigurationAreCountedByHeimdall() {
		heimdall.answers("3");

		long count = users.countUsersOfOauth2Configuration("keycloak-main", AuthProvider.keycloak);

		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.POST);
		assertThat(sent.url()).hasToString(URL + "countUsersOfOauth2Configuration");
		assertThat(sent.json()).containsOnlyKeys("oauth2RegistrationId", "provider")
				.containsEntry("oauth2RegistrationId", "keycloak-main").containsEntry("provider", "keycloak");
		assertThat(count).isEqualTo(3);
	}

	@Test
	void aCountThatIsNotAnsweredIsAnErrorAndNotZeroUsers() {
		// On zero the guards let a configuration be deleted.
		heimdall.answers(null);

		assertThatThrownBy(() -> users.countUsersOfOauth2Configuration("keycloak-main", null))
				.isInstanceOf(IllegalStateException.class);
	}
}
