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
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.github.client.model.CodeSearchResultItem;
import ai.gebo.github.client.model.InlineResponse20045;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubResourceReference;
import ai.gebo.github.handler.IGGitHubVirtualFilesystemConsumingService;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubNavigationCoordinates;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.github.handler.model.GitHubSection;
import ai.gebo.github.search.api.GitHubCodeSearchFilter;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemConsumingService;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemContentManagementSystemHandler;

/**
 * Live search of the source code of the repositories of the GitHub systems,
 * with GitHub's code search: the default branch of each repository, files
 * smaller than 384 KB, at least one search term unless a file name is asked.
 * GitHub gives it to a signed-in caller only: a system with public access is
 * not searched. Each result is a source file, read back from its repository.
 */
@Service
public class GitHubCodeSearchService extends GAbstractGitHubSearchService<GitHubCodeSearchFilter> {
	public static final String GITHUB_CODE = "github-code";
	public static final String GITHUB_CODE_STANDARD_QUERY_EXTRACTION_PROMPT = "github-code-standard-query-extraction-prompt";
	public static final String GITHUB_CODE_NATIVE_QUERY_EXTRACTION_PROMPT = "github-code-native-query-extraction-prompt";

	public GitHubCodeSearchService(GitHubApiClientFactory clientFactory,
			GAbstractRemoteVirtualFilesystemConsumingService<GGitHubSystem, GGitHubProjectEndpoint, GitHubNativePositionObject, GitHubNavigationCoordinates, GitHubResourceReference> consumingService,
			GAbstractRemoteVirtualFilesystemContentManagementSystemHandler<GGitHubSystem, GGitHubProjectEndpoint, GitHubResourceReference, IGGitHubVirtualFilesystemConsumingService> handler,
			GitHubBrowsingService browsingService) {
		super(clientFactory, consumingService, handler, browsingService);
	}

	@Override
	public String getId() {
		return GITHUB_CODE;
	}

	@Override
	public String getProductId() {
		return GITHUB_CODE;
	}

	@Override
	public String getDescription() {
		return "GitHub Code Search";
	}

	@Override
	public Class<GitHubCodeSearchFilter> getNativeSearchDataStructureType() {
		return GitHubCodeSearchFilter.class;
	}

	@Override
	public String getNativePromptTemplateUseCode() {
		return GITHUB_CODE_NATIVE_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	public String getQueriesGenerationPromptUseCode() {
		return GITHUB_CODE_STANDARD_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	protected GitHubCodeSearchFilter newFilter() {
		return new GitHubCodeSearchFilter();
	}

	@Override
	protected boolean isSearchable(GitHubRemoteTree tree) {
		return !tree.getConnection().isAnonymous();
	}

	@Override
	protected List<SearchResult> run(GitHubCodeSearchFilter filter, GitHubRemoteTree tree, GGitHubSystem system,
			List<GitHubSearchQueries.Owner> owners, int limit) {
		List<String> terms = GitHubSearchQueries.termGroups(filter.getTextTerms(), filter.getTextTermsMatchMode());
		String fileName = GitHubSearchQueries.qualifier("filename", filter.getFileName());
		if (terms.isEmpty() && fileName == null) {
			LOGGER.debug("GitHub code search on {}: no term and no file name, nothing searched", system.getCode());
			return List.of();
		}
		List<String> qualifiers = new ArrayList<String>();
		qualifiers.add(GitHubSearchQueries.qualifier("language", filter.getLanguage()));
		qualifiers.add(GitHubSearchQueries.qualifier("path", filter.getPath()));
		qualifiers.add(fileName);
		qualifiers.add(GitHubSearchQueries.qualifier("extension",
				filter.getExtension() != null ? filter.getExtension().replaceFirst("^\\.", "") : null));
		List<String> queries = GitHubSearchQueries.queries(terms, List.of(qualifiers),
				GitHubSearchQueries.scopes(owners, filter));
		List<CodeSearchResultItem> items = collect(queries, limit, (query, size, page) -> {
			InlineResponse20045 response = tree.getConnection().search().searchCode(query, null, null, size, page);
			return response != null && response.getItems() != null ? response.getItems() : List.of();
		}, GitHubCodeSearchService::key);
		List<SearchResult> results = new ArrayList<SearchResult>();
		for (CodeSearchResultItem item : items) {
			SearchResult result = result(system, item);
			if (result != null) {
				results.add(result);
			}
		}
		return results;
	}

	private static String key(CodeSearchResultItem item) {
		if (item.getRepository() == null || item.getRepository().getFullName() == null || item.getPath() == null) {
			return null;
		}
		return item.getRepository().getFullName() + "/" + item.getPath();
	}

	private SearchResult result(GGitHubSystem system, CodeSearchResultItem item) {
		if (item.getRepository() == null || item.getRepository().getOwner() == null || item.getPath() == null) {
			return null;
		}
		String owner = item.getRepository().getOwner().getLogin();
		String repository = item.getRepository().getName();
		String path = item.getPath();
		String name = item.getName() != null ? item.getName() : GitHubNodes.fileName(path);
		List<GitHubPathComponent> steps = List.of(new GitHubPathComponent(GitHubPathNodeType.REPOSITORY, repository),
				new GitHubPathComponent(GitHubPathNodeType.SECTION, GitHubSection.SOURCES.name()),
				new GitHubPathComponent(GitHubPathNodeType.SOURCE_FILE, path));
		String text = owner + "/" + repository + "/" + path
				+ (item.getLanguage() != null ? " (" + item.getLanguage() + ")" : "");
		return result(system, "code-" + owner + "/" + repository + "/" + path, text, item.getHtmlUrl(), name,
				URLConnection.guessContentTypeFromName(name), owner, steps);
	}
}
