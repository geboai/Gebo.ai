/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.mcpclients.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTransportType;
import ai.gebo.model.GUserMessage;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService;
import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService.AuthorizationServerMetadata;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.impl.GOauth2TokenEndpointClient;
import io.modelcontextprotocol.util.Utils;

/**
 * What the connection check finds out about an MCP server reached with the single
 * sign-on of the person, before any token is asked: the authorization server the
 * server declares and the resource it is, from the documents the server and its
 * authorization server publish (RFC 9728, RFC 8414), and whether the two sides
 * list the identity assertion authorization grant. Every step says what was
 * answered, as it came. It asks nothing in the name of a person and sends no
 * credential.
 */
@Service
public class McpIdentityAssertionDiscovery {
	private static final Logger LOGGER = LoggerFactory.getLogger(McpIdentityAssertionDiscovery.class);
	private static final Duration TIMEOUT = Duration.ofSeconds(10);
	private static final String PROTECTED_RESOURCE = "/.well-known/oauth-protected-resource";
	private static final Pattern RESOURCE_METADATA = Pattern.compile("resource_metadata\\s*=\\s*\"([^\"]+)\"");
	private static final Pattern SCOPE = Pattern.compile("(?:^|[\\s,])scope\\s*=\\s*\"([^\"]*)\"");

	static final String STEP_CHALLENGE = "1. The MCP server without a credential";
	static final String STEP_RESOURCE = "2. The protected resource metadata of the MCP server";
	static final String STEP_SERVER = "3. The authorization server of the MCP server";
	static final String STEP_PROVIDER = "4. The identity provider of the login configuration";

	/**
	 * What was found.
	 *
	 * @param resource            the resource identifier of the server; null when the
	 *                            discovery stopped before
	 * @param authorizationServer the issuer of its authorization server; null when the
	 *                            discovery stopped before
	 * @param scopes              the scopes the server names, space separated; null
	 *                            when it names none
	 * @param messages            what each step answered
	 * @param complete            whether the flow can go on to the two requests
	 * @param separateServer      whether the authorization server of the server is
	 *                            another one than the identity provider of the login
	 *                            configuration; null when the discovery stopped
	 *                            before knowing it
	 * @param clientToChoose      whether the two requests wait for the client Gebo.ai
	 *                            has at that other authorization server, which the
	 *                            connection does not name yet
	 */
	public record Found(String resource, String authorizationServer, String scopes, List<GUserMessage> messages,
			boolean complete, Boolean separateServer, boolean clientToChoose) {

		/** A discovery that stopped before the authorization server was known. */
		Found(String resource, String authorizationServer, String scopes, List<GUserMessage> messages,
				boolean complete) {
			this(resource, authorizationServer, scopes, messages, complete, null, false);
		}
	}

	private final GOauth2TokenEndpointClient http;
	private final IGOauth2AuthorizationServerMetadataService metadata;
	private final IGOauth2RuntimeConfigurationDao configurations;

	public McpIdentityAssertionDiscovery(GOauth2TokenEndpointClient http,
			IGOauth2AuthorizationServerMetadataService metadata, IGOauth2RuntimeConfigurationDao configurations) {
		this.http = http;
		this.metadata = metadata;
		this.configurations = configurations;
	}

