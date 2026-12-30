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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.catalina.Context;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.TomcatURLStreamHandlerFactory;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.a2aclients.controllers.A2AClientConfigController;
import ai.gebo.architecture.a2aclients.model.A2AAuthMode;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.architecture.a2aclients.service.impl.A2AClientConnector;
import ai.gebo.architecture.a2aclients.service.impl.RemoteA2ANetworkAgentService;
import ai.gebo.architecture.agents.model.AgentsCollaborationSessionContext;
import ai.gebo.architecture.agents.model.AgentsExchangeMessage;
import ai.gebo.architecture.agents.model.AgentsExchangeMessage.MessageSemantic;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.services.AgentException;
import ai.gebo.architecture.mcpclients.controllers.McpClientConfigController;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTransportType;
import ai.gebo.architecture.mcpclients.model.McpAuthMode;
import ai.gebo.architecture.mcpclients.service.MCPToolsExporter;
import ai.gebo.mcpclient.content.handler.controller.MCPClientBrowsingController;
import ai.gebo.mcpclient.content.handler.impl.MCPClientBrowsingContext;
import ai.gebo.mcpclient.content.handler.impl.MCPClientBrowsingService;
import ai.gebo.mcpclient.content.handler.impl.MCPClientNavigationUtil;
import ai.gebo.model.virtualfs.BrowseParam;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.OperationStatus;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.oauth2.GOauth2TokenSession;
import ai.gebo.security.model.oauth2.Oauth2AuthorizationGrantType;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2TokenSessionRepository;
import ai.gebo.security.services.IGHttpRequestAuthenticationManagerResolver;
import ai.gebo.security.services.IGOauth2ConfigurationService;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.IdentityUtil;
import ai.gebo.security.services.PersonAllowedCall;
import ai.gebo.security.services.ReactiveIdentityUtil;
import ai.gebo.security.services.impl.GOauth2TokenSessionService;
import ai.gebo.security.services.impl.GOauth2TokenSessionService.ProviderTokens;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures.SyncResourceSpecification;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.HttpServletStreamableServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The single sign-on of the person towards a remote MCP server (the MCP extension
 * "enterprise-managed authorization"), over the real path: the session of a login
 * on a real Keycloak, an MCP server registered through the administration
 * controller with the authentication "single sign-on of the person", and its tool
 * called as an agent calls it.
 *
 * <p>
 * Keycloak issues and renews the tokens of the login and signs the ID token. The
 * two token requests of the extension are answered by a stand-in started here,
 * which checks each as its real counterpart does: the first, at the token address
 * of the login configuration, wants an ID token of the person signed by Keycloak
 * and still valid, the audience of the server's authorization server, the
 * resource of the server and the client of the login; the second, at the token
 * address of the client registered for the server, wants a grant the first
 * issued, once. The MCP server is one of the SDK on a web server of its own: it
 * announces its authorization server as the specification says and accepts only
 * the access tokens that authorization server issued.
 * </p>
 *
 * <p>
 * The same single sign-on towards a remote A2A agent is tried here too, with the
 * same login and the same token requests: an agent registered through its
 * administration controller with the authentication "single sign-on of the
 * person", and called as a network of agents calls it.
 * </p>
 */
public class McpClientSingleSignOnIntegrationTest extends AbstractMongoOnlyBaseIntegrationTest {
	private static final int HTTP_PORT = 8080;
	private static final String REALM = "gebo-mcp-sso";
	private static final String CLIENT_ID = "gebo-ai";
	private static final String CLIENT_SECRET = "gebo-ai-test-only-secret";
	private static final String SERVER_CLIENT_ID = "gebo-ai-at-the-mcp-server";
	private static final String SERVER_CLIENT_SECRET = "gebo-ai-at-the-mcp-server-test-only-secret";
	private static final String PERSON = "anna";
	private static final String PERSON_PASSWORD = "anna-test-only-password";
	private static final String PERSON_EMAIL = "anna.bianchi@gebo-test.example";
	private static final String SCOPE = "mcp:tools";
	private static final String TOOL = "whoami";
	private static final String PREFIX = "sso-";
	private static final String TOKEN_EXCHANGE = "urn:ietf:params:oauth:grant-type:token-exchange";
	private static final String JWT_BEARER = "urn:ietf:params:oauth:grant-type:jwt-bearer";
	private static final String ID_JAG = "urn:ietf:params:oauth:token-type:id-jag";
	private static final String ID_TOKEN = "urn:ietf:params:oauth:token-type:id_token";
	private static final String ID_JAG_PROFILE = "urn:ietf:params:oauth:grant-profile:id-jag";

	static final GenericContainer<?> KEYCLOAK = new GenericContainer<>(
			DockerImageName.parse("quay.io/keycloak/keycloak:26.0"))
			.withExposedPorts(HTTP_PORT).withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", "admin")
			.withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", "admin-test-only-password")
			.withCopyFileToContainer(MountableFile.forClasspathResource("KEYCLOAK-IT/gebo-mcp-sso-realm.json"),
					"/opt/keycloak/data/import/gebo-mcp-sso-realm.json")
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
	private McpClientConfigController controller;
	@Autowired
	private MCPToolsExporter toolsExporter;
	@Autowired
	private MCPClientBrowsingController browsingController;
	@Autowired
	private MCPClientBrowsingService browsingService;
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
	private IGHttpRequestAuthenticationManagerResolver authentications;
	@Autowired
	@Qualifier("directoryBackedUserDetailsService")
	private UserDetailsService accounts;
	@Autowired
	private A2AClientConfigController a2aController;
	@Autowired
	private A2AClientConnector a2aConnector;
	@Autowired
	private IGRuntimeBinder runtimeBinder;

	private static final ObjectMapper MAPPER = new ObjectMapper();
	private final HttpClient http = HttpClient.newHttpClient();

	private static String realmUrl() {
		return "http://" + KEYCLOAK.getHost() + ":" + KEYCLOAK.getMappedPort(HTTP_PORT) + "/realms/" + REALM;
	}

