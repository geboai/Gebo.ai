/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ai.gebo.nestdaddysearch.handler.config.NestdaddySearchHandlerConfig;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyNewsNativeSearchQuery;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;

/**
 * The NestDaddy news search ({@code /api/v1/news/search}): news articles matching
 * words, newest first, of a country and of the last days when asked.
 */
@Service
public class NestdaddyNewsSearchServiceImpl extends AbstractNestdaddyNewsSourceServiceImpl<NestdaddyNewsNativeSearchQuery> {
	public static final String NESTDADDY_NEWS_SEARCH_SERVICE = "nestdaddy-news-search-service";
	static final String PRODUCT = "nestdaddy-news";

	public NestdaddyNewsSearchServiceImpl(NestdaddySearchApi api, NestdaddyCredentials credentials) {
		super(api, credentials);
	}

	@Override
	public String getId() {
		return NESTDADDY_NEWS_SEARCH_SERVICE;
	}

	@Override
	public String getProductId() {
		return PRODUCT;
	}

	@Override
	public String getDescription() {
		return "News search: recent news articles matching the question, newest first";
	}

	@Override
	protected String catalogueDescription() {
		return "Search recent news articles by words, of a country and of the last days";
	}

	@Override
	public Class<NestdaddyNewsNativeSearchQuery> getNativeSearchDataStructureType() {
		return NestdaddyNewsNativeSearchQuery.class;
	}

	@Override
	public String getNativePromptTemplateUseCode() {
		return NestdaddySearchHandlerConfig.NESTDADDY_NEWS_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	protected NestdaddyNewsNativeSearchQuery queryOf(String text) {
		final NestdaddyNewsNativeSearchQuery query = new NestdaddyNewsNativeSearchQuery();
		query.setSearchedTexts(text != null && !text.isBlank() ? List.of(text) : List.of());
		return query;
	}

	@Override
	protected List<String> textsOf(NestdaddyNewsNativeSearchQuery query) {
		final List<String> texts = new ArrayList<String>();
		if (query.getSearchedTexts() != null) {
			query.getSearchedTexts().stream().filter(t -> t != null && !t.isBlank()).forEach(texts::add);
		}
		return texts;
	}

	/** One query for each of its texts, the country and the days the same */
	@Override
	protected NestdaddyNewsNativeSearchQuery withText(NestdaddyNewsNativeSearchQuery query, String text) {
		final NestdaddyNewsNativeSearchQuery one = new NestdaddyNewsNativeSearchQuery();
		one.setSearchedTexts(List.of(text));
		one.setCountry(query.getCountry());
		one.setDays(query.getDays());
		return one;
	}

	@Override
	protected NestdaddyApiResponse call(NestdaddySearchApi client, String apiKey, NestdaddyNewsNativeSearchQuery query,
			int nEntryLimit) throws GeboRestIntegrationException {
		return client.callNewsSearch(apiKey, query.getSearchedTexts().get(0), nEntryLimit, query.getCountry(),
				query.getDays());
	}
}
