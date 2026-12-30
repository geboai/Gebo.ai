/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.mcpclients.service.impl;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.mcpclients.config.McpClientsConfig;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTransportType;
import ai.gebo.architecture.mcpclients.model.McpAuthMode;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboCustomSecretContent;
import ai.gebo.secrets.model.GeboOauth2TokenSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGOauth2AccessTokenService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGIdentityAssertionCredentialService;
import ai.gebo.security.services.IGIdentityAssertionCredentialService.Target;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.client.transport.McpHttpClientTransportAuthorizationException;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.client.transport.customizer.McpHttpClientTransportAuthorizationErrorHandler;
import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.spec.McpClientTransport;
import io.modelcontextprotocol.util.Utils;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;

/**
 * Builds and connects a {@link McpSyncClient} from a {@link MCPClientConfig}.
 * <p>
 * This component encapsulates everything that depends on the MCP SDK and on the
 * platform credential services: it selects the right client transport for the
 * configured {@link MCPTransportType} and resolves the {@code Authorization}
 * header (or process credentials) for the configured {@link McpAuthMode}, reusing
 * the existing {@link IGeboSecretsAccessService}, {@link IGOauth2AccessTokenService}
 * and {@link IGOauth2RuntimeConfigurationDao}. Keeping it separate lets the
 * management service stay focused on discovery/CRUD orchestration and lets the
 * {@code MCPToolsExporter} reuse the same connection logic later on.
 */
@Service
@AllArgsConstructor
public class McpClientConnector {

	private static final Logger LOGGER = LoggerFactory.getLogger(McpClientConnector.class);

	private static final String DEFAULT_MCP_ENDPOINT = "/mcp";
	/** The SSE endpoint the SDK's legacy SSE transport uses when none is configured. */
	private static final String DEFAULT_SSE_ENDPOINT = "/sse";
	/** How long the question to an SSE endpoint that refused the credentials waits. */
	private static final Duration SSE_PROBE_TIMEOUT = Duration.ofSeconds(10);
	/** How long a token minted to relay the caller's identity to a Gebo peer lives. */
	private static final Duration USER_TOKEN_EXCHANGE_TTL = Duration.ofMinutes(5);

	private final IGeboSecretsAccessService secretsAccessService;
	private final IGOauth2AccessTokenService oauth2AccessTokenService;
	private final IGOauth2RuntimeConfigurationDao oauth2ConfigDao;
	private final IGSecurityService securityService;
	private final LocalJwtTokenProvider jwtTokenProvider;
	private final GeboSecurityConfig securityConfig;
	private final McpClientsConfig clientsConfig;
	/** Obtains the access tokens of {@link McpAuthMode#IDENTITY_ASSERTION_GRANT}. */
	private final IGIdentityAssertionCredentialService personCredentials;

	/**
	 * Builds a fully initialized synchronous MCP client for the given configuration.
	 * The caller owns the returned client and is responsible for closing it (see
	 * {@link #closeQuietly(McpSyncClient)}).
	 *
	 * @param config the MCP client configuration
	 * @return an initialized {@link McpSyncClient}
	 * @throws Exception if the transport cannot be built, credentials cannot be
	 *                   resolved, or the handshake fails
	 */
	public McpSyncClient connectAndInitialize(MCPClientConfig config) throws Exception {
		return connectAndInitialize(config, false);
	}

	/**
	 * The same, for the calls of the tools and for the check of a connection: one
	 * way of opening a connection, so that the check meets what a call meets.
	 *
	 * @param check true for the check of a connection: a credential obtained for the
	 *              person is asked of the servers at that moment, whatever is kept
	 */
	public McpSyncClient connectAndInitialize(MCPClientConfig config, boolean check) throws Exception {
		return connectAndInitialize(config, check, false);
	}

	/**
	 * Whether a work that no person asks reads the server of this connection as the
	 * application Gebo.ai itself: a connection in the mode
	 * {@link McpAuthMode#IDENTITY_ASSERTION_GRANT}, whose calls are otherwise each of
	 * a person. Every other connection has one credential for all its uses.
	 */
	public static boolean readsAsApplication(MCPClientConfig config) {
		return config != null && config.getAuthMode() == McpAuthMode.IDENTITY_ASSERTION_GRANT
				&& config.getTransportType() != MCPTransportType.STDIO;
	}

