/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.impl;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.architecture.search.config.SearchCallsConfig;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyFeed;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;

/**
 * Thin REST client of the NestDaddy API: the web search ({@code GET /api/v1/search}),
 * the news search ({@code GET /api/v1/news/search}) and the news feeds
 * ({@code GET /api/v1/news/global|financial|tech}). The API key travels in the
 * {@code X-API-Key} header, never in the url; {@code limit} is 1 to 50 everywhere.
 */
@Service
public class NestdaddySearchApi {
	private static final Logger LOGGER = LoggerFactory.getLogger(NestdaddySearchApi.class);
	public static final String NESTDADDY_API_URL = "https://nestdaddy.com/api/v1/";
	public static final String NESTDADDY_SEARCH_URL = NESTDADDY_API_URL + "search";
	public static final String NESTDADDY_NEWS_SEARCH_URL = NESTDADDY_API_URL + "news/search";
	/** The header the API key is sent in */
	static final String API_KEY_HEADER = "X-API-Key";
	/** The status of an answer with results */
	static final String SUCCESS_STATUS = "success";
	private static final int DEFAULT_LIMIT = 5;
	/** Most results the API returns in one call */
	static final int MAX_LIMIT = 50;

	private final RestTemplateWrapperService restTemplateService;

	/**
	 * The provider is called with an HTTP client of its own, whose connect and read
	 * timeouts are the search calls' ones (see {@link SearchCallsConfig}): a provider not
	 * answering on a sloppy network does not hold the search forever.
	 */
	@Autowired
	public NestdaddySearchApi(SearchCallsConfig searchCalls, RestTemplateWrapperService sharedClient) {
		// the shared client's settings, its observation of the calls among them, with the
		// search calls' timeouts
		this(sharedClient.timingOut(searchCalls.httpConnectTimeout(), searchCalls.httpReadTimeout()));
	}

	NestdaddySearchApi(RestTemplateWrapperService restTemplateService) {
		this.restTemplateService = restTemplateService;
	}

	/** This API called with an HTTP client of its own whose timeouts are the call parameters'. */
	NestdaddySearchApi using(SearchCallParameters parameters) {
		return new NestdaddySearchApi(restTemplateService.timingOut(parameters.connectTimeout(), parameters.readTimeout()));
	}

	/** The number of results asked: the default when none, at most the API's maximum */
	static int limitOf(Integer topN) {
		return topN != null && topN > 0 ? Math.min(topN, MAX_LIMIT) : DEFAULT_LIMIT;
	}

	NestdaddyApiResponse callApi(String apiKey, String query, Integer topN) throws GeboRestIntegrationException {
		return callApi(apiKey, query, topN, null, null);
	}

	/**
	 * One web search.
	 *
	 * @param lang     language of the results (e.g. "en"), optional
	 * @param location country of the results (e.g. "US"), optional
	 */
	NestdaddyApiResponse callApi(String apiKey, String query, Integer topN, String lang, String location)
			throws GeboRestIntegrationException {
		requireQuery(query);
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("q", query);
		values.put("limit", limitOf(topN));
		putIfText(values, "lang", lang);
		putIfText(values, "location", location);
		return get(apiKey, NESTDADDY_SEARCH_URL, values);
	}

	/**
	 * One news search, the newest first.
	 *
	 * @param country country of the news (e.g. "US"), optional
	 * @param days    how many days back the news may be, optional
	 */
	NestdaddyApiResponse callNewsSearch(String apiKey, String query, Integer topN, String country, Integer days)
			throws GeboRestIntegrationException {
		requireQuery(query);
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("q", query);
		values.put("limit", limitOf(topN));
		putIfText(values, "country", country);
		if (days != null && days > 0) {
			values.put("days", days);
		}
		return get(apiKey, NESTDADDY_NEWS_SEARCH_URL, values);
	}

	/**
	 * The latest articles of a feed.
	 *
	 * @param country country of the news (e.g. "US"), sent only to a feed taking one
	 */
	NestdaddyApiResponse callFeed(String apiKey, NestdaddyFeed feed, Integer topN, String country)
			throws GeboRestIntegrationException {
		if (feed == null) {
			throw new IllegalArgumentException("feed must be provided");
		}
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("limit", limitOf(topN));
		if (feed.isTakesCountry()) {
			putIfText(values, "country", country);
		} else if (StringUtils.hasText(country) && LOGGER.isDebugEnabled()) {
			LOGGER.debug("The " + feed + " news feed takes no country, " + country + " not sent");
		}
		return get(apiKey, NESTDADDY_API_URL + feed.getPath(), values);
	}

	private static void requireQuery(String query) {
		if (query == null || query.isBlank()) {
			throw new IllegalArgumentException("query must be provided");
		}
	}

	private static void putIfText(Map<String, Object> values, String name, String value) {
		if (StringUtils.hasText(value)) {
			values.put(name, value);
		}
	}

	/** One GET of the API, the values as query parameters, the key in the header */
	private NestdaddyApiResponse get(String apiKey, String url, Map<String, Object> values)
			throws GeboRestIntegrationException {
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalArgumentException("apiKey must be provided");
		}
		// The values are URI variables, encoded strictly: a '+' of the query ("C++") goes out
		// as %2B, which a query string would otherwise read as a space. The URI is handed
		// over as a URI, which the wrapper sends as it is: as a string it was encoded a
		// second time, and a space went out as %2520.
		UriComponentsBuilder b = UriComponentsBuilder.fromUriString(url);
		values.keySet().forEach(name -> b.queryParam(name, "{" + name + "}"));
		URI uri = b.encode().buildAndExpand(values).toUri();
		if (LOGGER.isDebugEnabled()) {
			// the url holds no key: it travels in the header
			LOGGER.debug("Calling NestDaddy: " + uri);
		}

		HttpHeaders headers = new HttpHeaders();
		headers.set(API_KEY_HEADER, apiKey);
		headers.setAccept(List.of(MediaType.APPLICATION_JSON));
		ResponseEntity<NestdaddyApiResponse> resp = restTemplateService.exchange(uri, HttpMethod.GET,
				new HttpEntity<Void>(headers), NestdaddyApiResponse.class);
		final NestdaddyApiResponse body = resp.getBody();
		if (body != null && StringUtils.hasText(body.getStatus()) && !SUCCESS_STATUS.equalsIgnoreCase(body.getStatus())) {
			// an answer not telling success is no list of results, even when it comes as a
			// 200: told as a failure, so the settings test and the searches report it
			throw new GeboRestIntegrationException("NestDaddy answered with status " + body.getStatus()
					+ (StringUtils.hasText(body.getMessage()) ? ": " + body.getMessage() : ""));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("NestDaddy " + uri.getPath() + " answered " + (body != null ? body.items().size() : 0)
					+ " items");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("NestDaddy answer: " + body);
		}
		return body;
	}
}
