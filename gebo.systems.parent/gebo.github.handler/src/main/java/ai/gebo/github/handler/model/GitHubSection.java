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
 * The sections of the GitHub tree: {@link #PROJECTS} under an owner, the
 * others under a repository. The names are part of the stored paths.
 */
public enum GitHubSection {
	PROJECTS("Projects"), SOURCES("Sources"), ISSUES("Issues"), PULL_REQUESTS("Pull requests"),
	DISCUSSIONS("Discussions"), RELEASES("Releases"), ACTIONS("Actions logs");

	private final String label;

	GitHubSection(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

	/** Whether the section is under an owner (true) or under a repository. */
	public boolean isOwnerSection() {
		return this == PROJECTS;
	}
}