	/**
	 * A connection that presents the token of the application Gebo.ai itself, asked
	 * with the client the connection uses: for the content handler that reads the
	 * resources of the server into a knowledge base, where no person asks. Only for
	 * a connection that {@link #readsAsApplication}. The calls of the tools never
	 * open it: they are each of a person.
	 *
	 * @param check true for the check of a connection: the token is asked at that
	 *              moment, whatever is kept
	 */
	public McpSyncClient connectAndInitializeAsApplication(MCPClientConfig config, boolean check) throws Exception {
		if (!readsAsApplication(config)) {
			throw new IllegalArgumentException("Only a connection in the mode of the single sign-on of the person is"
					+ " read as the application: this one has one credential for all its uses");
		}
		return connectAndInitialize(config, check, true);
	}

	private McpSyncClient connectAndInitialize(MCPClientConfig config, boolean check, boolean application)
			throws Exception {
		McpPersonCredentialBinding person = null;
		if (readsAsApplication(config)) {
			person = new McpPersonCredentialBinding(personCredentials, personCredentialTarget(config), check,
					application);
			// before anything is opened: with no token for the person there is no connection
			person.context();
		}
		McpClientTransport transport = buildTransport(config, person);
		// the time this server sets for its requests, or the one of the installation
		Integer ownTimeout = config.getRequestTimeoutSeconds();
		Duration requestTimeout = Duration.ofSeconds(
				ownTimeout != null && ownTimeout > 0 ? ownTimeout : clientsConfig.getRequestTimeoutSeconds());
		McpClient.SyncSpec spec = McpClient.sync(transport).requestTimeout(requestTimeout)
				.initializationTimeout(Duration.ofSeconds(clientsConfig.getHandshakeTimeoutSeconds()));
		if (person != null) {
			// the token is resolved for each operation, on the thread that asks it
			spec.transportContextProvider(person::context);
		}
		McpSyncClient client = spec.build();
		client.initialize();
		return client;
	}

	/**
	 * What the credential of a person is asked for, from a connection in the mode
	 * {@link McpAuthMode#IDENTITY_ASSERTION_GRANT}: the authorization server and the
	 * resource are the ones the connection check found and the connection stores.
	 */
	private Target personCredentialTarget(MCPClientConfig config) {
		if (isBlank(config.getOauth2LoginConfigurationCode())) {
			throw new IllegalStateException(
					"authMode IDENTITY_ASSERTION_GRANT requires a login configuration (oauth2LoginConfigurationCode)");
		}
		if (isBlank(config.getOauth2AuthorizationServer()) || isBlank(config.getOauth2Resource())) {
			throw new IllegalStateException("The authorization server and the resource of the MCP server are not known"
					+ " yet: the connection check finds them, and they are stored when the connection is saved");
		}
		if (!McpIdentityAssertionDiscovery.isResourceOf(config, config.getOauth2Resource())) {
			// the address was changed after the check: a token for the server checked then is not sent here
			throw new IllegalStateException("The address of this connection is not the one of the MCP server the"
					+ " connection check found (" + config.getOauth2Resource().trim() + "): the check finds the server"
					+ " of the address as it is now");
		}
		return new Target(config.getCode(), config.getOauth2LoginConfigurationCode().trim(),
				McpIdentityAssertionDiscovery.clientConfigurationCodeOf(config),
				config.getOauth2AuthorizationServer().trim(),
				config.getOauth2Resource().trim(), isBlank(config.getOauth2Scopes()) ? null : config.getOauth2Scopes().trim());
	}

	/**
	 * Why no access token was obtained for the person, when the failure of an
	 * operation is that; null when it is another failure.
	 */
	public static IdentityAssertionGrantException personCredentialFailure(Throwable failure) {
		for (Throwable t = failure; t != null; t = t.getCause() != t ? t.getCause() : null) {
			if (t instanceof IdentityAssertionGrantException grant) {
				return grant;
			}
		}
		return null;
	}

	/**
	 * Closes the given client, swallowing and logging any error so that cleanup
	 * never masks the original outcome.
	 */
	public void closeQuietly(McpSyncClient client) {
		if (client == null) {
			return;
		}
		try {
			client.closeGracefully();
		} catch (Throwable t) {
			LOGGER.warn("Error while closing MCP client gracefully, forcing close", t);
			try {
				client.close();
			} catch (Throwable t2) {
				LOGGER.warn("Error while force-closing MCP client", t2);
			}
		}
	}

	/**
	 * In words, why no access token was obtained for the person and what to do, when
	 * the failure of an operation on the connection is that; null when it is another
	 * failure.
	 */
	public static String describePersonCredentialFailure(Throwable failure, MCPClientConfig config) {
		IdentityAssertionGrantException noToken = personCredentialFailure(failure);
		return noToken != null ? McpPersonCredentialAnswers.describe(noToken, config) : null;
	}

