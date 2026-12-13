/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.client.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.client.model.InlineResponse20052;
import ai.gebo.github.client.model.Issue;
import ai.gebo.github.client.model.WorkflowRun;

/**
 * The shapes the generator could not read before the spec patch resolved the
 * oneOf/anyOf compositions and widened the ids: they are read from GitHub's
 * real JSON, with the token in the Authorization header.
 */
class GeneratedModelsReadTest {
	private static final String BASE = "https://api.github.com";
	private MockRestServiceServer server;
	private ApiClient apiClient;

	@BeforeEach
	void setUp() {
		RestTemplate restTemplate = new RestTemplate();
		server = MockRestServiceServer.bindTo(restTemplate).build();
		apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(BASE);
		apiClient.setApiKey("a-token");
	}

	@Test
	void issueLabelsAsStringsOrObjects() {
		server.expect(requestTo(BASE + "/repos/acme/app/issues/7"))
				.andExpect(header("Authorization", "Bearer a-token"))
				.andRespond(withSuccess("""
						{"id": 9000000001, "number": 7, "title": "Crash", "state": "open",
						 "labels": ["bug", {"id": 3, "name": "ui", "color": "fff"}],
						 "user": {"login": "octo", "id": 1}}
						""", MediaType.APPLICATION_JSON));
		Issue issue = new IssuesApi(apiClient).issuesGet("acme", "app", 7);
		assertEquals(9000000001L, issue.getId());
		assertEquals(2, issue.getLabels().size());
		assertEquals("bug", issue.getLabels().get(0));
		assertEquals("ui", ((Map<?, ?>) issue.getLabels().get(1)).get("name"));
		server.verify();
	}

	@Test
	void authenticatedUserWithAndWithoutViewType() {
		server.expect(requestTo(BASE + "/user")).andRespond(withSuccess("""
				{"login": "octo", "id": 1, "type": "User", "user_view_type": "private", "plan": {"name": "pro"}}
				""", MediaType.APPLICATION_JSON));
		server.expect(requestTo(BASE + "/users/acme")).andRespond(withSuccess("""
				{"login": "acme", "id": 2, "type": "Organization"}
				""", MediaType.APPLICATION_JSON));
		InlineResponse20052 me = new UsersApi(apiClient).usersGetAuthenticated();
		InlineResponse20052 org = new UsersApi(apiClient).usersGetByUsername("acme");
		assertEquals("octo", me.getLogin());
		assertEquals("Organization", org.getType());
		server.verify();
	}

	@Test
	void runIdsBeyondThirtyTwoBits() {
		long runId = 19876543210L;
		server.expect(requestTo(BASE + "/repos/acme/app/actions/runs/" + runId)).andRespond(withSuccess("""
				{"id": 19876543210, "name": "CI", "status": "completed", "conclusion": "success",
				 "pull_requests": []}
				""", MediaType.APPLICATION_JSON));
		WorkflowRun run = new ActionsApi(apiClient).actionsGetWorkflowRun("acme", "app", runId, null);
		assertEquals(runId, run.getId());
		assertTrue(run.getPullRequests().isEmpty());
		server.verify();
	}

}
