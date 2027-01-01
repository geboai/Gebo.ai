/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.confluence.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpMethod;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.atlassian.confluence.cloud.client.CloudConfluenceConnection;
import ai.gebo.atlassian.confluence.handler.ConfluenceVersion;
import ai.gebo.atlassian.confluence.handler.GConfluenceSystem;
import ai.gebo.atlassian.confluence.onpremise.client.OnPremiseConfluenceConnection;
import ai.gebo.atlassian.confluence.search.api.ConfluenceContentSearchFilter;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;

/** What a Confluence search finds and what is read of it, on a server answering as Confluence does. */
class ConfluenceSearchServiceTest {
	private static final String COMMENT = """
			{"title":"Re: Holidays","url":"/spaces/HR/pages/1?focusedCommentId=5","content":{"id":"5","type":"comment",
			 "title":"Re: Holidays","container":{"id":"1","type":"page","title":"Holidays"}}}""";
	private static final String PAGE = """
			{"title":"Holidays","url":"/spaces/HR/pages/1","content":{"id":"1","type":"page","title":"Holidays",
			 "container":{"id":2228227,"key":"HR","type":"global"}}}""";
	private static final String FOLDER = """
			{"title":"Old","url":"/x","content":{"id":"9","type":"folder","title":"Old"}}""";
	private static final String LAST_COMMENT = """
			{"totalSize":2,"results":[{"content":{"id":"6","type":"comment","body":{"view":{"value":"<p>Yes</p>"}}}}]}""";
	private static final String COMMENTS = "cql=type = comment AND container = 1 ORDER BY created ASC";

	private final Map<String, String> answers = new LinkedHashMap<>();
	/** The times an address is refused (429) and the Retry-After given, by its start. */
	private final Map<String, int[]> refusals = new LinkedHashMap<>();
	private final List<String> asked = Collections.synchronizedList(new ArrayList<>());
	private final GConfluenceSystem system = new GConfluenceSystem();
	private HttpServer confluence;
	private ConfluenceSearchService search;

