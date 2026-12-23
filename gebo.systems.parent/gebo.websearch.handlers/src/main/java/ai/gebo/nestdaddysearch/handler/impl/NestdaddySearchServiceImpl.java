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

import org.springframework.stereotype.Service;

import ai.gebo.architecture.search.model.CatalogueSample;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.service.AbstractWebSearchServiceImpl;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.nestdaddysearch.handler.config.NestdaddySearchHandlerConfig;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyNativeSearchQuery;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.model.annotations.EntityDescription;

/**
 * NestDaddy as the web search provider ({@code /api/v1/search}): shown to the
 * models as "the web" like every web search provider. Its news search and news
 * feeds are search sources of their own (see
 * {@link AbstractNestdaddyNewsSourceServiceImpl}), enabled with the same settings.
 */
@Service
public class NestdaddySearchServiceImpl extends AbstractWebSearchServiceImpl<NestdaddyNativeSearchQuery> {
	private static final String NESTDADDY = "nestdaddy";
	public static final String NESTDADDY_SEARCH_SERVICE = "nestdaddy-web-search-service";

	private static final GBaseObject SYSTEMTYPE = new GBaseObject();
	private static final GBaseObject SYSTEM = new GBaseObject();

	@EntityDescription(description = "NestDaddy as a searchable web search system", entityCategory = SearchableSystemMetaData.class)
	private static final class NestdaddySearchSystem extends SearchableSystemMetaData<GBaseObject, GBaseObject> {
	}

	private static final NestdaddySearchSystem SYSTEM_METADATA = new NestdaddySearchSystem();
	static {
		SYSTEMTYPE.setCode(NESTDADDY_SEARCH_SERVICE);
		SYSTEMTYPE.setDescription("NestDaddy web search service");
		SYSTEM.setCode(NESTDADDY_SEARCH_SERVICE);
		SYSTEM.setDescription("NestDaddy web search service");
		SYSTEM_METADATA.setCode(NESTDADDY_SEARCH_SERVICE);
		SYSTEM_METADATA.setDescription("NestDaddy web search service");
		SYSTEM_METADATA.setSystemType(SYSTEMTYPE);
		SYSTEM_METADATA.setSystemConfigurationReference(SYSTEM);
	}

	private final NestdaddySearchApi nestdaddySearchApi;
	private final NestdaddySearchHandlerConfig nestdaddyConfig;
	private final NestdaddyCredentials credentials;

	public NestdaddySearchServiceImpl(NestdaddySearchApi nestdaddySearchApi, NestdaddySearchHandlerConfig nestdaddyConfig,
			NestdaddyCredentials credentials) {
		this.nestdaddySearchApi = nestdaddySearchApi;
		this.nestdaddyConfig = nestdaddyConfig;
		this.credentials = credentials;
	}

	@Override
	public boolean isEnabled() {
		return credentials.isConfigured();
	}

	@Override
	public SearchableSystemMetaData findSystemById(String systemId) {
		return systemId != null && systemId.equalsIgnoreCase(NESTDADDY_SEARCH_SERVICE) ? SYSTEM_METADATA : null;
	}

	@Override
	public String getMessagingModuleId() {
		return AbstractNestdaddyNewsSourceServiceImpl.NESTDADDY_MODULE;
	}

	@Override
	public String getId() {
		return NESTDADDY_SEARCH_SERVICE;
	}

	@Override
	public List<SearchableSystemMetaData> getSearchableSystems() throws SearchServiceException {
		return List.of(SYSTEM_METADATA);
	}

	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit)
			throws IOException, SearchServiceException {
		return search(query, system, nEntryLimit, null);
	}

	/** Searches with an HTTP client whose timeouts are the call parameters', when given. */
	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		final NestdaddySearchApi api = parameters != null ? nestdaddySearchApi.using(parameters) : nestdaddySearchApi;
		String apiKey = credentials.apiKey();
		if (apiKey == null) {
			LOGGER.debug("search(...) NestDaddy has no credentials, no results");
			return List.of();
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("search(...) NestDaddy query:" + query.getQueryText() + " limit:" + nEntryLimit);
		}
		List<SearchResult> resultsList = new ArrayList<SearchResult>();
		try {
			NestdaddyResults.mapInto(api.callApi(apiKey, query.getQueryText(), nEntryLimit), resultsList, nEntryLimit,
					NESTDADDY_SEARCH_SERVICE, this::setOriginOn);
		} catch (GeboRestIntegrationException e) {
			throw new SearchServiceException("Error accessing nestdaddy searches", e);
		}
		return withSizes(resultsList);
	}

	/** Native path: the LLM chose the queries AND the NestDaddy options (language, country). */
	@Override
	public List<SearchResult> nativeSearch(NestdaddyNativeSearchQuery query, SearchableSystemMetaData system,
			int nEntryLimit) throws IOException, SearchServiceException {
		return nativeSearch(query, system, nEntryLimit, null);
	}

	/** Searches natively with an HTTP client whose timeouts are the call parameters', when given. */
	@Override
	public List<SearchResult> nativeSearch(NestdaddyNativeSearchQuery query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		final NestdaddySearchApi api = parameters != null ? nestdaddySearchApi.using(parameters) : nestdaddySearchApi;
		if (query == null || query.getSearchedTexts() == null || query.getSearchedTexts().isEmpty())
			return List.of();
		String apiKey = credentials.apiKey();
		if (apiKey == null) {
			LOGGER.debug("nativeSearch(...) NestDaddy has no credentials, no results");
			return List.of();
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("nativeSearch(...) NestDaddy queries:" + query.getSearchedTexts() + " lang:" + query.getLang()
					+ " location:" + query.getLocation() + " limit:" + nEntryLimit);
		}
		List<SearchResult> resultsList = new ArrayList<SearchResult>();
		try {
			for (String text : query.getSearchedTexts()) {
				if (text == null || text.isBlank())
					continue;
				final List<SearchResult> found = new ArrayList<SearchResult>();
				NestdaddyResults.mapInto(api.callApi(apiKey, text, nEntryLimit, query.getLang(), query.getLocation()),
						found, nEntryLimit, NESTDADDY_SEARCH_SERVICE, this::setOriginOn);
				resultsList.addAll(found);
			}
		} catch (GeboRestIntegrationException e) {
			throw new SearchServiceException("Error accessing nestdaddy searches", e);
		}
		return withSizes(resultsList);
	}

	@Override
	public String getQueriesGenerationPromptUseCode() {
		return NestdaddySearchHandlerConfig.NESTDADDY_SEARCH_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	public List<CatalogueSample> getCataloguesListSample(String configurationCode) throws SearchServiceException {
		return List.of(new CatalogueSample(configurationCode, "Search internet through NestDaddy (independent web index)"));
	}

	@Override
	public String getProductId() {
		return NESTDADDY;
	}

	@Override
	public Class<NestdaddyNativeSearchQuery> getNativeSearchDataStructureType() {
		return NestdaddyNativeSearchQuery.class;
	}

	@Override
	public String getNativePromptTemplateUseCode() {
		return NestdaddySearchHandlerConfig.NESTDADDY_SEARCH_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	public Map<String, Object> createCustomTemplateParamsMap(SearchableSystemMetaData searchableSystemMetaData,
			List<CatalogueSample> cataloguesSample) {
		return Map.of();
	}
}
