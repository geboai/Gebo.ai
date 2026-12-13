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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.github.client.graphql.GitHubDiscussion;
import ai.gebo.github.client.graphql.GitHubGraphQlPage;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubResourceReference;
import ai.gebo.github.handler.IGGitHubVirtualFilesystemConsumingService;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubNavigationCoordinates;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.github.handler.model.GitHubSection;
import ai.gebo.github.search.api.GitHubDiscussionsSearchFilter;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemConsumingService;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemContentManagementSystemHandler;

/**
 * Live search of the discussions of the repositories of the GitHub systems,
 * with GitHub's GraphQL search of discussions: the text terms with the state,
 * answered, category, author and dates as qualifiers. The numbers a filter
 * names are read directly from the repositories it names. Each result is a
 * discussion, read back as the Markdown rendering the ingestion makes of it.
 * GitHub's GraphQL API needs a token: a system with public access is not
 * searched.
 */
@Service
public class GitHubDiscussionsSearchService extends GAbstractGitHubSearchService<GitHubDiscussionsSearchFilter> {
	public static final String GITHUB_DISCUSSIONS = "github-discussions";
	public static final String GITHUB_DISCUSSIONS_STANDARD_QUERY_EXTRACTION_PROMPT = "github-discussions-standard-query-extraction-prompt";
	public static final String GITHUB_DISCUSSIONS_NATIVE_QUERY_EXTRACTION_PROMPT = "github-discussions-native-query-extraction-prompt";
	/** The characters of a body the descriptive text of a result keeps. */
	static final int DESCRIPTIVE_BODY_LENGTH = 2000;

	public GitHubDiscussionsSearchService(GitHubApiClientFactory clientFactory,
			GAbstractRemoteVirtualFilesystemConsumingService<GGitHubSystem, GGitHubProjectEndpoint, GitHubNativePositionObject, GitHubNavigationCoordinates, GitHubResourceReference> consumingService,
			GAbstractRemoteVirtualFilesystemContentManagementSystemHandler<GGitHubSystem, GGitHubProjectEndpoint, GitHubResourceReference, IGGitHubVirtualFilesystemConsumingService> handler,
			GitHubBrowsingService browsingService) {
		super(clientFactory, consumingService, handler, browsingService);
	}

	@Override
	public String getId() {
		return GITHUB_DISCUSSIONS;
	}

	@Override
	public String getProductId() {
		return GITHUB_DISCUSSIONS;
	}

	@Override
	public String getDescription() {
		return "GitHub Discussions Search";
	}

	@Override
	public Class<GitHubDiscussionsSearchFilter> getNativeSearchDataStructureType() {
		return GitHubDiscussionsSearchFilter.class;
	}

