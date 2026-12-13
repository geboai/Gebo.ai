/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.handler.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.search.model.CatalogueSample;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchResultAnalisysOutcome;
import ai.gebo.architecture.search.model.SearchResultReference;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.service.CleanQueryUtil;
import ai.gebo.architecture.search.service.INativeSearchService;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubBrowsingContext;
import ai.gebo.github.handler.GitHubResourceReference;
import ai.gebo.github.handler.IGGitHubVirtualFilesystemConsumingService;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubNavigationCoordinates;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.search.api.GitHubAdditionalSearchFilter;
import ai.gebo.github.search.api.GitHubResultsExtractionData;
import ai.gebo.github.search.api.GitHubSearchScope;
import ai.gebo.github.search.api.TextMatchMode;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemConsumingService;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemSearchService;
import ai.gebo.systems.abstraction.layer.impl.DataStructureJoinUtils;

/**
 * What the GitHub searches (code, issues and pull requests, discussions) share:
 * the GitHub systems they search, each search kept within the owners of its
 * system (the owners catalog the native prompts read), the standard search as
 * a native search of its text, the paging of the queries, the aggregation of
 * the extracted data and the follow-up searches it suggests. Each result
 * carries the reference the ingestion encoding reads back, so it can be loaded.
 */
public abstract class GAbstractGitHubSearchService<F extends GitHubSearchScope> extends
		GAbstractRemoteVirtualFilesystemSearchService<GitHubResultsExtractionData, GGitHubSystem, GGitHubProjectEndpoint, GitHubNativePositionObject, GitHubNavigationCoordinates, GitHubResourceReference, IGGitHubVirtualFilesystemConsumingService, GitHubBrowsingContext>
		implements INativeSearchService<GitHubResultsExtractionData, F> {
	/** The placeholder of the owners catalog in the native prompts. */
	public static final String GITHUB_OWNERS_PROMPT_PARAM = "githubOwners";
	/** How many results each follow-up search suggested by an analysis returns. */
	static final int RELATED_SEARCH_RESULTS = 50;
	/** GitHub: "up to 1,000 results for each search". */
	static final int MAX_RESULTS_PER_QUERY = 1000;
	/** GitHub: "The number of results per page (max 100)". */
	static final int MAX_PAGE_SIZE = 100;
	protected final GitHubApiClientFactory clientFactory;

	protected GAbstractGitHubSearchService(GitHubApiClientFactory clientFactory,
			GAbstractRemoteVirtualFilesystemConsumingService<GGitHubSystem, GGitHubProjectEndpoint, GitHubNativePositionObject, GitHubNavigationCoordinates, GitHubResourceReference> consumingService,
			GAbstractRemoteVirtualFilesystemContentManagementSystemHandler<GGitHubSystem, GGitHubProjectEndpoint, GitHubResourceReference, IGGitHubVirtualFilesystemConsumingService> handler,
			GitHubBrowsingService browsingService) {
		super(consumingService, handler, browsingService);
		this.clientFactory = clientFactory;
	}

	/** A new, empty filter of this search. */
	protected abstract F newFilter();

	/**
	 * Whether this search can run on a tree: code and discussions need a token,
	 * GitHub gives them to a signed-in caller only.
	 */
	protected boolean isSearchable(GitHubRemoteTree tree) {
		return true;
	}

	/** Runs a filter on a system within the owners of the system, at most limit results. */
	protected abstract List<SearchResult> run(F filter, GitHubRemoteTree tree, GGitHubSystem system,
			List<GitHubSearchQueries.Owner> owners, int limit);

	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.GITHUB_MODULE;
	}

	@Override
	protected GitHubBrowsingContext createBrowsingContext(GGitHubSystem system) {
		return GitHubBrowsingContext.of(system.getCode());
	}

	protected GitHubRemoteTree tree(GGitHubSystem system, SearchCallParameters parameters)
			throws SearchServiceException {
		try {
			return new GitHubRemoteTree(clientFactory.getConnection(system, parameters), system.getOwners())
					.listedOwnersOnly(GGitHubSystem.isOwnerAddressed(system));
		} catch (GeboCryptSecretException | IllegalArgumentException e) {
			throw new SearchServiceException("Cannot open the GitHub connection of " + system.getCode(), e);
		}
	}

	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit)
			throws IOException, SearchServiceException {
		return search(query, system, nEntryLimit, null);
	}

	/**
	 * The standard search: the words of the query text, all of them required, as
	 * GitHub reads plain words.
	 */
	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		requireSystem(system);
		query = CleanQueryUtil.cleanQuery(query);
		if (query == null || query.getQueryText() == null || query.getQueryText().isBlank()) {
			return List.of();
		}
		F filter = newFilter();
		filter.setTextTerms(List.of(query.getQueryText().trim().split("\\s+")));
		filter.setTextTermsMatchMode(TextMatchMode.ALL);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{} standard search \"{}\" as a native search", getId(), query.getQueryText());
		}
		return nativeSearch(filter, system, nEntryLimit, parameters);
	}

	@Override
	public List<SearchResult> nativeSearch(F query, SearchableSystemMetaData system, int nEntryLimit)
			throws IOException, SearchServiceException {
		return nativeSearch(query, system, nEntryLimit, null);
	}

	@Override
	public List<SearchResult> nativeSearch(F query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		requireSystem(system);
		if (query == null || nEntryLimit <= 0
				|| !(system.getSystemConfigurationReference() instanceof GGitHubSystem gitHubSystem)) {
			return List.of();
		}
		GitHubRemoteTree tree = tree(gitHubSystem, parameters);
		if (!isSearchable(tree)) {
			LOGGER.debug("{} skipped on {}: GitHub gives it to a signed-in caller only, the system has public access",
					getId(), gitHubSystem.getCode());
			return List.of();
		}
		try {
			List<GitHubSearchQueries.Owner> owners = new ArrayList<GitHubSearchQueries.Owner>();
			for (GitHubNativePositionObject owner : tree.owners()) {
				owners.add(new GitHubSearchQueries.Owner(owner.getId(), tree.isOrganizationOwner(owner.getId())));
			}
			if (owners.isEmpty()) {
				LOGGER.debug("{} skipped on {}: the system has no owner", getId(), gitHubSystem.getCode());
				return List.of();
			}
			List<SearchResult> results = run(query, tree, gitHubSystem, owners, nEntryLimit);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("{} native search on {}: {} results", getId(), gitHubSystem.getCode(), results.size());
			}
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("{} native search filter: {}", getId(), query);
			}
			return results;
		} catch (RestClientException e) {
			throw new SearchServiceException(getId() + " search failed on " + gitHubSystem.getCode(), e);
		}
	}

	/** One page of a query: its items, at most size of them. */
	@FunctionalInterface
	protected interface PageReader<T> {
		List<T> read(String query, int size, int page);
	}

	/**
	 * Runs the queries one after the other, page after page, until limit
	 * distinct items (by key) are found or the queries are over. A query GitHub
	 * refuses as invalid (422: an owner or repository it cannot search) is
	 * skipped, the others still run.
	 */
	protected <T> List<T> collect(List<String> queries, int limit, PageReader<T> reader, Function<T, String> key) {
		Map<String, T> found = new LinkedHashMap<String, T>();
		for (String query : queries) {
			int page = 1;
			try {
				while (found.size() < limit) {
					int size = Math.min(MAX_PAGE_SIZE, limit - found.size());
					List<T> items = reader.read(query, size, page);
					int before = found.size();
					for (T item : items) {
						String itemKey = key.apply(item);
						if (itemKey != null && found.size() < limit) {
							found.putIfAbsent(itemKey, item);
						}
					}
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("{} query \"{}\" page {}: {} items, {} new", getId(), query, page, items.size(),
								found.size() - before);
					}
					if (items.size() < size || page * size >= MAX_RESULTS_PER_QUERY) {
						break;
					}
					page++;
				}
			} catch (HttpClientErrorException e) {
				if (e.getStatusCode().value() != 422) {
					throw e;
				}
				LOGGER.debug("{} query \"{}\" refused by GitHub ({}): skipped", getId(), query, e.getStatusCode());
			}
			if (found.size() >= limit) {
				break;
			}
		}
		return new ArrayList<T>(found.values());
	}

	/** A result whose reference reads back to the item under its owner. */
	protected SearchResult result(GGitHubSystem system, String id, String text, String uri, String name,
			String contentType, String owner, List<GitHubPathComponent> steps) {
		SearchResult result = new SearchResult();
		result.setId(id);
		result.setSystemConfigurationCode(system.getCode());
		result.setDescriptiveText(text);
		result.setNestingLevel(0);
		result.setNavigationReference(GitHubNavigationUtil.toReference(owner, steps, name));
		result.setResultReference(new SearchResultReference());
		result.getResultReference().setUri(uri);
		result.getResultReference().setName(name);
		result.getResultReference().setTitle(name);
		result.getResultReference().setContentType(contentType);
		result.setChilds(new ArrayList<SearchResult>());
		setOriginOn(result);
		return result;
	}

	/** A text with at most max characters, for the descriptive texts of the results. */
	protected static String abbreviate(String text, int max) {
		if (text == null) {
			return "";
		}
		return text.length() <= max ? text : text.substring(0, max) + "...";
	}

	protected static void requireSystem(SearchableSystemMetaData system) throws SearchServiceException {
		if (system == null) {
			throw new SearchServiceException("Unknown GitHub searchable system");
		}
	}

	@Override
	public Map<String, Object> createCustomTemplateParamsMap(SearchableSystemMetaData searchableSystemMetaData,
			List<CatalogueSample> cataloguesSample) {
		StringBuilder catalog = new StringBuilder();
		if (cataloguesSample != null) {
			for (CatalogueSample sample : cataloguesSample) {
				catalog.append("- code: ").append(sample.getCode()).append(", name: ").append(sample.getDescription())
						.append('\n');
			}
		}
		return Map.of(GITHUB_OWNERS_PROMPT_PARAM, catalog.toString());
	}

	@Override
	public Class<GitHubResultsExtractionData> getCustomResultsAggregationDataType() throws SearchServiceException {
		return GitHubResultsExtractionData.class;
	}

	@Override
	public GitHubResultsExtractionData aggregate(GitHubResultsExtractionData oldConsolidated,
			GitHubResultsExtractionData consolidated) {
		GitHubResultsExtractionData data = basicAggregate(oldConsolidated, consolidated,
				new GitHubResultsExtractionData());
		GitHubAdditionalSearchFilter joined = new GitHubAdditionalSearchFilter();
		for (GitHubResultsExtractionData item : new GitHubResultsExtractionData[] { oldConsolidated,
				consolidated }) {
			if (item != null && item.getAdditionalGitHubSearchIdeas() != null) {
				GitHubAdditionalSearchFilter ideas = item.getAdditionalGitHubSearchIdeas();
				DataStructureJoinUtils.join(ideas.getRepositories(), joined::getRepositories,
						joined::setRepositories);
				DataStructureJoinUtils.join(ideas.getTextTerms(), joined::getTextTerms, joined::setTextTerms);
				if (ideas.getTextTermsMatchMode() != null) {
					joined.setTextTermsMatchMode(ideas.getTextTermsMatchMode());
				}
			}
		}
		data.setAdditionalGitHubSearchIdeas(joined);
		return data;
	}

	/** The follow-up searches an analysis suggests, run as this same search on every system. */
	@Override
	public SearchResultAnalisysOutcome extractRelatedAnalisysReferences(String systemId,
			GitHubResultsExtractionData extractedData) throws IOException, SearchServiceException {
		if (extractedData == null || extractedData.getAdditionalGitHubSearchIdeas() == null) {
			return null;
		}
		GitHubAdditionalSearchFilter ideas = extractedData.getAdditionalGitHubSearchIdeas();
		F filter = newFilter();
		boolean any = DataStructureJoinUtils.doneCopy(ideas.getTextTerms(), filter::setTextTerms);
		DataStructureJoinUtils.doneCopy(ideas.getRepositories(), filter::setRepositories);
		filter.setTextTermsMatchMode(ideas.getTextTermsMatchMode());
		if (!any) {
			return null;
		}
		List<SearchResult> results = new ArrayList<SearchResult>();
		for (SearchableSystemMetaData system : getSearchableSystems()) {
			results.addAll(nativeSearch(filter, system, RELATED_SEARCH_RESULTS));
		}
		return new SearchResultAnalisysOutcome(null, results);
	}
}
