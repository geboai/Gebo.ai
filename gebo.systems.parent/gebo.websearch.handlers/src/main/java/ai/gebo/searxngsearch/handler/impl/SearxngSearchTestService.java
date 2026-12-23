/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.searxngsearch.handler.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.search.service.WebSearchConnectionCheck;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.searxngsearch.handler.model.GSearxngSearchApiCredentials;

/**
 * The connection test of the SearXNG settings, run before they are saved: one
 * search with them (see {@link WebSearchConnectionCheck}).
 */
@Service
public class SearxngSearchTestService {
	private static final Logger LOGGER = LoggerFactory.getLogger(SearxngSearchTestService.class);
	/** The provider's name in the messages */
	public static final String PROVIDER = "SearXNG";
	static final String REFUSED_HINT = "the instance refuses the call: check its API key, if it needs one, and that the JSON format is enabled in its settings (search, formats)";
	private final SearxngSearchApi api;
	private final IGeboSecretsAccessService secretAccessService;

	public SearxngSearchTestService(SearxngSearchApi api, IGeboSecretsAccessService secretAccessService) {
		this.api = api;
		this.secretAccessService = secretAccessService;
	}

	/** Tests settings typed in, not saved yet */
	public <T> OperationStatus<T> test(String baseUrl, String apiKey, T subject) {
		if (baseUrl == null || baseUrl.isBlank()) {
			return WebSearchConnectionCheck.refused(subject, "Missing value", "The address of the SearXNG instance is missing");
		}
		return WebSearchConnectionCheck.check(PROVIDER, subject, () -> api.callApi(baseUrl, apiKey, WebSearchConnectionCheck.TEST_QUERY, 1), REFUSED_HINT);
	}

	/** Tests saved settings, the API key read from the secret they refer to */
	public OperationStatus<GSearxngSearchApiCredentials> test(GSearxngSearchApiCredentials credentials) {
		if (credentials.getSecretCode() == null || credentials.getSecretCode().isBlank()) {
			// an instance open to everyone has no API key
			return test(credentials.getBaseUrl(), null, credentials);
		}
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
			LOGGER.error("Cannot read the SearXNG API key " + credentials.getSecretCode(), e);
			return WebSearchConnectionCheck.refused(credentials, "Credentials access error",
					"Something went wrong reading the stored API key");
		}
		return test(credentials.getBaseUrl(), apiKey, credentials);
	}
}
