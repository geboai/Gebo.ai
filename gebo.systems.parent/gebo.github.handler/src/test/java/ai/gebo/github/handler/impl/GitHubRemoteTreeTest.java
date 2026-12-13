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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;

/**
 * The tree over a mocked GitHub: the sources of a local copy (cloned from a
 * local repository), the issues without the pull requests, and the downloads'
 * redirects.
 */
class GitHubRemoteTreeTest {
	private static final String BASE = "https://api.github.com";
	@TempDir
	Path temp;

	private static GitHubConnection connection(RestTemplate restTemplate, RestClient downloads, String base) {
		ApiClient apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(base);
		apiClient.setApiKey("a-token");
		return new GitHubConnection(apiClient, new GitHubGraphQlClient(apiClient), downloads, base, "a-token");
	}

	private Path originWithFiles() throws Exception {
		Path origin = temp.resolve("origin");
		try (Git git = Git.init().setDirectory(origin.toFile()).setInitialBranch("main").call()) {
			Files.createDirectories(origin.resolve("src"));
			Files.writeString(origin.resolve("README.md"), "# app");
			Files.writeString(origin.resolve("src/Main.java"), "class Main {}");
			git.add().addFilepattern(".").call();
			git.commit().setMessage("first").setSign(false).setAuthor("t", "t@example.org")
					.setCommitter("t", "t@example.org").call();
		}
		return origin;
	}

	@Test
	void sourcesFromTheLocalCopyAndIssuesWithoutPullRequests() throws Exception {
		Path origin = originWithFiles();
		RestTemplate restTemplate = new RestTemplate();
		MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).ignoreExpectOrder(true).build();
		server.expect(ExpectedCount.manyTimes(), requestTo(BASE + "/user"))
				.andExpect(header("Authorization", "Bearer a-token"))
				.andRespond(withSuccess("{\"login\":\"acme\",\"type\":\"User\"}", MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(), requestTo(BASE + "/repos/acme/app")).andRespond(withSuccess(
				"{\"name\":\"app\",\"html_url\":\"https://github.com/acme/app\",\"clone_url\":\"" + origin.toUri()
						+ "\",\"default_branch\":\"main\",\"has_issues\":true,\"size\":1}",
				MediaType.APPLICATION_JSON));
		server.expect(ExpectedCount.once(),
				requestTo(BASE + "/repos/acme/app/issues?state=all&sort=created&direction=asc&per_page=100&page=1"))
				.andRespond(withSuccess("""
						[{"number":1,"title":"A bug","html_url":"https://github.com/acme/app/issues/1","labels":["bug"]},
						 {"number":2,"title":"A change","pull_request":{"url":"x"},"labels":[]}]
						""", MediaType.APPLICATION_JSON));
		GitHubLocalSources sources = new GitHubLocalSources(temp.resolve("copies").toFile());
		GitHubRemoteTree tree = new GitHubRemoteTree(connection(restTemplate, null, BASE), List.of(), sources);

		List<GitHubNativePositionObject> top = tree.children("acme", "app", GitHubPathNodeType.SECTION, "SOURCES");
		assertEquals(List.of("src", "README.md"), top.stream().map(GitHubNativePositionObject::getName).toList());
		assertEquals(GitHubPathNodeType.SOURCE_FOLDER, top.get(0).getType());
		assertEquals("https://github.com/acme/app/blob/main/README.md", top.get(1).getUrl());
		List<GitHubNativePositionObject> src = tree.children("acme", "app", GitHubPathNodeType.SOURCE_FOLDER, "src");
		assertEquals("src/Main.java", src.get(0).getId());
		assertNotNull(tree.localFile("acme", "app", "src/Main.java"));
		// a path cannot leave the copy nor read .git
		assertNull(tree.node("acme", "app", new GitHubPathComponent(GitHubPathNodeType.SOURCE_FILE, "../origin/README.md")));
		assertNull(tree.node("acme", "app", new GitHubPathComponent(GitHubPathNodeType.SOURCE_FILE, ".git/config")));
		assertNull(tree.localFile("acme", "app", "../../origin/README.md"));
		assertNotNull(sources.synced("acme", "app"));

		List<GitHubNativePositionObject> issues = tree.children("acme", "app", GitHubPathNodeType.SECTION, "ISSUES");
		assertEquals(1, issues.size());
		assertEquals("issue-1.md", issues.get(0).getDocumentCode());
		assertEquals("#1 A bug.md", issues.get(0).getDocumentName());
		server.verify();
	}

	@Test
	void aDownloadRedirectedToAnotherHostDoesNotCarryTheToken() throws Exception {
		AtomicReference<String> storageAuthorization = new AtomicReference<>("unset");
		HttpServer http = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		int port = http.getAddress().getPort();
		http.createContext("/api/v3/repos/acme/app/actions/jobs/7/logs", exchange -> {
			exchange.getResponseHeaders().add("Location", "http://localhost:" + port + "/storage/log.txt?sig=1");
			assertEquals("Bearer a-token", exchange.getRequestHeaders().getFirst("Authorization"));
			exchange.sendResponseHeaders(302, -1);
			exchange.close();
		});
		http.createContext("/storage/log.txt", exchange -> {
			String authorization = exchange.getRequestHeaders().getFirst("Authorization");
			storageAuthorization.set(authorization);
			byte[] body = "step 1 ok".getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		http.createContext("/api/v3/repos/acme/app/actions/jobs/8/logs", exchange -> {
			exchange.sendResponseHeaders(410, -1);
			exchange.close();
		});
		http.start();
		try {
			RestClient downloads = RestClient.builder().requestFactory(new JdkClientHttpRequestFactory(
					java.net.http.HttpClient.newBuilder().followRedirects(java.net.http.HttpClient.Redirect.NEVER)
							.build()))
					.build();
			String base = "http://127.0.0.1:" + port + "/api/v3";
			GitHubConnection connection = connection(new RestTemplate(), downloads, base);
			try (InputStream log = connection.jobLog("acme", "app", 7L)) {
				assertEquals("step 1 ok", new String(log.readAllBytes(), StandardCharsets.UTF_8));
			}
			assertNull(storageAuthorization.get());
			GitHubDownloadException gone = org.junit.jupiter.api.Assertions.assertThrows(GitHubDownloadException.class,
					() -> connection.jobLog("acme", "app", 8L));
			assertEquals(410, gone.getStatus());
			assertTrue(GitHubRemoteTree.isNotFound(gone));
			assertFalse(GitHubRemoteTree.isNotFound(new GitHubDownloadException(500, "x")));
		} finally {
			http.stop(0);
		}
	}
}