	@Test
	public void aToolOfAServerReachedWithTheSingleSignOnIsCalledAsThePersonAsking() throws Exception {
		final TokenRequests tokenRequests = new TokenRequests(realmUrl());
		final ProtectedMcpServer server = new ProtectedMcpServer(tokenRequests, tokenRequests.issuer());
		tokenRequests.resource = server.resource();
		try {
			final Oauth2RuntimeConfiguration login = loginConfiguration(tokenRequests);
			final Oauth2RuntimeConfiguration serverClient = serverClientConfiguration(tokenRequests);
			theUserOfThePerson(login);
			final Authentication administrator = SecurityContextHolder.getContext().getAuthentication();

			// ---- the login of the person: Keycloak's tokens, the session kept by the sessions store
			final SecurityHeaderData header = tokenSessions.open(login, PERSON_EMAIL, PERSON_EMAIL,
					tokensFromKeycloak());
			final String sessionId = tokenSessions.sessionIdOfToken(LocalJwtTokenProvider.tokenHash(header.getToken()));
			assertNotNull(sessionId, "the login opened a session");
			final Authentication person = authentications.authenticateOauth2Token(login, header.getToken());
			assertEquals(PERSON_EMAIL, person.getName());

			final MCPClientConfig config = new MCPClientConfig();
			config.setDescription("MCP test server reached with the single sign-on");
			config.setBaseUrl(server.baseUrl);
			config.setMcpEndpoint("/mcp");
			config.setTransportType(MCPTransportType.STREAMABLE_HTTP);
			config.setAuthMode(McpAuthMode.IDENTITY_ASSERTION_GRANT);
			config.setOauth2LoginConfigurationCode(login.getRegistrationId());
			config.setOauth2AuthenticatorCode(serverClient.getRegistrationId());
			config.setExportingPrefix(PREFIX);

			// ---- the check pressed by an administrator connected with a password: what the server
			// announces is read and shown, the two token requests are left to who signs in
			final OperationStatus<MCPClientConfig> readOnly = controller.testAndDiscovery(config);
			assertNotNull(readOnly.getResult(), "what the server announces is read: " + readOnly.getMessages());
			assertEquals(tokenRequests.issuer(), readOnly.getResult().getOauth2AuthorizationServer());
			assertEquals(server.resource(), readOnly.getResult().getOauth2Resource());
			assertEquals(SCOPE, readOnly.getResult().getOauth2Scopes());
			assertEquals(0, tokenRequests.grants.get(), "no grant was asked for who has no single sign-on session");
			assertTrue(server.served.isEmpty(), "the server accepted nothing in the name of a person");
			// what a data source of a knowledge base meets needs no person: the client at the server's
			// authorization server asked a token of its own, and the server listed its resources
			assertTrue(readOnly.getMessages().stream().anyMatch(m -> m.getSummary() != null
					&& m.getSummary().startsWith("7.") && m.getDetail().contains("listed 1 resource(s)")),
					"the check reads the server as the application: " + readOnly.getMessages());
			assertEquals(List.of(SERVER_CLIENT_ID), tokenRequests.clientsOfApplicationTokens.stream().distinct().toList());

			// ---- the check pressed by the person signed in: the real conditions of a call
			SecurityContextHolder.getContext().setAuthentication(person);
			final OperationStatus<MCPClientConfig> checked = controller.testAndDiscovery(config);
			assertNotNull(checked.getResult(), "the server is reached as the person: " + checked.getMessages());
			assertNotNull(checked.getResult().getTools(), "its tools are read: " + checked.getMessages());
			assertTrue(checked.getResult().getTools().stream().anyMatch(x -> TOOL.equals(x.getName())),
					"the tool of the server is read");
			assertEquals(1, tokenRequests.grants.get(), "one grant asked of the provider");
			assertEquals(1, tokenRequests.accessTokens.get(), "one access token asked of the server's own");
			final OperationStatus<MCPClientConfig> saved = controller.insertMCPClientConfig(checked.getResult());
			assertNotNull(saved.getResult(), "the server is saved: " + saved.getMessages());
			final ToolCallback tool = toolOf(saved.getResult());

			// ---- the tool as the person: the server sees her, with a token issued for it
			final String answer = tool.call("{}");
			assertTrue(answer.contains(PERSON_EMAIL), "the server answers who is asking: " + answer);
			final int grantsAfterTheFirstCall = tokenRequests.grants.get();
			final String again = tool.call("{}");
			assertTrue(again.contains(PERSON_EMAIL), again);
			assertEquals(grantsAfterTheFirstCall, tokenRequests.grants.get(),
					"the access token is kept for the calls that follow");
			assertTrue(server.served.stream().allMatch(PERSON_EMAIL::equals),
					"every request the server accepted in the name of a person carries the token of that person: " + server.served);
			assertEquals(List.of(CLIENT_ID), tokenRequests.clientsOfGrants.stream().distinct().toList(),
					"the grant is asked as the login's client");
			assertEquals(List.of(SERVER_CLIENT_ID), tokenRequests.clientsOfAccessTokens.stream().distinct().toList(),
					"the access token is asked as the client registered for the server");

			// ---- an administrator connected with a password: told to sign in, the server not called
			SecurityContextHolder.getContext().setAuthentication(administrator);
			final int servedBefore = server.served.size();
			final int refusedBefore = server.refused.get();
			final String notSignedIn = tool.call("{}");
			assertTrue(notSignedIn.startsWith("ERROR: "), notSignedIn);
			assertFalse(notSignedIn.contains(PERSON_EMAIL), notSignedIn);
			assertEquals(servedBefore, server.served.size(), "the server is not called for them");
			assertEquals(refusedBefore, server.refused.get(), "nor called without a token");

			// ---- the server stops accepting the token it was given: a new one is asked, once, and the call succeeds
			SecurityContextHolder.getContext().setAuthentication(person);
			tokenRequests.revokeAccessTokens();
			final int accessTokensBefore = tokenRequests.accessTokens.get();
			final String afterRefusal = tool.call("{}");
			assertTrue(afterRefusal.contains(PERSON_EMAIL), "a refused token is replaced: " + afterRefusal);
			assertEquals(accessTokensBefore + 1, tokenRequests.accessTokens.get(), "one new access token");

			// ---- with nobody connected: a run in the person's name presents no token
			final UserDetails owner = accounts.loadUserByUsername(PERSON_EMAIL);
			SecurityContextHolder.getContext().setAuthentication(administrator);
			tokenRequests.revokeAccessTokens();
			final String unattended = IdentityUtil.create(owner)
					.<String, Exception>doRunAsWithReturnAndException(() -> tool.call("{}"));
			assertTrue(unattended.startsWith("ERROR: "), "a run nobody allowed gets the answer of the tool: " + unattended);
			// a call a person allowed: from the open session of the owner
			final String allowed = IdentityUtil.create(owner).<String, Exception>doRunAsWithReturnAndException(
					() -> PersonAllowedCall.during("an.approver", () -> tool.call("{}")));
			assertTrue(allowed.contains(PERSON_EMAIL), "an allowed call runs from the owner's open session: " + allowed);

			// ---- the ID token of the session comes to its end: the provider is asked for a new one
			final String firstIdToken = tokenRequests.lastSubjectToken;
			final Date idTokenEnd = tokenSessionsRepository.findById(sessionId).orElseThrow().getIdTokenExpiresAt();
			assertNotNull(idTokenEnd, "the session keeps the ID token of the login with its end");
			final long untilItsEnd = idTokenEnd.getTime() - 29_000L - System.currentTimeMillis();
			if (untilItsEnd > 0) {
				Thread.sleep(untilItsEnd);
			}
			tokenRequests.revokeAccessTokens();
			final int renewalsBefore = tokenRequests.renewals.get();
			final String withANewIdToken = IdentityUtil.create(owner).<String, Exception>doRunAsWithReturnAndException(
					() -> PersonAllowedCall.during("an.approver", () -> tool.call("{}")));
			assertTrue(withANewIdToken.contains(PERSON_EMAIL), "the session got a new ID token: " + withANewIdToken);
			assertEquals(renewalsBefore + 1, tokenRequests.renewals.get(), "Keycloak was asked once");
			assertNotEquals(firstIdToken, tokenRequests.lastSubjectToken, "the grant was asked with the new ID token");

			// ---- the session ends: nothing is obtained in the person's name any more
			tokenSessions.sessionEnded(sessionId);
			final GOauth2TokenSession ended = tokenSessionsRepository.findById(sessionId).orElse(null);
			assertTrue(ended == null || ended.getIdToken() == null, "the ID token does not outlive the session");
			tokenRequests.revokeAccessTokens();
			final int grantsBefore = tokenRequests.grants.get();
			final String afterTheEnd = IdentityUtil.create(owner).<String, Exception>doRunAsWithReturnAndException(
					() -> PersonAllowedCall.during("an.approver", () -> tool.call("{}")));
			assertTrue(afterTheEnd.startsWith("ERROR: "), "with no open session the tool answers so: " + afterTheEnd);
			assertEquals(grantsBefore, tokenRequests.grants.get(), "no grant is asked without a session");
			assertNull(tokenRequests.failure, "every token request was as the specification wants it");
		} finally {
			server.stop();
			tokenRequests.stop();
		}
	}

