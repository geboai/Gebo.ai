/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.oauth2.integration.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import tools.jackson.databind.JsonNode;

import ai.gebo.architecture.integration.tests.AbstractGeboMonolithicMongoOnlyIntegrationTests;
import ai.gebo.architecture.integration.tests.preconditions.RequiresDocker;
import ai.gebo.monolithic.app.Main;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.GeboLoginPolicy;
import ai.gebo.security.model.User;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2AuthorizationGrantType;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2LoginConfigurationInfo;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2ConfigurationService;
import ai.gebo.security.services.IGOauth2UserSyncServiceConditionedImplementationProvider;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.GOauth2LoginPolicyEnforcer;

/**
 * Which Gebo.ai user a person's Keycloak token is, on an API call: the bearer token
 * path of the application against a real Keycloak.
 *
 * <p>
 * Keycloak runs in a container with two realms, and each realm has its login
 * configuration here: one matches its users by e-mail (nothing set, the default),
 * the other by login name. Every token is asked to Keycloak with a password grant
 * and presented as a client does, {@code Authorization: Bearer} on a request that
 * crosses the application's security filters (MockMvc on the real filter chain). So
 * the token's signature and issuer are checked against Keycloak's own keys, the
 * configuration is found by the issuer, and the converters, the resolver, the
 * provisioner and the user store all take part: nothing of that path is replaced.
 * </p>
 *
 * <p>
 * The login configurations are inserted through the service an administrator's form
 * calls, because the address of the container is known only once it runs. The login
 * policy is set on the configuration bean, which the provisioner reads at every
 * token, and put back after each test.
 * </p>
 *
 * <p>
 * It runs on the MongoDB-only perimeter: none of this needs a vector store server,
 * a graph or a full-text index.
 * </p>
 */
@SpringBootTest(classes = Main.class)
@RequiresDocker
public class Oauth2UserMatchingKeycloakIntegrationTest extends AbstractGeboMonolithicMongoOnlyIntegrationTests {

	private static final String KEYCLOAK_IMAGE = "quay.io/keycloak/keycloak:26.0";
	private static final int KEYCLOAK_PORT = 8080;
	private static final String IMPORT_DIRECTORY = "/opt/keycloak/data/import/";

	// Accounts and secrets of the container this test starts and throws away: they
	// open nothing else.
	private static final String KEYCLOAK_ADMIN = "admin";
	private static final String KEYCLOAK_ADMIN_PASSWORD = "gebo-it-only-admin-password";
	private static final String USER_PASSWORD = "gebo-it-only-user-password";

	/** The realm of the configuration that matches by e-mail. */
	private static final String EMAIL_REALM = "gebo-it-email";
	/** The realm of the configuration that matches by login name. */
	private static final String LOGIN_REALM = "gebo-it-login";

	/** The client of the login configurations: Gebo.ai's own, in both realms. */
	private static final String CONFIGURATION_CLIENT = "gebo-ai";
	private static final String CONFIGURATION_CLIENT_SECRET = "gebo-it-only-client-secret";
	/**
	 * The client the tokens are asked through, with Keycloak's default scopes: its
	 * access tokens carry {@code sub}, {@code email} and {@code preferred_username}.
	 */
	private static final String TOKEN_CLIENT = "gebo-it-client";
	/**
	 * A client whose tokens carry the e-mail in mixed case. Keycloak lower-cases the
	 * e-mail it stores, so the mixed case other providers send comes from a mapper
	 * that writes the claim as it is typed in the realm file.
	 */
	private static final String MIXED_CASE_EMAIL_CLIENT = "gebo-it-mixed-case-email";
	private static final String MIXED_CASE_EMAIL = "Grace.Hopper@Example.ORG";
	/**
	 * A client whose access tokens carry no e-mail, while the user-info endpoint
	 * answers it for them.
	 */
	private static final String EMAIL_IN_USERINFO_ONLY_CLIENT = "gebo-it-email-in-userinfo-only";

	/** The thread the application creates its declared indexes on, by its name. */
	private static final String DECLARED_INDEXES_THREAD = "mongo-declared-indexes";

	/** Any request that needs a user: this one answers who the user is. */
	private static final String ME = "/api/users/ActualUserController/me";

