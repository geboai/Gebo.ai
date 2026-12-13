/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import ai.gebo.github.client.graphql.GitHubActor;
import ai.gebo.github.client.graphql.GitHubDiscussion;
import ai.gebo.github.client.graphql.GitHubDiscussionComment;
import ai.gebo.github.client.model.DiffEntry;
import ai.gebo.github.client.model.Issue;
import ai.gebo.github.client.model.IssueComment;
import ai.gebo.github.client.model.Job;
import ai.gebo.github.client.model.JobSteps;
import ai.gebo.github.client.model.NullableSimpleUser;
import ai.gebo.github.client.model.ProjectsV2;
import ai.gebo.github.client.model.ProjectsV2ItemWithContent;
import ai.gebo.github.client.model.PullRequest;
import ai.gebo.github.client.model.PullRequestReview;
import ai.gebo.github.client.model.PullRequestReviewComment;
import ai.gebo.github.client.model.PullrequestLabels;
import ai.gebo.github.client.model.Release;
import ai.gebo.github.client.model.ReleaseAsset;
import ai.gebo.github.client.model.SimpleUser;
import ai.gebo.github.client.model.WorkflowRun;

/**
 * Renders GitHub items as the markdown documents the knowledge base reads: a
 * header of facts (state, people, dates, link), the body as GitHub holds it
 * (markdown already), then the conversation in order.
 */
final class GitHubMarkdownRenderer {
	private GitHubMarkdownRenderer() {
	}

	private static String date(Date date) {
		return date != null ? date.toInstant().toString() : null;
	}

	private static String date(OffsetDateTime date) {
		return date != null ? date.toInstant().toString() : null;
	}

	private static String user(NullableSimpleUser user) {
		return user != null && user.getLogin() != null ? "@" + user.getLogin() : null;
	}

	private static String user(SimpleUser user) {
		return user != null && user.getLogin() != null ? "@" + user.getLogin() : null;
	}

	private static String user(GitHubActor actor) {
		return actor != null && actor.login() != null ? "@" + actor.login() : "a deleted account";
	}

	private static void fact(StringBuilder md, String name, Object value) {
		if (value != null && !String.valueOf(value).isBlank()) {
			md.append("- ").append(name).append(": ").append(value).append('\n');
		}
	}

	private static void body(StringBuilder md, String heading, String body) {
		md.append("\n## ").append(heading).append("\n\n");
		md.append(body != null && !body.isBlank() ? body.strip() : "_No description._").append('\n');
	}

	private static String users(List<SimpleUser> users) {
		if (users == null || users.isEmpty()) {
			return null;
		}
		List<String> names = new ArrayList<String>();
		for (SimpleUser user : users) {
			names.add(user(user));
		}
		return String.join(", ", names);
	}

	/** A label is a name or an object with a name. */
	static String labels(List<Object> labels) {
		if (labels == null || labels.isEmpty()) {
			return null;
		}
		List<String> names = new ArrayList<String>();
		for (Object label : labels) {
			if (label instanceof Map<?, ?> map) {
				if (map.get("name") != null) {
					names.add(String.valueOf(map.get("name")));
				}
			} else if (label != null) {
				names.add(String.valueOf(label));
			}
		}
		return names.isEmpty() ? null : String.join(", ", names);
	}

	private static void comments(StringBuilder md, List<IssueComment> comments) {
		if (comments == null || comments.isEmpty()) {
			return;
		}
		md.append("\n## Comments\n");
		for (IssueComment comment : comments) {
			md.append("\n### ").append(user(comment.getUser()) != null ? user(comment.getUser()) : "a deleted account")
					.append(" on ").append(date(comment.getCreatedAt())).append("\n\n");
			md.append(comment.getBody() != null ? comment.getBody().strip() : "").append('\n');
		}
	}

