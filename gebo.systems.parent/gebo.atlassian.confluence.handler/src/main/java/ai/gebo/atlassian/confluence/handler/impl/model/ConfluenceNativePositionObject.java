/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

/**
 * AI generated comments
 * This class represents a native position object in Confluence, extending AbstractNativePositionObject.
 * It encapsulates various Confluence objects such as spaces, pages, and attachments for both Cloud
 * and On-Premise Confluence installations.
 * <p>
 * A space is a folder. A page selected with its subpages (a "super page",
 * CONFLUENCE-SUBPAGES: in the navigation) is a node to open in the navigation
 * but it is ingested as ONE document with childs: the document is the page body
 * (text/html, named "&lt;title&gt;.html"), its childs are its attachments and
 * its child pages, documents with childs themselves, consumed in the same
 * virtual folder. A page selected alone (CONFLUENCE-PAGE:) is the same document
 * without childs. An attachment is a plain document.
 */
package ai.gebo.atlassian.confluence.handler.impl.model;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.HashMap;

import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceListItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItem;
import ai.gebo.atlassian.confluence.handler.ConfluenceVersion;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceAttachmentItem;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceContent;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceListItem;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceSpacesListItem;
import ai.gebo.systems.abstraction.layer.model.AbstractNativePositionObject;

public class ConfluenceNativePositionObject extends AbstractNativePositionObject {

	private static final String DEFAULT_CONFLUENCE_CONTENT_TYPE = "text/html";
	/** The extension of a page document name: it tells the reader of its body */
	public static final String PAGE_DOCUMENT_EXTENSION = ".html";
	// Basic object properties
	private String code = null;
	private String name = null;
	private String url = null;
	private boolean folder = false;
	private HashMap<String, Object> resourceReferenceMetaInfos = new HashMap<String, Object>();
	private String resourceContentType = null;
	private Date resourceModificationTime;
	private boolean resource;
	private Long resourceFileSize = null;
	/** A page with its subpages: a document with childs (attachments, child pages) */
	private boolean resourceWithChilds = false;
	/**
	 * A page with its subpages whose childs are not ingested: the page was
	 * selected alone
	 */
	private boolean childsExcluded = false;
	/** The name of the document a page is ingested as ("&lt;title&gt;.html") */
	private String documentName = null;

	// Cloud Confluence object references
	private CloudConfluenceListItem cloudConfluenceItemChildrens = null;
	private CloudConfluenceListItem cloudConfluencePage = null;
	private CloudConfluenceAttachmentItem cloudConfluenceAttachment = null;
	private CloudConfluenceSpacesListItem cloudConfluenceSpace = null;

	// On-Premise Confluence object references
	private OnPremiseConfluenceListItem onPremiseConfluenceListItemChildrens = null;
	private OnPremiseConfluenceListItem onPremiseConfluencePage = null;
	private OnPremiseConfluenceAttachmentItem onPremiseConfluenceAttachment = null;
	private OnPremiseConfluenceSpacesListItem onPremiseConfluenceSpace = null;

	// Metadata constants used to store information about Confluence objects
	public static final String CONFLUENCE_ATTACHMENT_TITLE_METAINFO = "CONFLUENCE_ATTACHMENT_TITLE_METAINFO";
	public static final String CONFLUENCE_BROWSER_CACHE_ENTRY = "confluenceBrowser";
	public static final String CONFLUENCE_ATTACHMENT_TYPE_METAINFO = "CONFLUENCE_ATTACHMENT_TYPE_METAINFO";
	public static final String CONFLUENCE_ATTACHMENT_ID_METAINFO = "CONFLUENCE_ATTACHMENT_ID_METAINFO";
	public static final String CONFLUENCE_CONTENT_TYPE_METAINFO = "CONFLUENCE_CONTENT_TYPE_METAINFO";
	public static final String CONFLUENCE_CONTENT_ID_METAINFO = "CONFLUENCE_CONTENT_ID_METAINFO";
	public static final String CONFLUENCE_CONTENT_PARENT_METAINFO = "CONFLUENCE_CONTENT_PARENT_METAINFO";
	public static final String CONFLUENCE_OBJECT_TYPE_METAINFO = "CONFLUENCE_OBJECT_TYPE_METAINFO";
	public static final String CONFLUENCE_VERSION_METAINFO = "CONFLUENCE_VERSION_METAINFO";
	public static final String CONFLUENCE_SPACE_ID_METAINFO = "CONFLUENCE_SPACE_ID_METAINFO";
	public static final String CONFLUENCE_RESOURCE_METAINFO = "CONFLUENCE_RESOURCE_METAINFO";
	public static final String CONFLUENCE_RESOURCE_METAINFO_PAGE = "PAGE";
	public static final String CONFLUENCE_RESOURCE_METAINFO_ATTACHMENT = "ATTACHMENT";
	public static final String CONFLUENCE_DOWNLOAD_RELATIVE_URL = "DOWNLOAD_RELATIVE_URL";

