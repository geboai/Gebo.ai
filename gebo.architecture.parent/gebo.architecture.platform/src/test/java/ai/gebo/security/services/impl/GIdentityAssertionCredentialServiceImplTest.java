/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGExternalTokenSessionDirectory;
import ai.gebo.security.services.IGIdentityAssertionCredentialService.Credential;
import ai.gebo.security.services.IGIdentityAssertionCredentialService.Target;
import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService.AuthorizationServerMetadata;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.PersonAllowedCall;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;
import ai.gebo.security.services.impl.GOauth2TokenSessionService.SessionIdToken;
import io.micrometer.observation.ObservationRegistry;

/**
 * The identity assertion authorization grant flow against a local HTTP server
 * that plays the identity provider (request 1) and the authorization server of
 * the target (its metadata and request 2): what each request carries, what is
 * kept, and what each refusal becomes.
 */
class GIdentityAssertionCredentialServiceImplTest {
	private static final String LOGIN = "janssen-company";
	private static final String CLIENT_AT_SERVER = "mcp-server-client";
	private static final String USER = "anna.bianchi@example.com";
	private static final String SESSION = "session-1";
	private static final String PRESENTED = "the-token-the-browser-presents";
	private static final String GRANT_TYPE_ID_JAG = "urn:ietf:params:oauth:token-type:id-jag";

	/** A request the local server received. */
	private record Received(String path, String authorization, Map<String, String> form) {
	}

	/** An answer the local server is told to give. */
	private record Scripted(int status, String json) {
	}

	private HttpServer server;
	private String base;
	private final List<Received> received = new ArrayList<>();
	private final Deque<Scripted> providerAnswers = new ArrayDeque<>();
	private final Deque<Scripted> serverAnswers = new ArrayDeque<>();
	private String metadataIssuer;

	private GOauth2TokenSessionService sessions;
	private Oauth2RuntimeConfiguration clientAtServer;
	private ClientRegistrationRepository registrations;
	private GIdentityAssertionCredentialServiceImpl service;
	private GOauth2AuthorizationServerMetadataServiceImpl metadata;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		base = "http://127.0.0.1:" + server.getAddress().getPort();
		metadataIssuer = base + "/as";
		server.createContext("/idp/token", exchange -> answer(exchange, providerAnswers));
		server.createContext("/as/token", exchange -> answer(exchange, serverAnswers));
		// as Keycloak publishes it: only the OpenID Connect document, under the path of the issuer
		server.createContext("/as/.well-known/openid-configuration", exchange -> {
			received.add(new Received(exchange.getRequestURI().getPath(), null, Map.of()));
			send(exchange, 200, "{\"issuer\":\"" + metadataIssuer + "\",\"token_endpoint\":\"" + base
					+ "/as/token\",\"grant_types_supported\":[\"urn:ietf:params:oauth:grant-type:jwt-bearer\"]}");
		});
		server.createContext("/", exchange -> {
			received.add(new Received(exchange.getRequestURI().getPath(), null, Map.of()));
			send(exchange, 404, "{}");
		});
		server.start();

		sessions = mock(GOauth2TokenSessionService.class);
		when(sessions.idTokenOfPresentedToken(eq(PRESENTED), eq(false)))
				.thenReturn(new SessionIdToken(SESSION, LOGIN, USER, "id-token-1", Instant.now().plusSeconds(3000)));

		registrations = mock(ClientRegistrationRepository.class);
		when(registrations.findByRegistrationId(LOGIN)).thenReturn(loginClient(ClientAuthenticationMethod.CLIENT_SECRET_BASIC));
		ObjectProvider<ClientRegistrationRepository> registrationsProvider = mock(ObjectProvider.class);
		when(registrationsProvider.getIfAvailable()).thenReturn(registrations);

		clientAtServer = new Oauth2RuntimeConfiguration();
		clientAtServer.setRegistrationId(CLIENT_AT_SERVER);
		GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId("client-at-the-server");
		client.setSecret("server-secret");
		clientAtServer.setClient(client);
		clientAtServer.setClientAuthMethod(Oauth2ClientAuthMethod.CLIENT_SECRET_POST);
		Oauth2ProviderConfig atServer = new Oauth2ProviderConfig();
		atServer.setTokenUri(base + "/as/token");
		clientAtServer.setProviderConfig(atServer);
		IGOauth2RuntimeConfigurationDao configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		when(configurations.findByCode(CLIENT_AT_SERVER)).thenReturn(clientAtServer);

