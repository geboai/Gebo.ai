/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import ai.gebo.security.services.IGBackendOauth2LoginSPASupportService;

/**
 * The start of a single sign-on login sends the browser to the application's own
 * authorization address: under its context path when it is served under one (the
 * security service of a microservices deployment), at the root otherwise.
 */
class Oauth2StartLoginAttemptControllerTest {

	private IGBackendOauth2LoginSPASupportService loginSupport;
	private Oauth2StartLoginAttemptController controller;

	@BeforeEach
	void setUp() throws Exception {
		loginSupport = mock(IGBackendOauth2LoginSPASupportService.class);
		when(loginSupport.registerOauth2LoginAttempt(any(), any(), any(), eq("keycloak-1")))
				.thenReturn("the-cookie-of-this-attempt");
		controller = new Oauth2StartLoginAttemptController(loginSupport);
	}

	private static MockHttpServletRequest attempt(String contextPath) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", contextPath + "/public/oauth2LoginAttempt");
		request.setContextPath(contextPath);
		request.setParameter("registrationId", "keycloak-1");
		request.setParameter("nextUri", "/ui/chat");
		return request;
	}

	@Test
	void anApplicationAtTheRootSendsToItsRoot() throws Exception {
		MockHttpServletResponse response = new MockHttpServletResponse();

		controller.startLogin(attempt(""), response);

		assertEquals("/oauth2/authorization/keycloak-1", response.getRedirectedUrl());
		assertEquals("the-cookie-of-this-attempt",
				response.getCookie(IGBackendOauth2LoginSPASupportService.BACKEND_OAUTH2_COOKIE_NAME).getValue());
	}

	@Test
	void anApplicationUnderAContextPathSendsUnderIt() throws Exception {
		MockHttpServletResponse response = new MockHttpServletResponse();

		controller.startLogin(attempt("/heimdall"), response);

		assertEquals("/heimdall/oauth2/authorization/keycloak-1", response.getRedirectedUrl());
	}

	@Test
	void anAttemptThatNamesNoRegistrationIsRefused() {
		MockHttpServletRequest request = attempt("");
		request.removeParameter("registrationId");

		assertThrows(RuntimeException.class, () -> controller.startLogin(request, new MockHttpServletResponse()));
		verifyNoInteractions(loginSupport);
	}
}
