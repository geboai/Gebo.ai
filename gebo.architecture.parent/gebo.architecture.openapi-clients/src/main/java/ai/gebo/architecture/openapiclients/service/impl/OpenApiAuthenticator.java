/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;

import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.IGHttpAuthenticatedService;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboAwsConnectionCredentials;
import ai.gebo.secrets.model.GeboCustomSecretContent;
import ai.gebo.secrets.model.GeboGoogleJsonSecretContent;
import ai.gebo.secrets.model.GeboGoogleOauth2SecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.services.IGOauth2AccessTokenService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import lombok.AllArgsConstructor;
import software.amazon.awssdk.http.ContentStreamProvider;
import software.amazon.awssdk.http.SdkHttpMethod;
import software.amazon.awssdk.http.SdkHttpRequest;
import software.amazon.awssdk.http.auth.aws.signer.AwsV4HttpSigner;
import software.amazon.awssdk.http.auth.spi.signer.SignedRequest;
import software.amazon.awssdk.identity.spi.AwsCredentialsIdentity;

/**
 * Puts the credentials of a registered web service in its calls, from the secret the
 * registration names. It is done last, over whatever the arguments of a call hold: a
 * call never chooses its own credentials.
 */
@Component
@AllArgsConstructor
public class OpenApiAuthenticator {
	private static final Logger LOGGER = LoggerFactory.getLogger(OpenApiAuthenticator.class);
	private static final String GOOGLE_SCOPE = "https://www.googleapis.com/auth/cloud-platform";
	private static final String AWS_API_GATEWAY = "execute-api";

	private record Token(String value, long until) {
	}

	private final IGeboSecretsAccessService secrets;
	private final IGOauth2AccessTokenService accessTokens;
	private final OpenApiClientsConfig settings;
	private final Map<String, Token> tokens = new ConcurrentHashMap<>();

	/**
	 * Authenticates a request as the service wants.
	 *
	 * @param again whether the service refused the credentials a moment ago: an access
	 *              token kept is then asked for again
	 */
	public void authenticate(OpenApiRequest request, IGHttpAuthenticatedService service, boolean again) throws Exception {
		final OpenApiAuthenticationType type = service.getAuthenticationType();
		if (type == null || type == OpenApiAuthenticationType.NONE) {
			return;
		}
		final AbstractGeboSecretContent secret = secretOf(service);
		switch (type) {
		case BASIC -> {
			final String pair = secret instanceof GeboUsernamePasswordContent user
					? user.getUsername() + ":" + user.getPassword()
					: ((GeboTokenContent) secret).getUser() + ":" + ((GeboTokenContent) secret).getToken();
			request.header("Authorization",
					"Basic " + Base64.getEncoder().encodeToString(pair.getBytes(StandardCharsets.UTF_8)));
		}
		case BEARER -> request.header("Authorization", "Bearer " + valueOf(secret));
		case API_KEY -> {
			switch (service.getApiKeyLocation()) {
			case HEADER -> request.header(service.getApiKeyName(), valueOf(secret));
			case QUERY -> request.queryParameter(service.getApiKeyName(), valueOf(secret));
			case COOKIE -> request.cookie(service.getApiKeyName(), valueOf(secret));
			}
		}
		case OAUTH2_CLIENT_CREDENTIALS ->
			request.header("Authorization", "Bearer " + accessToken(service, again, () -> accessTokens
					.getAccessToken(service.getOauth2TokenUrl(), blankToNull(service.getOauth2Scopes()),
							service.getSecretCode())));
		case GOOGLE_SERVICE_ACCOUNT -> request.header("Authorization", "Bearer "
				+ accessToken(service, again, () -> googleToken((GeboGoogleJsonSecretContent) secret, service)));
		case AWS_SIGNATURE -> sign(request, (GeboAwsConnectionCredentials) secret, service);
		default -> throw new IllegalStateException("The way to authenticate " + type + " is not known");
		}
	}

	/** Whether the credentials of the service are tokens that can end before the platform asks for another. */
	public static boolean usesAccessTokens(IGHttpAuthenticatedService service) {
		return service.getAuthenticationType() == OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS
				|| service.getAuthenticationType() == OpenApiAuthenticationType.GOOGLE_SERVICE_ACCOUNT;
	}

