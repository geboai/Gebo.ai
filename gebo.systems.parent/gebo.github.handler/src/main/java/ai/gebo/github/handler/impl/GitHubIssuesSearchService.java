/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.handler.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.github.client.model.InlineResponse20047;
import ai.gebo.github.client.model.Issue;
import ai.gebo.github.client.model.IssueSearchResultItem;
import ai.gebo.github.client.model.IssuesearchresultitemLabels;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubResourceReference;
import ai.gebo.github.handler.IGGitHubVirtualFilesystemConsumingService;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubNavigationCoordinates;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.github.handler.model.GitHubSection;
import ai.gebo.github.search.api.GitHubIssueKind;
import ai.gebo.github.search.api.GitHubIssuesSearchFilter;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemConsumingService;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemContentManagementSystemHandler;

/**
 * Live search of the issues and pull requests of the repositories of the
 * GitHub systems, with GitHub's issues search: the text terms in the title,
 * body and comments, the kind, state, labels, author, assignee and dates as
 * qualifiers. The numbers a filter names are read directly from the
 * repositories it names. Each result is an issue or a pull request, read back
 * as the Markdown rendering the ingestion makes of it. With public access only
 * the public repositories are searched, within GitHub's limits for callers
 * without a token.
 */
@Service
public class GitHubIssuesSearchService extends GAbstractGitHubSearchService<GitHubIssuesSearchFilter> {
	public static final String GITHUB_ISSUES = "github-issues";
	public static final String GITHUB_ISSUES_STANDARD_QUERY_EXTRACTION_PROMPT = "github-issues-standard-query-extraction-prompt";
	public static final String GITHUB_ISSUES_NATIVE_QUERY_EXTRACTION_PROMPT = "github-issues-native-query-extraction-prompt";
	/** The characters of a body the descriptive text of a result keeps. */
	static final int DESCRIPTIVE_BODY_LENGTH = 2000;

	public GitHubIssuesSearchService(GitHubApiClientFactory clientFactory,
			GAbstractRemoteVirtualFilesystemConsumingService<GGitHubSystem, GGitHubProjectEndpoint, GitHubNativePositionObject, GitHubNavigationCoordinates, GitHubResourceReference> consumingService,
			GAbstractRemoteVirtualFilesystemContentManagementSystemHandler<GGitHubSystem, GGitHubProjectEndpoint, GitHubResourceReference, IGGitHubVirtualFilesystemConsumingService> handler,
			GitHubBrowsingService browsingService) {
		super(clientFactory, consumingService, handler, browsingService);
	}

	@Override
	public String getId() {
		return GITHUB_ISSUES;
	}

	@Override
	public String getProductId() {
		return GITHUB_ISSUES;
	}

	@Override
	public String getDescription() {
		return "GitHub Issues and Pull Requests Search";
	}

	@Override
	public Class<GitHubIssuesSearchFilter> getNativeSearchDataStructureType() {
		return GitHubIssuesSearchFilter.class;
	}

