/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ai.gebo.architecture.search.model.CatalogueSample;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.service.AbstractOpenNetworkSearchServiceImpl;
import ai.gebo.architecture.search.service.INativeQueryObject;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.model.annotations.EntityDescription;

/**
 * Base of the NestDaddy news searchers (the news search, the news feeds). They are
 * searchers of the open network but not "the web": each is a search source of its
 * own, with its own description, its own tools and its own searcher agent, enabled
 * when the NestDaddy settings are stored. Each has one system, named as the
 * searcher.
 */
public abstract class AbstractNestdaddyNewsSourceServiceImpl<N extends INativeQueryObject>
		extends AbstractOpenNetworkSearchServiceImpl<N> {
	/** The messaging module of every NestDaddy searcher */
	public static final String NESTDADDY_MODULE = "nestdaddy-module";

	/** A one-system searcher's system */
	@EntityDescription(description = "A NestDaddy news search or news feed as a searchable system", entityCategory = SearchableSystemMetaData.class)
	private static final class NestdaddyNewsSystem extends SearchableSystemMetaData<GBaseObject, GBaseObject> {
	}

	protected final NestdaddySearchApi api;
	protected final NestdaddyCredentials credentials;
	private final NestdaddyNewsSystem system = new NestdaddyNewsSystem();

	protected AbstractNestdaddyNewsSourceServiceImpl(NestdaddySearchApi api, NestdaddyCredentials credentials) {
		this.api = api;
		this.credentials = credentials;
		final GBaseObject type = new GBaseObject();
		type.setCode(getId());
		type.setDescription(getDescription());
		final GBaseObject configured = new GBaseObject();
		configured.setCode(getId());
		configured.setDescription(getDescription());
		system.setCode(getId());
		system.setDescription(getDescription());
		system.setSystemType(type);
		system.setSystemConfigurationReference(configured);
	}

	/** The searcher's text for the catalogue sample: what it finds */
	protected abstract String catalogueDescription();

	/**
	 * One call of the searcher with the API client given.
	 *
	 * @param apiKey the NestDaddy API key
	 * @param query  the native query, never null
	 */
	protected abstract NestdaddyApiResponse call(NestdaddySearchApi api, String apiKey, N query, int nEntryLimit)
			throws GeboRestIntegrationException;

	/** The native query of a plain text search */
	protected abstract N queryOf(String text);

	/** The query strings a native query runs, one call each; a single null for a call without words */
	protected abstract List<String> textsOf(N query);

	@Override
	public boolean isEnabled() {
		return credentials.isConfigured();
	}

	@Override
	public SearchableSystemMetaData findSystemById(String systemId) {
		return systemId != null && systemId.equalsIgnoreCase(getId()) ? system : null;
	}

	@Override
	public String getMessagingModuleId() {
		return NESTDADDY_MODULE;
	}

	@Override
	public List<SearchableSystemMetaData> getSearchableSystems() {
		return List.of(system);
	}

	@Override
	public List<CatalogueSample> getCataloguesListSample(String configurationCode) {
		return List.of(new CatalogueSample(configurationCode, catalogueDescription()));
	}

	@Override
	public Map<String, Object> createCustomTemplateParamsMap(SearchableSystemMetaData searchableSystemMetaData,
			List<CatalogueSample> cataloguesSample) {
		return Map.of();
	}

	@Override
	public String getQueriesGenerationPromptUseCode() {
		return getNativePromptTemplateUseCode();
	}

	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit)
			throws IOException, SearchServiceException {
		return search(query, system, nEntryLimit, null);
	}

	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		return nativeSearch(queryOf(query != null ? query.getQueryText() : null), system, nEntryLimit, parameters);
	}

	@Override
	public List<SearchResult> nativeSearch(N query, SearchableSystemMetaData system, int nEntryLimit)
			throws IOException, SearchServiceException {
		return nativeSearch(query, system, nEntryLimit, null);
	}

	/** Searches natively with an HTTP client whose timeouts are the call parameters', when given. */
	@Override
	public List<SearchResult> nativeSearch(N query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		if (query == null) {
			LOGGER.debug("nativeSearch(...) no query, no results");
			return List.of();
		}
		final String apiKey = credentials.apiKey();
		if (apiKey == null) {
			LOGGER.debug("nativeSearch(...) NestDaddy has no credentials, no results");
			return List.of();
		}
		final NestdaddySearchApi client = parameters != null ? api.using(parameters) : api;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("nativeSearch(...) searcher:" + getId() + " query:" + query + " limit:" + nEntryLimit);
		}
		final List<SearchResult> results = new ArrayList<SearchResult>();
		try {
			for (String text : textsOf(query)) {
				final List<SearchResult> found = new ArrayList<SearchResult>();
				NestdaddyResults.mapInto(call(client, apiKey, withText(query, text), nEntryLimit), found, nEntryLimit,
						getId(), this::setOriginOn);
				results.addAll(found);
			}
		} catch (GeboRestIntegrationException e) {
			throw new SearchServiceException("Error accessing nestdaddy " + getId(), e);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("nativeSearch(...) searcher:" + getId() + " found " + results.size() + " results");
		}
		return withSizes(results);
	}

	/** The query to run for one of its texts: the query itself by default */
	protected N withText(N query, String text) {
		return query;
	}
}
