package env;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.JSONObjectUtils;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * The remote A2A agent of the local single sign-on environment. Its agent card,
 * served to everyone, names its authorization server by an OpenID Connect
 * security scheme; the address the calls go to (JSON-RPC) accepts only access
 * tokens of that authorization server, issued for this agent, and answers a
 * message with who the caller is for it. Every decision is printed, so a run
 * shows what was presented and why it was accepted or refused.
 *
 * Settings (environment): PORT, A2A_ENDPOINT (the address the calls go to),
 * AS_ISSUER, AS_JWKS_URI, AS_CA_FILE, TOKEN_AUDIENCE, A2A_SCOPES, and
 * A2A_RESOURCE_METADATA=1 to publish protected resource metadata (RFC 9728) too
 * and name them in a refusal.
 */
public class ProtectedA2AAgent {

	public static void main(String[] args) throws Exception {
		final int port = Integer.parseInt(env("PORT", "3200"));
		final String endpoint = env("A2A_ENDPOINT", "http://a2a.localhost:3200/a2a");
		final String issuer = env("AS_ISSUER", "http://as.localhost:8080/realms/mcp");
		final String jwksUri = env("AS_JWKS_URI", issuer + "/protocol/openid-connect/certs");
		// what the access tokens name as their audience: this agent, unless the authorization server names another
		final String audience = env("TOKEN_AUDIENCE", endpoint);
		final String scopes = env("A2A_SCOPES", "a2a:call");
		final boolean resourceMetadata = "1".equals(env("A2A_RESOURCE_METADATA", "0"));
		trust(env("AS_CA_FILE", ""));
		final URI endpointUri = URI.create(endpoint);
		final String origin = endpointUri.getScheme() + "://" + endpointUri.getAuthority();
		final String metadataPath = "/.well-known/oauth-protected-resource" + endpointUri.getPath();

		final JWKSource<SecurityContext> keys = JWKSourceBuilder.create(URI.create(jwksUri).toURL()).build();
		final DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
		processor.setJWSKeySelector(new JWSVerificationKeySelector<>(
				java.util.Set.of(JWSAlgorithm.RS256, JWSAlgorithm.ES256, JWSAlgorithm.PS256), keys));
		// issuer, expiry and audience are checked below, each with its own message
		processor.setJWTClaimsSetVerifier((claims, context) -> {
		});

		final Map<String, Object> skill = new LinkedHashMap<>();
		skill.put("id", "whoami");
		skill.put("name", "Who am I");
		skill.put("description", "Tells who the caller is for this agent: the person the presented access token was"
				+ " issued for, and the audience of that token");
		skill.put("tags", List.of("identity"));
		skill.put("examples", List.of("Who am I for you?"));
		skill.put("inputModes", List.of("text/plain"));
		skill.put("outputModes", List.of("text/plain"));
		final Map<String, Object> card = new LinkedHashMap<>();
		card.put("name", "Local protected A2A agent");
		card.put("description", "Answers only callers who present an access token issued for this agent, and tells"
				+ " them who they are for it");
		card.put("version", "1.0.0");
		card.put("capabilities", Map.of("streaming", false, "pushNotifications", false, "extendedAgentCard", false));
		card.put("defaultInputModes", List.of("text/plain"));
		card.put("defaultOutputModes", List.of("text/plain"));
		card.put("skills", List.of(skill));
		card.put("securitySchemes", Map.of("sso", Map.of("openIdConnectSecurityScheme",
				Map.of("openIdConnectUrl", issuer + "/.well-known/openid-configuration"))));
		card.put("securityRequirements",
				List.of(Map.of("schemes", Map.of("sso", Map.of("list", List.of(scopes.split("\\s+")))))));
		// the address of the calls as the protocol's version 1.0 declares it, and as its earlier versions did
		card.put("supportedInterfaces",
				List.of(Map.of("url", endpoint, "protocolBinding", "JSONRPC", "protocolVersion", "1.0")));
		card.put("url", endpoint);
		card.put("preferredTransport", "JSONRPC");
		final String cardJson = JSONObjectUtils.toJSONString(card);

		final HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
		server.createContext("/.well-known/agent-card.json", exchange -> {
			System.out.println("card        " + exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath()
					+ (exchange.getRequestHeaders().getFirst("Authorization") != null ? " (a credential was sent)" : ""));
			answer(exchange, 200, cardJson);
		});
		if (resourceMetadata) {
			server.createContext("/.well-known/oauth-protected-resource", exchange -> {
				System.out.println("metadata    GET " + exchange.getRequestURI().getPath());
				Map<String, Object> document = new LinkedHashMap<>();
				document.put("resource", endpoint);
				document.put("authorization_servers", List.of(issuer));
				document.put("bearer_methods_supported", List.of("header"));
				document.put("scopes_supported", List.of(scopes.split("\\s+")));
				document.put("resource_name", "Local protected A2A agent");
				answer(exchange, 200, JSONObjectUtils.toJSONString(document));
			});
		}
		server.createContext(endpointUri.getPath(), exchange -> {
			final String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			final String header = exchange.getRequestHeaders().getFirst("Authorization");
			String refusal = null;
			JWTClaimsSet claims = null;
			if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) {
				refusal = "no bearer token";
			} else {
				try {
					claims = processor.process(header.substring(7).trim(), null);
					if (!issuer.equals(claims.getIssuer())) {
						refusal = "issuer " + claims.getIssuer() + " is not " + issuer;
					} else if (claims.getExpirationTime() == null
							|| claims.getExpirationTime().getTime() < System.currentTimeMillis()) {
						refusal = "token expired at " + claims.getExpirationTime();
					} else if (claims.getAudience() == null || !claims.getAudience().contains(audience)) {
						refusal = "audience " + claims.getAudience() + " does not contain " + audience;
					}
				} catch (Exception notVerified) {
					refusal = "token not verified: " + notVerified.getMessage();
				}
			}
			Map<String, Object> request = Map.of();
			try {
				request = body.isBlank() ? Map.of() : JSONObjectUtils.parse(body);
			} catch (java.text.ParseException notJson) {
				// answered below as a request with no method
			}
			final String method = String.valueOf(request.get("method"));
			if (refusal != null) {
				System.out.println("refused     " + exchange.getRequestMethod() + " " + method + ": " + refusal);
				exchange.getResponseHeaders().add("WWW-Authenticate", "Bearer realm=\"a2a\""
						+ (resourceMetadata ? ", resource_metadata=\"" + origin + metadataPath + "\"" : "")
						+ ", scope=\"" + scopes + "\", error=\"invalid_token\", error_description=\""
						+ refusal.replace('"', '\'') + "\"");
				exchange.sendResponseHeaders(401, -1);
				exchange.close();
				return;
			}
			System.out.println("accepted    " + exchange.getRequestMethod() + " " + method + " sub=" + claims.getSubject()
					+ " username=" + claims.getClaim("preferred_username") + " aud=" + claims.getAudience());
			final Map<String, Object> response = new LinkedHashMap<>();
			response.put("jsonrpc", "2.0");
			response.put("id", request.get("id"));
			if ("SendMessage".equals(method)) {
				final Map<String, Object> message = new LinkedHashMap<>();
				message.put("role", "ROLE_AGENT");
				message.put("parts", List.of(Map.of("text", "subject: " + claims.getSubject() + "\nusername: "
						+ claims.getClaim("preferred_username") + "\nemail: " + claims.getClaim("email") + "\naudience: "
						+ claims.getAudience() + "\nissuer: " + claims.getIssuer() + "\nclient: "
						+ (claims.getClaim("azp") != null ? claims.getClaim("azp") : claims.getClaim("client_id")))));
				message.put("messageId", UUID.randomUUID().toString());
				response.put("result", Map.of("message", message));
			} else {
				response.put("error", Map.of("code", -32601, "message", "Method not found: " + method));
			}
			answer(exchange, 200, JSONObjectUtils.toJSONString(response));
		});
		server.start();
		System.out.println("protected A2A agent on port " + port + ": calls at " + endpoint + ", authorization server "
				+ issuer + ", keys " + jwksUri + ", audience " + audience + ", scopes " + scopes
				+ (resourceMetadata ? ", protected resource metadata at " + origin + metadataPath : ""));
	}

	private static void answer(HttpExchange exchange, int status, String json) throws IOException {
		byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(bytes);
		}
	}

	/** The certificate of an authorization server with a certificate of its own, for reading its keys. */
	private static void trust(String certificateFile) throws Exception {
		if (certificateFile.isEmpty()) {
			return;
		}
		java.security.KeyStore store = java.security.KeyStore.getInstance(java.security.KeyStore.getDefaultType());
		store.load(null, null);
		try (java.io.InputStream in = Files.newInputStream(java.nio.file.Path.of(certificateFile))) {
			int n = 0;
			for (java.security.cert.Certificate certificate : java.security.cert.CertificateFactory.getInstance("X.509")
					.generateCertificates(in)) {
				store.setCertificateEntry("authorization-server-" + n++, certificate);
			}
		}
		javax.net.ssl.TrustManagerFactory trust = javax.net.ssl.TrustManagerFactory
				.getInstance(javax.net.ssl.TrustManagerFactory.getDefaultAlgorithm());
		trust.init(store);
		javax.net.ssl.SSLContext context = javax.net.ssl.SSLContext.getInstance("TLS");
		context.init(null, trust.getTrustManagers(), null);
		javax.net.ssl.HttpsURLConnection.setDefaultSSLSocketFactory(context.getSocketFactory());
	}

	private static String env(String name, String fallback) {
		String value = System.getenv(name);
		return value == null || value.isBlank() ? fallback : value.trim();
	}
}
