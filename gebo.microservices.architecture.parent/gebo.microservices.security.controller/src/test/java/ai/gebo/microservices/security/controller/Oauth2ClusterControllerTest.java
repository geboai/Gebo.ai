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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2RuntimeConfigurationRepository;
import ai.gebo.security.services.IGIdentityAssertionGrantSource;
import ai.gebo.security.services.IGIdentityAssertionGrantSource.Grant;
import ai.gebo.security.services.IGIdentityAssertionGrantSource.GrantRequest;
import ai.gebo.security.services.IGeboSystemUserService;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * Heimdall gives the other services the OAuth2 configurations it stores, never a
 * client secret among them, and tells them the session of a provider token: both
 * to the services of the cluster only. It asks the identity provider for the
 * identity assertion grant of a person, from the session it holds: for the person
 * whose token the service presents, and for a named owner when the platform itself
 * asks.
 */
class Oauth2ClusterControllerTest {

	private static final String CONFIGURATIONS = "/api/cluster/SecurityController/findStoredOauth2Configurations";
	private static final String SESSION = "/api/cluster/SecurityController/findSessionOfExternalToken";
	private static final String GRANT = "/api/cluster/SecurityController/issueIdentityAssertionGrant";
	private static final String SYSTEM = "heimdall@bifrost.gebo.ai";
	private static final String PERSON_TOKEN = "the-token-the-person-presents";
	private static final String ASKED = "{\"loginRegistrationId\":\"janssen\",\"audience\":\"https://as.example\","
			+ "\"resource\":\"https://mcp.example/mcp\",\"scope\":\"handbook\"}";
	private static final String ASKED_FOR_ALICE = "{\"owner\":\"alice@example.com\","
			+ "\"loginRegistrationId\":\"janssen\",\"audience\":\"https://as.example\","
			+ "\"resource\":\"https://mcp.example/mcp\",\"scope\":\"handbook\"}";
	private static final GrantRequest WANTED = new GrantRequest("janssen", "https://as.example",
			"https://mcp.example/mcp", "handbook");

