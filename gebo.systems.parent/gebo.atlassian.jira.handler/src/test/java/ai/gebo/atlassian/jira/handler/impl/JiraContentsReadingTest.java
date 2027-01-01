/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.jira.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.atlassian.jira.handler.GJiraSystem;
import ai.gebo.atlassian.jira.handler.impl.model.JiraNativePositionObject;
import ai.gebo.atlassian.jira.handler.impl.model.JiraPathNodeType;
import ai.gebo.atlassian.jira.handler.impl.model.JiraResourceReference;
import ai.gebo.atlassian.jira.search.api.JiraIssuesSearchFilter;
import ai.gebo.jira.cloud.client.api.IssuesApi;
import ai.gebo.jira.cloud.client.api.ProjectsApi;
import ai.gebo.jira.cloud.client.invoker.ApiClient;
import ai.gebo.jira.cloud.client.model.Visibility;
import ai.gebo.model.base.TypedInputStream;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;

/**
 * What the connector reads of Jira, whose API v3 gives the rich texts as a
 * structure and their readable form only when asked: answers shaped as the ones
 * of a Jira Cloud site.
 */
class JiraContentsReadingTest {
	private final Map<String, String> answers = new LinkedHashMap<String, String>();
	/** The times the next calls are refused (429) and the Retry-After given. */
	private final int[] refusals = new int[2];
	private final List<String> asked = Collections.synchronizedList(new ArrayList<String>());
	private final GJiraSystem system = new GJiraSystem();
	private HttpServer jira;
	private String site;
	private JiraApiClientFactory clients;
	private GJiraRemoteVirtualFilesystemConsumingServiceImpl contents;

	@BeforeEach
	void setUp() throws Exception {
		jira = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		site = "http://localhost:" + jira.getAddress().getPort();
		jira.createContext("/", exchange -> {
			String uri = URLDecoder.decode(exchange.getRequestURI().toString(), StandardCharsets.UTF_8);
			asked.add(uri);
			if (refusals[0]-- > 0) {
				exchange.getResponseHeaders().add("Retry-After", String.valueOf(refusals[1]));
				exchange.sendResponseHeaders(429, -1);
				exchange.close();
				return;
			}
			String body = answers.entrySet().stream().filter(x -> uri.startsWith(x.getKey())).map(Map.Entry::getValue)
					.findFirst().orElse(null);
			byte[] bytes = (body != null ? body : "{}").replace("SITE", site).getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(body != null ? 200 : 404, bytes.length);
			exchange.getResponseBody().write(bytes);
			exchange.close();
		});
		jira.start();
		clients = new JiraApiClientFactory() {
			@Override
			ApiClient getApiClient(String code) {
				ApiClient client = new ApiClient(clientRestTemplate());
				client.setBasePath(site);
				return client;
			}

			@Override
			ApiClient getApiClient(GJiraSystem s, SearchCallParameters parameters) {
				return getApiClient(s.getCode());
			}
		};
		system.setCode("jira");
		contents = new GJiraRemoteVirtualFilesystemConsumingServiceImpl(null, null, clients);
	}

	@AfterEach
	void tearDown() {
		jira.stop(0);
	}

	@Test
	void theProjectsOfAllThePagesAreShown() throws Exception {
		answers.put("/rest/api/3/project/search?startAt=0&", projects(0, 100, false));
		answers.put("/rest/api/3/project/search?startAt=100&", projects(100, 3, true));
		JiraBrowsingService browsing = new JiraBrowsingService();
		browsing.factory = clients;

		assertEquals(103, browsing.getRoots(JiraBrowsingContext.of("jira")).getResult().size());
		assertEquals(2, asked.size(), asked.toString());
	}

	@Test
	void theTextOfAnIssueIsItsRenderedDescription() throws Exception {
		answers.put("/rest/api/3/issue/DEMO-1?", ISSUE);
		JiraResourceReference reference = new JiraResourceReference();
		reference.jiraObjectType = JiraPathNodeType.TICKET.name();
		reference.issueContentId = "DEMO-1";

		assertEquals("<p>The <b>printer</b> è offline</p>",
				new String(contents.streamResource(system, null, reference, new HashMap<String, Object>()).readAllBytes(),
						StandardCharsets.UTF_8));
		assertTrue(asked.get(0).contains("renderedFields"), asked.toString());
	}

