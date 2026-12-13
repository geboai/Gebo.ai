/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.model;

/**
 * The kinds of node of the GitHub virtual filesystem. The root is an owner (a
 * user or an organization); below it the Projects section and the
 * repositories; below a repository its sections, each holding one kind of
 * content, so that a data source can take each kind on its own.
 * <ul>
 * <li>folders: {@link #REPOSITORY}, {@link #SECTION}, {@link #SOURCE_FOLDER},
 * {@link #WORKFLOW}</li>
 * <li>documents: {@link #SOURCE_FILE}, {@link #ISSUE}, {@link #PULL_REQUEST},
 * {@link #DISCUSSION}, {@link #PROJECT}, {@link #RELEASE_ASSET},
 * {@link #JOB_LOG}</li>
 * <li>documents with childs, opened as folders while browsing:
 * {@link #RELEASE} (its notes, then its assets) and {@link #WORKFLOW_RUN}
 * (its summary, then the logs of its jobs); their content alone is
 * {@link #RELEASE_CONTENT} and {@link #RUN_CONTENT}</li>
 * </ul>
 * The names are part of the stored paths: never rename one.
 */
public enum GitHubPathNodeType {
	OWNER, REPOSITORY, SECTION, SOURCE_FOLDER, SOURCE_FILE, ISSUE, PULL_REQUEST, DISCUSSION, PROJECT, RELEASE,
	RELEASE_CONTENT, RELEASE_ASSET, WORKFLOW, WORKFLOW_RUN, RUN_CONTENT, JOB_LOG;

	public boolean isFolder() {
		return this == OWNER || this == REPOSITORY || this == SECTION || this == SOURCE_FOLDER || this == WORKFLOW
				|| this == RELEASE || this == WORKFLOW_RUN;
	}

	public boolean isDocumentWithChilds() {
		return this == RELEASE || this == WORKFLOW_RUN;
	}

	/** The node holding the content of a document with childs, null for the others. */
	public GitHubPathNodeType contentType() {
		return this == RELEASE ? RELEASE_CONTENT : this == WORKFLOW_RUN ? RUN_CONTENT : null;
	}
}