	/**
	 * The base case of an organization: the MCP server relies on the identity
	 * provider Gebo.ai signs people in with. The connection names the login
	 * configuration and no other client: the client of the login asks the grant and
	 * redeems it, at the one token address of the provider.
	 */
	@Test
	public void aServerOfTheIdentityProviderIsReachedWithTheClientOfTheLogin() throws Exception {
		final TokenRequests tokenRequests = new TokenRequests(realmUrl());
		tokenRequests.audience = tokenRequests.providerIssuer();
		final ProtectedMcpServer server = new ProtectedMcpServer(tokenRequests, tokenRequests.providerIssuer());
		tokenRequests.resource = server.resource();
		final Authentication administrator = SecurityContextHolder.getContext().getAuthentication();
		try {
			final Oauth2RuntimeConfiguration login = loginConfiguration(tokenRequests);
			theUserOfThePerson(login);
			final SecurityHeaderData header = tokenSessions.open(login, PERSON_EMAIL, PERSON_EMAIL,
					tokensFromKeycloak());
			final Authentication person = authentications.authenticateOauth2Token(login, header.getToken());
			assertEquals(PERSON_EMAIL, person.getName());

			final MCPClientConfig config = new MCPClientConfig();
			config.setDescription("MCP test server of the identity provider");
			config.setBaseUrl(server.baseUrl);
			config.setMcpEndpoint("/mcp");
			config.setTransportType(MCPTransportType.STREAMABLE_HTTP);
			config.setAuthMode(McpAuthMode.IDENTITY_ASSERTION_GRANT);
			config.setOauth2LoginConfigurationCode(login.getRegistrationId());
			config.setExportingPrefix("idp-");

			// ---- the check by an administrator connected with a password: the server's authorization server is
			// found to be the provider of the login
			final OperationStatus<MCPClientConfig> readOnly = controller.testAndDiscovery(config);
			assertNotNull(readOnly.getResult(), "what the server announces is read: " + readOnly.getMessages());
			assertEquals(tokenRequests.providerIssuer(), readOnly.getResult().getOauth2AuthorizationServer());
			assertTrue(readOnly.getMessages().stream().anyMatch(m -> m.getDetail() != null
					&& m.getDetail().contains("It is the identity provider of the login configuration")),
					"the check says whose client asks the access token: " + readOnly.getMessages());
			assertEquals(0, tokenRequests.grants.get(), "no grant was asked for who has no single sign-on session");

			// ---- the check by the person signed in, the save, the tool
			SecurityContextHolder.getContext().setAuthentication(person);
			final OperationStatus<MCPClientConfig> checked = controller.testAndDiscovery(config);
			assertNotNull(checked.getResult(), "the server is reached as the person: " + checked.getMessages());
			assertNotNull(checked.getResult().getTools(), "its tools are read: " + checked.getMessages());
			final OperationStatus<MCPClientConfig> saved = controller.insertMCPClientConfig(checked.getResult());
			assertNotNull(saved.getResult(), "the server is saved with no other client: " + saved.getMessages());
			assertNull(saved.getResult().getOauth2AuthenticatorCode());
			final String answer = toolOf(saved.getResult()).call("{}");
			assertTrue(answer.contains(PERSON_EMAIL), "the server answers who is asking: " + answer);
			assertTrue(server.served.stream().allMatch(PERSON_EMAIL::equals),
					"every request the server accepted in the name of a person carries the token of that person: " + server.served);
			assertEquals(List.of(CLIENT_ID), tokenRequests.clientsOfGrants.stream().distinct().toList(),
					"the grant is asked as the login's client");
			assertEquals(List.of(CLIENT_ID), tokenRequests.clientsOfAccessTokens.stream().distinct().toList(),
					"the access token is asked as the login's client too");
			assertNull(tokenRequests.failure, "every token request was as the specification wants it");
		} finally {
			SecurityContextHolder.getContext().setAuthentication(administrator);
			server.stop();
			tokenRequests.stop();
		}
	}

	/**
	 * The content handler of the MCP servers reads a connection of the single
	 * sign-on of the person as the application Gebo.ai itself: the tree of the data
	 * source editor, which shows what the ingestion of a knowledge base will read,
	 * lists the resources with a token the client of the connection asked for
	 * itself, whoever is on the thread and with nobody at all. The tools of the
	 * agents on the same connection stay of the person.
	 */
	@Test
	public void theResourcesOfAServerAreReadForAKnowledgeBaseAsTheApplication() throws Exception {
		final TokenRequests tokenRequests = new TokenRequests(realmUrl());
		tokenRequests.audience = tokenRequests.providerIssuer();
		final ProtectedMcpServer server = new ProtectedMcpServer(tokenRequests, tokenRequests.providerIssuer());
		tokenRequests.resource = server.resource();
		final Authentication administrator = SecurityContextHolder.getContext().getAuthentication();
		try {
			final Oauth2RuntimeConfiguration login = loginConfiguration(tokenRequests);
			theUserOfThePerson(login);

			final MCPClientConfig config = new MCPClientConfig();
			config.setDescription("MCP test server read for a knowledge base");
			config.setBaseUrl(server.baseUrl);
			config.setMcpEndpoint("/mcp");
			config.setTransportType(MCPTransportType.STREAMABLE_HTTP);
			config.setAuthMode(McpAuthMode.IDENTITY_ASSERTION_GRANT);
			config.setOauth2LoginConfigurationCode(login.getRegistrationId());
			config.setExportingPrefix("kb-");

			// ---- checked and saved by an administrator connected with a password: nobody's session is used
			final OperationStatus<MCPClientConfig> checked = controller.testAndDiscovery(config);
			assertNotNull(checked.getResult(), "what the server announces is read: " + checked.getMessages());
			assertTrue(checked.getMessages().stream().anyMatch(m -> m.getSummary() != null
					&& m.getSummary().startsWith("7.") && m.getDetail().contains("listed 1 resource(s)")),
					"the check reads the server as the application: " + checked.getMessages());
			final OperationStatus<MCPClientConfig> saved = controller.insertMCPClientConfig(checked.getResult());
			assertNotNull(saved.getResult(), "the connection is saved: " + saved.getMessages());
			final String code = saved.getResult().getCode();
			final int tokensOfTheCheck = tokenRequests.clientsOfApplicationTokens.size();

			// ---- the tree of the data source editor
			final BrowseParam wholeServer = new BrowseParam();
			wholeServer.root = MCPClientNavigationUtil.toRoot(code, saved.getResult().getDescription(),
					saved.getResult().getBaseUrl());
			final OperationStatus<List<PathInfo>> tree = browsingController.browseMCPClientPath(wholeServer, code);
			assertFalse(tree.isHasErrorMessages(), "the resources are listed: " + tree.getMessages());
			assertEquals(1, tree.getResult().size(), "the resource of the server: " + tree.getResult());
			assertEquals(tokensOfTheCheck + 1, tokenRequests.clientsOfApplicationTokens.size(),
					"one token asked for the connection of the content handler");

			// ---- with nobody on the thread, as the ingestion runs, and on the same connection
			SecurityContextHolder.clearContext();
			final OperationStatus<List<PathInfo>> unattended = browsingService.browse(wholeServer,
					MCPClientBrowsingContext.of(code));
			assertFalse(unattended.isHasErrorMessages(), "listed with nobody connected: " + unattended.getMessages());
			assertEquals(1, unattended.getResult().size());
			assertEquals(tokensOfTheCheck + 1, tokenRequests.clientsOfApplicationTokens.size(),
					"the token kept is used again");

			// ---- every token of the application was asked by the client of the login, for itself; no grant of
			// a person was asked, and the server accepted nothing in the name of a person
			assertEquals(List.of(CLIENT_ID), tokenRequests.clientsOfApplicationTokens.stream().distinct().toList());
			assertEquals(0, tokenRequests.grants.get(), "no grant of a person was asked");
			assertEquals(0, tokenRequests.accessTokens.get(), "no access token of a person was asked");
			assertTrue(server.served.isEmpty(), "nothing was served in the name of a person: " + server.served);
			assertFalse(server.servedToTheApplication.isEmpty(), "the application was served");

			// ---- a token the server refuses is replaced once, as the one of a person is
			tokenRequests.revokeAccessTokens();
			final OperationStatus<List<PathInfo>> afterRefusal = browsingService.browse(wholeServer,
					MCPClientBrowsingContext.of(code));
			assertFalse(afterRefusal.isHasErrorMessages(), "a refused token is replaced: " + afterRefusal.getMessages());
			assertEquals(1, afterRefusal.getResult().size());
			assertEquals(tokensOfTheCheck + 2, tokenRequests.clientsOfApplicationTokens.size(), "one new token");

			// ---- the tools of the same connection are of the person: she checks it, and her call answers her
			final SecurityHeaderData header = tokenSessions.open(login, PERSON_EMAIL, PERSON_EMAIL,
					tokensFromKeycloak());
			final Authentication person = authentications.authenticateOauth2Token(login, header.getToken());
			SecurityContextHolder.getContext().setAuthentication(person);
			final OperationStatus<MCPClientConfig> asThePerson = controller.testAndDiscovery(saved.getResult());
			assertNotNull(asThePerson.getResult(), "the server is reached as the person: " + asThePerson.getMessages());
			// the administrator saves what her check read
			SecurityContextHolder.getContext().setAuthentication(administrator);
			final OperationStatus<MCPClientConfig> withTools = controller.updateMCPClientConfig(asThePerson.getResult());
			assertNotNull(withTools.getResult(), "the tools are saved: " + withTools.getMessages().stream()
					.map(m -> m.getSummary() + ": " + m.getDetail()).toList());
			SecurityContextHolder.getContext().setAuthentication(person);
			final ToolCallback tool = toolOf(withTools.getResult());
			final String answer = tool.call("{}");
			assertTrue(answer.contains(PERSON_EMAIL), "the server answers who is asking: " + answer);
			assertTrue(server.served.stream().allMatch(PERSON_EMAIL::equals),
					"every request made in the name of a person carries the token of that person: " + server.served);
			// the tree is still the one of the application while she is on the thread: what the ingestion reads
			final int servedToThePerson = server.served.size();
			final OperationStatus<List<PathInfo>> hers = browsingService.browse(wholeServer,
					MCPClientBrowsingContext.of(code));
			assertEquals(1, hers.getResult().size());
			assertEquals(servedToThePerson, server.served.size(), "the tree is not read in her name");

			// ---- with nobody connected a tool gets no token, the one of the application least of all
			SecurityContextHolder.clearContext();
			final int tokensOfTheApplication = tokenRequests.clientsOfApplicationTokens.size();
			final int servedToTheApplication = server.servedToTheApplication.size();
			final String nobody = tool.call("{}");
			assertTrue(nobody.startsWith("ERROR: "), nobody);
			assertFalse(nobody.contains(PERSON_EMAIL), nobody);
			assertEquals(tokensOfTheApplication, tokenRequests.clientsOfApplicationTokens.size(),
					"no token of the application is asked for a tool");
			assertEquals(servedToTheApplication, server.servedToTheApplication.size(),
					"and the server is not called as the application for a tool");
			assertEquals(servedToThePerson, server.served.size());
			assertNull(tokenRequests.failure, "every token request was as the specification wants it");
		} finally {
			SecurityContextHolder.getContext().setAuthentication(administrator);
			server.stop();
			tokenRequests.stop();
		}
	}