	/**
	 * Converts an OffsetDateTime to a Date object
	 * 
	 * @param lastModifiedDateTime The OffsetDateTime to convert
	 * @return A Date object or null if the input is null
	 */
	private static Date toDate(OffsetDateTime lastModifiedDateTime) {
		if (lastModifiedDateTime == null)
			return null;
		else {
			Instant instant = lastModifiedDateTime.toInstant();
			return Date.from(instant);
		}
	}

	/**
	 * Gets the unique identifier of this Confluence object
	 * 
	 * @return The code/ID of the Confluence object
	 */
	public String getCode() {
		return code;
	}

	/**
	 * Gets the display name of this Confluence object
	 * 
	 * @return The name of the Confluence object
	 */
	public String getName() {
		return name;
	}

	/**
	 * Gets the URL to this Confluence object
	 * 
	 * @return The URL of the Confluence object
	 */
	public String getUrl() {
		return url;
	}

	/**
	 * Determines if this object is a resource (page, page with its subpages,
	 * attachment) rather than a container
	 *
	 * @return true if this is a resource, false otherwise
	 */
	@Override
	public boolean isResource() {
		return this.resource;
	}

	/**
	 * Determines if this object is a folder/container that can contain other
	 * resources: a space. A page with its subpages is a document with childs, not
	 * a folder (see {@link #isResourceWithChilds()}).
	 *
	 * @return true if this is a folder, false otherwise
	 */
	@Override
	public boolean isFolder() {
		return this.folder;
	}

	/**
	 * A page with its subpages: ingested as the page body document, whose childs
	 * (its attachments and child pages) are listed by the consuming service's
	 * retrieveDocumentChilds. False when the page was selected alone (see
	 * {@link #setChildsExcluded(boolean)}).
	 */
	@Override
	public boolean isResourceWithChilds() {
		return this.resourceWithChilds && !this.childsExcluded;
	}

	/**
	 * The name of the document: "&lt;title&gt;.html" for a page, whose extension
	 * tells the reader of its body; the object name otherwise. The navigation name
	 * stays the title.
	 */
	@Override
	public String getDocumentName() {
		return this.documentName != null ? this.documentName : this.name;
	}

	/**
	 * Whether the childs of a page with its subpages are excluded from the
	 * ingestion (the page was selected alone)
	 */
	public boolean isChildsExcluded() {
		return childsExcluded;
	}

	/**
	 * Excludes the childs of a page with its subpages: the page is ingested as a
	 * document without childs
	 */
	public void setChildsExcluded(boolean childsExcluded) {
		this.childsExcluded = childsExcluded;
	}

	/**
	 * Sets this object as the document of a page: code the page id, document name
	 * "&lt;title&gt;.html", content type text/html, the body meta infos (streamed
	 * as a PAGE by its content id), the version time as modification time
	 *
	 * @param id                The page id
	 * @param title             The page title
	 * @param versionWhen       The page version time, may be null
	 * @param selfLink          The page self link, may be null
	 * @param confluenceVersion The Confluence installation version
	 */
	private void pageDocument(String id, String title, String versionWhen, String selfLink,
			ConfluenceVersion confluenceVersion) {
		this.folder = false;
		this.resource = true;
		this.code = id;
		this.name = title;
		this.documentName = (title != null ? title : id) + PAGE_DOCUMENT_EXTENSION;
		this.resourceContentType = DEFAULT_CONFLUENCE_CONTENT_TYPE;
		this.resourceReferenceMetaInfos.put(CONFLUENCE_RESOURCE_METAINFO, CONFLUENCE_RESOURCE_METAINFO_PAGE);
		this.resourceReferenceMetaInfos.put(CONFLUENCE_VERSION_METAINFO, confluenceVersion.name());
		this.resourceReferenceMetaInfos.put(CONFLUENCE_CONTENT_ID_METAINFO, id);
		if (versionWhen != null) {
			this.resourceModificationTime = toDate(versionWhen);
		}
		if (selfLink != null) {
			this.url = selfLink;
		}
	}