	static String renderIssue(String owner, String repository, Issue issue, List<IssueComment> comments) {
		StringBuilder md = new StringBuilder();
		md.append("# Issue #").append(issue.getNumber()).append(": ").append(issue.getTitle()).append("\n\n");
		fact(md, "Repository", owner + "/" + repository);
		fact(md, "State", issue.getState() + (issue.getStateReason() != null ? " (" + issue.getStateReason() + ")" : ""));
		fact(md, "Author", user(issue.getUser()));
		fact(md, "Labels", labels(issue.getLabels()));
		fact(md, "Assignees", users(issue.getAssignees()));
		fact(md, "Milestone", issue.getMilestone() != null ? issue.getMilestone().getTitle() : null);
		fact(md, "Created", date(issue.getCreatedAt()));
		fact(md, "Updated", date(issue.getUpdatedAt()));
		fact(md, "Closed", date(issue.getClosedAt()));
		fact(md, "Closed by", user(issue.getClosedBy()));
		fact(md, "URL", issue.getHtmlUrl());
		body(md, "Description", issue.getBody());
		comments(md, comments);
		return md.toString();
	}

	static String renderPullRequest(String owner, String repository, PullRequest pull, List<DiffEntry> files,
			List<PullRequestReview> reviews, List<PullRequestReviewComment> reviewComments,
			List<IssueComment> comments) {
		StringBuilder md = new StringBuilder();
		md.append("# Pull request #").append(pull.getNumber()).append(": ").append(pull.getTitle()).append("\n\n");
		fact(md, "Repository", owner + "/" + repository);
		fact(md, "State", String.valueOf(pull.getState()) + (Boolean.TRUE.equals(pull.isMerged()) ? ", merged" : "")
				+ (Boolean.TRUE.equals(pull.isDraft()) ? ", draft" : ""));
		fact(md, "Author", user(pull.getUser()));
		fact(md, "Branches", (pull.getHead() != null ? pull.getHead().getLabel() : null) + " into "
				+ (pull.getBase() != null ? pull.getBase().getLabel() : null));
		List<String> labels = new ArrayList<String>();
		if (pull.getLabels() != null) {
			for (PullrequestLabels label : pull.getLabels()) {
				labels.add(label.getName());
			}
		}
		fact(md, "Labels", labels.isEmpty() ? null : String.join(", ", labels));
		fact(md, "Assignees", users(pull.getAssignees()));
		fact(md, "Requested reviewers", users(pull.getRequestedReviewers()));
		fact(md, "Created", date(pull.getCreatedAt()));
		fact(md, "Updated", date(pull.getUpdatedAt()));
		fact(md, "Merged", date(pull.getMergedAt()));
		fact(md, "Merged by", user(pull.getMergedBy()));
		fact(md, "Closed", date(pull.getClosedAt()));
		fact(md, "Changes", pull.getChangedFiles() != null
				? pull.getChangedFiles() + " files, +" + pull.getAdditions() + " -" + pull.getDeletions()
				: null);
		fact(md, "URL", pull.getHtmlUrl());
		body(md, "Description", pull.getBody());
		if (files != null && !files.isEmpty()) {
			md.append("\n## Changed files\n\n");
			for (DiffEntry file : files) {
				md.append("- ").append(file.getFilename()).append(" (").append(file.getStatus()).append(", +")
						.append(file.getAdditions()).append(" -").append(file.getDeletions()).append(")");
				if (file.getPreviousFilename() != null) {
					md.append(", was ").append(file.getPreviousFilename());
				}
				md.append('\n');
			}
		}
		if (reviews != null && !reviews.isEmpty()) {
			md.append("\n## Reviews\n");
			for (PullRequestReview review : reviews) {
				md.append("\n### ").append(user(review.getUser()) != null ? user(review.getUser()) : "a deleted account")
						.append(": ").append(review.getState());
				if (review.getSubmittedAt() != null) {
					md.append(" on ").append(date(review.getSubmittedAt()));
				}
				md.append("\n\n");
				if (review.getBody() != null && !review.getBody().isBlank()) {
					md.append(review.getBody().strip()).append('\n');
				}
			}
		}
		if (reviewComments != null && !reviewComments.isEmpty()) {
			md.append("\n## Review comments\n");
			for (PullRequestReviewComment comment : reviewComments) {
				md.append("\n### ").append(comment.getPath());
				Integer line = comment.getLine() != null ? comment.getLine() : comment.getOriginalLine();
				if (line != null) {
					md.append(" line ").append(line);
				}
				md.append(", ").append(user(comment.getUser()) != null ? user(comment.getUser()) : "a deleted account")
						.append(" on ").append(date(comment.getCreatedAt()))
						.append(comment.getInReplyToId() != null ? " (reply)" : "").append("\n\n");
				md.append(comment.getBody() != null ? comment.getBody().strip() : "").append('\n');
			}
		}
		comments(md, comments);
		return md.toString();
	}

