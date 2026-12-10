/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.redmine.handler.impl;

import java.io.IOException;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientResponseException;

import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.redmine.client.model.Attachment;
import ai.gebo.redmine.client.model.GetIssues200Response;
import ai.gebo.redmine.client.model.GetProjects200Response;
import ai.gebo.redmine.client.model.IdName;
import ai.gebo.redmine.client.model.Issue;
import ai.gebo.redmine.client.model.IssueChild;
import ai.gebo.redmine.client.model.IssueJournalsInner;
import ai.gebo.redmine.client.model.IssueSummary;
import ai.gebo.redmine.client.model.Project;
import ai.gebo.redmine.client.model.ProjectSummary;
import ai.gebo.redmine.client.model.RedmineFile;
import ai.gebo.redmine.client.model.WikiPage;
import ai.gebo.redmine.client.model.WikiPageSummary;
import ai.gebo.redmine.handler.model.RedmineNativePositionObject;
import ai.gebo.redmine.handler.model.RedminePathComponent;
import ai.gebo.redmine.handler.model.RedminePathNodeType;
import ai.gebo.redmine.handler.model.RedmineSection;

/**
 * The Redmine virtual filesystem over one connection: the projects (roots),
 * the nodes a path step addresses and the children of a node. Browsing,
 * ingestion and search read Redmine only through it, so they see the same
 * tree. It caches what one job or one browsing call reads more than once.
 * <p>
 * A sub-issue can belong to another project than its parent issue, a subproject
 * included. Its nodes carry its own project. An ingestion reads it once: under
 * its parent when its own project is in the data source, else at the top level
 * of its own project when that is selected and its parent's project is not.
 * Browsing has no data source and shows it in both places.
 * </p>
 */
public class RedmineRemoteTree {
	private static final Logger LOGGER = LoggerFactory.getLogger(RedmineRemoteTree.class);
	/** The largest page the Redmine REST API returns. */
	static final int REDMINE_PAGE_SIZE = 100;
	static final List<String> ISSUE_CONTENT_INCLUDES = List.of("journals", "attachments", "children", "relations");
	/** The journals tell the issue's private notes, documents of their own. */
	static final List<String> ISSUE_CHILDREN_INCLUDES = List.of("attachments", "children", "journals");
	static final List<String> PRIVATE_NOTE_INCLUDES = List.of("journals");
	static final List<String> WIKI_INCLUDES = List.of("attachments");
	private final RedmineConnection connection;
	private final Map<String, List<String>> projectModules = new HashMap<String, List<String>>();
	private final Map<String, List<WikiPageSummary>> wikiPages = new HashMap<String, List<WikiPageSummary>>();
	/** The numeric id of each project read, by the identifier or id it was read with. */
	private final Map<String, Integer> projectNumericIds = new HashMap<String, Integer>();
	/** The identifier of each project read, by its numeric id. */
	private final Map<Integer, String> projectIdentifiers = new HashMap<Integer, String>();
	/**
	 * The projects of the data source the tree is read for, as its roots name them
	 * (identifier or numeric id); null while browsing.
	 */
	private final Set<String> dataSourceProjects;
	/**
	 * The projects whose issues the crawl walks (the whole project or its Issues
	 * section selected), and the issues selected themselves: what reaches a parent
	 * issue, so that its sub-issue of another project is read under it.
	 */
	private final Set<String> issuesWalkedProjects = new HashSet<String>();
	private final Set<String> selectedIssues = new HashSet<String>();
	private boolean identityChecked = false;

	public RedmineRemoteTree(RedmineConnection connection) {
		this(connection, null);
	}

	/**
	 * The tree an ingestion reads: its data source is every project one of the
	 * selected references is rooted at, whatever part of it is selected; null
	 * (browsing) shows every sub-issue.
	 */
	public RedmineRemoteTree(RedmineConnection connection, List<VFilesystemReference> selection) {
		this.connection = connection;
		if (selection == null) {
			this.dataSourceProjects = null;
		} else {
			this.dataSourceProjects = new HashSet<String>();
			for (VFilesystemReference reference : selection) {
				try {
					if (reference != null) {
						String project = RedmineNavigationUtil.projectIdOf(reference.root);
						dataSourceProjects.add(project);
						List<RedminePathComponent> steps = RedmineNavigationUtil
								.parsePath(reference.path != null ? reference.path.absolutePath : null);
						RedminePathComponent last = steps.isEmpty() ? null : steps.get(steps.size() - 1);
						if (last == null || (steps.size() == 1 && last.type == RedminePathNodeType.SECTION
								&& RedmineSection.ISSUES.name().equals(last.id))) {
							issuesWalkedProjects.add(project);
						} else if (last.type == RedminePathNodeType.ISSUE) {
							selectedIssues.add(last.id);
						}
					}
				} catch (IllegalArgumentException e) {
					// a reference with no project fails on its own when it is read
				}
			}
			LOGGER.debug("Redmine data source projects: {}", dataSourceProjects);
		}
	}