	/**
	 * Sets this object as the document of a page with its subpages: the page
	 * document, with childs, and the page id as the parent meta info its
	 * attachments inherit (an attachment is streamed by its parent page id and
	 * title when it has no download url)
	 */
	private void pageDocumentWithChilds(String id, String title, String versionWhen, String selfLink,
			ConfluenceVersion confluenceVersion) {
		pageDocument(id, title, versionWhen, selfLink, confluenceVersion);
		this.resourceWithChilds = true;
		this.resourceReferenceMetaInfos.put(CONFLUENCE_CONTENT_PARENT_METAINFO, id);
	}

	/**
	 * Gets the metadata map for this Confluence object
	 * 
	 * @return HashMap containing all metadata key-value pairs
	 */
	@Override
	public HashMap<String, Object> getResourceReferenceMetaInfos() {
		return this.resourceReferenceMetaInfos;
	}

	/**
	 * Gets the content type of this resource (e.g., "text/html")
	 * 
	 * @return The content type string
	 */
	@Override
	public String getResourceContentType() {
		return this.resourceContentType;
	}

	/**
	 * Gets the last modification time of this resource
	 * 
	 * @return The modification Date
	 */
	@Override
	public Date getResourceModificationTime() {
		return this.resourceModificationTime;
	}

	/**
	 * Gets the Cloud Confluence children for this object
	 * 
	 * @return CloudConfluenceListItem representing children
	 */
	public CloudConfluenceListItem getCloudConfluenceItemChildrens() {
		return cloudConfluenceItemChildrens;
	}

	/**
	 * Sets this object as a Cloud Confluence page with its subpages: the page
	 * document with childs (attachments, child pages)
	 *
	 * @param cloudConfluenceItemChildrens The Cloud Confluence page
	 */
	public void setCloudConfluenceItemChildrens(CloudConfluenceListItem cloudConfluenceItemChildrens) {
		this.cloudConfluenceItemChildrens = cloudConfluenceItemChildrens;
		pageDocumentWithChilds(cloudConfluenceItemChildrens.getId(), cloudConfluenceItemChildrens.getTitle(),
				cloudConfluenceItemChildrens.getVersion() != null ? cloudConfluenceItemChildrens.getVersion().getWhen()
						: null,
				cloudConfluenceItemChildrens.get_links() != null ? cloudConfluenceItemChildrens.get_links().getWebui()
						: null,
				ConfluenceVersion.CLOUD);
	}

	/**
	 * Gets the On-Premise Confluence children for this object
	 * 
	 * @return OnPremiseConfluenceListItem representing children
	 */
	public OnPremiseConfluenceListItem getOnPremiseConfluenceListItemChildrens() {
		return onPremiseConfluenceListItemChildrens;
	}

	/**
	 * Sets this object as an On-Premise Confluence page with its subpages: the
	 * page document with childs (attachments, child pages)
	 *
	 * @param onPremiseConfluenceListItemChildrens The On-Premise Confluence page
	 */
	public void setOnPremiseConfluenceListItemChildrens(
			OnPremiseConfluenceListItem onPremiseConfluenceListItemChildrens) {
		this.onPremiseConfluenceListItemChildrens = onPremiseConfluenceListItemChildrens;
		pageDocumentWithChilds(onPremiseConfluenceListItemChildrens.getId(),
				onPremiseConfluenceListItemChildrens.getTitle(),
				onPremiseConfluenceListItemChildrens.getVersion() != null
						? onPremiseConfluenceListItemChildrens.getVersion().getWhen()
						: null,
				onPremiseConfluenceListItemChildrens.get_links() != null
						? onPremiseConfluenceListItemChildrens.get_links().getWebui()
						: null,
				ConfluenceVersion.ONPREMISE7X);
	}

