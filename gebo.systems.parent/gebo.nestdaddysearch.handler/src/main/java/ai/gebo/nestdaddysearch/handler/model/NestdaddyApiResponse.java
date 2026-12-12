/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

/**
 * Wire shape of a NestDaddy answer, field names as the JSON keys. The web search
 * ({@code /api/v1/search}) answers {@code status}, {@code results},
 * {@code total_results}, {@code query_time}; the news feeds answer {@code status},
 * {@code articles}, {@code total}, {@code updated_at}; the news search is not
 * documented, so both lists are read whatever the endpoint ({@link #items()}). A
 * refusal carries {@code error} and {@code message}. Anything else the API adds
 * is ignored.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class NestdaddyApiResponse {
	/** "success" when the search ran */
	private String status;
	/** The kind of failure, when the API tells it (e.g. "Invalid API key" with a 401) */
	private String error;
	/** What went wrong, when the API tells it */
	private String message;
	/** The web search results */
	private List<NestdaddyResult> results = new ArrayList<NestdaddyResult>();
	/** The news articles */
	private List<NestdaddyResult> articles = new ArrayList<NestdaddyResult>();
	private Long total_results;
	private Long total;
	private String query_time;
	private String updated_at;

	/** Every item of the answer, the web results then the news articles */
	public List<NestdaddyResult> items() {
		final List<NestdaddyResult> out = new ArrayList<NestdaddyResult>();
		if (results != null) {
			out.addAll(results);
		}
		if (articles != null) {
			out.addAll(articles);
		}
		return out;
	}

	/** A web result or a news article: they share the title and the link */
	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class NestdaddyResult {
		private String title;
		private String url;
		/** The web results' text */
		private String snippet;
		/** An article's text, when the feed gives one */
		private String description;
		private String published_date;
		/** When an article was published (ISO timestamp) */
		private String published_at;
		/** The publication of an article */
		private String source;
		private String domain;
		private String language;
		private String image_url;
	}
}
