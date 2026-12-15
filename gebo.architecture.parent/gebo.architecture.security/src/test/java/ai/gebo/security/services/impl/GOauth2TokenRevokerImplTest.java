/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.services.IGOauth2TokenRevoker.Outcome;

/**
 * The revocation of a refresh token at the provider (RFC 7009): what is sent,
 * with which client authentication, and what each answer of the provider is
 * taken for. The provider is a local HTTP endpoint.
 */
class GOauth2TokenRevokerImplTest {

	private record Received(String method, String contentType, String authorization, String body) {
	}

	private HttpServer provider;
	private int answer = 200;
	private final List<Received> received = new ArrayList<>();
	private ClientRegistrationRepository registrations;
	private GOauth2TokenRevokerImpl revoker;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void startRevocationEndpoint() throws IOException {
		provider = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		provider.createContext("/revoke", exchange -> {
			received.add(new Received(exchange.getRequestMethod(),
					exchange.getRequestHeaders().getFirst("Content-Type"),
					exchange.getRequestHeaders().getFirst("Authorization"),
					new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
			exchange.sendResponseHeaders(answer, -1);
			exchange.close();
		});
		provider.createContext("/elsewhere", exchange -> {
			exchange.getResponseHeaders().add("Location", endpoint());
			exchange.sendResponseHeaders(307, -1);
			exchange.close();
		});
		provider.start();
		registrations = mock(ClientRegistrationRepository.class);
		ObjectProvider<ClientRegistrationRepository> provided = mock(ObjectProvider.class);
		when(provided.getIfAvailable()).thenReturn(registrations);
		revoker = new GOauth2TokenRevokerImpl(provided);
	}

	@AfterEach
	void stopRevocationEndpoint() {
		provider.stop(0);
	}

	private String endpoint() {
		return "http://127.0.0.1:" + provider.getAddress().getPort() + "/revoke";
	}

	private void aConfiguration(String id, ClientAuthenticationMethod method, String secret, String revocationUri) {
		ClientRegistration registration = ClientRegistration.withRegistrationId(id).clientId("gebo ai")
				.clientSecret(secret).clientAuthenticationMethod(method)
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.redirectUri("{baseUrl}/login/oauth2/code/{registrationId}").scope("openid")
				.authorizationUri("https://provider.example/authorize").tokenUri("https://provider.example/token")
				.providerConfigurationMetadata(revocationUri != null
						? Map.of(Oauth2ClientRegistration.REVOCATION_ENDPOINT_METADATA, revocationUri)
						: Map.of())
				.build();
		when(registrations.findByRegistrationId(id)).thenReturn(registration);
	}

	@Test
	void theRefreshTokenIsSentAsRfc7009SaysWithTheClientInTheBasicHeader() {
		aConfiguration("basic", ClientAuthenticationMethod.CLIENT_SECRET_BASIC, "s3cr&t", endpoint());

		assertEquals(Outcome.REVOKED, revoker.revokeRefreshToken("basic", "refresh/1+x"));

		assertEquals(1, received.size());
		Received request = received.get(0);
		assertEquals("POST", request.method());
		assertTrue(request.contentType().startsWith("application/x-www-form-urlencoded"), request.contentType());
		// each part form-encoded before the header, as for the token endpoint
		assertEquals("Basic " + Base64.getEncoder().encodeToString("gebo+ai:s3cr%26t".getBytes(StandardCharsets.UTF_8)),
				request.authorization());
		assertEquals("token=refresh%2F1%2Bx&token_type_hint=refresh_token", request.body());
	}

	@Test
	void aClientThatAuthenticatesInTheFormSendsItsCredentialsThere() {
		aConfiguration("post", ClientAuthenticationMethod.CLIENT_SECRET_POST, "s3cret", endpoint());

		assertEquals(Outcome.REVOKED, revoker.revokeRefreshToken("post", "refresh-1"));

		Received request = received.get(0);
		assertNull(request.authorization());
		assertEquals("token=refresh-1&token_type_hint=refresh_token&client_id=gebo+ai&client_secret=s3cret",
				request.body());
	}

	@Test
	void aPublicClientSendsItsIdOnly() {
		aConfiguration("public", ClientAuthenticationMethod.NONE, null, endpoint());

		assertEquals(Outcome.REVOKED, revoker.revokeRefreshToken("public", "refresh-1"));

		Received request = received.get(0);
		assertNull(request.authorization());
		assertEquals("token=refresh-1&token_type_hint=refresh_token&client_id=gebo+ai", request.body());
	}

	@Test
	void aProviderWithoutARevocationEndpointIsAskedNothing() {
		aConfiguration("none", ClientAuthenticationMethod.CLIENT_SECRET_BASIC, "s3cret", null);
		aConfiguration("unfilled", ClientAuthenticationMethod.CLIENT_SECRET_BASIC, "s3cret",
				"https://{cognitoDomain}.auth.example/oauth2/revoke");
		aConfiguration("not-http", ClientAuthenticationMethod.CLIENT_SECRET_BASIC, "s3cret", "file:///etc/passwd");

		assertEquals(Outcome.NO_ENDPOINT, revoker.revokeRefreshToken("none", "refresh-1"));
		assertEquals(Outcome.NO_ENDPOINT, revoker.revokeRefreshToken("unfilled", "refresh-1"));
		assertEquals(Outcome.NO_ENDPOINT, revoker.revokeRefreshToken("not-http", "refresh-1"));
		assertEquals(Outcome.NO_ENDPOINT, revoker.revokeRefreshToken("none", null));
		assertTrue(received.isEmpty());
	}

	@Test
	void aRefusalOfTheProviderIsAFailureNotAnException() {
		aConfiguration("basic", ClientAuthenticationMethod.CLIENT_SECRET_BASIC, "s3cret", endpoint());
		answer = 400;
		assertEquals(Outcome.FAILED, revoker.revokeRefreshToken("basic", "refresh-1"));
		answer = 503;
		assertEquals(Outcome.FAILED, revoker.revokeRefreshToken("basic", "refresh-1"));
		assertEquals(2, received.size());
	}

	@Test
	void aProviderThatDoesNotAnswerOrAConfigurationThatIsGoneIsAFailure() {
		int port = provider.getAddress().getPort();
		provider.stop(0);
		aConfiguration("down", ClientAuthenticationMethod.CLIENT_SECRET_BASIC, "s3cret",
				"http://127.0.0.1:" + port + "/revoke");

		assertEquals(Outcome.FAILED, revoker.revokeRefreshToken("down", "refresh-1"));
		assertEquals(Outcome.FAILED, revoker.revokeRefreshToken("deleted-configuration", "refresh-1"));
	}

	@Test
	void theTokenIsNotCarriedToAnotherAddressByARedirect() {
		aConfiguration("redirected", ClientAuthenticationMethod.CLIENT_SECRET_BASIC, "s3cret",
				"http://127.0.0.1:" + provider.getAddress().getPort() + "/elsewhere");

		Outcome outcome = revoker.revokeRefreshToken("redirected", "refresh-1");

		assertTrue(received.isEmpty(), "The redirect is not followed");
		assertFalse(outcome == Outcome.NO_ENDPOINT);
	}
}
