package ai.gebo.security.services;

import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

import jakarta.servlet.http.HttpServletRequest;

public interface IGHttpRequestAuthenticationManagerResolver extends AuthenticationManagerResolver< HttpServletRequest> {

	public Authentication authenticateByLocalJWT(UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken);

	/**
	 * Authenticates a token of an identity provider as a request presenting it for
	 * that login configuration would be authenticated: same decoder, same audience
	 * and issuer checks, same matching of the user. Nothing is recorded and no user
	 * is created: this is how a login finds out, before handing a token to the
	 * browser, whether the API will accept it.
	 *
	 * @param configuration the login configuration the token is presented for
	 * @param token         the provider's access token or ID token
	 * @return the authentication a request would get
	 * @throws org.springframework.security.core.AuthenticationException when a
	 *                                                                   request
	 *                                                                   would be
	 *                                                                   refused
	 */
	public Authentication authenticateOauth2Token(Oauth2RuntimeConfiguration configuration, String token);

}