	private static void discussionComment(StringBuilder md, GitHubDiscussionComment comment, String level) {
		md.append('\n').append(level).append(' ').append(user(comment.author())).append(" on ")
				.append(date(comment.createdAt())).append(Boolean.TRUE.equals(comment.isAnswer()) ? " (the answer)" : "")
				.append("\n\n");
		md.append(comment.body() != null ? comment.body().strip() : "").append('\n');
	}

	static String renderDiscussion(String owner, String repository, GitHubDiscussion discussion,
			List<GitHubDiscussionComment> comments) {
		StringBuilder md = new StringBuilder();
		md.append("# Discussion #").append(discussion.number()).append(": ").append(discussion.title()).append("\n\n");
		fact(md, "Repository", owner + "/" + repository);
		fact(md, "Category", discussion.category() != null ? discussion.category().name() : null);
		fact(md, "Author", user(discussion.author()));
		fact(md, "Answered", Boolean.TRUE.equals(discussion.isAnswered()) ? "yes" : null);
		fact(md, "Closed", Boolean.TRUE.equals(discussion.closed()) ? "yes" : null);
		fact(md, "Locked", Boolean.TRUE.equals(discussion.locked()) ? "yes" : null);
		fact(md, "Created", date(discussion.createdAt()));
		fact(md, "Updated", date(discussion.updatedAt()));
		fact(md, "URL", discussion.url());
		body(md, "Description", discussion.body());
		if (comments != null && !comments.isEmpty()) {
			md.append("\n## Comments\n");
			for (GitHubDiscussionComment comment : comments) {
				discussionComment(md, comment, "###");
				if (comment.replies() != null && comment.replies().nodes() != null) {
					for (GitHubDiscussionComment reply : comment.replies().nodes()) {
						discussionComment(md, reply, "####");
					}
				}
			}
		}
		return md.toString();
	}

	static String renderRelease(String owner, String repository, Release release) {
		StringBuilder md = new StringBuilder();
		md.append("# Release ").append(GitHubNodes.releaseName(release)).append("\n\n");
		fact(md, "Repository", owner + "/" + repository);
		fact(md, "Tag", release.getTagName());
		fact(md, "Target", release.getTargetCommitish());
		fact(md, "Author", user(release.getAuthor()));
		fact(md, "Kind", Boolean.TRUE.equals(release.isDraft()) ? "draft"
				: Boolean.TRUE.equals(release.isPrerelease()) ? "pre-release" : "release");
		fact(md, "Created", date(release.getCreatedAt()));
		fact(md, "Published", date(release.getPublishedAt()));
		fact(md, "URL", release.getHtmlUrl());
		body(md, "Release notes", release.getBody());
		if (release.getAssets() != null && !release.getAssets().isEmpty()) {
			md.append("\n## Assets\n\n");
			for (ReleaseAsset asset : release.getAssets()) {
				md.append("- ").append(asset.getName()).append(" (").append(asset.getSize()).append(" bytes, ")
						.append(asset.getDownloadCount()).append(" downloads)\n");
			}
		}
		return md.toString();
	}

