/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.repository.GNestdaddySearchApiCredentialsRepository;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * The NestDaddy settings every NestDaddy searcher shares: one API key, stored as a
 * secret. Every searcher (web search, news search, news feeds) is enabled exactly
 * when they are stored.
 */
@Service
public class NestdaddyCredentials {
	private static final Logger LOGGER = LoggerFactory.getLogger(NestdaddyCredentials.class);
	private final GNestdaddySearchApiCredentialsRepository repository;
	private final IGeboSecretsAccessService secretAccessService;

	public NestdaddyCredentials(GNestdaddySearchApiCredentialsRepository repository,
			IGeboSecretsAccessService secretAccessService) {
		this.repository = repository;
		this.secretAccessService = secretAccessService;
	}

	/** Whether the NestDaddy settings are stored */
	public boolean isConfigured() {
		return repository.count() > 0l;
	}

	/** The API key of the first settings stored, null when none is */
	public String apiKey() throws SearchServiceException {
		List<GNestdaddySearchApiCredentials> configs = this.repository.findAll();
		if (configs.isEmpty()) {
			LOGGER.debug("apiKey() no NestDaddy settings stored");
			return null;
		}
		try {
			AbstractGeboSecretContent secret = this.secretAccessService
					.getSecretContentById(configs.get(0).getSecretCode());
			if (secret instanceof GeboTokenContent tokenContent) {
				return tokenContent.getToken();
			}
			throw new SearchServiceException("NestDaddy credentials of the wrong format");
		} catch (GeboCryptSecretException e) {
			throw new SearchServiceException("Error reading nestdaddy credentials", e);
		}
	}
}
