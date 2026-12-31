/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.atlassian.confluence.cloud.client;

import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentMetaData;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentBody;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentLinks;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceExtensionsMetaData;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceListItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItemExpandable;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceVersion;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceView;
import ai.gebo.confluence.cloud.client.model.AttachmentBulk;
import ai.gebo.confluence.cloud.client.model.BodySingle;
import ai.gebo.confluence.cloud.client.model.ChildrenResponse;
import ai.gebo.confluence.cloud.client.model.CreateBlogPost200Response;
import ai.gebo.confluence.cloud.client.model.CreatePage200Response;
import ai.gebo.confluence.cloud.client.model.GetAttachmentById200Response;
import ai.gebo.confluence.cloud.client.model.PageBulk;
import ai.gebo.confluence.cloud.client.model.SpaceBulk;
import ai.gebo.confluence.cloud.client.model.Version;

/**
 * What the REST API v2 answers, as the Confluence handler reads it
 */
final class CloudConfluenceV2Mapper {
	static final String PAGE = "page";
	static final String BLOG_POST = "blogpost";
	static final String ATTACHMENT = "attachment";

	private final CloudConfluenceConnection connection;

	CloudConfluenceV2Mapper(CloudConfluenceConnection connection) {
		this.connection = connection;
	}

	CloudConfluenceSpacesListItem space(SpaceBulk space) {
		CloudConfluenceSpacesListItem item = new CloudConfluenceSpacesListItem();
		item.setId(space.getId());
		item.setKey(space.getKey());
		item.setName(space.getName());
		item.setType(space.getType() != null ? space.getType().getValue() : null);
		item.setStatus(space.getStatus() != null ? space.getStatus().getValue() : null);
		String webui = space.getLinks() != null ? space.getLinks().getWebui() : null;
		item.set_links(links(webui, null));
		CloudConfluenceSpacesListItemExpandable expandable = new CloudConfluenceSpacesListItemExpandable();
		expandable.setHomepage(item.get_links().getWebui());
		item.set_expandable(expandable);
		if (space.getHomepageId() != null) {
			CloudConfluenceContent homepage = new CloudConfluenceContent();
			homepage.setId(space.getHomepageId());
			item.setHomepage(homepage);
		}
		return item;
	}

	CloudConfluenceContentItem listedPage(PageBulk page) {
		CloudConfluenceContentItem item = new CloudConfluenceContentItem();
		describe(item, page.getId(), PAGE, page.getTitle(),
				page.getStatus() != null ? page.getStatus().getValue() : null, page.getVersion());
		item.setParentId(page.getParentId());
		return item;
	}

	CloudConfluenceContentItem childPage(ChildrenResponse child) {
		CloudConfluenceContentItem item = new CloudConfluenceContentItem();
		describe(item, child.getId(), PAGE, child.getTitle(),
				child.getStatus() != null ? child.getStatus().getValue() : null, null);
		return item;
	}

	CloudConfluenceContent page(CreatePage200Response page) {
		CloudConfluenceContent content = new CloudConfluenceContent();
		describe(content, page.getId(), PAGE, page.getTitle(),
				page.getStatus() != null ? page.getStatus().getValue() : null, page.getVersion());
		content.setBody(body(page.getBody()));
		return content;
	}

	CloudConfluenceContent blogPost(CreateBlogPost200Response post) {
		CloudConfluenceContent content = new CloudConfluenceContent();
		describe(content, post.getId(), BLOG_POST, post.getTitle(),
				post.getStatus() != null ? post.getStatus().getValue() : null, post.getVersion());
		content.setBody(body(post.getBody()));
		return content;
	}

	CloudConfluenceAttachmentItem listedAttachment(AttachmentBulk attachment) {
		return attachment(attachment.getId(), attachment.getTitle(),
				attachment.getStatus() != null ? attachment.getStatus().getValue() : null, attachment.getVersion(),
				attachment.getMediaType(), attachment.getFileSize(), attachment.getWebuiLink(),
				attachment.getDownloadLink());
	}

	CloudConfluenceAttachmentItem attachment(GetAttachmentById200Response attachment) {
		return attachment(attachment.getId(), attachment.getTitle(),
				attachment.getStatus() != null ? attachment.getStatus().getValue() : null, attachment.getVersion(),
				attachment.getMediaType(), attachment.getFileSize(), attachment.getWebuiLink(),
				attachment.getDownloadLink());
	}

	private CloudConfluenceAttachmentItem attachment(String id, String title, String status, Version version,
			String mediaType, Long fileSize, String webui, String download) {
		CloudConfluenceAttachmentItem item = new CloudConfluenceAttachmentItem();
		describe(item, id, ATTACHMENT, title, status, version);
		item.set_links(links(webui, download));
		CloudConfluenceAttachmentMetaData metadata = new CloudConfluenceAttachmentMetaData();
		metadata.setMediaType(mediaType);
		item.setMetadata(metadata);
		CloudConfluenceExtensionsMetaData extensions = new CloudConfluenceExtensionsMetaData();
		extensions.setMediaType(mediaType);
		extensions.setFileSize(fileSize);
		item.setExtensions(extensions);
		return item;
	}

	private void describe(CloudConfluenceListItem item, String id, String type, String title, String status,
			Version version) {
		item.setId(id);
		item.setType(type);
		item.setTitle(title);
		item.setStatus(status);
		if (version != null) {
			CloudConfluenceVersion last = new CloudConfluenceVersion();
			last.setNumber(version.getNumber());
			last.setWhen(version.getCreatedAt() != null ? version.getCreatedAt().toInstant().toString() : null);
			item.setVersion(last);
		}
		// the address by id: the listings give also one with the title in it, a page read
		// alone does not
		item.set_links(links("/pages/viewpage.action?pageId=" + id, null));
	}

	private CloudConfluenceContentLinks links(String webui, String download) {
		CloudConfluenceContentLinks links = new CloudConfluenceContentLinks();
		links.setWebui(webui != null ? connection.wikiUrl(webui) : null);
		links.setDownload(download);
		return links;
	}

	private static CloudConfluenceContentBody body(BodySingle body) {
		if (body == null || body.getView() == null) {
			return null;
		}
		CloudConfluenceView view = new CloudConfluenceView();
		view.setValue(body.getView().getValue());
		view.setRepresentation(body.getView().getRepresentation());
		CloudConfluenceContentBody content = new CloudConfluenceContentBody();
		content.setView(view);
		return content;
	}
}
