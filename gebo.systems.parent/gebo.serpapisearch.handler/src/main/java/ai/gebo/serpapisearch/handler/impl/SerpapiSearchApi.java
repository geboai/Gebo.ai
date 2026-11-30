/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.serpapisearch.handler.impl;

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
import ai.gebo.serpapisearch.handler.model.SerpapiApiResponse;
import ai.gebo.serpapisearch.handler.model.SerpapiApiResponse.SerpapiOrganicResult;
import ai.gebo.serpapisearch.handler.model.SerpapiSearchRequest;
import ai.gebo.serpapisearch.handler.model.SerpapiSearchResultItem;
import ai.gebo.serpapisearch.handler.model.SerpapiSearchResults;

/**
 * Thin REST client for SerpApi (search.json) + the LLM tool factory. SerpApi
 * returns real search-engine results; auth is the {@code api_key} query param.
 * The query is percent-encoded via {@code encode().build()}.
 */
@Service
public class SerpapiSearchApi {
	private static final Logger LOGGER = LoggerFactory.getLogger(SerpapiSearchApi.class);
	public static final String SERPAPI_SEARCH_URL = "https://serpapi.com/search.json";
	private static final int DEFAULT_NUM = 5;
	private static final String DEFAULT_ENGINE = "google";

	private final RestTemplateWrapperService restTemplateService;

	/**
	 * The provider is called with an HTTP client of its own, whose connect and read
	 * timeouts are the search calls' ones (see {@link SearchCallsConfig}): a provider not
	 * answering on a sloppy network does not hold the search forever.
	 */
	@Autowired
	public SerpapiSearchApi(SearchCallsConfig searchCalls, RestTemplateWrapperService sharedClient) {
		// the shared client's settings, its observation of the calls among them, with the
		// search calls' timeouts
		this(sharedClient.timingOut(searchCalls.httpConnectTimeout(), searchCalls.httpReadTimeout()));
	}

	SerpapiSearchApi(RestTemplateWrapperService restTemplateService) {
		this.restTemplateService = restTemplateService;
	}

	/** This API called with an HTTP client of its own whose timeouts are the call parameters'. */
	SerpapiSearchApi using(SearchCallParameters parameters) {
		return new SerpapiSearchApi(restTemplateService.timingOut(parameters.connectTimeout(), parameters.readTimeout()));
	}

	SerpapiApiResponse callApi(String apiKey, String query, Integer topN, String engine, String gl, String hl,
			String tbs) throws GeboRestIntegrationException {
		if (query == null || query.isBlank()) {
			throw new IllegalArgumentException("query must be provided");
		}
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalArgumentException("apiKey must be provided");
		}
		// The values are URI variables, encoded strictly: a '+' of the query ("C++") goes out
		// as %2B, which a query string would otherwise read as a space. The URI is handed
		// over as it is: as a string the wrapper encoded it a second time, and a space went
		// out as %2520.
		Map<String, Object> values = new LinkedHashMap<>();
		values.put("engine", StringUtils.hasText(engine) ? engine : DEFAULT_ENGINE);
		values.put("q", query);
		values.put("num", topN != null && topN > 0 ? topN : DEFAULT_NUM);
		values.put("api_key", apiKey);
		if (StringUtils.hasText(gl)) {
			values.put("gl", gl);
		}
		if (StringUtils.hasText(hl)) {
			values.put("hl", hl);
		}
		if (StringUtils.hasText(tbs)) {
			values.put("tbs", tbs);
		}
		UriComponentsBuilder b = UriComponentsBuilder.fromUriString(SERPAPI_SEARCH_URL);
		values.keySet().forEach(name -> b.queryParam(name, "{" + name + "}"));
		URI uri = b.encode().buildAndExpand(values).toUri();

		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(List.of(MediaType.APPLICATION_JSON));
		ResponseEntity<SerpapiApiResponse> resp = restTemplateService.exchange(
				new RequestEntity<Object>(headers, HttpMethod.GET, uri),
				new ParameterizedTypeReference<SerpapiApiResponse>() {
				});
		return resp.getBody();
	}

	SerpapiSearchResults search(String apiKey, SerpapiSearchRequest request) throws GeboRestIntegrationException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Calling serpapi search with:" + request.getQuery());
		}
		SerpapiApiResponse response = callApi(apiKey, request.getQuery(), request.getTopN(), request.getEngine(),
				request.getGl(), request.getHl(), request.getTbs());
		SerpapiSearchResults out = new SerpapiSearchResults();
		if (response != null && response.getOrganic_results() != null) {
			for (SerpapiOrganicResult r : response.getOrganic_results()) {
				SerpapiSearchResultItem item = new SerpapiSearchResultItem();
				item.setTitle(r.getTitle());
				item.setUrl(r.getLink());
				item.setContent(r.getSnippet());
				out.getItems().add(item);
			}
		}
		return out;
	}

}
