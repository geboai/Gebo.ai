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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.mcpclients.config.McpClientsConfig;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTransportType;
import ai.gebo.architecture.mcpclients.model.McpAuthMode;
import ai.gebo.architecture.mcpclients.repository.McpClientConfigRepository;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityService;
import io.modelcontextprotocol.client.McpSyncClient;

/**
 * Where the MCP client puts a stored API key, against a local HTTP server standing in
 * for a streamable HTTP MCP server: as {@code Authorization: Bearer} when no header
 * name is configured, bare in the named header (and no {@code Authorization}) when
 * one is; a server refusing the credentials is reported with its status and its
 * {@code WWW-Authenticate} challenge.
 */
class McpClientApiKeyHeaderTest {

	private static final String KEY = "the-key";
	private static final String KEY_SECRET = "mcp-key-secret";
	private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*(\"[^\"]*\"|\\d+)");
	private static final Pattern METHOD = Pattern.compile("\"method\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern PROTOCOL = Pattern.compile("\"protocolVersion\"\\s*:\\s*\"([^\"]+)\"");

	private HttpServer server;
	private String baseUrl;
	/** The headers of every POST the server received, and of every request it refused. */
	private final List<Headers> posts = new CopyOnWriteArrayList<>();
	/** The challenge the server refuses with; null: it accepts every call. */
	private volatile String refuseWith = null;

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/mcp", this::handle);
		server.createContext("/sse", this::handle);
		server.start();
		baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
	}

	@AfterEach
	void stopServer() {
		if (server != null) {
			server.stop(0);
		}
	}

	private void handle(HttpExchange exchange) throws IOException {
		String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		if (refuseWith != null) {
			posts.add(exchange.getRequestHeaders());
			exchange.getResponseHeaders().add("WWW-Authenticate", refuseWith);
			respond(exchange, 401, "text/plain", "Unauthorized");
			return;
		}
		if (!"POST".equals(exchange.getRequestMethod())) {
			// no server-initiated stream
			respond(exchange, 405, "text/plain", "");
			return;
		}
		posts.add(exchange.getRequestHeaders());
		Matcher id = ID.matcher(body);
		Matcher method = METHOD.matcher(body);
		if (!id.find() || !method.find()) {
			// a notification
			exchange.sendResponseHeaders(202, -1);
			exchange.close();
			return;
		}
		String result;
		switch (method.group(1)) {
		case "initialize" -> {
			Matcher protocol = PROTOCOL.matcher(body);
			String version = protocol.find() ? protocol.group(1) : "2025-06-18";
			result = "{\"protocolVersion\":\"" + version + "\",\"capabilities\":{\"tools\":{}},"
					+ "\"serverInfo\":{\"name\":\"stub\",\"version\":\"1.0.0\"}}";
		}
		case "tools/list" -> result = "{\"tools\":[]}";
		default -> result = "{}";
		}
		respond(exchange, 200, "application/json",
				"{\"jsonrpc\":\"2.0\",\"id\":" + id.group(1) + ",\"result\":" + result + "}");
	}

	/** No header name: the key goes as a bearer token, as before. */
	@Test
	void aBlankHeaderNameSendsTheKeyAsABearerToken() throws Exception {
		for (String blank : new String[] { null, "", "  " }) {
			posts.clear();
			MCPClientConfig config = keyConfig(McpAuthMode.API_KEY, blank);
			McpClientConnector connector = connector();
			McpSyncClient client = connector.connectAndInitialize(config);
			client.listTools();
			connector.closeQuietly(client);
			assertFalse(posts.isEmpty());
			for (Headers headers : posts) {
				assertEquals(Set.of("authorization: Bearer " + KEY), whereTheKeyIs(headers), "'" + blank + "'");
			}
		}
	}

	/** A header name: the bare key in it on every request, in both static key modes, and no Authorization. */
	@Test
	void aHeaderNameSendsTheBareKeyThereAndNoAuthorization() throws Exception {
		for (McpAuthMode mode : List.of(McpAuthMode.API_KEY, McpAuthMode.STATIC_BEARER_TOKEN)) {
			posts.clear();
			MCPClientConfig config = keyConfig(mode, " X-API-Key ");
			McpClientConnector connector = connector();
			McpSyncClient client = connector.connectAndInitialize(config);
			client.listTools();
			connector.closeQuietly(client);
			// initialize, notifications/initialized, tools/list
			assertTrue(posts.size() >= 3, "requests: " + posts.size());
			for (Headers headers : posts) {
				assertEquals(Set.of("x-api-key: " + KEY), whereTheKeyIs(headers), mode.name());
				assertNull(headers.getFirst("Authorization"), mode.name());
			}
		}
	}

	/** A server refusing the key: the test says the status and the challenge it answered with. */
	@Test
	void aRefusalIsReportedWithItsStatusAndChallenge() {
		String challenge = "Bearer resource_metadata=\"" + baseUrl + "/.well-known/oauth-protected-resource\"";
		refuseWith = challenge;
		McpClientManagementServiceImpl service = new McpClientManagementServiceImpl(null, null, connector(), null);
		OperationStatus<MCPClientConfig> status = service.testAndDiscovery(keyConfig(McpAuthMode.API_KEY, "X-API-Key"));
		assertTrue(status.isHasErrorMessages());
		GUserMessage refusal = status.getMessages().stream()
				.filter(m -> "The MCP server refused the credentials".equals(m.getSummary())).findFirst()
				.orElseThrow(() -> new AssertionError(String.valueOf(status.getMessages())));
		assertEquals("The MCP server answered HTTP 401, with WWW-Authenticate: " + challenge, refusal.getDetail());
		// the refused request carried the key as configured
		assertEquals(Set.of("x-api-key: " + KEY), whereTheKeyIs(posts.get(0)));
	}

	/**
	 * The legacy SSE transport hides the refusal behind an initialization timeout: the
	 * test asks the SSE endpoint once more and reports its status and challenge.
	 */
	@Test
	void aRefusalOverLegacySseIsReportedToo() {
		String challenge = "Bearer realm=\"mcp\"";
		refuseWith = challenge;
		McpClientsConfig clientsConfig = new McpClientsConfig();
		clientsConfig.setHandshakeTimeoutSeconds(2);
		McpClientManagementServiceImpl service = new McpClientManagementServiceImpl(null, null, connector(clientsConfig), null);
		MCPClientConfig config = keyConfig(McpAuthMode.API_KEY, null);
		config.setTransportType(MCPTransportType.SSE_LEGACY);
		OperationStatus<MCPClientConfig> status = service.testAndDiscovery(config);
		GUserMessage refusal = status.getMessages().stream()
				.filter(m -> "The MCP server refused the credentials".equals(m.getSummary())).findFirst()
				.orElseThrow(() -> new AssertionError(String.valueOf(status.getMessages())));
		assertEquals("The MCP server answered HTTP 401, with WWW-Authenticate: " + challenge, refusal.getDetail());
		for (Headers headers : posts) {
			assertEquals(Set.of("authorization: Bearer " + KEY), whereTheKeyIs(headers));
		}
	}

	/** A header name that is not an HTTP token is refused on save, with what is allowed. */
	@Test
	void anInvalidHeaderNameIsRefusedOnSave() {
		McpClientConfigRepository repository = mock(McpClientConfigRepository.class);
		McpClientManagementServiceImpl service = new McpClientManagementServiceImpl(repository,
				mock(IGSecurityService.class), connector(), null);
		for (String invalid : new String[] { "X API Key", "X-API-Key:", "Clé", "X-API-Key\r\nX-Other" }) {
			OperationStatus<MCPClientConfig> status = service.insert(keyConfig(McpAuthMode.API_KEY, invalid));
			assertTrue(status.isHasErrorMessages(), invalid);
			assertTrue(status.getMessages().stream().anyMatch(m -> "Invalid API key header name".equals(m.getSummary())),
					invalid);
		}
		verifyNoInteractions(repository);

		MCPClientConfig valid = keyConfig(McpAuthMode.STATIC_BEARER_TOKEN, "X-API-Key");
		when(repository.insert(any(MCPClientConfig.class))).thenAnswer(call -> call.getArgument(0));
		OperationStatus<MCPClientConfig> status = service.insert(valid);
		assertFalse(status.isHasErrorMessages(), String.valueOf(status.getMessages()));
	}

	/** A changed header name rebuilds the pooled connection. */
	@Test
	void aChangedHeaderNameRebuildsThePooledConnection() throws Exception {
		McpClientConnector connector = mock(McpClientConnector.class);
		when(connector.connectAndInitialize(any())).thenAnswer(call -> mock(McpSyncClient.class));
		McpClientPool pool = new McpClientPool(connector, null, new McpClientsConfig());
		MCPClientConfig config = keyConfig(McpAuthMode.API_KEY, null);
		config.setCode("pooled");
		pool.execute(config, client -> 1);
		// a work no person asks goes on the same connection, with the same key: nothing is of the application here
		pool.executeAsApplication(config, client -> 1);
		verify(connector, times(1)).connectAndInitialize(any());
		config.setApiKeyHeaderName("X-API-Key");
		pool.execute(config, client -> 1);
		verify(connector, times(2)).connectAndInitialize(any());
	}

	// ---------------------------------------------------------------------

	private McpClientConnector connector() {
		McpClientsConfig clientsConfig = new McpClientsConfig();
		clientsConfig.setHandshakeTimeoutSeconds(20);
		clientsConfig.setRequestTimeoutSeconds(20);
		return connector(clientsConfig);
	}

	private McpClientConnector connector(McpClientsConfig clientsConfig) {
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		GeboTokenContent token = new GeboTokenContent();
		token.setToken(KEY);
		try {
			when(secrets.getSecretContentById(KEY_SECRET)).thenReturn(token);
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
		return new McpClientConnector(secrets, null, null, null, null, null, clientsConfig, null);
	}

	private MCPClientConfig keyConfig(McpAuthMode mode, String headerName) {
		MCPClientConfig config = new MCPClientConfig();
		config.setBaseUrl(baseUrl);
		config.setMcpEndpoint("/mcp");
		config.setTransportType(MCPTransportType.STREAMABLE_HTTP);
		config.setAuthMode(mode);
		config.setSecretCode(KEY_SECRET);
		config.setApiKeyHeaderName(headerName);
		config.setExportingPrefix("stub");
		return config;
	}

	/** Every header of a request carrying the key, by lower-case name. */
	private static Set<String> whereTheKeyIs(Headers headers) {
		Set<String> places = new TreeSet<>();
		headers.forEach((name, values) -> values.forEach(value -> {
			if (value.contains(KEY)) {
				places.add(name.toLowerCase(Locale.ROOT) + ": " + value);
			}
		}));
		return places;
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
}