	@Override
	public String getNativePromptTemplateUseCode() {
		return GITHUB_ISSUES_NATIVE_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	public String getQueriesGenerationPromptUseCode() {
		return GITHUB_ISSUES_STANDARD_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	protected GitHubIssuesSearchFilter newFilter() {
		return new GitHubIssuesSearchFilter();
	}

	/** The qualifiers of a filter, without the labels and the scope. */
	static List<String> qualifiers(GitHubIssuesSearchFilter filter, boolean anonymous) {
		List<String> qualifiers = new ArrayList<String>();
		if (filter.getKind() == GitHubIssueKind.ISSUE) {
			qualifiers.add("is:issue");
		} else if (filter.getKind() == GitHubIssueKind.PULL_REQUEST) {
			qualifiers.add("is:pr");
		}
		if (filter.getOpen() != null) {
			qualifiers.add(filter.getOpen() ? "is:open" : "is:closed");
		}
		qualifiers.add(GitHubSearchQueries.qualifier("author", GitHubSearchQueries.ownerLogin(filter.getAuthor())));
		if (Boolean.TRUE.equals(filter.getAssignedToMe()) && !anonymous) {
			qualifiers.add("assignee:@me");
		} else {
			qualifiers.add(
					GitHubSearchQueries.qualifier("assignee", GitHubSearchQueries.ownerLogin(filter.getAssignee())));
		}
		qualifiers.add(GitHubSearchQueries.dateRange("created", filter.getCreatedFrom(), filter.getCreatedTo()));
		qualifiers.add(GitHubSearchQueries.dateRange("updated", filter.getUpdatedFrom(), filter.getUpdatedTo()));
		qualifiers.removeIf(x -> x == null);
		return qualifiers;
	}

	/**
	 * The label qualifiers, any of the labels matching: one comma separated
	 * qualifier (GitHub reads label:a,b as a or b), or one query per label when a
	 * label has spaces or commas. An empty list without labels.
	 */
	static List<String> labelVariants(List<String> labels) {
		List<String> names = new ArrayList<String>();
		boolean separate = false;
		if (labels != null) {
			for (String label : labels) {
				if (label != null && !label.isBlank()) {
					String name = label.replace("\"", " ").trim();
					separate |= name.indexOf(' ') >= 0 || name.indexOf(',') >= 0;
					names.add(name);
				}
			}
		}
		List<String> variants = new ArrayList<String>();
		if (names.isEmpty()) {
			return variants;
		}
		if (!separate) {
			variants.add("label:" + String.join(",", names));
			return variants;
		}
		for (String name : names) {
			variants.add(GitHubSearchQueries.qualifier("label", name));
		}
		return variants;
	}

	@Override
	protected List<SearchResult> run(GitHubIssuesSearchFilter filter, GitHubRemoteTree tree, GGitHubSystem system,
			List<GitHubSearchQueries.Owner> owners, int limit) {
		Map<String, SearchResult> results = new LinkedHashMap<String, SearchResult>();
		readNumbers(filter, tree, system, owners, limit, results);
		List<String> terms = GitHubSearchQueries.termGroups(filter.getTextTerms(), filter.getTextTermsMatchMode());
		List<String> qualifiers = qualifiers(filter, tree.getConnection().isAnonymous());
		List<String> labels = labelVariants(filter.getLabels());
		boolean repositories = !GitHubSearchQueries.repositories(owners, filter).isEmpty();
		boolean numbers = filter.getNumbers() != null && !filter.getNumbers().isEmpty();
		if (terms.isEmpty() && qualifiers.isEmpty() && labels.isEmpty() && (numbers || !repositories)) {
			LOGGER.debug("GitHub issues search on {}: {}", system.getCode(),
					numbers ? "only the numbers named, nothing else searched"
							: "no criteria beyond the owners, nothing searched");
			return new ArrayList<SearchResult>(results.values());
		}
		if (results.size() >= limit) {
			return new ArrayList<SearchResult>(results.values());
		}
		List<List<String>> variants = new ArrayList<List<String>>();
		if (labels.isEmpty()) {
			variants.add(qualifiers);
		} else {
			for (String label : labels) {
				List<String> variant = new ArrayList<String>(qualifiers);
				variant.add(label);
				variants.add(variant);
			}
		}
		List<String> queries = GitHubSearchQueries.queries(terms, variants, GitHubSearchQueries.scopes(owners, filter));
		List<IssueSearchResultItem> items = collect(queries, limit - results.size(), (query, size, page) -> {
			InlineResponse20047 response = tree.getConnection().search().searchIssuesAndPullRequests(query, null,
					null, size, page, null, null);
			return response != null && response.getItems() != null ? response.getItems() : List.of();
		}, item -> item.getHtmlUrl());
		for (IssueSearchResultItem item : items) {
			String[] repository = repositoryOf(item.getRepositoryUrl());
			if (repository == null || item.getNumber() == null) {
				continue;
			}
			List<String> labelNames = new ArrayList<String>();
			if (item.getLabels() != null) {
				for (IssuesearchresultitemLabels label : item.getLabels()) {
					if (label != null && label.getName() != null) {
						labelNames.add(label.getName());
					}
				}
			}
			SearchResult result = result(system, repository[0], repository[1], item.getNumber(),
					item.getPullRequest() != null, item.getTitle(), item.getState(), labelNames, item.getBody(),
					item.getHtmlUrl());
			results.putIfAbsent(result.getId(), result);
		}
		return new ArrayList<SearchResult>(results.values());
	}

	/** The issues and pull requests the filter names by number, in the repositories it names. */
	private void readNumbers(GitHubIssuesSearchFilter filter, GitHubRemoteTree tree, GGitHubSystem system,
			List<GitHubSearchQueries.Owner> owners, int limit, Map<String, SearchResult> results) {
		if (filter.getNumbers() == null || filter.getNumbers().isEmpty()) {
			return;
		}
		for (String repository : GitHubSearchQueries.repositories(owners, filter)) {
			String[] parts = repository.split("/", 2);
			for (Integer number : filter.getNumbers()) {
				if (number == null || results.size() >= limit) {
					continue;
				}
				try {
					Issue issue = tree.issue(parts[0], parts[1], number);
					SearchResult result = result(system, parts[0], parts[1], number, issue.getPullRequest() != null,
							issue.getTitle(), issue.getState(), List.of(), issue.getBody(), issue.getHtmlUrl());
					results.putIfAbsent(result.getId(), result);
				} catch (RestClientException e) {
					if (!GitHubRemoteTree.isNotFound(e)) {
						throw e;
					}
					LOGGER.debug("GitHub issue {}#{} not found on {}", repository, number, system.getCode());
				}
			}
		}
	}

	/** The owner and the name of a repository from its API address (.../repos/owner/name). */
	static String[] repositoryOf(String repositoryUrl) {
		if (repositoryUrl == null) {
			return null;
		}
		int idx = repositoryUrl.indexOf("/repos/");
		if (idx < 0) {
			return null;
		}
		String[] parts = repositoryUrl.substring(idx + "/repos/".length()).split("/");
		return parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty() ? new String[] { parts[0], parts[1] }
				: null;
	}

	private SearchResult result(GGitHubSystem system, String owner, String repository, Integer number,
			boolean pullRequest, String title, String state, List<String> labels, String body, String url) {
		GitHubSection section = pullRequest ? GitHubSection.PULL_REQUESTS : GitHubSection.ISSUES;
		GitHubPathNodeType type = pullRequest ? GitHubPathNodeType.PULL_REQUEST : GitHubPathNodeType.ISSUE;
		List<GitHubPathComponent> steps = List.of(new GitHubPathComponent(GitHubPathNodeType.REPOSITORY, repository),
				new GitHubPathComponent(GitHubPathNodeType.SECTION, section.name()),
				new GitHubPathComponent(type, String.valueOf(number)));
		String label = GitHubNodes.label(pullRequest ? "PR " : "", number, title);
		String text = owner + "/" + repository + " " + label + (state != null ? " [" + state + "]" : "")
				+ (labels.isEmpty() ? "" : " labels: " + String.join(", ", labels))
				+ (body != null && !body.isBlank() ? "\n" + abbreviate(body, DESCRIPTIVE_BODY_LENGTH) : "");
		return result(system, (pullRequest ? "pull-" : "issue-") + owner + "/" + repository + "#" + number, text, url,
				label + ".md", GitHubNodes.MARKDOWN, owner, steps);
	}
}