	/**
	 * Gets the Cloud Confluence page for this object
	 * 
	 * @return CloudConfluenceListItem representing the page
	 */
	public CloudConfluenceListItem getCloudConfluencePage() {
		return cloudConfluencePage;
	}

	/**
	 * Sets this object as a Cloud Confluence page selected alone: the page
	 * document, without childs
	 *
	 * @param cloudConfluencePage The Cloud Confluence page
	 */
	public void setCloudConfluencePage(CloudConfluenceListItem cloudConfluencePage) {
		this.cloudConfluencePage = cloudConfluencePage;
		pageDocument(cloudConfluencePage.getId(), cloudConfluencePage.getTitle(),
				cloudConfluencePage.getVersion() != null ? cloudConfluencePage.getVersion().getWhen() : null,
				cloudConfluencePage.get_links() != null ? cloudConfluencePage.get_links().getWebui() : null,
				ConfluenceVersion.CLOUD);
	}

	/**
	 * Gets the On-Premise Confluence page for this object
	 * 
	 * @return OnPremiseConfluenceListItem representing the page
	 */
	public OnPremiseConfluenceListItem getOnPremiseConfluencePage() {
		return onPremiseConfluencePage;
	}

	/**
	 * Sets this object as an On-Premise Confluence page selected alone: the page
	 * document, without childs. Its content id is the page id (it read the id of
	 * a cloud attachment, always null here, before).
	 *
	 * @param onPremiseConfluencePage The On-Premise Confluence page
	 */
	public void setOnPremiseConfluencePage(OnPremiseConfluenceListItem onPremiseConfluencePage) {
		this.onPremiseConfluencePage = onPremiseConfluencePage;
		pageDocument(onPremiseConfluencePage.getId(), onPremiseConfluencePage.getTitle(),
				onPremiseConfluencePage.getVersion() != null ? onPremiseConfluencePage.getVersion().getWhen() : null,
				onPremiseConfluencePage.get_links() != null ? onPremiseConfluencePage.get_links().getWebui() : null,
				ConfluenceVersion.ONPREMISE7X);
	}

	/**
	 * Gets the Cloud Confluence attachment for this object
	 * 
	 * @return CloudConfluenceAttachmentItem
	 */
	public CloudConfluenceAttachmentItem getCloudConfluenceAttachment() {
		return cloudConfluenceAttachment;
	}

	/**
	 * Sets this object as a Cloud Confluence attachment
	 * 
	 * @param cloudConfluenceAttachment The Cloud Confluence attachment
	 */
	public void setCloudConfluenceAttachment(CloudConfluenceAttachmentItem cloudConfluenceAttachment) {
		this.cloudConfluenceAttachment = cloudConfluenceAttachment;
		this.resourceReferenceMetaInfos.put(CONFLUENCE_RESOURCE_METAINFO, CONFLUENCE_RESOURCE_METAINFO_ATTACHMENT);
		this.resourceReferenceMetaInfos.put(CONFLUENCE_VERSION_METAINFO, ConfluenceVersion.CLOUD.name());
		this.resourceReferenceMetaInfos.put(CONFLUENCE_ATTACHMENT_ID_METAINFO, cloudConfluenceAttachment.getId());
		this.resourceReferenceMetaInfos.put(CONFLUENCE_ATTACHMENT_TITLE_METAINFO, cloudConfluenceAttachment.getTitle());
		if (cloudConfluenceAttachment.get_links() != null
				&& cloudConfluenceAttachment.get_links().getDownload() != null) {
			this.resourceReferenceMetaInfos.put(CONFLUENCE_DOWNLOAD_RELATIVE_URL,
					cloudConfluenceAttachment.get_links().getDownload());
		}
		this.folder = false;
		this.resource = true;
		
		this.code = this.cloudConfluenceAttachment.getId();
		this.name = this.cloudConfluenceAttachment.getTitle();
		if (this.cloudConfluenceAttachment.getExtensions() != null)
			this.resourceFileSize = this.cloudConfluenceAttachment.getExtensions().getFileSize();
		this.resourceContentType = this.cloudConfluenceAttachment != null
				? this.cloudConfluenceAttachment.getMetadata() != null
						? this.cloudConfluenceAttachment.getMetadata().getMediaType()
						: null
				: null;
		if (this.cloudConfluenceAttachment.getVersion() != null) {
			this.resourceModificationTime = toDate(this.cloudConfluenceAttachment.getVersion().getWhen());
		}
		if (cloudConfluenceAttachment.get_links() != null) {
			this.url = cloudConfluenceAttachment.get_links().getWebui();
		}
	}

