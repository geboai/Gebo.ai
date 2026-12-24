package ai.gebo.security.services.impl;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.impl.authmanagers.IGOauth2JwtAuthenticationConverter;
import ai.gebo.security.services.impl.authmanagers.Oauth2TokenUserLoader;
import lombok.AllArgsConstructor;

/**
 * Converts a validated external OAuth2 {@link Jwt} into a Gebo authentication: the
 * Gebo.ai user the token is, by the rule of the login configuration that validated
 * it (see {@link Oauth2UserResolver}, asked through {@link Oauth2TokenUserLoader}).
 *
 * <p>
 * It used to read the username out of the claims by a list of its own
 * ({@code email}, then {@code preferred_username}/{@code upn}/{@code cognito:username},
 * then {@code sub}), without knowing which configuration had validated the token.
 * The configuration now comes with every call: this is one instance shared by all
 * requests, so it holds none.
 * </p>
 *
 * <p>
 * <b>An unknown identity is not created here any more.</b> This converter had a
 * creation branch of its own for {@code TRUST_EVERY_OAUTH_IDENTITY}, beside the one
 * of {@code GOauth2ResourceServerUserProvisioner} that the opaque tokens and the
 * reactive chain use: two ways to create the same user, which did not run the same
 * sync handler nor look at the same throttle. A token that is no user leaves here as
 * a {@link org.springframework.security.core.userdetails.UsernameNotFoundException},
 * and the manager that called
 * ({@code SingleOauth2ConfigJwtAuthenticationManager}) hands it to the provisioner,
 * as for every other kind of token. The provisioner audits what it decides.
 * </p>
 */
@AllArgsConstructor
public class GJwtAuthenticationConverter implements IGOauth2JwtAuthenticationConverter {
	private final Oauth2TokenUserLoader userLoader;

	@Override
	public AbstractAuthenticationToken convert(Jwt source, Oauth2RuntimeConfiguration configuration) {
		UserDetails user = userLoader.loadUser(configuration, source.getClaims());
		return new JwtAuthenticationToken(source, user.getAuthorities(), user.getUsername());
	}
}
