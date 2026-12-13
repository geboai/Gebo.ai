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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.IGGitHubAccessTokenProvider;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import io.micrometer.observation.ObservationRegistry;

/**
 * Public access: no token is sent, the declared owners are the roots, and what
 * GitHub gives a signed-in caller only (Discussions, job logs) is left out of the
 * tree, and refused when asked for directly.
 */
class GitHubPublicAccessTest {
	private static final String BASE = "https://api.github.com";
	private MockRestServiceServer server;
	private GitHubRemoteTree tree;
	private GitHubConnection connection;

	@BeforeEach
	void setUp() {
		RestTemplate restTemplate = new RestTemplate();
		server = MockRestServiceServer.bindTo(restTemplate).ignoreExpectOrder(true).build();
		ApiClient apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(BASE);
		connection = new GitHubConnection(apiClient, new GitHubGraphQlClient(apiClient), null, BASE, null);
		tree = new GitHubRemoteTree(connection, List.of("Acme", " ", "acme"));
	}

	private void acmeIsAnOrganizationWithOneRepository() {
		server.expect(ExpectedCount.once(), requestTo(BASE + "/users/Acme"))
				.andExpect(headerDoesNotExist("Authorization")).andRespond(withSuccess(
						"{\"login\":\"Acme\",\"name\":\"Acme Inc\",\"type\":\"Organization\",\"html_url\":\"https://github.com/Acme\"}",
						MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.manyTimes(),
				requestTo(BASE + "/orgs/Acme/repos?type=all&sort=full_name&direction=asc&per_page=100&page=1"))
				.andExpect(headerDoesNotExist("Authorization")).andRespond(withSuccess("""
						[{"name":"app","html_url":"https://github.com/Acme/app","default_branch":"main",
						  "has_issues":true,"has_discussions":true}]""", MediaType.APPLICATION_JSON));
	}

	@Test
	void theDeclaredOwnersAreTheRootsAndNoTokenIsSent() {
		acmeIsAnOrganizationWithOneRepository();

		List<GitHubNativePositionObject> owners = tree.owners();

		assertThat(connection.isAnonymous()).isTrue();
		assertThat(connection.gitCredentials()).isNull();
		assertThat(owners).extracting(GitHubNativePositionObject::getCode).containsExactly("owner-Acme");
		assertThat(tree.repositories("Acme")).extracting(GitHubRepositoryInfo::name).containsExactly("app");
		server.verify();
	}

	@Test
	void discussionsAreLeftOutAndRefusedWhenAskedFor() {
		acmeIsAnOrganizationWithOneRepository();
		tree.repositories("Acme");

		assertThat(tree.sections("Acme", "app")).extracting(GitHubNativePositionObject::getId)
				.contains("SOURCES", "ISSUES").doesNotContain("DISCUSSIONS");
		assertThatThrownBy(() -> tree.discussion("Acme", "app", 1)).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("public access");
		assertThatThrownBy(() -> tree.children("Acme", "app", GitHubPathNodeType.SECTION, "DISCUSSIONS"))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void aRunHasItsSummaryButNoJobLogs() {
		server.expect(ExpectedCount.once(), requestTo(BASE + "/repos/Acme/app/actions/runs/5?exclude_pull_requests=true"))
				.andExpect(headerDoesNotExist("Authorization")).andRespond(withSuccess(
						"{\"id\":5,\"name\":\"CI\",\"status\":\"completed\",\"html_url\":\"https://github.com/Acme/app/actions/runs/5\"}",
						MediaType.APPLICATION_JSON));

		List<GitHubNativePositionObject> children = tree.children("Acme", "app", GitHubPathNodeType.WORKFLOW_RUN, "5");

		assertThat(children).extracting(GitHubNativePositionObject::getType)
				.containsExactly(GitHubPathNodeType.RUN_CONTENT);
		assertThatThrownBy(() -> connection.jobLog("Acme", "app", 7L)).isInstanceOf(GitHubDownloadException.class);
		server.verify();
	}

	@Test
	void projectsAskingForATokenAreNotReadable() {
		server.expect(ExpectedCount.once(), requestTo(BASE + "/users/Acme")).andRespond(withSuccess(
				"{\"login\":\"Acme\",\"type\":\"Organization\",\"html_url\":\"https://github.com/Acme\"}",
				MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(), requestTo(org.hamcrest.Matchers.startsWith(BASE + "/orgs/Acme/projectsV2")))
				.andRespond(withStatus(HttpStatus.UNAUTHORIZED));

		assertThat(tree.projectsAvailable("Acme")).isFalse();
	}

	@Test
	void aServerAskingToSignInIsExplainedAsPrivateMode() throws Exception {
		GitHubApiClientFactory factory = mock(GitHubApiClientFactory.class);
		GGitHubSystem system = new GGitHubSystem();
		system.setPublicAccess(true);
		system.setBaseUri("https://github.example.com/api/v3");
		system.setOwners(List.of("platform"));
		server.expect(ExpectedCount.once(), requestTo(BASE + "/users/platform"))
				.andRespond(withStatus(HttpStatus.UNAUTHORIZED));
		org.mockito.Mockito.when(factory.getConnection(system)).thenReturn(connection);

		List<String> errors = new GitHubSystemsTestService(factory).testGitHubSystem(system).getMessages().stream()
				.map(m -> m.getDetail()).toList();

		assertThat(errors).singleElement().asString().contains("private mode").contains("personal access token")
				.doesNotContain("refused the token");
		server.verify();
	}

	@Test
	void refusalsOfAPublicAccessSystemNeverBlameAToken() {
		assertThat(GitHubErrors.refused(401, null, null, true)).contains("private mode");
		assertThat(GitHubErrors.refused(403, null, null, true)).contains("signed-in caller");
		assertThat(GitHubErrors.refused(404, null, null, true)).contains("not public");
		assertThat(GitHubErrors.refused(403, "0", "1797190000", true)).contains("rate limit").contains("60 requests");
		assertThat(GitHubErrors.refused(401, null, null, false)).contains("refused the token");
		assertThat(GitHubErrors.of(new GitHubDownloadException(403, "Job logs cannot be read with public access"),
				null, true)).doesNotContain("private mode");
	}

	@Test
	@SuppressWarnings("unchecked")
	void aPublicAccessSystemNeverAsksForCredentials() throws Exception {
		IGGitHubAccessTokenProvider tokens = mock(IGGitHubAccessTokenProvider.class);
		ObjectProvider<ObservationRegistry> registry = mock(ObjectProvider.class);
		GitHubApiClientFactory factory = new GitHubApiClientFactory(tokens, null, registry);
		GGitHubSystem system = new GGitHubSystem();
		system.setPublicAccess(true);

		assertThat(factory.getConnection(system).isAnonymous()).isTrue();
		verifyNoInteractions(tokens);
	}
}
