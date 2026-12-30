/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.mcpclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.mcpclients.config.McpClientsConfig;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTool;
import ai.gebo.architecture.mcpclients.model.MCPTransportType;
import ai.gebo.architecture.mcpclients.model.McpAuthMode;
import ai.gebo.architecture.mcpclients.repository.McpClientConfigRepository;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGIdentityAssertionCredentialService;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;
import ai.gebo.security.services.impl.GOauth2AuthorizationServerMetadataServiceImpl;
import ai.gebo.security.services.impl.GOauth2TokenEndpointClient;

/**
 * The MCP client in the mode of the single sign-on of the person, against a local
 * HTTP server that stands in for a streamable HTTP MCP server accepting only the
 * access tokens issued for it, with its protected resource metadata and the
 * metadata of its authorization server; the credential service is a stand-in that
 * issues a token for each session and records what it was asked. What is tried: the
 * token of each operation is the one of the person who asks it, a refused token is
 * renewed once, the check of a connection is the path of a call and asks its token
 * at that moment, and a person who cannot be given a token is told what to do.
 */
class McpClientIdentityAssertionTest {
	private static final String LOGIN = "company-sso";
	private static final String CLIENT = "client-at-the-server";
	private static final String USER = "anna.bianchi@example.com";
	private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*(\"[^\"]*\"|\\d+)");
	private static final Pattern METHOD = Pattern.compile("\"method\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern PROTOCOL = Pattern.compile("\"protocolVersion\"\\s*:\\s*\"([^\"]+)\"");

	/** A request the MCP endpoint received: its JSON-RPC method (or HTTP method) and its bearer token. */
	private record Received(String method, String bearer, int answered) {
	}

	private HttpServer server;
	private String baseUrl;
	private final List<Received> received = new CopyOnWriteArrayList<>();
	/** The access tokens the MCP server accepts. */
	private final Set<String> accepted = ConcurrentHashMap.newKeySet();
	/** Whether the server declares resources beside its tools. */
	private volatile boolean declaresResources = true;
	/** What the protected resource metadata say the resource is; null: the address of the endpoint. */
	private volatile String declaredResource = null;
	private volatile boolean listsJwtBearer = true;

	private FakeCredentials credentials;
	private IGOauth2RuntimeConfigurationDao configurations;

	/** Issues {@code <session>-token-<n>} for the session named by the presented token, and records the asks. */
	private static final class FakeCredentials implements IGIdentityAssertionCredentialService {
		private final List<String> asked = new CopyOnWriteArrayList<>();
		private final List<String> forgotten = new CopyOnWriteArrayList<>();
		private final ConcurrentHashMap<String, Credential> kept = new ConcurrentHashMap<>();
		private final ConcurrentHashMap<String, Integer> issued = new ConcurrentHashMap<>();
		private final List<Target> targets = new CopyOnWriteArrayList<>();
		private volatile IdentityAssertionGrantException failure = null;

		@Override
		public Credential forCurrentRequest(Target target, boolean fresh) throws IdentityAssertionGrantException {
			return forAuthentication(SecurityContextHolder.getContext().getAuthentication(), target, fresh);
		}

		@Override
		public Credential forAuthentication(Authentication authentication, Target target, boolean fresh)
				throws IdentityAssertionGrantException {
			targets.add(target);
			if (!(authentication instanceof JwtAuthenticationToken presented)) {
				throw new IdentityAssertionGrantException(Step.SESSION, Reason.NOT_A_SINGLE_SIGN_ON_SESSION,
						"The request presents no token of a single sign-on login");
			}
			if (failure != null) {
				throw failure;
			}
			String session = presented.getToken().getTokenValue();
			Credential known = fresh ? null : kept.get(session);
			if (known != null) {
				return known;
			}
			asked.add(session + (fresh ? " fresh" : ""));
			Credential credential = new Credential(session + "-token-" + issued.merge(session, 1, Integer::sum),
					Instant.now().plusSeconds(300), target.scope(), session, USER, false);
			kept.put(session, credential);
			return credential;
		}

		@Override
		public Credential forOwner(String username, Target target) {
			throw new UnsupportedOperationException();
		}

		@Override
		public void forget(Target target, String sessionId) {
			forgotten.add(sessionId);
			kept.remove(sessionId);
		}

		// the application itself: its tokens are application-token-<n>, kept apart from the ones of the sessions
		private final List<String> askedAsApplication = new CopyOnWriteArrayList<>();
		private final List<Target> applicationTargets = new CopyOnWriteArrayList<>();
		private final java.util.concurrent.atomic.AtomicInteger issuedToTheApplication = new java.util.concurrent.atomic.AtomicInteger();
		private final java.util.concurrent.atomic.AtomicInteger forgottenOfTheApplication = new java.util.concurrent.atomic.AtomicInteger();
		private volatile Credential keptForTheApplication = null;
		private volatile IdentityAssertionGrantException applicationFailure = null;

