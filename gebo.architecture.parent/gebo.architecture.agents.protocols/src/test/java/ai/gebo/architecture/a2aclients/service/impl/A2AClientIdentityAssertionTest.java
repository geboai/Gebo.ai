/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.a2aclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.a2aproject.sdk.jsonrpc.common.json.JsonUtil;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageRequest;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageResponse;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendStreamingMessageRequest;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendStreamingMessageResponse;
import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentSkill;
import org.a2aproject.sdk.spec.ClientCredentialsOAuthFlow;
import org.a2aproject.sdk.spec.EventKind;
import org.a2aproject.sdk.spec.Message;
import org.a2aproject.sdk.spec.OAuth2SecurityScheme;
import org.a2aproject.sdk.spec.OAuthFlows;
import org.a2aproject.sdk.spec.OpenIdConnectSecurityScheme;
import org.a2aproject.sdk.spec.Part;
import org.a2aproject.sdk.spec.SecurityRequirement;
import org.a2aproject.sdk.spec.SecurityScheme;
import org.a2aproject.sdk.spec.StreamingEventKind;
import org.a2aproject.sdk.spec.TextPart;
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

import ai.gebo.architecture.a2aclients.model.A2AAuthMode;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.architecture.a2aclients.repository.A2ARemoteAgentConfigRepository;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGIdentityAssertionCredentialService;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;
import ai.gebo.security.services.impl.GOauth2AuthorizationServerMetadataServiceImpl;
import ai.gebo.security.services.impl.GOauth2TokenEndpointClient;

/**
 * The A2A client in the mode of the single sign-on of the person, against a local
 * HTTP server that stands in for a remote agent accepting only the access tokens
 * issued for it, with the metadata of its authorization server and of the identity
 * provider; the credential service is a stand-in that issues a token for each
 * session and records what it was asked. What is tried: the check finds the
 * authorization server and the resource from what the agent declares, the token of
 * each call is the one of the person who asks, a refused token is renewed once, the
 * token goes only to the address it was asked for, and a person who cannot be given
 * a token is told what to do.
 */
class A2AClientIdentityAssertionTest {
	private static final String LOGIN = "company-sso";
	private static final String CLIENT = "client-at-the-agent";
	private static final String USER = "anna.bianchi@example.com";
	private static final String REPLY = "Hello from the protected agent";
	private static final Pattern METHOD = Pattern.compile("\"method\"\\s*:\\s*\"([^\"]+)\"");
	private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*(\"[^\"]*\"|\\d+)");

	/** A request the agent received: where, its JSON-RPC method (or HTTP method), its bearer token, the answer. */
	private record Received(String path, String method, String bearer, int answered) {
	}

	private HttpServer server;
	private String baseUrl;
	private final List<Received> received = new CopyOnWriteArrayList<>();
	/** The access tokens the agent accepts. */
	private final Set<String> accepted = ConcurrentHashMap.newKeySet();
	/** The security the served card declares, set by each test. */
	private volatile Map<String, SecurityScheme> cardSchemes = Map.of();
	private volatile List<SecurityRequirement> cardRequirements = List.of();
	/** Whether the card is served only to who presents a token the agent accepts. */
	private volatile boolean cardProtected = false;
	/** Whether a refusal names the protected resource metadata of the agent. */
	private volatile boolean namesResourceMetadata = false;
	/** What the protected resource metadata say the resource is; null: the host of the agent. */
	private volatile String declaredResource = null;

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

		@Override
		public Credential forApplication(Target target, boolean fresh) {
			throw new UnsupportedOperationException();
		}