	/**
	 * Gets the On-Premise Confluence attachment for this object
	 * 
	 * @return OnPremiseConfluenceAttachmentItem
	 */
	public OnPremiseConfluenceAttachmentItem getOnPremiseConfluenceAttachment() {
		return onPremiseConfluenceAttachment;
	}

	/**
	 * Sets this object as an On-Premise Confluence attachment
	 * 
	 * @param onPremiseConfluenceAttachment The On-Premise Confluence attachment
	 */
	public void setOnPremiseConfluenceAttachment(OnPremiseConfluenceAttachmentItem onPremiseConfluenceAttachment) {
		this.onPremiseConfluenceAttachment = onPremiseConfluenceAttachment;
		this.resourceReferenceMetaInfos.put(CONFLUENCE_RESOURCE_METAINFO, CONFLUENCE_RESOURCE_METAINFO_ATTACHMENT);
		this.resourceReferenceMetaInfos.put(CONFLUENCE_ATTACHMENT_ID_METAINFO, onPremiseConfluenceAttachment.getId());
		this.resourceReferenceMetaInfos.put(CONFLUENCE_ATTACHMENT_TITLE_METAINFO,
				onPremiseConfluenceAttachment.getTitle());
		this.resourceReferenceMetaInfos.put(CONFLUENCE_VERSION_METAINFO, ConfluenceVersion.ONPREMISE7X.name());
		if (onPremiseConfluenceAttachment.get_links() != null
				&& onPremiseConfluenceAttachment.get_links().getDownload() != null) {
			this.resourceReferenceMetaInfos.put(CONFLUENCE_DOWNLOAD_RELATIVE_URL,
					onPremiseConfluenceAttachment.get_links().getDownload());
		}
		this.folder = false;
		this.resource = true;
		this.code = this.onPremiseConfluenceAttachment.getId();
		this.name = this.onPremiseConfluenceAttachment.getTitle();
		
		if (onPremiseConfluenceAttachment.getVersion() != null
				&& onPremiseConfluenceAttachment.getVersion().getWhen() != null) {
			this.resourceModificationTime = toDate(onPremiseConfluenceAttachment.getVersion().getWhen());
		}
		if (onPremiseConfluenceAttachment.get_links() != null) {
			this.url = onPremiseConfluenceAttachment.get_links().getWebui();
		}
		if (onPremiseConfluenceAttachment.getExtensions() != null)
			this.resourceFileSize = onPremiseConfluenceAttachment.getExtensions().getFileSize();
		this.resourceContentType = this.onPremiseConfluenceAttachment != null
				? this.onPremiseConfluenceAttachment.getMetadata() != null
						? this.onPremiseConfluenceAttachment.getMetadata().getMediaType()
						: null
				: null;
		if (this.onPremiseConfluenceAttachment.getVersion() != null) {
			this.resourceModificationTime = toDate(this.onPremiseConfluenceAttachment.getVersion().getWhen());
		}

	}

	/**
	 * Converts a timestamp string to a Date object
	 * 
	 * @param when ISO 8601 timestamp string
	 * @return Date object or null if conversion fails
	 */
	private Date toDate(String when) {
		try {
			if (when != null)
				return Date.from(Instant.parse(when));
		} catch (Throwable th) {
		}
		return null;
	}

	/**
	 * Sets whether this object is a folder
	 * 
	 * @param folder true if this is a folder, false otherwise
	 */
	public void setFolder(boolean folder) {
		this.folder = folder;
	}

