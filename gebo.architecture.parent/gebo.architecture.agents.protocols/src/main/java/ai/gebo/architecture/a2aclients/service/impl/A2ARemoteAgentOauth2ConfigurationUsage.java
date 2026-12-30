/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.a2aclients.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import ai.gebo.architecture.a2aclients.model.A2AAuthMode;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.architecture.a2aclients.repository.A2ARemoteAgentConfigRepository;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;

/**
 * The remote A2A agents that get their tokens through an OAuth2 configuration:
 * the registered ones whose {@link A2ARemoteAgentConfig#getOauth2AuthenticatorCode()}
 * names it under {@link A2AAuthMode#OAUTH2_CLIENT_CREDENTIALS}, enabled or not,
 * and the ones reached with the single sign-on of the person
 * ({@link A2AAuthMode#IDENTITY_ASSERTION_GRANT}), which name two: the login
 * configuration whose people reach the agent, and the client Gebo.ai has at the
 * agent's own authorization server when it has one.
 *
 * <p>
 * {@link A2AClientConnector} reads that configuration, whatever its purpose, for
 * the token URI and the client secret of each call: deleted, the configuration
 * would leave the agent failing every call. Told here, the configuration cannot be
 * deleted while an agent names it. Under any other mode the connector does not
 * read the code, whatever it names, and the agent does not use the configuration.
 * </p>
 */
@Service
public class A2ARemoteAgentOauth2ConfigurationUsage implements IGOauth2ConfigurationUsage {

	private final A2ARemoteAgentConfigRepository repository;

	public A2ARemoteAgentOauth2ConfigurationUsage(A2ARemoteAgentConfigRepository repository) {
		this.repository = repository;
	}

	@Override
	public List<String> usesOf(String registrationId) {
		if (registrationId == null)
			return List.of();
		return repository.findAll().stream().filter(x -> getsTokensThrough(x, registrationId))
				.map(A2ARemoteAgentOauth2ConfigurationUsage::describe).toList();
	}

	/** Read as the connector reads it: the code compared as it is. */
	private static boolean getsTokensThrough(A2ARemoteAgentConfig agent, String registrationId) {
		if (agent.getAuthMode() == A2AAuthMode.IDENTITY_ASSERTION_GRANT) {
			return registrationId.equals(trimmed(agent.getOauth2AuthenticatorCode()))
					|| registrationId.equals(trimmed(agent.getOauth2LoginConfigurationCode()));
		}
		return agent.getAuthMode() == A2AAuthMode.OAUTH2_CLIENT_CREDENTIALS
				&& registrationId.equals(agent.getOauth2AuthenticatorCode());
	}

	/** As the connector reads the two codes of the single sign-on of the person: trimmed. */
	private static String trimmed(String code) {
		return code != null ? code.trim() : null;
	}

	/** The agent as the administration lists it: by its description, then its code. */
	private static String describe(A2ARemoteAgentConfig agent) {
		String description = agent.getDescription();
		return "the remote A2A agent " + (description != null && !description.isBlank()
				? description + " (" + agent.getCode() + ")"
				: agent.getCode());
	}
}