	// ------------------------------------------------------------------- what is set up

	/**
	 * The login configuration on Keycloak, a generic one: its token address is the
	 * stand-in's, which hands the renewals over to Keycloak and answers the grant
	 * request itself.
	 */
	/**
	 * A remote A2A agent behind an authorization server of its own, registered with
	 * the authentication "single sign-on of the person": the check finds the
	 * authorization server in the agent card and takes the address the calls go to
	 * as the resource; a call of a network of agents reaches the agent with a token
	 * issued for it in the name of the person the network runs for, whoever is on
	 * the thread that makes the call.
	 */
	@Test
	public void aRemoteA2AAgentReachedWithTheSingleSignOnIsCalledAsThePersonAsking() throws Exception {
		final TokenRequests tokenRequests = new TokenRequests(realmUrl());
		final ProtectedA2AAgent agent = new ProtectedA2AAgent(tokenRequests, tokenRequests.issuer());
		tokenRequests.resource = agent.endpoint();
		final Authentication administrator = SecurityContextHolder.getContext().getAuthentication();
		try {
			final Oauth2RuntimeConfiguration login = loginConfiguration(tokenRequests);
			final Oauth2RuntimeConfiguration agentClient = serverClientConfiguration(tokenRequests);
			theUserOfThePerson(login);
			final SecurityHeaderData header = tokenSessions.open(login, PERSON_EMAIL, PERSON_EMAIL,
					tokensFromKeycloak());
			final Authentication person = authentications.authenticateOauth2Token(login, header.getToken());
			assertEquals(PERSON_EMAIL, person.getName());

			final A2ARemoteAgentConfig config = new A2ARemoteAgentConfig();
			config.setDescription("A2A test agent reached with the single sign-on");
			config.setAgentCardUrl(agent.origin() + "/.well-known/agent-card.json");
			config.setAuthMode(A2AAuthMode.IDENTITY_ASSERTION_GRANT);
			config.setOauth2LoginConfigurationCode(login.getRegistrationId());
			config.setExportingPrefix("sso-agent-" + UUID.randomUUID().toString().substring(0, 8));

			// ---- the check before a client is chosen: the agent is found to have an authorization server of
			// its own, which the form then asks the client of
			final OperationStatus<A2ARemoteAgentConfig> withoutClient = a2aController.testAndDiscoveryA2AClientConfig(config);
			assertNotNull(withoutClient.getResult(), "what the agent declares is read: " + withoutClient.getMessages());
			assertEquals(Boolean.TRUE, withoutClient.getResult().getOauth2SeparateAuthorizationServer());
			config.setOauth2AuthenticatorCode(agentClient.getRegistrationId());

			// ---- the check pressed by an administrator connected with a password: what the agent declares is
			// read and kept, its skills too, the two token requests are left to who signs in
			final OperationStatus<A2ARemoteAgentConfig> readOnly = a2aController.testAndDiscoveryA2AClientConfig(config);
			assertNotNull(readOnly.getResult(), "what the agent declares is read: " + readOnly.getMessages());
			assertEquals(tokenRequests.issuer(), readOnly.getResult().getOauth2AuthorizationServer());
			assertEquals(agent.endpoint(), readOnly.getResult().getOauth2Resource());
			assertEquals(SCOPE, readOnly.getResult().getOauth2Scopes());
			assertEquals(1, readOnly.getResult().getSkills().size(), "the skills of the card are read");
			assertEquals(0, tokenRequests.grants.get(), "no grant was asked for who has no single sign-on session");
			assertTrue(agent.served.isEmpty(), "the agent accepted nothing in the name of a person");

			// ---- the check pressed by the person signed in: the real conditions of a call
			SecurityContextHolder.getContext().setAuthentication(person);
			final OperationStatus<A2ARemoteAgentConfig> checked = a2aController.testAndDiscoveryA2AClientConfig(config);
			assertNotNull(checked.getResult(), "the agent is reached as the person: " + checked.getMessages());
			assertFalse(checked.isHasErrorMessages(), "the check passes: " + checked.getMessages());
			assertEquals(1, tokenRequests.grants.get(), "one grant asked of the provider");
			assertEquals(1, tokenRequests.accessTokens.get(), "one access token asked of the agent's own");
			assertEquals(List.of(PERSON_EMAIL), agent.served, "the check called the agent once, as the person");
			assertTrue(agent.messages.isEmpty(), "the check sent the agent no message");
			checked.getResult().setEnabled(true);
			final OperationStatus<A2ARemoteAgentConfig> saved = a2aController.insertA2AClientConfig(checked.getResult());
			assertNotNull(saved.getResult(), "the agent is saved: " + saved.getMessages());

			// ---- a call as the person: the agent sees who is asking, with a token issued for it
			final String answer = textOf(a2aConnector.sendMessage(saved.getResult(), "who am I?", null));
			assertTrue(answer.contains(PERSON_EMAIL), "the agent answers who is asking: " + answer);
			final int grantsAfterTheFirstCall = tokenRequests.grants.get();
			final String again = textOf(a2aConnector.sendMessage(saved.getResult(), "who am I?", null));
			assertTrue(again.contains(PERSON_EMAIL), again);
			assertEquals(grantsAfterTheFirstCall, tokenRequests.grants.get(),
					"the access token is kept for the calls that follow");
			assertEquals(List.of(CLIENT_ID), tokenRequests.clientsOfGrants.stream().distinct().toList(),
					"the grant is asked as the login's client");
			assertEquals(List.of(SERVER_CLIENT_ID), tokenRequests.clientsOfAccessTokens.stream().distinct().toList(),
					"the access token is asked as the client registered for the agent");

			// ---- the agent stops accepting the token it was given: a new one is asked, once
			tokenRequests.revokeAccessTokens();
			final int accessTokensBefore = tokenRequests.accessTokens.get();
			final String afterRefusal = textOf(a2aConnector.sendMessage(saved.getResult(), "who am I?", null));
			assertTrue(afterRefusal.contains(PERSON_EMAIL), "a refused token is replaced: " + afterRefusal);
			assertEquals(accessTokensBefore + 1, tokenRequests.accessTokens.get(), "one new access token");

			// ---- as a network of agents calls it: the network runs for the person, whoever is on the thread
			final RemoteA2ANetworkAgentService inNetwork = new RemoteA2ANetworkAgentService(saved.getResult(),
					a2aConnector, runtimeBinder);
			final AgentNetworkParticipant participant = new AgentNetworkParticipant();
			participant.setAgentConfigCode("orders");
			final AgentsCollaborationSessionContext session = org.mockito.Mockito
					.mock(AgentsCollaborationSessionContext.class);
			org.mockito.Mockito.when(session.getId()).thenReturn(UUID.randomUUID().toString());
			final AgentsExchangeMessage<String> question = new AgentsExchangeMessage<>(session.getId(),
					MessageSemantic.EXECUTE_AND_SHARE_RESULT, "user", null, "orders", "who am I?", 0);
			final ReactiveIdentityUtil runsForThePerson = ReactiveIdentityUtil.create();
			SecurityContextHolder.getContext().setAuthentication(administrator);
			final List<AgentsExchangeMessage<String>> contribution = inNetwork.onMessage(null, new GAgentConfig(),
					question, 1, null, participant, null, session, null, runsForThePerson, null, null, null);
			assertTrue(contribution.get(0).getPayload().contains(PERSON_EMAIL),
					"the agent of a network is called as the person the network runs for: "
							+ contribution.get(0).getPayload());

			// ---- an administrator connected with a password: told to sign in, the agent not called
			final int servedBefore = agent.served.size();
			final int refusedBefore = agent.refused.get();
			final AgentException notSignedIn = org.junit.jupiter.api.Assertions.assertThrows(AgentException.class,
					() -> inNetwork.onMessage(null, new GAgentConfig(), question, 2, null, participant, null, session,
							null, ReactiveIdentityUtil.create(), null, null, null));
			assertTrue(notSignedIn.getMessage().contains("Log in with it and ask again"), notSignedIn.getMessage());
			// a network tells the person the message of the deepest cause of an agent that failed
			Throwable deepest = notSignedIn;
			while (deepest.getCause() != null) {
				deepest = deepest.getCause();
			}
			assertTrue(String.valueOf(deepest.getMessage()).contains("Log in with it and ask again"),
					"what the network tells the person is what to do: " + deepest.getMessage());
			assertEquals(servedBefore, agent.served.size(), "the agent is not called for them");
			assertEquals(refusedBefore, agent.refused.get(), "nor called without a token");
			assertTrue(agent.served.stream().allMatch(PERSON_EMAIL::equals),
					"every request the agent accepted carries the token of that person: " + agent.served);
			assertNull(tokenRequests.failure, "every token request was as the specification wants it");
		} finally {
			SecurityContextHolder.getContext().setAuthentication(administrator);
			agent.stop();
			tokenRequests.stop();
		}
	}