	private McpClientTransport buildTransport(MCPClientConfig config, McpPersonCredentialBinding person)
			throws Exception {
		MCPTransportType transportType = config.getTransportType();
		if (transportType == null) {
			throw new IllegalArgumentException("transportType is required to connect to an MCP server");
		}
		switch (transportType) {
		case STREAMABLE_HTTP:
			return buildStreamableHttpTransport(config, person);
		case SSE_LEGACY:
			return buildSseTransport(config, person);
		case STDIO:
			return buildStdioTransport(config);
		default:
			throw new UnsupportedOperationException("Unsupported MCP transport type: " + transportType);
		}
	}

	private McpClientTransport buildStreamableHttpTransport(MCPClientConfig config, McpPersonCredentialBinding person)
			throws Exception {
		requireBaseUrl(config);
		HttpClientStreamableHttpTransport.Builder builder = HttpClientStreamableHttpTransport
				.builder(config.getBaseUrl());
		String endpoint = config.getMcpEndpoint() != null ? config.getMcpEndpoint() : DEFAULT_MCP_ENDPOINT;
		builder.endpoint(endpoint);
		if (person != null) {
			builder.httpRequestCustomizer(person::customize);
			// a refused token is dropped, and the request made once more with a new one
			builder.authorizationErrorHandler(
					McpHttpClientTransportAuthorizationErrorHandler.fromSync(person::refused));
			return builder.build();
		}
		McpSyncHttpClientRequestCustomizer customizer = buildAuthorizationCustomizer(config);
		if (customizer != null) {
			builder.httpRequestCustomizer(customizer);
		}
		return builder.build();
	}

	private McpClientTransport buildSseTransport(MCPClientConfig config, McpPersonCredentialBinding person)
			throws Exception {
		requireBaseUrl(config);
		HttpClientSseClientTransport.Builder builder = HttpClientSseClientTransport.builder(config.getBaseUrl());
		if (config.getSseEndpoint() != null) {
			builder.sseEndpoint(config.getSseEndpoint());
		}
		if (person != null) {
			builder.httpRequestCustomizer(person::customize);
			return builder.build();
		}
		McpSyncHttpClientRequestCustomizer customizer = buildAuthorizationCustomizer(config);
		if (customizer != null) {
			builder.httpRequestCustomizer(customizer);
		}
		return builder.build();
	}

	private McpClientTransport buildStdioTransport(MCPClientConfig config) {
		if (isBlank(config.getStdioCommand())) {
			throw new IllegalArgumentException("stdioCommand is required for the STDIO transport");
		}
		ServerParameters.Builder paramsBuilder = ServerParameters.builder(config.getStdioCommand());
		if (config.getStdioArgs() != null && !config.getStdioArgs().isEmpty()) {
			paramsBuilder.args(config.getStdioArgs());
		}
		if (config.getStdioEnvironment() != null && !config.getStdioEnvironment().isEmpty()) {
			paramsBuilder.env(config.getStdioEnvironment());
		}
		return new StdioClientTransport(paramsBuilder.build(), McpJsonDefaults.getMapper());
	}

	/**
	 * Resolves the value of the {@code Authorization} header for the configured auth
	 * mode and returns a request customizer that adds it to every HTTP request, or
	 * {@code null} when no authorization is required ({@link McpAuthMode#NONE}). An API
	 * key or static token with an {@link MCPClientConfig#getApiKeyHeaderName() API key
	 * header name} goes bare in that header instead.
	 */
	private McpSyncHttpClientRequestCustomizer buildAuthorizationCustomizer(MCPClientConfig config) throws Exception {
		McpAuthMode authMode = config.getAuthMode();
		if ((authMode == McpAuthMode.API_KEY || authMode == McpAuthMode.STATIC_BEARER_TOKEN)
				&& !isBlank(config.getApiKeyHeaderName())) {
			// the bare key in the header the server reads it from, and no Authorization header
			final String headerName = config.getApiKeyHeaderName().trim();
			final String key = resolveStaticSecretToken(config, authMode);
			return (requestBuilder, method, endpoint, body, context) -> requestBuilder.header(headerName, key);
		}
		final String authorizationHeader = resolveAuthorizationHeader(config);
		if (authorizationHeader == null) {
			return null;
		}
		return (requestBuilder, method, endpoint, body, context) -> requestBuilder.header("Authorization",
				authorizationHeader);
	}

