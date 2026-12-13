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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.github.client.model.FullRepository;
import ai.gebo.github.client.model.InlineResponse20052;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubAccessToken;
import ai.gebo.github.handler.model.GitHubAddressCheck;
import ai.gebo.github.handler.model.GitHubAddressCheckRequest;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;

/**
 * Understands the address of a GitHub owner or repository and checks it on its
 * server: the owner exists (user or organization), the repository is there,
 * and, with credentials, the token is valid and what it reads of the owner
 * (private repositories, single sign-on, the scopes of a classic token). Used
 * by the forms while the administrator types, and by the connection test of a
 * system with an address.
 */
@Service
public class GitHubAddressService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubAddressService.class);
	static final String OAUTH_SCOPES_HEADER = "X-OAuth-Scopes";

	/** How the address is checked. */
	enum Mode {
		/** The system reads without credentials. */
		PUBLIC,
		/** Credentials are coming but not given yet: what can be seen without them. */
		PREVIEW,
		/** With the system's credentials. */
		CREDENTIALS
	}

	private final GitHubApiClientFactory clientFactory;
	private final GitHubSystemsConfigurationDao systemsDao;

	public GitHubAddressService(GitHubApiClientFactory clientFactory, GitHubSystemsConfigurationDao systemsDao) {
		this.clientFactory = clientFactory;
		this.systemsDao = systemsDao;
	}

	/**
	 * Gives a system with an address its base URI and its one owner, from the
	 * address; the address itself becomes the owner's web address.
	 *
	 * @throws IllegalArgumentException when the address is not a GitHub one
	 */
	public static GitHubAddress applyAddress(GGitHubSystem system) {
		GitHubAddress parsed = GitHubAddress.parse(system.getAddress());
		system.setAddress(parsed.ownerWebUri());
		system.setBaseUri(parsed.apiBaseUri());
		system.setOwners(new ArrayList<String>(List.of(parsed.owner())));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub system {} reads the owner {} on {}", system.getCode(), parsed.owner(),
					parsed.apiBaseUri());
		}
		return parsed;
	}

	/** Checks an address typed in a form. */
	public OperationStatus<GitHubAddressCheck> check(GitHubAddressCheckRequest request) {
		OperationStatus<GitHubAddressCheck> status = new OperationStatus<GitHubAddressCheck>();
		GitHubAddress parsed;
		try {
			parsed = GitHubAddress.parse(request != null ? request.address : null);
		} catch (IllegalArgumentException e) {
			status.getMessages().add(GUserMessage.errorMessage("Not a GitHub address", e.getMessage()));
			return status;
		}
		boolean publicAccess = Boolean.TRUE.equals(request.publicAccess);
		boolean typedToken = request.token != null && !request.token.isBlank();
		boolean identity = request.secretCode != null && !request.secretCode.isBlank();
		Mode mode = publicAccess ? Mode.PUBLIC : typedToken || identity ? Mode.CREDENTIALS : Mode.PREVIEW;
		GGitHubSystem system = new GGitHubSystem();
		system.setAddress(parsed.ownerWebUri());
		system.setBaseUri(parsed.apiBaseUri());
		system.setOwners(new ArrayList<String>(List.of(parsed.owner())));
		system.setPublicAccess(publicAccess ? Boolean.TRUE : null);
		system.setSecretCode(identity && !typedToken ? request.secretCode : null);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Checking the GitHub address {} ({}, owner {}, repository {}) {}", request.address,
					parsed.server(), parsed.owner(), parsed.repository(), mode);
		}
		try {
			GitHubConnection connection = mode == Mode.CREDENTIALS && !typedToken ? clientFactory.getConnection(system)
					: clientFactory.getConnection(system,
							typedToken && !publicAccess ? GitHubAccessToken.user(request.token.trim()) : null);
			status.setResult(inspect(parsed, connection, mode, request.systemCode, status.getMessages()));
		} catch (GeboCryptSecretException e) {
			LOGGER.error("Cannot read the GitHub credentials " + request.secretCode, e);
			status.getMessages().add(GUserMessage.errorMessage("Credentials access error",
					"Something went wrong reading the stored credentials"));
		} catch (IllegalArgumentException e) {
			status.getMessages().add(GUserMessage.errorMessage("Wrong credentials type", e.getMessage()));
		}
		if (status.getResult() == null) {
			status.setResult(recognized(parsed));
		}
		return status;
	}

	/** What the address says by itself, before GitHub is asked. */
	static GitHubAddressCheck recognized(GitHubAddress parsed) {
		GitHubAddressCheck check = new GitHubAddressCheck();
		check.server = parsed.server().name();
		check.webBaseUri = parsed.webBaseUri();
		check.apiBaseUri = parsed.apiBaseUri();
		check.address = parsed.ownerWebUri();
		check.owner = parsed.owner();
		check.repository = parsed.repository();
		check.repositoryWebUri = parsed.repositoryWebUri();
		return check;
	}

	/**
	 * Asks GitHub what the address stands for; the findings go to
	 * {@code messages}: errors when the system cannot work, warnings for what it
	 * will not read, a success summary otherwise.
	 */
	GitHubAddressCheck inspect(GitHubAddress parsed, GitHubConnection connection, Mode mode, String systemCode,
			List<GUserMessage> messages) {
		GitHubAddressCheck check = recognized(parsed);
		boolean withToken = mode == Mode.CREDENTIALS;
		String where = parsed.webBaseUri();
		try {
			if (withToken) {
				check.installation = connection.isInstallation();
				if (!connection.isInstallation()) {
					ResponseEntity<InlineResponse20052> me = connection.users().usersGetAuthenticatedWithHttpInfo();
					check.accountLogin = me.getBody() != null ? me.getBody().getLogin() : null;
					scopes(me.getHeaders().getFirst(OAUTH_SCOPES_HEADER), messages);
				}
			}
			InlineResponse20052 account;
			try {
				account = connection.users().usersGetByUsername(parsed.owner());
			} catch (RestClientResponseException e) {
				if (e.getStatusCode().value() != 404) {
					throw e;
				}
				messages.add(GUserMessage.errorMessage("Unknown owner",
						"No GitHub user or organization " + parsed.owner() + " on " + where));
				return check;
			}
			check.owner = account.getLogin() != null ? account.getLogin() : parsed.owner();
			check.address = parsed.webBaseUri() + "/" + check.owner;
			check.ownerName = account.getName();
			check.ownerType = account.getType();
			check.publicRepositories = account.getPublicRepos();
			if (parsed.repository() != null) {
				repository(parsed, check, connection, mode, messages);
			}
			if (mode == Mode.PUBLIC && Integer.valueOf(0).equals(check.publicRepositories)) {
				messages.add(GUserMessage.warnMessage("No public repository",
						check.owner + " has no public repository: public access reads nothing of it"));
			}
			if (withToken) {
				privateRepositories(check, connection, messages);
			}
			duplicate(check, systemCode, messages);
		} catch (RestClientResponseException e) {
			LOGGER.warn("GitHub address check of " + parsed.ownerWebUri() + " failed", e);
			int code = e.getStatusCode().value();
			if (mode == Mode.PREVIEW && code == 401) {
				messages.add(GUserMessage.infoMessage("Sign-in required", "The GitHub server at " + where
						+ " asks every caller to sign in, as a GitHub Enterprise Server in private mode does: give the credentials to check "
						+ parsed.owner()));
				return check;
			}
			messages.add(GUserMessage.errorMessage("Cannot check the address on GitHub",
					code == 404 && !connection.isAnonymous()
							? "No GitHub REST API at " + parsed.apiBaseUri() + " (404): is it a GitHub server?"
							: GitHubErrors.refused(e, mode != Mode.CREDENTIALS)));
			return check;
		} catch (RestClientException e) {
			LOGGER.warn("GitHub address check of " + parsed.ownerWebUri() + " failed", e);
			messages.add(GUserMessage.errorMessage("Cannot reach GitHub",
					GitHubErrors.unreachable(e, parsed.apiBaseUri())));
			return check;
		}
		boolean errors = messages.stream().anyMatch(m -> m.getSeverity() == GUserMessage.MsgServerity.error);
		if (!errors) {
			messages.add(GUserMessage.successMessage("GitHub address recognized", summary(check, mode)));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub address {}: {} {}, {} public repositories, private visible {}, repository {} {}",
					check.address, check.ownerType, check.owner, check.publicRepositories,
					check.privateRepositoriesVisible, check.repository, check.repositoryVisibility);
		}
		return check;
	}

	private void repository(GitHubAddress parsed, GitHubAddressCheck check, GitHubConnection connection, Mode mode,
			List<GUserMessage> messages) {
		try {
			FullRepository repository = connection.repos().reposGet(check.owner, parsed.repository());
			check.repository = repository.getName();
			check.repositoryVisibility = repository.getVisibility() != null ? repository.getVisibility()
					: Boolean.TRUE.equals(repository.isPrivate()) ? "private" : "public";
			check.repositoryWebUri = repository.getHtmlUrl() != null ? repository.getHtmlUrl()
					: parsed.repositoryWebUri();
			check.repositoryReference = GitHubNavigationUtil.toReference(check.owner,
					List.of(new GitHubPathComponent(GitHubPathNodeType.REPOSITORY, check.repository)),
					check.repository);
		} catch (RestClientResponseException e) {
			if (e.getStatusCode().value() != 404 && e.getStatusCode().value() != 403) {
				throw e;
			}
			String detail = e.getStatusCode().value() == 403 ? GitHubErrors.refused(e, mode != Mode.CREDENTIALS)
					: mode == Mode.CREDENTIALS
							? "No repository " + parsed.repository() + " of " + check.owner
									+ " the token can see: it may not exist, or the token's account has no access to it"
							: "No public repository " + parsed.repository() + " of " + check.owner
									+ ": it may not exist, or it is private and needs credentials";
			messages.add(GUserMessage.warnMessage("Repository not found", detail));
		}
	}

	/** Whether the token reads private repositories of the owner, and what to do when not. */
	private void privateRepositories(GitHubAddressCheck check, GitHubConnection connection,
			List<GUserMessage> messages) {
		if (connection.isInstallation()) {
			messages.add(GUserMessage.infoMessage("GitHub App installation",
					"Read as a GitHub App installation: the repositories of " + check.owner
							+ " the app is installed on"));
			return;
		}
		boolean organization = "Organization".equalsIgnoreCase(check.ownerType);
		boolean me = check.accountLogin != null && check.accountLogin.equalsIgnoreCase(check.owner);
		if (!organization && !me) {
			messages.add(GUserMessage.infoMessage("Another user's account", check.owner
					+ " is a user other than the token's account: its public repositories are read, and the private ones the token's account collaborates on"));
			return;
		}
		ResponseEntity<? extends List<?>> page;
		try {
			page = organization
					? connection.repos().reposListForOrgWithHttpInfo(check.owner, "private", null, null, 1, 1)
					: connection.repos().reposListForAuthenticatedUserWithHttpInfo("private", "owner", null, null,
							null, 1, 1, null, null);
		} catch (RestClientResponseException e) {
			if (e.getStatusCode().value() != 403) {
				throw e;
			}
			check.privateRepositoriesVisible = Boolean.FALSE;
			messages.add(GUserMessage.warnMessage("Private repositories not readable", GitHubErrors.refused(e)));
			return;
		}
		check.privateRepositoriesVisible = page.getBody() != null && !page.getBody().isEmpty();
		if (check.privateRepositoriesVisible) {
			messages.add(GUserMessage.infoMessage("Private repositories readable", "The token reads private repositories of "
					+ check.owner + ": Gebo.ai reads what the token's account can read, and the knowledge base access then decides who sees it"));
			return;
		}
		String sso = page.getHeaders().getFirst(GitHubErrors.SSO_HEADER);
		if (sso != null && sso.toLowerCase(Locale.ROOT).contains("partial-results")) {
			messages.add(GUserMessage.warnMessage("Single sign-on", "The organization " + check.owner
					+ " uses single sign-on and the token is not authorized for it: only its public repositories are read. Authorize the token for the organization's single sign-on in the token's settings on GitHub"));
		} else {
			messages.add(GUserMessage.warnMessage("No private repository readable", "The token reads no private repository of "
					+ check.owner + " (it may have none): only the public ones are read. A fine-grained token needs "
					+ check.owner
					+ " as its resource owner, and an organization may have to approve it; a classic token needs the repo scope and an account with access"));
		}
	}

	/** What a classic token's scopes leave out; a fine-grained token tells none. */
	static void scopes(String scopesHeader, List<GUserMessage> messages) {
		if (scopesHeader == null) {
			return;
		}
		Set<String> scopes = new HashSet<String>();
		for (String scope : scopesHeader.split(",")) {
			if (!scope.isBlank()) {
				scopes.add(scope.trim().toLowerCase(Locale.ROOT));
			}
		}
		if (!scopes.contains("repo")) {
			messages.add(GUserMessage.warnMessage("Classic token without the repo scope",
					"The classic token has no repo scope: it reads public repositories only"));
		}
		if (!scopes.contains("read:project") && !scopes.contains("project")) {
			messages.add(GUserMessage.warnMessage("Classic token without the project scope",
					"The classic token has no read:project scope: the Projects are not read"));
		}
	}

	/** Another system already reading the owner on the server. */
	private void duplicate(GitHubAddressCheck check, String systemCode, List<GUserMessage> messages) {
		if (systemsDao == null) {
			return;
		}
		for (GGitHubSystem other : systemsDao.getConfigurations()) {
			if (other == null || (systemCode != null && systemCode.equals(other.getCode()))) {
				continue;
			}
			boolean sameServer = GitHubAddress.apiBaseUriOf(other.getBaseUri()).equalsIgnoreCase(check.apiBaseUri);
			boolean sameOwner = other.getOwners() != null
					&& other.getOwners().stream().anyMatch(o -> o != null && o.trim().equalsIgnoreCase(check.owner));
			if (sameServer && sameOwner) {
				check.duplicateOf = other.getCode();
				messages.add(GUserMessage.warnMessage("Owner already read",
						"The GitHub system " + (other.getDescription() != null ? other.getDescription() : other.getCode())
								+ " already reads " + check.owner
								+ " on this server: data sources on both would ingest the same contents twice"));
				return;
			}
		}
	}

	static String summary(GitHubAddressCheck check, Mode mode) {
		StringBuilder text = new StringBuilder();
		text.append("Organization".equalsIgnoreCase(check.ownerType) ? "Organization " : "User ").append(check.owner);
		if (check.ownerName != null && !check.ownerName.isBlank() && !check.ownerName.equals(check.owner)) {
			text.append(" (").append(check.ownerName).append(")");
		}
		text.append(" on ").append(check.webBaseUri);
		if (check.publicRepositories != null) {
			text.append(", ").append(check.publicRepositories).append(check.publicRepositories == 1 ? " public repository" : " public repositories");
		}
		if (check.repositoryVisibility != null) {
			text.append("; repository ").append(check.repository).append(" (").append(check.repositoryVisibility)
					.append(")");
		}
		if (check.accountLogin != null) {
			text.append("; read as ").append(check.accountLogin);
		} else if (Boolean.TRUE.equals(check.installation)) {
			text.append("; read as a GitHub App installation");
		} else if (mode == Mode.PUBLIC) {
			text.append("; read with public access, without Discussions and Actions job logs");
		} else if (mode == Mode.PREVIEW) {
			text.append("; checked without credentials, give them to check what they read");
		}
		return text.toString();
	}
}
