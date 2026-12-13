/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.handler.GitHubAccessToken;
import ai.gebo.github.handler.model.GitHubNativePositionObject;

/**
 * The tree over an installation token: no authenticated user is read (the
 * mock refuses GET /user), the owners and their repositories are those the
 * installation reaches.
 */
class GitHubInstallationTreeTest {
	private static final String BASE = "https://api.github.com";

	@Test
	void ownersAndRepositoriesAreThoseTheInstallationReaches() {
		RestTemplate restTemplate = new RestTemplate();
		MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).ignoreExpectOrder(true).build();
		server.expect(ExpectedCount.once(), requestTo(BASE + "/installation/repositories?per_page=100&page=1"))
				.andExpect(header("Authorization", "Bearer an-installation-token"))
				.andRespond(withSuccess("""
						{"total_count":3,"repositories":[
						 {"name":"app","owner":{"login":"Acme"},"html_url":"https://github.com/Acme/app","default_branch":"main"},
						 {"name":"lib","owner":{"login":"Acme"},"html_url":"https://github.com/Acme/lib","default_branch":"main"},
						 {"name":"tool","owner":{"login":"beta"},"html_url":"https://github.com/beta/tool","default_branch":"main"}]}
						""", MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(), requestTo(BASE + "/users/Acme")).andRespond(withSuccess(
				"{\"login\":\"Acme\",\"name\":\"Acme Inc\",\"type\":\"Organization\",\"html_url\":\"https://github.com/Acme\"}",
				MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(), requestTo(BASE + "/users/beta")).andRespond(withSuccess(
				"{\"login\":\"beta\",\"type\":\"User\",\"html_url\":\"https://github.com/beta\"}",
				MediaType.APPLICATION_JSON));
		ApiClient apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(BASE);
		GitHubAccessToken access = GitHubAccessToken.installation("an-installation-token");
		apiClient.setApiKey(access.token());
		GitHubConnection connection = new GitHubConnection(apiClient, new GitHubGraphQlClient(apiClient), null, BASE,
				access.token(), access.installation());
		GitHubRemoteTree tree = new GitHubRemoteTree(connection, List.of());

		List<GitHubNativePositionObject> owners = tree.owners();
		assertEquals(List.of("owner-Acme", "owner-beta"), owners.stream().map(GitHubNativePositionObject::getCode).toList());
		assertEquals(List.of("app", "lib"), tree.repositories("acme").stream().map(GitHubRepositoryInfo::name).toList());
		assertEquals(List.of("tool"), tree.repositories("beta").stream().map(GitHubRepositoryInfo::name).toList());
		server.verify();
	}

	@Test
	void theTokenNeverShowsInTheAccessDescription() {
		assertEquals("GitHubAccessToken[installation=true]",
				GitHubAccessToken.installation("secret-value").toString());
	}
}