	private static String textOf(org.a2aproject.sdk.spec.EventKind answer) {
		StringBuilder text = new StringBuilder();
		if (answer instanceof org.a2aproject.sdk.spec.Message message) {
			for (org.a2aproject.sdk.spec.Part<?> part : message.parts()) {
				if (part instanceof org.a2aproject.sdk.spec.TextPart textPart) {
					text.append(textPart.text());
				}
			}
		}
		return text.toString();
	}

	private Oauth2RuntimeConfiguration loginConfiguration(TokenRequests tokenRequests) throws Exception {
		Oauth2ProviderConfig provider = new Oauth2ProviderConfig();
		provider.setProvider(AuthProvider.oauth2_generic);
		provider.setIssuerUri(realmUrl());
		provider.setAuthorizationUri(realmUrl() + "/protocol/openid-connect/auth");
		provider.setTokenUri(tokenRequests.providerTokenAddress());
		provider.setUserInfoUri(realmUrl() + "/protocol/openid-connect/userinfo");
		provider.setJwkSetUri(realmUrl() + "/protocol/openid-connect/certs");
		provider.setUserNameAttribute("email");
		GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId(CLIENT_ID);
		client.setSecret(CLIENT_SECRET);
		String registrationId = oauth2Configurations.insertOauth2Configuration(provider, client,
				Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC, Oauth2AuthorizationGrantType.AUTHORIZATION_CODE,
				Oauth2ConfigurationType.AUTHENTICATION, "Keycloak of the MCP single sign-on test", null, null);
		Oauth2RuntimeConfiguration configuration = oauth2ConfigurationsDao.findByCode(registrationId);
		assertNotNull(configuration, "the login configuration is stored");
		return configuration;
	}

	/** The client Gebo.ai is at the authorization server of the MCP server. */
	private Oauth2RuntimeConfiguration serverClientConfiguration(TokenRequests tokenRequests) throws Exception {
		Oauth2ProviderConfig provider = new Oauth2ProviderConfig();
		provider.setProvider(AuthProvider.oauth2_generic);
		provider.setIssuerUri(tokenRequests.issuer());
		provider.setAuthorizationUri(tokenRequests.issuer() + "/authorize");
		provider.setTokenUri(tokenRequests.serverTokenAddress());
		provider.setUserInfoUri(tokenRequests.issuer() + "/userinfo");
		provider.setUserNameAttribute("sub");
		GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId(SERVER_CLIENT_ID);
		client.setSecret(SERVER_CLIENT_SECRET);
		String registrationId = oauth2Configurations.insertOauth2Configuration(provider, client,
				Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC, Oauth2AuthorizationGrantType.AUTHORIZATION_CODE,
				Oauth2ConfigurationType.INTEGRATION, "Gebo.ai at the authorization server of the MCP test server", null,
				null);
		Oauth2RuntimeConfiguration configuration = oauth2ConfigurationsDao.findByCode(registrationId);
		assertNotNull(configuration, "the client of the server's authorization server is stored");
		return configuration;
	}