	static String renderRun(String owner, String repository, WorkflowRun run, List<Job> jobs) {
		StringBuilder md = new StringBuilder();
		md.append("# ").append(run.getName() != null ? run.getName() : "Workflow").append(" run #")
				.append(run.getRunNumber()).append(": ").append(run.getDisplayTitle()).append("\n\n");
		fact(md, "Repository", owner + "/" + repository);
		fact(md, "Workflow file", run.getPath());
		fact(md, "Event", run.getEvent());
		fact(md, "Branch", run.getHeadBranch());
		fact(md, "Commit", run.getHeadSha());
		fact(md, "Actor", user(run.getActor()));
		fact(md, "Status", run.getStatus());
		fact(md, "Conclusion", run.getConclusion());
		fact(md, "Attempt", run.getRunAttempt());
		fact(md, "Started", date(run.getRunStartedAt()));
		fact(md, "Updated", date(run.getUpdatedAt()));
		fact(md, "URL", run.getHtmlUrl());
		if (jobs != null && !jobs.isEmpty()) {
			md.append("\n## Jobs\n");
			for (Job job : jobs) {
				md.append("\n### ").append(job.getName()).append(": ").append(job.getStatus())
						.append(job.getConclusion() != null ? ", " + job.getConclusion() : "").append("\n\n");
				fact(md, "Started", date(job.getStartedAt()));
				fact(md, "Completed", date(job.getCompletedAt()));
				fact(md, "Runner", job.getRunnerName());
				if (job.getSteps() != null) {
					for (JobSteps step : job.getSteps()) {
						md.append("  ").append(step.getNumber()).append(". ").append(step.getName()).append(": ")
								.append(step.getConclusion() != null ? step.getConclusion() : step.getStatus())
								.append('\n');
					}
				}
			}
		}
		return md.toString();
	}

	/** An item's content: an issue, a pull request or a draft issue, as GitHub sends it. */
	private static String itemTitle(ProjectsV2ItemWithContent item) {
		Map<String, Object> content = item.getContent();
		if (content == null) {
			return "(no content)";
		}
		Object title = content.get("title");
		Object number = content.get("number");
		Object state = content.get("state");
		return (number != null ? "#" + number + " " : "") + (title != null ? title : "(untitled)")
				+ (state != null ? " [" + state + "]" : "");
	}

	static String renderProject(String owner, ProjectsV2 project, List<ProjectsV2ItemWithContent> items,
			String url) {
		StringBuilder md = new StringBuilder();
		md.append("# Project #").append(project.getNumber()).append(": ").append(project.getTitle()).append("\n\n");
		fact(md, "Owner", owner);
		fact(md, "Summary", project.getShortDescription());
		fact(md, "State", project.getState());
		fact(md, "Public", project.isPublic());
		fact(md, "Created by", user(project.getCreator()));
		fact(md, "Created", date(project.getCreatedAt()));
		fact(md, "Updated", date(project.getUpdatedAt()));
		fact(md, "Closed", date(project.getClosedAt()));
		fact(md, "URL", url);
		body(md, "Description", project.getDescription());
		if (items != null && !items.isEmpty()) {
			md.append("\n## Items\n");
			for (ProjectsV2ItemWithContent item : items) {
				md.append("\n### ").append(item.getContentType()).append(' ').append(itemTitle(item)).append("\n\n");
				Map<String, Object> content = item.getContent();
				if (content != null) {
					fact(md, "URL", content.get("html_url"));
				}
				fact(md, "Archived", date(item.getArchivedAt()));
				fact(md, "Updated", date(item.getUpdatedAt()));
				if (item.getFields() != null) {
					for (Map<String, Object> field : item.getFields()) {
						Object name = field.get("name");
						Object value = field.get("value");
						if (name != null && value != null) {
							fact(md, String.valueOf(name), value instanceof Map<?, ?> map && map.get("name") != null
									? map.get("name")
									: value);
						}
					}
				}
			}
		}
		return md.toString();
	}
}
