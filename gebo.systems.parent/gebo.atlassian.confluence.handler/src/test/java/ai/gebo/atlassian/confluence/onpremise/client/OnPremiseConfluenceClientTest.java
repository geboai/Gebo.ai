/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.confluence.onpremise.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.atlassian.confluence.cloud.client.CloudConfluenceConnection;
import ai.gebo.atlassian.confluence.cloud.client.CloudConfluenceContentApi;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluenceNativePositionObject;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;

/**
 * The Confluence Data Center client, against a server answering as Data Center does,
 * and the words of a search as both products receive them.
 */
class OnPremiseConfluenceClientTest {
	private static final String DOWNLOAD = "/download/attachments/7/R%26D%20plan.txt?version=1&modificationDate=1519985997040&api=v2";
	private static final String PAGE = "{\"id\":\"7\",\"type\":\"page\",\"title\":\"Page 1\",\"_links\":{\"self\":\"http://localhost/rest/api/content/7\",\"webui\":\"/display/FS/Page+1\"}}";
	private static final String ATTACHMENT = "{\"id\":\"att9\",\"type\":\"attachment\",\"title\":\"R&D plan.txt\",\"_links\":{\"self\":\"http://localhost/rest/api/content/att9\",\"webui\":\"/display/FS/Page+1?preview=%2F7%2F9%2FR%26D+plan.txt\",\"download\":\""
			+ DOWNLOAD + "\"}}";

	/** The answers by path */
	private final Map<String, String> answers = new LinkedHashMap<>();
	private final List<String> asked = Collections.synchronizedList(new ArrayList<>());
	private HttpServer confluence;
	private OnPremiseConfluenceConnection connection;
	private String site;

	@BeforeEach
	void setUp() throws Exception {
		confluence = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		confluence.createContext("/", exchange -> {
			asked.add(exchange.getRequestURI().toString());
			final String answer = answers.get(exchange.getRequestURI().getPath());
			final byte[] body = (answer != null ? answer : "{\"results\":[]}").getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		confluence.start();
		site = "http://localhost:" + confluence.getAddress().getPort() + "/confluence";
		connection = new OnPremiseConfluenceConnection(new RestTemplateWrapperService());
		connection.setBaseUrl(site);
		connection.setUsername("reader");
		connection.setPassword("test-token");
	}

	@AfterEach
	void tearDown() {
		confluence.stop(0);
	}

	@Test
	void pagesAndSpacesCarryTheAddressToOpenThem() throws Exception {
		answers.put("/confluence/rest/api/content/7", PAGE);
		answers.put("/confluence/rest/api/content", "{\"results\":[" + PAGE + "]}");
		answers.put("/confluence/rest/api/space",
				"{\"results\":[{\"id\":\"1\",\"key\":\"FS\",\"name\":\"First\",\"_links\":{\"webui\":\"/display/FS\"}}]}");
		OnPremiseConfluenceContentApi api = new OnPremiseConfluenceContentApi(connection);

		ConfluenceNativePositionObject read = new ConfluenceNativePositionObject();
		read.setOnPremiseConfluenceContent(api.getContent("7"));
		assertEquals(site + "/display/FS/Page+1", read.getUrl());

		ConfluenceNativePositionObject listed = new ConfluenceNativePositionObject();
		listed.setOnPremiseConfluenceListItemChildrens(api.getContents("FS", 0, 25).getResults().get(0));
		assertEquals(site + "/display/FS/Page+1", listed.getUrl());

		ConfluenceNativePositionObject space = new ConfluenceNativePositionObject();
		space.setOnPremiseConfluenceSpace(new OnPremiseConfluenceSpaceApi(connection).getSpace("FS").getResults().get(0));
		assertEquals(site + "/display/FS", space.getUrl());
	}

	@Test
	void aContentWithoutLinksHasNoAddress() throws Exception {
		answers.put("/confluence/rest/api/content/7", "{\"id\":\"7\",\"type\":\"page\",\"title\":\"Page 1\"}");
		ConfluenceNativePositionObject read = new ConfluenceNativePositionObject();
		read.setOnPremiseConfluenceContent(new OnPremiseConfluenceContentApi(connection).getContent("7"));
		assertEquals(null, read.getUrl());
	}

	@Test
	void anAttachmentIsOpenedAndDownloadedFromTheLinksOfConfluence() throws Exception {
		answers.put("/confluence/rest/api/content/att9", ATTACHMENT);
		answers.put("/confluence/rest/api/content/7/child/attachment", "{\"results\":[" + ATTACHMENT + "]}");
		answers.put("/confluence/download/attachments/7/R&D plan.txt", "the plan");
		OnPremiseConfluenceAttachmentApi api = new OnPremiseConfluenceAttachmentApi(connection);

		for (var attachment : List.of(api.getAttachment("att9"),
				new OnPremiseConfluenceContentApi(connection).getContentAttachments("7", 0, 25).getResults().get(0))) {
			ConfluenceNativePositionObject read = new ConfluenceNativePositionObject();
			read.setOnPremiseConfluenceAttachment(attachment);
			assertEquals(site + "/display/FS/Page+1?preview=%2F7%2F9%2FR%26D+plan.txt", read.getUrl());
			final Object download = read.getResourceReferenceMetaInfos()
					.get(ConfluenceNativePositionObject.CONFLUENCE_DOWNLOAD_RELATIVE_URL);
			assertEquals(DOWNLOAD, download);
			assertEquals("the plan", new String(
					api.getAttachmentContentByDownloadUrl(download.toString()).readAllBytes(), StandardCharsets.UTF_8));
			assertEquals("/confluence" + DOWNLOAD, asked.get(asked.size() - 1));
		}
	}

	@Test
	void theWordsOfASearchArriveWhole() throws Exception {
		CloudConfluenceConnection cloud = new CloudConfluenceConnection(new RestTemplateWrapperService());
		cloud.setBaseUrl(site);
		for (String word : List.of("R&D", "C++", "C#", "100%", "{id}", "a=b?", "perch\u00e9")) {
			final String cql = "text ~ \"" + word + "\"";
			new OnPremiseConfluenceContentApi(connection).searchByCql(cql, 5);
			assertEquals(cql, askedParameter("cql"));
			assertEquals("5", askedParameter("limit"));
			new CloudConfluenceContentApi(cloud).searchByCql(cql, 5);
			assertEquals(cql, askedParameter("cql"));
			assertEquals("5", askedParameter("limit"));
		}
	}

	/** A parameter of the last call, read as a web server reads it */
	private String askedParameter(String name) {
		final String uri = asked.get(asked.size() - 1);
		for (String parameter : uri.substring(uri.indexOf('?') + 1).split("&")) {
			if (parameter.startsWith(name + "=")) {
				return java.net.URLDecoder.decode(parameter.substring(name.length() + 1), StandardCharsets.UTF_8);
			}
		}
		return null;
	}
}