	@Test
	void theCommentsAndTheAttachmentsOfAnIssueAreItsDocuments() throws Exception {
		answers.put("/rest/api/3/issue/DEMO-1/comment?startAt=0&", """
				{"startAt":0,"maxResults":20,"total":1,"comments":[{"self":"SITE/rest/api/3/issue/77/comment/5","id":"5",
				 "body":{"type":"doc","version":1,"content":[]},"renderedBody":"<p>Restarted it</p>","jsdPublic":true,
				 "visibility":{"type":"role","identifier":"Administrators","value":"Administrators"},
				 "created":"2026-10-28T13:49:29.000+0000","updated":"2026-10-28T13:50:00.000+0000"}]}""");
		answers.put("/rest/api/3/issue/DEMO-1/comment?startAt=20&",
				"{\"startAt\":20,\"maxResults\":20,\"total\":1,\"comments\":[]}");
		answers.put("/rest/api/3/issue/DEMO-1", ISSUE);
		answers.put("/rest/api/3/project/DEMO", "{\"key\":\"DEMO\",\"name\":\"Demo\"}");
		answers.put("/rest/api/3/search/jql", "{\"issues\":[],\"isLast\":true}");
		JiraNativePositionObject project = new JiraNativePositionObject();
		project.setProject(new ProjectsApi(clients.getApiClient("jira")).getProject("DEMO", null, null));
		JiraNativePositionObject issue = new JiraNativePositionObject();
		issue.setIssueAsDocument(new IssuesApi(clients.getApiClient("jira")).getIssue("DEMO-1", null, null, null, null,
				null, null));

		Map<String, Object> environment = new HashMap<String, Object>(
				Map.of(GJiraRemoteVirtualFilesystemConsumingServiceImpl.JIRA_CLIENT, clients.getApiClient("jira")));
		List<JiraNativePositionObject> childs = ((List<?>) contents.retrieveDocumentChilds(List.of(project, issue),
				system, null, null, environment)).stream()
				.map(x -> (JiraNativePositionObject) ReflectionTestUtils.getField(x, "child")).toList();

		assertEquals(site + "/browse/DEMO-1", issue.getUrl());
		assertEquals(List.of("comment-5", "9"), childs.stream().map(JiraNativePositionObject::getCode).toList());
		assertEquals("<p>Restarted it</p>", childs.get(0).getResourceReferenceMetaInfos()
				.get(GJiraRemoteVirtualFilesystemConsumingServiceImpl.COMMENT_CONTENT));
		assertEquals(site + "/browse/DEMO-1", childs.get(0).getUrl());
		assertNotNull(childs.get(0).getResourceModificationTime());
		assertEquals(Visibility.TypeEnum.ROLE, childs.get(0).getComment().getVisibility().getType());
		assertEquals("Administrators", childs.get(0).getComment().getVisibility().getIdentifier());
		assertEquals(site + "/rest/api/3/attachment/content/9", childs.get(1).getUrl());
		assertNotNull(childs.get(1).getResourceModificationTime());
	}

	@Test
	void aSearchRefusedForAWhileIsMadeAgain() throws Exception {
		refusals[0] = 1;
		refusals[1] = 1;
		answers.put("/rest/api/3/search/jql", "{\"issues\":[" + ISSUE + "],\"isLast\":true}");
		SearchQuery query = new SearchQuery();
		query.setQueryText("printer offline");

		assertEquals(1, search().search(query, searched(), 5).size());
		assertEquals(2, asked.size(), asked.toString());
	}

	@Test
	void aSearchThatStaysRefusedFailsAtOnce() {
		refusals[0] = 9;
		refusals[1] = 3600;
		SearchQuery query = new SearchQuery();
		query.setQueryText("printer offline");

		assertThrows(HttpClientErrorException.TooManyRequests.class, () -> search().search(query, searched(), 5));
		assertEquals(1, asked.size(), asked.toString());
	}