		@Override
		public Credential forApplication(Target target, boolean fresh) throws IdentityAssertionGrantException {
			applicationTargets.add(target);
			if (applicationFailure != null) {
				throw applicationFailure;
			}
			Credential known = fresh ? null : keptForTheApplication;
			if (known != null) {
				return known;
			}
			askedAsApplication.add(fresh ? "fresh" : "kept or new");
			keptForTheApplication = new Credential("application-token-" + issuedToTheApplication.incrementAndGet(),
					Instant.now().plusSeconds(300), target.scope(), null, null, false);
			return keptForTheApplication;
		}

		@Override
		public void forgetApplication(Target target) {
			forgottenOfTheApplication.incrementAndGet();
			keptForTheApplication = null;
		}
	}

	@BeforeEach
	void start() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		server.createContext("/mcp", this::mcp);
		server.createContext("/.well-known/oauth-protected-resource/mcp",
				exchange -> respond(exchange, 200, "application/json",
						"{\"resource\":\"" + (declaredResource != null ? declaredResource : baseUrl + "/mcp")
								+ "\",\"authorization_servers\":[\"" + baseUrl + "/as\"],"
								+ "\"scopes_supported\":[\"mcp:tools\",\"mcp:read\"]}"));
		server.createContext("/.well-known/oauth-authorization-server/as",
				exchange -> respond(exchange, 200, "application/json",
						"{\"issuer\":\"" + baseUrl + "/as\",\"token_endpoint\":\"" + baseUrl + "/as/token\","
								+ "\"grant_types_supported\":[\"authorization_code\""
								+ (listsJwtBearer ? ",\"urn:ietf:params:oauth:grant-type:jwt-bearer\"" : "") + "]}"));
		server.createContext("/.well-known/oauth-authorization-server/idp",
				exchange -> respond(exchange, 200, "application/json",
						"{\"issuer\":\"" + baseUrl + "/idp\",\"token_endpoint\":\"" + baseUrl + "/idp/token\","
								+ "\"identity_chaining_requested_token_types_supported\":"
								+ "[\"urn:ietf:params:oauth:token-type:id-jag\"]}"));
		server.start();

