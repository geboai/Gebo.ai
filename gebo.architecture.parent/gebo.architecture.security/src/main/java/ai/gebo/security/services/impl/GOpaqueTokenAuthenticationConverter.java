package ai.gebo.security.services.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.impl.authmanagers.IGOauth2OpaqueTokenAuthenticationConverter;
import ai.gebo.security.services.impl.authmanagers.Oauth2TokenUserLoader;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class GOpaqueTokenAuthenticationConverter implements IGOauth2OpaqueTokenAuthenticationConverter {
	private final Oauth2TokenUserLoader userLoader;

	@Override
	public Authentication convert(String introspectedToken, OAuth2AuthenticatedPrincipal authenticatedPrincipal,
			Oauth2RuntimeConfiguration configuration) {
		// The same rule as for a JWT and for the browser login (Oauth2UserResolver),
		// with the configuration that introspected the token: this is one instance
		// shared by all requests, so the configuration comes with the call.
		UserDetails user = userLoader.loadUser(configuration, authenticatedPrincipal.getAttributes());
		Collection<GrantedAuthority> authorities = new ArrayList<GrantedAuthority>(user.getAuthorities());
		Map<String, Object> map = authenticatedPrincipal.getAttributes();
		DefaultOAuth2AuthenticatedPrincipal customPrincipal = new DefaultOAuth2AuthenticatedPrincipal(
				user.getUsername(), map, authorities);
		OAuth2AccessToken oAuth2AccessToken = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER,
				introspectedToken, Instant.now(), Instant.now().plusSeconds(3600));
		return new BearerTokenAuthentication(customPrincipal, oAuth2AccessToken, authorities);
	}

}
