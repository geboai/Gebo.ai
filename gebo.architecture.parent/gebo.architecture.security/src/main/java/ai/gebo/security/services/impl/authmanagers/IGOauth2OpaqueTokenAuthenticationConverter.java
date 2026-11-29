/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl.authmanagers;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

/**
 * Turns a provider's introspected opaque token into a Gebo.ai authentication, given
 * the login configuration that introspected it. The configuration is an argument of
 * the call for the reason {@link IGOauth2JwtAuthenticationConverter} states.
 */
@FunctionalInterface
public interface IGOauth2OpaqueTokenAuthenticationConverter {

	/**
	 * @param introspectedToken      the token
	 * @param authenticatedPrincipal what the provider answered of it
	 * @param configuration          the login configuration it was introspected with
	 * @return the authentication of the Gebo.ai user the token is
	 */
	Authentication convert(String introspectedToken, OAuth2AuthenticatedPrincipal authenticatedPrincipal,
			Oauth2RuntimeConfiguration configuration);
}
