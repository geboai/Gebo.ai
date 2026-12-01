package ai.gebo.architecture.a2aclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.a2aclients.model.A2AAuthMode;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import org.a2aproject.sdk.jsonrpc.common.json.JsonUtil;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageRequest;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageResponse;
import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentSkill;
import org.a2aproject.sdk.spec.EventKind;
import org.a2aproject.sdk.spec.Message;
import org.a2aproject.sdk.spec.MessageSendParams;
import org.a2aproject.sdk.spec.Part;
import org.a2aproject.sdk.spec.TextPart;

/**
 * Self-contained integration test for {@link A2AClientConnector}: a JDK
 * {@link HttpServer} stands in for a remote A2A agent, serving an Agent Card and a
 * JSON-RPC {@code message/send} reply — both produced with the A2A SDK's own
 * {@link JsonUtil} (Gson). Exercises the full client transport round-trip (WebClient
 * request framing, Gson serialization/deserialization, card parsing, JSON-RPC
 * response parsing and text extraction) without any network or LLM dependency.
 */
class A2AClientConnectorIntegrationTest {

	private static final String AGENT_NAME = "Mock A2A Agent";
	private static final String SKILL_ID = "echo";
	private static final String AGENT_REPLY = "Hello from the mock A2A agent";

	private HttpServer server;
	private String baseUrl;
	private String lastRequestBody;
	private String lastAuthorization;

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

		server.createContext("/.well-known/agent-card.json", exchange -> {
			try {
				byte[] body = JsonUtil.toJson(buildCard()).getBytes(StandardCharsets.UTF_8);
				respond(exchange, 200, "application/json", body);
			} catch (Exception e) {
				throw new IOException(e);
			}
		});

		server.createContext("/", exchange -> {
			try {
				lastRequestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
				lastAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
				// Echo the inbound JSON-RPC id back on the response.
				SendMessageRequest inbound = JsonUtil.fromJson(lastRequestBody, SendMessageRequest.class);
				Message reply = Message.builder().role(Message.Role.ROLE_AGENT).messageId(UUID.randomUUID().toString())
						.parts(new TextPart(AGENT_REPLY)).build();
				SendMessageResponse response = new SendMessageResponse(inbound.getId(), reply);
				byte[] body = JsonUtil.toJson(response).getBytes(StandardCharsets.UTF_8);
				respond(exchange, 200, "application/json", body);
			} catch (Exception e) {
				throw new IOException(e);
			}
		});

		server.createContext("/files/chart.png", exchange -> respond(exchange, 200, "image/png; charset=binary",
				new byte[] { 1, 2, 3, 4 }));