		@Override
		public void forgetApplication(Target target) {
			throw new UnsupportedOperationException();
		}
	}

	@BeforeEach
	void start() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
		server.createContext("/.well-known/agent-card.json", this::card);
		server.createContext("/a2a", this::agent);
		server.createContext("/files/chart.png", exchange -> {
			received.add(new Received("/files/chart.png", exchange.getRequestMethod(), bearerOf(exchange), 200));
			respond(exchange, 200, "image/png", new byte[] { 1, 2, 3 });
		});
		server.createContext("/.well-known/oauth-protected-resource",
				exchange -> respond(exchange, 200, "application/json",
						"{\"resource\":\"" + (declaredResource != null ? declaredResource : baseUrl)
								+ "\",\"authorization_servers\":[\"" + baseUrl + "/as\"],"
								+ "\"scopes_supported\":[\"agent:call\",\"agent:read\"]}"));
		server.createContext("/.well-known/oauth-authorization-server/as",
				exchange -> respond(exchange, 200, "application/json",
						"{\"issuer\":\"" + baseUrl + "/as\",\"token_endpoint\":\"" + baseUrl + "/as/token\","
								+ "\"grant_types_supported\":[\"authorization_code\","
								+ "\"urn:ietf:params:oauth:grant-type:jwt-bearer\"]}"));
		server.createContext("/.well-known/oauth-authorization-server/idp",
				exchange -> respond(exchange, 200, "application/json",
						"{\"issuer\":\"" + baseUrl + "/idp\",\"token_endpoint\":\"" + baseUrl + "/idp/token\","
								+ "\"grant_types_supported\":[\"urn:ietf:params:oauth:grant-type:jwt-bearer\"],"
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
		Oauth2ProviderConfig atAgent = new Oauth2ProviderConfig();
		atAgent.setIssuerUri(baseUrl + "/as");
		atAgent.setTokenUri(baseUrl + "/as/token");
		client.setProviderConfig(atAgent);
		when(configurations.findByCode(CLIENT)).thenReturn(client);
	}

	@AfterEach
	void stop() {
		SecurityContextHolder.clearContext();
		server.stop(0);
	}

	private static String bearerOf(HttpExchange exchange) {
		String authorization = exchange.getRequestHeaders().getFirst("Authorization");
		return authorization != null && authorization.startsWith("Bearer ") ? authorization.substring("Bearer ".length())
				: null;
	}

	private void refuse(HttpExchange exchange) throws IOException {
		exchange.getResponseHeaders().add("WWW-Authenticate", "Bearer realm=\"agent\""
				+ (namesResourceMetadata
						? ", resource_metadata=\"" + baseUrl + "/.well-known/oauth-protected-resource\""
						: "")
				+ ", error=\"invalid_token\"");
		respond(exchange, 401, "text/plain", "Unauthorized");
	}

	/** The card: served to everyone, or only to who presents a token the agent accepts. */
	private void card(HttpExchange exchange) throws IOException {
		String bearer = bearerOf(exchange);
		if (cardProtected && (bearer == null || !accepted.contains(bearer))) {
			received.add(new Received("card", exchange.getRequestMethod(), bearer, 401));
			refuse(exchange);
			return;
		}
		received.add(new Received("card", exchange.getRequestMethod(), bearer, 200));
		try {
			respond(exchange, 200, "application/json", JsonUtil.toJson(buildCard()));
		} catch (Exception e) {
			throw new IOException(e);
		}
	}

	/** The address the calls go to: 401 unless the bearer token is one the agent accepts. */
	private void agent(HttpExchange exchange) throws IOException {
		String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
		String bearer = bearerOf(exchange);
		Matcher method = METHOD.matcher(body);
		String name = method.find() ? method.group(1) : exchange.getRequestMethod();
		if (bearer == null || !accepted.contains(bearer)) {
			received.add(new Received("/a2a", name, bearer, 401));
			refuse(exchange);
			return;
		}
		received.add(new Received("/a2a", name, bearer, 200));
		try {
			Message reply = Message.builder().role(Message.Role.ROLE_AGENT).messageId(UUID.randomUUID().toString())
					.parts(new TextPart(REPLY + " to " + bearer)).build();
			if ("SendStreamingMessage".equals(name)) {
				SendStreamingMessageRequest inbound = JsonUtil.fromJson(body, SendStreamingMessageRequest.class);
				respond(exchange, 200, "text/event-stream",
						"data: " + JsonUtil.toJson(new SendStreamingMessageResponse(inbound.getId(), reply)) + "\n\n");
			} else if ("SendMessage".equals(name)) {
				SendMessageRequest inbound = JsonUtil.fromJson(body, SendMessageRequest.class);
				respond(exchange, 200, "application/json", JsonUtil.toJson(new SendMessageResponse(inbound.getId(), reply)));
			} else {
				// any other method, the extended card among them: this agent has none
				Matcher id = ID.matcher(body);
				respond(exchange, 200, "application/json", "{\"jsonrpc\":\"2.0\",\"id\":"
						+ (id.find() ? id.group(1) : "null")
						+ ",\"error\":{\"code\":-32007,\"message\":\"Extended Agent Card is not configured\"}}");
			}
		} catch (Exception e) {
			throw new IOException(e);
		}
	}

	private AgentCard buildCard() {
		AgentSkill skill = AgentSkill.builder().id("orders").name("Orders").description("Answers about the orders")
				.tags(List.of("test")).examples(List.of()).inputModes(List.of("text/plain"))
				.outputModes(List.of("text/plain")).securityRequirements(List.of()).build();
		return AgentCard.builder().name("Protected agent").description("An agent behind an authorization server")
				.version("1.0.0").url(baseUrl + "/a2a").preferredTransport("JSONRPC")
				.capabilities(AgentCapabilities.builder().streaming(true).pushNotifications(false)
						.extendedAgentCard(false).extensions(List.of()).build())
				.defaultInputModes(List.of("text/plain")).defaultOutputModes(List.of("text/plain"))
				.skills(List.of(skill)).securitySchemes(cardSchemes).securityRequirements(cardRequirements)
				.supportedInterfaces(List.of()).signatures(List.of()).additionalInterfaces(List.of()).build();
	}

	private static void respond(HttpExchange exchange, int status, String contentType, String body) throws IOException {
		respond(exchange, status, contentType, body.getBytes(StandardCharsets.UTF_8));
	}

	private static void respond(HttpExchange exchange, int status, String contentType, byte[] bytes) throws IOException {
		exchange.getResponseHeaders().add("Content-Type", contentType);
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream os = exchange.getResponseBody()) {
			os.write(bytes);
		}
	}

	// ---------------------------------------------------------------------

	private A2AClientConnector connector() {
		return new A2AClientConnector(null, null, null, null, null, null, credentials);
	}

	private A2AClientManagementServiceImpl management() {
		A2AClientConnector connector = connector();
		GOauth2TokenEndpointClient http = new GOauth2TokenEndpointClient(
				(org.springframework.beans.factory.ObjectProvider<io.micrometer.observation.ObservationRegistry>) null);
		A2ARemoteAgentConfigRepository repository = mock(A2ARemoteAgentConfigRepository.class);
		when(repository.findById(org.mockito.ArgumentMatchers.anyString())).thenReturn(Optional.empty());
		return new A2AClientManagementServiceImpl(repository, null, connector, new A2AIdentityAssertionDiscovery(http,
				new GOauth2AuthorizationServerMetadataServiceImpl(http), configurations, connector));
	}

	/** An agent as the form sends it before the check: neither authorization server nor resource yet. */
	private A2ARemoteAgentConfig formConfig(String client) {
		A2ARemoteAgentConfig config = new A2ARemoteAgentConfig();
		config.setCode("orders-agent");
		config.setAgentCardUrl(baseUrl + "/.well-known/agent-card.json");
		config.setAuthMode(A2AAuthMode.IDENTITY_ASSERTION_GRANT);
		config.setOauth2LoginConfigurationCode(LOGIN);
		config.setOauth2AuthenticatorCode(client);
		config.setExportingPrefix("orders");
		return config;
	}

	/** A stored agent, with what the check found. */
	private A2ARemoteAgentConfig storedConfig() {
		A2ARemoteAgentConfig config = formConfig(CLIENT);
		config.setOauth2AuthorizationServer(baseUrl + "/as");
		config.setOauth2Resource(baseUrl + "/a2a");
		config.setOauth2Scopes("agent:call");
		return config;
	}

	private void theCardNamesTheAuthorizationServer(String issuer) {
		cardSchemes = Map.of("sso",
				OpenIdConnectSecurityScheme.builder().openIdConnectUrl(issuer + "/.well-known/openid-configuration")
						.build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("sso", List.of("agent:call"))));
	}

	/** A person signed in through single sign-on: the presented token names the session. */
	private static void signedIn(String session) {
		Jwt jwt = Jwt.withTokenValue(session).header("alg", "none").subject(session).build();
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
	}

	private static GUserMessage message(OperationStatus<?> status, String summaryStart) {
		return status.getMessages().stream().filter(x -> x.getSummary() != null && x.getSummary().startsWith(summaryStart))
				.findFirst().orElse(null);
	}

	private static String all(OperationStatus<?> status) {
		StringBuilder text = new StringBuilder();
		status.getMessages().forEach(x -> text.append(x.getSeverity()).append(' ').append(x.getSummary()).append(": ")
				.append(x.getDetail()).append('\n'));
		return text.toString();
	}

	private List<Received> at(String path) {
		return received.stream().filter(x -> x.path().equals(path)).toList();
	}

	private static String textOf(EventKind result) {
		for (Part<?> part : ((Message) result).parts()) {
			if (part instanceof TextPart text) {
				return text.text();
			}
		}
		return null;
	}

	// ---------------------------------------------------------------------
	// the connection check
	// ---------------------------------------------------------------------

	/**
	 * The card names the agent's own authorization server by its OpenID Connect
	 * scheme: the check finds it, takes the address the calls go to as the resource,
	 * asks a token for who presses the check and calls the agent with it.
	 */
	@Test
	void theCheckFindsTheAuthorizationServerInTheCardAndCallsTheAgentAsThePerson() {
		theCardNamesTheAuthorizationServer(baseUrl + "/as");
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		A2ARemoteAgentConfig config = formConfig(CLIENT);
		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(config);

		assertFalse(status.isHasErrorMessages(), all(status));
		assertNotNull(status.getResult(), all(status));
		assertEquals(baseUrl + "/a2a", status.getResult().getOauth2Resource());
		assertEquals(baseUrl + "/as", status.getResult().getOauth2AuthorizationServer());
		assertEquals(Boolean.TRUE, status.getResult().getOauth2SeparateAuthorizationServer());
		assertEquals("agent:call", status.getResult().getOauth2Scopes());
		assertEquals(1, status.getResult().getSkills().size());
		assertNotNull(message(status, "1. The agent without a credential"), all(status));
		assertNotNull(message(status, "2. What the agent declares"), all(status));
		assertNotNull(message(status, "3. The authorization server of the agent"), all(status));
		assertNotNull(message(status, "4. The identity provider"), all(status));
		assertNotNull(message(status, "5. The two token requests"), all(status));
		assertEquals(GUserMessage.MsgServerity.info, message(status, "6. The agent, called as the person").getSeverity(),
				all(status));
		// the token was asked at the moment of the check, for the address the calls go to
		assertEquals(List.of("session-anna fresh"), credentials.asked);
		IGIdentityAssertionCredentialService.Target target = credentials.targets.get(0);
		assertEquals("a2a:orders-agent", target.connection());
		assertEquals(LOGIN, target.loginRegistrationId());
		assertEquals(CLIENT, target.clientConfigurationCode());
		assertEquals(baseUrl + "/as", target.authorizationServer());
		assertEquals(baseUrl + "/a2a", target.resource());
		assertEquals("agent:call", target.scope());
		// the same request went without a credential first, then with the token: nothing else reached the agent
		assertEquals(List.of(new Received("/a2a", "GetExtendedAgentCard", null, 401),
				new Received("/a2a", "GetExtendedAgentCard", "session-anna-token-1", 200)), at("/a2a"));
		// the card is public: it never received the token
		assertTrue(at("card").stream().allMatch(x -> x.bearer() == null), received.toString());
	}

	/** One provider for both sides: the card names the provider of the login, whose client asks the token too. */
	@Test
	void withOneProviderForBothSidesTheClientOfTheLoginAsksTheToken() {
		theCardNamesTheAuthorizationServer(baseUrl + "/idp");
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(null));

		assertFalse(status.isHasErrorMessages(), all(status));
		assertEquals(baseUrl + "/idp", status.getResult().getOauth2AuthorizationServer());
		assertEquals(Boolean.FALSE, status.getResult().getOauth2SeparateAuthorizationServer());
		assertEquals(LOGIN, credentials.targets.get(0).clientConfigurationCode());
		assertTrue(message(status, "3. The authorization server of the agent").getDetail()
				.contains("the client of that configuration asks the access token too"), all(status));
	}

	/** A card that names no authorization server: the provider of the login is taken, and the check says so. */
	@Test
	void aCardThatNamesNoAuthorizationServerLeavesTheProviderOfTheLogin() {
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(null));

		assertFalse(status.isHasErrorMessages(), all(status));
		GUserMessage declared = message(status, "2. What the agent declares");
		assertEquals(GUserMessage.MsgServerity.warn, declared.getSeverity(), all(status));
		assertTrue(declared.getDetail().contains("is taken as the authorization server of the agent"), all(status));
		assertEquals(baseUrl + "/idp", status.getResult().getOauth2AuthorizationServer());
		assertEquals(baseUrl + "/a2a", status.getResult().getOauth2Resource());
		assertEquals(Boolean.FALSE, status.getResult().getOauth2SeparateAuthorizationServer());
		assertNull(status.getResult().getOauth2Scopes());
	}

	/** An agent that names its protected resource metadata is read from them, whatever its card says. */
	@Test
	void theProtectedResourceMetadataOfTheAgentWin() {
		theCardNamesTheAuthorizationServer(baseUrl + "/idp");
		namesResourceMetadata = true;
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(CLIENT));

		assertFalse(status.isHasErrorMessages(), all(status));
		assertTrue(message(status, "2. What the agent declares").getDetail().contains("Protected resource metadata"),
				all(status));
		// the resource is the one the document names, the host of the agent, and the server the one it names
		assertEquals(baseUrl, status.getResult().getOauth2Resource());
		assertEquals(baseUrl + "/as", status.getResult().getOauth2AuthorizationServer());
		assertEquals("agent:call agent:read", status.getResult().getOauth2Scopes());
		assertEquals(baseUrl, credentials.targets.get(0).resource());
	}

	/** Protected resource metadata that are for another resource are not used: no token is asked. */
	@Test
	void protectedResourceMetadataOfAnotherResourceAreNotUsed() {
		namesResourceMetadata = true;
		declaredResource = "http://elsewhere.example/agent";
		signedIn("session-anna");

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(CLIENT));

		assertNull(status.getResult(), all(status));
		assertTrue(message(status, "2. What the agent declares").getDetail().contains("it is not used"), all(status));
		assertTrue(credentials.targets.isEmpty());
	}

	/** A card served only with a credential is read with the token of who checks, on the host the token is for. */
	@Test
	void aCardServedOnlyWithACredentialIsReadAsThePerson() {
		theCardNamesTheAuthorizationServer(baseUrl + "/as");
		cardProtected = true;
		namesResourceMetadata = true;
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(CLIENT));

		assertFalse(status.isHasErrorMessages(), all(status));
		assertEquals(baseUrl, status.getResult().getOauth2Resource());
		assertEquals(1, status.getResult().getSkills().size());
		assertTrue(at("card").contains(new Received("card", "GET", "session-anna-token-1", 200)), received.toString());
	}

	/**
	 * An agent with an authorization server of its own, and no client chosen yet: the
	 * check answers what it found, so that the form shows the field of the client,
	 * also when the token request then fails.
	 */
	@Test
	void anAgentWithItsOwnAuthorizationServerAsksForTheClient() {
		theCardNamesTheAuthorizationServer(baseUrl + "/as");
		signedIn("session-anna");
		credentials.failure = new IdentityAssertionGrantException(Step.REDEMPTION, Reason.REFUSED, "invalid_grant",
				"the client is not known", "The authorization server answered invalid_grant", null);

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(null));

		assertTrue(status.isHasErrorMessages(), all(status));
		assertNotNull(status.getResult(), all(status));
		assertEquals(Boolean.TRUE, status.getResult().getOauth2SeparateAuthorizationServer());
		assertTrue(all(status).contains("Client at the agent's authorization server"), all(status));
		assertNotNull(message(status, "5. The access token, asked of the agent's authorization server"), all(status));
	}

	/** A card that names only a token address, which is not the one of the login: the client is asked for. */
	@Test
	void aCardWithOnlyATokenAddressOfAnotherServerAsksForTheClient() {
		cardSchemes = Map.of("oauth", OAuth2SecurityScheme.builder().flows(new OAuthFlows(null,
				new ClientCredentialsOAuthFlow(null, Map.of("agent:call", "call"), baseUrl + "/as/token"), null))
				.build());
		cardRequirements = List.of(new SecurityRequirement(Map.of("oauth", List.of("agent:call"))));
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		OperationStatus<A2ARemoteAgentConfig> withoutClient = management().testAndDiscovery(formConfig(null));
		assertNotNull(withoutClient.getResult(), all(withoutClient));
		assertEquals(Boolean.TRUE, withoutClient.getResult().getOauth2SeparateAuthorizationServer());
		assertTrue(withoutClient.isHasErrorMessages(), all(withoutClient));
		assertTrue(credentials.targets.isEmpty());

		// with the client of that token address chosen, its configuration gives the issuer
		OperationStatus<A2ARemoteAgentConfig> withClient = management().testAndDiscovery(formConfig(CLIENT));
		assertFalse(withClient.isHasErrorMessages(), all(withClient));
		assertEquals(baseUrl + "/as", withClient.getResult().getOauth2AuthorizationServer());
		assertEquals("agent:call", withClient.getResult().getOauth2Scopes());
	}

	/**
	 * Who presses the check without a single sign-on session: the steps that need no
	 * person are made and kept, the skills are read from the card, and the two steps
	 * made in the name of a person are named as waiting.
	 */
	@Test
	void whoChecksWithoutASingleSignOnSessionKeepsWhatNeedsNoPerson() {
		theCardNamesTheAuthorizationServer(baseUrl + "/as");
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken("admin", "x", List.of()));

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(CLIENT));

		assertFalse(status.isHasErrorMessages(), all(status));
		assertNotNull(status.getResult(), all(status));
		assertEquals(baseUrl + "/as", status.getResult().getOauth2AuthorizationServer());
		assertEquals(1, status.getResult().getSkills().size());
		GUserMessage waiting = message(status, "5. The two token requests, and 6.");
		assertEquals(GUserMessage.MsgServerity.warn, waiting.getSeverity(), all(status));
		assertTrue(waiting.getDetail().contains("'" + LOGIN + "'"), all(status));
		assertTrue(received.stream().allMatch(x -> x.bearer() == null), received.toString());
	}

	/** An agent that refuses the token obtained: the check says what it answered. */
	@Test
	void anAgentThatRefusesTheTokenIsReported() {
		theCardNamesTheAuthorizationServer(baseUrl + "/as");
		signedIn("session-anna");

		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(formConfig(CLIENT));

		assertNull(status.getResult(), all(status));
		GUserMessage refused = message(status, "6. The agent, called as the person");
		assertEquals(GUserMessage.MsgServerity.error, refused.getSeverity(), all(status));
		assertTrue(refused.getDetail().contains("HTTP 401") && refused.getDetail().contains("invalid_token"),
				all(status));
	}

	/**
	 * A saved agent whose card is read again is checked as it is now: an agent whose
	 * calls now go to another address gets the new resource, which the tokens are
	 * then asked for.
	 */
	@Test
	void refreshingTheCardOfASavedAgentChecksItAsItIsNow() {
		theCardNamesTheAuthorizationServer(baseUrl + "/as");
		signedIn("session-anna");
		accepted.add("session-anna-token-1");
		A2ARemoteAgentConfig saved = storedConfig();
		saved.setOauth2Resource("http://elsewhere.example/a2a");

		OperationStatus<A2ARemoteAgentConfig> status = management().refreshAgentCard(saved);

		assertFalse(status.isHasErrorMessages(), all(status));
		assertEquals(baseUrl + "/a2a", status.getResult().getOauth2Resource());
		assertEquals(baseUrl + "/a2a", credentials.targets.get(0).resource());
		assertEquals(1, status.getResult().getSkills().size());
	}

	/** The mode requires the login configuration. */
	@Test
	void theLoginConfigurationIsRequired() {
		A2ARemoteAgentConfig config = formConfig(null);
		config.setOauth2LoginConfigurationCode(" ");
		OperationStatus<A2ARemoteAgentConfig> status = management().testAndDiscovery(config);
		assertNull(status.getResult());
		assertNotNull(message(status, "Missing login configuration"), all(status));
		assertTrue(received.isEmpty());
	}

	// ---------------------------------------------------------------------
	// the calls
	// ---------------------------------------------------------------------

	/** Each call carries the token of the person who asks, and the token kept for a session is used again. */
	@Test
	void aCallCarriesTheTokenOfThePersonWhoAsks() throws Exception {
		accepted.addAll(Set.of("session-anna-token-1", "session-bruno-token-1"));
		A2AClientConnector connector = connector();
		A2ARemoteAgentConfig config = storedConfig();

		signedIn("session-anna");
		assertEquals(REPLY + " to session-anna-token-1", textOf(connector.sendMessage(config, "ping", null)));
		assertEquals(REPLY + " to session-anna-token-1", textOf(connector.sendMessage(config, "ping", null)));
		signedIn("session-bruno");
		assertEquals(REPLY + " to session-bruno-token-1", textOf(connector.sendMessage(config, "ping", null)));

		assertEquals(List.of("session-anna", "session-bruno"), credentials.asked);
		assertTrue(credentials.forgotten.isEmpty());
	}

	/** A token the agent refuses is dropped and a new one asked, once: the call is made again with it. */
	@Test
	void aRefusedTokenIsRenewedOnce() throws Exception {
		accepted.add("session-anna-token-2");
		A2AClientConnector connector = connector();
		signedIn("session-anna");

		assertEquals(REPLY + " to session-anna-token-2", textOf(connector.sendMessage(storedConfig(), "ping", null)));
		assertEquals(List.of("session-anna"), credentials.forgotten);
		assertEquals(List.of(new Received("/a2a", "SendMessage", "session-anna-token-1", 401),
				new Received("/a2a", "SendMessage", "session-anna-token-2", 200)), at("/a2a"));

		// refused again with the new one: the call fails and says what the agent answered, no third token
		accepted.clear();
		received.clear();
		IllegalStateException failure = assertThrows(IllegalStateException.class,
				() -> connector.sendMessage(storedConfig(), "ping", null));
		assertTrue(failure.getMessage().contains("HTTP 401") && failure.getMessage().contains("invalid_token"),
				failure.getMessage());
		assertEquals(2, at("/a2a").size());
	}

	/** The same on a streamed call. */
	@Test
	void aStreamedCallCarriesTheTokenAndRenewsARefusedOne() {
		accepted.add("session-anna-token-2");
		signedIn("session-anna");

		List<StreamingEventKind> events = connector().streamMessage(storedConfig(), "ping", null).collectList().block();

		assertEquals(1, events.size());
		assertEquals(REPLY + " to session-anna-token-2", textOf((EventKind) events.get(0)));
		assertEquals(List.of(new Received("/a2a", "SendStreamingMessage", "session-anna-token-1", 401),
				new Received("/a2a", "SendStreamingMessage", "session-anna-token-2", 200)), at("/a2a"));
	}

	/** A person who is not signed in through single sign-on is told what to do, and the agent is not called. */
	@Test
	void aPersonWithoutASingleSignOnSessionIsToldWhatToDo() {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken("admin", "x", List.of()));

		A2APersonCredentialException failure = assertThrows(A2APersonCredentialException.class,
				() -> connector().sendMessage(storedConfig(), "ping", null));

		assertTrue(failure.getMessage().contains("the login configuration '" + LOGIN + "'"), failure.getMessage());
		assertEquals(Reason.NOT_A_SINGLE_SIGN_ON_SESSION, failure.getGrantFailure().getReason());
		assertNull(failure.getCause(), "the message for the person is the deepest one, the one a network tells them");
		assertNotNull(A2AClientConnector.personCredentialFailure(new RuntimeException(failure)));
		assertTrue(at("/a2a").isEmpty(), received.toString());
	}

	/** A refusal of the identity provider is told as it is, and the agent is not called. */
	@Test
	void aRefusalOfTheIdentityProviderIsTold() {
		signedIn("session-anna");
		credentials.failure = new IdentityAssertionGrantException(Step.GRANT, Reason.REFUSED, "access_denied",
				"not assigned", "The identity provider answered access_denied", null);

		A2APersonCredentialException failure = assertThrows(A2APersonCredentialException.class,
				() -> connector().sendMessage(storedConfig(), "ping", null));

		assertTrue(failure.getMessage().startsWith("The identity provider does not allow this agent for this person"),
				failure.getMessage());
		assertTrue(at("/a2a").isEmpty(), received.toString());
	}

	/**
	 * The token is asked for an address and goes there only: an agent whose calls
	 * now go elsewhere than where the check found it gets none, and neither does an
	 * agent that was never checked.
	 */
	@Test
	void theTokenGoesOnlyToTheAddressItWasAskedFor() {
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		A2ARemoteAgentConfig moved = storedConfig();
		moved.setOauth2Resource("http://elsewhere.example/a2a");
		IllegalStateException elsewhere = assertThrows(IllegalStateException.class,
				() -> connector().sendMessage(moved, "ping", null));
		assertTrue(elsewhere.getMessage().contains("is not the address the connection check found"),
				elsewhere.getMessage());

		A2ARemoteAgentConfig neverChecked = formConfig(CLIENT);
		IllegalStateException unknown = assertThrows(IllegalStateException.class,
				() -> connector().sendMessage(neverChecked, "ping", null));
		assertTrue(unknown.getMessage().contains("the connection check finds them"), unknown.getMessage());

		assertTrue(credentials.targets.isEmpty());
		assertTrue(received.stream().allMatch(x -> x.bearer() == null), received.toString());
	}

	/** A file of the agent on the host the token is for is fetched with it. */
	@Test
	void aFileOfTheAgentIsFetchedWithTheTokenOfThePerson() throws Exception {
		signedIn("session-anna");
		accepted.add("session-anna-token-1");

		A2AClientConnector.LinkedFile file = connector().fetchLinkedFile(storedConfig(), baseUrl + "/files/chart.png");

		assertNotNull(file);
		assertEquals(List.of(new Received("/files/chart.png", "GET", "session-anna-token-1", 200)),
				at("/files/chart.png"));
	}
}
