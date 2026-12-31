/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.atlassian.confluence.onpremise.client;

import java.net.URLEncoder;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import ai.gebo.architecture.utils.NodesSorterUtil;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceSpacesList;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import lombok.AllArgsConstructor;

/**
 * AI generated comments Provides API methods to interact with Confluence Spaces
 * on-premise.
 */
@AllArgsConstructor
public class OnPremiseConfluenceSpaceApi {
	private static final String REST_API_RELATIVE_URL = "/rest/api/space";
	// Connection instance for interacting with Confluence's API
	protected final OnPremiseConfluenceConnection api;

	/**
	 * Retrieves a list of all Confluence spaces starting at a specific index and
	 * with a set limit.
	 *
	 * @param start the start index for fetching spaces
	 * @param limit the maximum number of spaces to retrieve
	 * @param type  the type of spaces to retrieve, if specified
	 * @return a list of Confluence spaces
	 * @throws GeboRestIntegrationException if there is an issue with the API
	 *                                      request
	 */
	public OnPremiseConfluenceSpacesList getAllSpaces(Integer start, int limit, String type)
			throws GeboRestIntegrationException {
		String relative = REST_API_RELATIVE_URL;
		String url = api.getBaseUrl() + relative;
		if (type != null) {
			url += (urlParameterSeparator(url)) + "type=" + URLEncoder.encode(type);
		}
		if (start != null) {
			url += (urlParameterSeparator(url)) + "start=" + start;
		}
		if (limit > 0) {
			url += (urlParameterSeparator(url)) + "limit=" + limit;
		}
		HttpEntity requestEntity = new HttpEntity<OnPremiseConfluenceSpacesList>(api.createHeaders());
		Class responseType = OnPremiseConfluenceSpacesList.class;
		ResponseEntity<OnPremiseConfluenceSpacesList> response = api.restTemplate.exchange(url, HttpMethod.GET,
				requestEntity, responseType);
		OnPremiseConfluenceSpacesList out = response.getBody();
		sort(out); // Sorts the spaces list before returning
		return out;
	}

	private String urlParameterSeparator(String url) {

		return url.indexOf("?") >= 0 ? "&" : "?";
	}

	/**
	 * Retrieves a specific Confluence space based on the provided key.
	 *
	 * @param key the unique key of the space
	 * @return the Confluence space corresponding to the key
	 * @throws GeboRestIntegrationException if there is an issue with the API
	 *                                      request
	 */
	public OnPremiseConfluenceSpacesList getSpace(String key) throws GeboRestIntegrationException {
		String relative = REST_API_RELATIVE_URL + "?spaceKey=" + URLEncoder.encode(key) + "&expand=homepage";
		String url = api.getBaseUrl() + relative;
		HttpEntity requestEntity = new HttpEntity<OnPremiseConfluenceSpacesList>(api.createHeaders());
		Class responseType = OnPremiseConfluenceSpacesList.class;
		ResponseEntity<OnPremiseConfluenceSpacesList> response = api.restTemplate.exchange(url, HttpMethod.GET,
				requestEntity, responseType);
		OnPremiseConfluenceSpacesList out = response.getBody();
		if (out != null) {
			api.completeWebAddresses(out.getResults());
		}
		return out;
	}

	/**
	 * Sorts the list of Confluence spaces based on their title.
	 *
	 * @param list the list of Confluence spaces to be sorted
	 */
	private void sort(OnPremiseConfluenceSpacesList list) {
		list.setResults(NodesSorterUtil.sort(x -> {
			return x.getTitle();
		}, list.getResults()));

	}
}