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
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * Heimdall answers the other services whether a token was revoked, with its own
 * checkers, and only to the services of the cluster.
 */
class TokenRevocationClusterControllerTest {

	private static final String URL = "/api/cluster/SecurityController/isTokenRevoked";
	private static final String SESSION_TOKEN = "{\"tokenId\":\"jti-1\",\"claims\":{\"SESSION_ID\":\"session-1\","
			+ "\"sub\":\"mario.rossi@example.org\"}}";

	private LocalJwtTokenProvider tokenProvider;
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		tokenProvider = mock(LocalJwtTokenProvider.class);
		mvc = MockMvcBuilders
				.standaloneSetup(new TokenRevocationClusterController(tokenProvider, ClusterOfTwoServices.participants()))
				.build();
	}

	@Test
	void aRevokedSessionIsToldRevoked() throws Exception {
		when(tokenProvider.isRevoked(eq("jti-1"), anyMap())).thenReturn(true);

		mvc.perform(post(URL).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON).content(SESSION_TOKEN))
				.andExpect(status().isOk()).andExpect(content().string("true"));

		verify(tokenProvider).isRevoked("jti-1", Map.of("SESSION_ID", "session-1", "sub", "mario.rossi@example.org"));
	}

	@Test
	void anApiKeyIsAskedWithItsFlag() throws Exception {
		when(tokenProvider.isRevoked(eq("key-1"), anyMap())).thenReturn(false);

		mvc.perform(post(URL).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"tokenId\":\"key-1\",\"claims\":{\"API_KEY\":true}}")).andExpect(status().isOk())
				.andExpect(content().string("false"));

		verify(tokenProvider).isRevoked("key-1", Map.of("API_KEY", true));
	}

	@Test
	void aRequestWithNoClaimsIsAskedWithNone() throws Exception {
		mvc.perform(post(URL).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("{\"tokenId\":\"jti-2\"}")).andExpect(status().isOk()).andExpect(content().string("false"));

		verify(tokenProvider).isRevoked("jti-2", Map.of());
	}

	@Test
	void whatTheGatewayForwardsIsRefusedBeforeAnyCheckerIsAsked() throws Exception {
		mvc.perform(post(URL).with(from(GATEWAY_IP)).contentType(MediaType.APPLICATION_JSON).content(SESSION_TOKEN))
				.andExpect(status().isForbidden());

		verifyNoInteractions(tokenProvider);
	}
}
