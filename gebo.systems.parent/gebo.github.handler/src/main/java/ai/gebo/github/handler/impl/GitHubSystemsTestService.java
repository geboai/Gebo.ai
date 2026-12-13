/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.github.client.model.InlineResponse200;
import ai.gebo.github.client.model.InlineResponse20052;
import ai.gebo.github.handler.GGitHubSystem;

/**
 * Checks a GitHub system before it is saved: credentials set, then an
 * authenticated call to the account the token belongs to (an empty base URI is
 * github.com).
 */
@Service
public class GitHubSystemsTestService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubSystemsTestService.class);
	private final GitHubApiClientFactory clientFactory;

	public GitHubSystemsTestService(GitHubApiClientFactory clientFactory) {
		this.clientFactory = clientFactory;
	}

	public OperationStatus<GGitHubSystem> testGitHubSystem(GGitHubSystem system) {
		OperationStatus<GGitHubSystem> status = new OperationStatus<GGitHubSystem>();
		status.setResult(system);
		if (system.getSecretCode() == null || system.getSecretCode().isBlank()) {
			status.getMessages()
					.add(GUserMessage.errorMessage("No credentials", "The GitHub credentials are missing"));
			return status;
		}
		// The address the client really calls: github.com when the system leaves it empty
		String address = GitHubApiClientFactory.normalizeBaseUri(system.getBaseUri());
		try {
			GitHubConnection connection = clientFactory.getConnection(system);
			if (connection.isInstallation()) {
				// an installation token has no account: it reads the repositories it reaches
				InlineResponse200 reached = connection.apps().appsListReposAccessibleToInstallation(1, 1);
				Integer count = reached != null ? reached.getTotalCount() : null;
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("GitHub system {} answered for an installation reaching {} repositories", address,
							count);
				}
				status.getMessages().add(GUserMessage.successMessage("GitHub connected",
						"Connected to " + connection.getBaseUri() + " as a GitHub App installation"
								+ (count != null ? " reaching " + count + " repositories" : "")));
			} else {
				InlineResponse20052 account = connection.users().usersGetAuthenticated();
				String login = account != null ? account.getLogin() : null;
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("GitHub system {} answered for the account {}", address, login);
				}
				status.getMessages().add(GUserMessage.successMessage("GitHub connected",
						"Connected to " + connection.getBaseUri() + (login != null ? " as " + login : "")));
			}
		} catch (GeboCryptSecretException e) {
			LOGGER.error("Cannot read the GitHub credentials " + system.getSecretCode(), e);
			status.getMessages().add(GUserMessage.errorMessage("Credentials access error",
					"Something went wrong reading the stored credentials"));
		} catch (IllegalArgumentException e) {
			status.getMessages().add(GUserMessage.errorMessage("Wrong credentials type", e.getMessage()));
		} catch (RestClientResponseException e) {
			LOGGER.warn("GitHub connection test to " + address + " failed", e);
			int code = e.getStatusCode().value();
			String detail = code == 404
					? "No GitHub REST API at this address (404): check the base URI (https://<host>/api/v3 for an Enterprise Server)"
					: GitHubErrors.refused(e);
			status.getMessages().add(GUserMessage.errorMessage("Cannot connect to GitHub", detail));
		} catch (RestClientException e) {
			LOGGER.warn("GitHub connection test to " + address + " failed", e);
			status.getMessages().add(GUserMessage.errorMessage("Cannot reach GitHub",
					GitHubErrors.unreachable(e, address)));
		}
		return status;
	}
}
