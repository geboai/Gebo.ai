/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * A GitHub address as an administrator pastes it, understood without calling
 * GitHub: the kind of server, its REST API address, the owner (user or
 * organization) and, when the address goes deeper, the repository.
 * <p>
 * Accepted: a web address of github.com ({@code https://github.com/acme},
 * {@code https://github.com/orgs/acme}, {@code https://github.com/acme/app/tree/main/docs}),
 * of GitHub Enterprise Cloud with data residency ({@code https://acme.ghe.com/team})
 * or of a GitHub Enterprise Server ({@code https://git.acme.local/platform/app}),
 * and their REST API addresses ({@code https://api.github.com/repos/acme/app},
 * {@code https://git.acme.local/api/v3/orgs/platform}). The scheme may be left out
 * (https is meant).
 * </p>
 *
 * @param server     the kind of GitHub server
 * @param webBaseUri the web address of the server, as https://github.com
 * @param apiBaseUri the REST API address of the server, as https://api.github.com
 * @param owner      the user or organization login
 * @param repository the repository name, null when the address is the owner's
 */
public record GitHubAddress(GitHubServerKind server, String webBaseUri, String apiBaseUri, String owner,
		String repository) {

	/** The kinds of GitHub server, each with its own API address rule. */
	public enum GitHubServerKind {
		/** github.com: the API at https://api.github.com */
		GITHUB_COM,
		/** GitHub Enterprise Cloud with data residency (SUBDOMAIN.ghe.com): the API at https://api.SUBDOMAIN.ghe.com */
		GHE_COM,
		/** A GitHub Enterprise Server: the API at https://HOST/api/v3 */
		ENTERPRISE_SERVER
	}

	static final String GITHUB_COM_WEB = "https://github.com";
	private static final String GHE_COM = ".ghe.com";
	private static final String API_V3 = "/api/v3";
	private static final Pattern LOGIN = Pattern.compile("[A-Za-z0-9](?:[A-Za-z0-9_.-]*[A-Za-z0-9_])?");
	private static final Pattern REPOSITORY = Pattern.compile("[A-Za-z0-9_.-]+");
	/** First path segments of GitHub web pages that are not owners. */
	private static final Set<String> NOT_OWNERS = Set.of("enterprises", "settings", "marketplace", "explore",
			"topics", "notifications", "login", "logout", "join", "apps", "sponsors", "features", "pricing", "search",
			"about", "collections", "trending", "codespaces", "dashboard", "new", "organizations", "users", "site",
			"security", "customer-stories", "readme", "api", "pulls", "issues", "stars", "watching");

	/** The web address of the owner, as the system shows it. */
	public String ownerWebUri() {
		return webBaseUri + "/" + owner;
	}

	/** The web address of the repository, null for an owner address. */
	public String repositoryWebUri() {
		return repository != null ? ownerWebUri() + "/" + repository : null;
	}

	/**
	 * Understands a pasted address.
	 *
	 * @throws IllegalArgumentException with what is wrong, worded for the
	 *                                  administrator
	 */
	public static GitHubAddress parse(String address) {
		if (address == null || address.isBlank()) {
			throw new IllegalArgumentException("Give the address of a GitHub user or organization, such as https://github.com/acme");
		}
		String text = address.trim();
		if (!text.contains("://")) {
			text = "https://" + text;
		}
		URI uri;
		try {
			uri = new URI(text);
		} catch (URISyntaxException e) {
			throw new IllegalArgumentException("Not a web address: " + address);
		}
		String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "";
		if (!scheme.equals("https") && !scheme.equals("http")) {
			throw new IllegalArgumentException("Not a web address (http or https): " + address);
		}
		String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : null;
		if (host == null || host.isBlank()) {
			throw new IllegalArgumentException("No server in the address " + address);
		}
		List<String> segments = segments(uri.getPath());
		GitHubServerKind server;
		String web;
		String api;
		boolean apiAddress = false;
		if (host.equals("github.com") || host.equals("www.github.com") || host.equals("api.github.com")) {
			server = GitHubServerKind.GITHUB_COM;
			web = GITHUB_COM_WEB;
			api = GitHubConnection.GITHUB_COM_API;
			apiAddress = host.equals("api.github.com");
		} else if (host.endsWith(GHE_COM)) {
			server = GitHubServerKind.GHE_COM;
			String site = host.startsWith("api.") ? host.substring("api.".length()) : host;
			web = "https://" + site;
			api = "https://api." + site;
			apiAddress = host.startsWith("api.");
		} else {
			server = GitHubServerKind.ENTERPRISE_SERVER;
			web = scheme + "://" + host + (uri.getPort() > 0 ? ":" + uri.getPort() : "");
			api = web + API_V3;
			if (segments.size() >= 2 && segments.get(0).equalsIgnoreCase("api")
					&& segments.get(1).equalsIgnoreCase("v3")) {
				segments = segments.subList(2, segments.size());
				apiAddress = true;
			}
		}
		String owner;
		String repository = null;
		if (apiAddress) {
			// /users/{owner}, /orgs/{owner}[/...], /repos/{owner}/{repository}[/...]
			if (segments.size() >= 2 && (segments.get(0).equals("users") || segments.get(0).equals("orgs"))) {
				owner = segments.get(1);
			} else if (segments.size() >= 3 && segments.get(0).equals("repos")) {
				owner = segments.get(1);
				repository = segments.get(2);
			} else {
				throw new IllegalArgumentException("The address " + address
						+ " is the GitHub API but names no user, organization or repository: give the address of its page, such as "
						+ web + "/acme");
			}
		} else if (segments.isEmpty()) {
			throw new IllegalArgumentException(
					"The address " + address + " names no user or organization: add it, such as " + web + "/acme");
		} else if (segments.get(0).equals("orgs")) {
			if (segments.size() < 2) {
				throw new IllegalArgumentException("The address " + address + " names no organization");
			}
			owner = segments.get(1);
		} else {
			if (NOT_OWNERS.contains(segments.get(0).toLowerCase(Locale.ROOT))) {
				throw new IllegalArgumentException("The address " + address
						+ " is a GitHub page, not a user, organization or repository: give one such as " + web
						+ "/acme or " + web + "/acme/app");
			}
			owner = segments.get(0);
			if (segments.size() >= 2) {
				repository = segments.get(1);
			}
		}
		if (repository != null && repository.toLowerCase(Locale.ROOT).endsWith(".git")) {
			repository = repository.substring(0, repository.length() - ".git".length());
		}
		if (!LOGIN.matcher(owner).matches()) {
			throw new IllegalArgumentException("\"" + owner + "\" is not a GitHub user or organization name");
		}
		if (repository != null && (repository.isEmpty() || !REPOSITORY.matcher(repository).matches())) {
			throw new IllegalArgumentException("\"" + repository + "\" is not a GitHub repository name");
		}
		return new GitHubAddress(server, web, api, owner, repository);
	}

	/**
	 * The REST API address of a server given by its web or API address: github.com
	 * when empty, https://api.SUBDOMAIN.ghe.com for data residency, HOST/api/v3 for
	 * an Enterprise Server.
	 */
	public static String apiBaseUriOf(String baseUri) {
		if (baseUri == null || baseUri.isBlank()) {
			return GitHubConnection.GITHUB_COM_API;
		}
		String normalized = baseUri.trim();
		while (normalized.endsWith("/")) {
			normalized = normalized.substring(0, normalized.length() - 1);
		}
		String lower = normalized.toLowerCase(Locale.ROOT);
		String host = hostOf(lower);
		if (host == null) {
			return normalized;
		}
		if (host.equals("github.com") || host.equals("www.github.com") || host.equals("api.github.com")) {
			return GitHubConnection.GITHUB_COM_API;
		}
		if (host.endsWith(GHE_COM)) {
			String site = host.startsWith("api.") ? host.substring("api.".length()) : host;
			return "https://api." + site;
		}
		if (!lower.contains("/api/")) {
			normalized = normalized + API_V3;
		}
		return normalized;
	}

	/** The web address of a server given by its REST API address. */
	public static String webBaseUriOf(String apiBaseUri) {
		String api = apiBaseUriOf(apiBaseUri);
		if (api.equalsIgnoreCase(GitHubConnection.GITHUB_COM_API)) {
			return GITHUB_COM_WEB;
		}
		String host = hostOf(api.toLowerCase(Locale.ROOT));
		if (host != null && host.endsWith(GHE_COM) && host.startsWith("api.")) {
			return "https://" + host.substring("api.".length());
		}
		if (api.endsWith(API_V3)) {
			return api.substring(0, api.length() - API_V3.length());
		}
		return api;
	}

	private static String hostOf(String address) {
		try {
			return new URI(address.contains("://") ? address : "https://" + address).getHost();
		} catch (URISyntaxException e) {
			return null;
		}
	}

	private static List<String> segments(String path) {
		List<String> segments = new ArrayList<String>();
		if (path != null) {
			for (String segment : path.split("/")) {
				if (!segment.isBlank()) {
					segments.add(segment);
				}
			}
		}
		return segments;
	}
}
