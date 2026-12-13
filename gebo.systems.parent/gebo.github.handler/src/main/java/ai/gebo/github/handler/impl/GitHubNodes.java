/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.net.URLConnection;
import java.time.OffsetDateTime;
import java.util.Date;

import ai.gebo.github.client.graphql.GitHubDiscussion;
import ai.gebo.github.client.model.Job;
import ai.gebo.github.client.model.ProjectsV2;
import ai.gebo.github.client.model.Release;
import ai.gebo.github.client.model.ReleaseAsset;
import ai.gebo.github.client.model.Workflow;
import ai.gebo.github.client.model.WorkflowRun;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.github.handler.model.GitHubSection;

/**
 * Builds the nodes of the GitHub tree. The document codes are unique in their
 * folder and stable: an issue is issue-&lt;number&gt;.md whatever its title.
 */
final class GitHubNodes {
	static final String MARKDOWN = "text/markdown";
	static final String TEXT = "text/plain";

	private GitHubNodes() {
	}

	private static GitHubNativePositionObject node(GitHubPathNodeType type, String id, String code, String name,
			String url, String owner, String repository) {
		GitHubNativePositionObject node = new GitHubNativePositionObject();
		node.setType(type);
		node.setId(id);
		node.setCode(code);
		node.setName(name);
		node.setUrl(url);
		node.meta(GitHubNativePositionObject.GITHUB_OWNER, owner);
		node.meta(GitHubNativePositionObject.GITHUB_REPOSITORY, repository);
		return node;
	}

	static Date toDate(OffsetDateTime time) {
		return time != null ? Date.from(time.toInstant()) : null;
	}

	static String label(String prefix, Integer number, String title) {
		return GitHubNavigationUtil.sanitizeName(prefix + "#" + number + (title != null ? " " + title : ""));
	}

	/** The last segment of a repository path. */
	static String fileName(String path) {
		int idx = path.lastIndexOf('/');
		return idx < 0 ? path : path.substring(idx + 1);
	}

	static GitHubNativePositionObject owner(String login, String name, String url) {
		return node(GitHubPathNodeType.OWNER, login, "owner-" + login, name != null ? name : login, url, login, null);
	}

	static GitHubNativePositionObject repository(String owner, GitHubRepositoryInfo repository) {
		GitHubNativePositionObject node = node(GitHubPathNodeType.REPOSITORY, repository.name(), repository.name(),
				repository.name(), repository.htmlUrl(), owner, repository.name());
		node.setResourceModificationTime(repository.updatedAt());
		return node;
	}

	static GitHubNativePositionObject section(String owner, String repository, GitHubSection section, String url) {
		return node(GitHubPathNodeType.SECTION, section.name(), section.name().toLowerCase(), section.getLabel(), url,
				owner, repository);
	}

	static GitHubNativePositionObject sourceFolder(String owner, String repository, String branch, String path,
			String url) {
		String name = fileName(path);
		return node(GitHubPathNodeType.SOURCE_FOLDER, path, name, name, url, owner, repository)
				.meta(GitHubNativePositionObject.GITHUB_PATH, path).meta(GitHubNativePositionObject.GITHUB_BRANCH, branch);
	}

	static GitHubNativePositionObject sourceFile(String owner, String repository, String branch, String path,
			String url, Long size, Date modified) {
		String name = fileName(path);
		GitHubNativePositionObject node = node(GitHubPathNodeType.SOURCE_FILE, path, name, name, url, owner, repository)
				.meta(GitHubNativePositionObject.GITHUB_PATH, path).meta(GitHubNativePositionObject.GITHUB_BRANCH, branch);
		node.setResourceContentType(URLConnection.guessContentTypeFromName(name));
		node.setResourceFileSize(size);
		node.setResourceModificationTime(modified);
		return node;
	}

	private static GitHubNativePositionObject markdown(GitHubPathNodeType type, Integer number, String code,
			String name, String url, Date modified, String owner, String repository) {
		GitHubNativePositionObject node = node(type, String.valueOf(number), code, name, url, owner, repository)
				.meta(GitHubNativePositionObject.GITHUB_NUMBER, number);
		node.setResourceContentType(MARKDOWN);
		node.setResourceModificationTime(modified);
		return node;
	}

	static GitHubNativePositionObject issue(String owner, String repository, Integer number, String title, String url,
			Date updated) {
		return markdown(GitHubPathNodeType.ISSUE, number, "issue-" + number + ".md", label("", number, title) + ".md",
				url, updated, owner, repository);
	}

	static GitHubNativePositionObject pullRequest(String owner, String repository, Integer number, String title,
			String url, Date updated) {
		return markdown(GitHubPathNodeType.PULL_REQUEST, number, "pull-" + number + ".md",
				label("PR ", number, title) + ".md", url, updated, owner, repository);
	}

	static GitHubNativePositionObject discussion(String owner, String repository, GitHubDiscussion discussion) {
		return markdown(GitHubPathNodeType.DISCUSSION, discussion.number(), "discussion-" + discussion.number() + ".md",
				label("Discussion ", discussion.number(), discussion.title()) + ".md", discussion.url(),
				toDate(discussion.updatedAt()), owner, repository);
	}

	static GitHubNativePositionObject project(String owner, ProjectsV2 project, String url) {
		return markdown(GitHubPathNodeType.PROJECT, project.getNumber(), "project-" + project.getNumber() + ".md",
				label("Project ", project.getNumber(), project.getTitle()) + ".md", url, project.getUpdatedAt(), owner,
				null);
	}

