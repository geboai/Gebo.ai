/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl.authmanagers;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

/**
 * Turns a provider's validated JWT into a Gebo.ai authentication, given the login
 * configuration that validated it.
 *
 * <p>
 * Spring's own converter takes the token alone. Who the token is depends on its
 * configuration (what it matches its users by, which users are its own), and the
 * converter is one instance shared by every request: the configuration travels as
 * an argument of the call, handed over by the manager that holds it
 * ({@link SingleOauth2ConfigJwtAuthenticationManager}), never as state.
 * </p>
 */
@FunctionalInterface
public interface IGOauth2JwtAuthenticationConverter {

	/**
	 * @param jwt           the validated token
	 * @param configuration the login configuration it was validated against
	 * @return the authentication of the Gebo.ai user the token is
	 */
	AbstractAuthenticationToken convert(Jwt jwt, Oauth2RuntimeConfiguration configuration);
}