	private AbstractGeboSecretContent secretOf(IGHttpAuthenticatedService service) throws Exception {
		final AbstractGeboSecretContent secret = service.getSecretCode() != null
				? secrets.getSecretContentById(service.getSecretCode())
				: null;
		if (secret == null) {
			throw new IllegalStateException("the secret of the web service is not there any more");
		}
		if (!service.getAuthenticationType().secretTypes().contains(secret.type())) {
			throw new IllegalStateException("the secret of the web service is of a kind (" + secret.type()
					+ ") that its authentication does not take");
		}
		return secret;
	}

	private static String valueOf(AbstractGeboSecretContent secret) {
		final String value = secret instanceof GeboTokenContent token ? token.getToken()
				: secret instanceof GeboGoogleOauth2SecretContent google ? google.getToken()
						: secret instanceof GeboCustomSecretContent custom ? custom.getContent() : null;
		if (value == null || value.isBlank()) {
			throw new IllegalStateException("the secret of the web service is empty");
		}
		return value.trim();
	}

	@FunctionalInterface
	private interface TokenSupplier {
		String get() throws Exception;
	}

	private String accessToken(IGHttpAuthenticatedService service, boolean again, TokenSupplier asked) throws Exception {
		final String key = String.join("\n", String.valueOf(service.getAuthenticationType()), service.getSecretCode(),
				String.valueOf(service.getOauth2TokenUrl()), String.valueOf(service.getOauth2Scopes()));
		final Token kept = again ? null : tokens.get(key);
		if (kept != null && kept.until() > System.currentTimeMillis()) {
			return kept.value();
		}
		final String value = asked.get();
		if (value == null || value.isBlank()) {
			throw new IllegalStateException("the server of the access tokens gave none");
		}
		tokens.put(key, new Token(value, System.currentTimeMillis() + settings.getAccessTokenTtlSeconds() * 1000l));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("A new access token for the web service " + service.getCode());
		}
		return value;
	}

	private static String googleToken(GeboGoogleJsonSecretContent secret, IGHttpAuthenticatedService service)
			throws IOException {
		final String asked = blankToNull(service.getOauth2Scopes());
		final List<String> scopes = asked != null ? Arrays.asList(asked.split("[\\s,]+")) : List.of(GOOGLE_SCOPE);
		GoogleCredentials credentials = ServiceAccountCredentials
				.fromStream(new ByteArrayInputStream(secret.getJsonContent().getBytes(StandardCharsets.UTF_8)))
				.createScoped(scopes);
		if (blankToNull(secret.getDelegatedUser()) != null) {
			credentials = credentials.createDelegated(secret.getDelegatedUser().trim());
		}
		credentials.refresh();
		return credentials.getAccessToken().getTokenValue();
	}

	/** Signs the request as it is: nothing of it can change afterwards. */
	private static void sign(OpenApiRequest request, GeboAwsConnectionCredentials keys, IGHttpAuthenticatedService service) {
		final URI uri = request.uri();
		final SdkHttpRequest.Builder unsigned = SdkHttpRequest.builder()
				.method(SdkHttpMethod.fromValue(request.method())).uri(uri);
		request.headers().forEach(unsigned::putHeader);
		final SignedRequest signed = AwsV4HttpSigner.create().sign(x -> x
				.identity(AwsCredentialsIdentity.create(keys.getAccessKeyId(), keys.getSecretAccessKey()))
				.request(unsigned.build())
				.payload(request.body() != null ? ContentStreamProvider.fromByteArray(request.body()) : null)
				.putProperty(AwsV4HttpSigner.SERVICE_SIGNING_NAME,
						blankToNull(service.getAwsServiceName()) != null ? service.getAwsServiceName().trim()
								: AWS_API_GATEWAY)
				.putProperty(AwsV4HttpSigner.REGION_NAME, keys.getRegion().getCode()));
		signed.request().headers().forEach((name, values) -> {
			// the host is written by the HTTP client, the same as the one signed
			if (!"host".equalsIgnoreCase(name)) {
				request.header(name, String.join(",", values));
			}
		});
	}

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