	public Found discover(MCPClientConfig config) {
		List<GUserMessage> messages = new ArrayList<>();
		// the two configurations the connection names
		Oauth2RuntimeConfiguration login = configurations.findByCode(trim(config.getOauth2LoginConfigurationCode()));
		// the client of the access token: the one the connection names, and when it names none the client of
		// the login configuration, whose provider is then the authorization server of the server too
		boolean ownClient = !isBlank(config.getOauth2AuthenticatorCode());
		Oauth2RuntimeConfiguration client = ownClient ? configurations.findByCode(clientConfigurationCodeOf(config))
				: login;
		if (login == null) {
			messages.add(GUserMessage.errorMessage("Login configuration",
					"The login configuration '" + config.getOauth2LoginConfigurationCode() + "' does not exist"));
		} else if (login.getConfigurationType() != Oauth2ConfigurationType.AUTHENTICATION) {
			messages.add(GUserMessage.errorMessage("Login configuration", "The OAuth2 configuration '"
					+ login.getRegistrationId() + "' is not a login configuration: people do not sign in with it"));
		}
		String clientTokenAddress = client != null && client.getProviderConfig() != null
				? client.getProviderConfig().getTokenUri()
				: null;
		if (client == null) {
			if (ownClient) {
				messages.add(GUserMessage.errorMessage("Client at the server's authorization server",
						"The OAuth2 configuration '" + config.getOauth2AuthenticatorCode() + "' does not exist"));
			}
		} else if (isBlank(clientTokenAddress)) {
			messages.add(GUserMessage.errorMessage(ownClient ? "Client at the server's authorization server"
					: "Login configuration",
					"The OAuth2 configuration '" + client.getRegistrationId() + "' names no token address"));
		}
		if (!messages.isEmpty()) {
			return new Found(null, null, null, messages, false);
		}

		// 1. the challenge
		URI endpoint = endpointOf(config);
		String base = stripSlash(config.getBaseUrl().trim());
		String challenged = null;
		String challengeScopes = null;
		try {
			HttpRequest request = HttpRequest.newBuilder(endpoint).timeout(TIMEOUT)
					.header("Accept", "application/json, text/event-stream").GET().build();
			HttpResponse<InputStream> response = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
					.connectTimeout(TIMEOUT).build().send(request, BodyHandlers.ofInputStream());
			// an accepted stream stays open: it is not read
			response.body().close();
			String challenge = String.join(", ", response.headers().allValues("WWW-Authenticate"));
			Matcher address = RESOURCE_METADATA.matcher(challenge);
			if (address.find()) {
				challenged = address.group(1);
			}
			Matcher scope = SCOPE.matcher(challenge);
			if (scope.find() && !scope.group(1).isBlank()) {
				challengeScopes = scope.group(1).trim();
			}
			messages.add(GUserMessage.infoMessage(STEP_CHALLENGE,
					endpoint + " answered HTTP " + response.statusCode()
							+ (challenge.isBlank() ? ", with no WWW-Authenticate header"
									: ", with WWW-Authenticate: " + challenge)
							+ (challenged == null
									? ": the address of its protected resource metadata is built from its own address"
									: "")));
		} catch (IOException | RuntimeException e) {
			messages.add(GUserMessage.errorMessage(STEP_CHALLENGE, endpoint + " did not answer: " + e.getMessage()));
			return new Found(null, null, null, messages, false);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			messages.add(GUserMessage.errorMessage(STEP_CHALLENGE, endpoint + " did not answer in time"));
			return new Found(null, null, null, messages, false);
		}

		// 2. the protected resource metadata
		Set<String> addresses = new LinkedHashSet<>();
		if (challenged != null) {
			addresses.add(challenged);
		}
		String origin = endpoint.getScheme() + "://" + endpoint.getRawAuthority();
		String path = endpoint.getRawPath() != null ? stripSlash(endpoint.getRawPath()) : "";
		addresses.add(origin + PROTECTED_RESOURCE + path);
		addresses.add(origin + PROTECTED_RESOURCE);
		GOauth2TokenEndpointClient.Answer document = null;
		String readFrom = null;
		List<String> tried = new ArrayList<>();
		for (String address : addresses) {
			try {
				if (!isHttp(address)) {
					tried.add(address + " is not an http address");
					continue;
				}
				GOauth2TokenEndpointClient.Answer answer = http.get(address);
				if (answer.status() == 200 && !answer.body().isEmpty()) {
					document = answer;
					readFrom = address;
					break;
				}
				tried.add(address + " answered HTTP " + answer.status());
			} catch (IOException | RuntimeException e) {
				tried.add(e.getMessage());
			}
		}
		if (document == null) {
			messages.add(GUserMessage.errorMessage(STEP_RESOURCE,
					"The MCP server declares no authorization server: it publishes no protected resource metadata ("
							+ String.join("; ", tried) + ")"));
			return new Found(null, null, null, messages, false);
		}
		String resource = document.string("resource");
		List<String> issuers = strings(document.body().get("authorization_servers"));
		List<String> supportedScopes = strings(document.body().get("scopes_supported"));
		if (!isResourceOf(config, resource)) {
			// RFC 9728 section 3.3: a document for another resource is not used
			messages.add(GUserMessage.errorMessage(STEP_RESOURCE, "The document at " + readFrom + " is for the resource "
					+ resource + ", which is not the address of this connection (" + endpoint + "): it is not used"));
			return new Found(null, null, null, messages, false);
		}
		if (issuers.isEmpty()) {
			messages.add(GUserMessage.errorMessage(STEP_RESOURCE, "The MCP server declares no authorization server: the"
					+ " document at " + readFrom + " has no authorization_servers"));
			return new Found(resource, null, null, messages, false);
		}
		String scopes = challengeScopes != null ? challengeScopes
				: supportedScopes.isEmpty() ? null : String.join(" ", supportedScopes);
		messages.add(GUserMessage.infoMessage(STEP_RESOURCE, "Read from " + readFrom + ": resource " + resource
				+ ", authorization servers " + issuers + (scopes != null ? ", scopes " + scopes : "")));

		// 3. the authorization server: the one the chosen client is registered at, when the server names several
		AuthorizationServerMetadata server = null;
		List<String> unread = new ArrayList<>();
		for (String issuer : issuers) {
			try {
				if (!isHttp(issuer)) {
					unread.add(issuer + " is not an http address");
					continue;
				}
				AuthorizationServerMetadata read = metadata.metadataOf(issuer, true);
				if (sameAddress(read.tokenEndpoint(), clientTokenAddress)) {
					server = read;
					break;
				}
				if (server == null) {
					server = read;
				}
			} catch (IdentityAssertionGrantException | RuntimeException e) {
				unread.add(e.getMessage());
			}
		}
		if (server == null) {
			messages.add(GUserMessage.errorMessage(STEP_SERVER, String.join("; ", unread)));
			return new Found(resource, null, scopes, messages, false);
		}
		boolean profile = server.listsIdentityAssertionGrantProfile();
		boolean grantType = server.listsJwtBearerGrant();
		String described = "Issuer " + server.issuer() + ", metadata read from " + server.readFrom() + ", token address "
				+ server.tokenEndpoint() + ". It lists the identity assertion grant profile: " + (profile ? "yes" : "no")
				+ "; the JWT bearer grant type: " + (grantType ? "yes" : "no");
		if (!profile && !grantType) {
			messages.add(GUserMessage.errorMessage(STEP_SERVER, described
					+ ". The authorization server lists neither the grant profile nor the JWT bearer grant type: it"
					+ " does not issue access tokens for an identity assertion grant"));
			return new Found(resource, server.issuer(), scopes, messages, false);
		}
		boolean sameTokenAddress = sameAddress(server.tokenEndpoint(), clientTokenAddress);
		// the server has an authorization server of its own when its token address is not the one of the
		// identity provider people sign in at
		String loginTokenAddress = login.getProviderConfig() != null ? login.getProviderConfig().getTokenUri() : null;
		boolean separateServer = !sameAddress(server.tokenEndpoint(), loginTokenAddress);
		if (!ownClient && sameTokenAddress) {
			described += ". It is the identity provider of the login configuration '" + login.getRegistrationId()
					+ "': the client of that configuration asks the access token too";
		}
		messages.add(profile ? GUserMessage.infoMessage(STEP_SERVER, described)
				: GUserMessage.warnMessage(STEP_SERVER, described
						+ ". The profile is not listed: the grant is tried all the same"));
		if (!sameTokenAddress && ownClient) {
			messages.add(GUserMessage.warnMessage(STEP_SERVER, "The authorization server names the token address "
					+ server.tokenEndpoint() + ", the OAuth2 configuration '" + client.getRegistrationId() + "' names "
					+ clientTokenAddress + ": the client secret is sent to the address of its configuration only"));
		} else if (!sameTokenAddress) {
			messages.add(GUserMessage.warnMessage(STEP_SERVER, "The authorization server of the MCP server names the"
					+ " token address " + server.tokenEndpoint() + ", the login configuration '"
					+ login.getRegistrationId() + "' names " + clientTokenAddress + ": the server has an authorization"
					+ " server of its own. Choose in 'Client at the server's authorization server', which the form"
					+ " shows now, the client Gebo.ai has there; the client secret of the login configuration is"
					+ " sent to its own address only"));
		}

		// 4. the identity provider
		String providerIssuer = login.getProviderConfig() != null ? login.getProviderConfig().getIssuerUri() : null;
		if (isBlank(providerIssuer)) {
			messages.add(GUserMessage.infoMessage(STEP_PROVIDER, "The login configuration '" + login.getRegistrationId()
					+ "' names no issuer: the metadata of its provider are not read"));
		} else {
			try {
				AuthorizationServerMetadata provider = metadata.metadataOf(providerIssuer.trim(), true);
				messages.add(provider.issuesIdentityAssertionGrants()
						? GUserMessage.infoMessage(STEP_PROVIDER, "Issuer " + provider.issuer()
								+ " lists the identity assertion grant among the tokens it issues")
						: GUserMessage.warnMessage(STEP_PROVIDER, "Issuer " + provider.issuer() + " (metadata read from "
								+ provider.readFrom() + ") does not list the identity assertion grant among the tokens"
								+ " it issues: the grant is asked all the same"));
			} catch (IdentityAssertionGrantException | RuntimeException e) {
				LOGGER.debug("The metadata of the identity provider " + providerIssuer + " cannot be read", e);
				messages.add(GUserMessage.warnMessage(STEP_PROVIDER, e.getMessage()));
			}
		}
		return new Found(resource, server.issuer(), scopes, messages, true, separateServer,
				separateServer && !ownClient);
	}