		IGExternalTokenSessionDirectory directory = mock(IGExternalTokenSessionDirectory.class);
		when(directory.sessionIdOfToken(LocalJwtTokenProvider.tokenHash(PRESENTED))).thenReturn(SESSION);
		ObjectProvider<IGExternalTokenSessionDirectory> directoryProvider = mock(ObjectProvider.class);
		when(directoryProvider.getIfAvailable()).thenReturn(directory);

		GOauth2TokenEndpointClient http = new GOauth2TokenEndpointClient(ObservationRegistry.NOOP);
		service = new GIdentityAssertionCredentialServiceImpl(
				new GIdentityAssertionGrantSourceImpl(sessions, registrationsProvider, http), configurations, http,
				directoryProvider);
		metadata = new GOauth2AuthorizationServerMetadataServiceImpl(http);
		presenting(PRESENTED);
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
		server.stop(0);
	}

	private ClientRegistration loginClient(ClientAuthenticationMethod method) {
		return ClientRegistration.withRegistrationId(LOGIN).clientId("login-client").clientSecret("login secret/+")
				.clientAuthenticationMethod(method).authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.redirectUri("{baseUrl}/login/oauth2/code/{registrationId}").authorizationUri(base + "/idp/authorize")
				.tokenUri(base + "/idp/token").build();
	}

	private static void presenting(String token) {
		Jwt jwt = Jwt.withTokenValue(token).header("alg", "RS256").subject(USER).build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of(), USER));
	}

	private void answer(HttpExchange exchange, Deque<Scripted> scripted) throws IOException {
		String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		Map<String, String> form = new LinkedHashMap<>();
		for (String pair : body.split("&")) {
			int equals = pair.indexOf('=');
			if (equals > 0) {
				form.put(URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8),
						URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8));
			}
		}
		received.add(new Received(exchange.getRequestURI().getPath(),
				exchange.getRequestHeaders().getFirst("Authorization"), form));
		Scripted next = scripted.isEmpty() ? new Scripted(500, "{\"error\":\"nothing scripted\"}") : scripted.poll();
		send(exchange, next.status(), next.json());
	}

	private static void send(HttpExchange exchange, int status, String json) throws IOException {
		byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, bytes.length);
		exchange.getResponseBody().write(bytes);
		exchange.close();
	}

	private void theProviderIssues(String grant) {
		providerAnswers.add(new Scripted(200, "{\"access_token\":\"" + grant + "\",\"issued_token_type\":\""
				+ GRANT_TYPE_ID_JAG + "\",\"token_type\":\"N_A\"}"));
	}

	private void theServerIssues(String accessToken, long expiresIn) {
		serverAnswers.add(new Scripted(200, "{\"access_token\":\"" + accessToken
				+ "\",\"token_type\":\"Bearer\",\"expires_in\":" + expiresIn + ",\"scope\":\"mcp:tools\"}"));
	}

	private static Scripted refusal(int status, String code, String description) {
		return new Scripted(status, "{\"error\":\"" + code + "\",\"error_description\":\"" + description + "\"}");
	}

	private Target target(String connection) {
		return new Target(connection, LOGIN, CLIENT_AT_SERVER, metadataIssuer, "https://mcp.example.com/mcp",
				"mcp:tools");
	}

	private List<Received> requestsTo(String path) {
		return received.stream().filter(request -> request.path().equals(path)).toList();
	}

	private IdentityAssertionGrantException refused(Target target) {
		return catchThrowableOfType(() -> service.forCurrentRequest(target, false),
				IdentityAssertionGrantException.class);
	}

	// ------------------------------------------------------------------- the flow

	@Test
	void theIdTokenBecomesAGrantAtTheProviderAndTheGrantAnAccessTokenAtTheServer() throws Exception {
		theProviderIssues("the-grant");
		theServerIssues("access-for-the-server", 300);

		Credential credential = service.forCurrentRequest(target("crm"), false);

		assertThat(credential.accessToken()).isEqualTo("access-for-the-server");
		assertThat(credential.sessionId()).isEqualTo(SESSION);
		assertThat(credential.username()).isEqualTo(USER);
		assertThat(credential.scope()).isEqualTo("mcp:tools");
		assertThat(credential.expiresAt()).isBetween(Instant.now().plusSeconds(280), Instant.now().plusSeconds(310));
		assertThat(credential.toString()).doesNotContain("access-for-the-server");

		Received request1 = requestsTo("/idp/token").get(0);
		assertThat(request1.form()).containsEntry("grant_type", "urn:ietf:params:oauth:grant-type:token-exchange")
				.containsEntry("requested_token_type", GRANT_TYPE_ID_JAG).containsEntry("subject_token", "id-token-1")
				.containsEntry("subject_token_type", "urn:ietf:params:oauth:token-type:id_token")
				.containsEntry("audience", metadataIssuer).containsEntry("resource", "https://mcp.example.com/mcp")
				.containsEntry("scope", "mcp:tools").doesNotContainKeys("client_id", "client_secret");
		// the client of the login, with HTTP Basic, id and secret form-encoded first
		assertThat(new String(Base64.getDecoder().decode(request1.authorization().substring("Basic ".length())),
				StandardCharsets.UTF_8)).isEqualTo("login-client:login+secret%2F%2B");

		Received request2 = requestsTo("/as/token").get(0);
		assertThat(request2.form()).containsEntry("grant_type", "urn:ietf:params:oauth:grant-type:jwt-bearer")
				.containsEntry("assertion", "the-grant").containsEntry("scope", "mcp:tools")
				.containsEntry("client_id", "client-at-the-server").containsEntry("client_secret", "server-secret");
		assertThat(request2.authorization()).isNull();
		// the flow reads no document of the server: request 2 goes where the configuration says
		assertThat(received.stream().map(Received::path).filter(path -> path.contains(".well-known")).toList())
				.isEmpty();
	}

	@Test
	void theClientSecretGoesOnlyToTheTokenAddressOfItsOwnConfiguration() {
		clientAtServer.getProviderConfig().setTokenUri(null);
		theProviderIssues("the-grant");

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getStep()).isEqualTo(Step.REDEMPTION);
		assertThat(e.getReason()).isEqualTo(Reason.CONFIGURATION);
		assertThat(requestsTo("/as/token")).isEmpty();
	}

	@Test
	void theMetadataOfAServerIsReadAtTheAddressesOfItsIssuerInOrder() throws Exception {
		AuthorizationServerMetadata read = metadata.metadataOf(base + "/as", true);

		assertThat(read.tokenEndpoint()).isEqualTo(base + "/as/token");
		assertThat(read.listsJwtBearerGrant()).isTrue();
		assertThat(read.listsIdentityAssertionGrantProfile()).isFalse();
		assertThat(received.stream().map(Received::path).toList()).containsExactly(
				"/.well-known/oauth-authorization-server/as", "/.well-known/openid-configuration/as",
				"/as/.well-known/openid-configuration");
		// kept: asked again, it is not read again; asked fresh, it is
		metadata.metadataOf(base + "/as", false);
		assertThat(received).hasSize(3);
		metadata.metadataOf(base + "/as", true);
		assertThat(received).hasSize(6);
	}

	@Test
	void theClientAtTheServerAuthenticatesWithBasicWhenItsConfigurationSaysSo() throws Exception {
		clientAtServer.setClientAuthMethod(Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC);
		theProviderIssues("the-grant");
		theServerIssues("access-1", 300);

		service.forCurrentRequest(target("crm"), false);

		Received request2 = requestsTo("/as/token").get(0);
		assertThat(request2.authorization()).startsWith("Basic ");
		assertThat(request2.form()).doesNotContainKeys("client_id", "client_secret");
	}

	@Test
	void theClientOfTheLoginAuthenticatesInTheFormWhenItsRegistrationSaysSo() throws Exception {
		when(registrations.findByRegistrationId(LOGIN))
				.thenReturn(loginClient(ClientAuthenticationMethod.CLIENT_SECRET_POST));
		theProviderIssues("the-grant");
		theServerIssues("access-1", 300);

		service.forCurrentRequest(target("crm"), false);

		Received request1 = requestsTo("/idp/token").get(0);
		assertThat(request1.authorization()).isNull();
		assertThat(request1.form()).containsEntry("client_id", "login-client").containsEntry("client_secret",
				"login secret/+");
	}

	@Test
	void aClientThatDoesNotAuthenticateWithItsSecretIsAConfigurationToCorrect() {
		clientAtServer.setClientAuthMethod(Oauth2ClientAuthMethod.PRIVATE_KEY_JWT);
		theProviderIssues("the-grant");

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getStep()).isEqualTo(Step.REDEMPTION);
		assertThat(e.getReason()).isEqualTo(Reason.CONFIGURATION);
		assertThat(requestsTo("/as/token")).isEmpty();
	}

	// ------------------------------------------------------------------- the application itself

	/** With no person: the client of the target asks its own token, where its configuration says. */
	@Test
	void theApplicationAsksItsOwnTokenWithTheClientOfTheTargetAndNoPerson() throws Exception {
		SecurityContextHolder.clearContext();
		theServerIssues("access-of-the-application", 300);

		Credential credential = service.forApplication(target("crm"), false);

		assertThat(credential.accessToken()).isEqualTo("access-of-the-application");
		assertThat(credential.sessionId()).isNull();
		assertThat(credential.username()).isNull();
		assertThat(credential.ownerSession()).isFalse();
		assertThat(credential.expiresAt()).isBetween(Instant.now().plusSeconds(280), Instant.now().plusSeconds(310));
		Received request = requestsTo("/as/token").get(0);
		assertThat(request.form()).containsEntry("grant_type", "client_credentials")
				.containsEntry("scope", "mcp:tools").containsEntry("resource", "https://mcp.example.com/mcp")
				.containsEntry("client_id", "client-at-the-server").containsEntry("client_secret", "server-secret")
				.doesNotContainKeys("assertion", "subject_token");
		// no grant is asked of the identity provider, and no session is read
		assertThat(requestsTo("/idp/token")).isEmpty();
		verify(sessions, never()).idTokenOfPresentedToken(any(), anyBoolean());
	}

	@Test
	void theTokenOfTheApplicationIsKeptApartFromTheOnesOfThePeople() throws Exception {
		theProviderIssues("grant-1");
		theServerIssues("access-of-the-person", 300);
		theServerIssues("access-of-the-application-1", 300);
		theServerIssues("access-of-the-application-2", 300);
		theServerIssues("access-of-the-application-3", 300);

		// the person first: what is kept for them is not what the application is given
		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-of-the-person");
		assertThat(service.forApplication(target("crm"), false).accessToken())
				.isEqualTo("access-of-the-application-1");
		// and the other way round, each from what is kept
		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-of-the-person");
		assertThat(service.forApplication(target("crm"), false).accessToken())
				.isEqualTo("access-of-the-application-1");
		assertThat(requestsTo("/as/token")).hasSize(2);
		// the check asks now; a refused one is dropped, and the person's stays
		assertThat(service.forApplication(target("crm"), true).accessToken())
				.isEqualTo("access-of-the-application-2");
		service.forgetApplication(target("crm"));
		assertThat(service.forApplication(target("crm"), false).accessToken())
				.isEqualTo("access-of-the-application-3");
		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-of-the-person");
		// dropping the person's does not drop the application's
		service.forget(target("crm"), SESSION);
		assertThat(service.forApplication(target("crm"), false).accessToken())
				.isEqualTo("access-of-the-application-3");
	}

	@Test
	void aRefusalToTheApplicationKeepsItsCodeAndIsNotTriedAgain() {
		serverAnswers.add(refusal(400, "unauthorized_client", "Client not enabled for the grant"));

		IdentityAssertionGrantException e = catchThrowableOfType(() -> service.forApplication(target("crm"), false),
				IdentityAssertionGrantException.class);

		assertThat(e.getStep()).isEqualTo(Step.APPLICATION);
		assertThat(e.getReason()).isEqualTo(Reason.REFUSED);
		assertThat(e.getCode()).isEqualTo("unauthorized_client");
		assertThat(e.getDescription()).isEqualTo("Client not enabled for the grant");
		assertThat(requestsTo("/as/token")).hasSize(1);
	}

	@Test
	void theSecretOfTheApplicationGoesOnlyToTheTokenAddressOfItsOwnConfiguration() {
		clientAtServer.getProviderConfig().setTokenUri(null);

		IdentityAssertionGrantException e = catchThrowableOfType(() -> service.forApplication(target("crm"), false),
				IdentityAssertionGrantException.class);

		assertThat(e.getStep()).isEqualTo(Step.APPLICATION);
		assertThat(e.getReason()).isEqualTo(Reason.CONFIGURATION);
		assertThat(received).isEmpty();
	}

	// ------------------------------------------------------------------- what is kept

	@Test
	void theAccessTokenIsKeptForTheSessionAndTheConnectionAndAskedAnewWhenAskedFresh() throws Exception {
		theProviderIssues("grant-1");
		theServerIssues("access-1", 300);
		theProviderIssues("grant-2");
		theServerIssues("access-2", 300);
		theProviderIssues("grant-3");
		theServerIssues("access-3", 300);

		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-1");
		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-1");
		assertThat(requestsTo("/idp/token")).hasSize(1);
		// another connection has a token of its own
		assertThat(service.forCurrentRequest(target("erp"), false).accessToken()).isEqualTo("access-2");
		// the check of a connection asks the servers at that moment
		assertThat(service.forCurrentRequest(target("crm"), true).accessToken()).isEqualTo("access-3");
		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-3");
		assertThat(requestsTo("/as/token")).hasSize(3);
	}

	@Test
	void aTokenTheTargetRefusedIsDroppedAndTheNextIsAskedAnew() throws Exception {
		theProviderIssues("grant-1");
		theServerIssues("access-1", 300);
		theProviderIssues("grant-2");
		theServerIssues("access-2", 300);
		service.forCurrentRequest(target("crm"), false);

		service.forget(target("crm"), SESSION);

		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-2");
	}

	@Test
	void aTokenAtItsEndIsNotGivenAgain() throws Exception {
		theProviderIssues("grant-1");
		theServerIssues("access-1", 20);
		theProviderIssues("grant-2");
		theServerIssues("access-2", 300);

		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-1");
		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-2");
	}

	// ------------------------------------------------------------------- refusals

	@Test
	void aRequestThatPresentsNoSingleSignOnTokenAsksNoServer() {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(USER, "a-local-jwt", List.of()));

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getStep()).isEqualTo(Step.SESSION);
		assertThat(e.getReason()).isEqualTo(Reason.NOT_A_SINGLE_SIGN_ON_SESSION);
		assertThat(received).isEmpty();
	}

	@Test
	void aTokenThatWasNotHandedOutByALoginHereAsksNoServer() {
		presenting("a-token-of-somewhere-else");

		assertThat(refused(target("crm")).getReason()).isEqualTo(Reason.NOT_A_SINGLE_SIGN_ON_SESSION);
		assertThat(received).isEmpty();
	}

	@Test
	void aSessionOfAnotherLoginConfigurationIsToldSo() {
		when(sessions.idTokenOfPresentedToken(eq(PRESENTED), eq(false)))
				.thenReturn(new SessionIdToken(SESSION, "google-company", USER, "id-token-1", null));

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getReason()).isEqualTo(Reason.OTHER_LOGIN_CONFIGURATION);
		assertThat(e.getMessage()).contains("google-company").contains(LOGIN);
		assertThat(requestsTo("/idp/token")).isEmpty();
	}

	@Test
	void aSessionWithoutAValidIdTokenIsToldSo() {
		when(sessions.idTokenOfPresentedToken(eq(PRESENTED), eq(false)))
				.thenReturn(new SessionIdToken(SESSION, LOGIN, USER, null, null));

		assertThat(refused(target("crm")).getReason()).isEqualTo(Reason.NO_ID_TOKEN);
		assertThat(requestsTo("/idp/token")).isEmpty();
	}

	@Test
	void whenTheProviderDoesNotTakeTheIdTokenANewOneIsAskedOnce() throws Exception {
		when(sessions.idTokenOfPresentedToken(eq(PRESENTED), eq(true)))
				.thenReturn(new SessionIdToken(SESSION, LOGIN, USER, "id-token-2", Instant.now().plusSeconds(3000)));
		providerAnswers.add(refusal(400, "invalid_request", "subject_token is expired."));
		theProviderIssues("the-grant");
		theServerIssues("access-1", 300);

		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-1");

		assertThat(requestsTo("/idp/token")).extracting(request -> request.form().get("subject_token"))
				.containsExactly("id-token-1", "id-token-2");
	}

	@Test
	void aSecondInvalidRequestOfTheProviderIsTheAnswer() {
		when(sessions.idTokenOfPresentedToken(eq(PRESENTED), eq(true)))
				.thenReturn(new SessionIdToken(SESSION, LOGIN, USER, "id-token-2", Instant.now().plusSeconds(3000)));
		providerAnswers.add(refusal(400, "invalid_request", "subject_token is expired."));
		providerAnswers.add(refusal(400, "invalid_request", "audience is not allowed"));

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getStep()).isEqualTo(Step.GRANT);
		assertThat(e.refusedWith("invalid_request")).isTrue();
		assertThat(e.getDescription()).isEqualTo("audience is not allowed");
		assertThat(requestsTo("/as/token")).isEmpty();
	}

	@Test
	void aRefusalOfTheProviderKeepsItsCodeAndItsDescription() {
		providerAnswers.add(refusal(403, "access_denied", "the policy does not allow this server"));

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getStep()).isEqualTo(Step.GRANT);
		assertThat(e.getReason()).isEqualTo(Reason.REFUSED);
		assertThat(e.getCode()).isEqualTo("access_denied");
		assertThat(e.getDescription()).isEqualTo("the policy does not allow this server");
		assertThat(requestsTo("/idp/token")).hasSize(1);
		assertThat(requestsTo("/as/token")).isEmpty();
	}

	@Test
	void anAnswerOfTheProviderThatIsNotAGrantIsNotPresentedToTheServer() {
		providerAnswers.add(new Scripted(200, "{\"access_token\":\"an-access-token\",\"issued_token_type\":"
				+ "\"urn:ietf:params:oauth:token-type:access_token\",\"token_type\":\"Bearer\"}"));

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getStep()).isEqualTo(Step.GRANT);
		assertThat(e.getReason()).isEqualTo(Reason.UNEXPECTED_ANSWER);
		assertThat(requestsTo("/as/token")).isEmpty();
	}

	@Test
	void whenTheServerDoesNotTakeTheGrantANewGrantIsAskedOnce() throws Exception {
		theProviderIssues("grant-1");
		serverAnswers.add(refusal(400, "invalid_grant", "Token reuse detected"));
		theProviderIssues("grant-2");
		theServerIssues("access-1", 300);

		assertThat(service.forCurrentRequest(target("crm"), false).accessToken()).isEqualTo("access-1");

		assertThat(requestsTo("/as/token")).extracting(request -> request.form().get("assertion"))
				.containsExactly("grant-1", "grant-2");
	}

	@Test
	void aSecondInvalidGrantOfTheServerIsTheAnswerWithItsDescription() {
		theProviderIssues("grant-1");
		serverAnswers.add(refusal(400, "invalid_grant", "User not found"));
		theProviderIssues("grant-2");
		serverAnswers.add(refusal(400, "invalid_grant", "User not found"));

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getStep()).isEqualTo(Step.REDEMPTION);
		assertThat(e.refusedWith("invalid_grant")).isTrue();
		assertThat(e.getDescription()).isEqualTo("User not found");
		assertThat(requestsTo("/as/token")).hasSize(2);
	}

	@Test
	void anotherRefusalOfTheServerIsNotTriedAgain() {
		theProviderIssues("grant-1");
		serverAnswers.add(refusal(400, "invalid_scope", "Invalid scopes: mcp:tools"));

		IdentityAssertionGrantException e = refused(target("crm"));

		assertThat(e.getCode()).isEqualTo("invalid_scope");
		assertThat(requestsTo("/as/token")).hasSize(1);
	}

	@Test
	void metadataThatNamesAnotherIssuerIsNotUsed() {
		metadataIssuer = base + "/another-server";

		IdentityAssertionGrantException e = catchThrowableOfType(() -> metadata.metadataOf(base + "/as", true),
				IdentityAssertionGrantException.class);

		assertThat(e.getReason()).isEqualTo(Reason.UNEXPECTED_ANSWER);
		assertThat(e.getMessage()).contains(base + "/another-server");
	}

	// ------------------------------------------------------------------- the owner

	@Test
	void aCallInTheNameOfAnOwnerTakesTheGrantFromTheirOpenSession() throws Exception {
		SecurityContextHolder.clearContext();
		when(sessions.idTokenOfOwner(USER, LOGIN, false)).thenReturn(
				new SessionIdToken("owner-session", LOGIN, USER, "owner-id-token", Instant.now().plusSeconds(3000)));
		theProviderIssues("grant-1");
		theServerIssues("access-1", 300);

		Credential credential = service.forOwner(USER, target("crm"));

		assertThat(credential.accessToken()).isEqualTo("access-1");
		assertThat(credential.sessionId()).isEqualTo("owner-session");
		assertThat(requestsTo("/idp/token").get(0).form()).containsEntry("subject_token", "owner-id-token");
		verify(sessions).idTokenOfOwner(USER, LOGIN, false);
	}

	@Test
	void anOwnerWithoutAnOpenSessionIsToldSo() {
		when(sessions.idTokenOfOwner(anyString(), anyString(), anyBoolean())).thenReturn(null);

		IdentityAssertionGrantException e = catchThrowableOfType(() -> service.forOwner(USER, target("crm")),
				IdentityAssertionGrantException.class);

		assertThat(e.getStep()).isEqualTo(Step.SESSION);
		assertThat(e.getReason()).isEqualTo(Reason.NO_OPEN_SESSION);
		assertThat(requestsTo("/idp/token")).isEmpty();
	}

	/** An identity rebuilt from the account, as the runs with nobody connected have: no token presented. */
	private static void runningAsTheOwnerWithNobodyConnected() {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(USER, null, List.of()));
	}

	@Test
	void aCallAPersonAllowedRunsFromTheOpenSessionOfTheOwner() throws Exception {
		runningAsTheOwnerWithNobodyConnected();
		when(sessions.idTokenOfOwner(USER, LOGIN, false)).thenReturn(
				new SessionIdToken("owner-session", LOGIN, USER, "owner-id-token", Instant.now().plusSeconds(3000)));
		theProviderIssues("grant-1");
		theServerIssues("access-1", 300);

		Credential credential = PersonAllowedCall.during("an.approver@example.com",
				() -> service.forCurrentRequest(target("crm"), false));

		assertThat(credential.accessToken()).isEqualTo("access-1");
		assertThat(credential.sessionId()).isEqualTo("owner-session");
		assertThat(credential.ownerSession()).isTrue();
		// the mark ends with the call
		assertThat(PersonAllowedCall.current()).isNull();
	}

	@Test
	void aRunWithNobodyConnectedThatNoPersonAllowedGetsNoToken() {
		runningAsTheOwnerWithNobodyConnected();

		assertThat(refused(target("crm")).getReason()).isEqualTo(Reason.NOT_A_SINGLE_SIGN_ON_SESSION);
		assertThat(received).isEmpty();
	}

	@Test
	void aPersonConnectedWithAPasswordIsNotGivenTheirOtherSessionEvenForAnAllowedCall() throws Exception {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(USER, "a-local-jwt", List.of()));

		IdentityAssertionGrantException e = PersonAllowedCall.during(null, () -> refused(target("crm")));

		assertThat(e.getReason()).isEqualTo(Reason.NOT_A_SINGLE_SIGN_ON_SESSION);
		assertThat(received).isEmpty();
	}

	@Test
	void aPresentedSingleSignOnTokenIsUsedAlsoForAnAllowedCall() throws Exception {
		theProviderIssues("grant-1");
		theServerIssues("access-1", 300);

		Credential credential = PersonAllowedCall.during(null, () -> service.forCurrentRequest(target("crm"), false));

		assertThat(credential.sessionId()).isEqualTo(SESSION);
		assertThat(credential.ownerSession()).isFalse();
	}

	// ------------------------------------------------------------------- addresses

	@Test
	void theMetadataOfAnIssuerIsLookedForAtTheAddressesItsIssuerGives() {
		assertThat(GOauth2AuthorizationServerMetadataServiceImpl.addressesOf("https://auth.example.com")).containsExactly(
				"https://auth.example.com/.well-known/oauth-authorization-server",
				"https://auth.example.com/.well-known/openid-configuration");
		assertThat(GOauth2AuthorizationServerMetadataServiceImpl.addressesOf("https://auth.example.com/realms/mcp/"))
				.containsExactly("https://auth.example.com/.well-known/oauth-authorization-server/realms/mcp",
						"https://auth.example.com/.well-known/openid-configuration/realms/mcp",
						"https://auth.example.com/realms/mcp/.well-known/openid-configuration");
	}
}
