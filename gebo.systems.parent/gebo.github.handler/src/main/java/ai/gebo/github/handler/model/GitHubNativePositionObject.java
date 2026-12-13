/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.model;

import java.util.Date;
import java.util.HashMap;

import ai.gebo.systems.abstraction.layer.model.AbstractNativePositionObject;

/**
 * A node of the GitHub tree as read from GitHub: what browsing shows and what
 * the ingestion turns into folders and documents. Its meta infos are what the
 * stored document keeps to be read again ({@link #GITHUB_OBJECT_TYPE} and the
 * coordinates of the item).
 */
public class GitHubNativePositionObject extends AbstractNativePositionObject {
	public static final String GITHUB_OBJECT_TYPE = "GITHUB-OBJECT-TYPE";
	/** The owner login (user or organization). */
	public static final String GITHUB_OWNER = "GITHUB-OWNER";
	/** The repository name, for every node in a repository. */
	public static final String GITHUB_REPOSITORY = "GITHUB-REPOSITORY";
	/** The number of an issue, pull request, discussion or project. */
	public static final String GITHUB_NUMBER = "GITHUB-NUMBER";
	/** The numeric id of a release, release asset, workflow, workflow run or job. */
	public static final String GITHUB_ID = "GITHUB-ID";
	/** The path of a source file or folder, relative to the repository root. */
	public static final String GITHUB_PATH = "GITHUB-PATH";
	/** The branch the sources are read from. */
	public static final String GITHUB_BRANCH = "GITHUB-BRANCH";
	public static final String GITHUB_CONTENT_TYPE = "GITHUB-CONTENT-TYPE";

	private GitHubPathNodeType type = null;
	/** The id of the node within its type (see {@link GitHubPathComponent}). */
	private String id = null;
	private String code = null;
	private String name = null;
	private String url = null;
	private String resourceContentType = null;
	private Date resourceModificationTime = null;
	private Long resourceFileSize = null;
	private HashMap<String, Object> resourceReferenceMetaInfos = new HashMap<String, Object>();
	/** The code and name of the document a release or a workflow run is ingested as. */
	private String documentCode = null;
	private String documentName = null;
	/**
	 * A release or a workflow run whose content alone was selected: ingested as a
	 * document without its childs.
	 */
	private boolean childsExcluded = false;

	public GitHubNativePositionObject() {
	}

	public GitHubPathNodeType getType() {
		return type;
	}

	public void setType(GitHubPathNodeType type) {
		this.type = type;
		resourceReferenceMetaInfos.put(GITHUB_OBJECT_TYPE, type != null ? type.name() : null);
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Override
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	/**
	 * A resource: files, issues, pull requests, discussions, projects, assets,
	 * logs, and the releases and workflow runs, documents with childs.
	 */
	@Override
	public boolean isResource() {
		return type != null && (!type.isFolder() || type.isDocumentWithChilds());
	}

	/** A folder: projects and sections. */
	@Override
	public boolean isFolder() {
		return type != null && type.isFolder() && !type.isDocumentWithChilds();
	}

	@Override
	public boolean isResourceWithChilds() {
		return type != null && type.isDocumentWithChilds() && !childsExcluded;
	}

	@Override
	public String getDocumentCode() {
		return documentCode != null ? documentCode : code;
	}

	public void setDocumentCode(String documentCode) {
		this.documentCode = documentCode;
	}

	@Override
	public String getDocumentName() {
		return documentName != null ? documentName : name;
	}

	public void setDocumentName(String documentName) {
		this.documentName = documentName;
	}

	public boolean isChildsExcluded() {
		return childsExcluded;
	}

	public void setChildsExcluded(boolean childsExcluded) {
		this.childsExcluded = childsExcluded;
	}

	@Override
	public HashMap<String, Object> getResourceReferenceMetaInfos() {
		return resourceReferenceMetaInfos;
	}

	public void setResourceReferenceMetaInfos(HashMap<String, Object> resourceReferenceMetaInfos) {
		this.resourceReferenceMetaInfos = resourceReferenceMetaInfos;
	}

	public GitHubNativePositionObject meta(String key, Object value) {
		if (value != null) {
			resourceReferenceMetaInfos.put(key, value.toString());
		}
		return this;
	}

	@Override
	public String getResourceContentType() {
		return resourceContentType;
	}

	public void setResourceContentType(String resourceContentType) {
		this.resourceContentType = resourceContentType;
		meta(GITHUB_CONTENT_TYPE, resourceContentType);
	}

	@Override
	public Date getResourceModificationTime() {
		return resourceModificationTime;
	}

	public void setResourceModificationTime(Date resourceModificationTime) {
		this.resourceModificationTime = resourceModificationTime;
	}

	@Override
	public Long getResourceFileSize() {
		return resourceFileSize;
	}

	public void setResourceFileSize(Long resourceFileSize) {
		this.resourceFileSize = resourceFileSize;
	}

	@Override
	public String toString() {
		return "{type=" + type + ", id=" + id + ", code=" + code + ", name=" + name + "}";
	}
}
