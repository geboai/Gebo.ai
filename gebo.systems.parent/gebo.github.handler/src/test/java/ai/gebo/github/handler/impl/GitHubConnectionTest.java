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
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.client.model.ContentTree;

/** The contents of a path holding characters a URI encodes reach GitHub encoded once. */
class GitHubConnectionTest {
	private static final String BASE = "https://api.github.com";

	@Test
	void aContentsPathIsEncodedOnce() {
		RestTemplate restTemplate = new RestTemplate();
		MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
		server.expect(requestTo(BASE + "/repos/acme/app/contents/my%20docs/100%25%20done.md?ref=main"))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withSuccess("{\"type\":\"file\",\"sha\":\"abc\"}", MediaType.APPLICATION_JSON));
		ApiClient apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(BASE);
		apiClient.setApiKey("a-token");
		GitHubConnection connection = new GitHubConnection(apiClient, new GitHubGraphQlClient(apiClient), null, BASE,
				"a-token");

		ContentTree file = connection.contentObject("acme", "app", "my docs/100% done.md", "main");

		assertEquals("abc", file.getSha());
		server.verify();
	}

	@Test
	void theDownloadPathsAreEncodedByTheConnection() {
		assertEquals("/repos/acme/app/contents/my%20docs/a%2Bb.md",
				GitHubConnection.path("repos", "acme", "app", "contents") + GitHubConnection.filePath("my docs/a+b.md"));
		assertEquals("/repos/acme/app/contents/my docs/a+b.md",
				GitHubConnection.clientPath("repos", "acme", "app", "contents", "my docs/a+b.md"));
	}
}
