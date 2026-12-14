/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import org.eclipse.jgit.api.errors.GitAPIException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.git.support.GitSyncResult;
import ai.gebo.github.client.graphql.GitHubDiscussion;
import ai.gebo.github.client.graphql.GitHubDiscussionComment;
import ai.gebo.github.client.graphql.GitHubGraphQlException;
import ai.gebo.github.client.model.ContentTree;
import ai.gebo.github.client.model.ContenttreeEntries;
import ai.gebo.github.client.model.DiffEntry;
import ai.gebo.github.client.model.FullRepository;
import ai.gebo.github.client.model.AllOfinlineResponse200RepositoriesItems;
import ai.gebo.github.client.model.InlineResponse200;
import ai.gebo.github.client.model.InlineResponse20052;
import ai.gebo.github.client.model.Issue;
import ai.gebo.github.client.model.IssueComment;
import ai.gebo.github.client.model.Job;
import ai.gebo.github.client.model.MinimalRepository;
import ai.gebo.github.client.model.OrganizationSimple;
import ai.gebo.github.client.model.ProjectsV2;
import ai.gebo.github.client.model.ProjectsV2ItemWithContent;
import ai.gebo.github.client.model.PullRequest;
import ai.gebo.github.client.model.PullRequestReview;
import ai.gebo.github.client.model.PullRequestReviewComment;
import ai.gebo.github.client.model.PullRequestSimple;
import ai.gebo.github.client.model.Release;
import ai.gebo.github.client.model.ReleaseAsset;
import ai.gebo.github.client.model.Repository;
import ai.gebo.github.client.model.Workflow;
import ai.gebo.github.client.model.WorkflowRun;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.github.handler.model.GitHubSection;

/**
 * The GitHub virtual filesystem over one connection: the owners (roots), the
 * nodes a path step addresses and the children of a node. Browsing, ingestion
 * and streaming read GitHub only through it, so they see the same tree. It
 * caches what one job or one browsing call reads more than once.
 * <p>
 * The sources of a repository are read from a local git copy when the tree
 * has {@link GitHubLocalSources} (an ingestion), from the contents API when
 * it has none (browsing): both name a file by its path from the repository
 * root. Symbolic links are never followed nor read, and a path cannot leave
 * its repository's copy.
 * </p>
 */
