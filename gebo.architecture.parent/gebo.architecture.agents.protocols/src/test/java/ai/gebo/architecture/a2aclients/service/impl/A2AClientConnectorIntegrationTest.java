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
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.a2aclients.model.A2AAuthMode;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import org.a2aproject.sdk.jsonrpc.common.json.JsonUtil;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageRequest;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageResponse;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendStreamingMessageRequest;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendStreamingMessageResponse;
import org.a2aproject.sdk.spec.APIKeySecurityScheme;
import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentSkill;
import org.a2aproject.sdk.spec.ClientCredentialsOAuthFlow;
import org.a2aproject.sdk.spec.EventKind;
import org.a2aproject.sdk.spec.HTTPAuthSecurityScheme;
import org.a2aproject.sdk.spec.Message;
import org.a2aproject.sdk.spec.MessageSendParams;
import org.a2aproject.sdk.spec.OAuth2SecurityScheme;
import org.a2aproject.sdk.spec.OAuthFlows;
import org.a2aproject.sdk.spec.Part;
import org.a2aproject.sdk.spec.SecurityRequirement;
import org.a2aproject.sdk.spec.SecurityScheme;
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
	private Headers lastHeaders;
	private String lastQuery;
	private String cardAuthorization;
	private int cardFetches;
	private Headers fileHeaders;
	private String fileQuery;
	/** The security the served card declares, set by each test. */
	private Map<String, SecurityScheme> cardSchemes = Map.of();
	private List<SecurityRequirement> cardRequirements = List.of();
	/** The input types the served card and its skill declare, set by a test. */
	private List<String> cardInputModes = List.of("text/plain");

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

		server.createContext("/.well-known/agent-card.json", exchange -> {
			try {
				cardFetches++;
				cardAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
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
				lastHeaders = exchange.getRequestHeaders();
				lastQuery = exchange.getRequestURI().getRawQuery();
				if (lastRequestBody.contains("\"SendStreamingMessage\"")) {
					// message/stream: one SSE event carrying the reply
					SendStreamingMessageRequest streaming = JsonUtil.fromJson(lastRequestBody,
							SendStreamingMessageRequest.class);
					Message reply = Message.builder().role(Message.Role.ROLE_AGENT)
							.messageId(UUID.randomUUID().toString()).parts(new TextPart(AGENT_REPLY)).build();
					String event = "data: " + JsonUtil.toJson(new SendStreamingMessageResponse(streaming.getId(), reply))
							+ "\n\n";
					respond(exchange, 200, "text/event-stream", event.getBytes(StandardCharsets.UTF_8));
					return;
				}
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

		server.createContext("/files/chart.png", exchange -> {
			fileHeaders = exchange.getRequestHeaders();
			fileQuery = exchange.getRequestURI().getRawQuery();
			respond(exchange, 200, "image/png; charset=binary", new byte[] { 1, 2, 3, 4 });
		});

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
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null, null);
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
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null, null);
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
		A2AClientConnector connector = new A2AClientConnector(secrets, null, null, security, jwt, null, null);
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
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null, null);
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
		A2AClientConnector connector = new A2AClientConnector(null, null, null, null, null, null, null);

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
	// where the API key goes, from the card
	// ---------------------------------------------------------------------

	private static final String KEY = "the-key";
	private static final String KEY_SECRET = "agent-key-secret";

	/** A card asking for its key in a header gets it there, in both static key modes, and nowhere else. */
	@Test
	void theKeyGoesInTheHeaderTheCardNames() throws Exception {
		cardSchemes = Map.of("apiKey",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.HEADER).name("X-API-Key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("apiKey", List.of())));
		for (A2AAuthMode mode : List.of(A2AAuthMode.API_KEY, A2AAuthMode.STATIC_BEARER_TOKEN)) {
			A2ARemoteAgentConfig config = keyConfig();
			config.setAuthMode(mode);
			keyConnector().sendMessage(config, "ping", null);
			assertEquals(Set.of("header x-api-key: " + KEY), whereTheKeyIs(lastHeaders, lastQuery), mode.name());
			// the card itself is read as before: the key as a bearer token
			assertEquals("Bearer " + KEY, cardAuthorization, mode.name());
		}
	}

	/** A card asking for its key in a query parameter gets it there on every call: send, stream, file. */
	@Test
	void theKeyGoesInTheQueryParameterTheCardNames() throws Exception {
		cardSchemes = Map.of("k",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.QUERY).name("api_key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("k", List.of())));
		A2AClientConnector connector = keyConnector();

		connector.sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("query api_key=" + KEY), whereTheKeyIs(lastHeaders, lastQuery));

		lastHeaders = null;
		lastQuery = null;
		Message streamed = assertInstanceOf(Message.class,
				connector.streamMessage(keyConfig(), "ping", null).blockLast());
		assertEquals(AGENT_REPLY, firstText(streamed));
		assertEquals(Set.of("query api_key=" + KEY), whereTheKeyIs(lastHeaders, lastQuery));

		assertNotNull(connector.fetchLinkedFile(keyConfig(), baseUrl + "/files/chart.png?size=small"));
		assertEquals(Set.of("query size=small&api_key=" + KEY), whereTheKeyIs(fileHeaders, fileQuery));
	}

	@Test
	void theKeyGoesInTheCookieTheCardNames() throws Exception {
		cardSchemes = Map.of("c",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.COOKIE).name("gebo_key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("c", List.of())));
		keyConnector().sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("header cookie: gebo_key=" + KEY), whereTheKeyIs(lastHeaders, lastQuery));
	}

	@Test
	void anHttpBearerSchemeGetsTheKeyAsABearerToken() throws Exception {
		cardSchemes = Map.of("bearer", HTTPAuthSecurityScheme.builder().scheme("Bearer").bearerFormat("JWT").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("bearer", List.of())));
		keyConnector().sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("header authorization: Bearer " + KEY), whereTheKeyIs(lastHeaders, lastQuery));
	}

	@Test
	void aCardDeclaringNoSchemeGetsTheKeyAsABearerToken() throws Exception {
		keyConnector().sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("header authorization: Bearer " + KEY), whereTheKeyIs(lastHeaders, lastQuery));
		assertTrue(!A2AClientConnector.keyPlacement(buildCard()).unsatisfiable());
	}

	/** A card asking only for OAuth2 keeps today's bearer token, marked as a card the key cannot meet. */
	@Test
	void anOauth2OnlyCardKeepsTheBearerTokenAndIsFlagged() throws Exception {
		cardSchemes = Map.of("oauth", oauth2Scheme());
		cardRequirements = List.of(new SecurityRequirement(Map.of("oauth", List.of("read"))));
		keyConnector().sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("header authorization: Bearer " + KEY), whereTheKeyIs(lastHeaders, lastQuery));
		A2AClientConnector.KeyPlacement placement = A2AClientConnector.keyPlacement(buildCard());
		assertTrue(placement.unsatisfiable());
		assertTrue(placement.explanation().contains("oauth2 'oauth'"), placement.explanation());
	}

	/**
	 * Of several requirements, the one made only of schemes a key meets wins, the one
	 * with fewest schemes among those; with no requirement, the least exposed scheme.
	 */
	@Test
	void ofSeveralRequirementsTheOneAKeyMeetsWins() throws Exception {
		cardSchemes = Map.of("oauth", oauth2Scheme(), "hdr",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.HEADER).name("X-API-Key").build(),
				"q", APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.QUERY).name("api_key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("oauth", List.of("read"), "hdr", List.of())),
				new SecurityRequirement(Map.of("hdr", List.of(), "q", List.of())),
				new SecurityRequirement(Map.of("q", List.of())));
		keyConnector().sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("query api_key=" + KEY), whereTheKeyIs(lastHeaders, lastQuery));

		// no requirement listed: each scheme is a way in, the header before the query parameter
		cardRequirements = List.of();
		A2AClientConnector.KeyPlacement placement = A2AClientConnector.keyPlacement(buildCard());
		assertEquals(List.of(new A2AClientConnector.KeyPlace(A2AClientConnector.KeyLocation.HEADER, "X-API-Key")),
				placement.places());
	}

	/** The placement is read with the endpoint: one card fetch for several calls, an endpoint override included. */
	@Test
	void theCardIsReadOnceForTheEndpointAndThePlacement() throws Exception {
		cardSchemes = Map.of("apiKey",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.HEADER).name("X-API-Key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("apiKey", List.of())));
		A2AClientConnector connector = keyConnector();
		connector.sendMessage(keyConfig(), "ping", null);
		connector.sendMessage(keyConfig(), "ping again", null);
		assertEquals(1, cardFetches);

		A2AClientConnector overridden = keyConnector();
		A2ARemoteAgentConfig config = keyConfig();
		config.setRpcEndpoint("/");
		cardFetches = 0;
		overridden.sendMessage(config, "ping", null);
		overridden.sendMessage(config, "ping again", null);
		assertEquals(1, cardFetches);
		assertEquals(Set.of("header x-api-key: " + KEY), whereTheKeyIs(lastHeaders, lastQuery));
	}

	/** The connection test says where the key will go, and warns when the card asks for what a key cannot give. */
	@Test
	void theConnectionTestSaysWhereTheKeyGoes() throws Exception {
		cardSchemes = Map.of("apiKey",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.HEADER).name("X-API-Key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("apiKey", List.of())));
		A2AClientManagementServiceImpl service = new A2AClientManagementServiceImpl(null, null, keyConnector(), null);
		OperationStatus<A2ARemoteAgentConfig> status = service.testAndDiscovery(keyConfig());
		GUserMessage where = message(status, "Where the API key is sent");
		assertEquals(GUserMessage.MsgServerity.info, where.getSeverity());
		assertEquals("The key is sent in header X-API-Key, as the agent card declares (security scheme 'apiKey').",
				where.getDetail());

		cardSchemes = Map.of("oauth", oauth2Scheme());
		cardRequirements = List.of(new SecurityRequirement(Map.of("oauth", List.of("read"))));
		status = service.testAndDiscovery(keyConfig());
		GUserMessage warning = message(status, "API key not accepted by the agent card");
		assertEquals(GUserMessage.MsgServerity.warn, warning.getSeverity());
		assertEquals("The agent card asks for credentials an API key cannot give (oauth2 'oauth'): the key is sent"
				+ " as Authorization: Bearer, and the agent may refuse it.", warning.getDetail());
		assertTrue(!status.isHasErrorMessages());

		// no key, no word about it
		status = service.testAndDiscovery(config());
		assertTrue(status.getMessages().stream().noneMatch(m -> m.getSummary().contains("API key")));
	}

	/**
	 * The calls hold what the card said; a refresh reads the card once and the very
	 * next calls use what it says now: the key's place and the input types.
	 */
	@Test
	void aRefreshMakesTheCallsUseTheChangedCard() throws Exception {
		cardSchemes = Map.of("apiKey",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.HEADER).name("X-API-Key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("apiKey", List.of())));
		A2AClientConnector connector = keyConnector();
		connector.sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("header x-api-key: " + KEY), whereTheKeyIs(lastHeaders, lastQuery));
		assertEquals(Set.of("text/plain"), connector.acceptedInputModes(keyConfig()));
		assertEquals(2, cardFetches);

		// the remote changes its card: the calls still hold the old one
		cardSchemes = Map.of("k",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.QUERY).name("api_key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("k", List.of())));
		cardInputModes = List.of("text/plain", "image/png");
		connector.sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("header x-api-key: " + KEY), whereTheKeyIs(lastHeaders, lastQuery));
		assertEquals(Set.of("text/plain"), connector.acceptedInputModes(keyConfig()));
		assertEquals(2, cardFetches);

		A2AClientConnector.RefreshedCard refreshed = connector.refreshAgentCard(keyConfig());
		assertEquals(3, cardFetches);
		assertEquals(baseUrl, refreshed.endpoint());
		assertEquals(Set.of("text/plain", "image/png"), refreshed.inputModes());
		assertEquals(List.of(new A2AClientConnector.KeyPlace(A2AClientConnector.KeyLocation.QUERY, "api_key")),
				refreshed.placement().places());

		connector.sendMessage(keyConfig(), "ping", null);
		assertEquals(Set.of("query api_key=" + KEY), whereTheKeyIs(lastHeaders, lastQuery));
		assertEquals(Set.of("text/plain", "image/png"), connector.acceptedInputModes(keyConfig()));
		assertEquals(3, cardFetches);
	}

	/** The refresh says what the calls now take from the card, and fails plainly when the card cannot be read. */
	@Test
	void theRefreshSaysWhatTheCallsNowUse() throws Exception {
		cardSchemes = Map.of("apiKey",
				APIKeySecurityScheme.builder().location(APIKeySecurityScheme.Location.HEADER).name("X-API-Key").build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("apiKey", List.of())));
		A2AClientManagementServiceImpl service = new A2AClientManagementServiceImpl(null, null, keyConnector(), null);
		OperationStatus<A2ARemoteAgentConfig> status = service.refreshAgentCard(keyConfig());
		assertTrue(!status.isHasErrorMessages());
		GUserMessage refreshed = message(status, "Agent card refreshed");
		assertEquals(GUserMessage.MsgServerity.success, refreshed.getSeverity());
		assertEquals("The calls now use the card of '" + AGENT_NAME + "' as just read: 1 skill(s) (first discovery)",
				refreshed.getDetail());
		assertEquals(baseUrl, message(status, "Where the calls go").getDetail());
		assertEquals("The key is sent in header X-API-Key, as the agent card declares (security scheme 'apiKey').",
				message(status, "Where the API key is sent").getDetail());
		assertEquals("text/plain", message(status, "Input types the agent declares").getDetail());
		assertEquals(List.of(SKILL_ID), status.getResult().getSkills().stream().map(s -> s.getId()).toList());

		// no key, no word about it; no input type declared, said so
		cardInputModes = List.of();
		status = service.refreshAgentCard(config());
		assertTrue(status.getMessages().stream().noneMatch(m -> m.getSummary().contains("API key")));
		assertEquals("None: no file is sent to this agent", message(status, "Input types the agent declares").getDetail());

		A2ARemoteAgentConfig unreachable = config();
		unreachable.setAgentCardUrl("http://127.0.0.1:1/.well-known/agent-card.json");
		status = service.refreshAgentCard(unreachable);
		assertTrue(status.isHasErrorMessages());
		assertEquals(GUserMessage.MsgServerity.error, message(status, "Cannot read the agent card").getSeverity());
	}

	private A2AClientConnector keyConnector() throws Exception {
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		GeboTokenContent token = new GeboTokenContent();
		token.setToken(KEY);
		when(secrets.getSecretContentById(KEY_SECRET)).thenReturn(token);
		return new A2AClientConnector(secrets, null, null, null, null, null, null);
	}

	private A2ARemoteAgentConfig keyConfig() {
		A2ARemoteAgentConfig config = config();
		config.setAuthMode(A2AAuthMode.API_KEY);
		config.setSecretCode(KEY_SECRET);
		return config;
	}

	private static OAuth2SecurityScheme oauth2Scheme() {
		return OAuth2SecurityScheme.builder().flows(new OAuthFlows(null,
				new ClientCredentialsOAuthFlow(null, Map.of("read", "read"), "https://idp.example/token"), null))
				.build();
	}

	/** Every place of a request the key shows in: its headers, by lower-case name, and its query. */
	private static Set<String> whereTheKeyIs(Headers headers, String rawQuery) {
		Set<String> places = new TreeSet<>();
		if (headers != null) {
			headers.forEach((name, values) -> values.forEach(value -> {
				if (value.contains(KEY)) {
					places.add("header " + name.toLowerCase(Locale.ROOT) + ": " + value);
				}
			}));
		}
		if (rawQuery != null && rawQuery.contains(KEY)) {
			places.add("query " + rawQuery);
		}
		return places;
	}

	private static GUserMessage message(OperationStatus<?> status, String summary) {
		return status.getMessages().stream().filter(m -> summary.equals(m.getSummary())).findFirst()
				.orElseThrow(() -> new AssertionError("no message '" + summary + "' in " + status.getMessages()));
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
				.tags(List.of("test")).examples(List.of()).inputModes(cardInputModes)
				.outputModes(List.of("text/plain")).securityRequirements(List.of()).build();
		return AgentCard.builder().name(AGENT_NAME).description("A mock agent for tests").version("1.0.0")
				.url(baseUrl).preferredTransport("JSONRPC")
				.capabilities(AgentCapabilities.builder().streaming(true).pushNotifications(false)
						.extendedAgentCard(false).extensions(List.of()).build())
				.defaultInputModes(cardInputModes).defaultOutputModes(List.of("text/plain"))
				.skills(List.of(skill)).securitySchemes(cardSchemes).securityRequirements(cardRequirements)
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