	/**
	 * Sets the metadata map for this object
	 * 
	 * @param resourceReferenceMetaInfos The metadata map
	 */
	public void setResourceReferenceMetaInfos(HashMap<String, Object> resourceReferenceMetaInfos) {
		this.resourceReferenceMetaInfos = resourceReferenceMetaInfos;
	}

	/**
	 * Sets the content type of this resource
	 * 
	 * @param resourceContentType The content type string
	 */
	public void setResourceContentType(String resourceContentType) {
		this.resourceContentType = resourceContentType;
	}

	/**
	 * Sets the modification time of this resource
	 * 
	 * @param resourceModificationTime The modification Date
	 */
	public void setResourceModificationTime(Date resourceModificationTime) {
		this.resourceModificationTime = resourceModificationTime;
	}

	/**
	 * Sets whether this object is a resource
	 * 
	 * @param resource true if this is a resource, false otherwise
	 */
	public void setResource(boolean resource) {
		this.resource = resource;
	}

	/**
	 * Gets the Cloud Confluence space for this object
	 * 
	 * @return CloudConfluenceSpacesListItem
	 */
	public CloudConfluenceSpacesListItem getCloudConfluenceSpace() {
		return cloudConfluenceSpace;
	}

	/**
	 * Sets this object as a Cloud Confluence space
	 * 
	 * @param cloudConfluenceSpace The Cloud Confluence space
	 */
	public void setCloudConfluenceSpace(CloudConfluenceSpacesListItem cloudConfluenceSpace) {
		this.cloudConfluenceSpace = cloudConfluenceSpace;
		this.folder = true;
		this.resource = false;
		this.code = this.cloudConfluenceSpace.getKey() != null ? this.cloudConfluenceSpace.getKey()
				: this.cloudConfluenceSpace.getId();
		this.name = this.cloudConfluenceSpace.getName() != null ? this.cloudConfluenceSpace.getName()
				: this.cloudConfluenceSpace.getTitle();
		if (this.cloudConfluenceSpace != null && this.cloudConfluenceSpace.get_links() != null)
			this.url = this.cloudConfluenceSpace.get_links().getWebui();
		this.resourceReferenceMetaInfos.put(CONFLUENCE_VERSION_METAINFO, ConfluenceVersion.CLOUD.name());
		this.resourceReferenceMetaInfos.put(CONFLUENCE_SPACE_ID_METAINFO, this.code);
	}

	/**
	 * Determines if this object is a Confluence space
	 * 
	 * @return true if this is a Confluence space, false otherwise
	 */
	public boolean isConfluenceSpace() {
		return this.cloudConfluenceSpace != null || this.onPremiseConfluenceSpace != null;
	}

	/**
	 * Determines if this object is a Confluence page
	 * 
	 * @return true if this is a Confluence page, false otherwise
	 */
	public boolean isConfluencePage() {
		return this.cloudConfluencePage != null || this.onPremiseConfluencePage != null;
	}

	/**
	 * Determines if this object is a Confluence super page: a page with its
	 * subpages, ingested as a document with childs (CONFLUENCE-SUBPAGES: in the
	 * navigation)
	 *
	 * @return true if this is a Confluence super page, false otherwise
	 */
	public boolean isConfluenceSuperPage() {
		return this.cloudConfluenceItemChildrens != null || this.onPremiseConfluenceListItemChildrens != null;
	}

	/**
	 * Determines if this object is a Confluence attachment
	 * 
	 * @return true if this is a Confluence attachment, false otherwise
	 */
	public boolean isConfluenceAttachment() {
		return this.cloudConfluenceAttachment != null || this.onPremiseConfluenceAttachment != null;
	}

	/**
	 * Gets the On-Premise Confluence space for this object
	 * 
	 * @return OnPremiseConfluenceSpacesListItem
	 */
	public OnPremiseConfluenceSpacesListItem getOnPremiseConfluenceSpace() {
		return onPremiseConfluenceSpace;
	}

