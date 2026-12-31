/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.atlassian.jira.handler.impl.model;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.atlassian.jira.handler.impl.GJiraRemoteVirtualFilesystemConsumingServiceImpl;
import ai.gebo.atlassian.jira.handler.impl.JiraNavigationUtil;
import ai.gebo.jira.cloud.client.model.Comment;
import ai.gebo.jira.cloud.client.model.IssueBean;
import ai.gebo.jira.cloud.client.model.Project;
import ai.gebo.systems.abstraction.layer.model.AbstractNativePositionObject;

/**
 * AI generated comments
 * 
 * Represents a Jira object (project, issue, comment, or attachment) in the
 * virtual filesystem. This class extends AbstractNativePositionObject to
 * provide Jira-specific implementation for navigating and accessing Jira
 * resources in a file system-like structure.
 * <p>
 * A project is a folder. An issue reached in the ingestion is a document with
 * childs (see {@link #setIssueAsDocument(IssueBean)}): the document is its body
 * (the description, html), its childs are its comments, its attachments and its
 * sub-issues, ingested in the same virtual folder as the issue. In the
 * navigation (browsing, search, data source paths) an issue is still a node to
 * open. Comments and attachments are plain resources.
 */
public class JiraNativePositionObject extends AbstractNativePositionObject {

	private static final String ISSUE_CONTENT_TYPE = "text/html";
	/** The extension of the document an issue is ingested as: its body is html. */
	static final String ISSUE_DOCUMENT_EXTENSION = ".html";
	/**
	 * The prefix of a comment code: comment ids and attachment ids are different
	 * numeric sequences, and the comments and attachments of every issue of a
	 * project share the project virtual folder.
	 */
	public static final String COMMENT_CODE_PREFIX = "comment-";
	private String code = null;
	private String name = null;
	private String url = null;
	private boolean folder = false;
	private HashMap<String, Object> resourceReferenceMetaInfos = new HashMap<String, Object>();
	private String resourceContentType = null;
	private Date resourceModificationTime;
	private boolean resource;
	/** An issue ingested as a document with childs. */
	private boolean resourceWithChilds = false;
	/** The code and name of the document an issue is ingested as. */
	private String documentCode = null;
	private String documentName = null;
	private Long resourceFileSize = null;
	private Project project;

	private IssueBean issueAsFolder;
	private IssueBean issueAsResource;
	private Comment comment;
	private JiraAttachment attachment;

	/**
	 * Converts an OffsetDateTime to a Date object.
	 * 
	 * @param lastModifiedDateTime The OffsetDateTime to convert
	 * @return A Date object representing the same instant, or null if input is null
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
	 * Gets the code (identifier) of this Jira object.
	 * 
	 * @return The code value (key for projects/issues, ID for comments/attachments)
	 */
	public String getCode() {

		return code;
	}

	/**
	 * Gets the display name of this Jira object.
	 * 
	 * @return The name of the object
	 */
	public String getName() {

		return name;
	}

	/**
	 * Gets the URL of this Jira object.
	 * 
	 * @return The URL (usually the self-reference URL)
	 */
	public String getUrl() {

		return url;
	}

	/**
	 * Checks if this object represents a resource: an issue (a document with
	 * childs), a comment or an attachment.
	 *
	 * @return true if this is a resource, false otherwise
	 */
	@Override
	public boolean isResource() {

		return this.resource;
	}

	/**
	 * Checks if this object represents a folder: a project (an issue only when
	 * built by {@link #setIssueAsFolder(IssueBean)}, which the ingestion no longer
	 * does).
	 *
	 * @return true if this is a folder, false otherwise
	 */
	@Override
	public boolean isFolder() {

		return this.folder;
	}

	/**
	 * An issue ingested as a document whose childs are its comments, attachments
	 * and sub-issues.
	 */
	@Override
	public boolean isResourceWithChilds() {
		return this.resourceWithChilds;
	}

	/** The issue document code is the issue key; any other object its code. */
	@Override
	public String getDocumentCode() {
		return documentCode != null ? documentCode : code;
	}

	/**
	 * The issue document name is its summary with the html extension (the
	 * extension tells the reader); any other object its name.
	 */
	@Override
	public String getDocumentName() {
		return documentName != null ? documentName : name;
	}

	/**
	 * Gets the metadata information map for this resource.
	 * 
	 * @return HashMap containing metadata about this resource
	 */
	@Override
	public HashMap<String, Object> getResourceReferenceMetaInfos() {

		return this.resourceReferenceMetaInfos;
	}

	/**
	 * Gets the content type of this resource.
	 * 
	 * @return The MIME type of the resource
	 */
	@Override
	public String getResourceContentType() {

		return this.resourceContentType;
	}

