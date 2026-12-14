/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyPairGenerator;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.ai.files.GLibraryFile;
import ai.gebo.architecture.ai.files.IGConversationGeneratedFilesStore;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiKeyLocation;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.security.services.ExternalToolCallAudit;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboAwsConnectionCredentials;
import ai.gebo.secrets.model.GeboCustomSecretContent;
import ai.gebo.secrets.model.GeboGoogleJsonSecretContent;
import ai.gebo.secrets.model.GeboGoogleOauth2SecretContent;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.secrets.model.GeboSshKeySecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.services.IGOauth2AccessTokenService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.secrets.services.impl.GOauth2AccessTokenServiceImpl;
import software.amazon.awssdk.http.SdkHttpMethod;
import software.amazon.awssdk.http.SdkHttpRequest;
import software.amazon.awssdk.http.auth.aws.signer.AwsV4HttpSigner;
import software.amazon.awssdk.identity.spi.AwsCredentialsIdentity;

/**
 * The calls to a web service, against a local HTTP server standing in for it and for
 * the servers of the access tokens: the credentials of every kind where the service
 * reads them, the answers as the result of a tool, and what goes wrong.
 */
class OpenApiOperationCallerTest {
	/** A request the server received. */
	private record Received(String method, String uri, Headers headers, String body) {
	}

	private HttpServer server;
	private String address;
	private final List<Received> received = new CopyOnWriteArrayList<>();
	private final List<Received> tokenRequests = new CopyOnWriteArrayList<>();
	private final List<String> validTokens = new CopyOnWriteArrayList<>();
	private Consumer<HttpExchange> answer;
	private final IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
	private final OpenApiClientsConfig settings = new OpenApiClientsConfig();
	private final List<Object[]> kept = new ArrayList<>();
	private final List<SecurityEvent> events = new CopyOnWriteArrayList<>();
	private OpenApiOperationCaller caller;
	private OpenApiServiceConfig service;

