/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.impl;

import org.springframework.stereotype.Service;

import ai.gebo.nestdaddysearch.handler.model.NestdaddyFeed;

/** The NestDaddy world news feed ({@code /api/v1/news/global}). */
@Service
public class NestdaddyWorldNewsFeedServiceImpl extends AbstractNestdaddyFeedServiceImpl {
	public static final String NESTDADDY_WORLD_NEWS_FEED_SERVICE = "nestdaddy-world-news-feed-service";
	static final String PRODUCT = "nestdaddy-world-news";

	public NestdaddyWorldNewsFeedServiceImpl(NestdaddySearchApi api, NestdaddyCredentials credentials) {
		super(api, credentials);
	}

	@Override
	protected NestdaddyFeed feed() {
		return NestdaddyFeed.WORLD;
	}

	@Override
	public String getId() {
		return NESTDADDY_WORLD_NEWS_FEED_SERVICE;
	}

	@Override
	public String getProductId() {
		return PRODUCT;
	}

	@Override
	public String getDescription() {
		return "World news feed: the latest news headlines worldwide, of a country when asked, not searched by words";
	}

	@Override
	protected String catalogueDescription() {
		return "The latest world news headlines, of a country when asked";
	}
}
