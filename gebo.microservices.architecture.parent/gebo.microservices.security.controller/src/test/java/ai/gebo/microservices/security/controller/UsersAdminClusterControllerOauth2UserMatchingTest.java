/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.controller;

import static ai.gebo.microservices.security.controller.ClusterOfTwoServices.BRAIN_IP;
import static ai.gebo.microservices.security.controller.ClusterOfTwoServices.GATEWAY_IP;
import static ai.gebo.microservices.security.controller.ClusterOfTwoServices.from;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * The users admin service heimdall serves to the cluster answers what the sign-in
 * rule asks from another service: the user of a permanent id, the creation of the
 * user of a whole identity, the recording of what a sign-in learned. Only to a
 * cluster participant.
 */
class UsersAdminClusterControllerOauth2UserMatchingTest {

	private static final String BASE = "/api/cluster/SecurityController/UsersAdmin/";
	private static final String SUBJECT = "f3a1c0de-0000-4000-8000-1234567890ab";
	private static final String IDENTITY_JSON = "{\"username\":\"mario.rossi\",\"authProvider\":\"keycloak\","
			+ "\"oauth2RegistrationId\":\"keycloak-main\",\"oauth2Subject\":\"" + SUBJECT
			+ "\",\"email\":\"mario.rossi+gebo@example.org\"}";
	private static final Oauth2UserIdentity IDENTITY = new Oauth2UserIdentity("mario.rossi", AuthProvider.keycloak,
			"keycloak-main", SUBJECT, "mario.rossi+gebo@example.org");
	private static final String SUBJECT_LOOKUP_JSON = "{\"oauth2RegistrationId\":\"keycloak-main\","
			+ "\"oauth2Subject\":\"" + SUBJECT + "\"}";

