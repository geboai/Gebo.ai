/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.client.graphql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import ai.gebo.github.client.invoker.ApiClient;

class GitHubGraphQlClientTest {
	private static final String ENDPOINT = "https://ghe.example.com/api/graphql";
	private MockRestServiceServer server;
	private GitHubGraphQlClient client;

	@BeforeEach
	void setUp() {
		RestTemplate restTemplate = new RestTemplate();
		server = MockRestServiceServer.bindTo(restTemplate).build();
		ApiClient apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(GitHubGraphQlClient.graphQlUrl("https://ghe.example.com/api/v3"));
		// the platform template prefixes the key with "Bearer"
		apiClient.setApiKey("a-token");
		client = new GitHubGraphQlClient(apiClient);
	}

	@Test
	void theGraphQlEndpointFollowsTheServer() {
		assertEquals("https://api.github.com/graphql", GitHubGraphQlClient.graphQlUrl("https://api.github.com"));
		assertEquals("https://api.github.com/graphql", GitHubGraphQlClient.graphQlUrl("https://api.github.com/"));
		assertEquals("https://ghe.example.com/api/graphql",
				GitHubGraphQlClient.graphQlUrl("https://ghe.example.com/api/v3"));
		assertEquals("https://ghe.example.com/api/graphql",
				GitHubGraphQlClient.graphQlUrl("https://ghe.example.com/api/v3/"));
	}

	@Test
	void everyDiscussionIsReadPageAfterPageWithTheCredentials() {
		server.expect(requestTo(ENDPOINT)).andExpect(method(HttpMethod.POST))
				.andExpect(header("Authorization", "Bearer a-token"))
				.andExpect(content().string(Matchers.containsString("\"owner\":\"acme\"")))
				.andExpect(content().string(Matchers.containsString("\"after\":null")))
				.andRespond(withSuccess("""
						{"data":{"repository":{"discussions":{
						 "pageInfo":{"hasNextPage":true,"endCursor":"C1"},
						 "nodes":[{"id":"D_1","number":7,"title":"How to build?","body":"Hello","url":"https://x/7",
						  "createdAt":"2026-01-02T10:00:00Z","updatedAt":"2026-01-03T10:00:00Z","closed":false,
						  "isAnswered":true,"author":{"login":"alice"},"category":{"id":"K1","name":"Q&A","slug":"q-a"},
						  "answer":{"id":"DC_9"}}]}}}}
						""", MediaType.APPLICATION_JSON));
		server.expect(requestTo(ENDPOINT)).andExpect(content().string(Matchers.containsString("\"after\":\"C1\"")))
				.andRespond(withSuccess("""
						{"data":{"repository":{"discussions":{
						 "pageInfo":{"hasNextPage":false,"endCursor":"C2"},
						 "nodes":[{"id":"D_2","number":8,"title":"Second","body":"","author":null}]}}}}
						""", MediaType.APPLICATION_JSON));

		List<GitHubDiscussion> discussions = client.listAllDiscussions("acme", "widgets");

		server.verify();
		assertEquals(2, discussions.size());
		GitHubDiscussion first = discussions.get(0);
		assertEquals(7, first.number());
		assertEquals("alice", first.author().login());
		assertEquals("Q&A", first.category().name());
		assertEquals("DC_9", first.answer().id());
		assertTrue(first.isAnswered());
		assertEquals(2026, first.updatedAt().getYear());
		assertNull(discussions.get(1).author());
	}

	@Test
	void theRepliesBeyondTheFirstPageAreReadToo() {
		server.expect(requestTo(ENDPOINT)).andRespond(withSuccess("""
				{"data":{"repository":{"discussion":{"comments":{
				 "pageInfo":{"hasNextPage":false,"endCursor":"X"},
				 "nodes":[{"id":"DC_1","databaseId":11,"body":"a comment","author":{"login":"bob"},
				  "replies":{"pageInfo":{"hasNextPage":true,"endCursor":"R1"},
				   "nodes":[{"id":"DC_2","databaseId":12,"body":"reply one"}]}}]}}}}}
				""", MediaType.APPLICATION_JSON));
		server.expect(requestTo(ENDPOINT))
				.andExpect(content().string(Matchers.containsString("\"id\":\"DC_1\"")))
				.andExpect(content().string(Matchers.containsString("\"after\":\"R1\"")))
				.andRespond(withSuccess("""
						{"data":{"node":{"replies":{"pageInfo":{"hasNextPage":false,"endCursor":"R2"},
						 "nodes":[{"id":"DC_3","databaseId":13,"body":"reply two"}]}}}}
						""", MediaType.APPLICATION_JSON));

		List<GitHubDiscussionComment> comments = client.listAllComments("acme", "widgets", 7);

		server.verify();
		assertEquals(1, comments.size());
		GitHubDiscussionComment comment = comments.get(0);
		assertEquals("bob", comment.author().login());
		assertEquals(2, comment.replies().nodes().size());
		assertEquals("reply two", comment.replies().nodes().get(1).body());
		assertFalse(comment.replies().hasNextPage());
	}

	@Test
	void anAnswerWithErrorsIsAnException() {
		server.expect(requestTo(ENDPOINT)).andRespond(withSuccess("""
				{"data":{"repository":null},"errors":[{"type":"NOT_FOUND",
				 "message":"Could not resolve to a Repository with the name 'acme/nothing'."}]}
				""", MediaType.APPLICATION_JSON));

		GitHubGraphQlException refused = assertThrows(GitHubGraphQlException.class,
				() -> client.getDiscussion("acme", "nothing", 1));

		assertEquals(1, refused.getErrors().size());
		assertTrue(refused.getMessage().contains("acme/nothing"));
	}

	@Test
	void aDiscussionIsOpenedInACategory() {
		server.expect(requestTo(ENDPOINT))
				.andExpect(content().string(Matchers.containsString("createDiscussion")))
				.andExpect(content().string(Matchers.containsString("\"categoryId\":\"K1\"")))
				.andRespond(withSuccess("""
						{"data":{"createDiscussion":{"discussion":{"id":"D_5","number":12,"title":"New","body":"Text"}}}}
						""", MediaType.APPLICATION_JSON));

		GitHubDiscussion created = client.createDiscussion("R_1", "K1", "New", "Text");

		server.verify();
		assertEquals(12, created.number());
	}

	@Test
	void aDiscussionsSearchNamesTheRepositoryOfEachDiscussion() {
		server.expect(requestTo(ENDPOINT)).andExpect(method(HttpMethod.POST))
				.andExpect(content().string(Matchers.containsString("type: DISCUSSION")))
				.andExpect(content().string(Matchers.containsString("\"query\":\"login is:open org:acme\"")))
				.andExpect(content().string(Matchers.containsString("\"after\":\"C1\"")))
				.andRespond(withSuccess("""
						{"data":{"search":{
						 "pageInfo":{"hasNextPage":false,"endCursor":"C2"},
						 "nodes":[{"id":"D_1","number":7,"title":"Login?","url":"https://x/7",
						  "repository":{"name":"widgets","owner":{"login":"acme"}}},{}]}}}
						""", MediaType.APPLICATION_JSON));

		GitHubGraphQlPage<GitHubDiscussion> page = client.searchDiscussions("login is:open org:acme", 50, "C1");

		server.verify();
		assertEquals(false, page.hasNextPage());
		assertEquals("widgets", page.nodes().get(0).repository().name());
		assertEquals("acme", page.nodes().get(0).repository().owner().login());
	}
}
