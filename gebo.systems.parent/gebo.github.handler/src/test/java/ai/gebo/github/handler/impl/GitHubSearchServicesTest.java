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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.RequestMatcher;
import org.springframework.web.client.RestTemplate;

import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.search.api.GitHubCodeSearchFilter;
import ai.gebo.github.search.api.GitHubDiscussionsSearchFilter;
import ai.gebo.github.search.api.GitHubIssueKind;
import ai.gebo.github.search.api.GitHubIssuesSearchFilter;
import ai.gebo.github.search.api.TextMatchMode;

/**
 * The GitHub searches on a system with public access: the issues search asks
 * GitHub within the owner of the system, tells pull requests from issues and
 * gives results that read back through the ingestion encoding; the code and
 * discussions searches, given to a signed-in caller only, do not call GitHub.
 */
class GitHubSearchServicesTest {
	private static final String BASE = "https://api.github.com";
	private MockRestServiceServer server;
	private GitHubApiClientFactory factory;
	private GGitHubSystem system;
	private SearchableSystemMetaData<GGitHubSystem, Object> searchable;

	@BeforeEach
	void setUp() throws Exception {
		RestTemplate restTemplate = new RestTemplate();
		server = MockRestServiceServer.bindTo(restTemplate).ignoreExpectOrder(true).build();
		ApiClient apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(BASE);
		GitHubConnection connection = new GitHubConnection(apiClient, new GitHubGraphQlClient(apiClient), null, BASE,
				null);
		system = new GGitHubSystem();
		system.setCode("gh");
		system.setPublicAccess(true);
		system.setOwners(List.of("Acme"));
		factory = mock(GitHubApiClientFactory.class);
		when(factory.getConnection(eq(system), any(SearchCallParameters.class))).thenReturn(connection);
		when(factory.getConnection(eq(system), (SearchCallParameters) eq(null))).thenReturn(connection);
		searchable = new SearchableSystemMetaData<GGitHubSystem, Object>();
		searchable.setSystemConfigurationReference(system);
	}

	private static RequestMatcher query(String expected) {
		return request -> {
			String raw = request.getURI().getRawQuery();
			String q = null;
			for (String part : raw.split("&")) {
				if (part.startsWith("q=")) {
					q = URLDecoder.decode(part.substring(2), StandardCharsets.UTF_8);
				}
			}
			assertThat(q).isEqualTo(expected);
		};
	}

	@Test
	void issuesAndPullRequestsAreSearchedWithinTheOwnerOfTheSystem() throws Exception {
		server.expect(ExpectedCount.once(), requestTo(BASE + "/users/Acme"))
				.andExpect(headerDoesNotExist("Authorization")).andRespond(withSuccess(
						"{\"login\":\"Acme\",\"type\":\"Organization\",\"html_url\":\"https://github.com/Acme\"}",
						MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(), requestTo(Matchers.startsWith(BASE + "/search/issues")))
				.andExpect(query("login OR \"null pointer\" is:open label:bug org:Acme"))
				.andExpect(headerDoesNotExist("Authorization")).andRespond(withSuccess("""
						{"total_count":2,"incomplete_results":false,"items":[
						 {"number":12,"title":"Login fails","state":"open","body":"NPE at login",
						  "html_url":"https://github.com/Acme/app/issues/12",
						  "repository_url":"https://api.github.com/repos/Acme/app",
						  "labels":[{"name":"bug"}]},
						 {"number":13,"title":"Fix login","state":"open","body":"Fixes #12",
						  "html_url":"https://github.com/Acme/app/pull/13",
						  "repository_url":"https://api.github.com/repos/Acme/app",
						  "pull_request":{"url":"https://api.github.com/repos/Acme/app/pulls/13"}}]}""",
						MediaType.APPLICATION_JSON));
		GitHubIssuesSearchFilter filter = new GitHubIssuesSearchFilter();
		filter.setTextTerms(List.of("login", "null pointer"));
		filter.setTextTermsMatchMode(TextMatchMode.ANY);
		filter.setOpen(true);
		filter.setLabels(List.of("bug"));
		// no one is "me" without a token: the qualifier is left out
		filter.setAssignedToMe(true);

		List<SearchResult> results = new GitHubIssuesSearchService(factory, null, null, null).nativeSearch(filter,
				searchable, 10);

		server.verify();
		assertThat(results).extracting(SearchResult::getId).containsExactly("issue-Acme/app#12",
				"pull-Acme/app#13");
		SearchResult issue = results.get(0);
		assertThat(issue.getSystemConfigurationCode()).isEqualTo("gh");
		assertThat(issue.getDescriptiveText()).contains("Acme/app #12 Login fails").contains("labels: bug")
				.contains("NPE at login");
		assertThat(issue.getNavigationReference().root.getCode()).isEqualTo("OWNER:Acme");
		assertThat(issue.getNavigationReference().path.absolutePath)
				.isEqualTo("REPOSITORY:app|SECTION:ISSUES|ISSUE:12");
		assertThat(issue.getResultReference().getUri()).isEqualTo("https://github.com/Acme/app/issues/12");
		assertThat(issue.getOriginComponent().getMessagingModuleId()).isEqualTo("github-module");
		assertThat(results.get(1).getNavigationReference().path.absolutePath)
				.isEqualTo("REPOSITORY:app|SECTION:PULL_REQUESTS|PULL_REQUEST:13");
	}

	@Test
	void anIssueNamedByNumberIsReadFromItsRepository() throws Exception {
		server.expect(ExpectedCount.once(), requestTo(BASE + "/users/Acme")).andRespond(withSuccess(
				"{\"login\":\"Acme\",\"type\":\"User\",\"html_url\":\"https://github.com/Acme\"}",
				MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(), requestTo(BASE + "/repos/Acme/app/issues/7")).andRespond(withSuccess(
				"{\"number\":7,\"title\":\"Old bug\",\"state\":\"closed\",\"html_url\":\"https://github.com/Acme/app/issues/7\"}",
				MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(), requestTo(Matchers.startsWith(BASE + "/search/issues")))
				.andExpect(query("is:issue repo:Acme/app")).andRespond(withSuccess(
						"{\"total_count\":0,\"incomplete_results\":false,\"items\":[]}", MediaType.APPLICATION_JSON));
		GitHubIssuesSearchFilter filter = new GitHubIssuesSearchFilter();
		filter.setRepositories(List.of("acme/app"));
		filter.setNumbers(List.of(7));
		filter.setKind(GitHubIssueKind.ISSUE);

		List<SearchResult> results = new GitHubIssuesSearchService(factory, null, null, null).nativeSearch(filter,
				searchable, 10);

		server.verify();
		assertThat(results).extracting(SearchResult::getId).containsExactly("issue-Acme/app#7");
	}

	@Test
	void codeAndDiscussionsAreNotSearchedWithPublicAccess() throws Exception {
		GitHubCodeSearchFilter code = new GitHubCodeSearchFilter();
		code.setTextTerms(List.of("login"));
		GitHubDiscussionsSearchFilter discussions = new GitHubDiscussionsSearchFilter();
		discussions.setTextTerms(List.of("login"));

		assertThat(new GitHubCodeSearchService(factory, null, null, null).nativeSearch(code, searchable, 10))
				.isEmpty();
		assertThat(new GitHubDiscussionsSearchService(factory, null, null, null).nativeSearch(discussions,
				searchable, 10)).isEmpty();
		server.verify();
	}
}