	/**
	 * Resolves the {@code Authorization} header value for every supported auth mode.
	 */
	private String resolveAuthorizationHeader(MCPClientConfig config) throws Exception {
		McpAuthMode authMode = config.getAuthMode();
		if (authMode == null || authMode == McpAuthMode.NONE) {
			return null;
		}
		switch (authMode) {
		case API_KEY:
		case STATIC_BEARER_TOKEN:
			// A statically stored credential (API key or long lived bearer token)
			// referenced by secretCode is sent verbatim as a bearer token.
			return "Bearer " + resolveStaticSecretToken(config, authMode);
		case OAUTH2_CLIENT_CREDENTIALS:
			// Machine-to-machine: obtain a fresh access token from the OAuth2
			// configuration referenced by oauth2AuthenticatorCode.
			return "Bearer " + resolveClientCredentialsToken(config);
		case OAUTH2_AUTHORIZATION_CODE_PER_USER:
		case USER_TOKEN_RELAY:
		case TOKEN_EXCHANGE:
			// Per-user modes: always the caller's own identity, never a stored token,
			// which would make every caller act as the person it belongs to.
			return "Bearer " + exchangeCurrentUserToken();
		case IDENTITY_ASSERTION_GRANT:
			// resolved for each operation by McpPersonCredentialBinding, never captured here
			throw new IllegalStateException(
					"authMode IDENTITY_ASSERTION_GRANT has no header resolved when the connection opens");
		default:
			throw new UnsupportedOperationException("Unsupported MCP auth mode: " + authMode);
		}
	}

	/**
	 * Relays the caller's identity to the remote MCP server, as the A2A client does:
	 * <ul>
	 * <li>in OAuth2 resource-server mode the inbound bearer token of the current
	 * request is relayed as it is, so a remote server trusting the same identity
	 * provider sees the same user;</li>
	 * <li>otherwise a short-lived local JWT is minted for the current user through
	 * {@link LocalJwtTokenProvider}: a Gebo MCP server validates it through the same
	 * chain and runs its tools impersonating that same user.</li>
	 * </ul>
	 */
	private String exchangeCurrentUserToken() {
		// a caller that came with a token of an external identity provider: that token
		// is relayed; a caller that logged in here (a local JWT, an API key) gets a
		// short-lived local token minted, whatever the resource-server setting says
		String relayed = currentResourceServerToken();
		if (!isBlank(relayed)) {
			return relayed;
		}
		UserInfos user = securityService.getCurrentUser();
		if (user == null || isBlank(user.getUsername())) {
			throw new IllegalStateException(
					"Cannot relay user authentication: no authenticated user in the current context");
		}
		Date expiration = new Date(System.currentTimeMillis() + USER_TOKEN_EXCHANGE_TTL.toMillis());
		return jwtTokenProvider.createToken(user.getUsername(), expiration);
	}


