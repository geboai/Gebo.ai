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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import ai.gebo.github.search.api.GitHubSearchScope;
import ai.gebo.github.search.api.TextMatchMode;

/**
 * Writes GitHub search queries (the syntax of the REST search endpoints and of
 * the GraphQL search) from the search filters:
 * <ul>
 * <li>every query has one scope qualifier: an owner of the system
 * ({@code org:} for an organization, {@code user:} for a user) or one of its
 * repositories ({@code repo:owner/name}); GitHub does not document how several
 * of them combine, so the owners and repositories become separate queries and
 * a search never goes beyond the owners of its system;</li>
 * <li>the text terms are all required (ALL) or alternatives joined by OR (ANY);
 * GitHub accepts at most five AND, OR, NOT operators in a query, so the
 * alternatives go by groups of six, each group a query of its own;</li>
 * <li>a term or a qualifier value with spaces is quoted.</li>
 * </ul>
 */
final class GitHubSearchQueries {
	/** GitHub: "more than five AND, OR, or NOT operators" fail validation. */
	static final int MAX_ALTERNATIVE_TERMS = 6;
	private static final String OWNER_PREFIX = GitHubNavigationUtil.OWNER_PREFIX;

	/** An owner of a system and whether it is an organization. */
	record Owner(String login, boolean organization) {
		String qualifier() {
			return (organization ? "org:" : "user:") + login;
		}
	}

	private GitHubSearchQueries() {
	}

	/** An owner login as the filters may write it: the catalog code (OWNER:x) or the login. */
	static String ownerLogin(String owner) {
		if (owner == null) {
			return null;
		}
		String login = owner.trim();
		if (login.startsWith(OWNER_PREFIX)) {
			login = login.substring(OWNER_PREFIX.length());
		}
		if (login.startsWith("@")) {
			login = login.substring(1);
		}
		return login.isBlank() ? null : login;
	}

	/**
	 * The owners of the system the filter asks for: those it names that belong to
	 * the system, every owner of the system when it names none of them.
	 */
	static List<Owner> owners(List<Owner> systemOwners, GitHubSearchScope filter) {
		Map<String, Owner> byLogin = byLogin(systemOwners);
		List<Owner> chosen = new ArrayList<Owner>();
		if (filter != null && filter.getOwners() != null) {
			for (String named : filter.getOwners()) {
				Owner owner = byLogin.get(lower(ownerLogin(named)));
				if (owner != null && !chosen.contains(owner)) {
					chosen.add(owner);
				}
			}
		}
		return chosen.isEmpty() ? new ArrayList<Owner>(byLogin.values()) : chosen;
	}

	/**
	 * The repositories of the system the filter names, as owner/name: a name
	 * without its owner stands for that name under every owner the filter asks
	 * for; a repository of an owner out of the system is left out.
	 */
	static List<String> repositories(List<Owner> systemOwners, GitHubSearchScope filter) {
		Set<String> repositories = new LinkedHashSet<String>();
		if (filter == null || filter.getRepositories() == null) {
			return new ArrayList<String>();
		}
		Map<String, Owner> byLogin = byLogin(systemOwners);
		for (String named : filter.getRepositories()) {
			if (named == null || named.isBlank()) {
				continue;
			}
			String repository = named.trim();
			int slash = repository.indexOf('/');
			if (slash > 0) {
				Owner owner = byLogin.get(lower(ownerLogin(repository.substring(0, slash))));
				String name = repository.substring(slash + 1).trim();
				if (owner != null && !name.isEmpty() && name.indexOf('/') < 0) {
					repositories.add(owner.login() + "/" + name);
				}
			} else {
				for (Owner owner : owners(systemOwners, filter)) {
					repositories.add(owner.login() + "/" + repository);
				}
			}
		}
		return new ArrayList<String>(repositories);
	}

	/**
	 * The scope qualifier of each query: the repositories the filter names in the
	 * system, else the owners it asks for, else every owner of the system.
	 */
	static List<String> scopes(List<Owner> systemOwners, GitHubSearchScope filter) {
		List<String> scopes = new ArrayList<String>();
		for (String repository : repositories(systemOwners, filter)) {
			scopes.add("repo:" + repository);
		}
		if (scopes.isEmpty()) {
			for (Owner owner : owners(systemOwners, filter)) {
				scopes.add(owner.qualifier());
			}
		}
		return scopes;
	}

