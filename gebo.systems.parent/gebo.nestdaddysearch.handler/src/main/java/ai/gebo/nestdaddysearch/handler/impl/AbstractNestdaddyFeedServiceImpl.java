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
import java.util.Arrays;
import java.util.List;

import ai.gebo.nestdaddysearch.handler.config.NestdaddySearchHandlerConfig;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyFeed;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyFeedNativeQuery;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;

/**
 * A NestDaddy news feed: its latest articles, not searched by words. The keywords
 * of the query say what is looked for in them and pick the passages read; the
 * feed is called once, whatever their number.
 */
public abstract class AbstractNestdaddyFeedServiceImpl extends AbstractNestdaddyNewsSourceServiceImpl<NestdaddyFeedNativeQuery> {

	protected AbstractNestdaddyFeedServiceImpl(NestdaddySearchApi api, NestdaddyCredentials credentials) {
		super(api, credentials);
	}

	/** The feed called */
	protected abstract NestdaddyFeed feed();

	@Override
	public Class<NestdaddyFeedNativeQuery> getNativeSearchDataStructureType() {
		return NestdaddyFeedNativeQuery.class;
	}

	@Override
	public String getNativePromptTemplateUseCode() {
		return NestdaddySearchHandlerConfig.NESTDADDY_FEED_QUERY_EXTRACTION_PROMPT;
	}

	/** A plain text search: its words are the keywords */
	@Override
	protected NestdaddyFeedNativeQuery queryOf(String text) {
		final NestdaddyFeedNativeQuery query = new NestdaddyFeedNativeQuery();
		final List<String> keywords = new ArrayList<String>();
		if (text != null && !text.isBlank()) {
			Arrays.stream(text.trim().split("\\s+")).forEach(keywords::add);
		}
		query.setKeywords(keywords);
		return query;
	}

	/** One call, the feed is not searched by words */
	@Override
	protected List<String> textsOf(NestdaddyFeedNativeQuery query) {
		final List<String> one = new ArrayList<String>();
		one.add(null);
		return one;
	}

	@Override
	protected NestdaddyApiResponse call(NestdaddySearchApi client, String apiKey, NestdaddyFeedNativeQuery query,
			int nEntryLimit) throws GeboRestIntegrationException {
		return client.callFeed(apiKey, feed(), nEntryLimit, query.getCountry());
	}
}