	@BeforeEach
	void start() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		address = "http://127.0.0.1:" + server.getAddress().getPort();
		answer = exchange -> respond(exchange, 200, "application/json", "{\"ok\":true}");
		server.createContext("/api", exchange -> {
			received.add(read(exchange));
			answer.accept(exchange);
		});
		server.createContext("/token", exchange -> {
			tokenRequests.add(read(exchange));
			final String token = "token-" + tokenRequests.size();
			validTokens.add(token);
			respond(exchange, 200, "application/json",
					"{\"access_token\":\"" + token + "\",\"token_type\":\"Bearer\",\"expires_in\":3600}");
		});
		server.start();
		final IGOauth2AccessTokenService accessTokens = accessTokens();
		final IGConversationGeneratedFilesStore store = (session, name, type, data) -> {
			kept.add(new Object[] { session, name, type, data });
			return new GLibraryFile("generated", name, data.length, null, "1", type);
		};
		caller = new OpenApiOperationCaller(settings, new OpenApiHttpClient(settings, TestObjects.provider(null)),
				new OpenApiAuthenticator(secrets, accessTokens, settings),
				new OpenApiToolFiles(TestObjects.provider(null), TestObjects.provider(store)),
				new ExternalToolCallAudit(securityLog(events)));
		service = new OpenApiServiceConfig();
		service.setCode("orders");
		service.setDescription("Orders");
		service.setBaseUrl(address + "/api");
		service.setSecretCode("secret");
	}

	/** A security log keeping the events it is given. */
	static IGSecurityAuditLoggerService securityLog(List<SecurityEvent> events) {
		return new IGSecurityAuditLoggerService() {
			@Override
			public void log(SecurityEvent event) {
				events.add(event);
			}

			@Override
			public SecurityEvent newSecurityEvent() {
				return new SecurityEvent(null, "someone", null, "test", null, null, null, null, null);
			}
		};
	}

	/** The platform's own client of the token servers, reading the secrets of this test. */
	private IGOauth2AccessTokenService accessTokens() throws Exception {
		final GOauth2AccessTokenServiceImpl tokens = new GOauth2AccessTokenServiceImpl();
		for (java.lang.reflect.Field field : GOauth2AccessTokenServiceImpl.class.getDeclaredFields()) {
			field.setAccessible(true);
			if (field.getType() == IGeboSecretsAccessService.class) {
				field.set(tokens, secrets);
			} else if (field.getType() == RestTemplateWrapperService.class) {
				field.set(tokens, new RestTemplateWrapperService());
			}
		}
		return tokens;
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private static Received read(HttpExchange exchange) throws IOException {
		final Headers headers = new Headers();
		headers.putAll(exchange.getRequestHeaders());
		return new Received(exchange.getRequestMethod(), exchange.getRequestURI().toString(), headers,
				new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
	}

	private static void respond(HttpExchange exchange, int status, String type, String body) {
		respond(exchange, status, type, body.getBytes(StandardCharsets.UTF_8));
	}

	private static void respond(HttpExchange exchange, int status, String type, byte[] body) {
		try {
			if (type != null) {
				exchange.getResponseHeaders().set("Content-Type", type);
			}
			exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

	private static OpenApiOperation operation(String key) throws Exception {
		return OpenApiDescriptionReaderTest.operation(
				OpenApiDescriptionReader.read(OpenApiDescriptionReaderTest.resource("orders-3.1.yaml"), null), key);
	}

	private String call(String key, String input, ToolContext context) throws Exception {
		return caller.call(service, operation(key), "orders_tool", input, context);
	}

	private void secret(OpenApiAuthenticationType type, AbstractGeboSecretContent content) throws Exception {
		service.setAuthenticationType(type);
		when(secrets.getSecretContentById(any())).thenReturn(content);
	}

	private Received readOrder() throws Exception {
		received.clear();
		assertEquals("{\"ok\":true}", call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null));
		assertEquals(1, received.size());
		return received.get(0);
	}

	private static GeboTokenContent token(String user, String value) {
		final GeboTokenContent content = new GeboTokenContent();
		content.setUser(user);
		content.setToken(value);
		return content;
	}

	// ------------------------------------------------------------- the credentials

	@Test
	void anOpenServiceGetsNoCredentials() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		final Received request = readOrder();
		assertEquals("/api/orders/7", request.uri());
		assertFalse(request.headers().containsKey("Authorization"));
		assertEquals("application/json, */*;q=0.8", request.headers().getFirst("Accept"));
	}

	@Test
	void aUserAndAPasswordOrATokenAreSentAsBasic() throws Exception {
		final GeboUsernamePasswordContent user = new GeboUsernamePasswordContent();
		user.setUsername("erp");
		user.setPassword("pàss");
		secret(OpenApiAuthenticationType.BASIC, user);
		assertEquals(basic("erp:pàss"), readOrder().headers().getFirst("Authorization"));
		secret(OpenApiAuthenticationType.BASIC, token("bot@example.com", "t-1"));
		assertEquals(basic("bot@example.com:t-1"), readOrder().headers().getFirst("Authorization"));
	}

	private static String basic(String pair) {
		return "Basic " + Base64.getEncoder().encodeToString(pair.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	void aTokenIsSentAsBearer() throws Exception {
		secret(OpenApiAuthenticationType.BEARER, token("bot", " t-1\n"));
		assertEquals("Bearer t-1", readOrder().headers().getFirst("Authorization"));
		final GeboGoogleOauth2SecretContent google = new GeboGoogleOauth2SecretContent();
		google.setToken("g-1");
		secret(OpenApiAuthenticationType.BEARER, google);
		assertEquals("Bearer g-1", readOrder().headers().getFirst("Authorization"));
		final GeboCustomSecretContent custom = new GeboCustomSecretContent();
		custom.setContent("c-1");
		secret(OpenApiAuthenticationType.BEARER, custom);
		assertEquals("Bearer c-1", readOrder().headers().getFirst("Authorization"));
	}

	@Test
	void aKeyIsSentWhereTheServiceReadsIt() throws Exception {
		secret(OpenApiAuthenticationType.API_KEY, token("bot", "k 1"));
		service.setApiKeyName("X-Api-Key");
		service.setApiKeyLocation(OpenApiKeyLocation.HEADER);
		Received request = readOrder();
		assertEquals("k 1", request.headers().getFirst("X-Api-Key"));
		assertFalse(request.headers().containsKey("Authorization"));
		service.setApiKeyLocation(OpenApiKeyLocation.QUERY);
		assertEquals("/api/orders/7?X-Api-Key=k%201", readOrder().uri());
		service.setApiKeyLocation(OpenApiKeyLocation.COOKIE);
		assertEquals("X-Api-Key=k%201", readOrder().headers().getFirst("Cookie"));
	}

	@Test
	void anAccessTokenIsAskedForUsedAgainAndAskedForAgainWhenRefused() throws Exception {
		final GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId("platform");
		client.setSecret("s-1");
		secret(OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS, client);
		service.setOauth2TokenUrl(address + "/token");
		service.setOauth2Scopes("orders.read orders.write");
		answer = exchange -> {
			final String given = exchange.getRequestHeaders().getFirst("Authorization");
			final boolean valid = validTokens.stream().anyMatch(x -> ("Bearer " + x).equals(given));
			respond(exchange, valid ? 200 : 401, "application/json", valid ? "{\"ok\":true}" : "{\"error\":\"token\"}");
		};
		assertEquals("Bearer token-1", readOrder().headers().getFirst("Authorization"));
		assertEquals("Bearer token-1", readOrder().headers().getFirst("Authorization"));
		assertEquals(1, tokenRequests.size());
		assertEquals("grant_type=client_credentials&client_id=platform&client_secret=s-1&scope=orders.read+orders.write",
				tokenRequests.get(0).body());

		validTokens.clear();
		received.clear();
		assertEquals("{\"ok\":true}", call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null));
		assertEquals(List.of("Bearer token-1", "Bearer token-2"),
				received.stream().map(x -> x.headers().getFirst("Authorization")).toList());

		service.setOauth2Scopes(" ");
		readOrder();
		assertEquals("grant_type=client_credentials&client_id=platform&client_secret=s-1", tokenRequests.get(2).body(),
				"no scope is asked for when none is set");
	}

	@Test
	void aServiceThatRefusesEveryTokenIsAskedTwiceAndNoMore() throws Exception {
		final GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId("platform");
		client.setSecret("s-1");
		secret(OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS, client);
		service.setOauth2TokenUrl(address + "/token");
		answer = exchange -> respond(exchange, 401, "application/json", "{\"error\":\"no\"}");
		assertEquals("ERROR: the web service answered HTTP 401 Unauthorized: {\"error\":\"no\"}",
				call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null));
		assertEquals(2, received.size());
	}

	@Test
	void aGoogleServiceAccountGetsItsAccessToken() throws Exception {
		final KeyPairGenerator keys = KeyPairGenerator.getInstance("RSA");
		keys.initialize(2048);
		final String key = "-----BEGIN PRIVATE KEY-----\\n"
				+ Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8))
						.encodeToString(keys.generateKeyPair().getPrivate().getEncoded()).replace("\n", "\\n")
				+ "\\n-----END PRIVATE KEY-----\\n";
		final GeboGoogleJsonSecretContent google = new GeboGoogleJsonSecretContent();
		google.setJsonContent("{\"type\":\"service_account\",\"project_id\":\"p\",\"private_key_id\":\"1\",\"private_key\":\"" + key
				+ "\",\"client_email\":\"bot@p.example.com\",\"client_id\":\"2\",\"token_uri\":\"" + address + "/token\"}");
		google.setDelegatedUser("person@example.com");
		secret(OpenApiAuthenticationType.GOOGLE_SERVICE_ACCOUNT, google);
		service.setOauth2Scopes("https://scopes.example.com/a https://scopes.example.com/b");
		assertEquals("Bearer token-1", readOrder().headers().getFirst("Authorization"));
		final String body = tokenRequests.get(0).body();
		final String assertion = body.substring(body.indexOf("assertion=") + 10);
		final String claims = new String(Base64.getUrlDecoder().decode(assertion.split("\\.")[1]), StandardCharsets.UTF_8);
		assertTrue(claims.contains("https://scopes.example.com/a https://scopes.example.com/b"), claims);
		assertTrue(claims.contains("person@example.com"), claims);
	}

	@Test
	void aCallToAwsIsSignedAsItIsSent() throws Exception {
		final GeboAwsConnectionCredentials keys = new GeboAwsConnectionCredentials();
		keys.setAccessKeyId("AKIDEXAMPLE");
		keys.setSecretAccessKey("example-secret");
		keys.setRegion(GeboAwsConnectionCredentials.AwsRegion.EU_WEST_1);
		secret(OpenApiAuthenticationType.AWS_SIGNATURE, keys);
		assertEquals("{\"ok\":true}",
				call("POST /orders", "{\"customer\":\"ACMÉ\",\"lines\":[{\"product\":\"p\"}]}", null));
		final Received request = received.get(0);
		final String authorization = request.headers().getFirst("Authorization");
		assertTrue(authorization.startsWith("AWS4-HMAC-SHA256 Credential=AKIDEXAMPLE/"), authorization);
		assertTrue(authorization.contains("/eu-west-1/execute-api/aws4_request"), authorization);

		// what arrived, signed again at the same instant with the same keys, has the same signature
		final SdkHttpRequest.Builder arrived = SdkHttpRequest.builder().method(SdkHttpMethod.POST)
				.uri(java.net.URI.create(address + request.uri()));
		final String signed = authorization.substring(authorization.indexOf("SignedHeaders=") + 14,
				authorization.indexOf(", Signature="));
		for (String name : signed.split(";")) {
			if (!name.startsWith("x-amz-") && !"host".equals(name)) {
				arrived.putHeader(name, request.headers().getFirst(name));
			}
		}
		final java.time.Instant at = java.time.ZonedDateTime.parse(request.headers().getFirst("X-Amz-Date"),
				java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssX")).toInstant();
		assertEquals(authorization, AwsV4HttpSigner.create().sign(x -> x
				.identity(AwsCredentialsIdentity.create("AKIDEXAMPLE", "example-secret")).request(arrived.build())
				.payload(software.amazon.awssdk.http.ContentStreamProvider
						.fromByteArray(request.body().getBytes(StandardCharsets.UTF_8)))
				.putProperty(AwsV4HttpSigner.SERVICE_SIGNING_NAME, "execute-api")
				.putProperty(AwsV4HttpSigner.REGION_NAME, "eu-west-1")
				.putProperty(AwsV4HttpSigner.SIGNING_CLOCK, java.time.Clock.fixed(at, java.time.ZoneOffset.UTC)))
				.request().firstMatchingHeader("Authorization").orElseThrow());
	}

	@Test
	void aSecretOfAnotherKindOrThatIsGoneIsToldAndNothingIsSent() throws Exception {
		secret(OpenApiAuthenticationType.BEARER, new GeboSshKeySecretContent());
		assertTrue(call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null).contains("of a kind (SSH_KEY)"));
		secret(OpenApiAuthenticationType.BEARER, null);
		assertTrue(call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null).contains("is not there any more"));
		assertTrue(received.isEmpty());
	}

	// ------------------------------------------------------------- the security log

	@Test
	void eachCallIsInTheSecurityLogWithoutItsArgumentsNorItsAnswer() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		final ToolContext context = new ToolContext(Map.of(ToolCallbackDeclarationUtil.CHAT_SESSION_CONTEXT_KEY,
				"session-1", ToolCallbackDeclarationUtil.REQUEST_ID_CONTEXT_KEY, "request-1"));
		assertEquals("{\"ok\":true}", call("GET /orders/{orderId}", "{\"orderId\":\"secret-7\"}", context));
		assertEquals(1, events.size());
		final SecurityEvent event = events.get(0);
		assertEquals("toolInvocation", event.getEventType());
		assertEquals("toolInvocation", event.getCategory());
		assertEquals("openApiToolCall", event.getAction());
		assertEquals("openApiService", event.getResourceType());
		assertEquals("orders", event.getResourceId());
		assertEquals("success", event.getOutcome());
		assertEquals("someone", event.getUserId());
		assertEquals("orders_tool", event.getDetails().get("tool"));
		assertEquals("GET /orders/{orderId}", event.getDetails().get("operation"));
		assertEquals(address + "/api/orders/{orderId}", event.getDetails().get("address"));
		assertEquals(200, event.getDetails().get("httpStatus"));
		assertEquals("session-1", event.getDetails().get("chatSession"));
		assertEquals("request-1", event.getDetails().get("requestId"));
		assertTrue(event.getDetails().get("latencyMs") instanceof Long);
		assertFalse(event.toString().contains("secret-7"), "the arguments are not in the security log");
		assertFalse(event.toString().contains("\"ok\""), "the answer is not in the security log");
	}

	@Test
	void aCallAnsweredWithAnErrorOrNotMadeIsAFailureInTheSecurityLog() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		answer = exchange -> respond(exchange, 500, "text/plain", "private details");
		assertTrue(call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null).startsWith(OpenApiOperationCaller.ERROR));
		secret(OpenApiAuthenticationType.BEARER, null);
		assertTrue(call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null).startsWith(OpenApiOperationCaller.ERROR));
		assertEquals(2, events.size());
		assertEquals("failure", events.get(0).getOutcome());
		assertEquals(500, events.get(0).getDetails().get("httpStatus"));
		assertFalse(events.get(0).toString().contains("private details"), "the answer is not in the security log");
		assertEquals("failure", events.get(1).getOutcome());
		assertNull(events.get(1).getDetails().get("httpStatus"), "nothing was sent");
		assertTrue(events.get(1).getDetails().get("reason").toString().startsWith("not made: "));
	}

	@Test
	void aRenewedAccessTokenIsSaidInTheSecurityLog() throws Exception {
		final GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId("platform");
		client.setSecret("s-1");
		secret(OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS, client);
		service.setOauth2TokenUrl(address + "/token");
		answer = exchange -> respond(exchange, 401, "application/json", "{\"error\":\"no\"}");
		call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null);
		assertEquals(1, events.size(), "one call, one event, however many tries");
		assertEquals(true, events.get(0).getDetails().get("tokenRenewed"));
		assertEquals(401, events.get(0).getDetails().get("httpStatus"));
		assertFalse(events.get(0).toString().contains("token-"), "no token in the security log");
	}

	@Test
	void aCallNobodyAllowedIsDeniedInTheSecurityLog() throws Exception {
		caller.refused(service, operation("GET /orders/{orderId}"), "orders_tool", null, "refused by a person");
		assertEquals(1, events.size());
		assertEquals("denied", events.get(0).getOutcome());
		assertEquals("openApiToolCall", events.get(0).getAction());
		assertEquals("refused by a person", events.get(0).getDetails().get("reason"));
		assertTrue(received.isEmpty());
	}

	// ------------------------------------------------------------- the answers

	@Test
	void anAnswerWithoutContentSaysWhatWasDone() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		answer = exchange -> {
			exchange.getResponseHeaders().set("Location", "/api/orders/8");
			respond(exchange, 201, null, "");
		};
		assertEquals("Done (HTTP 201 Created, /api/orders/8): the web service answered nothing else",
				call("POST /orders", "{\"customer\":\"ACME\",\"lines\":[]}", null));
	}

	@Test
	void whatTheServiceRefusesIsSaidToWhoCalled() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		answer = exchange -> respond(exchange, 422, "application/problem+json", "{\"detail\":\"no such customer\"}");
		assertEquals("ERROR: the web service answered HTTP 422 Unprocessable Content: {\"detail\":\"no such customer\"}",
				call("POST /orders", "{\"customer\":\"ACME\",\"lines\":[]}", null));
		received.clear();
		assertEquals("ERROR: these arguments are required and were not given: customer, lines",
				call("POST /orders", "{}", null));
		assertTrue(received.isEmpty(), "a call that is wrong is not made");
		assertTrue(call("POST /orders", "not json", null).startsWith("ERROR: "));
		server.stop(0);
		assertTrue(call("POST /orders", "{\"customer\":\"ACME\",\"lines\":[]}", null)
				.startsWith("ERROR: the web service could not be called: "));
	}

	@Test
	void aCallIsFollowedOnlyWhenItReadsAndStaysOnTheSameHost() throws Exception {
		secret(OpenApiAuthenticationType.BEARER, token("bot", "t-1"));
		answer = exchange -> {
			final boolean moved = exchange.getRequestURI().getPath().endsWith("/7");
			if (moved) {
				exchange.getResponseHeaders().set("Location", "/api/orders/8");
			}
			respond(exchange, moved ? 302 : 200, "application/json", moved ? "" : "{\"order\":8}");
		};
		assertEquals("{\"order\":8}", call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null));
		answer = exchange -> {
			exchange.getResponseHeaders().set("Location", "http://other.example.com/orders");
			respond(exchange, 307, null, "");
		};
		received.clear();
		assertTrue(call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null).startsWith(
				"ERROR: the web service sends to another address (HTTP 307 Temporary Redirect, http://other.example.com/orders)"));
		assertEquals(1, received.size());
	}

	@Test
	void aFileIsKeptInTheConversation() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		answer = exchange -> {
			exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"../invoice 7.pdf\"");
			respond(exchange, 200, "application/pdf", new byte[] { 1, 2, 3 });
		};
		final ToolContext context = new ToolContext(Map.of(ToolCallbackDeclarationUtil.CHAT_SESSION_CONTEXT_KEY, "chat-1"));
		assertEquals("[file kept in this conversation as generated:invoice 7.pdf (application/pdf, 3 bytes)]",
				call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", context));
		assertEquals("chat-1", kept.get(0)[0]);
		assertEquals("[file application/pdf content]", call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null));
		assertEquals(1, kept.size());
	}

	@Test
	void aLongAnswerIsCutAndKeptWhole() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		settings.setMaxAnswerCharacters(10);
		answer = exchange -> respond(exchange, 200, "text/csv", "0123456789ABCDEF");
		assertEquals("0123456789\n[the answer is cut here: 10 of 16 characters]",
				call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null));
		assertEquals(
				"0123456789\n[the answer is cut here: 10 of 16 characters]"
						+ " [file kept in this conversation as generated:orders_tool.csv (text/csv, 16 bytes)]",
				call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", new ToolContext(
						Map.of(ToolCallbackDeclarationUtil.CHAT_SESSION_CONTEXT_KEY, "chat-1"))));
		settings.setMaxAnswerBytes(8);
		assertTrue(call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null).contains("larger than the 8 bytes"));
	}

	@Test
	void theTextIsReadInTheCharacterSetOfTheAnswer() throws Exception {
		service.setAuthenticationType(OpenApiAuthenticationType.NONE);
		answer = exchange -> respond(exchange, 200, "text/plain; charset=ISO-8859-1",
				"città".getBytes(StandardCharsets.ISO_8859_1));
		assertEquals("città", call("GET /orders/{orderId}", "{\"orderId\":\"7\"}", null));
		assertNull(received.get(0).headers().getFirst("Content-Type"));
	}
}
