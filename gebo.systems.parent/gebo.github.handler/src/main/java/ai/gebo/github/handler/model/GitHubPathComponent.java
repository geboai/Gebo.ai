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
 * One step of a GitHub path: its node type and id (a repository name, a
 * section, a relative source path, a number or a numeric id).
 */
public class GitHubPathComponent {
	public GitHubPathNodeType type = null;
	public String id = null;

	public GitHubPathComponent() {
	}

	public GitHubPathComponent(GitHubPathNodeType type, String id) {
		this.type = type;
		this.id = id;
	}

	@Override
	public String toString() {
		return type + ":" + id;
	}
}
