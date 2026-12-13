/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GVirtualFilesystemProjectEndpoint;
import ai.gebo.model.annotations.EntityDescription;

/**
 * A GitHub data source: the owners, repositories and contents (sources,
 * issues, pull requests, discussions, releases, Actions logs, Projects)
 * selected on one GitHub system, read into a knowledge base.
 */
@EntityDescription(description = "GitHub repositories, issues, pull requests, discussions and more source", entityCategory = GProjectEndpoint.class)
@Document
public class GGitHubProjectEndpoint extends GVirtualFilesystemProjectEndpoint {
	private String githubSystemCode = null;

	public GGitHubProjectEndpoint() {
	}

	public String getGithubSystemCode() {
		return githubSystemCode;
	}

	public void setGithubSystemCode(String githubSystemCode) {
		this.githubSystemCode = githubSystemCode;
	}
}
