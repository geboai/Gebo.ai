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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.security.services.IGAuthenticatedTokenObserver;

/**
 * Heimdall takes the sessions activity the other services saw, and only from the
 * services of the cluster: every touch is told to its own observers, the sessions
 * store among them, with when it was seen.
 */
class SessionActivityClusterControllerTest {

	private static final String URL = "/api/cluster/SecurityController/touchSessions";
	private static final String TOUCHES = "[{\"tokenId\":\"jti-1\",\"claims\":{\"SESSION_ID\":\"session-1\","
			+ "\"sub\":\"mario.rossi@example.org\",\"exp\":1900000000},\"clientIp\":\"192.168.1.10\","
			+ "\"userAgent\":\"Firefox\",\"seenAt\":1764500000000},"
			+ "{\"tokenId\":\"key-1\",\"claims\":{\"API_KEY\":true},\"clientIp\":\"10.1.1.1\","
			+ "\"userAgent\":\"curl\",\"seenAt\":1764500001000}]";

	private IGAuthenticatedTokenObserver sessionsStore;
	private IGAuthenticatedTokenObserver another;
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		sessionsStore = mock(IGAuthenticatedTokenObserver.class);
		another = mock(IGAuthenticatedTokenObserver.class);
		StaticListableBeanFactory beans = new StaticListableBeanFactory(
				Map.of("sessionsStore", sessionsStore, "another", another));
		mvc = MockMvcBuilders
				.standaloneSetup(new SessionActivityClusterController(
						beans.getBeanProvider(IGAuthenticatedTokenObserver.class), ClusterOfTwoServices.participants()))
				.build();
	}

	@Test
	void everyTouchIsToldToTheObserversWithWhenItWasSeen() throws Exception {
		mvc.perform(post(URL).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON).content(TOUCHES))
				.andExpect(status().isOk());

		for (IGAuthenticatedTokenObserver observer : new IGAuthenticatedTokenObserver[] { sessionsStore,
				another }) {
			verify(observer).onAuthenticatedElsewhere("jti-1",
					Map.of("SESSION_ID", "session-1", "sub", "mario.rossi@example.org", "exp", 1900000000),
					"192.168.1.10", "Firefox", 1764500000000L);
			verify(observer).onAuthenticatedElsewhere("key-1", Map.of("API_KEY", true), "10.1.1.1", "curl",
					1764500001000L);
		}
	}

	@Test
	void aFailingObserverDoesNotLoseTheRestOfTheBatch() throws Exception {
		doThrow(new IllegalStateException("store down")).when(sessionsStore).onAuthenticatedElsewhere(eq("jti-1"),
				anyMap(), any(), any(), anyLong());

		mvc.perform(post(URL).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON).content(TOUCHES))
				.andExpect(status().isOk());

		verify(sessionsStore).onAuthenticatedElsewhere(eq("key-1"), anyMap(), anyString(), anyString(), anyLong());
		verify(another).onAuthenticatedElsewhere(eq("jti-1"), anyMap(), anyString(), anyString(), anyLong());
	}

	@Test
	void aTouchWithoutItsTimeIsTakenAsSeenNow() throws Exception {
		long before = System.currentTimeMillis();

		mvc.perform(post(URL).with(from(BRAIN_IP)).contentType(MediaType.APPLICATION_JSON)
				.content("[{\"tokenId\":\"jti-1\",\"claims\":{\"SESSION_ID\":\"session-1\"}}]"))
				.andExpect(status().isOk());

		ArgumentCaptor<Long> seenAt = ArgumentCaptor.forClass(Long.class);
		verify(sessionsStore).onAuthenticatedElsewhere(eq("jti-1"), eq(Map.of("SESSION_ID", "session-1")),
				eq(null), eq(null), seenAt.capture());
		assertThat(seenAt.getValue()).isBetween(before, System.currentTimeMillis());
	}

	@Test
	void whatTheGatewayForwardsIsRefusedBeforeAnyObserverIsTold() throws Exception {
		mvc.perform(post(URL).with(from(GATEWAY_IP)).contentType(MediaType.APPLICATION_JSON).content(TOUCHES))
				.andExpect(status().isForbidden());

		verifyNoInteractions(sessionsStore, another);
	}
}