		credentials = new FakeCredentials();
		configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		Oauth2RuntimeConfiguration login = new Oauth2RuntimeConfiguration();
		login.setRegistrationId(LOGIN);
		login.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		Oauth2ProviderConfig provider = new Oauth2ProviderConfig();
		provider.setIssuerUri(baseUrl + "/idp");
		provider.setTokenUri(baseUrl + "/idp/token");
		login.setProviderConfig(provider);
		when(configurations.findByCode(LOGIN)).thenReturn(login);
		Oauth2RuntimeConfiguration client = new Oauth2RuntimeConfiguration();
		client.setRegistrationId(CLIENT);
		client.setConfigurationType(Oauth2ConfigurationType.INTEGRATION);
		Oauth2ProviderConfig atServer = new Oauth2ProviderConfig();
		atServer.setTokenUri(baseUrl + "/as/token");
		client.setProviderConfig(atServer);
		when(configurations.findByCode(CLIENT)).thenReturn(client);
	}

	@AfterEach
	void stop() {
		SecurityContextHolder.clearContext();
		server.stop(0);
	}

	/** The MCP endpoint: 401 with its challenge unless the bearer token is one it accepts. */
	private void mcp(HttpExchange exchange) throws IOException {
		String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		String authorization = exchange.getRequestHeaders().getFirst("Authorization");
		String bearer = authorization != null && authorization.startsWith("Bearer ")
				? authorization.substring("Bearer ".length())
				: null;
		Matcher method = METHOD.matcher(body);
		String name = method.find() ? method.group(1) : exchange.getRequestMethod();
		if (bearer == null || !accepted.contains(bearer)) {
			received.add(new Received(name, bearer, 401));
			exchange.getResponseHeaders().add("WWW-Authenticate", "Bearer resource_metadata=\"" + baseUrl
					+ "/.well-known/oauth-protected-resource/mcp\", scope=\"mcp:tools\"");
			respond(exchange, 401, "text/plain", "Unauthorized");
			return;
		}
		if (!"POST".equals(exchange.getRequestMethod())) {
			received.add(new Received(name, bearer, 405));
			respond(exchange, 405, "text/plain", "");
			return;
		}
		Matcher id = ID.matcher(body);
		if (!id.find()) {
			received.add(new Received(name, bearer, 202));
			exchange.sendResponseHeaders(202, -1);
			exchange.close();
			return;
		}
		received.add(new Received(name, bearer, 200));
		String result;
		switch (name) {
		case "initialize" -> {
			Matcher protocol = PROTOCOL.matcher(body);
			String version = protocol.find() ? protocol.group(1) : "2025-06-18";
			result = "{\"protocolVersion\":\"" + version + "\",\"capabilities\":{\"tools\":{}"
					+ (declaresResources ? ",\"resources\":{}" : "") + "},"
					+ "\"serverInfo\":{\"name\":\"stub\",\"version\":\"1.0.0\"}}";
		}
		case "tools/list" -> result = "{\"tools\":[{\"name\":\"whoami\",\"description\":\"Who is calling\","
				+ "\"inputSchema\":{\"type\":\"object\",\"properties\":{}}}]}";
		case "tools/call" -> result = "{\"content\":[{\"type\":\"text\",\"text\":\"called with " + bearer + "\"}]}";
		case "resources/list" -> result = "{\"resources\":[{\"uri\":\"crm://handbook\",\"name\":\"handbook\"}]}";
		default -> result = "{}";
		}
		respond(exchange, 200, "application/json",
				"{\"jsonrpc\":\"2.0\",\"id\":" + id.group(1) + ",\"result\":" + result + "}");
	}

	private static void respond(HttpExchange exchange, int status, String contentType, String body) throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", contentType);
		exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
		if (bytes.length > 0) {
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(bytes);
			}
		} else {
			exchange.close();
		}
	}

	// ---------------------------------------------------------------------

	private McpClientConnector connector() {
		McpClientsConfig clientsConfig = new McpClientsConfig();
		clientsConfig.setHandshakeTimeoutSeconds(20);
		clientsConfig.setRequestTimeoutSeconds(20);
		return new McpClientConnector(null, null, null, null, null, null, clientsConfig, credentials);
	}

	private McpClientPool pool() {
		IGSecurityService security = mock(IGSecurityService.class);
		UserInfos user = mock(UserInfos.class);
		when(user.getUsername()).thenReturn(USER);
		when(security.getCurrentUser()).thenReturn(user);
		return new McpClientPool(connector(), security, new McpClientsConfig());
	}

	private McpClientManagementServiceImpl management() {
		GOauth2TokenEndpointClient http = new GOauth2TokenEndpointClient(
				(org.springframework.beans.factory.ObjectProvider<io.micrometer.observation.ObservationRegistry>) null);
		McpClientConfigRepository repository = mock(McpClientConfigRepository.class);
		when(repository.findById(org.mockito.ArgumentMatchers.anyString())).thenReturn(Optional.empty());
		return new McpClientManagementServiceImpl(repository, null, connector(), new McpIdentityAssertionDiscovery(http,
				new GOauth2AuthorizationServerMetadataServiceImpl(http), configurations));
	}

	/** A connection as the form sends it before the check: neither authorization server nor resource yet. */
	private MCPClientConfig formConfig() {
		MCPClientConfig config = new MCPClientConfig();
		config.setBaseUrl(baseUrl);
		config.setMcpEndpoint("/mcp");
		config.setTransportType(MCPTransportType.STREAMABLE_HTTP);
		config.setAuthMode(McpAuthMode.IDENTITY_ASSERTION_GRANT);
		config.setOauth2LoginConfigurationCode(LOGIN);
		config.setOauth2AuthenticatorCode(CLIENT);
		config.setExportingPrefix("crm_");
		return config;
	}

	/** A stored connection, with what the check found. */
	private MCPClientConfig storedConfig() {
		MCPClientConfig config = formConfig();
		config.setCode("crm");
		config.setOauth2AuthorizationServer(baseUrl + "/as");
		config.setOauth2Resource(baseUrl + "/mcp");
		config.setOauth2Scopes("mcp:tools");
		return config;
	}

	/** The request of a person signed in with the single sign-on, in the session given. */
	private static void signedIn(String session) {
		Jwt jwt = Jwt.withTokenValue(session).header("alg", "RS256").subject(USER).build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of(), USER));
	}

	private McpRemoteToolCallback whoami(McpClientPool pool, MCPClientConfig config) {
		return new McpRemoteToolCallback(pool, config, "crm_whoami", "whoami", "Who is calling", null);
	}

	/** The tokens of the people a method was asked with: the requests of the application are in {@link #applicationBearersOf}. */
	private List<String> bearersOf(String method) {
		return received.stream().filter(request -> request.method().equals(method)).map(Received::bearer)
				.filter(bearer -> bearer == null || !bearer.startsWith("application-")).toList();
	}

	private List<String> applicationBearersOf(String method) {
		return received.stream().filter(request -> request.method().equals(method)).map(Received::bearer)
				.filter(bearer -> bearer != null && bearer.startsWith("application-")).toList();
	}

	private static GUserMessage message(OperationStatus<?> status, String summaryStart) {
		return status.getMessages().stream().filter(m -> m.getSummary() != null && m.getSummary().startsWith(summaryStart))
				.findFirst().orElseThrow(() -> new AssertionError(summaryStart + " not in " + status.getMessages()));
	}

	// --------------------------------------------------------------------- the application itself

	private static int resourcesOf(io.modelcontextprotocol.client.McpSyncClient client) {
		return client.listResources().resources().size();
	}

	private static String whoamiOn(io.modelcontextprotocol.client.McpSyncClient client) {
		io.modelcontextprotocol.spec.McpSchema.CallToolResult result = client
				.callTool(new io.modelcontextprotocol.spec.McpSchema.CallToolRequest("whoami", java.util.Map.of()));
		return ((io.modelcontextprotocol.spec.McpSchema.TextContent) result.content().get(0)).text();
	}

	/** A work no person asks, as the ingestion of a knowledge base: the server is read with the token of the application. */
	@Test
	void aWorkNoPersonAsksReadsTheServerAsTheApplication() throws Exception {
		accepted.add("application-token-1");
		SecurityContextHolder.clearContext();
		McpClientPool pool = pool();

		assertEquals(1, pool.executeAsApplication(storedConfig(), McpClientIdentityAssertionTest::resourcesOf));
		assertEquals(1, pool.executeAsApplication(storedConfig(), McpClientIdentityAssertionTest::resourcesOf));

		// one connection, one token, asked with the client of the connection; no session was looked for
		assertEquals(List.of("application-token-1"), applicationBearersOf("initialize"));
		assertEquals(List.of("application-token-1", "application-token-1"), applicationBearersOf("resources/list"));
		assertEquals(List.of("kept or new"), credentials.askedAsApplication);
		assertEquals(CLIENT, credentials.applicationTargets.get(0).clientConfigurationCode());
		assertEquals(baseUrl + "/mcp", credentials.applicationTargets.get(0).resource());
		assertTrue(credentials.asked.isEmpty(), String.valueOf(credentials.asked));
		assertTrue(credentials.targets.isEmpty());
		pool.destroy();
	}

	/**
	 * The connection of the application and the ones of the people never meet: a call
	 * of a tool is of who asks it, also while the application reads the server, and
	 * with nobody connected a tool gets no token at all.
	 */
	@Test
	void theConnectionOfTheApplicationIsNeverTheOneOfAPerson() throws Exception {
		accepted.addAll(Set.of("anna-token-1", "application-token-1"));
		McpClientPool pool = pool();
		MCPClientConfig stored = storedConfig();
		signedIn("anna");

		assertEquals("called with anna-token-1", whoami(pool, stored).call("{}"));
		// whoever is on the thread, the entry of the application presents the token of the application
		assertEquals("called with application-token-1",
				pool.executeAsApplication(stored, McpClientIdentityAssertionTest::whoamiOn));
		assertEquals("called with anna-token-1", whoami(pool, stored).call("{}"));
		assertEquals(List.of("anna-token-1"), bearersOf("initialize"));
		assertEquals(List.of("application-token-1"), applicationBearersOf("initialize"));

		// nobody connected: the tool is told to log in, and the token of the application is not what it gets
		SecurityContextHolder.clearContext();
		int asked = credentials.applicationTargets.size();
		String answer = whoami(pool, stored).call("{}");
		assertTrue(answer.startsWith(ai.gebo.architecture.ai.service.IGExternalToolCallback.FAILURE), answer);
		assertTrue(answer.contains("single sign-on of the organization"), answer);
		assertEquals(asked, credentials.applicationTargets.size());
		assertEquals(List.of("anna-token-1", "anna-token-1"), bearersOf("tools/call"));
		pool.destroy();
	}

	/** A token of the application the server refuses is dropped and the request made once more with a new one. */
	@Test
	void aRefusedTokenOfTheApplicationIsReplacedOnce() throws Exception {
		accepted.add("application-token-2");
		McpClientPool pool = pool();

		assertEquals(1, pool.executeAsApplication(storedConfig(), McpClientIdentityAssertionTest::resourcesOf));

		assertEquals(1, credentials.forgottenOfTheApplication.get());
		assertEquals(List.of("application-token-1", "application-token-2"), applicationBearersOf("initialize"));
		assertTrue(credentials.forgotten.isEmpty());
		pool.destroy();
	}

	/** When the authorization server gives the application no token, the reading says so and what to ask. */
	@Test
	void aRefusalToTheApplicationIsTheAnswerOfTheReading() {
		credentials.applicationFailure = new IdentityAssertionGrantException(Step.APPLICATION, Reason.REFUSED,
				"unauthorized_client", "Client not enabled for the grant", "refused", null);
		McpClientPool pool = pool();
		MCPClientConfig stored = storedConfig();

		Exception e = org.junit.jupiter.api.Assertions.assertThrows(Exception.class,
				() -> pool.executeAsApplication(stored, McpClientIdentityAssertionTest::resourcesOf));

		String said = McpClientConnector.describePersonCredentialFailure(e, stored);
		assertTrue(said.contains("gave no token to the application Gebo.ai"), said);
		assertTrue(said.contains("unauthorized_client (Client not enabled for the grant)"), said);
		assertTrue(said.contains("the client '" + CLIENT + "'"), said);
		// not a connection that dropped: asked once
		assertEquals(1, credentials.applicationTargets.size());
		assertTrue(received.isEmpty(), "the server is not called: " + received);
		pool.destroy();
	}

	/** The check ends with what a data source of a knowledge base meets, and keeps its outcome whatever that is. */
	@Test
	void theCheckReadsTheServerAsADataSourceOfAKnowledgeBaseDoes() {
		accepted.addAll(Set.of("admin-token-1", "admin-token-2", "admin-token-3", "admin-token-4",
				"application-token-1"));
		signedIn("admin");

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(formConfig());

		assertFalse(status.isHasErrorMessages(), String.valueOf(status.getMessages()));
		assertTrue(message(status, "7.").getDetail().contains("listed 1 resource(s)"), message(status, "7.").getDetail());
		assertTrue(message(status, "7.").getDetail().contains("the client '" + CLIENT + "'"));
		// asked at that moment, as the token of the person is
		assertEquals(List.of("fresh"), credentials.askedAsApplication);
		assertEquals(List.of("application-token-1"), applicationBearersOf("resources/list"));

		// the server does not take the token of the application: said, and the check is as it was
		accepted.remove("application-token-1");
		OperationStatus<MCPClientConfig> refusedByTheServer = management().testAndDiscovery(formConfig());
		assertFalse(refusedByTheServer.isHasErrorMessages(), String.valueOf(refusedByTheServer.getMessages()));
		assertEquals(List.of("whoami"), refusedByTheServer.getResult().getTools().stream().map(MCPTool::getName).toList());
		assertTrue(message(refusedByTheServer, "7.").getDetail().contains("refused the token of the application"),
				message(refusedByTheServer, "7.").getDetail());
		assertTrue(message(refusedByTheServer, "MCP server reachable") != null);

		// the authorization server gives the application no token: said with what to ask
		credentials.applicationFailure = new IdentityAssertionGrantException(Step.APPLICATION, Reason.REFUSED,
				"unauthorized_client", null, "refused", null);
		OperationStatus<MCPClientConfig> noToken = management().testAndDiscovery(formConfig());
		assertFalse(noToken.isHasErrorMessages(), String.valueOf(noToken.getMessages()));
		assertTrue(message(noToken, "7.").getDetail().contains("client-credentials grant"), message(noToken, "7.").getDetail());

		// a server of tools only: nothing to publish, and it is said so
		credentials.applicationFailure = null;
		declaresResources = false;
		accepted.add("application-token-" + (credentials.issuedToTheApplication.get() + 1));
		OperationStatus<MCPClientConfig> toolsOnly = management().testAndDiscovery(formConfig());
		assertTrue(message(toolsOnly, "7.").getDetail().contains("no resources to publish"), message(toolsOnly, "7.").getDetail());
	}

	/** Every other connection has one credential for all its uses: the entry of the application changes nothing there. */
	@Test
	void onlyAConnectionOfTheSingleSignOnOfThePersonIsReadAsTheApplication() {
		MCPClientConfig other = storedConfig();
		other.setAuthMode(McpAuthMode.API_KEY);
		assertFalse(McpClientConnector.readsAsApplication(other));
		other.setAuthMode(McpAuthMode.NONE);
		assertFalse(McpClientConnector.readsAsApplication(other));
		assertTrue(McpClientConnector.readsAsApplication(storedConfig()));
		org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
				() -> connector().connectAndInitializeAsApplication(other, false));
		assertTrue(credentials.applicationTargets.isEmpty());
	}

	// --------------------------------------------------------------------- the calls of the tools

	/** One pooled connection for the person, and on it each call with the token of the session that asks it. */
	@Test
	void eachCallCarriesTheTokenOfTheSessionThatAsksIt() {
		accepted.addAll(Set.of("morning-token-1", "afternoon-token-1"));
		McpClientPool pool = pool();
		McpRemoteToolCallback tool = whoami(pool, storedConfig());

		signedIn("morning");
		assertEquals("called with morning-token-1", tool.call("{}"));
		signedIn("afternoon");
		assertEquals("called with afternoon-token-1", tool.call("{}"));
		signedIn("morning");
		assertEquals("called with morning-token-1", tool.call("{}"));

		// one connection: opened once, by the first session
		assertEquals(List.of("morning-token-1"), bearersOf("initialize"));
		assertEquals(List.of("morning-token-1", "afternoon-token-1", "morning-token-1"), bearersOf("tools/call"));
		// each session was asked a token once: the others came from what is kept
		assertEquals(List.of("morning", "afternoon"), credentials.asked);
		// what the token is asked for is what the connection stores
		IGIdentityAssertionCredentialService.Target target = credentials.targets.get(0);
		assertEquals("crm", target.connection());
		assertEquals(LOGIN, target.loginRegistrationId());
		assertEquals(CLIENT, target.clientConfigurationCode());
		assertEquals(baseUrl + "/as", target.authorizationServer());
		assertEquals(baseUrl + "/mcp", target.resource());
		assertEquals("mcp:tools", target.scope());
		pool.destroy();
	}

	/** The server refuses a token it accepted before: it is dropped, and the same request made again with a new one. */
	@Test
	void aRefusedTokenIsDroppedAndTheRequestMadeOnceMoreWithANewOne() {
		accepted.add("morning-token-1");
		McpClientPool pool = pool();
		McpRemoteToolCallback tool = whoami(pool, storedConfig());
		signedIn("morning");
		assertEquals("called with morning-token-1", tool.call("{}"));

		// the server ends the first token and accepts the next
		accepted.clear();
		accepted.add("morning-token-2");
		assertEquals("called with morning-token-2", tool.call("{}"));

		assertEquals(List.of("morning"), credentials.forgotten);
		assertEquals(List.of("morning-token-1", "morning-token-1", "morning-token-2"), bearersOf("tools/call"));
		// the connection was not opened again
		assertEquals(1, bearersOf("initialize").size());
		pool.destroy();
	}

	/** A server that goes on refusing: one new token is tried, then the refusal is the answer of the tool. */
	@Test
	void aServerThatGoesOnRefusingIsAnsweredAfterOneNewToken() {
		accepted.add("morning-token-1");
		McpClientPool pool = pool();
		McpRemoteToolCallback tool = whoami(pool, storedConfig());
		signedIn("morning");
		tool.call("{}");
		accepted.clear();
		received.clear();

		String answer = tool.call("{}");

		assertTrue(answer.startsWith(ai.gebo.architecture.ai.service.IGExternalToolCallback.FAILURE), answer);
		assertEquals(List.of("morning-token-1", "morning-token-2"), bearersOf("tools/call"));
		assertTrue(bearersOf("initialize").isEmpty(), "no other connection is opened: " + received);
		assertEquals(List.of("morning", "morning"), credentials.asked);
		pool.destroy();
	}

	/** Logged in with a password: no token, no request to the server, and what to do. */
	@Test
	void aPersonWithoutASingleSignOnSessionIsToldToLogInWithIt() {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(USER, "a-local-jwt", List.of()));
		McpClientPool pool = pool();

		String answer = whoami(pool, storedConfig()).call("{}");

		assertTrue(answer.startsWith(ai.gebo.architecture.ai.service.IGExternalToolCallback.FAILURE), answer);
		assertTrue(answer.contains("single sign-on of the organization"), answer);
		assertTrue(answer.contains("'" + LOGIN + "'"), answer);
		assertTrue(received.isEmpty(), "the server is not called: " + received);
		pool.destroy();
	}

	/** A refusal of the identity provider is told with its code, and not tried on another connection. */
	@Test
	void aRefusalOfTheIdentityProviderIsTheAnswerOfTheTool() {
		credentials.failure = new IdentityAssertionGrantException(Step.GRANT, Reason.REFUSED, "access_denied",
				"the policy does not allow this server", "refused", null);
		signedIn("morning");
		McpClientPool pool = pool();

		String answer = whoami(pool, storedConfig()).call("{}");

		assertTrue(answer.contains("the identity provider does not allow this server for this person"), answer);
		assertTrue(answer.contains("access_denied"), answer);
		assertTrue(answer.contains("the policy does not allow this server"), answer);
		assertEquals(1, credentials.targets.size(), "asked once");
		assertTrue(received.isEmpty());
		pool.destroy();
	}

	/** A connection saved before its check has neither authorization server nor resource: it says so. */
	@Test
	void aConnectionNeverCheckedSaysTheCheckFindsItsAuthorizationServer() {
		signedIn("morning");
		MCPClientConfig config = formConfig();
		config.setCode("crm");
		McpClientPool pool = pool();

		String answer = whoami(pool, config).call("{}");

		assertTrue(answer.contains("the connection check finds them"), answer);
		assertTrue(credentials.targets.isEmpty());
		assertTrue(received.isEmpty());
		pool.destroy();
	}

	/** An address changed after the check: the token of the server checked then is not asked for the new address. */
	@Test
	void anAddressChangedAfterTheCheckAsksNoTokenUntilItIsCheckedAgain() {
		signedIn("morning");
		MCPClientConfig config = storedConfig();
		config.setOauth2Resource("http://another-server.example/mcp");
		McpClientPool pool = pool();

		String answer = whoami(pool, config).call("{}");

		assertTrue(answer.contains("not the one of the MCP server the connection check found"), answer);
		assertTrue(credentials.targets.isEmpty());
		assertTrue(received.isEmpty());
		pool.destroy();
	}

	// --------------------------------------------------------------------- the check

	/** The check finds the authorization server and the resource, asks a token at that moment and reads the tools. */
	@Test
	void theCheckDiscoversAsksATokenNowAndReadsTheTools() {
		accepted.addAll(Set.of("admin-token-1", "admin-token-2"));
		signedIn("admin");
		McpClientManagementServiceImpl management = management();

		OperationStatus<MCPClientConfig> status = management.testAndDiscovery(formConfig());

		assertFalse(status.isHasErrorMessages(), String.valueOf(status.getMessages()));
		MCPClientConfig checked = status.getResult();
		assertEquals(baseUrl + "/as", checked.getOauth2AuthorizationServer());
		assertEquals(baseUrl + "/mcp", checked.getOauth2Resource());
		// left empty in the form: the scope of the server's challenge
		assertEquals("mcp:tools", checked.getOauth2Scopes());
		// the authorization server is not the provider of the login: the form shows the client chosen there
		assertEquals(Boolean.TRUE, checked.getOauth2SeparateAuthorizationServer());
		assertEquals(List.of("whoami"), checked.getTools().stream().map(MCPTool::getName).toList());
		assertTrue(message(status, "1.").getDetail().contains("HTTP 401"), message(status, "1.").getDetail());
		assertTrue(message(status, "2.").getDetail().contains(baseUrl + "/as"));
		// the grant type is listed and the profile is not: said, and tried all the same
		assertTrue(message(status, "3.").getDetail().contains("The profile is not listed"));
		assertTrue(message(status, "4.").getDetail().contains("lists the identity assertion grant"));
		// the first request is the check's own, without a credential
		assertEquals(new Received("GET", null, 401), received.get(0));
		assertEquals(List.of("admin-token-1"), bearersOf("initialize"));
		assertEquals(List.of("admin-token-1"), bearersOf("tools/list"));
		assertEquals(List.of("admin fresh"), credentials.asked);

		// pressed again: nothing comes from what is kept
		management.testAndDiscovery(formConfig());
		assertEquals(List.of("admin fresh", "admin fresh"), credentials.asked);
		assertEquals(List.of("admin-token-1", "admin-token-2"), bearersOf("initialize"));
	}

	/** Scopes written in the form are kept as written. */
	@Test
	void theCheckKeepsTheScopesOfTheForm() {
		accepted.add("admin-token-1");
		signedIn("admin");
		MCPClientConfig config = formConfig();
		config.setOauth2Scopes("mcp:read");

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(config);

		assertEquals("mcp:read", status.getResult().getOauth2Scopes());
		assertEquals("mcp:read", credentials.targets.get(0).scope());
	}

	/** An administrator signed in with a password: what needs no person is done and kept, the rest is said. */
	@Test
	void theCheckByAnAdministratorNotSignedInThroughTheLoginDoesWhatNeedsNoPerson() {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken("admin", "a-local-jwt", List.of()));

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(formConfig());

		assertFalse(status.isHasErrorMessages(), String.valueOf(status.getMessages()));
		assertNotNull(status.getResult());
		assertEquals(baseUrl + "/as", status.getResult().getOauth2AuthorizationServer());
		assertEquals(baseUrl + "/mcp", status.getResult().getOauth2Resource());
		assertTrue(message(status, "5.").getDetail().contains("when you are signed in to Gebo.ai through the login"));
		// in the name of a person the server was asked once, without a credential
		assertEquals(List.of(new Received("GET", null, 401)), received.stream()
				.filter(request -> request.bearer() == null || !request.bearer().startsWith("application-")).toList());
		// what a data source of a knowledge base meets needs no person: it was tried
		assertTrue(message(status, "7.").getDetail().contains("refused the token of the application"),
				message(status, "7.").getDetail());
	}

	/** Metadata for another resource are not used: no token is asked for a resource the server is not. */
	@Test
	void metadataForAnotherResourceStopTheCheck() {
		declaredResource = "https://another.example.com/mcp";
		signedIn("admin");

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(formConfig());

		assertTrue(status.isHasErrorMessages());
		assertNull(status.getResult());
		assertTrue(message(status, "2.").getDetail().contains("https://another.example.com/mcp"));
		assertTrue(credentials.targets.isEmpty(), "no token asked");
	}

	/** An authorization server that lists neither the profile nor the grant type stops the check. */
	@Test
	void anAuthorizationServerWithoutTheGrantStopsTheCheck() {
		listsJwtBearer = false;
		signedIn("admin");

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(formConfig());

		assertTrue(status.isHasErrorMessages());
		assertTrue(message(status, "3.").getDetail().contains("lists neither the grant profile nor the JWT bearer"));
		assertTrue(credentials.targets.isEmpty(), "no token asked");
	}

	/** The refusal of a step is shown with its step and its code. */
	@Test
	void theCheckShowsWhereTheFlowStopped() {
		credentials.failure = new IdentityAssertionGrantException(Step.REDEMPTION, Reason.REFUSED, "invalid_grant",
				"User not found", "refused", null);
		signedIn("admin");

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(formConfig());

		assertTrue(status.isHasErrorMessages());
		assertNull(status.getResult());
		GUserMessage stopped = message(status, "5. The access token");
		assertTrue(stopped.getDetail().contains("did not accept the grant"), stopped.getDetail());
		assertTrue(stopped.getDetail().contains("User not found"), stopped.getDetail());
	}

	/** The mode needs its login configuration, on check and on save; the client is the one of the login when none is chosen. */
	@Test
	void theModeNeedsItsLoginConfiguration() {
		MCPClientConfig config = formConfig();
		config.setOauth2LoginConfigurationCode(" ");
		config.setOauth2AuthenticatorCode(null);

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(config);

		assertTrue(status.getMessages().stream().anyMatch(m -> "Missing login configuration".equals(m.getSummary())));
		assertEquals(1, status.getMessages().size(), String.valueOf(status.getMessages()));
		assertTrue(received.isEmpty());
	}

	/**
	 * The server relies on the identity provider Gebo.ai signs people in with: no
	 * other client is chosen, and the client of the login configuration asks the
	 * access token too.
	 */
	@Test
	void aServerOfTheIdentityProviderOfTheLoginNeedsNoOtherClient() {
		// the authorization server the MCP server names is the provider of the login
		configurations.findByCode(LOGIN).getProviderConfig().setTokenUri(baseUrl + "/as/token");
		accepted.addAll(Set.of("admin-token-1", "anna-token-1"));
		signedIn("admin");
		MCPClientConfig form = formConfig();
		form.setOauth2AuthenticatorCode(null);

		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(form);

		assertFalse(status.isHasErrorMessages(), String.valueOf(status.getMessages()));
		assertEquals(List.of("whoami"), status.getResult().getTools().stream().map(MCPTool::getName).toList());
		// one provider for both sides: the form has no other client to show
		assertEquals(Boolean.FALSE, status.getResult().getOauth2SeparateAuthorizationServer());
		assertTrue(message(status, "3.").getDetail().contains(
				"It is the identity provider of the login configuration '" + LOGIN + "'"), message(status, "3.").getDetail());
		assertTrue(status.getMessages().stream().noneMatch(m -> m.getDetail() != null
				&& m.getDetail().contains("Choose in 'Client at the server's authorization server'")));
		assertEquals(LOGIN, credentials.targets.get(0).clientConfigurationCode());

		// a call of the stored connection asks the token with the client of the login as well
		credentials.targets.clear();
		MCPClientConfig stored = storedConfig();
		stored.setOauth2AuthenticatorCode(" ");
		McpClientPool pool = pool();
		signedIn("anna");
		assertEquals("called with anna-token-1", whoami(pool, stored).call("{}"));
		assertEquals(LOGIN, credentials.targets.get(0).clientConfigurationCode());
		assertEquals(LOGIN, credentials.targets.get(0).loginRegistrationId());
		pool.destroy();
	}

	/**
	 * No client chosen and a server with an authorization server of its own: the
	 * check says which client to choose and, whatever the steps after answer, it
	 * tells the form what it found, so that the form shows that field.
	 */
	@Test
	void aServerWithItsOwnAuthorizationServerAsksForItsClient() {
		signedIn("admin");
		MCPClientConfig form = formConfig();
		form.setOauth2AuthenticatorCode(null);

		// the token asked with the client of the login is one the server does not accept
		OperationStatus<MCPClientConfig> status = management().testAndDiscovery(form);

		assertTrue(status.isHasErrorMessages(), String.valueOf(status.getMessages()));
		assertEquals(Boolean.TRUE, status.getResult().getOauth2SeparateAuthorizationServer());
		assertEquals(baseUrl + "/as", status.getResult().getOauth2AuthorizationServer());
		assertEquals(baseUrl + "/mcp", status.getResult().getOauth2Resource());
		assertEquals(LOGIN, credentials.targets.get(0).clientConfigurationCode());

		// the same when the provider of the login refuses the second request
		credentials.failure = new IdentityAssertionGrantException(Step.REDEMPTION, Reason.REFUSED, "invalid_grant",
				"Unknown issuer", "refused", null);
		OperationStatus<MCPClientConfig> refused = management().testAndDiscovery(form);
		assertTrue(refused.isHasErrorMessages());
		assertEquals(Boolean.TRUE, refused.getResult().getOauth2SeparateAuthorizationServer());
		credentials.failure = null;

		// and when the token is accepted all the same: the check goes to its end as it did
		accepted.add("admin-token-" + (credentials.issued.get("admin") + 1));
		OperationStatus<MCPClientConfig> reached = management().testAndDiscovery(form);
		assertFalse(reached.isHasErrorMessages(), String.valueOf(reached.getMessages()));
		assertEquals(Boolean.TRUE, reached.getResult().getOauth2SeparateAuthorizationServer());
		assertEquals(List.of("whoami"), reached.getResult().getTools().stream().map(MCPTool::getName).toList());

		assertTrue(status.getMessages().stream().anyMatch(m -> m.getDetail() != null
				&& m.getDetail().contains("the server has an authorization server of its own. Choose in 'Client at the"
						+ " server's authorization server'")),
				String.valueOf(status.getMessages()));
		assertFalse(message(status, "3.").getDetail().contains("It is the identity provider"));
	}
}
