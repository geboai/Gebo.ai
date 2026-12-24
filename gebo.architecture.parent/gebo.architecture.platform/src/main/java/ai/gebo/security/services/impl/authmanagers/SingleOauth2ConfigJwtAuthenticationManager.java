package ai.gebo.security.services.impl.authmanagers;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;

import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SingleOauth2ConfigJwtAuthenticationManager implements AuthenticationManager {
	final SecurityHeaderData header;
	final Oauth2RuntimeConfiguration oauth2Configuration;
	// Told, with every token, the configuration that validated it: see the interface.
	final IGOauth2JwtAuthenticationConverter converter;
	final JwtDecoderCache decoderCache;
	// Nullable: when set, decoded tokens auto-provision/sync the user (policy-gated)
	// before the principal is loaded, so a trusted identity is never rejected for
	// merely not existing locally yet.
	final GOauth2ResourceServerUserProvisioner provisioner;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		// Reuse a cached decoder per (issuer, accepted-audiences) instead of performing
		// OIDC discovery + JWKS download on every request. When the registration
		// declares audiences, the cached decoder also rejects tokens addressed to any
		// other client of the same issuer. The Microsoft accounts configuration gets a
		// decoder that checks the tenants it admits instead of one issuer.
		JwtDecoder jwtDecoder = decoderCache.forConfiguration(oauth2Configuration);
		JwtAuthenticationProvider jwtProvider = new JwtAuthenticationProvider(jwtDecoder);
		jwtProvider.setJwtAuthenticationConverter(
				wrapWithProvisioning(jwt -> converter.convert(jwt, oauth2Configuration)));
		return jwtProvider.authenticate(authentication);
	}

	private Converter<Jwt, AbstractAuthenticationToken> wrapWithProvisioning(
			Converter<Jwt, AbstractAuthenticationToken> delegate) {
		if (provisioner == null)
			return delegate;
		// Provision strictly on the "validated token, unknown user" signal: the
		// UsernameNotFoundException can only surface after the provider has decoded and
		// validated the JWT (signature/issuer/expiry) and the converter then found no
		// local user. So an unauthenticated token can never reach provisioning, and this
		// does not depend on Spring's converter-invocation ordering.
		return jwt -> {
			try {
				return delegate.convert(jwt);
			} catch (UsernameNotFoundException notFound) {
				if (provisioner.provisionOnValidatedUnknownUser(oauth2Configuration, jwt.getTokenValue(),
						jwt.getClaims())) {
					return delegate.convert(jwt);
				}
				throw notFound;
			}
		};
	}

}