	public RedmineConnection getConnection() {
		return connection;
	}

	public String getBaseUri() {
		return connection.getBaseUri();
	}

	/**
	 * Redmine reads refused or missing credentials as the anonymous user: its lists
	 * (projects, issues, search, the contents of a public project) then answer 200
	 * with what anonymous may see, usually nothing, so a revoked key or a changed
	 * password would look like an empty Redmine and an ingestion would drop every
	 * document it had read. The account is asked for once per tree before the first
	 * read: a refused identity fails with the 401 of /my/account.json instead.
	 */
	public synchronized void requireIdentity() {
		if (identityChecked) {
			return;
		}
		LOGGER.debug("Checking the Redmine identity on {}", connection.getBaseUri());
		connection.myAccount().getMyAccount(RedmineConnection.JSON, null);
		identityChecked = true;
		LOGGER.debug("Redmine identity on {} accepted", connection.getBaseUri());
	}

	public static boolean isNotFound(Throwable th) {
		return th instanceof RestClientResponseException e && e.getStatusCode().value() == 404;
	}

	/**
	 * Every project the account can see, paged to the end.
	 */
	public List<ProjectSummary> listProjects() {
		requireIdentity();
		List<ProjectSummary> projects = new ArrayList<ProjectSummary>();
		int offset = 0;
		while (true) {
			GetProjects200Response page = connection.projects().getProjects(RedmineConnection.JSON, offset,
					REDMINE_PAGE_SIZE, null, null, null, null, null, null, null, null, null, null, null, null, null,
					null, null, null, null, null, null);
			List<ProjectSummary> items = page != null && page.getProjects() != null ? page.getProjects() : List.of();
			projects.addAll(items);
			offset += items.size();
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Redmine projects page read: {} items, {} of {}", items.size(), offset,
						page != null ? page.getTotalCount() : null);
			}
			if (items.isEmpty() || page.getTotalCount() == null || offset >= page.getTotalCount()) {
				break;
			}
		}
		return projects;
	}

	/**
	 * The project node, remembering which Redmine modules the project enables.
	 */
	public RedmineNativePositionObject project(String projectId) {
		requireIdentity();
		Project project = connection.projects().getProject(RedmineConnection.JSON, projectId, null,
				List.of("enabled_modules")).getProject();
		List<String> modules = new ArrayList<String>();
		if (project.getEnabledModules() != null) {
			for (IdName module : project.getEnabledModules()) {
				modules.add(module.getName());
			}
		}
		projectModules.put(projectId, modules);
		String identifier = project.getIdentifier() != null ? project.getIdentifier() : projectId;
		if (project.getId() != null) {
			projectNumericIds.put(projectId, project.getId());
			projectNumericIds.put(identifier, project.getId());
			projectIdentifiers.put(project.getId(), identifier);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Redmine project {} ({}) enables {}", projectId, project.getName(), modules);
		}
		return RedmineNodes.project(getBaseUri(), identifier, project.getName());
	}

	/**
	 * The identifier of the project an issue tells by id and name: the given
	 * project when it is that one, else read once per tree.
	 */
	String projectIdentifier(IdName project, String projectId) {
		if (project == null || project.getId() == null || project.getId().equals(projectNumericIds.get(projectId))) {
			return projectId;
		}
		String identifier = projectIdentifiers.get(project.getId());
		return identifier != null ? identifier : project(String.valueOf(project.getId())).getId();
	}

	/**
	 * Whether a project is in the data source the tree is read for; while browsing
	 * every project is.
	 */
	private boolean inDataSource(IdName project, String identifier) {
		return dataSourceProjects == null || dataSourceProjects.contains(identifier)
				|| (project != null && project.getId() != null
						&& dataSourceProjects.contains(String.valueOf(project.getId())));
	}

	public Issue issue(Integer issueId, List<String> includes) {
		return connection.issues().getIssue(RedmineConnection.JSON, issueId, null, includes).getIssue();
	}

	public WikiPage wikiPage(String projectId, String title, List<String> includes) {
		return connection.wiki().getWikiPage(RedmineConnection.JSON, projectId, title, null, includes, null)
				.getWikiPage();
	}

	public Attachment attachment(Integer attachmentId) {
		return connection.attachments().getAttachment(RedmineConnection.JSON, attachmentId, null).getAttachment();
	}

	public InputStream download(Integer attachmentId) throws IOException {
		return connection.downloadAttachment(attachmentId);
	}

	/**
	 * The node a path step addresses, read from Redmine.
	 */
	public RedmineNativePositionObject node(String projectId, RedminePathComponent step) {
		return node(projectId, null, step);
	}

	/**
	 * The node a path step addresses, read from Redmine; a private note step needs
	 * the issue step it is under as its parent, and gives null when the issue has
	 * no such private note any more.
	 */
	public RedmineNativePositionObject node(String projectId, RedminePathComponent parent,
			RedminePathComponent step) {
		String base = getBaseUri();
		switch (step.type) {
		case PROJECT:
			return project(step.id);
		case SECTION:
			return RedmineNodes.section(base, projectId, RedmineSection.valueOf(step.id));
		case ISSUE: {
			Issue issue = issue(Integer.valueOf(step.id), null);
			return RedmineNodes.issue(base, projectIdentifier(issue.getProject(), projectId), issue.getId(),
					issue.getSubject(), issue.getUpdatedOn());
		}
		case ISSUE_CONTENT: {
			Issue issue = issue(Integer.valueOf(step.id), null);
			return RedmineNodes.issueContent(base, projectId, issue.getId(), issue.getSubject(), issue.getUpdatedOn());
		}
		case WIKI_PAGE: {
			WikiPage page = wikiPage(projectId, step.id, null);
			return RedmineNodes.wikiPage(base, projectId, page.getTitle(), page.getUpdatedOn());
		}
		case WIKI_CONTENT: {
			WikiPage page = wikiPage(projectId, step.id, null);
			return RedmineNodes.wikiContent(base, projectId, page.getTitle(), page.getUpdatedOn());
		}
		case ATTACHMENT:
			return RedmineNodes.attachment(base, projectId, attachment(Integer.valueOf(step.id)));
		case FILE: {
			Attachment file = attachment(Integer.valueOf(step.id));
			return RedmineNodes.fileNode(RedminePathNodeType.FILE, base, projectId, file.getId(), file.getFilename(),
					file.getContentType(), file.getFilesize(), file.getCreatedOn());
		}
		case PRIVATE_NOTE: {
			if (parent == null || parent.type != RedminePathNodeType.ISSUE) {
				throw new IllegalArgumentException("The Redmine private note " + step + " is not under its issue");
			}
			Issue issue = issue(Integer.valueOf(parent.id), PRIVATE_NOTE_INCLUDES);
			IssueJournalsInner journal = RedmineNodes.privateNote(issue, Integer.valueOf(step.id));
			return journal != null ? RedmineNodes.privateNote(base, projectId, issue.getId(), journal) : null;
		}
		default:
			throw new IllegalArgumentException("Unknown Redmine path step " + step);
		}
	}

	/**
	 * The children of a node: a project holds its enabled sections; the Issues
	 * section its top level issues (sub-issues are under their parents) and the
	 * sub-issues of another project's issues that are not read there; an issue its
	 * content, attachments, private notes and sub-issues (another project's only
	 * when that project is in the data source), all of its own project; the Wiki
	 * section its top level pages; a page its content, attachments and child
	 * pages; the Files section its files. Contents and files have no children.
	 */
	public List<RedmineNativePositionObject> children(String projectId, RedminePathNodeType type, String id) {
		requireIdentity();
		String base = getBaseUri();
		List<RedmineNativePositionObject> children = new ArrayList<RedmineNativePositionObject>();
		switch (type) {
		case PROJECT: {
			List<String> modules = projectModules.get(projectId);
			if (modules == null) {
				project(projectId);
				modules = projectModules.get(projectId);
			}
			for (RedmineSection section : RedmineSection.values()) {
				if (modules.contains(section.getRedmineModule())) {
					children.add(RedmineNodes.section(base, projectId, section));
				}
			}
		}
			break;
		case SECTION:
			switch (RedmineSection.valueOf(id)) {
			case ISSUES: {
				List<IssueSummary> topLevel = topLevelIssues(projectId);
				for (IssueSummary issue : topLevel) {
					children.add(RedmineNodes.issue(base, projectId, issue.getId(), issue.getSubject(),
							issue.getUpdatedOn()));
				}
				for (IssueSummary issue : crossProjectSubIssues(projectId, topLevel)) {
					children.add(RedmineNodes.issue(base, projectId, issue.getId(), issue.getSubject(),
							issue.getUpdatedOn()));
				}
			}
				break;
			case WIKI:
				for (WikiPageSummary page : wikiPages(projectId)) {
					if (page.getParent() == null || page.getParent().getTitle() == null) {
						children.add(RedmineNodes.wikiPage(base, projectId, page.getTitle(), page.getUpdatedOn()));
					}
				}
				break;
			case FILES: {
				List<RedmineFile> files = connection.files().getFiles(RedmineConnection.JSON, projectId, null, null)
						.getFiles();
				if (files != null) {
					for (RedmineFile file : files) {
						children.add(RedmineNodes.file(base, projectId, file));
					}
				}
			}
				break;
			}
			break;
		case ISSUE: {
			Issue issue = issue(Integer.valueOf(id), ISSUE_CHILDREN_INCLUDES);
			// listed under another project's issue, a sub-issue keeps its own project
			String issueProjectId = projectIdentifier(issue.getProject(), projectId);
			children.add(RedmineNodes.issueContent(base, issueProjectId, issue.getId(), issue.getSubject(),
					issue.getUpdatedOn()));
			if (issue.getAttachments() != null) {
				for (Attachment attachment : issue.getAttachments()) {
					children.add(RedmineNodes.attachment(base, issueProjectId, attachment));
				}
			}
			if (issue.getJournals() != null) {
				for (IssueJournalsInner journal : issue.getJournals()) {
					if (RedmineNodes.isPrivateNote(journal)) {
						children.add(RedmineNodes.privateNote(base, issueProjectId, issue.getId(), journal));
					}
				}
			}
			if (issue.getChildren() != null && !issue.getChildren().isEmpty()) {
				// the children include tells no project nor last update: the sub-issues query
				// does
				Map<Integer, IssueSummary> childSummaries = new HashMap<Integer, IssueSummary>();
				for (IssueSummary child : subIssues(issue.getId())) {
					childSummaries.put(child.getId(), child);
				}
				for (IssueChild child : issue.getChildren()) {
					IssueSummary childSummary = childSummaries.get(child.getId());
					IdName childProject = childSummary != null ? childSummary.getProject() : null;
					OffsetDateTime childUpdatedOn = childSummary != null ? childSummary.getUpdatedOn() : null;
					if (childProject == null || childProject.getId() == null || issue.getProject() == null
							|| childProject.getId().equals(issue.getProject().getId())) {
						children.add(RedmineNodes.issue(base, issueProjectId, child.getId(), child.getSubject(),
								childUpdatedOn));
						continue;
					}
					String childProjectId = projectIdentifier(childProject, issueProjectId);
					if (inDataSource(childProject, childProjectId)) {
						children.add(RedmineNodes.issue(base, childProjectId, child.getId(), child.getSubject(),
								childUpdatedOn));
					} else if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Redmine sub-issue #{} of project {} is not under #{}: its project is not in the"
								+ " data source", child.getId(), childProjectId, issue.getId());
					}
				}
			}
		}
			break;
		case WIKI_PAGE: {
			WikiPage page = wikiPage(projectId, id, WIKI_INCLUDES);
			children.add(RedmineNodes.wikiContent(base, projectId, page.getTitle(), page.getUpdatedOn()));
			if (page.getAttachments() != null) {
				for (Attachment attachment : page.getAttachments()) {
					children.add(RedmineNodes.attachment(base, projectId, attachment));
				}
			}
			for (WikiPageSummary child : wikiPages(projectId)) {
				if (child.getParent() != null && page.getTitle().equals(child.getParent().getTitle())) {
					children.add(RedmineNodes.wikiPage(base, projectId, child.getTitle(), child.getUpdatedOn()));
				}
			}
		}
			break;
		default:
			break;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Redmine {} {} of project {} has {} children", type, id, projectId, children.size());
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Redmine {} {} children: {}", type, id, children);
		}
		return children;
	}

	/**
	 * The open and closed issues of the project itself (not of its subprojects,
	 * which are roots of their own) that have no parent issue, paged to the end.
	 */
	public List<IssueSummary> topLevelIssues(String projectId) {
		requireIdentity();
		List<IssueSummary> issues = new ArrayList<IssueSummary>();
		int offset = 0;
		while (true) {
			GetIssues200Response page = RedmineIssuesQuery.forProject(projectId).subprojects("!*").status("*")
					.parent("!*").sort("id").execute(connection, offset, REDMINE_PAGE_SIZE);
			List<IssueSummary> items = page != null && page.getIssues() != null ? page.getIssues() : List.of();
			issues.addAll(items);
			offset += items.size();
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Redmine issues page of project {} read: {} items, {} of {}", projectId, items.size(),
						offset, page != null ? page.getTotalCount() : null);
			}
			if (items.isEmpty() || page.getTotalCount() == null || offset >= page.getTotalCount()) {
				break;
			}
		}
		return issues;
	}

	/**
	 * The open and closed issues of the project itself whose parent issue is not
	 * one of its own (another project's, or one the account cannot see). An
	 * ingestion lists each at the top level unless its parent's project is in the
	 * data source too (it is then under its parent there): its parent is read once,
	 * for its project. Browsing lists every one, so its own project shows it too.
	 */
	List<IssueSummary> crossProjectSubIssues(String projectId, List<IssueSummary> topLevel) {
		List<IssueSummary> subIssues = issues(
				RedmineIssuesQuery.forProject(projectId).subprojects("!*").status("*").parent("*").sort("id"));
		Set<Integer> own = new HashSet<Integer>();
		for (IssueSummary issue : topLevel) {
			own.add(issue.getId());
		}
		for (IssueSummary issue : subIssues) {
			own.add(issue.getId());
		}
		Map<Integer, Boolean> underParent = new HashMap<Integer, Boolean>();
		List<IssueSummary> listed = new ArrayList<IssueSummary>();
		for (IssueSummary issue : subIssues) {
			Integer parentId = issue.getParent() != null ? issue.getParent().getId() : null;
			if (parentId == null || own.contains(parentId)) {
				continue;
			}
			if (dataSourceProjects != null) {
				Boolean read = underParent.get(parentId);
				if (read == null) {
					read = parentWalked(parentId, projectId);
					underParent.put(parentId, read);
				}
				if (read) {
					LOGGER.debug("Redmine issue #{} of project {} is read under its parent #{}", issue.getId(),
							projectId, parentId);
					continue;
				}
			}
			listed.add(issue);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Redmine project {} lists {} of its {} sub-issues at its top level", projectId, listed.size(),
					subIssues.size());
		}
		return listed;
	}

	/**
	 * Whether the crawl reaches a parent issue, so that its sub-issue is read under
	 * it: the parent selected itself, or its project's issues walked (the whole
	 * project or its Issues section selected). Another part of the parent's project
	 * (its Wiki, another issue) does not reach it. A parent the account cannot read
	 * is never listed, so its sub-issue is not under it.
	 */
	private boolean parentWalked(Integer parentId, String projectId) {
		if (selectedIssues.contains(String.valueOf(parentId))) {
			return true;
		}
		Issue parent;
		try {
			parent = issue(parentId, null);
		} catch (RestClientResponseException e) {
			if (isNotFound(e) || e.getStatusCode().value() == 403) {
				LOGGER.debug("The Redmine parent issue #{} cannot be read", parentId);
				return false;
			}
			throw e;
		}
		if (parent == null || parent.getProject() == null) {
			return false;
		}
		String parentProject = projectIdentifier(parent.getProject(), projectId);
		return issuesWalkedProjects.contains(parentProject) || (parent.getProject().getId() != null
				&& issuesWalkedProjects.contains(String.valueOf(parent.getProject().getId())));
	}

	/**
	 * The open and closed sub-issues of an issue, of any project, paged to the end.
	 */
	List<IssueSummary> subIssues(Integer issueId) {
		return issues(RedmineIssuesQuery.anyProject().status("*").parent(String.valueOf(issueId)).sort("id"));
	}

	private List<IssueSummary> issues(RedmineIssuesQuery query) {
		requireIdentity();
		List<IssueSummary> issues = new ArrayList<IssueSummary>();
		int offset = 0;
		while (true) {
			GetIssues200Response page = query.execute(connection, offset, REDMINE_PAGE_SIZE);
			List<IssueSummary> items = page != null && page.getIssues() != null ? page.getIssues() : List.of();
			issues.addAll(items);
			offset += items.size();
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Redmine issues page of {} read: {} items, {} of {}", query, items.size(), offset,
						page != null ? page.getTotalCount() : null);
			}
			if (items.isEmpty() || page.getTotalCount() == null || offset >= page.getTotalCount()) {
				break;
			}
		}
		return issues;
	}

	private List<WikiPageSummary> wikiPages(String projectId) {
		List<WikiPageSummary> pages = wikiPages.get(projectId);
		if (pages == null) {
			try {
				pages = connection.wiki().getWikiPages(RedmineConnection.JSON, projectId, null).getWikiPages();
			} catch (RestClientResponseException e) {
				if (!isNotFound(e)) {
					throw e;
				}
				// a project with the wiki module enabled but no page yet answers 404
				LOGGER.debug("The project {} has no wiki page", projectId);
			}
			if (pages == null) {
				pages = List.of();
			}
			wikiPages.put(projectId, pages);
		}
		return pages;
	}
}