	@Override
	public String getNativePromptTemplateUseCode() {
		return GITHUB_DISCUSSIONS_NATIVE_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	public String getQueriesGenerationPromptUseCode() {
		return GITHUB_DISCUSSIONS_STANDARD_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	protected GitHubDiscussionsSearchFilter newFilter() {
		return new GitHubDiscussionsSearchFilter();
	}

	@Override
	protected boolean isSearchable(GitHubRemoteTree tree) {
		return !tree.getConnection().isAnonymous();
	}

	/** The qualifiers of a filter, without the scope. */
	static List<String> qualifiers(GitHubDiscussionsSearchFilter filter) {
		List<String> qualifiers = new ArrayList<String>();
		if (filter.getOpen() != null) {
			qualifiers.add(filter.getOpen() ? "is:open" : "is:closed");
		}
		if (filter.getAnswered() != null) {
			qualifiers.add(filter.getAnswered() ? "is:answered" : "is:unanswered");
		}
		qualifiers.add(GitHubSearchQueries.qualifier("category", filter.getCategory()));
		qualifiers.add(GitHubSearchQueries.qualifier("author", GitHubSearchQueries.ownerLogin(filter.getAuthor())));
		qualifiers.add(GitHubSearchQueries.dateRange("created", filter.getCreatedFrom(), filter.getCreatedTo()));
		qualifiers.add(GitHubSearchQueries.dateRange("updated", filter.getUpdatedFrom(), filter.getUpdatedTo()));
		qualifiers.removeIf(x -> x == null);
		return qualifiers;
	}

	@Override
	protected List<SearchResult> run(GitHubDiscussionsSearchFilter filter, GitHubRemoteTree tree,
			GGitHubSystem system, List<GitHubSearchQueries.Owner> owners, int limit) {
		Map<String, SearchResult> results = new LinkedHashMap<String, SearchResult>();
		readNumbers(filter, tree, system, owners, limit, results);
		List<String> terms = GitHubSearchQueries.termGroups(filter.getTextTerms(), filter.getTextTermsMatchMode());
		List<String> qualifiers = qualifiers(filter);
		boolean repositories = !GitHubSearchQueries.repositories(owners, filter).isEmpty();
		boolean numbers = filter.getNumbers() != null && !filter.getNumbers().isEmpty();
		if (terms.isEmpty() && qualifiers.isEmpty() && (numbers || !repositories)) {
			LOGGER.debug("GitHub discussions search on {}: {}", system.getCode(),
					numbers ? "only the numbers named, nothing else searched"
							: "no criteria beyond the owners, nothing searched");
			return new ArrayList<SearchResult>(results.values());
		}
		if (results.size() >= limit) {
			return new ArrayList<SearchResult>(results.values());
		}
		List<String> queries = GitHubSearchQueries.queries(terms, List.of(qualifiers),
				GitHubSearchQueries.scopes(owners, filter));
		// the GraphQL search pages by cursor: each query keeps the cursor of its last page
		Map<String, String> cursors = new HashMap<String, String>();
		List<GitHubDiscussion> discussions = collect(queries, limit - results.size(), (query, size, page) -> {
			if (page > 1 && !cursors.containsKey(query)) {
				return List.of();
			}
			GitHubGraphQlPage<GitHubDiscussion> found = tree.getConnection().graphQl().searchDiscussions(query, size,
					page > 1 ? cursors.get(query) : null);
			if (found.hasNextPage() && found.endCursor() != null) {
				cursors.put(query, found.endCursor());
			} else {
				cursors.remove(query);
			}
			return found.nodes();
		}, discussion -> discussion.url());
		for (GitHubDiscussion discussion : discussions) {
			if (discussion.repository() == null || discussion.repository().owner() == null
					|| discussion.number() == null) {
				continue;
			}
			SearchResult result = result(system, discussion.repository().owner().login(),
					discussion.repository().name(), discussion);
			results.putIfAbsent(result.getId(), result);
		}
		return new ArrayList<SearchResult>(results.values());
	}

	/** The discussions the filter names by number, in the repositories it names. */
	private void readNumbers(GitHubDiscussionsSearchFilter filter, GitHubRemoteTree tree, GGitHubSystem system,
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
					GitHubDiscussion discussion = tree.discussion(parts[0], parts[1], number);
					if (discussion == null) {
						LOGGER.debug("GitHub discussion {}#{} not found on {}", repository, number, system.getCode());
						continue;
					}
					SearchResult result = result(system, parts[0], parts[1], discussion);
					results.putIfAbsent(result.getId(), result);
				} catch (RestClientException e) {
					if (!GitHubRemoteTree.isNotFound(e)) {
						throw e;
					}
					LOGGER.debug("GitHub discussion {}#{} not found on {}", repository, number, system.getCode());
				}
			}
		}
	}

	private SearchResult result(GGitHubSystem system, String owner, String repository, GitHubDiscussion discussion) {
		List<GitHubPathComponent> steps = List.of(new GitHubPathComponent(GitHubPathNodeType.REPOSITORY, repository),
				new GitHubPathComponent(GitHubPathNodeType.SECTION, GitHubSection.DISCUSSIONS.name()),
				new GitHubPathComponent(GitHubPathNodeType.DISCUSSION, String.valueOf(discussion.number())));
		String label = GitHubNodes.label("Discussion ", discussion.number(), discussion.title());
		StringBuilder text = new StringBuilder(owner + "/" + repository + " " + label);
		if (discussion.category() != null && discussion.category().name() != null) {
			text.append(" [").append(discussion.category().name()).append(']');
		}
		if (Boolean.TRUE.equals(discussion.isAnswered())) {
			text.append(" answered");
		}
		if (Boolean.TRUE.equals(discussion.closed())) {
			text.append(" closed");
		}
		if (discussion.body() != null && !discussion.body().isBlank()) {
			text.append('\n').append(abbreviate(discussion.body(), DESCRIPTIVE_BODY_LENGTH));
		}
		return result(system, "discussion-" + owner + "/" + repository + "#" + discussion.number(), text.toString(),
				discussion.url(), label + ".md", GitHubNodes.MARKDOWN, owner, steps);
	}
}
