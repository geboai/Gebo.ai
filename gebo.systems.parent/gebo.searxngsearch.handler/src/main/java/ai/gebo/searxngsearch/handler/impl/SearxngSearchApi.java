/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.searxngsearch.handler.impl;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.architecture.search.config.SearchCallsConfig;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.searxngsearch.handler.model.SearxngApiResponse;
import ai.gebo.searxngsearch.handler.model.SearxngApiResponse.SearxngApiResult;
import ai.gebo.searxngsearch.handler.model.SearxngSearchRequest;
import ai.gebo.searxngsearch.handler.model.SearxngSearchResultItem;
import ai.gebo.searxngsearch.handler.model.SearxngSearchResults;

/**
 * Thin REST client for a self-hosted SearXNG instance ({@code format=json}) and
 * the LLM tool factory. Base URL comes from configuration; auth is an optional
 * bearer token. Query is properly percent-encoded.
 */
@Service
public class SearxngSearchApi {
	private static final Logger LOGGER = LoggerFactory.getLogger(SearxngSearchApi.class);
	private static final int DEFAULT_LIMIT = 5;

	private final RestTemplateWrapperService restTemplateService;

	/**
	 * The provider is called with an HTTP client of its own, whose connect and read
	 * timeouts are the search calls' ones (see {@link SearchCallsConfig}): a provider not
	 * answering on a sloppy network does not hold the search forever.
	 */
	@Autowired
	public SearxngSearchApi(SearchCallsConfig searchCalls, RestTemplateWrapperService sharedClient) {
		// the shared client's settings, its observation of the calls among them, with the
		// search calls' timeouts
		this(sharedClient.timingOut(searchCalls.httpConnectTimeout(), searchCalls.httpReadTimeout()));
	}

	SearxngSearchApi(RestTemplateWrapperService restTemplateService) {
		this.restTemplateService = restTemplateService;
	}

	/** This API called with an HTTP client of its own whose timeouts are the call parameters'. */
	SearxngSearchApi using(SearchCallParameters parameters) {
		return new SearxngSearchApi(restTemplateService.timingOut(parameters.connectTimeout(), parameters.readTimeout()));
	}

	private static String searchEndpoint(String baseUrl) {
		String base = baseUrl.trim();
		while (base.endsWith("/")) {
			base = base.substring(0, base.length() - 1);
		}
		return base + "/search";
	}

	SearxngApiResponse callApi(String baseUrl, String apiKey, String query, Integer topN)
			throws GeboRestIntegrationException {
		return callApi(baseUrl, apiKey, query, topN, null, null, null);
	}

	SearxngApiResponse callApi(String baseUrl, String apiKey, String query, Integer topN, String categories,
			String timeRange, String language) throws GeboRestIntegrationException {
		if (query == null || query.isBlank()) {
			throw new IllegalArgumentException("query must be provided");
		}
		if (baseUrl == null || baseUrl.isBlank()) {
			throw new IllegalArgumentException("SearXNG base URL must be provided");
		}
		// The values are URI variables, encoded strictly: a '+' of the query ("C++") goes out
		// as %2B, which a query string would otherwise read as a space. The URI is handed
		// over as it is: as a string the wrapper encoded it a second time, and a space went
		// out as %2520.
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("q", query);
		values.put("format", "json");
		if (StringUtils.hasText(categories)) {
			values.put("categories", categories);
		}
		if (StringUtils.hasText(timeRange)) {
			values.put("time_range", timeRange);
		}
		if (StringUtils.hasText(language)) {
			values.put("language", language);
		}
		UriComponentsBuilder b = UriComponentsBuilder.fromUriString(searchEndpoint(baseUrl));
		values.keySet().forEach(name -> b.queryParam(name, "{" + name + "}"));
		URI uri = b.encode().buildAndExpand(values).toUri();

		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(List.of(MediaType.APPLICATION_JSON));
		if (StringUtils.hasText(apiKey)) {
			headers.setBearerAuth(apiKey);
		}

		ResponseEntity<SearxngApiResponse> resp = restTemplateService.exchange(
				new RequestEntity<Object>(headers, HttpMethod.GET, uri),
				new ParameterizedTypeReference<SearxngApiResponse>() {
				});
		return resp.getBody();
	}

	SearxngSearchResults search(String baseUrl, String apiKey, SearxngSearchRequest request)
			throws GeboRestIntegrationException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Calling searxng search with:" + request.getQuery());
		}
		SearxngApiResponse response = callApi(baseUrl, apiKey, request.getQuery(), request.getTopN(),
				request.getCategories(), request.getTimeRange(), request.getLanguage());
		SearxngSearchResults out = new SearxngSearchResults();
		int limit = request.getTopN() != null && request.getTopN() > 0 ? request.getTopN() : DEFAULT_LIMIT;
		if (response != null && response.getResults() != null) {
			for (SearxngApiResult r : response.getResults()) {
				if (out.getItems().size() >= limit) {
					break;
				}
				SearxngSearchResultItem item = new SearxngSearchResultItem();
				item.setTitle(r.getTitle());
				item.setUrl(r.getUrl());
				item.setContent(r.getContent());
				out.getItems().add(item);
			}
		}
		return out;
	}

}
