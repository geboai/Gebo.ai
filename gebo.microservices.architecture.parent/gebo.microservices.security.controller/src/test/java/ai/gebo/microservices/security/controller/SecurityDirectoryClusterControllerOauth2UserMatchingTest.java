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
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UserInfosImpl;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * The directory heimdall serves to the cluster answers the lookups of the OAuth2
 * user matching: it reads the JSON the remote directory sends, hands its own
 * directory the whole identity of a sign-in, and sends a user back with its e-mail,
 * login configuration and permanent id. Only to a cluster participant.
 */
class SecurityDirectoryClusterControllerOauth2UserMatchingTest {

	private static final String BASE = "/api/cluster/SecurityController/";
	private static final String SUBJECT = "f3a1c0de-0000-4000-8000-1234567890ab";

	private IGSecurityDirectory directory;
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		directory = mock(IGSecurityDirectory.class);
		mvc = MockMvcBuilders.standaloneSetup(
				new SecurityDirectoryClusterController(directory, ClusterOfTwoServices.participants())).build();
	}

	/** A user as the local directory answers it. */
	private static UserInfosImpl user(String username) {
		UserInfosImpl user = new UserInfosImpl();
		user.setUsername(username);
		user.setRoles(List.of("USER"));
		user.setDisabled(false);
		user.setEmail("mario.rossi+gebo@example.org");
		user.setOauth2RegistrationId("keycloak-main");
		user.setOauth2Subject(SUBJECT);
		return user;
	}

	@Test
	void theOnboardingHandsTheDirectoryTheWholeIdentity() throws Exception {
		when(directory.createUserIfNotExists(any())).thenReturn(user("mario.rossi"));

		mvc.perform(post(BASE + "createUserIfNotExists").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"mario.rossi\",\"authProvider\":\"keycloak\","
						+ "\"oauth2RegistrationId\":\"keycloak-main\",\"oauth2Subject\":\"" + SUBJECT
						+ "\",\"email\":\"mario.rossi+gebo@example.org\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.username").value("mario.rossi"))
				.andExpect(jsonPath("$.email").value("mario.rossi+gebo@example.org"))
				.andExpect(jsonPath("$.oauth2RegistrationId").value("keycloak-main"))
				.andExpect(jsonPath("$.oauth2Subject").value(SUBJECT));

		verify(directory).createUserIfNotExists(new Oauth2UserIdentity("mario.rossi", AuthProvider.keycloak,
				"keycloak-main", SUBJECT, "mario.rossi+gebo@example.org"));
	}

	@Test
	void aRequestOfTheOldShapeStillNamesItsUserAndItsProvider() throws Exception {
		// A service not updated yet sends the username and the provider alone: the
		// identity it asks for carries no login configuration, and it is the user store
		// that refuses it for an OAuth2 provider.
		when(directory.createUserIfNotExists(any())).thenReturn(user("mario.rossi"));

		mvc.perform(post(BASE + "createUserIfNotExists").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"mario.rossi\",\"authProvider\":\"keycloak\"}")).andExpect(status().isOk());

		verify(directory).createUserIfNotExists(
				new Oauth2UserIdentity("mario.rossi", AuthProvider.keycloak, null, null, null));
	}

	@Test
	void theUserOfAPermanentIdTravelsWithItsOauth2Fields() throws Exception {
		when(directory.findUserByOauth2Subject("keycloak-main", SUBJECT)).thenReturn(user("mario.rossi"));

		mvc.perform(post(BASE + "findUserByOauth2Subject").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"oauth2RegistrationId\":\"keycloak-main\",\"oauth2Subject\":\"" + SUBJECT + "\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.username").value("mario.rossi"))
				.andExpect(jsonPath("$.roles[0]").value("USER")).andExpect(jsonPath("$.disabled").value(false))
				.andExpect(jsonPath("$.email").value("mario.rossi+gebo@example.org"))
				.andExpect(jsonPath("$.oauth2RegistrationId").value("keycloak-main"))
				.andExpect(jsonPath("$.oauth2Subject").value(SUBJECT));
	}

	@Test
	void aUserTheDirectoryAnswersInAnotherShapeKeepsItsOauth2Fields() throws Exception {
		// Not a UserInfosImpl: the controller copies it field by field.
		User stored = new User();
		stored.setUsername("mario.rossi");
		stored.setEmail("mario.rossi+gebo@example.org");
		stored.setOauth2RegistrationId("keycloak-main");
		stored.setOauth2Subject(SUBJECT);
		when(directory.findUserByOauth2Subject("keycloak-main", SUBJECT)).thenReturn(UserInfos.of(stored));

		mvc.perform(post(BASE + "findUserByOauth2Subject").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"oauth2RegistrationId\":\"keycloak-main\",\"oauth2Subject\":\"" + SUBJECT + "\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.username").value("mario.rossi"))
				.andExpect(jsonPath("$.email").value("mario.rossi+gebo@example.org"))
				.andExpect(jsonPath("$.oauth2RegistrationId").value("keycloak-main"))
				.andExpect(jsonPath("$.oauth2Subject").value(SUBJECT));
	}

	@Test
	void nobodyCarryingThePermanentIdIsAnEmptyAnswer() throws Exception {
		mvc.perform(post(BASE + "findUserByOauth2Subject").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"oauth2RegistrationId\":\"keycloak-main\",\"oauth2Subject\":\"" + SUBJECT + "\"}"))
				.andExpect(status().isOk()).andExpect(content().string(""));
	}

	@Test
	void theUsersOfAnEmailTravelAsAList() throws Exception {
		when(directory.findUsersByEmail("mario.rossi+gebo@example.org", "keycloak-main"))
				.thenReturn(List.of(user("mario.rossi"), user("m.rossi")));

		mvc.perform(post(BASE + "findUsersByEmail").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"mario.rossi+gebo@example.org\",\"oauth2RegistrationId\":\"keycloak-main\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].username").value("mario.rossi"))
				.andExpect(jsonPath("$[1].username").value("m.rossi"))
				.andExpect(jsonPath("$[1].email").value("mario.rossi+gebo@example.org"));
	}

	@Test
	void theUsersOfAnEmailAreLookedForAmongAllWhenNoConfigurationIsNamed() throws Exception {
		when(directory.findUsersByEmail("nobody@example.org", null)).thenReturn(List.of());

		mvc.perform(post(BASE + "findUsersByEmail").with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"nobody@example.org\",\"oauth2RegistrationId\":null}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));

		verify(directory).findUsersByEmail("nobody@example.org", null);
	}

	@Test
	void theUsersOfAConfigurationAreCounted() throws Exception {
		when(directory.countUsersOfOauth2Configuration("keycloak-main", AuthProvider.keycloak)).thenReturn(3L);
		when(directory.countUsersOfOauth2Configuration("keycloak-main", null)).thenReturn(1L);

		mvc.perform(post(BASE + "countUsersOfOauth2Configuration").with(from(BRAIN_IP))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"oauth2RegistrationId\":\"keycloak-main\",\"provider\":\"keycloak\"}"))
				.andExpect(status().isOk()).andExpect(content().string("3"));
		mvc.perform(post(BASE + "countUsersOfOauth2Configuration").with(from(BRAIN_IP))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"oauth2RegistrationId\":\"keycloak-main\",\"provider\":null}"))
				.andExpect(status().isOk()).andExpect(content().string("1"));
	}

	@Test
	void whatTheGatewayForwardsIsRefusedBeforeTheDirectoryIsAsked() throws Exception {
		Map<String, String> requests = Map.of("createUserIfNotExists",
				"{\"username\":\"mario.rossi\",\"authProvider\":\"keycloak\"}", "findUserByOauth2Subject",
				"{\"oauth2RegistrationId\":\"keycloak-main\",\"oauth2Subject\":\"" + SUBJECT + "\"}",
				"findUsersByEmail", "{\"email\":\"mario.rossi@example.org\"}", "countUsersOfOauth2Configuration",
				"{\"oauth2RegistrationId\":\"keycloak-main\"}");
		for (Map.Entry<String, String> request : requests.entrySet()) {
			mvc.perform(post(BASE + request.getKey()).with(from(GATEWAY_IP)).contentType(MediaType.APPLICATION_JSON)
					.content(request.getValue())).andExpect(status().isForbidden());
		}

		verifyNoInteractions(directory);
	}
}
