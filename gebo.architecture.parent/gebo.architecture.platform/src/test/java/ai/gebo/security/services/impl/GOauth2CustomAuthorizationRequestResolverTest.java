/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;

/**
 * What the login adds to the request it sends the person's browser to the
 * provider with. Google issues a refresh token only when asked for offline
 * access, and without one the session of a login ends with its first token: a
 * login through Google asks for it, a login through another provider is sent as
 * it is.
 */
class GOauth2CustomAuthorizationRequestResolverTest {

	private static ClientRegistration registration(String id, AuthProvider provider) {
		return ClientRegistration.withRegistrationId(id).clientId("gebo-ai").clientSecret("a-secret")
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.redirectUri("{baseUrl}/login/oauth2/code/{registrationId}").scope("openid", "email")
				.authorizationUri("https://provider.example/authorize").tokenUri("https://provider.example/token")
				.jwkSetUri("https://provider.example/keys").userNameAttributeName("email")
				.providerConfigurationMetadata(provider != null
						? Map.of(Oauth2ClientRegistration.AUTH_PROVIDER_METADATA, provider.name())
						: Map.of())
				.build();
	}

	private static OAuth2AuthorizationRequest requestFor(String registrationId, String loginId) {
		GOauth2CustomAuthorizationRequestResolver resolver = new GOauth2CustomAuthorizationRequestResolver(
				new InMemoryClientRegistrationRepository(registration("google-1", AuthProvider.google),
						registration("keycloak-1", AuthProvider.keycloak), registration("unknown-1", null)));
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/oauth2/authorization/" + registrationId);
		request.setServletPath("/oauth2/authorization/" + registrationId);
		if (loginId != null) {
			request.setParameter("login_id", loginId);
		}
		OAuth2AuthorizationRequest resolved = resolver.resolve(request);
		assertNotNull(resolved, "The request to the provider is built");
		return resolved;
	}

	@Test
	void aLoginThroughGoogleAsksForOfflineAccess() {
		OAuth2AuthorizationRequest request = requestFor("google-1", "attempt-1");
		assertEquals("offline", request.getAdditionalParameters().get("access_type"));
		assertEquals("attempt-1", request.getAdditionalParameters().get("login_id"),
				"The login attempt still travels with the request");
	}

	@Test
	void aLoginThroughAnotherProviderIsSentAsItIs() {
		assertFalse(requestFor("keycloak-1", "attempt-2").getAdditionalParameters().containsKey("access_type"));
		assertFalse(requestFor("unknown-1", null).getAdditionalParameters().containsKey("access_type"),
				"A configuration that does not say its provider is not taken for Google");
	}
}