	@Test
	void aRefusedWriteIsNotRepeated() {
		refusals[0] = 1;
		refusals[1] = 1;

		assertThrows(HttpClientErrorException.TooManyRequests.class,
				() -> JiraApiClientFactory.clientRestTemplate().postForObject(site + "/write", "x", String.class));
		assertEquals(List.of("/write"), asked);
	}

	@Test
	void theClientOfASearchAsksAgainToo() {
		refusals[0] = 1;
		refusals[1] = 1;
		answers.put("/read", "ok");

		assertEquals("ok", JiraApiClientFactory
				.searchRestTemplate(new SearchCallParameters(Duration.ofSeconds(5), Duration.ofSeconds(5), 0)).getForObject(site + "/read", String.class));
		assertEquals(2, asked.size(), asked.toString());
	}

	@Test
	void theWordsOfASearchAreLookedForInTheTextsOfTheIssues() throws Exception {
		answers.put("/rest/api/3/search/jql", "{\"issues\":[" + ISSUE + "],\"isLast\":true}");
		SearchQuery query = new SearchQuery();
		query.setQueryText("printer offline");

		List<SearchResult> found = search().search(query, searched(), 5);

		assertTrue(asked.get(0).contains("jql=text ~ \"printer offline\""), asked.toString());
		assertEquals(1, found.size());
		SearchResult issue = found.get(0);
		assertEquals("Printer", issue.getDescriptiveText());
		assertEquals("Printer", issue.getResultReference().getTitle());
		assertEquals(site + "/browse/DEMO-1", issue.getResultReference().getUri());
		assertEquals("DEMO", JiraNavigationUtil.getProjectCode(issue.getNavigationReference().root));
		// its text, its attachment, the issue it links
		assertEquals(List.of("Printer", "log.txt", "Buy a printer"),
				issue.getChilds().stream().map(SearchResult::getDescriptiveText).toList());
		assertEquals(site + "/browse/DEMO-2", issue.getChilds().get(2).getResultReference().getUri());
	}