	/**
	 * Gets the last modification time of this resource.
	 * 
	 * @return Date representing when the resource was last modified
	 */
	@Override
	public Date getResourceModificationTime() {

		return this.resourceModificationTime;
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(JiraNativePositionObject.class);

	/** The issue field telling when the issue was last updated. */
	static final String ISSUE_FIELD_UPDATED = "updated";

	/** Jira's date-time, its offset written without a colon (e.g. +0000). */
	private static final DateTimeFormatter JIRA_DATE_TIME = DateTimeFormatter
			.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

	/**
	 * A date of an issue field as Jira gives it: a string, ISO-8601 or Jira's own
	 * (an offset with no colon), or a date already converted. Best effort: null when
	 * it is none of them or can not be read, never an exception (an issue with no
	 * date is read again at each ingestion and compared by its text).
	 */
	static Date jiraDate(Object value) {
		try {
			if (value == null || value instanceof Date) {
				return (Date) value;
			}
			if (value instanceof OffsetDateTime offsetDateTime) {
				return Date.from(offsetDateTime.toInstant());
			}
			if (value instanceof String text && !text.isBlank()) {
				try {
					return Date.from(OffsetDateTime.parse(text).toInstant());
				} catch (DateTimeParseException e) {
				}
				try {
					return Date.from(OffsetDateTime.parse(text, JIRA_DATE_TIME).toInstant());
				} catch (DateTimeParseException e) {
				}
				return Date.from(Instant.parse(text));
			}
		} catch (RuntimeException e) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Jira date not readable:" + value + " (" + e.getMessage() + "): none used");
			}
			return null;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Jira date of an unexpected type:" + value.getClass().getName() + ": none used");
		}
		return null;
	}

	/**
	 * Converts an ISO-8601 date string to a Date object.
	 * 
	 * @param when String representation of date in ISO-8601 format
	 * @return Date object, or null if conversion fails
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
	 * Gets the file size of this resource.
	 * 
	 * @return The size in bytes, or null if not applicable
	 */
	public Long getResourceFileSize() {
		return resourceFileSize;
	}

	/**
	 * Sets this object to represent a Jira project.
	 * 
	 * @param project The Jira Project to represent
	 */
	public void setProject(Project project) {
		this.project = project;
		this.code = project.getKey();
		this.name = project.getName();
		this.resource = false;
		this.folder = true;
		this.url = this.project.getSelf();
		resourceReferenceMetaInfos.put(JiraNavigationUtil.PROJECT_REFERENCE, project.getKey());
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.JIRA_OBJECT_TYPE,
				JiraPathNodeType.PROJECT.name());
	}

	/**
	 * Sets this object to represent a Jira issue as a folder. The ingestion no
	 * longer builds issue folders: an issue is a document with childs, see
	 * {@link #setIssueAsDocument(IssueBean)}.
	 *
	 * @param issue The Jira IssueBean to represent as a folder
	 */
	public void setIssueAsFolder(IssueBean issue) {
		this.issueAsFolder = issue;
		this.code = issue.getKey();

		this.name = JiraNavigationUtil.getName(issue);
		this.resource = false;
		this.folder = true;
		this.url = JiraNavigationUtil.toIssuePage(this.issueAsFolder.getSelf(), issue.getKey());
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.ISSUE_REFERENCE,
				issue.getKey());
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.JIRA_OBJECT_TYPE,
				JiraPathNodeType.CONTAINER_TICKET.name());
	}

	/**
	 * Gets the project this object is associated with.
	 * 
	 * @return The Project object
	 */
	public Project getProject() {
		return project;
	}

	/**
	 * Checks if this object represents a project.
	 * 
	 * @return true if this is a project, false otherwise
	 */
	public boolean isProject() {
		return project != null;
	}

	/**
	 * Checks if this object represents an issue as a folder.
	 * 
	 * @return true if this is an issue folder, false otherwise
	 */
	public boolean isIssueFolder() {
		return issueAsFolder != null;
	}

	/**
	 * Gets the issue represented as a folder.
	 * 
	 * @return The IssueBean object if this is an issue folder
	 */
	public IssueBean getIssueAsFolder() {
		return issueAsFolder;
	}

	/**
	 * Gets the issue represented as a resource.
	 * 
	 * @return The IssueBean object if this is an issue resource
	 */
	public IssueBean getIssueAsResource() {
		return issueAsResource;
	}

	/**
	 * Sets this object to represent a Jira issue as a document with childs: the
	 * document is the issue body (TICKET, streamed by re-reading the issue
	 * description, html, modified when the issue was last updated), its childs
	 * are the issue comments, attachments and sub-issues, listed by the consuming
	 * service and ingested in the same virtual folder as the issue. The document
	 * code is the issue key, its name the issue summary with the html extension;
	 * the node keeps the summary as its name in the navigation. The issue is
	 * returned by {@link #getIssueAsResource()}.
	 *
	 * @param issue The Jira IssueBean to represent as a document with childs
	 */
	public void setIssueAsDocument(IssueBean issue) {
		setIssueAsResource(issue);
		this.resourceWithChilds = true;
		this.documentCode = issue.getKey();
		this.documentName = this.name + ISSUE_DOCUMENT_EXTENSION;
		// the childs (comments, attachments) inherit the issue they belong to
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.ISSUE_REFERENCE,
				issue.getKey());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Jira issue " + issue.getKey() + " is the document " + this.documentName
					+ " with childs, modified " + this.resourceModificationTime);
		}
	}

	/**
	 * Checks if this object represents an issue ingested as a document with childs.
	 *
	 * @return true if this is an issue document with childs
	 */
	public boolean isIssueDocument() {
		return issueAsResource != null && resourceWithChilds;
	}

	/**
	 * Sets this object to represent a Jira issue as a resource: the issue body
	 * alone, without its childs.
	 *
	 * @param issueAsResource The Jira IssueBean to represent as a resource
	 */
	public void setIssueAsResource(IssueBean issueAsResource) {
		this.issueAsResource = issueAsResource;
		this.resource = true;
		this.folder = false;
		this.code = issueAsResource.getKey();
		this.url = JiraNavigationUtil.toIssuePage(this.issueAsResource.getSelf(), issueAsResource.getKey());
		this.resourceContentType = ISSUE_CONTENT_TYPE;
		Object field = issueAsResource.getFields() != null ? issueAsResource.getFields().get("name") : null;
		this.name = JiraNavigationUtil.getName(issueAsResource);
		// when the issue was last updated in Jira: what tells a re-ingestion the issue
		// changed (the issue has no size)
		this.resourceModificationTime = issueAsResource.getFields() != null
				? jiraDate(issueAsResource.getFields().get(ISSUE_FIELD_UPDATED))
				: null;
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.ISSUE_CONTENT_REFERENCE,
				issueAsResource.getKey());
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.JIRA_OBJECT_TYPE,
				JiraPathNodeType.TICKET.name());

	}

	/**
	 * Checks if this object represents an issue as a resource (its body, with or
	 * without childs).
	 *
	 * @return true if this is an issue resource, false otherwise
	 */
	public boolean isIssueResource() {
		return issueAsResource != null;
	}

	/**
	 * Checks if this object represents a comment.
	 * 
	 * @return true if this is a comment, false otherwise
	 */
	public boolean isComment() {
		return comment != null;
	}

	/** The comment the item is, as Jira tells it, {@code null} when it is another item. */
	public Comment getComment() {
		return comment;
	}

	/**
	 * Sets this object to represent a Jira comment. Its code is the comment id
	 * prefixed by {@link #COMMENT_CODE_PREFIX}, not to collide with an attachment
	 * id in the virtual folder the comments and attachments of a project's issues
	 * share.
	 *
	 * @param comment The Jira Comment to represent
	 * @param issueKey The key of its issue, whose page in Jira shows it
	 */
	public void setComment(Comment comment, String issueKey) {
		this.comment = comment;
		this.url = JiraNavigationUtil.toIssuePage(this.comment.getSelf(), issueKey);
		this.code = COMMENT_CODE_PREFIX + this.comment.getId();
		this.resource = true;
		this.folder = false;
		this.name = "comment #" + this.comment.getId();
		this.resourceModificationTime = comment.getUpdated();
		this.resourceContentType = ISSUE_CONTENT_TYPE;
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.COMMENT_REFERENCE,
				this.comment.getId());
		String content = this.comment.getRenderedBody();
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.COMMENT_CONTENT, content);
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.JIRA_OBJECT_TYPE,
				JiraPathNodeType.COMMENT.name());

	}

	/**
	 * Sets this object to represent a Jira attachment.
	 * 
	 * @param jiraAttachment The JiraAttachment to represent
	 */
	public void setAttachment(JiraAttachment jiraAttachment) {
		this.attachment = jiraAttachment;
		this.name = jiraAttachment.getFileName();
		this.code = jiraAttachment.getId();
		// its file: the REST address tells its data
		this.url = jiraAttachment.getContent() != null ? jiraAttachment.getContent() : jiraAttachment.getSelf();
		this.resourceContentType = jiraAttachment.getMimeType();
		this.resourceFileSize = jiraAttachment.getSize();
		this.resourceModificationTime = jiraDate(jiraAttachment.getCreated());
		this.resource = true;
		this.folder = false;
		if (code != null)
			resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.ATTACHMENT_ID, code);
		if (attachment.getFileName() != null)
			resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.ATTACHMENT_FILENAME,
					attachment.getFileName());
		if (attachment.getContent() != null) {
			resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.ATTACHMENT_CONTENT_URL,
					attachment.getContent());
		}
		if (attachment.getMimeType() != null) {
			resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.ATTACHMENT_MIME_TYPE,
					attachment.getMimeType());
		}
		resourceReferenceMetaInfos.put(GJiraRemoteVirtualFilesystemConsumingServiceImpl.JIRA_OBJECT_TYPE,
				JiraPathNodeType.ATTACHMENT.name());
	}

	/**
	 * Checks if this object represents an attachment.
	 * 
	 * @return true if this is an attachment, false otherwise
	 */
	public boolean isAttachment() {
		return attachment != null;
	}
}