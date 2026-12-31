/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.atlassian.confluence.cloud.client;

import java.util.Objects;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriUtils;

import ai.gebo.architecture.utils.NodesSorterUtil;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentsList;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentsList;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceFullContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSearchPageResponseSearchResult;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSearchPageResponseSearchResult.CloudConfluenceSearchResult;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSearchPageResponseSearchResult.CloudConfluenceSearchResultContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItem;
import ai.gebo.confluence.cloud.client.api.AttachmentApi;
import ai.gebo.confluence.cloud.client.api.BlogPostApi;
import ai.gebo.confluence.cloud.client.api.ChildrenApi;
import ai.gebo.confluence.cloud.client.api.PageApi;
import ai.gebo.confluence.cloud.client.model.AttachmentBulk;
import ai.gebo.confluence.cloud.client.model.ChildrenResponse;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultAttachment;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultChildrenResponse;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultPage;
import ai.gebo.confluence.cloud.client.model.PageBulk;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentationSingle;
import ai.gebo.restintegration.abstraction.layer.GeboNotFoundException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;

/**
 * The pages, the blog posts and the attachments of a Confluence Cloud site, read with
 * the REST API v2. The search by CQL, which v2 does not have, stays on the REST API v1.
 */
public class CloudConfluenceContentApi {
	/** Confluence gives no more contents with their bodies for each call */
	private static final int COMMENTS_PER_PAGE = 50;

	// Connection object for the Confluence Cloud API
	protected final CloudConfluenceConnection api;

	private final CloudConfluenceV2Mapper mapper;

	/**
	 * Constructor for creating an instance of CloudConfluenceContentApi.
	 *
	 * @param api The CloudConfluenceConnection to use for API requests.
	 */
	public CloudConfluenceContentApi(CloudConfluenceConnection api) {
		this.api = api;
		this.mapper = new CloudConfluenceV2Mapper(api);
	}

