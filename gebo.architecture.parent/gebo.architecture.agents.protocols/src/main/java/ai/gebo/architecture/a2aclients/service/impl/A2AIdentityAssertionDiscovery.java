/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.a2aclients.service.impl;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.a2aproject.sdk.jsonrpc.common.json.JsonUtil;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.OAuth2SecurityScheme;
import org.a2aproject.sdk.spec.OAuthFlows;
import org.a2aproject.sdk.spec.OpenIdConnectSecurityScheme;
import org.a2aproject.sdk.spec.SecurityRequirement;
import org.a2aproject.sdk.spec.SecurityScheme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.model.GUserMessage;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService;
import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService.AuthorizationServerMetadata;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.impl.GOauth2TokenEndpointClient;

/**
 * What the connection check finds out about a remote A2A agent reached with the
 * single sign-on of the person, before any token is asked: the authorization
 * server the agent trusts and the resource the tokens are asked for, and whether
 * the two sides list the identity assertion authorization grant. Every step says
 * what was answered, as it came. It asks nothing in the name of a person and
 * sends no credential.
 * <p>
 * An agent that answers a request without a credential with the address of its
 * protected resource metadata (RFC 9728) is read from that document. Otherwise
 * the agent card tells: its OpenID Connect or OAuth2 security scheme names the
 * authorization server, and the resource is the address the calls go to. A card
 * that names no such scheme leaves the identity provider of the login
 * configuration as the agent's authorization server: one provider for both sides.
 */
@Service
public class A2AIdentityAssertionDiscovery {
	private static final Logger LOGGER = LoggerFactory.getLogger(A2AIdentityAssertionDiscovery.class);
	private static final Duration TIMEOUT = Duration.ofSeconds(10);
	private static final Pattern RESOURCE_METADATA = Pattern.compile("resource_metadata\\s*=\\s*\"([^\"]+)\"");
	private static final Pattern SCOPE = Pattern.compile("(?:^|[\\s,])scope\\s*=\\s*\"([^\"]*)\"");
	private static final String OPENID_CONFIGURATION = "/.well-known/openid-configuration";
	private static final String SERVER_METADATA = "/.well-known/oauth-authorization-server";

	static final String STEP_CARD = "1. The agent without a credential";
	static final String STEP_DECLARED = "2. What the agent declares of its authorization";
	static final String STEP_SERVER = "3. The authorization server of the agent";
	static final String STEP_PROVIDER = "4. The identity provider of the login configuration";
	static final String CLIENT_FIELD = "Client at the agent's authorization server";

	/**
	 * What was found.
	 *
	 * @param resource            the resource the tokens are asked for; null when the
	 *                            discovery stopped before
	 * @param authorizationServer the issuer of the agent's authorization server; null
	 *                            when the discovery stopped before
	 * @param scopes              the scopes the agent names, space separated; null
	 *                            when it names none
	 * @param messages            what each step answered
	 * @param complete            whether the flow can go on to the two requests
	 * @param separateServer      whether the authorization server of the agent is
	 *                            another one than the identity provider of the login
	 *                            configuration; null when the discovery stopped
	 *                            before knowing it
	 * @param clientToChoose      whether the two requests wait for the client Gebo.ai
	 *                            has at that other authorization server, which the
	 *                            agent's configuration does not name yet
	 * @param card                the agent card, when the agent serves it without a
	 *                            credential; null when it asks one
	 */
	public record Found(String resource, String authorizationServer, String scopes, List<GUserMessage> messages,
			boolean complete, Boolean separateServer, boolean clientToChoose, AgentCard card) {
	}

	/** What an answer without a credential tells of where to read the agent's authorization. */
	private record Challenge(String resourceMetadata, String scopes) {
	}

	private final GOauth2TokenEndpointClient http;
	private final IGOauth2AuthorizationServerMetadataService metadata;
	private final IGOauth2RuntimeConfigurationDao configurations;
	private final A2AClientConnector connector;

	public A2AIdentityAssertionDiscovery(GOauth2TokenEndpointClient http,
			IGOauth2AuthorizationServerMetadataService metadata, IGOauth2RuntimeConfigurationDao configurations,
			A2AClientConnector connector) {
		this.http = http;
		this.metadata = metadata;
		this.configurations = configurations;
		this.connector = connector;
	}

