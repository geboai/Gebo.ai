/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl.authmanagers;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Reactive counterpart of {@link GJwtAuthenticationConverter}, carrying the same
 * defense-in-depth restructure: provisioning is triggered strictly by a
 * {@link UsernameNotFoundException} from the (blocking) user-details lookup,
 * which is reachable only after {@code JwtReactiveAuthenticationManager} has
 * decoded and validated the JWT. So an unauthenticated token can never reach
 * provisioning here either.
 *
 * <p>
 * The lookup of the user is blocking, so it is wrapped in
 * {@code Mono.fromCallable(...)} on the bounded-elastic scheduler to keep the
 * reactive pipeline non-blocking.
 * </p>
 */
public class GReactiveJwtAuthenticationConverter implements Converter<Jwt, Mono<AbstractAuthenticationToken>> {

	// Says which Gebo.ai user a validated token is, by the rule of its configuration.
	private final Oauth2TokenUserLoader userLoader;
	// Nullable: policy-gated resource-server provisioner (as on the servlet path).
	private final GOauth2ResourceServerUserProvisioner provisioner;
	// The provider config the token validated against: its users are matched by its
	// rule. This converter is built for one configuration, so it holds it.
	private final Oauth2RuntimeConfiguration runtimeConfig;

	public GReactiveJwtAuthenticationConverter(Oauth2TokenUserLoader userLoader,
			GOauth2ResourceServerUserProvisioner provisioner, Oauth2RuntimeConfiguration runtimeConfig) {
		this.userLoader = userLoader;
		this.provisioner = provisioner;
		this.runtimeConfig = runtimeConfig;
	}

	@Override
	public Mono<AbstractAuthenticationToken> convert(Jwt source) {
		return Mono.fromCallable(() -> convertBlocking(source)).subscribeOn(Schedulers.boundedElastic());
	}

	private AbstractAuthenticationToken convertBlocking(Jwt source) {
		// The same rule as the servlet converter and the browser login (see
		// Oauth2UserResolver), so one person is never two users.
		UserDetails user = loadOrProvision(source);
		return new JwtAuthenticationToken(source, user.getAuthorities(), user.getUsername());
	}

	private UserDetails loadOrProvision(Jwt source) {
		try {
			return userLoader.loadUser(runtimeConfig, source.getClaims());
		} catch (UsernameNotFoundException notFound) {
			if (provisioner != null && provisioner.provisionOnValidatedUnknownUser(runtimeConfig,
					source.getTokenValue(), source.getClaims())) {
				return userLoader.loadUser(runtimeConfig, source.getClaims());
			}
			throw notFound;
		}
	}
}