	/**
	 * The Gebo.ai user the person is, by e-mail, as the login would find them: a
	 * user of the login configuration of the test that runs.
	 */
	private void theUserOfThePerson(Oauth2RuntimeConfiguration login) {
		EditableUser known = usersAdminService.findUserByUsername(PERSON_EMAIL);
		if (known != null) {
			known.setOauth2RegistrationId(login.getRegistrationId());
			usersAdminService.updateUser(known);
			return;
		}
		EditableUser user = new EditableUser();
		user.setOauth2RegistrationId(login.getRegistrationId());
		user.setUsername(PERSON_EMAIL);
		user.setEmail(PERSON_EMAIL);
		user.setName("Anna");
		user.setSourname("Bianchi");
		user.setRoles(List.of("USER", "ADMIN"));
		user.setDisabled(false);
		user.setAuthProvider(AuthProvider.oauth2_generic);
		usersAdminService.insertUser(user, null);
	}

	/** What Keycloak issues to this installation's client for the person. */
	private ProviderTokens tokensFromKeycloak() throws Exception {
		Map<String, String> form = new LinkedHashMap<>();
		form.put("grant_type", "password");
		form.put("client_id", CLIENT_ID);
		form.put("client_secret", CLIENT_SECRET);
		form.put("username", PERSON);
		form.put("password", PERSON_PASSWORD);
		form.put("scope", "openid profile email");
		HttpResponse<String> response = http.send(
				HttpRequest.newBuilder(URI.create(realmUrl() + "/protocol/openid-connect/token"))
						.header("Content-Type", "application/x-www-form-urlencoded")
						.POST(HttpRequest.BodyPublishers.ofString(encoded(form))).build(),
				HttpResponse.BodyHandlers.ofString());
		assertEquals(200, response.statusCode(), "Keycloak issues the tokens of the login: " + response.body());
		JsonNode json = MAPPER.readTree(response.body());
		Instant now = Instant.now();
		Instant expiry = now.plusSeconds(json.path("expires_in").asLong());
		return new ProviderTokens(json.path("access_token").asString(), now, expiry, json.path("id_token").asString(),
				now, expiry, json.path("refresh_token").asString());
	}

	/** The tool of the test server as the agents are given it. */
	private ToolCallback toolOf(MCPClientConfig config) {
		final String name = config.getExportingPrefix() + TOOL;
		for (ToolCallback callback : toolsExporter.getToolCallbacks()) {
			if (name.equals(callback.getToolDefinition().name())) {
				return callback;
			}
		}
		throw new AssertionError("the tool " + name + " is given to the agents");
	}

	private static String encoded(Map<String, String> form) {
		StringBuilder body = new StringBuilder();
		for (Map.Entry<String, String> entry : form.entrySet()) {
			body.append(body.length() > 0 ? "&" : "").append(entry.getKey()).append('=')
					.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
		}
		return body.toString();
	}

	// ------------------------------------------------------------------- the token requests

	/**
	 * What answers the two token requests. At the token address of the login
	 * configuration it hands a renewal over to Keycloak and answers the request of a
	 * grant; at its own issuer it is the authorization server of the MCP server.
	 * For a server that relies on the provider itself, the provider's address
	 * redeems the grant too, for the client of the login.
	 */
	private static final class TokenRequests {
		final AtomicInteger grants = new AtomicInteger();
		final AtomicInteger accessTokens = new AtomicInteger();
		final AtomicInteger renewals = new AtomicInteger();
		final List<String> clientsOfGrants = Collections.synchronizedList(new ArrayList<>());
		final List<String> clientsOfAccessTokens = Collections.synchronizedList(new ArrayList<>());
		/** The clients that asked a token for themselves, with the client-credentials grant. */
		final List<String> clientsOfApplicationTokens = Collections.synchronizedList(new ArrayList<>());
		/** What starts the name the MCP server sees behind a token a client asked for itself. */
		static final String APPLICATION = "application ";
		/** The first request that was not as the specification wants it. */
		volatile String failure = null;
		volatile String lastSubjectToken = null;
		volatile String resource = null;
		/** Whom the grants are asked for; null: the authorization server of the MCP server at its own issuer. */
		volatile String audience = null;
		private final Map<String, String> personOfGrant = new ConcurrentHashMap<>();
		private final Map<String, String> personOfAccessToken = new ConcurrentHashMap<>();
		private final HttpServer server;
		private final String realmUrl;
		private final JwtDecoder keycloakTokens;
		private final HttpClient http = HttpClient.newHttpClient();

		TokenRequests(String realmUrl) throws IOException {
			this.realmUrl = realmUrl;
			this.keycloakTokens = NimbusJwtDecoder.withJwkSetUri(realmUrl + "/protocol/openid-connect/certs").build();
			server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
			server.createContext("/provider/token", this::providerToken);
			server.createContext("/as/token", this::serverToken);
			server.createContext("/.well-known/oauth-authorization-server/as", this::metadata);
			server.createContext("/.well-known/oauth-authorization-server/provider", this::providerMetadata);
			server.start();
		}

		String origin() {
			return "http://localhost:" + server.getAddress().getPort();
		}

		String issuer() {
			return origin() + "/as";
		}

		/** The provider, when it is the authorization server of the MCP server too. */
		String providerIssuer() {
			return origin() + "/provider";
		}

		String providerTokenAddress() {
			return origin() + "/provider/token";
		}

		String serverTokenAddress() {
			return issuer() + "/token";
		}

		String personOf(String accessToken) {
			return accessToken != null ? personOfAccessToken.get(accessToken) : null;
		}

		/** The server's authorization server takes back every access token it issued. */
		void revokeAccessTokens() {
			personOfAccessToken.clear();
		}

		void stop() {
			server.stop(0);
		}

		private void metadata(HttpExchange exchange) throws IOException {
			Map<String, Object> document = new LinkedHashMap<>();
			document.put("issuer", issuer());
			document.put("token_endpoint", serverTokenAddress());
			document.put("grant_types_supported", List.of(JWT_BEARER));
			document.put("authorization_grant_profiles_supported", List.of(ID_JAG_PROFILE));
			answer(exchange, 200, document);
		}

		private void providerMetadata(HttpExchange exchange) throws IOException {
			Map<String, Object> document = new LinkedHashMap<>();
			document.put("issuer", providerIssuer());
			document.put("token_endpoint", providerTokenAddress());
			document.put("grant_types_supported", List.of(TOKEN_EXCHANGE, JWT_BEARER));
			document.put("authorization_grant_profiles_supported", List.of(ID_JAG_PROFILE));
			answer(exchange, 200, document);
		}