	/** What a search reads of an issue: how it stands and what was answered, all the pages of it. */
	@Test
	void anIssueFoundIsReadWithItsStatusAndTheCommentsEveryoneMayRead() throws Exception {
		answers.put("/rest/api/3/issue/DEMO-1/comment?startAt=0&", """
				{"startAt":0,"maxResults":3,"total":4,"comments":[
				 {"id":"5","renderedBody":"<p>Restarted it</p>","jsdPublic":true,"author":{"displayName":"Ann <A&B>"},
				  "created":"2026-10-28T13:49:29.000+0000"},
				 {"id":"6","renderedBody":"<p>For the administrators</p>","jsdPublic":true,
				  "visibility":{"type":"role","identifier":"10002","value":"Administrators"}},
				 {"id":"7","renderedBody":"<p>Not for the customer</p>","jsdPublic":false}]}""");
		answers.put("/rest/api/3/issue/DEMO-1/comment?startAt=3&", """
				{"startAt":3,"maxResults":3,"total":4,"comments":[
				 {"id":"8","renderedBody":"<p>Fixed in version 2</p>","created":"2026-10-29T08:00:00.000+0000"}]}""");
		answers.put("/rest/api/3/issue/DEMO-1?", ISSUE.replace("\"fields\":{",
				"\"fields\":{\"status\":{\"name\":\"Closed\"},\"resolution\":{\"name\":\"Done\"},"));
		SearchResult found = new SearchResult();
		found.setNavigationReference(new VFilesystemReference());
		found.getNavigationReference().path = new PathInfo();
		found.getNavigationReference().path.absolutePath = JiraNavigationUtil.ISSUE_PREFIX + "DEMO-1";
		JiraSearchService search = new JiraSearchService(clients, contents, null, null, null) {
			@Override
			public SearchableSystemMetaData findSystemBySearchResult(SearchResult result) {
				return searched();
			}
		};

		TypedInputStream content = search.loadSearchResult(found);

		assertEquals("text/html", content.getContentType());
		assertEquals("<p>Status: Closed</p><p>Resolution: Done</p><p>The <b>printer</b> è offline</p><h2>Comments</h2>"
				+ "<h3>Ann &lt;A&amp;B&gt;, 2026-10-28 13:49 UTC</h3><p>Restarted it</p>"
				+ "<h3>2026-10-29 08:00 UTC</h3><p>Fixed in version 2</p>",
				new String(content.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
	}

	/** Each restriction narrows the search, what is looked for are alternatives. */
	@Test
	void theRestrictionsOfAFilterNarrowWhatIsLookedFor() throws Exception {
		answers.put("/rest/api/3/search/jql", "{\"issues\":[],\"isLast\":true}");
		JiraIssuesSearchFilter filter = new JiraIssuesSearchFilter();
		filter.getIssuesAttributesFilter().setProjectCodes(List.of("SUP"));
		filter.getIssuesAttributesFilter().setStatusCodes(List.of("Open", "Reopened"));
		filter.getIssuesAttributesFilter().setSummaryTerms(List.of("VPN", "tunnel"));
		filter.getIssuesAttributesFilter().setDescriptionTerms(List.of("VPN"));
		filter.getPeopleFilter().setAssigneesList(List.of("currentUser()"));

		search().nativeSearch(filter, searched(), 5);

		assertTrue(asked.get(0).contains("jql=(project in (\"SUP\") AND status in (\"Open\",\"Reopened\")"
				+ " AND assignee in (currentUser())) AND ((summary ~ \"VPN\" OR summary ~ \"tunnel\")"
				+ " OR description ~ \"VPN\") ORDER BY updated DESC"), asked.toString());
	}

	/** Jira refuses a query without a condition. */
	@Test
	void nothingToLookForAsksNothingToJira() throws Exception {
		SearchQuery query = new SearchQuery();
		query.setQueryText(" ");

		assertTrue(search().search(query, searched(), 5).isEmpty());
		assertTrue(search().nativeSearch(new JiraIssuesSearchFilter(), searched(), 5).isEmpty());
		assertTrue(asked.isEmpty(), asked.toString());
	}

	private JiraSearchService search() {
		return new JiraSearchService(clients, contents, null, null, null);
	}

	private SearchableSystemMetaData searched() {
		SearchableSystemMetaData searched = new SearchableSystemMetaData();
		searched.setSystemConfigurationReference(system);
		return searched;
	}

	private static String projects(int from, int count, boolean last) {
		return "{\"startAt\":" + from + ",\"maxResults\":100,\"isLast\":" + last + ",\"values\":[" + IntStream
				.range(from, from + count).mapToObj(x -> "{\"key\":\"P" + x + "\",\"name\":\"Project " + x + "\"}")
				.collect(Collectors.joining(",")) + "]}";
	}

	private static final String ISSUE = """
			{"id":"77","key":"DEMO-1","self":"SITE/rest/api/3/issue/77",
			 "renderedFields":{"summary":null,"description":"<p>The <b>printer</b> è offline</p>"},
			 "fields":{"summary":"Printer","updated":"2026-10-28T13:49:29.000+0000",
			  "project":{"key":"DEMO","name":"Demo"},
			  "description":{"type":"doc","version":1,"content":[{"type":"paragraph","content":[{"type":"text","text":"The printer"}]}]},
			  "attachment":[{"self":"SITE/rest/api/3/attachment/9","id":"9","filename":"log.txt","mimeType":"text/plain","size":3,
			   "created":"2026-10-28T13:49:29.000+0000","content":"SITE/rest/api/3/attachment/content/9"}],
			  "issuelinks":[{"id":"1","self":"SITE/rest/api/3/issueLink/1","outwardIssue":{"id":"78","key":"DEMO-2",
			   "self":"SITE/rest/api/3/issue/78","fields":{"summary":"Buy a printer"}}}]}}""";
}
