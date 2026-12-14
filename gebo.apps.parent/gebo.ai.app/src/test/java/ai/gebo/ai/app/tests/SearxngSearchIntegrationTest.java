/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.Testcontainers;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerImageName;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.searxngsearch.handler.model.GSearxngSearchApiCredentials;
import ai.gebo.searxngsearch.handler.impl.SearxngSearchServiceImpl;
import ai.gebo.searxngsearch.handler.model.SearxngNativeSearchQuery;

/**
 * The SearXNG search service on a real SearXNG, in a container. Its only engine is a
 * JSON engine reading a fixture server of this test, so the test reaches no search
 * engine of the internet and its results are always the same (plain http, which a
 * SearXNG engine reaches only with enable_http). The query goes from
 * the service through SearXNG to the engine and the results come back the same way.
 * Each result links to a page of the fixture server, which the service then
 * downloads, as the chat does with the pages it cites.
 */
public class SearxngSearchIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String SEARXNG_IMAGE = "searxng/searxng:2026.12.11-810901eb5";

	/** The pages of the fixture server: path, title, content. */
	private static final List<String[]> PAGES = List.of(
			new String[] { "/pages/relay.html", "SMTP relay size limits",
					"The relay rejects mails over 10 MB until the limit is raised." },
			new String[] { "/pages/proxy.html", "Proxy settings for the relay",
					"Set the proxy host and port before starting the relay." },
			new String[] { "/pages/install.html", "Install guide",
					"Unpack the bundle and open the port 8080." });

	@Autowired
	SearxngSearchServiceImpl searxngSearchService;

	/** The queries the fixture engine received, as SearXNG forwarded them. */
	private final List<String> forwardedQueries = new CopyOnWriteArrayList<String>();

	@Test
	public void testSearxngSearches() throws Exception {
		HttpServer fixtures = HttpServer.create(new InetSocketAddress("0.0.0.0", 0), 0);
		int port = fixtures.getAddress().getPort();
		fixtures.createContext("/search", this::answerSearch);
		fixtures.createContext("/pages/", SearxngSearchIntegrationTest::answerPage);
		fixtures.start();
		// before the container starts: the engine reaches the fixtures on the host
		Testcontainers.exposeHostPorts(port);
		GenericContainer<?> searxng = new GenericContainer<>(DockerImageName.parse(SEARXNG_IMAGE))
				.withExposedPorts(8080)
				.withCopyToContainer(Transferable.of(settings(port), 0644), "/etc/searxng/settings.yml")
				.waitingFor(Wait.forHttp("/healthz").forPort(8080).withStartupTimeout(Duration.ofMinutes(3)));
		GSearxngSearchApiCredentials credentials = null;
		try {
			searxng.start();
			String baseUrl = "http://localhost:" + searxng.getMappedPort(8080);
			LOGGER.info("SearXNG reachable at " + baseUrl + ", fixtures on port " + port);
			credentials = new GSearxngSearchApiCredentials();
			credentials.setDescription("SearXNG integration test instance");
			credentials.setBaseUrl(baseUrl);
			credentials = persistentObjectManager.insert(credentials);
			assertTrue(searxngSearchService.isEnabled(), "A SearXNG instance is configured");
			SearchableSystemMetaData searchable = LiveSearchChecks.searchable(searxngSearchService,
					c -> c != null);

			SearchQuery text = new SearchQuery();
			text.setQueryText("relay limits");
			List<SearchResult> found = searxngSearchService.search(text, searchable, 10);
			assertTrue(forwardedQueries.contains("relay limits"),
					"SearXNG forwards the query to its engine: " + forwardedQueries);
			SearchResult relay = withUri(found, port, "/pages/relay.html");
			assertEquals("SMTP relay size limits", relay.getResultReference().getName());
			assertCitable(found, searxngSearchService.getId());
			assertTrue(LiveSearchChecks.load(searxngSearchService, relay).contains("rejects mails over 10 MB"),
					"The result streams the page it links");

			SearxngNativeSearchQuery proxy = new SearxngNativeSearchQuery();
			proxy.setSearchedTexts(List.of("proxy"));
			proxy.setCategories("general");
			proxy.setLanguage("en");
			found = searxngSearchService.nativeSearch(proxy, searchable, 10);
			assertEquals(List.of("http://localhost:" + port + "/pages/proxy.html"),
					found.stream().map(r -> r.getResultReference().getUri()).toList(),
					"The native search finds the proxy page only");
			assertCitable(found, searxngSearchService.getId());
			assertTrue(LiveSearchChecks.load(searxngSearchService, found.get(0)).contains("Set the proxy host"),
					"The native result streams the page it links");
		} finally {
			if (credentials != null) {
				persistentObjectManager.delete(credentials);
			}
			searxng.stop();
			fixtures.stop(0);
		}
	}

	/**
	 * SearXNG with the default settings but no engine of its own: only the JSON
	 * engine of the fixtures, the JSON format on and the bot limiter off.
	 */
	private static String settings(int port) {
		return String.join("\n", "use_default_settings:", "  engines:", "    keep_only: []", "server:",
				"  secret_key: \"gebo-integration-test-not-a-secret\"", "  limiter: false",
				"  public_instance: false", "search:", "  formats:", "    - html", "    - json", "engines:",
				"  - name: gebo fixtures", "    engine: json_engine", "    shortcut: gebofx",
				"    categories: general",
				"    search_url: http://host.testcontainers.internal:" + port + "/search?q={query}",
				"    results_query: results", "    url_query: url", "    title_query: title",
				"    content_query: content", "    enable_http: true", "    timeout: 5.0", "    disabled: false", "");
	}

	/**
	 * The fixture engine: the pages whose title or content holds a word of the
	 * query, linked on localhost, where the test downloads them.
	 */
	private void answerSearch(HttpExchange exchange) throws IOException {
		String rawQuery = exchange.getRequestURI().getRawQuery();
		Map<String, String> params = rawQuery == null ? Map.of()
				: Arrays.stream(rawQuery.split("&")).map(p -> p.split("=", 2))
						.collect(Collectors.toMap(p -> URLDecoder.decode(p[0], StandardCharsets.UTF_8),
								p -> p.length > 1 ? URLDecoder.decode(p[1], StandardCharsets.UTF_8) : "",
								(a, b) -> a));
		String query = params.getOrDefault("q", "");
		forwardedQueries.add(query);
		List<String> words = Arrays.stream(query.toLowerCase(Locale.ROOT).split("\\s+"))
				.filter(w -> !w.isBlank()).toList();
		int port = exchange.getLocalAddress().getPort();
		String results = PAGES.stream()
				.filter(p -> words.stream().anyMatch(w -> (p[1] + " " + p[2]).toLowerCase(Locale.ROOT).contains(w)))
				.map(p -> "{\"url\":\"http://localhost:" + port + p[0] + "\",\"title\":\"" + p[1]
						+ "\",\"content\":\"" + p[2] + "\"}")
				.collect(Collectors.joining(",", "{\"results\":[", "]}"));
		LOGGER.debug("SearXNG fixture engine: q=\"" + query + "\" -> " + results);
		send(exchange, 200, "application/json", results);
	}

	private static void answerPage(HttpExchange exchange) throws IOException {
		String path = exchange.getRequestURI().getPath();
		String[] page = PAGES.stream().filter(p -> p[0].equals(path)).findFirst().orElse(null);
		if (page == null) {
			send(exchange, 404, "text/plain", "not found");
			return;
		}
		send(exchange, 200, "text/html; charset=utf-8", "<html><head><title>" + page[1] + "</title></head><body><p>"
				+ page[2] + "</p></body></html>");
	}

	private static void send(HttpExchange exchange, int status, String contentType, String body) throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", contentType);
		exchange.sendResponseHeaders(status, bytes.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(bytes);
		}
	}

	private static SearchResult withUri(List<SearchResult> results, int port, String path) {
		String uri = "http://localhost:" + port + path;
		return results.stream().filter(r -> uri.equals(r.getResultReference().getUri())).findFirst()
				.orElseThrow(() -> new AssertionError("No result linking " + uri + ": "
						+ results.stream().map(r -> r.getResultReference().getUri()).toList()));
	}

	/** What the chat cites and reads: a web link, a name, the system and the component it came from. */
	private static void assertCitable(List<SearchResult> results, String serviceId) {
		assertFalse(results.isEmpty(), "no results");
		for (SearchResult r : results) {
			String uri = r.getResultReference().getUri();
			assertTrue(uri != null && uri.startsWith("http"), "result without link: " + uri);
			assertTrue(r.getResultReference().getName() != null && !r.getResultReference().getName().isBlank(),
					"result without name: " + uri);
			assertEquals(serviceId, r.getSystemConfigurationCode(), uri);
			assertNotNull(r.getOriginComponent(), "result without origin: " + uri);
		}
	}
}
