/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.handler.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.github.search.api.GitHubCodeSearchFilter;
import ai.gebo.github.search.api.GitHubDiscussionsSearchFilter;
import ai.gebo.github.search.api.GitHubIssueKind;
import ai.gebo.github.search.api.GitHubIssuesSearchFilter;
import ai.gebo.github.search.api.TextMatchMode;

/**
 * The GitHub search queries: one scope qualifier per query, never beyond the
 * owners of the system, the OR groups within GitHub's five operators, the
 * quoting and the qualifiers of the issues and discussions filters.
 */
class GitHubSearchQueriesTest {
	private static final List<GitHubSearchQueries.Owner> OWNERS = List.of(
			new GitHubSearchQueries.Owner("acme", true), new GitHubSearchQueries.Owner("jdoe", false));

	@Test
	void everyOwnerOfTheSystemIsAScopeWhenTheFilterNamesNone() {
		assertThat(GitHubSearchQueries.scopes(OWNERS, new GitHubCodeSearchFilter())).containsExactly("org:acme",
				"user:jdoe");
	}

	@Test
	void theOwnersNamedByCatalogCodeOrLoginAreTheScope() {
		GitHubCodeSearchFilter filter = new GitHubCodeSearchFilter();
		filter.setOwners(List.of("OWNER:JDoe"));
		assertThat(GitHubSearchQueries.scopes(OWNERS, filter)).containsExactly("user:jdoe");
		filter.setOwners(List.of("@acme"));
		assertThat(GitHubSearchQueries.scopes(OWNERS, filter)).containsExactly("org:acme");
	}

	@Test
	void anOwnerOutOfTheSystemIsNeverSearched() {
		GitHubCodeSearchFilter filter = new GitHubCodeSearchFilter();
		filter.setOwners(List.of("someone-else"));
		assertThat(GitHubSearchQueries.scopes(OWNERS, filter)).containsExactly("org:acme", "user:jdoe");
		filter.setRepositories(List.of("someone-else/repo"));
		assertThat(GitHubSearchQueries.repositories(OWNERS, filter)).isEmpty();
	}

	@Test
	void theRepositoriesNamedAreTheScopeAndANameAloneGoesUnderEveryOwnerAsked() {
		GitHubIssuesSearchFilter filter = new GitHubIssuesSearchFilter();
		filter.setRepositories(List.of("ACME/api", "web"));
		assertThat(GitHubSearchQueries.scopes(OWNERS, filter)).containsExactly("repo:acme/api", "repo:acme/web",
				"repo:jdoe/web");
		filter.setOwners(List.of("jdoe"));
		assertThat(GitHubSearchQueries.scopes(OWNERS, filter)).containsExactly("repo:acme/api", "repo:jdoe/web");
	}

	@Test
	void allTermsGoInOneGroupAndAnyTermsInOrGroupsOfSix() {
		List<String> terms = List.of("a", "b", "c", "d", "e", "f", "g");
		assertThat(GitHubSearchQueries.termGroups(terms, TextMatchMode.ALL)).containsExactly("a b c d e f g");
		assertThat(GitHubSearchQueries.termGroups(terms, TextMatchMode.ANY)).containsExactly("a OR b OR c OR d OR e OR f",
				"g");
		assertThat(GitHubSearchQueries.termGroups(terms, null)).hasSize(2);
	}

	@Test
	void termsWithSpacesAreQuotedQuotesDroppedBlanksAndDuplicatesSkipped() {
		assertThat(GitHubSearchQueries.termGroups(List.of("null pointer", "say \"hi\"", " ", "Null Pointer"),
				TextMatchMode.ALL)).containsExactly("\"null pointer\" \"say hi\"");
		assertThat(GitHubSearchQueries.termGroups(null, TextMatchMode.ANY)).isEmpty();
	}

	@Test
	void qualifiersAndDateRanges() {
		assertThat(GitHubSearchQueries.qualifier("category", "Show and tell")).isEqualTo("category:\"Show and tell\"");
		assertThat(GitHubSearchQueries.qualifier("language", " ")).isNull();
		assertThat(GitHubSearchQueries.dateRange("created", "2026-01-01", "2026-02-01"))
				.isEqualTo("created:2026-01-01..2026-02-01");
		assertThat(GitHubSearchQueries.dateRange("updated", "2026-01-01", null)).isEqualTo("updated:>=2026-01-01");
		assertThat(GitHubSearchQueries.dateRange("updated", null, "2026-01-01")).isEqualTo("updated:<=2026-01-01");
		assertThat(GitHubSearchQueries.dateRange("updated", null, " ")).isNull();
	}

	@Test
	void queriesCombineEveryGroupVariantAndScope() {
		List<String> queries = GitHubSearchQueries.queries(List.of("a OR b", "c"),
				List.of(List.of("is:open"), List.of("is:open", "label:bug")), List.of("org:acme", "user:jdoe"));
		assertThat(queries).hasSize(8).contains("a OR b is:open org:acme", "c is:open label:bug user:jdoe");
		assertThat(GitHubSearchQueries.queries(List.of(), List.of(), List.of("repo:acme/api")))
				.containsExactly("repo:acme/api");
	}

	@Test
	void theIssuesQualifiers() {
		GitHubIssuesSearchFilter filter = new GitHubIssuesSearchFilter();
		filter.setKind(GitHubIssueKind.PULL_REQUEST);
		filter.setOpen(false);
		filter.setAuthor("@octo");
		filter.setAssignedToMe(true);
		filter.setCreatedFrom("2026-01-01");
		assertThat(GitHubIssuesSearchService.qualifiers(filter, false)).containsExactly("is:pr", "is:closed",
				"author:octo", "assignee:@me", "created:>=2026-01-01");
		// no one is "me" without a token
		filter.setAssignee("mona");
		assertThat(GitHubIssuesSearchService.qualifiers(filter, true)).contains("assignee:mona")
				.doesNotContain("assignee:@me");
	}

	@Test
	void labelsAreOneAnyOfQualifierOrOneQueryEachWhenTheyHaveSpaces() {
		assertThat(GitHubIssuesSearchService.labelVariants(List.of("bug", "help wanted")))
				.containsExactly("label:bug", "label:\"help wanted\"");
		assertThat(GitHubIssuesSearchService.labelVariants(List.of("bug", "ui"))).containsExactly("label:bug,ui");
		assertThat(GitHubIssuesSearchService.labelVariants(null)).isEmpty();
	}

	@Test
	void theRepositoryOfAnIssueFromItsApiAddress() {
		assertThat(GitHubIssuesSearchService.repositoryOf("https://api.github.com/repos/acme/api"))
				.containsExactly("acme", "api");
		assertThat(GitHubIssuesSearchService.repositoryOf("https://ghe.example.com/api/v3/repos/acme/api"))
				.containsExactly("acme", "api");
		assertThat(GitHubIssuesSearchService.repositoryOf("https://api.github.com/users/acme")).isNull();
	}

	@Test
	void theDiscussionsQualifiers() {
		GitHubDiscussionsSearchFilter filter = new GitHubDiscussionsSearchFilter();
		filter.setOpen(true);
		filter.setAnswered(false);
		filter.setCategory("Q&A");
		filter.setUpdatedTo("2026-03-01");
		assertThat(GitHubDiscussionsSearchService.qualifiers(filter)).containsExactly("is:open", "is:unanswered",
				"category:Q&A", "updated:<=2026-03-01");
	}
}