	/**
	 * All the pages of a space, the archived ones too, each with the id of its parent,
	 * sorted by title.
	 *
	 * @param spaceKey The key of the space.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public CloudConfluenceContentsList getContents(String spaceKey) throws GeboRestIntegrationException {
		List<CloudConfluenceSpacesListItem> spaces = new CloudConfluenceSpaceApi(api).getSpace(spaceKey).getResults();
		if (spaces.isEmpty()) {
			throw new GeboNotFoundException("No Confluence space has key " + spaceKey);
		}
		Long spaceId = CloudConfluenceConnection.id(spaces.get(0).getId());
		List<PageBulk> pages = api.v2All(client -> cursor -> {
			MultiEntityResultPage page = new PageApi(client).getPagesInSpace(spaceId, null, null, null, null, null,
					cursor, CloudConfluenceConnection.LISTING_LIMIT);
			return new CloudConfluenceConnection.Listing<PageBulk>(page.getResults(), page.getLinks());
		});
		return sorted(pages.stream().map(mapper::listedPage).toList());
	}

	private static CloudConfluenceContentsList sorted(List<CloudConfluenceContentItem> items) {
		CloudConfluenceContentsList list = new CloudConfluenceContentsList();
		list.setResults(
				NodesSorterUtil.sort(x -> x.getTitle(), new ArrayList<CloudConfluenceContentItem>(items)));
		return list;
	}

	/**
	 * Retrieves a page or a blog post with its body by its ID: v2 has them apart.
	 * 
	 * @param id The ID of the content.
	 * @return A CloudConfluenceContent object.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public CloudConfluenceContent getContent(String id) throws GeboRestIntegrationException {
		Long contentId = CloudConfluenceConnection.id(id);
		try {
			return mapper.page(api.v2(client -> new PageApi(client).getPageById(contentId,
					PrimaryBodyRepresentationSingle.VIEW, null, null, null, null, null, null, null, null, null, null,
					null, null, null)));
		} catch (GeboNotFoundException notPage) {
			return mapper.blogPost(api.v2(client -> new BlogPostApi(client).getBlogPostById(contentId,
					PrimaryBodyRepresentationSingle.VIEW, null, null, null, null, null, null, null, null, null, null,
					null, null)));
		}
	}

	/**
	 * Retrieves Word format for a given content ID.
	 * 
	 * @param id The ID of the content.
	 * @return An InputStream of the Word document.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public InputStream getContentAsWord(String id) throws GeboRestIntegrationException {
		String relative = "/wiki/exportword?pageId=" + id;
		String url = api.getBaseUrl() + relative;
		HttpEntity requestEntity = new HttpEntity<CloudConfluenceContent>(api.createHeaders());
		Class responseType = byte[].class;
		ResponseEntity<byte[]> response = api.restTemplate.exchange(url, HttpMethod.GET, requestEntity, responseType);
		HttpHeaders hdeaders = response.getHeaders();
		return new ByteArrayInputStream(response.getBody());
	}

	/**
	 * Retrieves PDF format for a given content ID.
	 * 
	 * @param id The ID of the content.
	 * @return An InputStream of the PDF document.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public InputStream getContentAsPdf(String id) throws GeboRestIntegrationException {
		String relative = "/wiki/spaces/flyingpdf/pdfpageexport.action?pageId=" + id;
		String url = api.getBaseUrl() + relative;
		HttpEntity requestEntity = new HttpEntity<CloudConfluenceContent>(api.createHeaders());
		Class responseType = byte[].class;
		ResponseEntity<byte[]> response = api.restTemplate.exchange(url, HttpMethod.GET, requestEntity, responseType);
		HttpHeaders hdeaders = response.getHeaders();
		return new ByteArrayInputStream(response.getBody());
	}

	/**
	 * The child pages of a page, sorted by title: none for what is not a page.
	 * The folders, whiteboards and the like under it are not pages.
	 * 
	 * @param id The ID of the parent content.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public CloudConfluenceContentsList getChildContents(String id) throws GeboRestIntegrationException {
		Long pageId = CloudConfluenceConnection.id(id);
		try {
			List<ChildrenResponse> childs = api.v2All(client -> cursor -> {
				MultiEntityResultChildrenResponse page = new ChildrenApi(client).getPageDirectChildren(pageId, cursor,
						CloudConfluenceConnection.LISTING_LIMIT, null);
				return new CloudConfluenceConnection.Listing<ChildrenResponse>(page.getResults(), page.getLinks());
			});
			return sorted(childs.stream().filter(child -> CloudConfluenceV2Mapper.PAGE.equals(child.getType()))
					.map(mapper::childPage).toList());
		} catch (GeboNotFoundException exc) {
			return new CloudConfluenceContentsList();
		}
	}

	/**
	 * Retrieves full content details, including child pages and attachments.
	 * 
	 * @param id The ID of the content.
	 * @return A CloudConfluenceFullContent object containing comprehensive content
	 *         details.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public CloudConfluenceFullContent getFullContent(String id) throws GeboRestIntegrationException {
		CloudConfluenceFullContent full = new CloudConfluenceFullContent();
		full.setRootContent(getContent(id));
		// only the pages have child pages
		full.setChildPagesList(CloudConfluenceV2Mapper.PAGE.equals(full.getRootContent().getType())
				? getChildContents(id)
				: new CloudConfluenceContentsList());
		full.setAttachmentsList(getContentAttachments(id));
		return full;
	}

	/**
	 * All the attachments of a page or of a blog post.
	 * 
	 * @param id The ID of the content.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public CloudConfluenceAttachmentsList getContentAttachments(String id) throws GeboRestIntegrationException {
		Long contentId = CloudConfluenceConnection.id(id);
		List<AttachmentBulk> attachments;
		try {
			attachments = api.v2All(client -> cursor -> listing(new AttachmentApi(client).getPageAttachments(contentId,
					null, cursor, null, null, null, CloudConfluenceConnection.LISTING_LIMIT)));
		} catch (GeboNotFoundException notPage) {
			attachments = api.v2All(client -> cursor -> listing(new AttachmentApi(client).getBlogpostAttachments(
					contentId, null, cursor, null, null, null, CloudConfluenceConnection.LISTING_LIMIT)));
		}
		CloudConfluenceAttachmentsList list = new CloudConfluenceAttachmentsList();
		list.setResults(
				new ArrayList<CloudConfluenceAttachmentItem>(attachments.stream().map(mapper::listedAttachment).toList()));
		return list;
	}

	private static CloudConfluenceConnection.Listing<AttachmentBulk> listing(MultiEntityResultAttachment page) {
		return new CloudConfluenceConnection.Listing<AttachmentBulk>(page.getResults(), page.getLinks());
	}

	/***********************************************************************************************
	 * Runs a simple cql query
	 * 
	 * @param cql
	 * @param limit
	 * @return
	 * @throws GeboRestIntegrationException
	 */
	public CloudConfluenceSearchPageResponseSearchResult searchByCql(String cql, Integer limit)
			throws GeboRestIntegrationException {
		return searchByCql(cql, limit, "ancestor,space,content.container");
	}