	/**
	 * Sets this object as an On-Premise Confluence space
	 * 
	 * @param onPremiseConfluenceSpace The On-Premise Confluence space
	 */
	public void setOnPremiseConfluenceSpace(OnPremiseConfluenceSpacesListItem onPremiseConfluenceSpace) {
		this.onPremiseConfluenceSpace = onPremiseConfluenceSpace;
		this.folder = true;
		this.resource = false;
		this.code = this.onPremiseConfluenceSpace.getKey() != null ? this.onPremiseConfluenceSpace.getKey()
				: this.onPremiseConfluenceSpace.getId();
		this.name = this.onPremiseConfluenceSpace.getName() != null ? this.onPremiseConfluenceSpace.getName()
				: this.onPremiseConfluenceSpace.getTitle();
		if (this.onPremiseConfluenceSpace != null && this.onPremiseConfluenceSpace.get_links() != null)
			this.url = this.onPremiseConfluenceSpace.get_links().getWebui();
		this.resourceReferenceMetaInfos.put(CONFLUENCE_VERSION_METAINFO, ConfluenceVersion.ONPREMISE7X.name());
		this.resourceReferenceMetaInfos.put(CONFLUENCE_SPACE_ID_METAINFO, this.code);
	}

	/**
	 * Sets this object from a Cloud Confluence content page selected alone: the
	 * page document, without childs
	 *
	 * @param page The Cloud Confluence content page
	 */
	public void setCloudConfluenceContent(CloudConfluenceContent page) {
		this.cloudConfluencePage = new CloudConfluenceListItem();
		this.cloudConfluencePage.setId(page.getId());
		this.cloudConfluencePage.setTitle(page.getTitle());
		this.cloudConfluencePage.setType(page.getType());
		this.cloudConfluencePage.setStatus(page.getStatus());
		this.cloudConfluencePage.setVersion(page.getVersion());
		this.cloudConfluencePage.set_links(page.get_links());
		this.setCloudConfluencePage(this.cloudConfluencePage);
	}

	/**
	 * Sets this object from an On-Premise Confluence content page selected alone:
	 * the page document, without childs
	 *
	 * @param page The On-Premise Confluence content page
	 */
	public void setOnPremiseConfluenceContent(OnPremiseConfluenceContent page) {
		this.onPremiseConfluencePage = new OnPremiseConfluenceListItem();
		this.onPremiseConfluencePage.setId(page.getId());
		this.onPremiseConfluencePage.setTitle(page.getTitle());
		this.onPremiseConfluencePage.setType(page.getType());
		this.onPremiseConfluencePage.setStatus(page.getStatus());
		this.onPremiseConfluencePage.setVersion(page.getVersion());
		this.onPremiseConfluencePage.set_links(page.get_links());
		this.setOnPremiseConfluencePage(this.onPremiseConfluencePage);
	}

	/**
	 * Sets this object as a page with its subpages from a Cloud Confluence content
	 * page: the page document with childs (attachments, child pages)
	 *
	 * @param page The Cloud Confluence content page
	 */
	public void setCloudConfluenceContentAsContainer(CloudConfluenceContent page) {
		CloudConfluenceListItem item = new CloudConfluenceListItem();
		item.setId(page.getId());
		item.setTitle(page.getTitle());
		item.setType(page.getType());
		item.setStatus(page.getStatus());
		item.setVersion(page.getVersion());
		item.set_links(page.get_links());
		this.setCloudConfluenceItemChildrens(item);
	}

	/**
	 * Sets this object as a page with its subpages from an On-Premise Confluence
	 * content page: the page document with childs (attachments, child pages)
	 *
	 * @param page The On-Premise Confluence content page
	 */
	public void setOnPremiseConfluenceContentAsContainer(OnPremiseConfluenceContent page) {
		OnPremiseConfluenceListItem item = new OnPremiseConfluenceListItem();
		item.setId(page.getId());
		item.setTitle(page.getTitle());
		item.setType(page.getType());
		item.setStatus(page.getStatus());
		item.setVersion(page.getVersion());
		item.set_links(page.get_links());
		this.setOnPremiseConfluenceListItemChildrens(item);
	}

	/**
	 * Gets the file size of the resource in bytes
	 * 
	 * @return The file size or null if not available
	 */
	public Long getResourceFileSize() {
		return resourceFileSize;
	}
}