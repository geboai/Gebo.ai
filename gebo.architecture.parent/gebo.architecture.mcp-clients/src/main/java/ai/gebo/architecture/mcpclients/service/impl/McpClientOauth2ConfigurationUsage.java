/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.mcpclients.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.McpAuthMode;
import ai.gebo.architecture.mcpclients.repository.McpClientConfigRepository;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;

/**
 * The MCP servers that Gebo reaches with tokens got through an OAuth2
 * configuration: the registered connections whose
 * {@link MCPClientConfig#getOauth2AuthenticatorCode()} names it under
 * {@link McpAuthMode#OAUTH2_CLIENT_CREDENTIALS}, and the ones that name it under
 * {@link McpAuthMode#IDENTITY_ASSERTION_GRANT}, as the client at the server's
 * authorization server or as the login configuration whose sessions reach the
 * server ({@link MCPClientConfig#getOauth2LoginConfigurationCode()}).
 *
 * <p>
 * {@link McpClientConnector} reads that configuration, whatever its purpose, for
 * the token URI and the client secret of each connection: deleted, the
 * configuration would leave the server unreachable. Told here, the configuration
 * cannot be deleted while a connection names it. Under the other modes the
 * connector does not read the code, whatever it names, and the connection does not
 * use the configuration.
 * </p>
 */
@Service
public class McpClientOauth2ConfigurationUsage implements IGOauth2ConfigurationUsage {

	private final McpClientConfigRepository repository;

	public McpClientOauth2ConfigurationUsage(McpClientConfigRepository repository) {
		this.repository = repository;
	}

	@Override
	public List<String> usesOf(String registrationId) {
		if (registrationId == null)
			return List.of();
		return repository.findAll().stream().filter(x -> getsTokensThrough(x, registrationId))
				.map(McpClientOauth2ConfigurationUsage::describe).toList();
	}

	/** Read as the connector reads it: the code compared as it is. */
	private static boolean getsTokensThrough(MCPClientConfig connection, String registrationId) {
		if (connection.getAuthMode() == McpAuthMode.IDENTITY_ASSERTION_GRANT) {
			return registrationId.equals(trimmed(connection.getOauth2AuthenticatorCode()))
					|| registrationId.equals(trimmed(connection.getOauth2LoginConfigurationCode()));
		}
		return connection.getAuthMode() == McpAuthMode.OAUTH2_CLIENT_CREDENTIALS
				&& registrationId.equals(connection.getOauth2AuthenticatorCode());
	}

	/** As the connector reads the two codes of the single sign-on of the person: trimmed. */
	private static String trimmed(String code) {
		return code != null ? code.trim() : null;
	}

	/** The connection as the administration lists it: by its description, then its code. */
	private static String describe(MCPClientConfig connection) {
		String description = connection.getDescription();
		return "the MCP server " + (description != null && !description.isBlank()
				? description + " (" + connection.getCode() + ")"
				: connection.getCode());
	}
}
