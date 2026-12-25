package ai.gebo.security.services.impl;

import java.util.function.Function;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

public class SecurityUtils {
	/**
	 * The username of whoever is authenticated on this thread.
	 *
	 * @param oauth2LoginUsername says the username of a browser login through an
	 *                            OAuth2 provider, which is not written on the
	 *                            authentication: it is the Gebo.ai user the login
	 *                            resolves to (see {@link Oauth2UserResolver}). This
	 *                            used to read the {@code email} attribute, which is
	 *                            not the username of a user matched by login name or
	 *                            stored lower-cased
	 */
	public static String getCurrentUserEmail(Function<OAuth2AuthenticationToken, String> oauth2LoginUsername) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null)
			throw new RuntimeException("Not authenticated");

		if (auth instanceof OAuth2AuthenticationToken oauth2Auth) {
			return oauth2LoginUsername.apply(oauth2Auth);
		} else {
			return auth.getName();
		}
	}
}
