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

/** The NestDaddy financial news feed ({@code /api/v1/news/financial}). */
@Service
public class NestdaddyFinancialNewsFeedServiceImpl extends AbstractNestdaddyFeedServiceImpl {
	public static final String NESTDADDY_FINANCIAL_NEWS_FEED_SERVICE = "nestdaddy-financial-news-feed-service";
	static final String PRODUCT = "nestdaddy-financial-news";

	public NestdaddyFinancialNewsFeedServiceImpl(NestdaddySearchApi api, NestdaddyCredentials credentials) {
		super(api, credentials);
	}

	@Override
	protected NestdaddyFeed feed() {
		return NestdaddyFeed.FINANCIAL;
	}

	@Override
	public String getId() {
		return NESTDADDY_FINANCIAL_NEWS_FEED_SERVICE;
	}

	@Override
	public String getProductId() {
		return PRODUCT;
	}

	@Override
	public String getDescription() {
		return "Financial news feed: the latest financial and market news, not searched by words";
	}

	@Override
	protected String catalogueDescription() {
		return "The latest financial and market news";
	}
}
