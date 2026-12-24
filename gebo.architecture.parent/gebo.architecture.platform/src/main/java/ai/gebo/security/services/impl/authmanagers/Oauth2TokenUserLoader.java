/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl.authmanagers;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.Oauth2UserResolution;
import ai.gebo.security.services.impl.Oauth2UserResolver;

/**
 * From a provider's token that was validated against a login configuration to the
 * Gebo.ai user it authenticates, for the four resource-server converters (JWT and
 * opaque, servlet and reactive).
 *
 * <p>
 * The four used to read the username out of the claims themselves, by a list of
 * claims that was not the rule of the browser login. They ask
 * {@link Oauth2UserResolver} now, with the configuration that validated the token,
 * and it is written once, here: who a token is must not depend on the converter
 * that met it.
 * </p>
 *
 * <p>
 * Every answer that is not a user - nobody, the configured field missing, a
 * refusal - leaves as a {@link UsernameNotFoundException}: the callers hand such a
 * token to {@link GOauth2ResourceServerUserProvisioner}, which resolves it again
 * behind its throttle, audits a refusal with its reason and, where the policy says
 * so, creates the user.
 * </p>
 */
public class Oauth2TokenUserLoader {

	private static final Logger LOGGER = LoggerFactory.getLogger(Oauth2TokenUserLoader.class);

	private final Oauth2UserResolver resolver;
	private final IGUsersAdminService usersAdminService;
	private final UserDetailsService userDetailsService;

	public Oauth2TokenUserLoader(IGUsersAdminService usersAdminService, UserDetailsService userDetailsService) {
		this.resolver = new Oauth2UserResolver(usersAdminService);
		this.usersAdminService = usersAdminService;
		this.userDetailsService = userDetailsService;
	}

	/**
	 * The Gebo.ai user of a validated token.
	 *
	 * @param configuration the login configuration the token was validated against
	 * @param claims        the claims of the token, or what its introspection answered
	 * @return the user, loaded through the user details service (which refuses a
	 *         disabled account)
	 * @throws UsernameNotFoundException when the token is no user of the
	 *                                   configuration, or a disabled one
	 */
	public UserDetails loadUser(Oauth2RuntimeConfiguration configuration, Map<String, Object> claims) {
		Oauth2UserResolution resolution = resolver.resolve(configuration, claims);
		if (!resolution.isUserFound()) {
			// The reason code, never a claim: the message of this exception is logged.
			throw new UsernameNotFoundException("No user for this oauth2 token: " + resolution.getReasonCode());
		}
		// Only ever the username of a stored user the resolver found, never a name
		// read from a claim: the user details service also answers the platform's own
		// system identity by its name.
		UserDetails user = userDetailsService.loadUserByUsername(resolution.getUser().getUsername());
		// This runs on every request: it writes only when the token says something the
		// user does not carry yet.
		if (resolution.isIdentityToRecord()) {
			try {
				usersAdminService.recordOauth2Identity(resolution.getIdentity());
			} catch (RuntimeException e) {
				// The token is this user's whether or not that was written: the user keeps
				// being matched as it was, and the next request tries again.
				LOGGER.warn("Cannot record the oauth2 identity of the user {}: {}",
						resolution.getUser().getUsername(), e.getMessage());
			}
		}
		return user;
	}
}