	private IGUsersAdminService users;
	private IGSecurityAuditLoggerService audit;
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		users = mock(IGUsersAdminService.class);
		audit = mock(IGSecurityAuditLoggerService.class);
		when(audit.newSecurityEvent())
				.thenAnswer(x -> new SecurityEvent(null, null, null, null, null, null, null, null, null));
		mvc = MockMvcBuilders.standaloneSetup(
				new UsersAdminClusterController(users, ClusterOfTwoServices.participants(), audit)).build();
	}

	/** A user as the local service answers it. */
	private static EditableUser user(String username) {
		EditableUser user = new EditableUser();
		user.setUsername(username);
		user.setRoles(List.of("USER"));
		user.setDisabled(false);
		user.setAuthProvider(AuthProvider.keycloak);
		user.setEmail("mario.rossi+gebo@example.org");
		user.setOauth2RegistrationId("keycloak-main");
		user.setOauth2Subject(SUBJECT);
		return user;
	}

	@Test
	void theOnboardingHandsTheServiceTheWholeIdentityAndIsAudited() throws Exception {
		mvc.perform(post(BASE + "createUserIfNotExists").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(IDENTITY_JSON)).andExpect(status().isOk());

		verify(users).createUserIfNotExists(IDENTITY);
		ArgumentCaptor<SecurityEvent> event = ArgumentCaptor.forClass(SecurityEvent.class);
		verify(audit).log(event.capture());
		assertThat(event.getValue().getAction()).isEqualTo(SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION);
		assertThat(event.getValue().getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(event.getValue().getResourceId()).isEqualTo("mario.rossi");
	}

	@Test
	void anOnboardingTheUserStoreRefusesIsAuditedAsFailed() {
		// What the user store does with the user of an OAuth2 provider that comes
		// without a login configuration.
		doThrow(new IllegalStateException("no login configuration")).when(users).createUserIfNotExists(any());

		assertThatThrownBy(() -> mvc.perform(post(BASE + "createUserIfNotExists").with(from(BRAIN_IP))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"mario.rossi\",\"authProvider\":\"keycloak\"}")))
				.hasRootCauseInstanceOf(IllegalStateException.class);

		verify(users).createUserIfNotExists(
				new Oauth2UserIdentity("mario.rossi", AuthProvider.keycloak, null, null, null));
		ArgumentCaptor<SecurityEvent> event = ArgumentCaptor.forClass(SecurityEvent.class);
		verify(audit).log(event.capture());
		assertThat(event.getValue().getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
	}

	@Test
	void whatASignInLearnedIsRecordedByTheServiceAndAnswersTheStoredUser() throws Exception {
		when(users.recordOauth2Identity(IDENTITY)).thenReturn(user("mario.rossi"));

		mvc.perform(post(BASE + "recordOauth2Identity").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(IDENTITY_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("mario.rossi"))
				.andExpect(jsonPath("$.authProvider").value("keycloak"))
				.andExpect(jsonPath("$.email").value("mario.rossi+gebo@example.org"))
				.andExpect(jsonPath("$.oauth2RegistrationId").value("keycloak-main"))
				.andExpect(jsonPath("$.oauth2Subject").value(SUBJECT));

		// The service audits what it writes or refuses, and nothing when there was
		// nothing to write: no event of the controller's on top.
		verify(audit, never()).log(any());
	}

	@Test
	void theUserOfAPermanentIdTravelsAsTheSignInRuleReadsIt() throws Exception {
		when(users.findUserByOauth2Subject("keycloak-main", SUBJECT)).thenReturn(user("mario.rossi"));

		mvc.perform(post(BASE + "findUserByOauth2Subject").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(SUBJECT_LOOKUP_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("mario.rossi"))
				.andExpect(jsonPath("$.authProvider").value("keycloak"))
				.andExpect(jsonPath("$.disabled").value(false))
				.andExpect(jsonPath("$.email").value("mario.rossi+gebo@example.org"))
				.andExpect(jsonPath("$.oauth2RegistrationId").value("keycloak-main"))
				.andExpect(jsonPath("$.oauth2Subject").value(SUBJECT));
		verify(audit, never()).log(any());
	}

	@Test
	void nobodyCarryingThePermanentIdIsAnEmptyAnswer() throws Exception {
		mvc.perform(post(BASE + "findUserByOauth2Subject").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(SUBJECT_LOOKUP_JSON)).andExpect(status().isOk()).andExpect(content().string(""));
	}

	@Test
	void severalUsersCarryingThePermanentIdAreAnErrorAndNotOneOfThem() {
		when(users.findUserByOauth2Subject("keycloak-main", SUBJECT))
				.thenThrow(new IllegalStateException("2 users carry the permanent id"));

		assertThatThrownBy(() -> mvc.perform(post(BASE + "findUserByOauth2Subject").with(from(BRAIN_IP))
				.contentType(MediaType.APPLICATION_JSON).content(SUBJECT_LOOKUP_JSON)))
				.hasRootCauseInstanceOf(IllegalStateException.class);
	}

	@Test
	void theUsersOfAnEmailTravelAsAList() throws Exception {
		when(users.findUsersByEmail("mario.rossi+gebo@example.org", null))
				.thenReturn(List.of(user("mario.rossi"), user("m.rossi")));

		mvc.perform(post(BASE + "findUsersByEmail").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"mario.rossi+gebo@example.org\",\"oauth2RegistrationId\":null}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].username").value("mario.rossi"))
				.andExpect(jsonPath("$[1].username").value("m.rossi"))
				.andExpect(jsonPath("$[1].oauth2RegistrationId").value("keycloak-main"));
	}

	@Test
	void theUsersOfAConfigurationAreCounted() throws Exception {
		when(users.countUsersOfOauth2Configuration("keycloak-main", AuthProvider.keycloak)).thenReturn(3L);

		mvc.perform(post(BASE + "countUsersOfOauth2Configuration").with(from(BRAIN_IP))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"oauth2RegistrationId\":\"keycloak-main\",\"provider\":\"keycloak\"}"))
				.andExpect(status().isOk()).andExpect(content().string("3"));
	}

	@Test
	void whatTheGatewayForwardsIsRefusedBeforeTheServiceIsAsked() throws Exception {
		Map<String, String> requests = Map.of("createUserIfNotExists", IDENTITY_JSON, "recordOauth2Identity",
				IDENTITY_JSON, "findUserByOauth2Subject", SUBJECT_LOOKUP_JSON, "findUsersByEmail",
				"{\"email\":\"mario.rossi@example.org\"}", "countUsersOfOauth2Configuration",
				"{\"oauth2RegistrationId\":\"keycloak-main\"}");
		for (Map.Entry<String, String> request : requests.entrySet()) {
			mvc.perform(post(BASE + request.getKey()).with(from(GATEWAY_IP)).contentType(MediaType.APPLICATION_JSON)
					.content(request.getValue())).andExpect(status().isForbidden());
		}

		verifyNoInteractions(users);
		verify(audit, never()).log(any());
	}
}