	private CloudConfluenceSearchPageResponseSearchResult searchByCql(String cql, Integer limit, String expand) throws GeboRestIntegrationException {

		String relative = "/wiki/rest/api/search?cql=" + UriUtils.encode(cql, StandardCharsets.UTF_8) + "&start=0" + (limit != null ? "&limit=" + limit : "")
				+ "&expand=" + expand;
		String url = api.getBaseUrl() + relative;
		HttpEntity requestEntity = new HttpEntity<CloudConfluenceSearchPageResponseSearchResult>(api.createHeaders());
		Class responseType = CloudConfluenceSearchPageResponseSearchResult.class;
		ResponseEntity<CloudConfluenceSearchPageResponseSearchResult> response = api.restTemplate.exchange(URI.create(url),
				HttpMethod.GET, requestEntity, responseType);
		return response.getBody();
	}

	/**
	 * All the comments of a page or of a blog post, the answers and the ones on a piece
	 * of its text too, from the first written.
	 *
	 * @param id The ID of the content.
	 * @throws GeboRestIntegrationException if an error occurs during API
	 *                                      interaction.
	 */
	public List<CloudConfluenceSearchResultContent> getContentComments(String id) throws GeboRestIntegrationException {
		List<CloudConfluenceSearchResultContent> comments = new ArrayList<CloudConfluenceSearchResultContent>();
		CloudConfluenceSearchPageResponseSearchResult page = searchByCql("type = comment AND container = " + id + " ORDER BY created ASC",
				COMMENTS_PER_PAGE, "content.body.view,content.history");
		while (page != null) {
			page.getResults().stream().map(CloudConfluenceSearchResult::getContent).filter(Objects::nonNull)
					.forEach(comments::add);
			// the next page is known by its address only: the search does not look at the start
			final String next = page.getResults().isEmpty() || page.getLinks() == null ? null
					: page.getLinks().get("next");
			page = next == null ? null
					: api.restTemplate.exchange(URI.create(api.wikiUrl(next)), HttpMethod.GET,
							new HttpEntity<Void>(api.createHeaders()), CloudConfluenceSearchPageResponseSearchResult.class).getBody();
		}
		return comments;
	}

	/***************************************************************************************************
	 * Runs a full text search on all content types
	 * 
	 * @param text
	 * @param limit
	 * @return
	 * @throws GeboRestIntegrationException
	 */
	public CloudConfluenceSearchPageResponseSearchResult searchFullText(String text, Integer limit)
			throws GeboRestIntegrationException {
		String cql = "type IN (page, blogpost, comment, attachment) AND text ~ \"" + text + "\"";
		return searchByCql(cql, limit);
	}
}