	/** The address the transport of the connection calls. */
	/**
	 * Whether a resource identifier is the one of the server a connection reaches:
	 * the address of its endpoint, or its base address (RFC 9728 section 3.3).
	 */
	static boolean isResourceOf(MCPClientConfig config, String resource) {
		if (isBlank(resource) || isBlank(config.getBaseUrl())) {
			return false;
		}
		try {
			return stripSlash(resource.trim()).equals(stripSlash(endpointOf(config).toString()))
					|| stripSlash(resource.trim()).equals(stripSlash(config.getBaseUrl().trim()));
		} catch (RuntimeException notAnAddress) {
			return false;
		}
	}

	private static URI endpointOf(MCPClientConfig config) {
		String endpoint = config.getTransportType() == MCPTransportType.SSE_LEGACY
				? (isBlank(config.getSseEndpoint()) ? "/sse" : config.getSseEndpoint())
				: (isBlank(config.getMcpEndpoint()) ? "/mcp" : config.getMcpEndpoint());
		return Utils.resolveUri(URI.create(config.getBaseUrl().trim()), endpoint);
	}

	private static List<String> strings(Object value) {
		return value instanceof List<?> list ? list.stream().filter(x -> x != null).map(String::valueOf).toList()
				: List.of();
	}

	private static boolean isHttp(String address) {
		try {
			String scheme = URI.create(address).getScheme();
			return "https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme);
		} catch (RuntimeException e) {
			return false;
		}
	}

	private static boolean sameAddress(String one, String other) {
		return one != null && other != null && stripSlash(one.trim()).equals(stripSlash(other.trim()));
	}

	private static String stripSlash(String address) {
		String stripped = address;
		while (stripped.endsWith("/")) {
			stripped = stripped.substring(0, stripped.length() - 1);
		}
		return stripped;
	}

	/**
	 * The OAuth2 configuration of the client that asks the access token: the one the
	 * connection names, and when it names none the login configuration itself. An
	 * organization whose MCP server relies on the identity provider Gebo.ai signs
	 * people in with has one client for Gebo.ai there, the one of the login.
	 */
	static String clientConfigurationCodeOf(MCPClientConfig config) {
		String chosen = trim(config.getOauth2AuthenticatorCode());
		return !isBlank(chosen) ? chosen : trim(config.getOauth2LoginConfigurationCode());
	}

	private static String trim(String value) {
		return value != null ? value.trim() : null;
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
