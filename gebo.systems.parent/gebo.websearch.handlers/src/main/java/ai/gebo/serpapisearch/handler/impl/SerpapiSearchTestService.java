/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.serpapisearch.handler.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.search.service.WebSearchConnectionCheck;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.serpapisearch.handler.model.GSerpapiSearchApiCredentials;

/**
 * The connection test of the SerpApi settings, run before they are saved: one
 * search with them (see {@link WebSearchConnectionCheck}).
 */
@Service
public class SerpapiSearchTestService {
	private static final Logger LOGGER = LoggerFactory.getLogger(SerpapiSearchTestService.class);
	/** The provider's name in the messages */
	public static final String PROVIDER = "SerpApi";
	static final String REFUSED_HINT = "check the API key, it may be wrong, revoked or not enabled for this API";
	private final SerpapiSearchApi api;
	private final IGeboSecretsAccessService secretAccessService;

	public SerpapiSearchTestService(SerpapiSearchApi api, IGeboSecretsAccessService secretAccessService) {
		this.api = api;
		this.secretAccessService = secretAccessService;
	}

	/** Tests settings typed in, not saved yet */
	public <T> OperationStatus<T> test(String apiKey, T subject) {
		return WebSearchConnectionCheck.check(PROVIDER, subject, () -> api.callApi(apiKey, WebSearchConnectionCheck.TEST_QUERY, 1, null, null, null, null), REFUSED_HINT);
	}

	/** Tests saved settings, the API key read from the secret they refer to */
	public OperationStatus<GSerpapiSearchApiCredentials> test(GSerpapiSearchApiCredentials credentials) {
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
			LOGGER.error("Cannot read the SerpApi API key " + credentials.getSecretCode(), e);
			return WebSearchConnectionCheck.refused(credentials, "Credentials access error",
					"Something went wrong reading the stored API key");
		}
		return test(apiKey, credentials);
	}
}
