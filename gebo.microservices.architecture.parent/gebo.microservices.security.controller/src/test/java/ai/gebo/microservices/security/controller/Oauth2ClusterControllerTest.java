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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2RuntimeConfigurationRepository;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * Heimdall gives the other services the OAuth2 configurations it stores, never a
 * client secret among them, and tells them the session of a provider token: both
 * to the services of the cluster only.
 */
class Oauth2ClusterControllerTest {

	private static final String CONFIGURATIONS = "/api/cluster/SecurityController/findStoredOauth2Configurations";
	private static final String SESSION = "/api/cluster/SecurityController/findSessionOfExternalToken";

	private Oauth2RuntimeConfigurationRepository repository;
	private LocalJwtTokenProvider tokenProvider;
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		repository = mock(Oauth2RuntimeConfigurationRepository.class);
		tokenProvider = mock(LocalJwtTokenProvider.class);
		mvc = MockMvcBuilders.standaloneSetup(
				new Oauth2ClusterController(repository, tokenProvider, ClusterOfTwoServices.participants())).build();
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

		verifyNoInteractions(repository, tokenProvider);
	}
}
