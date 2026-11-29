/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl.authmanagers;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

/**
 * Asks the user-info endpoint of a login configuration who the bearer of an access
 * token is, with that token.
 *
 * <p>
 * It serves the one case {@link GOauth2ResourceServerUserProvisioner} has for it: a
 * validated token of a person Gebo.ai does not know yet, that does not carry the
 * field its configuration matches users by (an access token often carries no
 * {@code email}). It is not on the path of an ordinary request.
 * </p>
 *
 * <p>
 * The token goes to the endpoint the administrator configured and nowhere else: a
 * redirect is not followed, since it would carry the token to another address. The
 * call is short: the request that waits for it is an API call.
 * </p>
 */
public class Oauth2UserInfoClient {

	/** For connecting and for the answer, each. */
	static final Duration TIMEOUT = Duration.ofSeconds(5);

	private static final ParameterizedTypeReference<Map<String, Object>> CLAIMS = new ParameterizedTypeReference<>() {
	};

	private final RestClient restClient;

	public Oauth2UserInfoClient() {
		this(defaultRestClient());
	}

	/** With the HTTP client given: the tests answer the calls themselves. */
	public Oauth2UserInfoClient(RestClient restClient) {
		this.restClient = restClient;
	}

	private static RestClient defaultRestClient() {
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(TIMEOUT).followRedirects(HttpClient.Redirect.NEVER).build());
		requestFactory.setReadTimeout(TIMEOUT);
		return RestClient.builder().requestFactory(requestFactory).build();
	}

	/**
	 * The user-info endpoint of a configuration, with the placeholders of the provider
	 * library filled as for its other endpoints.
	 *
	 * @return the endpoint, or {@code null} when the configuration has none that can
	 *         be called
	 */
	static URI userInfoUri(Oauth2RuntimeConfiguration configuration) {
		if (configuration == null || configuration.getProviderConfig() == null) {
			return null;
		}
		Oauth2ProviderConfig resolved = Oauth2ClientRegistration.resolveProviderConfig(
				configuration.getProviderConfig(),
				configuration.getClient() != null ? configuration.getClient().getCustomAttributes() : null);
		String uri = resolved.getUserInfoUri();
		// A placeholder left unfilled is an attribute the configuration lacks: the
		// address is not one to send a token to.
		if (uri == null || uri.isBlank() || uri.contains("{")) {
			return null;
		}
		try {
			URI parsed = URI.create(uri.trim());
			String scheme = parsed.getScheme();
			return parsed.getHost() != null && ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))
					? parsed
					: null;
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * What the provider says of the bearer of a token.
	 *
	 * @param configuration the login configuration the token was validated against
	 * @param token         the access token
	 * @return the claims answered; never {@code null}
	 * @throws IllegalStateException                           when the configuration
	 *                                                         has no user-info
	 *                                                         endpoint, or the
	 *                                                         answer is empty
	 * @throws org.springframework.web.client.RestClientException when the call fails or
	 *                                                         is refused
	 */
	public Map<String, Object> userInfo(Oauth2RuntimeConfiguration configuration, String token) {
		URI uri = userInfoUri(configuration);
		if (uri == null) {
			throw new IllegalStateException("The oauth2 configuration has no user-info endpoint");
		}
		Map<String, Object> claims = restClient.get().uri(uri).headers(headers -> headers.setBearerAuth(token))
				.accept(MediaType.APPLICATION_JSON).retrieve().body(CLAIMS);
		if (claims == null || claims.isEmpty()) {
			throw new IllegalStateException("The user-info endpoint answered no claims");
		}
		return claims;
	}
}