	/** A term as a query part: quoted when it has spaces, null when it has no text. */
	static String term(String raw) {
		if (raw == null) {
			return null;
		}
		String term = raw.replace("\"", " ").replaceAll("\\s+", " ").trim();
		if (term.isEmpty()) {
			return null;
		}
		return term.indexOf(' ') >= 0 ? "\"" + term + "\"" : term;
	}

	/**
	 * The terms of the queries: one group with every term (ALL), or groups of at
	 * most {@value #MAX_ALTERNATIVE_TERMS} alternatives joined by OR (ANY, the
	 * default). An empty list when there is no term.
	 */
	static List<String> termGroups(List<String> terms, TextMatchMode mode) {
		Set<String> cleaned = new LinkedHashSet<String>();
		Set<String> seen = new LinkedHashSet<String>();
		if (terms != null) {
			for (String raw : terms) {
				String term = term(raw);
				if (term != null && seen.add(term.toLowerCase(Locale.ROOT))) {
					cleaned.add(term);
				}
			}
		}
		List<String> groups = new ArrayList<String>();
		if (cleaned.isEmpty()) {
			return groups;
		}
		List<String> all = new ArrayList<String>(cleaned);
		if (mode == TextMatchMode.ALL) {
			groups.add(String.join(" ", all));
			return groups;
		}
		for (int i = 0; i < all.size(); i += MAX_ALTERNATIVE_TERMS) {
			groups.add(String.join(" OR ", all.subList(i, Math.min(all.size(), i + MAX_ALTERNATIVE_TERMS))));
		}
		return groups;
	}

	/** A qualifier, its value quoted when it has spaces; null when the value is empty. */
	static String qualifier(String name, String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		String cleaned = value.replace("\"", " ").replaceAll("\\s+", " ").trim();
		if (cleaned.isEmpty()) {
			return null;
		}
		return name + ":" + (cleaned.indexOf(' ') >= 0 ? "\"" + cleaned + "\"" : cleaned);
	}

	/** A date qualifier (created:, updated:) from yyyy-MM-dd bounds, null without bounds. */
	static String dateRange(String name, String from, String to) {
		String start = from != null && !from.isBlank() ? from.trim() : null;
		String end = to != null && !to.isBlank() ? to.trim() : null;
		if (start != null && end != null) {
			return name + ":" + start + ".." + end;
		}
		if (start != null) {
			return name + ":>=" + start;
		}
		if (end != null) {
			return name + ":<=" + end;
		}
		return null;
	}

	/**
	 * Every query: each term group (or none) with each variant of the qualifiers
	 * (a variant is a list of qualifiers; null ones are skipped) and each scope.
	 */
	static List<String> queries(List<String> termGroups, List<List<String>> qualifierVariants, List<String> scopes) {
		List<String> groups = termGroups == null || termGroups.isEmpty() ? List.of("") : termGroups;
		List<List<String>> variants = qualifierVariants == null || qualifierVariants.isEmpty()
				? List.of(List.of())
				: qualifierVariants;
		Set<String> queries = new LinkedHashSet<String>();
		for (String scope : scopes) {
			for (String group : groups) {
				for (List<String> variant : variants) {
					List<String> parts = new ArrayList<String>();
					if (!group.isEmpty()) {
						parts.add(group);
					}
					for (String qualifier : variant) {
						if (qualifier != null && !qualifier.isBlank()) {
							parts.add(qualifier);
						}
					}
					parts.add(scope);
					queries.add(String.join(" ", parts));
				}
			}
		}
		return new ArrayList<String>(queries);
	}

	private static Map<String, Owner> byLogin(List<Owner> owners) {
		Map<String, Owner> byLogin = new LinkedHashMap<String, Owner>();
		if (owners != null) {
			for (Owner owner : owners) {
				if (owner != null && owner.login() != null) {
					byLogin.putIfAbsent(lower(owner.login()), owner);
				}
			}
		}
		return byLogin;
	}

	private static String lower(String value) {
		return value == null ? null : value.toLowerCase(Locale.ROOT);
	}
}