	private static final GenericContainer<?> KEYCLOAK = new GenericContainer<>(DockerImageName.parse(KEYCLOAK_IMAGE))
			.withExposedPorts(KEYCLOAK_PORT).withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", KEYCLOAK_ADMIN)
			.withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", KEYCLOAK_ADMIN_PASSWORD)
			.withCopyFileToContainer(MountableFile.forClasspathResource("keycloak/" + EMAIL_REALM + "-realm.json", 0644),
					IMPORT_DIRECTORY + EMAIL_REALM + "-realm.json")
			.withCopyFileToContainer(MountableFile.forClasspathResource("keycloak/" + LOGIN_REALM + "-realm.json", 0644),
					IMPORT_DIRECTORY + LOGIN_REALM + "-realm.json")
			.withCommand("start-dev", "--import-realm")
			// The realms are imported before the server listens: the last one answering
			// means both are there.
			.waitingFor(Wait.forHttp("/realms/" + LOGIN_REALM).forPort(KEYCLOAK_PORT).forStatusCode(200)
					.withStartupTimeout(Duration.ofMinutes(3)));

	@Autowired
	private WebApplicationContext context;
	@Autowired
	private FilterChainProxy securityFilters;
	@Autowired
	private IGOauth2ConfigurationService oauth2Configurations;
	@Autowired
	private IGUsersAdminService usersAdmin;
	@Autowired
	private GeboSecurityConfig securityConfig;
	@Autowired
	private IGOauth2UserSyncServiceConditionedImplementationProvider oauth2SyncService;
	@Autowired
	private IGSecurityAuditLoggerService securityAuditLogger;

	/** For the calls to Keycloak: the tokens and its admin REST API. */
	private final RestClient keycloak = RestClient.create();

	private GeboLoginPolicy loginPolicyBefore;
	private String emailConfigurationId;
	private String loginConfigurationId;
	/** The Keycloak users of the running test, as { realm, id }, deleted after it. */
	private final List<String[]> keycloakUsers = new ArrayList<>();

	@BeforeAll
	public static void startKeycloak() {
		KEYCLOAK.start();
	}

	@AfterAll
	public static void stopKeycloak() {
		KEYCLOAK.stop();
	}

	/**
	 * The two login configurations, inserted anew for every test: the base class
	 * empties the database before each.
	 */
	@Override
	protected void beforeEachCallback() throws Exception {
		awaitDeclaredIndexes();
		loginPolicyBefore = securityConfig.getLoginPolicy();
		// No matching asked for: a configuration with nothing set matches by e-mail.
		emailConfigurationId = insertLoginConfiguration(EMAIL_REALM, null);
		loginConfigurationId = insertLoginConfiguration(LOGIN_REALM, Oauth2UserMatching.LOGIN_NAME);
		assertEquals(Oauth2UserMatching.EMAIL, loginConfiguration(emailConfigurationId).getUserMatching(),
				"A login configuration with no matching set matches its users by e-mail");
		assertEquals(Oauth2UserMatching.LOGIN_NAME, loginConfiguration(loginConfigurationId).getUserMatching());
	}

	/**
	 * Takes away what the test left, through the services: the users first, because a
	 * configuration with users cannot be deleted, then the configurations with their
	 * secrets, then the Keycloak users.
	 */
	@Override
	protected void afterEachCallback() throws Exception {
		try {
			if (loginPolicyBefore != null) {
				securityConfig.setLoginPolicy(loginPolicyBefore);
			}
			for (User user : userRepository.findAll()) {
				if (user.getProvider() == AuthProvider.keycloak) {
					usersAdmin.deleteUser(new EditableUser(user));
				}
			}
			for (String id : new String[] { emailConfigurationId, loginConfigurationId }) {
				if (id != null) {
					oauth2Configurations.deleteOauth2Configuration(id);
				}
			}
		} finally {
			emailConfigurationId = null;
			loginConfigurationId = null;
			for (String[] user : keycloakUsers) {
				keycloak.delete().uri(keycloakUrl() + "/admin/realms/{realm}/users/{id}", user[0], user[1])
						.headers(headers -> headers.setBearerAuth(keycloakAdminToken())).retrieve()
						.toBodilessEntity();
			}
			keycloakUsers.clear();
		}
	}

	/**
	 * E-mail mode, a person Gebo.ai has never seen: under the policy that admits every
	 * identity of a configured provider the token creates the user, under the
	 * provider's e-mail in lower case, bound to the configuration and to the permanent
	 * id Keycloak gives the person.
	 */
	@Test
	public void testEmailModeAFirstTokenCreatesTheUserUnderTheLowerCasedEmail() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
		createKeycloakUser(EMAIL_REALM, "grace", "grace.hopper@example.org");
		String token = accessToken(EMAIL_REALM, MIXED_CASE_EMAIL_CLIENT, "grace", true);
		JsonNode claims = claims(token);
		assertEquals(MIXED_CASE_EMAIL, claims.path("email").asText(),
				"The token must carry the e-mail in mixed case, or this test proves nothing of the lower-casing");
		String username = MIXED_CASE_EMAIL.toLowerCase();
		assertNull(usersAdmin.findUserByUsername(username), "Nobody of that name before the first token");