	public Found discover(A2ARemoteAgentConfig config) {
		List<GUserMessage> messages = new ArrayList<>();
		// the two configurations the agent's configuration names
		Oauth2RuntimeConfiguration login = configurations.findByCode(trim(config.getOauth2LoginConfigurationCode()));
		// the client of the access token: the one the configuration names, and when it names none the client
		// of the login configuration, whose provider is then the authorization server of the agent too
		boolean ownClient = !isBlank(config.getOauth2AuthenticatorCode());
		Oauth2RuntimeConfiguration client = ownClient
				? configurations.findByCode(A2AClientConnector.clientConfigurationCodeOf(config))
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
				messages.add(GUserMessage.errorMessage(CLIENT_FIELD,
						"The OAuth2 configuration '" + config.getOauth2AuthenticatorCode() + "' does not exist"));
			}
		} else if (isBlank(clientTokenAddress)) {
			messages.add(GUserMessage.errorMessage(ownClient ? CLIENT_FIELD : "Login configuration",
					"The OAuth2 configuration '" + client.getRegistrationId() + "' names no token address"));
		}
		if (!messages.isEmpty()) {
			return stopped(null, null, messages, null);
		}
		String loginTokenAddress = login.getProviderConfig() != null ? login.getProviderConfig().getTokenUri() : null;

		// 1. the card, then the address the calls go to, each asked with no credential
		String cardAddress = config.getAgentCardUrl().trim();
		AgentCard card = null;
		Challenge cardChallenge = null;
		try {
			HttpResponse<String> response = get(cardAddress);
			String challenge = String.join(", ", response.headers().allValues("WWW-Authenticate"));
			if (response.statusCode() / 100 == 2) {
				try {
					card = JsonUtil.fromJson(response.body(), AgentCard.class);
				} catch (Exception notACard) {
					messages.add(GUserMessage.errorMessage(STEP_CARD, cardAddress + " answered HTTP "
							+ response.statusCode() + " with a document that is not an agent card: "
							+ notACard.getMessage()));
					return stopped(null, null, messages, null);
				}
				messages.add(GUserMessage.infoMessage(STEP_CARD, cardAddress + " answered HTTP " + response.statusCode()
						+ ": the card of '" + card.name() + "' is served without a credential"));
			} else if (response.statusCode() == 401 || response.statusCode() == 403) {
				cardChallenge = challengeOf(challenge);
				messages.add(GUserMessage.infoMessage(STEP_CARD, cardAddress + " answered HTTP " + response.statusCode()
						+ (challenge.isBlank() ? ", with no WWW-Authenticate header" : ", with WWW-Authenticate: " + challenge)
						+ ": the card is read with the token of the person"));
			} else {
				messages.add(GUserMessage.errorMessage(STEP_CARD,
						cardAddress + " answered HTTP " + response.statusCode() + ": the agent card is not there"));
				return stopped(null, null, messages, null);
			}
		} catch (IOException | RuntimeException e) {
			messages.add(GUserMessage.errorMessage(STEP_CARD, cardAddress + " did not answer: " + e.getMessage()));
			return stopped(null, null, messages, null);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			messages.add(GUserMessage.errorMessage(STEP_CARD, cardAddress + " did not answer in time"));
			return stopped(null, null, messages, null);
		}
		// the address the calls go to is known from the card, or from the endpoint the configuration sets
		String endpoint = card != null || !isBlank(config.getRpcEndpoint()) ? connector.endpointOf(config, card) : null;
		Challenge endpointChallenge = null;
		if (endpoint != null) {
			if (!isHttp(endpoint)) {
				messages.add(GUserMessage.errorMessage(STEP_CARD,
						"The address the calls go to, " + endpoint + ", is not an http address"));
				return stopped(null, null, messages, card);
			}
			try {
				// the request the check makes later with the token of the person, here with none: it asks the
				// extended card, sends the agent no message and starts no task
				HttpResponse<String> response = connector.askExtendedCard(endpoint, null);
				String challenge = String.join(", ", response.headers().allValues("WWW-Authenticate"));
				if (response.statusCode() == 401 || response.statusCode() == 403) {
					endpointChallenge = challengeOf(challenge);
				}
				messages.add(GUserMessage.infoMessage(STEP_CARD, "The address the calls go to, " + endpoint
						+ ", answered HTTP " + response.statusCode() + " to a request without a credential"
						+ (challenge.isBlank() ? ", with no WWW-Authenticate header" : ", with WWW-Authenticate: " + challenge)));
			} catch (IOException | RuntimeException e) {
				messages.add(GUserMessage.errorMessage(STEP_CARD,
						"The address the calls go to, " + endpoint + ", did not answer: " + e.getMessage()));
				return stopped(null, null, messages, card);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				messages.add(GUserMessage.errorMessage(STEP_CARD,
						"The address the calls go to, " + endpoint + ", did not answer in time"));
				return stopped(null, null, messages, card);
			}
		}
		String metadataAddress = endpointChallenge != null && endpointChallenge.resourceMetadata() != null
				? endpointChallenge.resourceMetadata()
				: cardChallenge != null ? cardChallenge.resourceMetadata() : null;
		String challengeScopes = endpointChallenge != null && endpointChallenge.scopes() != null
				? endpointChallenge.scopes()
				: cardChallenge != null ? cardChallenge.scopes() : null;

		// 2. what the agent declares: its protected resource metadata when it names them, else its card
		String resource;
		String scopes;
		Set<String> issuers = new LinkedHashSet<>();
		Set<String> tokenAddresses = new LinkedHashSet<>();
		if (metadataAddress != null) {
			GOauth2TokenEndpointClient.Answer document;
			try {
				if (!isHttp(metadataAddress)) {
					messages.add(GUserMessage.errorMessage(STEP_DECLARED, "The agent names its protected resource"
							+ " metadata at " + metadataAddress + ", which is not an http address"));
					return stopped(null, null, messages, card);
				}
				document = http.get(metadataAddress);
			} catch (IOException | RuntimeException e) {
				messages.add(GUserMessage.errorMessage(STEP_DECLARED, e.getMessage()));
				return stopped(null, null, messages, card);
			}
			if (document.status() != 200 || document.body().isEmpty()) {
				messages.add(GUserMessage.errorMessage(STEP_DECLARED, "The agent names its protected resource metadata"
						+ " at " + metadataAddress + ", which answered HTTP " + document.status()));
				return stopped(null, null, messages, card);
			}
			resource = document.string("resource");
			// RFC 9728 section 3.3: a document for another resource is not used. Before the card is read the
			// address the calls go to is not known: the document is then for the host of the card, and is
			// compared with that address when the card is read as the person
			boolean ofTheAgent = endpoint != null ? isResourceOf(resource, endpoint)
					: !isBlank(resource) && sameOrigin(resource, cardAddress);
			if (!ofTheAgent) {
				messages.add(GUserMessage.errorMessage(STEP_DECLARED, "The document at " + metadataAddress
						+ " is for the resource " + resource + ", which is not the address of this agent ("
						+ (endpoint != null ? endpoint : cardAddress) + "): it is not used"));
				return stopped(null, null, messages, card);
			}
			issuers.addAll(strings(document.body().get("authorization_servers")));
			if (issuers.isEmpty()) {
				messages.add(GUserMessage.errorMessage(STEP_DECLARED, "The agent declares no authorization server:"
						+ " the document at " + metadataAddress + " has no authorization_servers"));
				return stopped(resource, null, messages, card);
			}
			List<String> supportedScopes = strings(document.body().get("scopes_supported"));
			scopes = challengeScopes != null ? challengeScopes
					: supportedScopes.isEmpty() ? null : String.join(" ", supportedScopes);
			messages.add(GUserMessage.infoMessage(STEP_DECLARED, "Protected resource metadata read from "
					+ metadataAddress + ": resource " + resource + ", authorization servers " + issuers
					+ (scopes != null ? ", scopes " + scopes : "")));
		} else if (card == null) {
			messages.add(GUserMessage.errorMessage(STEP_DECLARED, "The agent card is served only with a credential,"
					+ " and the answer names no protected resource metadata: which authorization server the agent"
					+ " trusts is not told"));
			return stopped(null, null, messages, null);
		} else {
			// the card: the resource is the address the calls go to
			resource = endpoint;
			Declared declared = declaredBy(card);
			scopes = challengeScopes != null ? challengeScopes
					: declared.scopes.isEmpty() ? null : String.join(" ", declared.scopes);
			issuers.addAll(declared.issuers);
			tokenAddresses.addAll(declared.tokenAddresses);
			if (issuers.isEmpty() && tokenAddresses.isEmpty()) {
				String issuer = login.getProviderConfig() != null ? login.getProviderConfig().getIssuerUri() : null;
				if (isBlank(issuer)) {
					messages.add(GUserMessage.errorMessage(STEP_DECLARED, "The agent card names no authorization"
							+ " server (" + declared.described + "), and the login configuration '"
							+ login.getRegistrationId() + "' names no issuer to take as the one of the agent"));
					return stopped(resource, null, messages, card);
				}
				issuers.add(issuer.trim());
				messages.add(GUserMessage.warnMessage(STEP_DECLARED, "The agent card names no authorization server ("
						+ declared.described + "): the identity provider of the login configuration '"
						+ login.getRegistrationId() + "' is taken as the authorization server of the agent. The"
						+ " tokens are asked for the resource " + resource + ", the address the calls go to"));
			} else {
				messages.add(GUserMessage.infoMessage(STEP_DECLARED, "The agent card declares " + declared.described
						+ ". The tokens are asked for the resource " + resource + ", the address the calls go to"
						+ (scopes != null ? ", with the scopes " + scopes : "")));
			}
		}

		// 3. the authorization server: the one the chosen client is registered at, when the agent names several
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
		if (server == null && !tokenAddresses.isEmpty()) {
			// the card names token addresses and no metadata: the issuer is the one of the configuration
			// whose client is registered at one of them
			boolean ofTheClient = tokenAddresses.stream().anyMatch(x -> sameAddress(x, clientTokenAddress));
			if (!ofTheClient) {
				boolean ofTheLogin = tokenAddresses.stream().anyMatch(x -> sameAddress(x, loginTokenAddress));
				if (ownClient) {
					messages.add(GUserMessage.errorMessage(STEP_SERVER, "The agent card names the token address "
							+ String.join(", ", tokenAddresses) + ", the OAuth2 configuration '"
							+ client.getRegistrationId() + "' names " + clientTokenAddress
							+ ": it is not the client Gebo.ai has at the authorization server of the agent"));
					return new Found(resource, null, scopes, messages, false, !ofTheLogin, false, card);
				}
				messages.add(GUserMessage.warnMessage(STEP_SERVER, "The agent card names the token address "
						+ String.join(", ", tokenAddresses) + ", the login configuration '" + login.getRegistrationId()
						+ "' names " + clientTokenAddress + ": the agent has an authorization server of its own."
						+ " Choose in '" + CLIENT_FIELD + "', which the form shows now, the client Gebo.ai has"
						+ " there; the client secret of the login configuration is sent to its own address only"));
				return new Found(resource, null, scopes, messages, false, Boolean.TRUE, true, card);
			}
			String issuer = client.getProviderConfig().getIssuerUri();
			if (isBlank(issuer)) {
				messages.add(GUserMessage.errorMessage(STEP_SERVER, "The agent card names the token address "
						+ clientTokenAddress + " and no metadata of its authorization server, and the OAuth2"
						+ " configuration '" + client.getRegistrationId() + "' of that token address names no issuer:"
						+ " the grant is addressed to the issuer"));
				return stopped(resource, scopes, messages, card);
			}
			try {
				server = metadata.metadataOf(issuer.trim(), true);
			} catch (IdentityAssertionGrantException | RuntimeException e) {
				unread.add(e.getMessage());
			}
		}
		if (server == null) {
			messages.add(GUserMessage.errorMessage(STEP_SERVER, String.join("; ", unread)));
			return stopped(resource, scopes, messages, card);
		}
		boolean profile = server.listsIdentityAssertionGrantProfile();
		boolean grantType = server.listsJwtBearerGrant();
		String described = "Issuer " + server.issuer() + ", metadata read from " + server.readFrom() + ", token address "
				+ server.tokenEndpoint() + ". It lists the identity assertion grant profile: " + (profile ? "yes" : "no")
				+ "; the JWT bearer grant type: " + (grantType ? "yes" : "no");
		// the agent has an authorization server of its own when its token address is not the one of the
		// identity provider people sign in at
		boolean separateServer = !sameAddress(server.tokenEndpoint(), loginTokenAddress);
		if (!profile && !grantType) {
			messages.add(GUserMessage.errorMessage(STEP_SERVER, described
					+ ". The authorization server lists neither the grant profile nor the JWT bearer grant type: it"
					+ " does not issue access tokens for an identity assertion grant"));
			return new Found(resource, server.issuer(), scopes, messages, false, separateServer, false, card);
		}
		boolean sameTokenAddress = sameAddress(server.tokenEndpoint(), clientTokenAddress);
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
			messages.add(GUserMessage.warnMessage(STEP_SERVER, "The authorization server of the agent names the"
					+ " token address " + server.tokenEndpoint() + ", the login configuration '"
					+ login.getRegistrationId() + "' names " + clientTokenAddress + ": the agent has an authorization"
					+ " server of its own. Choose in '" + CLIENT_FIELD + "', which the form shows now, the client"
					+ " Gebo.ai has there; the client secret of the login configuration is sent to its own address"
					+ " only"));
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
				separateServer && !ownClient, card);
	}

	/** A discovery that stopped before the authorization server was known. */
	private static Found stopped(String resource, String scopes, List<GUserMessage> messages, AgentCard card) {
		return new Found(resource, null, scopes, messages, false, null, false, card);
	}

	/** What a card declares of the authorization of its agent. */
	private static final class Declared {
		/** The issuers its OpenID Connect and OAuth2 schemes name, by their metadata addresses. */
		private final Set<String> issuers = new LinkedHashSet<>();
		/** The token addresses of the OAuth2 schemes that name no metadata. */
		private final Set<String> tokenAddresses = new LinkedHashSet<>();
		/** The scopes the card requires of those schemes. */
		private final Set<String> scopes = new LinkedHashSet<>();
		private String described = "no security scheme";
	}

	/**
	 * The OpenID Connect and OAuth2 schemes of a card: the ones its security
	 * requirements name, every one it declares when it has no requirement. The
	 * scopes are the ones the requirements ask of them.
	 */
	private static Declared declaredBy(AgentCard card) {
		Declared declared = new Declared();
		Map<String, SecurityScheme> schemes = card.securitySchemes();
		if (schemes == null || schemes.isEmpty()) {
			return declared;
		}
		Set<String> names = new LinkedHashSet<>();
		if (card.securityRequirements() != null) {
			for (SecurityRequirement requirement : card.securityRequirements()) {
				if (requirement == null || requirement.schemes() == null) {
					continue;
				}
				requirement.schemes().forEach((name, asked) -> {
					names.add(name);
					if (asked != null && isTokenScheme(schemes.get(name))) {
						asked.stream().filter(x -> !isBlank(x)).forEach(x -> declared.scopes.add(x.trim()));
					}
				});
			}
		}
		if (names.isEmpty()) {
			names.addAll(schemes.keySet());
		}
		List<String> described = new ArrayList<>();
		for (String name : names) {
			SecurityScheme scheme = schemes.get(name);
			if (scheme instanceof OpenIdConnectSecurityScheme openId && !isBlank(openId.openIdConnectUrl())) {
				String issuer = issuerOf(openId.openIdConnectUrl().trim());
				declared.issuers.add(issuer);
				described.add("the OpenID Connect scheme '" + name + "' of the issuer " + issuer);
			} else if (scheme instanceof OAuth2SecurityScheme oauth2) {
				if (!isBlank(oauth2.oauth2MetadataUrl())) {
					String issuer = issuerOf(oauth2.oauth2MetadataUrl().trim());
					declared.issuers.add(issuer);
					described.add("the OAuth2 scheme '" + name + "' of the issuer " + issuer);
				} else {
					List<String> addresses = tokenAddressesOf(oauth2.flows());
					declared.tokenAddresses.addAll(addresses);
					described.add("the OAuth2 scheme '" + name + "'" + (addresses.isEmpty() ? ", which names no token"
							+ " address" : " with the token address " + String.join(", ", addresses)));
				}
			} else if (scheme != null) {
				described.add("the scheme '" + name + "', which names no authorization server");
			}
		}
		if (!described.isEmpty()) {
			declared.described = String.join("; ", described);
		}
		return declared;
	}

	private static boolean isTokenScheme(SecurityScheme scheme) {
		return scheme instanceof OpenIdConnectSecurityScheme || scheme instanceof OAuth2SecurityScheme;
	}

	private static List<String> tokenAddressesOf(OAuthFlows flows) {
		List<String> addresses = new ArrayList<>();
		if (flows != null && flows.authorizationCode() != null && !isBlank(flows.authorizationCode().tokenUrl())) {
			addresses.add(flows.authorizationCode().tokenUrl().trim());
		}
		if (flows != null && flows.clientCredentials() != null && !isBlank(flows.clientCredentials().tokenUrl())
				&& !addresses.contains(flows.clientCredentials().tokenUrl().trim())) {
			addresses.add(flows.clientCredentials().tokenUrl().trim());
		}
		return addresses;
	}

	/**
	 * The issuer whose metadata are published at an address: the address without
	 * the well-known part (OpenID Connect Discovery, RFC 8414).
	 */
	static String issuerOf(String metadataAddress) {
		if (metadataAddress.endsWith(OPENID_CONFIGURATION)) {
			return metadataAddress.substring(0, metadataAddress.length() - OPENID_CONFIGURATION.length());
		}
		int at = metadataAddress.indexOf(SERVER_METADATA);
		if (at >= 0) {
			return metadataAddress.substring(0, at) + metadataAddress.substring(at + SERVER_METADATA.length());
		}
		return metadataAddress;
	}

	/**
	 * Whether a resource identifier is the one of an address the calls go to: that
	 * address itself, or its host (scheme, host and port). A token asked for a
	 * resource is sent to such an address only.
	 */
	static boolean isResourceOf(String resource, String address) {
		if (isBlank(resource) || isBlank(address)) {
			return false;
		}
		String asked = stripSlash(resource.trim());
		String called = stripSlash(address.trim());
		String host = originOf(called);
		return asked.equals(called) || (host != null && asked.equalsIgnoreCase(host));
	}

	/** Whether two addresses have the same scheme, host and port. */
	static boolean sameOrigin(String one, String other) {
		String first = one != null ? originOf(one.trim()) : null;
		return first != null && other != null && first.equalsIgnoreCase(originOf(other.trim()));
	}

	/** The scheme, host and port of an http address; null when it is not one. */
	static String originOf(String address) {
		try {
			URI uri = URI.create(address);
			if (uri.getScheme() == null || uri.getHost() == null) {
				return null;
			}
			return uri.getScheme() + "://" + uri.getHost() + (uri.getPort() > -1 ? ":" + uri.getPort() : "");
		} catch (RuntimeException notAnAddress) {
			return null;
		}
	}

	private static Challenge challengeOf(String challenge) {
		String address = null;
		String scopes = null;
		Matcher metadataAddress = RESOURCE_METADATA.matcher(challenge);
		if (metadataAddress.find()) {
			address = metadataAddress.group(1);
		}
		Matcher scope = SCOPE.matcher(challenge);
		if (scope.find() && !scope.group(1).isBlank()) {
			scopes = scope.group(1).trim();
		}
		return new Challenge(address, scopes);
	}

	/** A request with no credential: redirects are not followed. */
	private static HttpResponse<String> get(String address) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(address)).timeout(TIMEOUT)
				.header("Accept", "application/json").GET().build();
		return HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(TIMEOUT).build()
				.send(request, BodyHandlers.ofString());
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

	private static String trim(String value) {
		return value != null ? value.trim() : null;
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