	@BeforeEach
	void setUp() throws Exception {
		confluence = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		String site = "http://localhost:" + confluence.getAddress().getPort();
		confluence.createContext("/", exchange -> {
			String uri = URLDecoder.decode(exchange.getRequestURI().toString(), StandardCharsets.UTF_8);
			asked.add(uri);
			int[] refusal = refusals.entrySet().stream().filter(x -> uri.startsWith(x.getKey())).map(Map.Entry::getValue)
					.findFirst().orElse(new int[2]);
			if (refusal[0]-- > 0) {
				exchange.getResponseHeaders().add("Retry-After", String.valueOf(refusal[1]));
				exchange.sendResponseHeaders(429, -1);
				exchange.close();
				return;
			}
			String body = answers.entrySet().stream().filter(x -> uri.startsWith(x.getKey())).map(Map.Entry::getValue)
					.findFirst().orElse("{\"results\":[]}");
			byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, bytes.length);
			exchange.getResponseBody().write(bytes);
			exchange.close();
		});
		confluence.start();
		system.setCode("wiki");
		ConfluenceConnectionFactory connections = new ConfluenceConnectionFactory() {
			@Override
			CloudConfluenceConnection getCloudConnection(GConfluenceSystem s, SearchCallParameters parameters) {
				CloudConfluenceConnection connection = new CloudConfluenceConnection(client());
				connection.setBaseUrl(site);
				return connection;
			}

			@Override
			OnPremiseConfluenceConnection getOnPremiseConnection(GConfluenceSystem s, SearchCallParameters parameters) {
				OnPremiseConfluenceConnection connection = new OnPremiseConfluenceConnection(client());
				connection.setBaseUrl(site);
				return connection;
			}
		};
		search = new ConfluenceSearchService(connections,
				new GConfluenceRemoteVirtualFilesystemConsumingServiceImpl(null, connections), null, null, null) {
			@Override
			public SearchableSystemMetaData findSystemBySearchResult(SearchResult result) {
				return searched();
			}
		};
	}

	@AfterEach
	void tearDown() {
		confluence.stop(0);
	}

	@Test
	void aCommentFoundOnCloudIsItsPageReadWithAllTheComments() throws Exception {
		system.setConfluenceVersion(ConfluenceVersion.CLOUD);
		answers.put("/wiki/api/v2/pages/1?", """
				{"id":"1","status":"current","title":"Holidays","spaceId":"9","body":{"view":{"value":"<p>In August è</p>"}}}""");
		answers.put("/wiki/rest/api/search?next=true&cursor=a+b=&", LAST_COMMENT);
		theCommentIsItsPage("/wiki/rest/api/search?");
	}

	@Test
	void aCommentFoundOnPremiseIsItsPageReadWithAllTheComments() throws Exception {
		system.setConfluenceVersion(ConfluenceVersion.ONPREMISE7X);
		answers.put("/rest/api/content/1?", """
				{"id":"1","type":"page","title":"Holidays","body":{"view":{"value":"<p>In August è</p>"}}}""");
		answers.put("/rest/api/search?" + COMMENTS + "&start=1&", LAST_COMMENT);
		theCommentIsItsPage("/rest/api/search?");
	}

	@Test
	void whatIsFoundOnCloudHasItsAddress() throws Exception {
		system.setConfluenceVersion(ConfluenceVersion.CLOUD);
		answers.put("/wiki/api/v2/pages/1?", "{\"id\":\"1\",\"status\":\"current\",\"title\":\"Holidays\"}");
		answers.put("/wiki/api/v2/pages/1/attachments", """
				{"results":[{"id":"att3","title":"plan.txt","webuiLink":"/pages/viewpageattachments.action?pageId=1&preview=%2F1%2F3%2Fplan.txt"},
				 {"id":"att4","title":"map.txt","webuiLink":"/pages/viewpageattachments.action?pageId=1&preview=%2F1%2F4%2Fmap.txt"}]}""");
		answers.put("/wiki/api/v2/pages/1/direct-children", """
				{"results":[{"id":"2","type":"page","status":"current","title":"Trips"}]}""");

		assertEquals(
				List.of("/wiki/spaces/HR/pages/1", "/wiki/pages/viewpage.action?pageId=1",
						"/wiki/pages/viewpageattachments.action?pageId=1&preview=%2F1%2F3%2Fplan.txt",
						"/wiki/pages/viewpageattachments.action?pageId=1&preview=%2F1%2F4%2Fmap.txt",
						"/wiki/pages/viewpage.action?pageId=2", "/wiki/x/file.txt?preview=%2F7"),
				addressesFound("/wiki/rest/api/search?"));
	}

	@Test
	void whatIsFoundOnPremiseHasItsAddress() throws Exception {
		system.setConfluenceVersion(ConfluenceVersion.ONPREMISE7X);
		answers.put("/rest/api/content/1?", """
				{"id":"1","type":"page","title":"Holidays","_links":{"webui":"/display/HR/Holidays"}}""");
		answers.put("/rest/api/content/1/child/attachment?start=0&", """
				{"results":[{"id":"att3","title":"plan.txt","_links":{"webui":"/display/HR/Holidays?preview=%2F1%2F3%2Fplan.txt"}}]}""");
		answers.put("/rest/api/content/1/child/page?start=0&", """
				{"results":[{"id":"2","type":"page","title":"Trips","_links":{"webui":"/display/HR/Trips"}}]}""");

		assertEquals(
				List.of("/spaces/HR/pages/1", "/display/HR/Holidays", "/display/HR/Holidays?preview=%2F1%2F3%2Fplan.txt",
						"/display/HR/Trips", "/x/file.txt?preview=%2F7"),
				addressesFound("/rest/api/search?"));
	}

	/** The addresses of a page found, of what it holds and of an attachment found, each on the site. */
	private List<String> addressesFound(String path) throws Exception {
		answers.put(path, "{\"results\":[" + PAGE + """
				,{"title":"file.txt","url":"/x/file.txt?preview=%2F7","content":{"id":"att7","type":"attachment","title":"file.txt"}}]}""");
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setTextTerms(List.of("May"));
		String site = "http://localhost:" + confluence.getAddress().getPort();
		List<String> addresses = new ArrayList<>();
		for (SearchResult found : search.nativeSearch(filter, searched(), 5)) {
			addresses.add(found.getResultReference().getUri());
			found.getChilds().forEach(x -> addresses.add(x.getResultReference().getUri()));
		}
		assertTrue(addresses.stream().allMatch(x -> x != null && x.startsWith(site)), addresses.toString());
		return addresses.stream().map(x -> x.substring(site.length())).toList();
	}

	private void theCommentIsItsPage(String path) throws Exception {
		answers.put(path + "cql=(type = comment", "{\"results\":[" + String.join(",", COMMENT, PAGE, FOLDER, COMMENT) + "]}");
		answers.put(path + COMMENTS + "&start=0&", """
				{"totalSize":2,"results":[{"content":{"id":"5","type":"comment","body":{"view":{"value":"<p>Also in May?</p>"}},
				 "history":{"createdDate":"2026-10-28T13:49:29.000Z","createdBy":{"displayName":"Ann <A&B>"}}}}],
				 "_links":{"next":"/rest/api/search?next=true&cursor=a%2Bb%3D&limit=50&start=50"}}""");
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setCommentTerms(List.of("May"));

		List<SearchResult> found = search.nativeSearch(filter, searched(), 5);

		assertTrue(asked.get(0).endsWith("content.container"), asked.toString());
		assertEquals(1, found.size(), found.toString());
		assertEquals("Holidays", found.get(0).getDescriptiveText());
		assertEquals("1", found.get(0).getResultReference().getId());
		SearchResult page = found.get(0).getChilds().get(0);
		assertEquals("<p>In August è</p><h2>Comments</h2>"
				+ "<h3>Ann &lt;A&amp;B&gt;, 2026-10-28T13:49:29.000Z</h3><p>Also in May?</p><h3></h3><p>Yes</p>",
				new String(search.loadSearchResult(page).getInputStream().readAllBytes(), StandardCharsets.UTF_8));
	}

	@Test
	void aPageRefusedForAWhileIsAskedAgain() throws Exception {
		refusals.put("/wiki/api/v2/pages/1/attachments", new int[] { 1, 1 });

		assertEquals(List.of("Holidays", "Trips"), titles(twoPages("/wiki/rest/api/search?", ConfluenceVersion.CLOUD)));
		assertEquals(2, asked.stream().filter(x -> x.startsWith("/wiki/api/v2/pages/1/attachments")).count());
	}

	@Test
	void aPageThatStaysRefusedLeavesTheOthersFoundOnCloud() throws Exception {
		refusals.put("/wiki/api/v2/pages/1?", new int[] { 9, 3600 });

		assertEquals(List.of("Trips"), titles(twoPages("/wiki/rest/api/search?", ConfluenceVersion.CLOUD)));
		assertEquals(1, asked.stream().filter(x -> x.startsWith("/wiki/api/v2/pages/1?")).count());
	}

	@Test
	void aPageThatStaysRefusedLeavesTheOthersFoundOnPremise() throws Exception {
		refusals.put("/rest/api/content/1?", new int[] { 9, 3600 });

		assertEquals(List.of("Trips"), titles(twoPages("/rest/api/search?", ConfluenceVersion.ONPREMISE7X)));
	}

	@Test
	void aSearchWithoutAnyPageReadFails() {
		refusals.put("/wiki/api/v2/pages/", new int[] { 99, 3600 });

		assertThrows(SearchServiceException.class, () -> twoPages("/wiki/rest/api/search?", ConfluenceVersion.CLOUD));
	}

	@Test
	void aRefusedWriteIsNotRepeated() {
		refusals.put("/write", new int[] { 1, 1 });

		assertThrows(GeboRestIntegrationException.class, () -> client().exchange(
				"http://localhost:" + confluence.getAddress().getPort() + "/write", HttpMethod.POST, null, String.class));
		assertEquals(List.of("/write"), asked);
	}

	private List<SearchResult> twoPages(String path, ConfluenceVersion version) throws Exception {
		system.setConfluenceVersion(version);
		answers.put(path + "cql=", "{\"results\":[" + PAGE + ","
				+ PAGE.replace("Holidays", "Trips").replace("\"id\":\"1\"", "\"id\":\"2\"") + "]}");
		for (String id : List.of("1", "2")) {
			answers.put("/wiki/api/v2/pages/" + id + "?", "{\"id\":\"" + id + "\",\"status\":\"current\",\"title\":\"P\"}");
			answers.put("/rest/api/content/" + id + "?", "{\"id\":\"" + id + "\",\"type\":\"page\",\"title\":\"P\"}");
		}
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setTextTerms(List.of("May"));
		return search.nativeSearch(filter, searched(), 5);
	}

	private static List<String> titles(List<SearchResult> found) {
		return found.stream().map(SearchResult::getDescriptiveText).toList();
	}

	private static RestTemplateWrapperService client() {
		return new RestTemplateWrapperService().intercepted(new RefusedCallsRetry());
	}

	private SearchableSystemMetaData searched() {
		SearchableSystemMetaData searched = new SearchableSystemMetaData();
		searched.setSystemConfigurationReference(system);
		return searched;
	}
}