	/**
	 * The raw inbound OAuth2 token of the current authentication, JWT or opaque
	 * (both extend {@code AbstractOAuth2TokenAuthenticationToken}).
	 */
	private String currentResourceServerToken() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth instanceof AbstractOAuth2TokenAuthenticationToken<?> tokenAuth && tokenAuth.getToken() != null) {
			return tokenAuth.getToken().getTokenValue();
		}
		return null;
	}

	private String resolveStaticSecretToken(MCPClientConfig config, McpAuthMode authMode) throws Exception {
		if (isBlank(config.getSecretCode())) {
			throw new IllegalStateException("authMode " + authMode + " requires a secretCode pointing to a GeboSecret");
		}
		AbstractGeboSecretContent content = secretsAccessService.getSecretContentById(config.getSecretCode());
		if (content == null) {
			throw new IllegalStateException("Secret '" + config.getSecretCode() + "' could not be resolved");
		}
		if (content instanceof GeboTokenContent tokenContent) {
			return tokenContent.getToken();
		}
		if (content instanceof GeboCustomSecretContent customContent) {
			return customContent.getContent();
		}
		if (content instanceof GeboOauth2TokenSecretContent oauthToken && oauthToken.getAccessToken() != null) {
			return oauthToken.getAccessToken().getTokenValue();
		}
		throw new IllegalStateException("Secret '" + config.getSecretCode() + "' of type " + content.type()
				+ " cannot be used as an API key / bearer token");
	}


	private String resolveClientCredentialsToken(MCPClientConfig config) throws Exception {
		if (isBlank(config.getOauth2AuthenticatorCode())) {
			throw new IllegalStateException(
					"authMode OAUTH2_CLIENT_CREDENTIALS requires an oauth2AuthenticatorCode");
		}
		Oauth2RuntimeConfiguration oauthConfig = oauth2ConfigDao.findByCode(config.getOauth2AuthenticatorCode());
		if (oauthConfig == null) {
			throw new IllegalStateException(
					"OAuth2 configuration '" + config.getOauth2AuthenticatorCode() + "' does not exist");
		}
		String tokenUri = oauthConfig.getProviderConfig() != null ? oauthConfig.getProviderConfig().getTokenUri() : null;
		if (isBlank(tokenUri)) {
			throw new IllegalStateException("OAuth2 configuration '" + config.getOauth2AuthenticatorCode()
					+ "' has no token URI (providerConfig.tokenUri)");
		}
		if (isBlank(oauthConfig.getClientSecretId())) {
			throw new IllegalStateException(
					"OAuth2 configuration '" + config.getOauth2AuthenticatorCode() + "' has no clientSecretId");
		}
		// No scope is modelled on MCPClientConfig yet; the token endpoint is expected
		// to apply a sensible default scope for the client-credentials grant.
		return oauth2AccessTokenService.getAccessToken(tokenUri, null, oauthConfig.getClientSecretId());
	}

	/**
	 * What the server answered when it refused the credentials, in words: the HTTP
	 * status and its {@code WWW-Authenticate} header, which the streamable HTTP
	 * transport hands over with its authorization error; null when the failure is not
	 * one.
	 */
	public static String describeAuthorizationRefusal(Throwable failure) {
		for (Throwable t = failure; t != null; t = t.getCause() != t ? t.getCause() : null) {
			if (t instanceof McpHttpClientTransportAuthorizationException refusal && refusal.getResponseInfo() != null) {
				return describeRefusal(refusal.getResponseInfo().statusCode(), refusal.getResponseInfo().headers());
			}
		}
		return null;
	}

	/**
	 * The legacy SSE transport turns a refusal of the credentials into an initialization
	 * timeout, with neither the status nor the {@code WWW-Authenticate} header: after a
	 * failed test this asks its SSE endpoint once more, with the same credentials, and
	 * says what it answered when it refused them; null for any other transport or
	 * answer.
	 */
	public String probeSseRefusal(MCPClientConfig config) {
		if (config == null || config.getTransportType() != MCPTransportType.SSE_LEGACY || isBlank(config.getBaseUrl())) {
			return null;
		}
		try {
			URI uri = Utils.resolveUri(URI.create(config.getBaseUrl()),
					config.getSseEndpoint() != null ? config.getSseEndpoint() : DEFAULT_SSE_ENDPOINT);
			HttpRequest.Builder builder = HttpRequest.newBuilder(uri).timeout(SSE_PROBE_TIMEOUT)
					.header("Accept", "text/event-stream").GET();
			if (config.getAuthMode() == McpAuthMode.IDENTITY_ASSERTION_GRANT) {
				McpPersonCredentialBinding person = new McpPersonCredentialBinding(personCredentials,
						personCredentialTarget(config), false);
				person.customize(builder, "GET", uri, null, person.context());
			} else {
				McpSyncHttpClientRequestCustomizer customizer = buildAuthorizationCustomizer(config);
				if (customizer != null) {
					customizer.customize(builder, "GET", uri, null, McpTransportContext.EMPTY);
				}
			}
			HttpResponse<InputStream> response = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
					.connectTimeout(SSE_PROBE_TIMEOUT).build().send(builder.build(), BodyHandlers.ofInputStream());
			// an accepted stream stays open: it is not read
			response.body().close();
			if (response.statusCode() == 401 || response.statusCode() == 403) {
				return describeRefusal(response.statusCode(), response.headers());
			}
		} catch (Exception e) {
			LOGGER.debug("The SSE endpoint of the MCP server cannot be asked why it refused the credentials", e);
		}
		return null;
	}

	private static String describeRefusal(int status, HttpHeaders headers) {
		String challenge = String.join(", ", headers.allValues("WWW-Authenticate"));
		return "The MCP server answered HTTP " + status
				+ (challenge.isBlank() ? ", with no WWW-Authenticate header." : ", with WWW-Authenticate: " + challenge);
	}

	private void requireBaseUrl(MCPClientConfig config) {
		if (isBlank(config.getBaseUrl())) {
			throw new IllegalArgumentException(
					"baseUrl is required for the " + config.getTransportType() + " transport");
		}
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
