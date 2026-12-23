/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.googlesearch.handler.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.search.service.WebSearchConnectionCheck;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.googlesearch.handler.model.GoogleSearchRequest;
import ai.gebo.googlesearch.handler.model.GGoogleSearchApiCredentials;

/**
 * The connection test of the Google Search settings, run before they are saved: one
 * search with them (see {@link WebSearchConnectionCheck}).
 */
@Service
public class GoogleSearchTestService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GoogleSearchTestService.class);
	/** The provider's name in the messages */
	public static final String PROVIDER = "Google Search";
	static final String REFUSED_HINT = "check the API key, that the Custom Search JSON API is enabled for its Google Cloud project, and the search engine id";
	private final GoogleSearchApi api;
	private final IGeboSecretsAccessService secretAccessService;

	public GoogleSearchTestService(GoogleSearchApi api, IGeboSecretsAccessService secretAccessService) {
		this.api = api;
		this.secretAccessService = secretAccessService;
	}

	/** Tests settings typed in, not saved yet */
	public <T> OperationStatus<T> test(String apiKey, String customSearchEngineId, T subject) {
		if (customSearchEngineId == null || customSearchEngineId.isBlank()) {
			return WebSearchConnectionCheck.refused(subject, "Missing value", "The custom search engine id is missing");
		}
		return WebSearchConnectionCheck.check(PROVIDER, subject, () -> {
			if (apiKey == null || apiKey.isBlank()) {
				throw new IllegalArgumentException("apiKey must be provided");
			}
			final GoogleSearchRequest request = new GoogleSearchRequest();
			request.setQuery(WebSearchConnectionCheck.TEST_QUERY);
			request.setTopN(1);
			api.search(apiKey, customSearchEngineId, request);
		}, REFUSED_HINT);
	}

	/** Tests saved settings, the API key read from the secret they refer to */
	public OperationStatus<GGoogleSearchApiCredentials> test(GGoogleSearchApiCredentials credentials) {
		final String apiKey;
		try {
			final AbstractGeboSecretContent secret = credentials.getSecretCode() != null
					? secretAccessService.getSecretContentById(credentials.getSecretCode())
					: null;
			if (!(secret instanceof GeboTokenContent token)) {
				return WebSearchConnectionCheck.refused(credentials, "No API key",
						"The settings refer to no stored API key");
			}
			apiKey = token.getToken();
		} catch (GeboCryptSecretException e) {
			LOGGER.error("Cannot read the Google Search API key " + credentials.getSecretCode(), e);
			return WebSearchConnectionCheck.refused(credentials, "Credentials access error",
					"Something went wrong reading the stored API key");
		}
		return test(apiKey, credentials.getCustomSearchEngineId(), credentials);
	}
}
