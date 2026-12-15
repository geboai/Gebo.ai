/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.model.oauth2.GOauth2TokenSession;
import ai.gebo.security.model.oauth2.GOauth2TokenSession.DeliveredToken;
import ai.gebo.security.model.oauth2.Oauth2AuthorizationGrantType;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2TokenSessionRepository;
import ai.gebo.security.services.IGOauth2ConfigurationService;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.Oauth2TokenNotDeliverableException;
import ai.gebo.security.services.impl.GOauth2TokenSessionService;
import ai.gebo.security.services.impl.GOauth2TokenSessionService.ProviderTokens;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import ai.gebo.security.sessions.model.GUserSession;
import ai.gebo.security.sessions.repository.GUserSessionRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The session of a single sign-on login on the provider's own tokens, against a
 * real Keycloak: the tokens are issued and renewed by Keycloak, verified by the
 * API as it verifies any request, and the session is kept by the sessions store.
 *
 * <p>
 * The login itself (the browser's round trip through the provider) is not driven
 * here: the tokens it would obtain are asked of Keycloak directly, for the same
 * client and the same person, and handed to the service the login hands them to.
 * </p>
 *
 * <p>
 * The login configuration lists no accepted audience: it accepts the tokens of
 * its own client only, and that is checked with a token of another client of the
 * same realm.
 * </p>
 */
public class Oauth2ProviderTokenSessionIntegrationTest extends AbstractMongoOnlyBaseIntegrationTest {

	private static final int HTTP_PORT = 8080;
	private static final String REALM = "gebo-test";
	private static final String CLIENT_ID = "gebo-ai";
	private static final String CLIENT_SECRET = "gebo-ai-test-only-secret";
	private static final String OTHER_CLIENT_ID = "hr-portal";
	private static final String OTHER_CLIENT_SECRET = "hr-portal-test-only-secret";
	private static final String PERSON = "anna";
	private static final String PERSON_PASSWORD = "anna-test-only-password";
	private static final String PERSON_EMAIL = "anna.bianchi@gebo-test.example";
	/** The realm's access tokens, and with them its ID tokens, live this long. */
	private static final long TOKEN_LIFE_SECONDS = 30;

	private static final String MY_CHATS = "/api/users/GeboUserChatsController/getMyChats";
	private static final String RENEW = "/api/users/TokenRenewController/renew";
	private static final String LOGOUT = "/api/users/SessionController/logout";

	static final GenericContainer<?> KEYCLOAK = new GenericContainer<>(
			DockerImageName.parse("quay.io/keycloak/keycloak:26.0"))
			.withExposedPorts(HTTP_PORT).withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", "admin")
			.withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", "admin-test-only-password")
			.withCopyFileToContainer(MountableFile.forClasspathResource("KEYCLOAK-IT/gebo-test-realm.json"),
					"/opt/keycloak/data/import/gebo-test-realm.json")
			.withCommand("start-dev", "--import-realm").withStartupAttempts(2)
			.waitingFor(Wait.forHttp("/realms/" + REALM + "/.well-known/openid-configuration").forPort(HTTP_PORT)
					.withStartupTimeout(Duration.ofMinutes(4)));

	@BeforeAll
	static void startKeycloak() {
		KEYCLOAK.start();
	}

	@AfterAll
	static void stopKeycloak() {
		KEYCLOAK.stop();
	}

	@Autowired
	private WebApplicationContext context;
	@Autowired
	private FilterChainProxy securityFilters;
	@Autowired
	private IGOauth2ConfigurationService oauth2Configurations;
	@Autowired
	private IGOauth2RuntimeConfigurationDao oauth2ConfigurationsDao;
	@Autowired
	private IGUsersAdminService usersAdminService;
	@Autowired
	private GOauth2TokenSessionService tokenSessions;
	@Autowired
	private Oauth2TokenSessionRepository tokenSessionsRepository;
	@Autowired
	private GUserSessionRepository userSessions;
	/** A mapper of its own: the test context has no ObjectMapper bean. */
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final HttpClient http = HttpClient.newHttpClient();

	private static String keycloakUrl() {
		return "http://" + KEYCLOAK.getHost() + ":" + KEYCLOAK.getMappedPort(HTTP_PORT);
	}

	/** What Keycloak issues to a client for the person: access, ID and refresh token. */
	private ProviderTokens tokensFromKeycloak(String clientId, String clientSecret) throws Exception {
		Map<String, String> form = new LinkedHashMap<>();
		form.put("grant_type", "password");
		form.put("client_id", clientId);
		form.put("client_secret", clientSecret);
		form.put("username", PERSON);
		form.put("password", PERSON_PASSWORD);
		form.put("scope", "openid profile email");
		StringBuilder body = new StringBuilder();
		for (Map.Entry<String, String> entry : form.entrySet()) {
			body.append(body.length() > 0 ? "&" : "").append(entry.getKey()).append('=')
					.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
		}
		HttpResponse<String> response = http.send(HttpRequest
				.newBuilder(URI.create(keycloakUrl() + "/realms/" + REALM + "/protocol/openid-connect/token"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(body.toString())).build(),
				HttpResponse.BodyHandlers.ofString());
		assertEquals(200, response.statusCode(), "Keycloak issues tokens to " + clientId + ": " + response.body());
		JsonNode json = objectMapper.readTree(response.body());
		Instant now = Instant.now();
		Instant expiry = now.plusSeconds(json.path("expires_in").asLong());
		return new ProviderTokens(json.path("access_token").asString(), now, expiry, json.path("id_token").asString(),
				now, expiry, json.path("refresh_token").asString());
	}

	/** Asks Keycloak for new tokens with a refresh token, as the client of this installation: the HTTP status. */
	private int refreshAtKeycloak(String refreshToken) throws Exception {
		String body = "grant_type=refresh_token&client_id=" + CLIENT_ID + "&client_secret=" + CLIENT_SECRET
				+ "&refresh_token=" + URLEncoder.encode(refreshToken, StandardCharsets.UTF_8);
		return http.send(HttpRequest
				.newBuilder(URI.create(keycloakUrl() + "/realms/" + REALM + "/protocol/openid-connect/token"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString())
				.statusCode();
	}

	/** A login configuration of the realm as an administrator saves it: no accepted audience listed. */
	private Oauth2RuntimeConfiguration loginConfiguration() throws Exception {
		GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId(CLIENT_ID);
		client.setSecret(CLIENT_SECRET);
		LinkedHashMap<String, String> attributes = new LinkedHashMap<>();
		attributes.put("serverUrl", keycloakUrl());
		attributes.put("realm", REALM);
		client.setCustomAttributes(attributes);
		String registrationId = oauth2Configurations.insertOauth2Configuration(AuthProvider.keycloak, client,
				Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC, Oauth2AuthorizationGrantType.AUTHORIZATION_CODE,
				Oauth2ConfigurationType.AUTHENTICATION, "Keycloak of the provider token test", null, null);
		Oauth2RuntimeConfiguration configuration = oauth2ConfigurationsDao.findByCode(registrationId);
		assertNotNull(configuration, "The login configuration is stored");
		assertTrue(configuration.getResourceServerAudiences() == null
				|| configuration.getResourceServerAudiences().isEmpty(), "It lists no accepted audience");
		return configuration;
	}

	/** The Gebo.ai user the person is, by e-mail, as the login would find them. */
	private void theUserOfThePerson() {
		if (usersAdminService.findUserByUsername(PERSON_EMAIL) != null) {
			return;
		}
		EditableUser user = new EditableUser();
		user.setUsername(PERSON_EMAIL);
		user.setEmail(PERSON_EMAIL);
		user.setName("Anna");
		user.setSourname("Bianchi");
		user.setRoles(List.of("USER"));
		user.setDisabled(false);
		user.setAuthProvider(AuthProvider.keycloak);
		usersAdminService.insertUser(user, null);
	}

	private MockMvc mvc() {
		return MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilters).build();
	}

	/** A request of the browser: the token with the headers the login left with it. */
	private static MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, SecurityHeaderData header,
			String token) {
		return request.header("Authorization", "Bearer " + token).header("X-AuthType", header.getAuthType().name())
				.header("X-Authprovider-id", header.getAuthProviderId())
				.header("X-tenant-id", header.getAuthTenantId());
	}

	private int status(MockMvc mvc, SecurityHeaderData header, String token) throws Exception {
		return mvc.perform(as(get(MY_CHATS), header, token)).andReturn().getResponse().getStatus();
	}

	private String renew(MockMvc mvc, SecurityHeaderData header, String token) throws Exception {
		MockHttpServletResponse response = mvc.perform(as(get(RENEW), header, token)).andReturn().getResponse();
		assertEquals(200, response.getStatus(), response.getContentAsString());
		JsonNode renewed = objectMapper.readTree(response.getContentAsString());
		assertEquals("OAUTH2", renewed.path("authType").asString());
		assertEquals(header.getAuthProviderId(), renewed.path("authProviderId").asString());
		return renewed.path("token").asString();
	}

	private static JsonNode claims(ObjectMapper mapper, String token) throws Exception {
		return mapper.readTree(java.util.Base64.getUrlDecoder().decode(token.split("\\.")[1]));
	}

	@Test
	public void testTheSessionOfALoginLivesOnTheProvidersTokensAndIsRenewedByTheProvider() throws Exception {
		Oauth2RuntimeConfiguration configuration = loginConfiguration();
		theUserOfThePerson();
		MockMvc mvc = mvc();

		// ---- the login: Keycloak's access token is one the API verifies, it is the one handed out
		ProviderTokens issued = tokensFromKeycloak(CLIENT_ID, CLIENT_SECRET);
		SecurityHeaderData header = tokenSessions.open(configuration, PERSON_EMAIL, PERSON_EMAIL, issued);
		String accessToken = header.getToken();
		assertEquals(issued.accessToken(), accessToken, "The browser presents Keycloak's access token");
		assertEquals(XAuthType.OAUTH2, header.getAuthType());
		assertEquals(configuration.getRegistrationId(), header.getAuthProviderId());
		assertEquals(CLIENT_ID, claims(objectMapper, accessToken).path("azp").asString(),
				"The token names this installation's client as the party it was issued to");

		// a second login of the same person, whose access token is not one the API can
		// verify (as Google's, as Entra's without an API scope): the ID token is handed out
		ProviderTokens issuedAgain = tokensFromKeycloak(CLIENT_ID, CLIENT_SECRET);
		SecurityHeaderData idHeader = tokenSessions.open(configuration, PERSON_EMAIL, PERSON_EMAIL,
				new ProviderTokens("an-opaque-access-token", issuedAgain.accessTokenIssuedAt(),
						issuedAgain.accessTokenExpiresAt(), issuedAgain.idToken(), issuedAgain.idTokenIssuedAt(),
						issuedAgain.idTokenExpiresAt(), issuedAgain.refreshToken()));
		String idToken = idHeader.getToken();
		assertEquals(issuedAgain.idToken(), idToken, "The browser presents Keycloak's ID token");

		// ---- the API accepts both, each a session of its own, of the Gebo.ai user
		assertEquals(200, status(mvc, header, accessToken), "The access token authenticates");
		assertEquals(200, status(mvc, idHeader, idToken), "The ID token authenticates");
		String sessionId = tokenSessions.sessionIdOfToken(LocalJwtTokenProvider.tokenHash(accessToken));
		String idSessionId = tokenSessions.sessionIdOfToken(LocalJwtTokenProvider.tokenHash(idToken));
		assertNotNull(sessionId);
		assertNotNull(idSessionId);
		assertNotEquals(sessionId, idSessionId, "Two logins are two sessions");
		GUserSession listed = userSessions.findById(sessionId).orElse(null);
		assertNotNull(listed, "The sessions store lists the session under the id of the login, not of the token");
		assertEquals(PERSON_EMAIL, listed.getUsername());
		assertEquals(GUserSession.Kind.OAUTH2, listed.getKind());
		assertNull(userSessions.findById(LocalJwtTokenProvider.tokenHash(accessToken)).orElse(null),
				"No session is listed under the token itself");
		GOauth2TokenSession stored = tokenSessionsRepository.findById(sessionId).orElseThrow();
		assertEquals(DeliveredToken.ACCESS_TOKEN, stored.getDeliveredToken());
		assertNotEquals(issued.refreshToken(), stored.getRefreshToken(), "The refresh token is not kept in clear");
		assertNotEquals(accessToken, stored.getCurrentToken(), "The token is not kept in clear");
		assertEquals(DeliveredToken.ID_TOKEN, tokenSessionsRepository.findById(idSessionId).orElseThrow()
				.getDeliveredToken());

		// ---- a token Keycloak issued to another application of the realm is refused:
		// the configuration lists no audience, so it accepts its own client only
		ProviderTokens ofAnotherApplication = tokensFromKeycloak(OTHER_CLIENT_ID, OTHER_CLIENT_SECRET);
		assertEquals(401, status(mvc, header, ofAnotherApplication.accessToken()),
				"The access token of another client of the realm is refused");
		assertEquals(401, status(mvc, header, ofAnotherApplication.idToken()),
				"The ID token of another client of the realm is refused");
		assertThrows(Oauth2TokenNotDeliverableException.class,
				() -> tokenSessions.open(configuration, PERSON_EMAIL, PERSON_EMAIL, ofAnotherApplication),
				"A login that ends with tokens of another client is refused");

		// ---- far from its end, the token is not renewed
		assertEquals(accessToken, renew(mvc, header, accessToken), "A token with life ahead comes back as it is");

		// ---- close to its end (half its life), Keycloak is asked for a new one
		long windowSeconds = TOKEN_LIFE_SECONDS / 2;
		long expiresAt = claims(objectMapper, accessToken).path("exp").asLong();
		// the second login is a moment younger: both are waited into their window
		long idTokenExpiresAt = claims(objectMapper, idToken).path("exp").asLong();
		long waitMillis = (Math.max(expiresAt, idTokenExpiresAt) - windowSeconds + 1) * 1000L
				- System.currentTimeMillis();
		if (waitMillis > 0) {
			Thread.sleep(waitMillis);
		}
		String renewedAccessToken = renew(mvc, header, accessToken);
		assertNotEquals(accessToken, renewedAccessToken, "Keycloak issued a new access token");
		assertTrue(claims(objectMapper, renewedAccessToken).path("exp").asLong() > expiresAt,
				"The new token outlives the one it replaces");
		assertEquals(200, status(mvc, header, renewedAccessToken), "The new token authenticates");
		assertEquals(sessionId, tokenSessions.sessionIdOfToken(LocalJwtTokenProvider.tokenHash(renewedAccessToken)),
				"The new token is of the same session");
		assertEquals(renewedAccessToken, renew(mvc, header, accessToken),
				"Another tab still holding the replaced token is given the current one, not a third");
		stored = tokenSessionsRepository.findById(sessionId).orElseThrow();
		assertEquals(2, stored.getTokens().size(), "The replaced token is left to expire");
		assertNotNull(stored.getLastRenewed());

		String renewedIdToken = renew(mvc, idHeader, idToken);
		assertNotEquals(idToken, renewedIdToken, "Keycloak issued a new ID token");
		assertEquals(CLIENT_ID, claims(objectMapper, renewedIdToken).path("aud").asString());
		assertEquals(200, status(mvc, idHeader, renewedIdToken), "The new ID token authenticates");
		assertEquals(idSessionId, tokenSessions.sessionIdOfToken(LocalJwtTokenProvider.tokenHash(renewedIdToken)));

		// ---- the logout ends the session: every token of it is refused, the other session goes on
		MockHttpServletResponse logout = mvc.perform(as(post(LOGOUT), header, renewedAccessToken)).andReturn()
				.getResponse();
		assertEquals(200, logout.getStatus(), logout.getContentAsString());
		assertEquals("true", logout.getContentAsString());
		assertEquals(401, status(mvc, header, renewedAccessToken), "The token of a logged out session is refused");
		if (System.currentTimeMillis() < (expiresAt - 2) * 1000L) {
			assertEquals(401, status(mvc, header, accessToken),
					"The token it was renewed from is refused too, though Keycloak would still vouch for it");
		}
		assertEquals(200, status(mvc, idHeader, renewedIdToken), "The other session of the person goes on");

		// ---- what the login obtained from Keycloak is given up: the refresh token is
		// forgotten here, the list of its tokens stays to refuse them. Keycloak is not asked
		// to revoke it: its revocation endpoint would end the person's other session too
		stored = tokenSessionsRepository.findById(sessionId).orElseThrow();
		assertNotNull(stored.getClosed(), "The session of the login is ended");
		assertNull(stored.getRefreshToken(), "Its refresh token is forgotten");
		assertNull(stored.getCurrentToken(), "Its token is forgotten");
		assertEquals(2, stored.getTokens().size());
		assertEquals(200, refreshAtKeycloak(issuedAgain.refreshToken()),
				"Keycloak still renews the other session of the person");
		GOauth2TokenSession other = tokenSessionsRepository.findById(idSessionId).orElseThrow();
		assertNull(other.getClosed());
		assertNotNull(other.getRefreshToken());
	}
}
