/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.model;

import java.util.List;

import ai.gebo.systems.abstraction.layer.model.AbstractNavigationCoordinates;

/**
 * A position in the GitHub tree: the owner root and the typed steps below it.
 */
public class GitHubNavigationCoordinates extends AbstractNavigationCoordinates<GitHubPathComponent> {
	private static final long serialVersionUID = 1L;

	@Override
	public String toString() {
		return "{root=" + (getRoot() != null ? getRoot().getCode() : null) + ", steps=" + getBrowsingStepsCustom()
				+ "}";
	}

	/** The position in words, for the job messages. */
	public String describe() {
		String rootCode = getRoot() != null ? getRoot().getCode() : null;
		String owner = rootCode != null && rootCode.startsWith("OWNER:") ? rootCode.substring("OWNER:".length())
				: rootCode;
		String repository = null;
		List<GitHubPathComponent> steps = getBrowsingStepsCustom();
		if (steps != null) {
			for (GitHubPathComponent step : steps) {
				if (step.type == GitHubPathNodeType.REPOSITORY) {
					repository = step.id;
				}
			}
		}
		String where = repository != null ? "the GitHub repository " + owner + "/" + repository
				: "the GitHub owner " + owner;
		if (steps == null || steps.isEmpty() || steps.get(steps.size() - 1).type == GitHubPathNodeType.REPOSITORY) {
			return where;
		}
		GitHubPathComponent last = steps.get(steps.size() - 1);
		String what = last.type == null ? String.valueOf(last.id) : switch (last.type) {
		case SECTION -> "the " + String.valueOf(last.id).toLowerCase().replace('_', ' ') + " section";
		case SOURCE_FOLDER -> "folder " + last.id;
		case SOURCE_FILE -> "file " + last.id;
		case ISSUE -> "issue #" + last.id;
		case PULL_REQUEST -> "pull request #" + last.id;
		case DISCUSSION -> "discussion #" + last.id;
		case PROJECT -> "project " + last.id;
		case RELEASE, RELEASE_CONTENT -> "release " + last.id;
		case RELEASE_ASSET -> "release asset " + last.id;
		case WORKFLOW -> "workflow " + last.id;
		case WORKFLOW_RUN, RUN_CONTENT -> "workflow run " + last.id;
		case JOB_LOG -> "log of the job " + last.id;
		default -> last.toString();
		};
		return what + " of " + where;
	}
}