	private Oauth2RuntimeConfigurationRepository repository;
	private LocalJwtTokenProvider tokenProvider;
	private IGIdentityAssertionGrantSource grants;
	private IGeboSystemUserService systemUsers;
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		repository = mock(Oauth2RuntimeConfigurationRepository.class);
		tokenProvider = mock(LocalJwtTokenProvider.class);
		grants = mock(IGIdentityAssertionGrantSource.class);
		systemUsers = mock(IGeboSystemUserService.class);
		when(systemUsers.isSystemUser(SYSTEM)).thenReturn(true);
		mvc = MockMvcBuilders.standaloneSetup(new Oauth2ClusterController(repository, tokenProvider,
				ClusterOfTwoServices.participants(), grants, systemUsers)).build();
	}

	@AfterEach
	void nobodyIsLeftAuthenticated() {
		SecurityContextHolder.clearContext();
	}

	/** The request carries the token a single sign-on login handed to this person. */
	private static void presentedBy(String username) {
		Jwt jwt = Jwt.withTokenValue(PERSON_TOKEN).header("alg", "RS256").subject("subject-at-the-provider")
				.issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of(), username));
	}

	/** The request carries a token of the platform: of its own identity, or of a local login. */
	private static void presentedWithAPlatformTokenBy(String username) {
		Authentication local = new UsernamePasswordAuthenticationToken(username, "a-platform-token", List.of());
		SecurityContextHolder.getContext().setAuthentication(local);
	}

	private static Oauth2RuntimeConfiguration stored() {
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId("keycloak-1");
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		configuration.setClientSecretId("secret-1");
		configuration.setResourceServerAudiences(List.of("gebo-ai"));
		return configuration;
	}

	@Test
	void theStoredConfigurationsAreGivenToAServiceOfTheCluster() throws Exception {
		when(repository.findAll()).thenReturn(List.of(stored()));

		mvc.perform(get(CONFIGURATIONS).with(from(BRAIN_IP))).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].registrationId").value("keycloak-1"))
				.andExpect(jsonPath("$[0].provider").value("keycloak"))
				.andExpect(jsonPath("$[0].clientSecretId").value("secret-1"))
				.andExpect(jsonPath("$[0].resourceServerAudiences[0]").value("gebo-ai"));
	}

	@Test
	void aClientFoundOnAStoredConfigurationDoesNotLeave() throws Exception {
		Oauth2RuntimeConfiguration withClient = stored();
		GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId("gebo-ai");
		client.setSecret("a-client-secret");
		withClient.setClient(client);
		when(repository.findAll()).thenReturn(List.of(withClient));

		mvc.perform(get(CONFIGURATIONS).with(from(BRAIN_IP))).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].registrationId").value("keycloak-1"))
				.andExpect(jsonPath("$[0].client").doesNotExist());
	}

	@Test
	void theSessionOfAProviderTokenIsToldOrNone() throws Exception {
		when(tokenProvider.sessionIdOfExternalToken("hash-1")).thenReturn("session-of-the-login");

		mvc.perform(post(SESSION).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"tokenId\":\"hash-1\"}")).andExpect(status().isOk())
				.andExpect(jsonPath("$.tokenId").value("hash-1"))
				.andExpect(jsonPath("$.sessionId").value("session-of-the-login"));
		mvc.perform(post(SESSION).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"tokenId\":\"hash-2\"}")).andExpect(status().isOk())
				.andExpect(jsonPath("$.sessionId").doesNotExist());
	}

	@Test
	void whatTheGatewayForwardsIsRefusedBeforeAnythingIsRead() throws Exception {
		mvc.perform(get(CONFIGURATIONS).with(from(GATEWAY_IP))).andExpect(status().isForbidden());
		mvc.perform(post(SESSION).with(from(GATEWAY_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"tokenId\":\"hash-1\"}")).andExpect(status().isForbidden());
		presentedBy("alice@example.com");
		mvc.perform(post(GRANT).with(from(GATEWAY_IP)).contentType(MediaType.APPLICATION_JSON).content(ASKED))
				.andExpect(status().isForbidden());

		verifyNoInteractions(repository, tokenProvider, grants);
	}

	@Test
	void theGrantOfThePersonIsAskedForTheSessionOfTheTokenTheServicePresents() throws Exception {
		Instant end = Instant.parse("2026-12-30T16:00:00Z");
		when(grants.grantForPresentedToken(PERSON_TOKEN, WANTED))
				.thenReturn(new Grant("the-grant", "session-of-the-login", "alice@example.com", end));
		presentedBy("alice@example.com");

		String answer = mvc
				.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON).content(ASKED))
				.andExpect(status().isOk()).andExpect(jsonPath("$.assertion").value("the-grant"))
				.andExpect(jsonPath("$.sessionId").value("session-of-the-login"))
				.andExpect(jsonPath("$.username").value("alice@example.com"))
				.andExpect(jsonPath("$.expiresAt").value(end.toEpochMilli()))
				.andExpect(jsonPath("$.failureReason").doesNotExist()).andReturn().getResponse()
				.getContentAsString();

		// what the session holds stays here: the answer has the grant and nothing else of the session
		assertThat(answer).doesNotContain("idToken").doesNotContain("id_token").doesNotContain("refresh");
		verify(grants).grantForPresentedToken(PERSON_TOKEN, WANTED);
	}

	@Test
	void whatTheIdentityProviderRefusesIsAnsweredAsItRefusedIt() throws Exception {
		when(grants.grantForPresentedToken(PERSON_TOKEN, WANTED)).thenThrow(new IdentityAssertionGrantException(
				Step.GRANT, Reason.REFUSED, "access_denied", "not assigned to this application",
				"The identity provider of janssen refused the grant", null));
		presentedBy("carol@example.com");

		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON).content(ASKED))
				.andExpect(status().isOk()).andExpect(jsonPath("$.assertion").doesNotExist())
				.andExpect(jsonPath("$.failureStep").value("GRANT"))
				.andExpect(jsonPath("$.failureReason").value("REFUSED"))
				.andExpect(jsonPath("$.failureCode").value("access_denied"))
				.andExpect(jsonPath("$.failureDescription").value("not assigned to this application"))
				.andExpect(jsonPath("$.failureMessage").value("The identity provider of janssen refused the grant"));
	}

	@Test
	void aRequestThatPresentsNoSingleSignOnTokenHasNoGrant() throws Exception {
		presentedWithAPlatformTokenBy("admin@example.com");
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON).content(ASKED))
				.andExpect(status().isOk()).andExpect(jsonPath("$.assertion").doesNotExist())
				.andExpect(jsonPath("$.failureStep").value("SESSION"))
				.andExpect(jsonPath("$.failureReason").value("NOT_A_SINGLE_SIGN_ON_SESSION"));

		// the platform's own identity is no person either, when it names no owner
		presentedWithAPlatformTokenBy(SYSTEM);
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON).content(ASKED))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.failureReason").value("NOT_A_SINGLE_SIGN_ON_SESSION"));

		verifyNoInteractions(grants);
	}

	@Test
	void theGrantOfAnOwnerWhoIsNotConnectedIsGivenToThePlatformItself() throws Exception {
		when(grants.grantForOwner("alice@example.com", WANTED))
				.thenReturn(new Grant("the-grant", "open-session-of-alice", "alice@example.com", null));
		presentedWithAPlatformTokenBy(SYSTEM);

		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(ASKED_FOR_ALICE)).andExpect(status().isOk())
				.andExpect(jsonPath("$.assertion").value("the-grant"))
				.andExpect(jsonPath("$.sessionId").value("open-session-of-alice"))
				.andExpect(jsonPath("$.username").value("alice@example.com"))
				.andExpect(jsonPath("$.expiresAt").doesNotExist());

		verify(grants).grantForOwner("alice@example.com", WANTED);
	}

	@Test
	void aPersonDoesNotGetTheGrantOfAnotherOne() throws Exception {
		// with the token of a single sign-on login
		presentedBy("bob@example.com");
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(ASKED_FOR_ALICE)).andExpect(status().isForbidden());
		// with the token of a local login, an administrator included
		presentedWithAPlatformTokenBy("admin@example.com");
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(ASKED_FOR_ALICE)).andExpect(status().isForbidden());
		// with a token of an identity provider, whatever name it was given
		presentedBy(SYSTEM);
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(ASKED_FOR_ALICE)).andExpect(status().isForbidden());
		// with nobody authenticated
		SecurityContextHolder.clearContext();
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content(ASKED_FOR_ALICE)).andExpect(status().isForbidden());

		verifyNoInteractions(grants);
	}

	@Test
	void aGrantIsAskedForALoginConfigurationAndAnAudience() throws Exception {
		presentedBy("alice@example.com");
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"loginRegistrationId\":\"janssen\"}")).andExpect(status().isBadRequest());
		mvc.perform(post(GRANT).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"audience\":\"https://as.example\"}")).andExpect(status().isBadRequest());

		verifyNoInteractions(grants);
	}
}
