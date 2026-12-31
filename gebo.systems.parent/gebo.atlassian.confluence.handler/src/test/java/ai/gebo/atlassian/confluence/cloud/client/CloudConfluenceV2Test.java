/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.confluence.cloud.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceFullContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItem;
import ai.gebo.restintegration.abstraction.layer.GeboInvalidAccessException;
import ai.gebo.restintegration.abstraction.layer.GeboNotFoundException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;

/**
 * The Confluence Cloud client on the REST API v2, against a server answering as
 * Confluence Cloud does.
 */
class CloudConfluenceV2Test {
	private static final String VERSION = "\"version\":{\"number\":3,\"message\":\"\",\"minorEdit\":false,\"createdAt\":\"2022-06-30T09:55:26.000Z\"}";
	private static final String CURSOR = "eyJpZCI6IjEiLCJhIjoiYisvPSJ9==";

	private final Map<String, String> answers = new LinkedHashMap<>();
	private final List<String> asked = Collections.synchronizedList(new ArrayList<>());
	private final List<String> signedInAs = Collections.synchronizedList(new ArrayList<>());
	private int refusal = 404;
	private HttpServer confluence;
	private CloudConfluenceConnection connection;
	private String site;

	@BeforeEach
	void setUp() throws Exception {
		confluence = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		confluence.createContext("/", exchange -> {
			final String uri = exchange.getRequestURI().toString();
			asked.add(uri);
			signedInAs.add(exchange.getRequestHeaders().getFirst("Authorization"));
			final String answer = answers.get(uri);
			final byte[] body = (answer != null ? answer : "{}").getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type",
					uri.contains("download") ? "application/octet-stream" : "application/json");
			exchange.sendResponseHeaders(answer != null ? 200 : refusal, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		confluence.start();
		site = "http://localhost:" + confluence.getAddress().getPort();
		connection = new CloudConfluenceConnection(new RestTemplateWrapperService());
		connection.setBaseUrl(site);
		connection.setUsername("reader@example.test");
		connection.setPassword("test-token");
	}

	@AfterEach
	void tearDown() {
		confluence.stop(0);
	}

	private static String page(String id, String title, String parent, String parentType) {
		return "{\"id\":\"" + id + "\",\"status\":\"current\",\"title\":\"" + title + "\",\"spaceId\":\"9\",\"parentId\":"
				+ (parent != null ? "\"" + parent + "\"" : "null") + ",\"parentType\":"
				+ (parentType != null ? "\"" + parentType + "\"" : "null") + "," + VERSION
				+ ",\"_links\":{\"webui\":\"/spaces/DOC/pages/" + id + "\",\"edituiv2\":\"/x\"}}";
	}

	private static String attachment(String id, String title, String download) {
		return "{\"id\":\"" + id + "\",\"status\":\"current\",\"title\":\"" + title
				+ "\",\"mediaType\":\"image/png\",\"fileSize\":26822,\"webuiLink\":\"/pages/viewpageattachments.action?pageId=1\",\"downloadLink\":\""
				+ download + "\"," + VERSION + "}";
	}

	private static String listing(String next, String... results) {
		return "{\"results\":[" + String.join(",", results) + "],\"_links\":{\"base\":\"https://x/wiki\""
				+ (next != null ? ",\"next\":\"" + next + "\"" : "") + "}}";
	}

	@Test
	void theSpacesAreReadToTheLastPageAndSortedByName() throws Exception {
		answers.put("/wiki/api/v2/spaces?limit=250", listing("/wiki/api/v2/spaces?limit=250&cursor=eyJpZCI6IjEiLCJhIjoiYisvPSJ9%3D%3D",
				"{\"id\":\"9\",\"key\":\"DOC\",\"name\":\"Documents\",\"type\":\"global\",\"status\":\"current\",\"homepageId\":\"1\",\"_links\":{\"webui\":\"/spaces/DOC\"}}"));
		answers.put("/wiki/api/v2/spaces?cursor=" + CURSOR.replace("=", "%3D") + "&limit=250", listing(null,
				"{\"id\":\"8\",\"key\":\"ADM\",\"name\":\"Administration\",\"type\":\"a_type_of_tomorrow\",\"status\":\"current\",\"homepageId\":null,\"_links\":{\"webui\":\"/spaces/ADM\"}}"));

		final List<CloudConfluenceSpacesListItem> spaces = new CloudConfluenceSpaceApi(connection).getAllSpaces()
				.getResults();

		assertEquals(List.of("ADM", "DOC"), spaces.stream().map(CloudConfluenceSpacesListItem::getKey).toList(),
				asked.toString());
		assertEquals("1", spaces.get(1).getHomepage().getId());
		assertNull(spaces.get(0).getHomepage());
		assertEquals(site + "/wiki/spaces/DOC", spaces.get(1).get_links().getWebui());
		assertEquals("Basic " + Base64.getEncoder()
				.encodeToString("reader@example.test:test-token".getBytes(StandardCharsets.UTF_8)), signedInAs.get(0));
	}

	@Test
	void thePagesOfASpaceTellTheirParent() throws Exception {
		answers.put("/wiki/api/v2/spaces?keys=DOC",
				listing(null, "{\"id\":\"9\",\"key\":\"DOC\",\"name\":\"Documents\",\"type\":\"global\"}"));
		answers.put("/wiki/api/v2/spaces/9/pages?limit=250", listing(null, page("1", "Home", null, null),
				page("2", "Child", "1", "page"), page("3", "In a folder", "77", "a_parent_of_tomorrow").replace("\"current\"", "\"archived\"")));

		final List<CloudConfluenceContentItem> pages = new CloudConfluenceContentApi(connection).getContents("DOC")
				.getResults();

		assertEquals(List.of("2", "1", "3"), pages.stream().map(CloudConfluenceContentItem::getId).toList());
		assertEquals("1", pages.get(0).getParentId());
		assertEquals("2022-06-30T09:55:26Z", pages.get(0).getVersion().getWhen());
		assertEquals(3, pages.get(0).getVersion().getNumber());
		assertThrows(GeboNotFoundException.class, () -> {
			answers.put("/wiki/api/v2/spaces?keys=GONE", listing(null));
			new CloudConfluenceContentApi(connection).getContents("GONE");
		});
	}

	@Test
	void aPageIsReadWithItsChildPagesAndAttachments() throws Exception {
		answers.put("/wiki/api/v2/pages/1?body-format=view", page("1", "Home", null, null).replaceFirst("\\{",
				"{\"body\":{\"view\":{\"representation\":\"view\",\"value\":\"<p>Hello</p>\"}},"));
		answers.put("/wiki/api/v2/pages/1/direct-children?limit=250", listing(null,
				"{\"id\":\"2\",\"title\":\"Child\",\"type\":\"page\",\"status\":\"current\"}",
				"{\"id\":\"4\",\"title\":\"Board\",\"type\":\"whiteboard\",\"status\":\"current\"}"));
		answers.put("/wiki/api/v2/pages/1/attachments?limit=250",
				listing(null, attachment("att5", "plan.png", "/rest/api/content/1/child/attachment/att5/download")));

		final CloudConfluenceFullContent full = new CloudConfluenceContentApi(connection).getFullContent("1");

		assertEquals("<p>Hello</p>", full.getRootContent().getBody().getView().getValue());
		assertEquals(site + "/wiki/pages/viewpage.action?pageId=1", full.getRootContent().get_links().getWebui());
		assertEquals(List.of("2"),
				full.getChildPagesList().getResults().stream().map(CloudConfluenceContentItem::getId).toList());
		final CloudConfluenceAttachmentItem attachment = full.getAttachmentsList().getResults().get(0);
		assertEquals("att5", attachment.getId());
		assertEquals("image/png", attachment.getMetadata().getMediaType());
		assertEquals(26822L, attachment.getExtensions().getFileSize());
	}

	@Test
	void aBlogPostIsReadAsAPageIs() throws Exception {
		answers.put("/wiki/api/v2/blogposts/6?body-format=view",
				"{\"id\":\"6\",\"title\":\"News\",\"status\":\"current\",\"body\":{\"view\":{\"representation\":\"view\",\"value\":\"<p>News</p>\"}},"
						+ VERSION + "}");
		answers.put("/wiki/api/v2/blogposts/6/attachments?limit=250",
				listing(null, attachment("att7", "a.png", "/rest/api/content/6/child/attachment/att7/download")));

		final CloudConfluenceFullContent full = new CloudConfluenceContentApi(connection).getFullContent("6");

		final CloudConfluenceContent post = full.getRootContent();
		assertEquals("blogpost", post.getType());
		assertEquals("<p>News</p>", post.getBody().getView().getValue());
		assertTrue(full.getChildPagesList().getResults().isEmpty());
		assertEquals("att7", full.getAttachmentsList().getResults().get(0).getId());
	}

	@Test
	void anAttachmentIsDownloadedUnderWikiAtTheAddressAsGiven() throws Exception {
		answers.put("/wiki/api/v2/attachments/att5",
				attachment("att5", "plan 1.png", "/download/attachments/1/plan%201.png?version=1&api=v2"));
		answers.put("/wiki/download/attachments/1/plan%201.png?version=1&api=v2", "by link");
		answers.put("/wiki/download/attachments/1/plan%201.png", "by title");
		final CloudConfluenceAttachmentApi api = new CloudConfluenceAttachmentApi(connection);

		final String link = api.getAttachment("att5").get_links().getDownload();

		assertEquals("by link", new String(api.getAttachmentContentByDownloadUrl(link).readAllBytes()));
		assertEquals("by title", new String(api.getAttachmentContent("1", "plan 1.png").readAllBytes()));
	}

	@Test
	void refusalsAreToldApart() {
		assertThrows(GeboNotFoundException.class, () -> new CloudConfluenceContentApi(connection).getContent("404"));
		assertThrows(GeboNotFoundException.class, () -> new CloudConfluenceContentApi(connection).getContent("att5"));
		refusal = 401;
		assertThrows(GeboInvalidAccessException.class, () -> new CloudConfluenceSpaceApi(connection).checkAccess());
	}
}
