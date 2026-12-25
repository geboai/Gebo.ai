/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.services.IGOauth2TokenRevoker;

/**
 * The token revocation request (RFC 7009), sent to the revocation endpoint of the
 * login configuration with the client the login itself uses: same client
 * authentication method, same credentials.
 *
 * <p>
 * The token goes to the endpoint the provider configuration names and nowhere
 * else: a redirect is not followed, since it would carry the token to another
 * address. The call is short: a logout waits for it.
 * </p>
 */
@Service
public class GOauth2TokenRevokerImpl implements IGOauth2TokenRevoker {
	private static final Logger LOGGER = LoggerFactory.getLogger(GOauth2TokenRevokerImpl.class);
	/** For connecting and for the answer, each: as for the other calls to a provider made on a request. */
	static final Duration TIMEOUT = Duration.ofSeconds(5);
	// Asked for when a token is revoked, not when this is built: the repository is a
	// bean of the security configuration, which is itself built on the services
	// that lead here.
	private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;
	private final RestClient restClient;

	@Autowired
	public GOauth2TokenRevokerImpl(ObjectProvider<ClientRegistrationRepository> clientRegistrations) {
		this(clientRegistrations, defaultRestClient());
	}

	/** With the HTTP client given: the tests answer the calls themselves. */
	GOauth2TokenRevokerImpl(ObjectProvider<ClientRegistrationRepository> clientRegistrations, RestClient restClient) {
		this.clientRegistrations = clientRegistrations;
		this.restClient = restClient;
	}

	private static RestClient defaultRestClient() {
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(TIMEOUT).followRedirects(HttpClient.Redirect.NEVER).build());
		requestFactory.setReadTimeout(TIMEOUT);
		return RestClient.builder().requestFactory(requestFactory).build();
	}

	/**
	 * The revocation endpoint of a client registration.
	 *
	 * @return the endpoint, or {@code null} when the registration has none that can
	 *         be called
	 */
	static URI revocationEndpoint(ClientRegistration registration) {
		Object endpoint = registration.getProviderDetails().getConfigurationMetadata()
				.get(Oauth2ClientRegistration.REVOCATION_ENDPOINT_METADATA);
		String uri = endpoint != null ? endpoint.toString().trim() : "";
		// A placeholder left unfilled is an attribute the configuration lacks: the
		// address is not one to send a token to.
		if (uri.isEmpty() || uri.contains("{")) {
			return null;
		}
		try {
			URI parsed = URI.create(uri);
			String scheme = parsed.getScheme();
			if (parsed.getHost() == null || !("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))) {
				return null;
			}
			return parsed;
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	@Override
	public Outcome revokeRefreshToken(String registrationId, String refreshToken) {
		if (registrationId == null || refreshToken == null || refreshToken.isBlank()) {
			return Outcome.NO_ENDPOINT;
		}
		try {
			ClientRegistrationRepository repository = clientRegistrations.getIfAvailable();
			ClientRegistration registration = repository != null ? repository.findByRegistrationId(registrationId)
					: null;
			if (registration == null) {
				LOGGER.warn("Refresh token not revoked at the provider: the oauth2 configuration {} is gone",
						registrationId);
				return Outcome.FAILED;
			}
			URI endpoint = revocationEndpoint(registration);
			if (endpoint == null) {
				LOGGER.debug("The oauth2 configuration {} names no revocation endpoint: nothing is asked of its "
						+ "provider", registrationId);
				return Outcome.NO_ENDPOINT;
			}
			MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
			form.add("token", refreshToken);
			form.add("token_type_hint", "refresh_token");
			ClientAuthenticationMethod method = registration.getClientAuthenticationMethod();
			boolean inTheForm = ClientAuthenticationMethod.CLIENT_SECRET_POST.equals(method);
			boolean publicClient = ClientAuthenticationMethod.NONE.equals(method)
					|| registration.getClientSecret() == null || registration.getClientSecret().isEmpty();
			if (inTheForm || publicClient) {
				form.add("client_id", registration.getClientId());
				if (inTheForm && !publicClient) {
					form.add("client_secret", registration.getClientSecret());
				}
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Asking {} to revoke a refresh token of the oauth2 configuration {} (client "
						+ "authentication: {})", endpoint, registrationId,
						publicClient ? "none" : inTheForm ? "in the form" : "basic");
			}
			RestClient.RequestBodySpec request = restClient.post().uri(endpoint)
					.contentType(MediaType.APPLICATION_FORM_URLENCODED);
			if (!inTheForm && !publicClient) {
				// as the token endpoint is called: each part form-encoded before the header
				request = request.headers(headers -> headers.setBasicAuth(
						URLEncoder.encode(registration.getClientId(), StandardCharsets.UTF_8),
						URLEncoder.encode(registration.getClientSecret(), StandardCharsets.UTF_8)));
			}
			request.body(form).retrieve().toBodilessEntity();
			LOGGER.debug("The provider of the oauth2 configuration {} revoked the refresh token", registrationId);
			return Outcome.REVOKED;
		} catch (RuntimeException e) {
			LOGGER.warn("The provider of the oauth2 configuration {} did not revoke a refresh token: {}. It stays "
					+ "good there until it expires or is revoked there", registrationId, e.getMessage());
			return Outcome.FAILED;
		}
	}
}
