/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.model.oauth2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.security.model.AuthProvider;

/**
 * The scopes a login asks its provider for. Microsoft Entra issues a refresh
 * token only for the {@code offline_access} scope, and without one the session of
 * a login ends with its first token: a login configuration of Microsoft asks for
 * it whatever scopes it lists.
 */
class Oauth2ClientRegistrationLoginScopesTest {

	@Test
	void aMicrosoftLoginAsksForTheRefreshTokenScopeBesideItsOwn() {
		List<String> own = List.of("openid", "profile", "email");
		assertEquals(List.of("openid", "profile", "email", "offline_access"),
				Oauth2ClientRegistration.loginScopes(AuthProvider.microsoft, own));
		assertEquals(List.of("openid", "profile", "email", "offline_access"),
				Oauth2ClientRegistration.loginScopes(AuthProvider.microsoft_multitenant, own));
		assertEquals(List.of("openid", "profile", "email"), own, "The list it was given is left as it was");
	}

	@Test
	void aMicrosoftLoginThatAlreadyListsItIsLeftAsItIs() {
		List<String> own = List.of("openid", "offline_access", "api://gebo/access");
		assertSame(own, Oauth2ClientRegistration.loginScopes(AuthProvider.microsoft, own));
	}

	@Test
	void theOtherProvidersAreAskedForTheirOwnScopesOnly() {
		List<String> own = List.of("openid", "profile", "email");
		for (AuthProvider provider : AuthProvider.values()) {
			if (provider == AuthProvider.microsoft || provider == AuthProvider.microsoft_multitenant) {
				continue;
			}
			assertSame(own, Oauth2ClientRegistration.loginScopes(provider, own), provider.name());
		}
		assertSame(own, Oauth2ClientRegistration.loginScopes(null, own));
		assertNull(Oauth2ClientRegistration.loginScopes(AuthProvider.microsoft, null));
	}
}
