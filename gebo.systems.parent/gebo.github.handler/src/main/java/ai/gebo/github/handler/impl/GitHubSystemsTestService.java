/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
	/** Checks the owner of an addressed system; null only in tests of the other systems. */
	private final GitHubAddressService addressService;

	public GitHubSystemsTestService(GitHubApiClientFactory clientFactory) {
		this(clientFactory, null);
	}

	@Autowired
	public GitHubSystemsTestService(GitHubApiClientFactory clientFactory, GitHubAddressService addressService) {
		this.clientFactory = clientFactory;
		this.addressService = addressService;
	}

	public OperationStatus<GGitHubSystem> testGitHubSystem(GGitHubSystem system) {
		OperationStatus<GGitHubSystem> status = new OperationStatus<GGitHubSystem>();
		status.setResult(system);
		if (GGitHubSystem.isOwnerAddressed(system)) {
			return testAddressedSystem(system, status);
		}
		if (GGitHubSystem.isPublicAccess(system)) {
			return testPublicAccess(system, status);
		}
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

	/**
	 * A system reading the one owner of its address: the address gives the base
	 * URI and the owner, then GitHub is asked what the owner is and, with
	 * credentials, what the token reads of it.
	 */
	private OperationStatus<GGitHubSystem> testAddressedSystem(GGitHubSystem system,
			OperationStatus<GGitHubSystem> status) {
		GitHubAddress parsed;
		try {
			parsed = GitHubAddressService.applyAddress(system);
		} catch (IllegalArgumentException e) {
			status.getMessages().add(GUserMessage.errorMessage("Not a GitHub address", e.getMessage()));
			return status;
		}
		boolean publicAccess = GGitHubSystem.isPublicAccess(system);
		if (!publicAccess && (system.getSecretCode() == null || system.getSecretCode().isBlank())) {
			status.getMessages().add(GUserMessage.errorMessage("No credentials",
					"Choose the identity the system reads with, or public access"));
			return status;
		}
		if (addressService == null) {
			throw new IllegalStateException("No GitHub address service");
		}
		try {
			GitHubConnection connection = clientFactory.getConnection(system);
			addressService.inspect(parsed, connection,
					publicAccess ? GitHubAddressService.Mode.PUBLIC : GitHubAddressService.Mode.CREDENTIALS,
					system.getCode(), status.getMessages());
		} catch (GeboCryptSecretException e) {
			LOGGER.error("Cannot read the GitHub credentials " + system.getSecretCode(), e);
			status.getMessages().add(GUserMessage.errorMessage("Credentials access error",
					"Something went wrong reading the stored credentials"));
		} catch (IllegalArgumentException e) {
			status.getMessages().add(GUserMessage.errorMessage("Wrong credentials type", e.getMessage()));
		}
		return status;
	}

	/**
	 * Public access: no credentials, so the declared owners are what is read; each
	 * must exist (one call each).
	 */
	private OperationStatus<GGitHubSystem> testPublicAccess(GGitHubSystem system,
			OperationStatus<GGitHubSystem> status) {
		List<String> owners = new ArrayList<String>();
		for (String owner : system.getOwners() != null ? system.getOwners() : List.<String>of()) {
			if (owner != null && !owner.isBlank()) {
				owners.add(owner.trim());
			}
		}
		if (owners.isEmpty()) {
			status.getMessages().add(GUserMessage.errorMessage("No owners",
					"Public access reads the public repositories of the listed owners only: list at least one user or organization"));
			return status;
		}
		String address = GitHubApiClientFactory.normalizeBaseUri(system.getBaseUri());
		try {
			GitHubConnection connection = clientFactory.getConnection(system);
			for (String owner : owners) {
				try {
					connection.users().usersGetByUsername(owner);
				} catch (RestClientResponseException e) {
					if (e.getStatusCode().value() != 404) {
						throw e;
					}
					status.getMessages().add(GUserMessage.errorMessage("Unknown owner",
							"No GitHub user or organization " + owner + " on " + connection.getBaseUri()));
				}
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("GitHub system {} answered with public access for the owners {}", address, owners);
			}
			if (!status.isHasErrorMessages()) {
				status.getMessages().add(GUserMessage.successMessage("GitHub connected",
						"Connected to " + connection.getBaseUri() + " with public access, no credentials: the public repositories of "
								+ String.join(", ", owners)
								+ " are read, without Discussions and Actions job logs, within GitHub's limit of 60 requests an hour"));
			}
		} catch (GeboCryptSecretException e) {
			// not reached: public access reads no credentials
			LOGGER.error("GitHub public access asked for credentials", e);
			status.getMessages().add(GUserMessage.errorMessage("Credentials access error", e.getMessage()));
		} catch (RestClientResponseException e) {
			LOGGER.warn("GitHub public access test to " + address + " failed", e);
			int code = e.getStatusCode().value();
			String detail = code == 404
					? "No GitHub REST API at this address (404): check the base URI (https://<host>/api/v3 for an Enterprise Server)"
					: GitHubErrors.refused(e, true);
			status.getMessages().add(GUserMessage.errorMessage("Cannot connect to GitHub", detail));
		} catch (RestClientException e) {
			LOGGER.warn("GitHub public access test to " + address + " failed", e);
			status.getMessages().add(GUserMessage.errorMessage("Cannot reach GitHub",
					GitHubErrors.unreachable(e, address)));
		}
		return status;
	}
}