		server.start();
		baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
	}

	@AfterEach
	void stopServer() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void fetchesAndParsesTheAgentCard() throws Exception {
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null);
		AgentCard card = connector.fetchAgentCard(config());

		assertNotNull(card);
		assertEquals(AGENT_NAME, card.name());
		assertNotNull(card.skills());
		assertEquals(1, card.skills().size());
		assertEquals(SKILL_ID, card.skills().get(0).id());
		assertTrue(card.capabilities().streaming());
	}

	@Test
	void sendsMessageAndParsesTheReply() throws Exception {
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null);
		EventKind result = connector.sendMessage(config(), "ping", null);

		// The reply is an agent Message carrying the mock's text.
		Message message = assertInstanceOf(Message.class, result);
		assertEquals(AGENT_REPLY, firstText(message));

		// And the request the connector actually sent was a well-formed message/send.
		SendMessageRequest sent = JsonUtil.fromJson(lastRequestBody, SendMessageRequest.class);
		MessageSendParams params = sent.getParams();
		assertNotNull(params);
		assertEquals("ping", firstText(params.message()));
		assertEquals(Message.Role.ROLE_USER, params.message().role());
	}

	/**
	 * The per-user modes send the caller's own identity, never a stored token: a
	 * secret left on the configuration (one person's OAuth2 token) would make every
	 * caller act as that person. The secrets are not even read.
	 */
	@Test
	void thePerUserModesRelayTheCallerNeverAStoredSecret() throws Exception {
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		IGSecurityService security = mock(IGSecurityService.class);
		LocalJwtTokenProvider jwt = mock(LocalJwtTokenProvider.class);
		UserInfos caller = mock(UserInfos.class);
		when(caller.getUsername()).thenReturn("caller@example.com");
		when(security.getCurrentUser()).thenReturn(caller);
		when(jwt.createToken(eq("caller@example.com"), any(Date.class))).thenReturn("token-of-the-caller");
		A2AClientConnector connector = new A2AClientConnector(secrets, null, null, security, jwt, null);
		for (A2AAuthMode mode : List.of(A2AAuthMode.OAUTH2_AUTHORIZATION_CODE_PER_USER, A2AAuthMode.USER_TOKEN_RELAY,
				A2AAuthMode.TOKEN_EXCHANGE)) {
			A2ARemoteAgentConfig config = config();
			config.setAuthMode(mode);
			config.setSecretCode("oauth2-client-token-google-someone-else");
			lastAuthorization = null;
			connector.sendMessage(config, "ping", null);
			assertEquals("Bearer token-of-the-caller", lastAuthorization, mode.name());
		}
		verifyNoInteractions(secrets);
	}

	/** The files travel as file parts with their bytes, and the card tells which types the agent takes. */
	@Test
	void sendsTheFilesTheAgentTakes() throws Exception {
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null);
		java.util.Set<String> modes = connector.acceptedInputModes(config());
		assertEquals(java.util.Set.of("text/plain"), modes);
		assertTrue(A2AClientConnector.takes(java.util.Set.of("image/*"), "image/PNG; q=1"));
		assertTrue(A2AClientConnector.takes(java.util.Set.of("*/*"), "application/pdf"));
		assertTrue(!A2AClientConnector.takes(modes, "image/png"));

		connector.sendMessage(config(), "look", null,
				List.of(new A2AClientConnector.OutboundFile("chart.png", "image/png", new byte[] { 1, 2, 3 })));
		SendMessageRequest sent = JsonUtil.fromJson(lastRequestBody, SendMessageRequest.class);
		List<org.a2aproject.sdk.spec.FilePart> files = sent.getParams().message().parts().stream()
				.filter(p -> p instanceof org.a2aproject.sdk.spec.FilePart).map(p -> (org.a2aproject.sdk.spec.FilePart) p)
				.toList();
		assertEquals(1, files.size());
		org.a2aproject.sdk.spec.FileWithBytes file = (org.a2aproject.sdk.spec.FileWithBytes) files.get(0).file();
		assertEquals("chart.png", file.name());
		assertEquals("image/png", file.mimeType());
		assertEquals(java.util.Base64.getEncoder().encodeToString(new byte[] { 1, 2, 3 }), file.bytes());
		assertEquals("look", firstText(sent.getParams().message()));
	}

	/** A file the agent names at an address of its own is fetched; one elsewhere is not. */
	@Test
	void fetchesAFileOnlyFromTheAgentsOwnAddress() throws Exception {
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null);

		A2AClientConnector.LinkedFile own = connector.fetchLinkedFile(config(), baseUrl + "/files/chart.png");
		assertNotNull(own);
		assertEquals(4, own.bytes().length);
		assertEquals("image/png", own.contentType());

		// another host, another port of the same host, another scheme: none is the agent's
		assertEquals(null, connector.fetchLinkedFile(config(), "http://example.invalid/files/chart.png"));
		assertEquals(null, connector.fetchLinkedFile(config(), "http://127.0.0.1:1/files/chart.png"));
		assertEquals(null, connector.fetchLinkedFile(config(), "file:///etc/hostname"));
		assertTrue(connector.isOwnAddress(config(), baseUrl + "/anything"));
	}

	// ---------------------------------------------------------------------

	private A2ARemoteAgentConfig config() {
		A2ARemoteAgentConfig config = new A2ARemoteAgentConfig();
		config.setAgentCardUrl(baseUrl + "/.well-known/agent-card.json");
		// No rpcEndpoint override: exercise card-derived endpoint resolution. The card's
		// url is baseUrl, which the mock serves the JSON-RPC handler at ("/").
		config.setAuthMode(A2AAuthMode.NONE);
		config.setExportingPrefix("mock");
		return config;
	}

	private AgentCard buildCard() {
		AgentSkill skill = AgentSkill.builder().id(SKILL_ID).name("Echo").description("Echoes the input")
				.tags(List.of("test")).examples(List.of()).inputModes(List.of("text/plain"))
				.outputModes(List.of("text/plain")).securityRequirements(List.of()).build();
		return AgentCard.builder().name(AGENT_NAME).description("A mock agent for tests").version("1.0.0")
				.url(baseUrl).preferredTransport("JSONRPC")
				.capabilities(AgentCapabilities.builder().streaming(true).pushNotifications(false)
						.extendedAgentCard(false).extensions(List.of()).build())
				.defaultInputModes(List.of("text/plain")).defaultOutputModes(List.of("text/plain"))
				.skills(List.of(skill)).securitySchemes(Map.of()).securityRequirements(List.of())
				.supportedInterfaces(List.of()).signatures(List.of()).additionalInterfaces(List.of()).build();
	}

	private static String firstText(Message message) {
		for (Part<?> part : message.parts()) {
			if (part instanceof TextPart textPart) {
				return textPart.text();
			}
		}
		return null;
	}

	private static void respond(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
		exchange.getResponseHeaders().add("Content-Type", contentType);
		exchange.sendResponseHeaders(status, body.length);
		try (OutputStream os = exchange.getResponseBody()) {
			os.write(body);
		}
	}
}