		assertAuthenticatesAs(token, username, username);

		EditableUser user = assertUserOf(username, emailConfigurationId, claims.path("sub").asText(), username);
		assertEquals(List.of("USER"), user.getRoles(), "A user created by a token is a plain user");
		assertNull(usersAdmin.findUserByUsername("grace"), "In e-mail mode the login name names nobody");
		// the following requests of the token find that user, they create no other
		assertAuthenticatesAs(token, username, username);
		assertEquals(1, loginConfiguration(emailConfigurationId).getUserCount());
		assertEquals(0, loginConfiguration(loginConfigurationId).getUserCount(),
				"The user belongs to the configuration its token was validated against");
	}

	/**
	 * Login-name mode: the user is created under Keycloak's {@code preferred_username}
	 * and the e-mail is kept in its own field.
	 */
	@Test
	public void testLoginNameModeAFirstTokenCreatesTheUserUnderTheLoginName() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
		createKeycloakUser(LOGIN_REALM, "aturing", "alan.turing@example.org");
		String token = accessToken(LOGIN_REALM, TOKEN_CLIENT, "aturing", true);
		JsonNode claims = claims(token);
		assertEquals("aturing", claims.path("preferred_username").asText());
		assertEquals("alan.turing@example.org", claims.path("email").asText(),
				"The token carries the e-mail too: it is the configuration that says which of the two is the username");

		assertAuthenticatesAs(token, "aturing", "alan.turing@example.org");

		assertUserOf("aturing", loginConfigurationId, claims.path("sub").asText(), "alan.turing@example.org");
		assertNull(usersAdmin.findUserByUsername("alan.turing@example.org"),
				"In login-name mode the e-mail names nobody");
		assertEquals(1, loginConfiguration(loginConfigurationId).getUserCount());
		assertEquals(0, loginConfiguration(emailConfigurationId).getUserCount());
	}

	/**
	 * A person renamed at Keycloak, login name and e-mail both, keeps the Gebo.ai
	 * user: the new token is matched by the permanent id, the username stays the one
	 * the user was created under, and the e-mail field follows the provider.
	 */
	@Test
	public void testEmailModeARenameAtKeycloakKeepsTheSameUser() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
		String keycloakId = createKeycloakUser(EMAIL_REALM, "ada", "ada.lovelace@example.org");
		String firstToken = accessToken(EMAIL_REALM, TOKEN_CLIENT, "ada", true);
		String subject = claims(firstToken).path("sub").asText();
		assertAuthenticatesAs(firstToken, "ada.lovelace@example.org", "ada.lovelace@example.org");

		renameKeycloakUser(EMAIL_REALM, keycloakId, "ada.byron", "ada.byron@example.org");
		String secondToken = accessToken(EMAIL_REALM, TOKEN_CLIENT, "ada.byron", true);
		JsonNode renamed = claims(secondToken);
		assertEquals("ada.byron@example.org", renamed.path("email").asText(), "Keycloak sends the new e-mail");
		assertEquals("ada.byron", renamed.path("preferred_username").asText());
		assertEquals(subject, renamed.path("sub").asText(), "The permanent id is the one thing a rename leaves");

		assertAuthenticatesAs(secondToken, "ada.lovelace@example.org", "ada.byron@example.org");

		assertUserOf("ada.lovelace@example.org", emailConfigurationId, subject, "ada.byron@example.org");
		assertNull(usersAdmin.findUserByUsername("ada.byron@example.org"),
				"The new e-mail must not have become a second user");
		assertEquals(1, loginConfiguration(emailConfigurationId).getUserCount());
	}

	/** The same in login-name mode, where the renamed login name is the matched field. */
	@Test
	public void testLoginNameModeARenameAtKeycloakKeepsTheSameUser() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
		String keycloakId = createKeycloakUser(LOGIN_REALM, "kcoleman", "katherine.coleman@example.org");
		String firstToken = accessToken(LOGIN_REALM, TOKEN_CLIENT, "kcoleman", true);
		String subject = claims(firstToken).path("sub").asText();
		assertAuthenticatesAs(firstToken, "kcoleman", "katherine.coleman@example.org");

		renameKeycloakUser(LOGIN_REALM, keycloakId, "kjohnson", "katherine.johnson@example.org");
		String secondToken = accessToken(LOGIN_REALM, TOKEN_CLIENT, "kjohnson", true);
		assertEquals("kjohnson", claims(secondToken).path("preferred_username").asText());
		assertEquals(subject, claims(secondToken).path("sub").asText());

		assertAuthenticatesAs(secondToken, "kcoleman", "katherine.johnson@example.org");

		assertUserOf("kcoleman", loginConfigurationId, subject, "katherine.johnson@example.org");
		assertNull(usersAdmin.findUserByUsername("kjohnson"), "The new login name must not have become a second user");
		assertEquals(1, loginConfiguration(loginConfigurationId).getUserCount());
	}

	/**
	 * A token that does not carry the field its configuration matches by: for a person
	 * Gebo.ai does not know yet, Keycloak's user-info endpoint is asked with the token
	 * and the user is created under the e-mail it answers.
	 */
	@Test
	public void testATokenWithoutTheEmailIsCompletedByTheUserInfoEndpoint() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
		createKeycloakUser(EMAIL_REALM, "linus", "linus.torvalds@example.org");

		// Keycloak's user-info endpoint refuses a token asked without the openid scope:
		// such a token has nowhere to get its e-mail from, and stays nobody.
		String unanswered = accessToken(EMAIL_REALM, EMAIL_IN_USERINFO_ONLY_CLIENT, "linus", false);
		assertFalse(claims(unanswered).has("email"), "The token must not carry the e-mail");
		assertRefused(unanswered);
		assertNull(usersAdmin.findUserByUsername("linus.torvalds@example.org"));
		assertNull(usersAdmin.findUserByUsername("linus"),
				"The login name the token does carry is not what this configuration matches by");

		String token = accessToken(EMAIL_REALM, EMAIL_IN_USERINFO_ONLY_CLIENT, "linus", true);
		JsonNode claims = claims(token);
		assertFalse(claims.has("email"),
				"The token must not carry the e-mail, or this test proves nothing of the user-info call");
		assertTrue(claims.has("sub"), "The token carries the permanent id the answer is stored against");
		assertEquals("linus.torvalds@example.org", userInfo(EMAIL_REALM, token).path("email").asText(),
				"Keycloak's user-info endpoint answers the e-mail for that token");

		// the e-mail is in the answer of the user-info endpoint and nowhere else
		assertAuthenticatesAs(token, "linus.torvalds@example.org", "linus.torvalds@example.org");

		assertUserOf("linus.torvalds@example.org", emailConfigurationId, claims.path("sub").asText(),
				"linus.torvalds@example.org");
		// from now on the token is this user's by its permanent id
		assertAuthenticatesAs(token, "linus.torvalds@example.org", "linus.torvalds@example.org");
		// and so is the token that could not get its e-mail
		assertAuthenticatesAs(unanswered, "linus.torvalds@example.org", "linus.torvalds@example.org");
		assertEquals(1, loginConfiguration(emailConfigurationId).getUserCount());
	}

	/**
	 * Under the policy that requires an invitation a token of somebody Gebo.ai does
	 * not know is refused and creates nobody; the person an administrator inserted
	 * with the configuration authenticates, and the sign-in writes the permanent id an
	 * administrator cannot type.
	 */
	@Test
	public void testUnderRequireInvitationOnlyAnInsertedUserAuthenticates() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
		createKeycloakUser(EMAIL_REALM, "margaret", "margaret.hamilton@example.org");
		String token = accessToken(EMAIL_REALM, TOKEN_CLIENT, "margaret", true);
		String subject = claims(token).path("sub").asText();

		assertRefused(token);
		assertNull(usersAdmin.findUserByUsername("margaret.hamilton@example.org"),
				"A refused token must not have created the user");
		assertEquals(0, loginConfiguration(emailConfigurationId).getUserCount());

		EditableUser invited = new EditableUser();
		invited.setUsername("margaret.hamilton@example.org");
		invited.setAuthProvider(AuthProvider.keycloak);
		invited.setOauth2RegistrationId(emailConfigurationId);
		invited.setRoles(List.of("USER"));
		invited.setDisabled(false);
		// no password: the person signs in at Keycloak
		EditableUser inserted = usersAdmin.insertUser(invited, null);
		assertNull(inserted.getOauth2Subject(), "An administrator's insert knows no permanent id");

		// the very token that was refused: the person tries again once invited
		assertAuthenticatesAs(token, "margaret.hamilton@example.org", "margaret.hamilton@example.org");

		assertUserOf("margaret.hamilton@example.org", emailConfigurationId, subject, "margaret.hamilton@example.org");
		assertEquals(1, loginConfiguration(emailConfigurationId).getUserCount());
	}

	/**
	 * What the users of a configuration lock: how it matches them, and the
	 * configuration itself. Without users both are free.
	 */
	@Test
	public void testAConfigurationWithUsersKeepsItsMatchingAndCannotBeDeleted() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
		createKeycloakUser(EMAIL_REALM, "barbara", "barbara.liskov@example.org");
		String token = accessToken(EMAIL_REALM, TOKEN_CLIENT, "barbara", true);
		assertAuthenticatesAs(token, "barbara.liskov@example.org", "barbara.liskov@example.org");
		assertEquals(1, loginConfiguration(emailConfigurationId).getUserCount());

		GeboOauth2Exception matchingRefused = assertThrows(GeboOauth2Exception.class,
				() -> updateLoginConfiguration(emailConfigurationId, EMAIL_REALM, "Matching changed",
						Oauth2UserMatching.LOGIN_NAME),
				"The matching of a configuration with a user must not change");
		LOGGER.info("Refused as expected: " + matchingRefused.getMessage());
		GeboOauth2Exception deleteRefused = assertThrows(GeboOauth2Exception.class,
				() -> oauth2Configurations.deleteOauth2Configuration(emailConfigurationId),
				"A configuration with a user must not be deleted");
		LOGGER.info("Refused as expected: " + deleteRefused.getMessage());

		Oauth2LoginConfigurationInfo kept = loginConfiguration(emailConfigurationId);
		assertEquals(Oauth2UserMatching.EMAIL, kept.getUserMatching(), "The refused update changed nothing");
		assertNotEquals("Matching changed", kept.getDescription(), "The refused update changed nothing");
		// the refused delete left the configuration whole: its tokens still validate
		assertAuthenticatesAs(token, "barbara.liskov@example.org", "barbara.liskov@example.org");

		// an update that leaves the matching alone is not what the users lock
		updateLoginConfiguration(emailConfigurationId, EMAIL_REALM, "Description changed", Oauth2UserMatching.EMAIL);
		assertEquals("Description changed", loginConfiguration(emailConfigurationId).getDescription());
		assertAuthenticatesAs(token, "barbara.liskov@example.org", "barbara.liskov@example.org");

		// the other configuration has no user: its matching changes
		updateLoginConfiguration(loginConfigurationId, LOGIN_REALM, "Now by e-mail", Oauth2UserMatching.EMAIL);
		assertEquals(Oauth2UserMatching.EMAIL, loginConfiguration(loginConfigurationId).getUserMatching());

		// and once its user is gone, so does this one, and it can be deleted
		usersAdmin.deleteUser(usersAdmin.findUserByUsername("barbara.liskov@example.org"));
		updateLoginConfiguration(emailConfigurationId, EMAIL_REALM, "Now by login name",
				Oauth2UserMatching.LOGIN_NAME);
		assertEquals(Oauth2UserMatching.LOGIN_NAME, loginConfiguration(emailConfigurationId).getUserMatching());
		oauth2Configurations.deleteOauth2Configuration(emailConfigurationId);
		assertNull(oauth2Configurations.findOauth2ClientRegistrationByRegistrationId(emailConfigurationId));
		emailConfigurationId = null;
	}

	// ---------------------------------------------------------------------
	// Gebo.ai

	/**
	 * Waits for the indexes the application creates once it is ready.
	 *
	 * <p>
	 * The application creates the indexes its documents declare on a thread of its
	 * own after the start ({@code MongoDeclaredIndexes}), for a few seconds. MongoDB
	 * refuses at once a transaction that meets the creation of an index on its
	 * collection ({@code LockTimeout}), and a user created by a token writes its ACL
	 * aliases in one: the first test, seconds after the start, would pass or fail by
	 * timing.
	 * </p>
	 */
	private static void awaitDeclaredIndexes() throws InterruptedException {
		for (Thread thread : Thread.getAllStackTraces().keySet()) {
			if (DECLARED_INDEXES_THREAD.equals(thread.getName())) {
				thread.join(Duration.ofMinutes(2).toMillis());
				assertFalse(thread.isAlive(), "The indexes of the application must be created before the tests run");
			}
		}
	}

	/**
	 * A login configuration of the Keycloak provider for a realm of the container, as
	 * the administrator's form inserts it: the provider's endpoints come from the
	 * providers library, filled with the two attributes of the client.
	 */
	private String insertLoginConfiguration(String realm, Oauth2UserMatching userMatching)
			throws GeboOauth2Exception {
		return oauth2Configurations.insertOauth2Configuration(AuthProvider.keycloak, configurationClient(realm),
				Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC, Oauth2AuthorizationGrantType.AUTHORIZATION_CODE,
				Oauth2ConfigurationType.AUTHENTICATION, "Keycloak realm " + realm, null, userMatching);
	}

	private void updateLoginConfiguration(String registrationId, String realm, String description,
			Oauth2UserMatching userMatching) throws GeboOauth2Exception {
		oauth2Configurations.updateOauth2Configuration(registrationId, null, configurationClient(realm),
				Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC, Oauth2AuthorizationGrantType.AUTHORIZATION_CODE,
				Oauth2ConfigurationType.AUTHENTICATION, description, null, userMatching);
	}

	private GeboOauth2SecretContent configurationClient(String realm) {
		GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setProviderName(AuthProvider.keycloak.name());
		client.setClientId(CONFIGURATION_CLIENT);
		client.setSecret(CONFIGURATION_CLIENT_SECRET);
		client.setScopes(List.of("openid", "profile", "email"));
		LinkedHashMap<String, String> attributes = new LinkedHashMap<>();
		attributes.put("serverUrl", keycloakUrl());
		attributes.put("realm", realm);
		client.setCustomAttributes(attributes);
		return client;
	}

	private Oauth2LoginConfigurationInfo loginConfiguration(String registrationId) {
		return oauth2Configurations.findLoginConfigurations().stream()
				.filter(configuration -> registrationId.equals(configuration.getRegistrationId())).findFirst()
				.orElseThrow(() -> new AssertionError("No login configuration " + registrationId));
	}

	/**
	 * A request with nothing but the provider's token, through the security filters:
	 * which configuration validates it is found by the token's issuer.
	 */
	private MockHttpServletResponse me(String token) throws Exception {
		return MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilters).build()
				.perform(get(ME).header("Authorization", "Bearer " + token)).andReturn().getResponse();
	}

	/** The token authenticates, and the user the request runs as is the one expected. */
	private void assertAuthenticatesAs(String token, String username, String email) throws Exception {
		MockHttpServletResponse response = me(token);
		assertEquals(200, response.getStatus(), "The token must authenticate: " + response.getContentAsString());
		JsonNode me = mapper.readTree(response.getContentAsString());
		assertEquals(username, me.path("username").asText(), "The Gebo.ai user of the token");
		assertEquals(email, me.path("email").asText(), "The e-mail of the user of the token");
	}

	private void assertRefused(String token) throws Exception {
		assertEquals(401, me(token).getStatus(), "The token must be refused");
	}

	// ---------------------------------------------------------------------
	// Users stored by an earlier version: their provider, no login configuration

	/**
	 * A user stored before users were bound to a login configuration, as every earlier
	 * version stored the people of a single sign-on: its provider, its username (the
	 * provider's e-mail in lower case), no configuration, no permanent id, no e-mail.
	 */
	private void storedByAnEarlierVersion(String username) {
		User user = new User();
		user.setUsername(username);
		user.setProvider(AuthProvider.keycloak);
		user.setRoles(List.of("USER"));
		user.setDisabled(false);
		userRepository.insert(user);
	}

	/**
	 * A user of an earlier version still signs in with a token, under every policy,
	 * including those that admit only the users that exist: it is found by its
	 * provider and its name, and from that first sign-in on it carries the
	 * configuration, its permanent id and its e-mail. No second user is created.
	 */
	@Test
	public void testAUserOfAnEarlierVersionSignsInWithATokenUnderEveryPolicy() throws Exception {
		Object[][] people = { { GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY, "ada", "ada.lovelace@example.org" },
				{ GeboLoginPolicy.REQUIRE_INVITATION, "edsger", "edsger.dijkstra@example.org" },
				{ GeboLoginPolicy.USER_SELF_REGISTERS, "barbara", "barbara.liskov@example.org" } };
		for (Object[] person : people) {
			securityConfig.setLoginPolicy((GeboLoginPolicy) person[0]);
			String login = (String) person[1];
			String email = (String) person[2];
			createKeycloakUser(EMAIL_REALM, login, email);
			storedByAnEarlierVersion(email);
			String token = accessToken(EMAIL_REALM, TOKEN_CLIENT, login, true);
			String subject = claims(token).path("sub").asText();

			assertAuthenticatesAs(token, email, email);

			assertUserOf(email, emailConfigurationId, subject, email);
			assertNull(usersAdmin.findUserByUsername(login), "No second user for " + login);
			// and again: the same user, now found by its permanent id
			assertAuthenticatesAs(token, email, email);
		}
		assertEquals(3, loginConfiguration(emailConfigurationId).getUserCount());
		assertEquals(0, loginConfiguration(loginConfigurationId).getUserCount(),
				"Bound by their first sign-in, they are no longer users of the other configuration of the provider");
	}

	/**
	 * A user an earlier version named after another claim (the login name, when the
	 * provider gave no e-mail) is that person's account: taken over at the first
	 * sign-in, even where only the users that exist may sign in.
	 */
	@Test
	public void testAUserOfAnEarlierVersionNamedByItsLoginNameIsTakenOver() throws Exception {
		securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
		createKeycloakUser(EMAIL_REALM, "alan", "alan.turing@example.org");
		storedByAnEarlierVersion("alan");
		String token = accessToken(EMAIL_REALM, TOKEN_CLIENT, "alan", true);
		String subject = claims(token).path("sub").asText();

		assertAuthenticatesAs(token, "alan", "alan.turing@example.org");

		assertUserOf("alan", emailConfigurationId, subject, "alan.turing@example.org");
		assertNull(usersAdmin.findUserByUsername("alan.turing@example.org"), "No second user under the e-mail");
	}

	/**
	 * The browser login of a user of an earlier version, under every policy: the
	 * enforcer the OpenID Connect login runs, handed the claims Keycloak gives that
	 * person, admits the user and binds it to the configuration.
	 */
	@Test
	public void testAUserOfAnEarlierVersionLogsInThroughTheBrowserUnderEveryPolicy() throws Exception {
		GOauth2LoginPolicyEnforcer enforcer = new GOauth2LoginPolicyEnforcer(oauth2Configurations, usersAdmin,
				securityConfig, oauth2SyncService, securityAuditLogger);
		Object[][] people = { { GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY, "john", "john.backus@example.org" },
				{ GeboLoginPolicy.REQUIRE_INVITATION, "frances", "frances.allen@example.org" },
				{ GeboLoginPolicy.USER_SELF_REGISTERS, "donald", "donald.knuth@example.org" } };
		for (Object[] person : people) {
			securityConfig.setLoginPolicy((GeboLoginPolicy) person[0]);
			String login = (String) person[1];
			String email = (String) person[2];
			createKeycloakUser(EMAIL_REALM, login, email);
			storedByAnEarlierVersion(email);
			@SuppressWarnings("unchecked")
			Map<String, Object> attributes = mapper.convertValue(claims(accessToken(EMAIL_REALM, TOKEN_CLIENT, login, true)),
					Map.class);

			enforcer.enforce(emailConfigurationId,
					new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("OAUTH2_USER")), attributes, "sub"));

			assertUserOf(email, emailConfigurationId, (String) attributes.get("sub"), email);
			assertNull(usersAdmin.findUserByUsername(login), "No second user for " + login);
		}
	}

	/**
	 * With a single login configuration for the provider there is nothing to choose:
	 * a user inserted with none, and a user of an earlier version saved by an
	 * administrator, get that one.
	 */
	@Test
	public void testWithTheOnlyLoginConfigurationOfTheProviderAUserGetsIt() throws Exception {
		oauth2Configurations.deleteOauth2Configuration(loginConfigurationId);
		loginConfigurationId = null;
		securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
		createKeycloakUser(EMAIL_REALM, "katherine", "katherine.johnson@example.org");

		EditableUser invited = new EditableUser();
		invited.setUsername("katherine.johnson@example.org");
		invited.setAuthProvider(AuthProvider.keycloak);
		invited.setRoles(List.of("USER"));
		invited.setDisabled(false);
		EditableUser inserted = usersAdmin.insertUser(invited, null);
		assertEquals(emailConfigurationId, inserted.getOauth2RegistrationId());

		String token = accessToken(EMAIL_REALM, TOKEN_CLIENT, "katherine", true);
		assertAuthenticatesAs(token, "katherine.johnson@example.org", "katherine.johnson@example.org");

		storedByAnEarlierVersion("hedy.lamarr@example.org");
		EditableUser earlier = usersAdmin.findUserByUsername("hedy.lamarr@example.org");
		assertNull(earlier.getOauth2RegistrationId());
		earlier.setName("Hedy");
		assertEquals(emailConfigurationId, usersAdmin.updateUser(earlier).getOauth2RegistrationId());
	}

	/** The stored user carries its configuration, its permanent id and its e-mail. */
	private EditableUser assertUserOf(String username, String registrationId, String subject, String email) {
		EditableUser user = usersAdmin.findUserByUsername(username);
		assertNotNull(user, "The user " + username + " must exist");
		assertEquals(username, user.getUsername());
		assertEquals(AuthProvider.keycloak, user.getAuthProvider());
		assertEquals(registrationId, user.getOauth2RegistrationId(), "The login configuration of the user");
		assertEquals(subject, user.getOauth2Subject(), "The permanent id is Keycloak's sub");
		assertEquals(email, user.getEmail(), "The e-mail field of the user");
		return user;
	}

	// ---------------------------------------------------------------------
	// Keycloak

	private static String keycloakUrl() {
		return "http://" + KEYCLOAK.getHost() + ":" + KEYCLOAK.getMappedPort(KEYCLOAK_PORT);
	}

	private String passwordGrant(String realm, String clientId, String username, String password, boolean openid) {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", "password");
		form.add("client_id", clientId);
		form.add("username", username);
		form.add("password", password);
		if (openid) {
			form.add("scope", "openid");
		}
		String answer = keycloak.post().uri(keycloakUrl() + "/realms/{realm}/protocol/openid-connect/token", realm)
				.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(String.class);
		String token = mapper.readTree(answer).path("access_token").asText();
		assertFalse(token.isEmpty(), "Keycloak must answer an access token for " + username);
		return token;
	}

	/**
	 * An access token of a person, asked to Keycloak with the person's password.
	 *
	 * @param openid whether the openid scope is asked for: Keycloak's user-info
	 *               endpoint answers only for a token that has it
	 */
	private String accessToken(String realm, String clientId, String username, boolean openid) {
		return passwordGrant(realm, clientId, username, USER_PASSWORD, openid);
	}

	/** Asked anew for every call: an administrator's token lives one minute. */
	private String keycloakAdminToken() {
		return passwordGrant("master", "admin-cli", KEYCLOAK_ADMIN, KEYCLOAK_ADMIN_PASSWORD, false);
	}

	/**
	 * A person at Keycloak, with all a realm asks of a profile so that the password
	 * grant is not held back by a required action.
	 *
	 * @return the id Keycloak gives the person: the {@code sub} of its tokens
	 */
	private String createKeycloakUser(String realm, String username, String email) {
		Map<String, Object> user = new LinkedHashMap<>();
		user.put("username", username);
		user.put("email", email);
		user.put("emailVerified", true);
		user.put("enabled", true);
		user.put("firstName", "Test");
		user.put("lastName", "Person");
		user.put("credentials", List.of(Map.of("type", "password", "value", USER_PASSWORD, "temporary", false)));
		ResponseEntity<Void> created = keycloak.post().uri(keycloakUrl() + "/admin/realms/{realm}/users", realm)
				.headers(headers -> headers.setBearerAuth(keycloakAdminToken())).contentType(MediaType.APPLICATION_JSON)
				.body(mapper.writeValueAsString(user)).retrieve().toBodilessEntity();
		String location = String.valueOf(created.getHeaders().getLocation());
		String id = location.substring(location.lastIndexOf('/') + 1);
		keycloakUsers.add(new String[] { realm, id });
		return id;
	}

	/** Changes the login name and the e-mail of a person, as a Keycloak administrator does. */
	private void renameKeycloakUser(String realm, String id, String username, String email) {
		Map<String, Object> changes = new LinkedHashMap<>();
		changes.put("username", username);
		changes.put("email", email);
		keycloak.put().uri(keycloakUrl() + "/admin/realms/{realm}/users/{id}", realm, id)
				.headers(headers -> headers.setBearerAuth(keycloakAdminToken())).contentType(MediaType.APPLICATION_JSON)
				.body(mapper.writeValueAsString(changes)).retrieve().toBodilessEntity();
	}

	/** What Keycloak's user-info endpoint answers for a token. */
	private JsonNode userInfo(String realm, String token) {
		return mapper.readTree(keycloak.get()
				.uri(keycloakUrl() + "/realms/{realm}/protocol/openid-connect/userinfo", realm)
				.headers(headers -> headers.setBearerAuth(token)).retrieve().body(String.class));
	}

	/**
	 * The claims of a token, read without checking it: for what the test asserts of
	 * the token Keycloak issued, never for a decision.
	 */
	private JsonNode claims(String token) {
		return mapper.readTree(Base64.getUrlDecoder().decode(token.split("\\.")[1]));
	}
}
