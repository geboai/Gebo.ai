/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.model;

/**
 * The news feeds of NestDaddy: the latest articles of a subject, newest first, not
 * searched by words.
 */
public enum NestdaddyFeed {
	/** World news, the only feed taking a country */
	WORLD("news/global", true),
	/** Financial and market news */
	FINANCIAL("news/financial", false),
	/** Technology news */
	TECH("news/tech", false);

	private final String path;
	private final boolean takesCountry;

	NestdaddyFeed(String path, boolean takesCountry) {
		this.path = path;
		this.takesCountry = takesCountry;
	}

	/** The path of the feed under the API's base url */
	public String getPath() {
		return path;
	}

	/** Whether the feed takes a country */
	public boolean isTakesCountry() {
		return takesCountry;
	}
}