		/** The token address of the login configuration. */
		private void providerToken(HttpExchange exchange) throws IOException {
			String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			Map<String, String> form = formOf(body);
			if (JWT_BEARER.equals(form.get("grant_type"))) {
				// the provider is the authorization server of the MCP server too: the client of the login redeems
				redeem(exchange, form, clientOf(exchange, CLIENT_ID, CLIENT_SECRET));
				return;
			}
			if ("client_credentials".equals(form.get("grant_type"))) {
				application(exchange, form, clientOf(exchange, CLIENT_ID, CLIENT_SECRET));
				return;
			}
			if (!TOKEN_EXCHANGE.equals(form.get("grant_type"))) {
				// a renewal of the login's tokens: Keycloak's own business
				renewals.incrementAndGet();
				try {
					HttpRequest.Builder forwarded = HttpRequest
							.newBuilder(URI.create(realmUrl + "/protocol/openid-connect/token"))
							.header("Content-Type", "application/x-www-form-urlencoded")
							.POST(HttpRequest.BodyPublishers.ofString(body));
					String authorization = exchange.getRequestHeaders().getFirst("Authorization");
					if (authorization != null) {
						forwarded.header("Authorization", authorization);
					}
					HttpResponse<byte[]> response = http.send(forwarded.build(), HttpResponse.BodyHandlers.ofByteArray());
					exchange.getResponseHeaders().add("Content-Type", "application/json");
					exchange.sendResponseHeaders(response.statusCode(), response.body().length);
					try (OutputStream out = exchange.getResponseBody()) {
						out.write(response.body());
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IOException(e);
				}
				return;
			}
			String client = clientOf(exchange, CLIENT_ID, CLIENT_SECRET);
			String wrong = client == null ? "the client of the login did not authenticate"
					: !ID_JAG.equals(form.get("requested_token_type")) ? "requested_token_type " + form.get("requested_token_type")
					: !ID_TOKEN.equals(form.get("subject_token_type")) ? "subject_token_type " + form.get("subject_token_type")
					: !(audience != null ? audience : issuer()).equals(form.get("audience"))
							? "audience " + form.get("audience")
					: !String.valueOf(resource).equals(form.get("resource")) ? "resource " + form.get("resource")
					: !SCOPE.equals(form.get("scope")) ? "scope " + form.get("scope") : null;
			String person = null;
			if (wrong == null) {
				try {
					// signed by Keycloak and not at its end, issued to this installation's client
					Jwt idToken = keycloakTokens.decode(form.get("subject_token"));
					if (idToken.getAudience() == null || !idToken.getAudience().contains(CLIENT_ID)) {
						wrong = "an ID token of another client: " + idToken.getAudience();
					}
					person = idToken.getClaimAsString("email");
				} catch (RuntimeException e) {
					wrong = "the subject token is not a valid ID token of Keycloak: " + e.getMessage();
				}
			}
			if (wrong != null) {
				refuse(exchange, "request 1", wrong);
				return;
			}
			grants.incrementAndGet();
			clientsOfGrants.add(client);
			lastSubjectToken = form.get("subject_token");
			String grant = "grant-" + UUID.randomUUID();
			personOfGrant.put(grant, person);
			Map<String, Object> answer = new LinkedHashMap<>();
			answer.put("issued_token_type", ID_JAG);
			answer.put("access_token", grant);
			answer.put("token_type", "N_A");
			answer.put("scope", SCOPE);
			answer.put("expires_in", 300);
			answer(exchange, 200, answer);
		}

		/** The token address of the MCP server's authorization server. */
		private void serverToken(HttpExchange exchange) throws IOException {
			Map<String, String> form = formOf(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			if ("client_credentials".equals(form.get("grant_type"))) {
				application(exchange, form, clientOf(exchange, SERVER_CLIENT_ID, SERVER_CLIENT_SECRET));
				return;
			}
			redeem(exchange, form, clientOf(exchange, SERVER_CLIENT_ID, SERVER_CLIENT_SECRET));
		}

		/** The client-credentials grant: an access token of the client itself, with no person in it. */
		private void application(HttpExchange exchange, Map<String, String> form, String client) throws IOException {
			String wrong = client == null ? "the client did not authenticate"
					: form.containsKey("assertion") || form.containsKey("subject_token") ? "a token of a person was sent"
					: !SCOPE.equals(form.get("scope")) ? "scope " + form.get("scope")
					: !String.valueOf(resource).equals(form.get("resource")) ? "resource " + form.get("resource") : null;
			if (wrong != null) {
				refuse(exchange, "the token of the application", wrong);
				return;
			}
			clientsOfApplicationTokens.add(client);
			String accessToken = "access-" + UUID.randomUUID();
			personOfAccessToken.put(accessToken, APPLICATION + client);
			Map<String, Object> answer = new LinkedHashMap<>();
			answer.put("access_token", accessToken);
			answer.put("token_type", "Bearer");
			answer.put("scope", SCOPE);
			answer.put("expires_in", 300);
			answer(exchange, 200, answer);
		}

		/** Request 2: the grant of the provider becomes an access token, for the client that authenticated. */
		private void redeem(HttpExchange exchange, Map<String, String> form, String client) throws IOException {
			// a grant is redeemed once
			String person = form.get("assertion") != null ? personOfGrant.remove(form.get("assertion")) : null;
			String wrong = client == null ? "the client did not authenticate"
					: !JWT_BEARER.equals(form.get("grant_type")) ? "grant_type " + form.get("grant_type")
					: person == null ? "an assertion the provider did not issue, or redeemed already" : null;
			if (wrong != null) {
				refuse(exchange, "request 2", wrong);
				return;
			}
			accessTokens.incrementAndGet();
			clientsOfAccessTokens.add(client);
			String accessToken = "access-" + UUID.randomUUID();
			personOfAccessToken.put(accessToken, person);
			Map<String, Object> answer = new LinkedHashMap<>();
			answer.put("access_token", accessToken);
			answer.put("token_type", "Bearer");
			answer.put("scope", SCOPE);
			answer.put("expires_in", 300);
			answer(exchange, 200, answer);
		}

		private void refuse(HttpExchange exchange, String request, String wrong) throws IOException {
			if (failure == null) {
				failure = request + ": " + wrong;
			}
			Map<String, Object> answer = new LinkedHashMap<>();
			answer.put("error", "invalid_grant");
			answer.put("error_description", wrong);
			answer(exchange, 400, answer);
		}

		/** The client id of a request authenticated with the Basic scheme by the expected client; null otherwise. */
		private static String clientOf(HttpExchange exchange, String clientId, String secret) {
			String authorization = exchange.getRequestHeaders().getFirst("Authorization");
			if (authorization == null || !authorization.startsWith("Basic ")) {
				return null;
			}
			String[] pair = new String(Base64.getDecoder().decode(authorization.substring(6)), StandardCharsets.UTF_8)
					.split(":", 2);
			return pair.length == 2 && clientId.equals(URLDecoder.decode(pair[0], StandardCharsets.UTF_8))
					&& secret.equals(URLDecoder.decode(pair[1], StandardCharsets.UTF_8)) ? clientId : null;
		}

		private static Map<String, String> formOf(String body) {
			Map<String, String> form = new LinkedHashMap<>();
			for (String pair : body.split("&")) {
				int at = pair.indexOf('=');
				if (at > 0) {
					form.put(URLDecoder.decode(pair.substring(0, at), StandardCharsets.UTF_8),
							URLDecoder.decode(pair.substring(at + 1), StandardCharsets.UTF_8));
				}
			}
			return form;
		}

		private static void answer(HttpExchange exchange, int status, Map<String, Object> document) throws IOException {
			byte[] body = MAPPER.writeValueAsBytes(document);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(status, body.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(body);
			}
		}
	}

	// ------------------------------------------------------------------- the MCP server

	/**
	 * An MCP server of the SDK on a web server of its own. It announces its
	 * authorization server to who comes without a token and accepts only the access
	 * tokens that one issued; its tool answers whose token the call carries.
	 */
	private static final class ProtectedMcpServer {
		private static final String PERSON_OF_THE_TOKEN = "person";
		/** Whose token each accepted request carried. */
		final List<String> served = Collections.synchronizedList(new ArrayList<>());
		/** The clients whose own token each request accepted with no person carried. */
		final List<String> servedToTheApplication = Collections.synchronizedList(new ArrayList<>());
		final AtomicInteger refused = new AtomicInteger();
		final String baseUrl;
		private final McpSyncServer server;
		private final Tomcat tomcat;

		ProtectedMcpServer(TokenRequests authorizationServer, String issuer) throws Exception {
			final HttpServletStreamableServerTransportProvider transport = HttpServletStreamableServerTransportProvider
					.builder().mcpEndpoint("/mcp")
					.contextExtractor(request -> McpTransportContext
							.create(Map.of(PERSON_OF_THE_TOKEN, String.valueOf(personOf(request, authorizationServer)))))
					.build();
			server = McpServer.sync(transport).serverInfo("protected test server", "1.0")
					.capabilities(McpSchema.ServerCapabilities.builder().tools(true).resources(false, false).build())
					.resources(new SyncResourceSpecification(
							McpSchema.Resource.builder("test://handbook", "handbook").mimeType("text/plain").build(),
							(exchange, request) -> new McpSchema.ReadResourceResult(List.of(
									new McpSchema.TextResourceContents(request.uri(), "text/plain", "The handbook, read by "
											+ exchange.transportContext().get(PERSON_OF_THE_TOKEN))))))
					.tools(List.of(SyncToolSpecification.builder()
							.tool(McpSchema.Tool.builder(TOOL, Map.of("type", "object", "properties", Map.of()))
									.description("Answers whose token the call carries").build())
							.callHandler((exchange, request) -> McpSchema.CallToolResult.builder()
									.addTextContent("You are " + exchange.transportContext().get(PERSON_OF_THE_TOKEN))
									.build())
							.build()))
					.build();
			try {
				TomcatURLStreamHandlerFactory.disable();
			} catch (IllegalStateException alreadySet) {
				// the factory is already in place in this JVM
			}
			tomcat = new Tomcat();
			final String baseDir = Files.createTempDirectory("mcp-protected-server").toString();
			tomcat.setBaseDir(baseDir);
			tomcat.setPort(0);
			tomcat.getConnector();
			final Context context = tomcat.addContext("", baseDir);
			final Filter guard = (request, response, chain) -> {
				final HttpServletRequest asked = (HttpServletRequest) request;
				final HttpServletResponse answer = (HttpServletResponse) response;
				final String origin = "http://localhost:" + asked.getLocalPort();
				if (asked.getRequestURI().startsWith("/.well-known/oauth-protected-resource")) {
					Map<String, Object> document = new LinkedHashMap<>();
					document.put("resource", origin + "/mcp");
					document.put("authorization_servers", List.of(issuer));
					document.put("scopes_supported", List.of(SCOPE));
					answer.setContentType("application/json");
					answer.getOutputStream().write(MAPPER.writeValueAsBytes(document));
					return;
				}
				final String person = personOf(asked, authorizationServer);
				if (person == null) {
					refused.incrementAndGet();
					answer.setStatus(401);
					answer.setHeader("WWW-Authenticate", "Bearer resource_metadata=\"" + origin
							+ "/.well-known/oauth-protected-resource/mcp\", scope=\"" + SCOPE + "\"");
					return;
				}
				if (person.startsWith(TokenRequests.APPLICATION)) {
					servedToTheApplication.add(person.substring(TokenRequests.APPLICATION.length()));
				} else {
					served.add(person);
				}
				chain.doFilter(request, response);
			};
			final FilterDef filter = new FilterDef();
			filter.setFilterName("guard");
			filter.setFilter(guard);
			filter.setAsyncSupported("true");
			context.addFilterDef(filter);
			final FilterMap mapping = new FilterMap();
			mapping.setFilterName("guard");
			mapping.addURLPattern("/*");
			context.addFilterMap(mapping);
			final Wrapper servlet = Tomcat.addServlet(context, "mcp", transport);
			servlet.setAsyncSupported(true);
			context.addServletMappingDecoded("/*", "mcp");
			tomcat.start();
			baseUrl = "http://localhost:" + tomcat.getConnector().getLocalPort();
		}

		String resource() {
			return baseUrl + "/mcp";
		}

		private static String personOf(HttpServletRequest request, TokenRequests authorizationServer) {
			String authorization = request.getHeader("Authorization");
			return authorization != null && authorization.startsWith("Bearer ")
					? authorizationServer.personOf(authorization.substring(7))
					: null;
		}

		void stop() throws Exception {
			server.close();
			tomcat.stop();
			tomcat.destroy();
		}
	}

	// ------------------------------------------------------------------- the A2A agent

	/**
	 * A remote A2A agent on a web server of its own. Its card, served to everyone,
	 * names its authorization server by an OpenID Connect scheme; the address the
	 * calls go to accepts only the access tokens that one issued, and answers a
	 * message with whose token the call carries.
	 */
	private static final class ProtectedA2AAgent {
		/** Whose token each accepted request carried. */
		final List<String> served = Collections.synchronizedList(new ArrayList<>());
		/** Whose token each message the agent was sent carried. */
		final List<String> messages = Collections.synchronizedList(new ArrayList<>());
		final AtomicInteger refused = new AtomicInteger();
		private final HttpServer server;

		ProtectedA2AAgent(TokenRequests authorizationServer, String issuer) throws IOException {
			server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
			server.createContext("/.well-known/agent-card.json", exchange -> {
				org.a2aproject.sdk.spec.AgentSkill skill = org.a2aproject.sdk.spec.AgentSkill.builder().id("whoami")
						.name("Who am I").description("Answers whose token the call carries").tags(List.of("test"))
						.examples(List.of()).inputModes(List.of("text/plain")).outputModes(List.of("text/plain"))
						.securityRequirements(List.of()).build();
				org.a2aproject.sdk.spec.AgentCard card = org.a2aproject.sdk.spec.AgentCard.builder()
						.name("Protected test agent").description("An agent behind an authorization server of its own")
						.version("1.0.0").url(endpoint()).preferredTransport("JSONRPC")
						.capabilities(org.a2aproject.sdk.spec.AgentCapabilities.builder().streaming(false)
								.pushNotifications(false).extendedAgentCard(false).extensions(List.of()).build())
						.defaultInputModes(List.of("text/plain")).defaultOutputModes(List.of("text/plain"))
						.skills(List.of(skill))
						.securitySchemes(Map.of("sso", org.a2aproject.sdk.spec.OpenIdConnectSecurityScheme.builder()
								.openIdConnectUrl(issuer + "/.well-known/openid-configuration").build()))
						.securityRequirements(List.of(
								new org.a2aproject.sdk.spec.SecurityRequirement(Map.of("sso", List.of(SCOPE)))))
						.supportedInterfaces(List.of()).signatures(List.of()).additionalInterfaces(List.of()).build();
				try {
					answer(exchange, 200, org.a2aproject.sdk.jsonrpc.common.json.JsonUtil.toJson(card));
				} catch (Exception e) {
					throw new IOException(e);
				}
			});
			server.createContext("/a2a", exchange -> {
				String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
				JsonNode request = MAPPER.readTree(body);
				String authorization = exchange.getRequestHeaders().getFirst("Authorization");
				String person = authorization != null && authorization.startsWith("Bearer ")
						? authorizationServer.personOf(authorization.substring(7))
						: null;
				if (person == null) {
					refused.incrementAndGet();
					exchange.getResponseHeaders().add("WWW-Authenticate", "Bearer realm=\"agent\"");
					exchange.sendResponseHeaders(401, -1);
					exchange.close();
					return;
				}
				served.add(person);
				try {
					if ("SendMessage".equals(request.path("method").asString())) {
						messages.add(person);
						org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageRequest inbound = org.a2aproject.sdk.jsonrpc.common.json.JsonUtil
								.fromJson(body, org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageRequest.class);
						org.a2aproject.sdk.spec.Message reply = org.a2aproject.sdk.spec.Message.builder()
								.role(org.a2aproject.sdk.spec.Message.Role.ROLE_AGENT)
								.messageId(UUID.randomUUID().toString())
								.parts(new org.a2aproject.sdk.spec.TextPart("You are " + person)).build();
						answer(exchange, 200, org.a2aproject.sdk.jsonrpc.common.json.JsonUtil.toJson(
								new org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageResponse(inbound.getId(), reply)));
					} else {
						// the extended card, which this agent has not
						answer(exchange, 200, "{\"jsonrpc\":\"2.0\",\"id\":" + request.path("id")
								+ ",\"error\":{\"code\":-32007,\"message\":\"Extended Agent Card is not configured\"}}");
					}
				} catch (IOException e) {
					throw e;
				} catch (Exception e) {
					throw new IOException(e);
				}
			});
			server.start();
		}

		String origin() {
			return "http://localhost:" + server.getAddress().getPort();
		}

		String endpoint() {
			return origin() + "/a2a";
		}

		private static void answer(HttpExchange exchange, int status, String json) throws IOException {
			byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(status, bytes.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(bytes);
			}
		}

		void stop() {
			server.stop(0);
		}
	}
}
