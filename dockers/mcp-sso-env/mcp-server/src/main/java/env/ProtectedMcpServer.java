package env;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.catalina.Context;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;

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

/**
 * The MCP server of the local single sign-on environment: a protected resource
 * (RFC 9728) that accepts only access tokens of its own authorization server,
 * issued for itself. Every decision is printed, so a run shows what was
 * presented and why it was accepted or refused.
 *
 * Settings (environment): PORT, MCP_RESOURCE (the address clients call, ending
 * with /mcp), AS_ISSUER, AS_JWKS_URI.
 */
public class ProtectedMcpServer {
	private static final String CLAIMS = "claims";

	public static void main(String[] args) throws Exception {
		final int port = Integer.parseInt(env("PORT", "3100"));
		final String resource = env("MCP_RESOURCE", "http://mcp.localhost:3100/mcp");
		final String issuer = env("AS_ISSUER", "http://as.localhost:8080/realms/mcp");
		final String jwksUri = env("AS_JWKS_URI", issuer + "/protocol/openid-connect/certs");
		// what the access tokens name as their audience: this server, unless the authorization server names another
		final String audience = env("TOKEN_AUDIENCE", resource);
		final String scopes = env("MCP_SCOPES", "mcp:tools");
		trust(env("AS_CA_FILE", ""));
		final URI resourceUri = URI.create(resource);
		final String origin = resourceUri.getScheme() + "://" + resourceUri.getAuthority();
		final String metadataPath = "/.well-known/oauth-protected-resource" + resourceUri.getPath();
		final String metadata = "{\"resource\":\"" + resource + "\",\"authorization_servers\":[\"" + issuer
				+ "\"],\"bearer_methods_supported\":[\"header\"],\"scopes_supported\":[\""
				+ String.join("\",\"", scopes.split("\\s+")) + "\"],"
				+ "\"resource_name\":\"Local protected MCP server\"}";

		final JWKSource<SecurityContext> keys = JWKSourceBuilder.create(URI.create(jwksUri).toURL()).build();
		final DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
		processor.setJWSKeySelector(new JWSVerificationKeySelector<>(
				java.util.Set.of(JWSAlgorithm.RS256, JWSAlgorithm.ES256, JWSAlgorithm.PS256), keys));
		// issuer, expiry and audience are checked below, each with its own message
		processor.setJWTClaimsSetVerifier((claims, context) -> {
		});

		final HttpServletStreamableServerTransportProvider transport = HttpServletStreamableServerTransportProvider
				.builder().mcpEndpoint(resourceUri.getPath()).contextExtractor(request -> {
					Object claims = request.getAttribute(CLAIMS);
					Map<String, Object> values = new HashMap<>();
					if (claims != null) {
						values.put(CLAIMS, claims);
					}
					return McpTransportContext.create(values);
				}).build();

		final McpSchema.Resource handbookResource = McpSchema.Resource.builder().uri("doc://handbook").name("handbook")
				.description("The handbook of the local protected MCP server").mimeType("text/plain").build();
		final List<McpSchema.ResourceContents> handbookText = List.of(new McpSchema.TextResourceContents("doc://handbook",
				"text/plain", "Handbook of the local protected MCP server. Its tools answer only callers who "
						+ "present an access token issued for this server."));
		final SyncResourceSpecification handbook = new SyncResourceSpecification(handbookResource,
				(exchange, request) -> new McpSchema.ReadResourceResult(handbookText));

		final McpSyncServer server = McpServer.sync(transport).serverInfo("local protected MCP server", "1.0")
				.capabilities(McpSchema.ServerCapabilities.builder().tools(true).resources(false, false).build())
				.tools(List.of(SyncToolSpecification.builder()
						.tool(McpSchema.Tool.builder("whoami", Map.of("type", "object", "properties", Map.of()))
								.description("Tells who the caller is for this server: the person the presented "
										+ "access token was issued for, and the audience of that token")
								.build())
						.callHandler((exchange, request) -> {
							JWTClaimsSet claims = (JWTClaimsSet) exchange.transportContext().get(CLAIMS);
							String text = claims == null ? "no token was presented"
									: "subject: " + claims.getSubject() + "\nusername: "
											+ claims.getClaim("preferred_username") + "\nemail: "
											+ claims.getClaim("email") + "\naudience: " + claims.getAudience()
											+ "\nissuer: " + claims.getIssuer() + "\nclient: "
											+ (claims.getClaim("azp") != null ? claims.getClaim("azp")
													: claims.getClaim("client_id"));
							return McpSchema.CallToolResult.builder().addTextContent(text).build();
						}).build()))
				.resources(List.of(handbook))
				.build();

		final Filter guard = (req, res, chain) -> {
			HttpServletRequest request = (HttpServletRequest) req;
			HttpServletResponse response = (HttpServletResponse) res;
			String path = request.getRequestURI();
			if (path.equals(metadataPath) || path.equals("/.well-known/oauth-protected-resource")) {
				System.out.println("metadata    GET " + path);
				response.setContentType("application/json");
				response.getWriter().write(metadata);
				return;
			}
			String header = request.getHeader("Authorization");
			String refusal = null;
			if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) {
				refusal = "no bearer token";
			} else {
				try {
					JWTClaimsSet claims = processor.process(header.substring(7).trim(), null);
					if (!issuer.equals(claims.getIssuer())) {
						refusal = "issuer " + claims.getIssuer() + " is not " + issuer;
					} else if (claims.getExpirationTime() == null
							|| claims.getExpirationTime().getTime() < System.currentTimeMillis()) {
						refusal = "token expired at " + claims.getExpirationTime();
					} else if (claims.getAudience() == null || !claims.getAudience().contains(audience)) {
						refusal = "audience " + claims.getAudience() + " does not contain " + audience;
					} else {
						request.setAttribute(CLAIMS, claims);
						System.out.println("accepted    " + request.getMethod() + " " + path + " sub="
								+ claims.getSubject() + " username=" + claims.getClaim("preferred_username") + " aud="
								+ claims.getAudience());
					}
				} catch (Exception notVerified) {
					refusal = "token not verified: " + notVerified.getMessage();
				}
			}
			if (refusal != null) {
				System.out.println("refused     " + request.getMethod() + " " + path + ": " + refusal);
				response.setStatus(401);
				response.setHeader("WWW-Authenticate", "Bearer resource_metadata=\"" + origin + metadataPath
						+ "\", scope=\"" + scopes + "\", error=\"invalid_token\", error_description=\""
						+ refusal.replace('"', '\'') + "\"");
				return;
			}
			chain.doFilter(req, res);
		};

		final Tomcat tomcat = new Tomcat();
		final String baseDir = Files.createTempDirectory("protected-mcp-server").toString();
		tomcat.setBaseDir(baseDir);
		tomcat.setPort(port);
		tomcat.getConnector();
		final Context context = tomcat.addContext("", baseDir);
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
		System.out.println("protected MCP server on port " + port + ": resource " + resource
				+ ", authorization server " + issuer + ", keys " + jwksUri + ", audience " + audience + ", scopes "
				+ scopes);
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			try {
				server.close();
				tomcat.stop();
			} catch (Exception ignored) {
			}
		}));
		tomcat.getServer().await();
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