public class GitHubRemoteTree {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubRemoteTree.class);
	/** The largest page the GitHub REST API returns. */
	static final int PAGE_SIZE = 100;
	private static final String GIT_FOLDER = ".git";
	private final GitHubConnection connection;
	private final List<String> declaredOwners;
	/** The roots are the listed owners only: a system reading the one owner of its address. */
	private boolean listedOwnersOnly = false;
	private final GitHubLocalSources sources;
	private String login = null;
	private InlineResponse20052 me = null;
	private final Map<String, InlineResponse20052> accounts = new HashMap<String, InlineResponse20052>();
	private final Map<String, GitHubRepositoryInfo> repositories = new HashMap<String, GitHubRepositoryInfo>();
	private final Map<String, Boolean> projectsAvailable = new HashMap<String, Boolean>();
	/** The organizations of the token's account listed by {@link #owners()}, by lower case login. */
	private final Set<String> listedOrganizations = new HashSet<String>();
	/**
	 * With an installation token: the repositories the installation reaches, by
	 * owner (lower case), in the order GitHub lists them; null until read.
	 */
	private Map<String, List<GitHubRepositoryInfo>> installationRepositories = null;
	/** With an installation token: the owners' logins as GitHub writes them, by lower case. */
	private final Map<String, String> installationOwners = new LinkedHashMap<String, String>();

	/** A browsing tree: sources from the contents API. */
	public GitHubRemoteTree(GitHubConnection connection, List<String> declaredOwners) {
		this(connection, declaredOwners, null);
	}

	/** An ingestion tree when sources is given: sources from local git copies. */
	public GitHubRemoteTree(GitHubConnection connection, List<String> declaredOwners, GitHubLocalSources sources) {
		this.connection = connection;
		this.declaredOwners = declaredOwners != null ? declaredOwners : List.of();
		this.sources = sources;
	}

	/**
	 * Whether the roots are the listed owners only, not also the account of the
	 * token and its organizations: a system reading the one owner of its address.
	 */
	public GitHubRemoteTree listedOwnersOnly(boolean only) {
		this.listedOwnersOnly = only;
		return this;
	}

	public GitHubConnection getConnection() {
		return connection;
	}

	public String getBaseUri() {
		return connection.getBaseUri();
	}

	public GitHubLocalSources getSources() {
		return sources;
	}

	/**
	 * Whether a failure says the item is not there (any more): 404 or 410 from
	 * the REST API or a download, an unresolved node from GraphQL.
	 */
	public static boolean isNotFound(Throwable th) {
		if (th instanceof RestClientResponseException e) {
			int status = e.getStatusCode().value();
			return status == 404 || status == 410;
		}
		if (th instanceof GitHubDownloadException e) {
			return e.getStatus() == 404 || e.getStatus() == 410;
		}
		if (th instanceof GitHubGraphQlException e && e.getErrors() != null) {
			for (String error : e.getErrors()) {
				if (error != null && error.startsWith("Could not resolve to")) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * The account of the token, read once per tree before the first read: a
	 * refused token fails here with its 401 instead of reading as an empty
	 * GitHub. An installation token has no account: the repositories the
	 * installation reaches are read instead, and null is returned. Public
	 * access has no account either: null.
	 */
	/**
	 * Refuses, with public access, what GitHub gives a signed-in caller only. An
	 * error and not a missing item: what was read with a token before is kept.
	 */
	void requireToken(String what) {
		if (connection.isAnonymous()) {
			throw new IllegalArgumentException(
					what + " cannot be read with public access: GitHub gives them only with a token");
		}
	}

	public synchronized String requireIdentity() {
		if (connection.isAnonymous()) {
			return null;
		}
		if (connection.isInstallation()) {
			requireInstallationRepositories();
			return null;
		}
		if (login == null) {
			LOGGER.debug("Checking the GitHub identity on {}", connection.getBaseUri());
			me = connection.users().usersGetAuthenticated();
			login = me.getLogin();
			accounts.put(login.toLowerCase(), me);
			LOGGER.debug("GitHub identity on {}: {}", connection.getBaseUri(), login);
		}
		return login;
	}

	/** The owner's account (a user or an organization). */
	public synchronized InlineResponse20052 account(String owner) {
		requireIdentity();
		InlineResponse20052 account = accounts.get(owner.toLowerCase());
		if (account == null) {
			account = connection.users().usersGetByUsername(owner);
			accounts.put(owner.toLowerCase(), account);
		}
		return account;
	}

	public boolean isOrganization(String owner) {
		return "Organization".equalsIgnoreCase(account(owner).getType());
	}

	private boolean isMe(String owner) {
		String identity = requireIdentity();
		return identity != null && owner.equalsIgnoreCase(identity);
	}

	/**
	 * The repositories an installation token reaches (GET
	 * /installation/repositories, every page), grouped by owner; read once per
	 * tree.
	 */
	private synchronized Map<String, List<GitHubRepositoryInfo>> requireInstallationRepositories() {
		if (installationRepositories == null) {
			LOGGER.debug("Reading the repositories of the GitHub App installation on {}", connection.getBaseUri());
			Map<String, List<GitHubRepositoryInfo>> byOwner = new LinkedHashMap<String, List<GitHubRepositoryInfo>>();
			for (AllOfinlineResponse200RepositoriesItems r : pages(page -> {
				InlineResponse200 response = connection.apps().appsListReposAccessibleToInstallation(PAGE_SIZE, page);
				return response != null ? response.getRepositories() : null;
			})) {
				if (r.getOwner() == null || r.getOwner().getLogin() == null) {
					continue;
				}
				String ownerLogin = r.getOwner().getLogin();
				installationOwners.putIfAbsent(ownerLogin.toLowerCase(), ownerLogin);
				byOwner.computeIfAbsent(ownerLogin.toLowerCase(), k -> new ArrayList<GitHubRepositoryInfo>())
						.add(info(r));
			}
			installationRepositories = byOwner;
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The GitHub App installation on {} reaches the owners {}", connection.getBaseUri(),
						installationOwners.values());
			}
		}
		return installationRepositories;
	}

	/** Every page of a numbered listing, to the last one (shorter than a full page). */
	static <T> List<T> pages(IntFunction<List<T>> page) {
		List<T> all = new ArrayList<T>();
		for (int number = 1;; number++) {
			List<T> items = page.apply(number);
			if (items == null || items.isEmpty()) {
				break;
			}
			all.addAll(items);
			if (items.size() < PAGE_SIZE) {
				break;
			}
		}
		return all;
	}

	/** The cursor of the next page a Link header names, null on the last page. */
	static String nextAfter(HttpHeaders headers) {
		List<String> links = headers != null ? headers.get(HttpHeaders.LINK) : null;
		if (links == null) {
			return null;
		}
		for (String header : links) {
			for (String link : header.split(",")) {
				String[] parts = link.split(";");
				if (parts.length > 1 && link.contains("rel=\"next\"")) {
					String url = parts[0].trim();
					if (url.startsWith("<") && url.endsWith(">")) {
						url = url.substring(1, url.length() - 1);
					}
					return UriComponentsBuilder.fromUriString(url).build().getQueryParams().getFirst("after");
				}
			}
		}
		return null;
	}

	/**
	 * The roots: the account of the token, the organizations it belongs to and
	 * the owners the system declares, each once.
	 */
	public List<GitHubNativePositionObject> owners() {
		requireIdentity();
		List<GitHubNativePositionObject> owners = new ArrayList<GitHubNativePositionObject>();
		Set<String> seen = new HashSet<String>();
		if (listedOwnersOnly) {
			LOGGER.debug("GitHub roots on {}: the listed owners {} only", connection.getBaseUri(), declaredOwners);
		} else if (connection.isInstallation()) {
			// an installation token: the owners of the repositories it reaches
			for (String installationOwner : installationOwners.values()) {
				if (seen.add(installationOwner.toLowerCase())) {
					owners.add(owner(installationOwner));
				}
			}
		} else if (!connection.isAnonymous()) {
			owners.add(GitHubNodes.owner(me.getLogin(), me.getName(), me.getHtmlUrl()));
			seen.add(me.getLogin().toLowerCase());
			for (OrganizationSimple organization : pages(
					page -> connection.orgs().orgsListForAuthenticatedUser(PAGE_SIZE, page))) {
				listedOrganizations.add(organization.getLogin().toLowerCase());
				if (seen.add(organization.getLogin().toLowerCase())) {
					owners.add(GitHubNodes.owner(organization.getLogin(), organization.getLogin(),
							connection.getWebBaseUri() + "/" + organization.getLogin()));
				}
			}
		}
		for (String declared : declaredOwners) {
			if (declared == null || declared.isBlank() || !seen.add(declared.trim().toLowerCase())) {
				continue;
			}
			try {
				owners.add(owner(declared.trim()));
			} catch (RestClientResponseException e) {
				if (!isNotFound(e)) {
					throw e;
				}
				LOGGER.warn("The GitHub owner {} declared on the system does not exist", declared);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub owners on {}: {}", connection.getBaseUri(), owners);
		}
		return owners;
	}

	/**
	 * Whether an owner is an organization: known for the organizations
	 * {@link #owners()} listed, read from the owner's account (cached) for the
	 * others.
	 */
	public boolean isOrganizationOwner(String owner) {
		if (listedOrganizations.contains(owner.toLowerCase())) {
			return true;
		}
		return isOrganization(owner);
	}

	public GitHubNativePositionObject owner(String owner) {
		InlineResponse20052 account = account(owner);
		return GitHubNodes.owner(account.getLogin(), account.getName(), account.getHtmlUrl());
	}

	static GitHubRepositoryInfo info(Repository r) {
		return new GitHubRepositoryInfo(r.getName(), r.getHtmlUrl(), r.getCloneUrl(), r.getDefaultBranch(),
				r.isHasIssues(), r.isHasPullRequests(), r.isHasDiscussions(), r.getSize(), r.getUpdatedAt(),
				r.getPushedAt(), r.isArchived());
	}

	static GitHubRepositoryInfo info(MinimalRepository r) {
		return new GitHubRepositoryInfo(r.getName(), r.getHtmlUrl(), r.getCloneUrl(), r.getDefaultBranch(),
				r.isHasIssues(), r.isHasPullRequests(), r.isHasDiscussions(), r.getSize(), r.getUpdatedAt(),
				r.getPushedAt(), r.isArchived());
	}

	static GitHubRepositoryInfo info(FullRepository r) {
		return new GitHubRepositoryInfo(r.getName(), r.getHtmlUrl(), r.getCloneUrl(), r.getDefaultBranch(),
				r.isHasIssues(), r.isHasPullRequests(), r.isHasDiscussions(), r.getSize(), r.getUpdatedAt(),
				r.getPushedAt(), r.isArchived());
	}

	private static String key(String owner, String repository) {
		return (owner + "/" + repository).toLowerCase();
	}

	/**
	 * The repositories of an owner the token can read: the account's own
	 * (private ones included), an organization's, or a user's public ones.
	 */
	public List<GitHubRepositoryInfo> repositories(String owner) {
		List<GitHubRepositoryInfo> infos = new ArrayList<GitHubRepositoryInfo>();
		List<GitHubRepositoryInfo> installed = connection.isInstallation()
				? requireInstallationRepositories().get(owner.toLowerCase())
				: null;
		if (installed != null) {
			// an installation token: the owner's repositories the installation reaches
			infos.addAll(installed);
		} else if (isMe(owner)) {
			for (Repository r : pages(page -> connection.repos().reposListForAuthenticatedUser(null, "owner", null,
					"full_name", "asc", PAGE_SIZE, page, null, null))) {
				infos.add(info(r));
			}
		} else if (isOrganization(owner)) {
			for (MinimalRepository r : pages(
					page -> connection.repos().reposListForOrg(owner, "all", "full_name", "asc", PAGE_SIZE, page))) {
				infos.add(info(r));
			}
		} else {
			for (MinimalRepository r : pages(page -> connection.repos().reposListForUser(owner, "owner", "full_name",
					"asc", PAGE_SIZE, page))) {
				infos.add(info(r));
			}
		}
		synchronized (repositories) {
			for (GitHubRepositoryInfo info : infos) {
				repositories.put(key(owner, info.name()), info);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub owner {} has {} repositories", owner, infos.size());
		}
		return infos;
	}

	public GitHubRepositoryInfo repository(String owner, String repository) {
		synchronized (repositories) {
			GitHubRepositoryInfo info = repositories.get(key(owner, repository));
			if (info != null) {
				return info;
			}
		}
		GitHubRepositoryInfo info = info(connection.repos().reposGet(owner, repository));
		synchronized (repositories) {
			repositories.put(key(owner, repository), info);
		}
		return info;
	}

	/**
	 * Whether the owner's Projects can be read: an Enterprise Server before
	 * 3.20 has no Projects REST API (404), and a token may lack the scope or
	 * the permission (403). Asked once per owner.
	 */
	public boolean projectsAvailable(String owner) {
		synchronized (projectsAvailable) {
			Boolean available = projectsAvailable.get(owner.toLowerCase());
			if (available != null) {
				return available;
			}
		}
		boolean available;
		try {
			if (isOrganization(owner)) {
				connection.projects().projectsListForOrg(owner, null, null, null, 1);
			} else {
				connection.projects().projectsListForUser(owner, null, null, null, 1);
			}
			available = true;
		} catch (RestClientResponseException e) {
			int status = e.getStatusCode().value();
			// with public access github.com lists a user's public Projects but answers 404 for an organization's; a server may answer 401
			if (status != 404 && status != 403 && status != 410 && status != 401) {
				throw e;
			}
			LOGGER.info("The Projects of the GitHub owner {} are not readable on {} ({}): no Projects section", owner,
					connection.getBaseUri(), status);
			available = false;
		}
		synchronized (projectsAvailable) {
			projectsAvailable.put(owner.toLowerCase(), available);
		}
		return available;
	}

	public List<ProjectsV2> projects(String owner) {
		boolean organization = isOrganization(owner);
		List<ProjectsV2> projects = new ArrayList<ProjectsV2>();
		String after = null;
		do {
			final String cursor = after;
			ResponseEntity<List<ProjectsV2>> page = organization
					? connection.projects().projectsListForOrgWithHttpInfo(owner, null, null, cursor, PAGE_SIZE)
					: connection.projects().projectsListForUserWithHttpInfo(owner, null, null, cursor, PAGE_SIZE);
			if (page.getBody() != null) {
				projects.addAll(page.getBody());
			}
			after = page.getBody() == null || page.getBody().isEmpty() ? null : nextAfter(page.getHeaders());
		} while (after != null);
		return projects;
	}

	public ProjectsV2 project(String owner, Integer number) {
		return isOrganization(owner) ? connection.projects().projectsGetForOrg(number, owner)
				: connection.projects().projectsGetForUser(number, owner);
	}

	public List<ProjectsV2ItemWithContent> projectItems(String owner, Integer number) {
		boolean organization = isOrganization(owner);
		List<ProjectsV2ItemWithContent> items = new ArrayList<ProjectsV2ItemWithContent>();
		String after = null;
		do {
			final String cursor = after;
			ResponseEntity<List<ProjectsV2ItemWithContent>> page = organization
					? connection.projects().projectsListItemsForOrgWithHttpInfo(number, owner, null, null, null, cursor,
							PAGE_SIZE)
					: connection.projects().projectsListItemsForUserWithHttpInfo(number, owner, null, cursor, PAGE_SIZE,
							null, null);
			if (page.getBody() != null) {
				items.addAll(page.getBody());
			}
			after = page.getBody() == null || page.getBody().isEmpty() ? null : nextAfter(page.getHeaders());
		} while (after != null);
		return items;
	}

	String projectsUrl(String owner) {
		return connection.getWebBaseUri() + (isOrganization(owner) ? "/orgs/" : "/users/") + owner + "/projects";
	}

	/** The sections of a repository, the ones it has turned off left out. */
	public List<GitHubNativePositionObject> sections(String owner, String repository) {
		GitHubRepositoryInfo info = repository(owner, repository);
		List<GitHubNativePositionObject> sections = new ArrayList<GitHubNativePositionObject>();
		for (GitHubSection section : GitHubSection.values()) {
			if (section.isOwnerSection() || (section == GitHubSection.ISSUES && Boolean.FALSE.equals(info.hasIssues()))
					|| (section == GitHubSection.PULL_REQUESTS && Boolean.FALSE.equals(info.hasPullRequests()))
					|| (section == GitHubSection.DISCUSSIONS
							&& (!Boolean.TRUE.equals(info.hasDiscussions()) || connection.isAnonymous()))) {
				continue;
			}
			sections.add(section(owner, info, section));
		}
		return sections;
	}

	private GitHubNativePositionObject section(String owner, GitHubRepositoryInfo info, GitHubSection section) {
		String url = switch (section) {
		case SOURCES -> info.htmlUrl() + (info.defaultBranch() != null ? "/tree/" + info.defaultBranch() : "");
		case ISSUES -> info.htmlUrl() + "/issues";
		case PULL_REQUESTS -> info.htmlUrl() + "/pulls";
		case DISCUSSIONS -> info.htmlUrl() + "/discussions";
		case RELEASES -> info.htmlUrl() + "/releases";
		case ACTIONS -> info.htmlUrl() + "/actions";
		default -> info.htmlUrl();
		};
		return GitHubNodes.section(owner, info.name(), section, url);
	}

	/**
	 * The children of a node: an owner holds its Projects section (when
	 * readable) and its repositories; a repository its sections; a section its
	 * items; a source folder its folders and files; a release its notes and
	 * assets; a workflow its runs; a run its summary and the logs of its
	 * completed jobs. The other nodes have no children.
	 *
	 * @param repository the repository the node is in, null at the owner level
	 */
	public List<GitHubNativePositionObject> children(String owner, String repository, GitHubPathNodeType type,
			String id) {
		requireIdentity();
		List<GitHubNativePositionObject> children = new ArrayList<GitHubNativePositionObject>();
		switch (type) {
		case OWNER:
			if (projectsAvailable(owner)) {
				children.add(GitHubNodes.section(owner, null, GitHubSection.PROJECTS, projectsUrl(owner)));
			}
			for (GitHubRepositoryInfo info : repositories(owner)) {
				children.add(GitHubNodes.repository(owner, info));
			}
			break;
		case REPOSITORY:
			children.addAll(sections(owner, id));
			break;
		case SECTION:
			children.addAll(sectionChildren(owner, repository, GitHubSection.valueOf(id)));
			break;
		case SOURCE_FOLDER:
			children.addAll(sourceChildren(owner, repository, id));
			break;
		case RELEASE: {
			Release release = release(owner, repository, Long.valueOf(id));
			children.add(GitHubNodes.releaseContent(owner, repository, release));
			if (release.getAssets() != null) {
				for (ReleaseAsset asset : release.getAssets()) {
					children.add(GitHubNodes.releaseAsset(owner, repository, asset));
				}
			}
		}
			break;
		case WORKFLOW:
			for (WorkflowRun run : pages(page -> connection.actions()
					.actionsListWorkflowRuns(owner, repository, Long.valueOf(id), null, null, null, null, PAGE_SIZE,
							page, null, Boolean.TRUE, null, null)
					.getWorkflowRuns())) {
				children.add(GitHubNodes.workflowRun(owner, repository, run));
			}
			break;
		case WORKFLOW_RUN: {
			WorkflowRun run = run(owner, repository, Long.valueOf(id));
			children.add(GitHubNodes.runContent(owner, repository, run));
			if (connection.isAnonymous()) {
				// GitHub gives the job logs to a signed-in caller only
				LOGGER.debug("Public access: no job logs for the GitHub run {}/{} {}", owner, repository, id);
				break;
			}
			for (Job job : jobs(owner, repository, run.getId())) {
				// a log exists once the job is over
				if (job.getStatus() != null && "completed".equals(job.getStatus().toString())) {
					children.add(GitHubNodes.jobLog(owner, repository, job));
				}
			}
		}
			break;
		default:
			break;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub {} {} in {}/{} has {} children", type, id, owner, repository, children.size());
		}
		return children;
	}

	private List<GitHubNativePositionObject> sectionChildren(String owner, String repository, GitHubSection section) {
		List<GitHubNativePositionObject> children = new ArrayList<GitHubNativePositionObject>();
		switch (section) {
		case PROJECTS:
			for (ProjectsV2 project : projects(owner)) {
				children.add(GitHubNodes.project(owner, project, projectsUrl(owner) + "/" + project.getNumber()));
			}
			break;
		case SOURCES:
			children.addAll(sourceChildren(owner, repository, ""));
			break;
		case ISSUES:
			for (Issue issue : pages(page -> connection.issues().issuesListForRepo(owner, repository, null, "all", null,
					null, null, null, null, null, "created", "asc", null, PAGE_SIZE, page))) {
				// the issues list holds the pull requests too
				if (issue.getPullRequest() == null) {
					children.add(GitHubNodes.issue(owner, repository, issue.getNumber(), issue.getTitle(),
							issue.getHtmlUrl(), issue.getUpdatedAt()));
				}
			}
			break;
		case PULL_REQUESTS:
			for (PullRequestSimple pull : pages(page -> connection.pulls().pullsList(owner, repository, "all", null,
					null, "created", "asc", PAGE_SIZE, page))) {
				children.add(GitHubNodes.pullRequest(owner, repository, pull.getNumber(), pull.getTitle(),
						pull.getHtmlUrl(), pull.getUpdatedAt()));
			}
			break;
		case DISCUSSIONS:
			requireToken("Discussions");
			for (GitHubDiscussion discussion : connection.graphQl().listAllDiscussions(owner, repository)) {
				children.add(GitHubNodes.discussion(owner, repository, discussion));
			}
			break;
		case RELEASES:
			for (Release release : pages(
					page -> connection.repos().reposListReleases(owner, repository, PAGE_SIZE, page))) {
				children.add(GitHubNodes.release(owner, repository, release));
			}
			break;
		case ACTIONS:
			for (Workflow workflow : pages(page -> connection.actions()
					.actionsListRepoWorkflows(owner, repository, PAGE_SIZE, page).getWorkflows())) {
				children.add(GitHubNodes.workflow(owner, repository, workflow));
			}
			break;
		}
		return children;
	}

	/**
	 * The local copy of a repository, brought to its default branch once per
	 * job; null when the repository is empty (nothing to clone).
	 */
	File localCopy(String owner, String repository) {
		GitHubRepositoryInfo info = repository(owner, repository);
		try {
			GitSyncResult result = sources.sync(owner, info, connection.gitCredentials());
			return result.folder();
		} catch (GitAPIException | IOException | RuntimeException e) {
			if (info.size() != null && info.size() == 0) {
				LOGGER.info("The GitHub repository {}/{} is empty: no sources ({})", owner, repository,
						e.getMessage());
				return null;
			}
			throw new GitHubSourcesException(
					"Cannot bring the local copy of the GitHub repository " + owner + "/" + repository + " up to date",
					e);
		}
	}

	/**
	 * A file or folder of a local copy, by its path from the repository root:
	 * null when the path leaves the copy, goes through a symbolic link or into
	 * .git.
	 */
	static File inside(File copy, String path) {
		Path root = copy.toPath().toAbsolutePath().normalize();
		Path target = path == null || path.isEmpty() ? root : root.resolve(path).normalize();
		if (!target.startsWith(root)) {
			LOGGER.warn("The GitHub source path {} leaves its repository copy: refused", path);
			return null;
		}
		for (Path step = target; step != null && !step.equals(root); step = step.getParent()) {
			if (Files.isSymbolicLink(step)) {
				LOGGER.debug("The GitHub source path {} goes through a symbolic link: not read", path);
				return null;
			}
			if (step.getFileName() != null && step.getFileName().toString().equals(GIT_FOLDER)) {
				return null;
			}
		}
		return target.toFile();
	}

	static String relative(String folder, String name) {
		return folder == null || folder.isEmpty() ? name : folder + "/" + name;
	}

	private static String treeUrl(GitHubRepositoryInfo info, String kind, String path) {
		return info.htmlUrl() + "/" + kind + "/" + info.defaultBranch() + "/" + path;
	}

	/** The folders then the files of a source folder, by name; never a symbolic link nor .git. */
	List<GitHubNativePositionObject> sourceChildren(String owner, String repository, String folder) {
		GitHubRepositoryInfo info = repository(owner, repository);
		List<GitHubNativePositionObject> folders = new ArrayList<GitHubNativePositionObject>();
		List<GitHubNativePositionObject> files = new ArrayList<GitHubNativePositionObject>();
		if (sources != null) {
			File copy = localCopy(owner, repository);
			File directory = copy != null ? inside(copy, folder) : null;
			File[] entries = directory != null ? directory.listFiles() : null;
			if (entries != null) {
				for (File entry : entries) {
					if (entry.getName().equals(GIT_FOLDER) || Files.isSymbolicLink(entry.toPath())) {
						continue;
					}
					String path = relative(folder, entry.getName());
					if (entry.isDirectory()) {
						folders.add(GitHubNodes.sourceFolder(owner, repository, info.defaultBranch(), path,
								treeUrl(info, "tree", path)));
					} else if (entry.isFile()) {
						files.add(GitHubNodes.sourceFile(owner, repository, info.defaultBranch(), path,
								treeUrl(info, "blob", path), entry.length(), new Date(entry.lastModified())));
					}
				}
			}
		} else {
			ContentTree tree;
			try {
				tree = connection.contentObject(owner, repository, folder, info.defaultBranch());
			} catch (RestClientResponseException e) {
				if (e.getStatusCode().value() == 404 && (folder == null || folder.isEmpty())) {
					LOGGER.debug("The GitHub repository {}/{} has no contents", owner, repository);
					return List.of();
				}
				throw e;
			}
			if (tree.getEntries() != null) {
				for (ContenttreeEntries entry : tree.getEntries()) {
					String path = entry.getPath() != null ? entry.getPath() : relative(folder, entry.getName());
					if ("dir".equals(entry.getType())) {
						folders.add(GitHubNodes.sourceFolder(owner, repository, info.defaultBranch(), path,
								entry.getHtmlUrl()));
					} else if ("file".equals(entry.getType())) {
						files.add(GitHubNodes.sourceFile(owner, repository, info.defaultBranch(), path,
								entry.getHtmlUrl(), entry.getSize() != null ? entry.getSize().longValue() : null,
								null));
					}
				}
			}
		}
		Comparator<GitHubNativePositionObject> byName = Comparator.comparing(GitHubNativePositionObject::getName);
		folders.sort(byName);
		files.sort(byName);
		List<GitHubNativePositionObject> children = new ArrayList<GitHubNativePositionObject>(folders);
		children.addAll(files);
		return children;
	}

	/**
	 * The file of a local copy a source path names, if the data source's copy
	 * holds it: else null, and the file is read from the contents API.
	 */
	public File localFile(String owner, String repository, String path) {
		if (sources == null) {
			return null;
		}
		File copy = sources.folder(owner, repository);
		if (!copy.isDirectory()) {
			return null;
		}
		File file = inside(copy, path);
		return file != null && file.isFile() ? file : null;
	}

	/**
	 * The node a path step addresses, read from GitHub; null when a source path
	 * is not in the local copy or a discussion is not found.
	 *
	 * @param repository the repository of the steps above, null at the owner
	 *                   level
	 */
	public GitHubNativePositionObject node(String owner, String repository, GitHubPathComponent step) {
		requireIdentity();
		switch (step.type) {
		case OWNER:
			return owner(step.id);
		case REPOSITORY:
			return GitHubNodes.repository(owner, repository(owner, step.id));
		case SECTION: {
			GitHubSection section = GitHubSection.valueOf(step.id);
			if (section.isOwnerSection()) {
				return GitHubNodes.section(owner, null, section, projectsUrl(owner));
			}
			if (section == GitHubSection.DISCUSSIONS) {
				requireToken("Discussions");
			}
			return section(owner, repository(owner, requireRepository(repository, step)), section);
		}
		case SOURCE_FOLDER:
		case SOURCE_FILE:
			return sourceNode(owner, requireRepository(repository, step), step);
		case ISSUE: {
			Issue issue = issue(owner, requireRepository(repository, step), Integer.valueOf(step.id));
			return GitHubNodes.issue(owner, repository, issue.getNumber(), issue.getTitle(), issue.getHtmlUrl(),
					issue.getUpdatedAt());
		}
		case PULL_REQUEST: {
			PullRequest pull = pull(owner, requireRepository(repository, step), Integer.valueOf(step.id));
			return GitHubNodes.pullRequest(owner, repository, pull.getNumber(), pull.getTitle(), pull.getHtmlUrl(),
					pull.getUpdatedAt());
		}
		case DISCUSSION: {
			GitHubDiscussion discussion = discussion(owner, requireRepository(repository, step),
					Integer.valueOf(step.id));
			return discussion != null ? GitHubNodes.discussion(owner, repository, discussion) : null;
		}
		case PROJECT: {
			ProjectsV2 project = project(owner, Integer.valueOf(step.id));
			return GitHubNodes.project(owner, project, projectsUrl(owner) + "/" + project.getNumber());
		}
		case RELEASE:
			return GitHubNodes.release(owner, repository,
					release(owner, requireRepository(repository, step), Long.valueOf(step.id)));
		case RELEASE_CONTENT:
			return GitHubNodes.releaseContent(owner, repository,
					release(owner, requireRepository(repository, step), Long.valueOf(step.id)));
		case RELEASE_ASSET:
			return GitHubNodes.releaseAsset(owner, repository, connection.repos()
					.reposGetReleaseAsset(owner, requireRepository(repository, step), Long.valueOf(step.id)));
		case WORKFLOW:
			return GitHubNodes.workflow(owner, repository, connection.actions()
					.actionsGetWorkflow(owner, requireRepository(repository, step), Long.valueOf(step.id)));
		case WORKFLOW_RUN:
			return GitHubNodes.workflowRun(owner, repository,
					run(owner, requireRepository(repository, step), Long.valueOf(step.id)));
		case RUN_CONTENT:
			return GitHubNodes.runContent(owner, repository,
					run(owner, requireRepository(repository, step), Long.valueOf(step.id)));
		case JOB_LOG:
			requireToken("Job logs");
			return GitHubNodes.jobLog(owner, repository,
					job(owner, requireRepository(repository, step), Long.valueOf(step.id)));
		default:
			throw new IllegalArgumentException("Unknown GitHub path step " + step);
		}
	}

	private GitHubNativePositionObject sourceNode(String owner, String repository, GitHubPathComponent step) {
		GitHubRepositoryInfo info = repository(owner, repository);
		boolean folder = step.type == GitHubPathNodeType.SOURCE_FOLDER;
		Long size = null;
		Date modified = null;
		if (sources != null) {
			File copy = localCopy(owner, repository);
			File file = copy != null ? inside(copy, step.id) : null;
			if (file == null || (folder ? !file.isDirectory() : !file.isFile())) {
				return null;
			}
			size = folder ? null : file.length();
			modified = folder ? null : new Date(file.lastModified());
		}
		return folder
				? GitHubNodes.sourceFolder(owner, repository, info.defaultBranch(), step.id,
						treeUrl(info, "tree", step.id))
				: GitHubNodes.sourceFile(owner, repository, info.defaultBranch(), step.id,
						treeUrl(info, "blob", step.id), size, modified);
	}

	private static String requireRepository(String repository, GitHubPathComponent step) {
		if (repository == null) {
			throw new IllegalArgumentException("The GitHub " + step + " is not under its repository");
		}
		return repository;
	}

	public Issue issue(String owner, String repository, Integer number) {
		return connection.issues().issuesGet(owner, repository, number);
	}

	public List<IssueComment> issueComments(String owner, String repository, Integer number) {
		return pages(page -> connection.issues().issuesListComments(owner, repository, number, null, PAGE_SIZE, page));
	}

	public PullRequest pull(String owner, String repository, Integer number) {
		return connection.pulls().pullsGet(owner, repository, number);
	}

	public List<DiffEntry> pullFiles(String owner, String repository, Integer number) {
		return pages(page -> connection.pulls().pullsListFiles(owner, repository, number, PAGE_SIZE, page));
	}

	public List<PullRequestReview> pullReviews(String owner, String repository, Integer number) {
		return pages(page -> connection.pulls().pullsListReviews(owner, repository, number, PAGE_SIZE, page));
	}

	public List<PullRequestReviewComment> pullReviewComments(String owner, String repository, Integer number) {
		return pages(page -> connection.pulls().pullsListReviewComments(owner, repository, number, "created", "asc",
				null, PAGE_SIZE, page));
	}

	public GitHubDiscussion discussion(String owner, String repository, Integer number) {
		requireToken("Discussions");
		return connection.graphQl().getDiscussion(owner, repository, number);
	}

	public List<GitHubDiscussionComment> discussionComments(String owner, String repository, Integer number) {
		requireToken("Discussions");
		return connection.graphQl().listAllComments(owner, repository, number);
	}

	public Release release(String owner, String repository, Long id) {
		return connection.repos().reposGetRelease(owner, repository, id);
	}

	public WorkflowRun run(String owner, String repository, Long id) {
		return connection.actions().actionsGetWorkflowRun(owner, repository, id, Boolean.TRUE);
	}

	/** The jobs of a run's latest attempt. */
	public List<Job> jobs(String owner, String repository, Long runId) {
		return pages(page -> connection.actions()
				.actionsListJobsForWorkflowRun(owner, repository, runId, "latest", PAGE_SIZE, page).getJobs());
	}

	public Job job(String owner, String repository, Long id) {
		return connection.actions().actionsGetJobForWorkflowRun(owner, repository, id);
	}
}
