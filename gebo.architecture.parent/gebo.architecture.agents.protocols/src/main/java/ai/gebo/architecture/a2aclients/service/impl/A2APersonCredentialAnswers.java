/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.a2aclients.service.impl;

import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.security.services.IdentityAssertionGrantException;

/**
 * In words, why no access token was obtained for a person on a remote A2A agent
 * reached with their single sign-on, and what to do: what the network of agents
 * reads as the failure of the call, and what the connection check shows.
 */
final class A2APersonCredentialAnswers {
	/** The step of the connection check that calls the agent with the token of who checks. */
	static final String STEP_AGENT = "6. The agent, called as the person";

	private A2APersonCredentialAnswers() {
	}

	/** The step of the flow where it stopped, as the connection check names it. */
	static String step(IdentityAssertionGrantException failure) {
		return switch (failure.getStep()) {
		case SESSION -> "5. The single sign-on session";
		case GRANT -> "5. The grant, asked of the identity provider";
		case REDEMPTION, APPLICATION -> "5. The access token, asked of the agent's authorization server";
		};
	}

	static String describe(IdentityAssertionGrantException failure, A2ARemoteAgentConfig config) {
		String login = config.getOauth2LoginConfigurationCode();
		String code = failure.getCode();
		String said = failure.getDescription() != null ? " (" + failure.getDescription() + ")" : "";
		switch (failure.getReason()) {
		case NOT_A_SINGLE_SIGN_ON_SESSION:
		case NO_OPEN_SESSION:
			return "this agent is reached in the name of the person, with the single sign-on of the organization: it"
					+ " needs the person connected to Gebo.ai through the login configuration '" + login
					+ "'. Log in with it and ask again.";
		case OTHER_LOGIN_CONFIGURATION:
			return "this agent is reached with the single sign-on of the login configuration '" + login + "'. "
					+ failure.getMessage() + ". Log in with '" + login + "' and ask again.";
		case NO_ID_TOKEN:
			return "the single sign-on session holds no valid ID token and the identity provider gave no new one:"
					+ " log in again with the login configuration '" + login + "'.";
		case REFUSED:
			break;
		default:
			return failure.getMessage();
		}
		if (failure.getStep() == IdentityAssertionGrantException.Step.GRANT) {
			if ("access_denied".equals(code) || "invalid_target".equals(code)) {
				return "the identity provider does not allow this agent for this person: it answered " + code + said
						+ ". It is for the administrator of the identity provider.";
			}
			if ("insufficient_user_authentication".equals(code)) {
				return "the identity provider asks a new login" + said + ": log in again with the login configuration '"
						+ login + "'.";
			}
			if ("invalid_request".equals(code)) {
				return "the identity provider did not take the ID token of the single sign-on session" + said
						+ ": log in again with the login configuration '" + login + "'.";
			}
			return "the identity provider gave no grant for this agent: it answered " + code + said + ".";
		}
		if ("invalid_grant".equals(code)) {
			return "the authorization server of this agent did not accept the grant of the identity provider" + said
					+ ".";
		}
		if ("access_denied".equals(code)) {
			return "the authorization server of this agent does not allow this person: it answered " + code + said
					+ ".";
		}
		return "the authorization server of this agent gave no access token: it answered " + code + said + ".";
	}

	static String capitalized(String text) {
		return text == null || text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}
}