	static String releaseName(Release release) {
		String name = release.getName() != null && !release.getName().isBlank() ? release.getName()
				: release.getTagName();
		return GitHubNavigationUtil.sanitizeName(name != null ? name : "release " + release.getId());
	}

	static Date releaseModified(Release release) {
		return release.getUpdatedAt() != null ? release.getUpdatedAt()
				: release.getPublishedAt() != null ? release.getPublishedAt() : release.getCreatedAt();
	}

	/**
	 * A release: a node to open in the navigation, ingested as a markdown
	 * document (its notes) with childs (its assets).
	 */
	static GitHubNativePositionObject release(String owner, String repository, Release release) {
		GitHubNativePositionObject node = node(GitHubPathNodeType.RELEASE, String.valueOf(release.getId()),
				"release-" + release.getId(), releaseName(release), release.getHtmlUrl(), owner, repository)
				.meta(GitHubNativePositionObject.GITHUB_ID, release.getId());
		node.setDocumentCode("release-" + release.getId() + ".md");
		node.setDocumentName(releaseName(release) + ".md");
		node.setResourceContentType(MARKDOWN);
		node.setResourceModificationTime(releaseModified(release));
		return node;
	}

	static GitHubNativePositionObject releaseContent(String owner, String repository, Release release) {
		GitHubNativePositionObject node = node(GitHubPathNodeType.RELEASE_CONTENT, String.valueOf(release.getId()),
				"release-" + release.getId() + ".md", releaseName(release) + ".md", release.getHtmlUrl(), owner,
				repository).meta(GitHubNativePositionObject.GITHUB_ID, release.getId());
		node.setResourceContentType(MARKDOWN);
		node.setResourceModificationTime(releaseModified(release));
		return node;
	}

	static GitHubNativePositionObject releaseAsset(String owner, String repository, ReleaseAsset asset) {
		GitHubNativePositionObject node = node(GitHubPathNodeType.RELEASE_ASSET, String.valueOf(asset.getId()),
				"asset-" + asset.getId(), GitHubNavigationUtil.sanitizeName(asset.getName()),
				asset.getBrowserDownloadUrl(), owner, repository).meta(GitHubNativePositionObject.GITHUB_ID, asset.getId());
		node.setResourceContentType(asset.getContentType());
		node.setResourceFileSize(asset.getSize() != null ? asset.getSize().longValue() : null);
		node.setResourceModificationTime(asset.getUpdatedAt());
		return node;
	}

	static GitHubNativePositionObject workflow(String owner, String repository, Workflow workflow) {
		return node(GitHubPathNodeType.WORKFLOW, String.valueOf(workflow.getId()), "workflow-" + workflow.getId(),
				GitHubNavigationUtil.sanitizeName(workflow.getName() != null ? workflow.getName() : workflow.getPath()),
				workflow.getHtmlUrl(), owner, repository).meta(GitHubNativePositionObject.GITHUB_ID, workflow.getId());
	}

	static String runName(WorkflowRun run) {
		String title = run.getDisplayTitle() != null ? run.getDisplayTitle() : run.getName();
		return GitHubNavigationUtil.sanitizeName("Run #" + (run.getRunNumber() != null ? run.getRunNumber() : run.getId())
				+ (title != null ? " " + title : ""));
	}

	/**
	 * A workflow run: a node to open in the navigation, ingested as a markdown
	 * document (its summary: event, branch, commit, jobs and steps) with childs
	 * (the logs of its jobs).
	 */
	static GitHubNativePositionObject workflowRun(String owner, String repository, WorkflowRun run) {
		GitHubNativePositionObject node = node(GitHubPathNodeType.WORKFLOW_RUN, String.valueOf(run.getId()),
				"run-" + run.getId(), runName(run), run.getHtmlUrl(), owner, repository)
				.meta(GitHubNativePositionObject.GITHUB_ID, run.getId());
		node.setDocumentCode("run-" + run.getId() + ".md");
		node.setDocumentName(runName(run) + ".md");
		node.setResourceContentType(MARKDOWN);
		node.setResourceModificationTime(run.getUpdatedAt());
		return node;
	}

	static GitHubNativePositionObject runContent(String owner, String repository, WorkflowRun run) {
		GitHubNativePositionObject node = node(GitHubPathNodeType.RUN_CONTENT, String.valueOf(run.getId()),
				"run-" + run.getId() + ".md", runName(run) + ".md", run.getHtmlUrl(), owner, repository)
				.meta(GitHubNativePositionObject.GITHUB_ID, run.getId());
		node.setResourceContentType(MARKDOWN);
		node.setResourceModificationTime(run.getUpdatedAt());
		return node;
	}

	static GitHubNativePositionObject jobLog(String owner, String repository, Job job) {
		GitHubNativePositionObject node = node(GitHubPathNodeType.JOB_LOG, String.valueOf(job.getId()),
				"job-" + job.getId() + ".log",
				GitHubNavigationUtil.sanitizeName("Job " + (job.getName() != null ? job.getName() : job.getId())) + ".log",
				job.getHtmlUrl(), owner, repository).meta(GitHubNativePositionObject.GITHUB_ID, job.getId());
		node.setResourceContentType(TEXT);
		node.setResourceModificationTime(job.getCompletedAt() != null ? job.getCompletedAt() : job.getStartedAt());
		return node;
	}
}
