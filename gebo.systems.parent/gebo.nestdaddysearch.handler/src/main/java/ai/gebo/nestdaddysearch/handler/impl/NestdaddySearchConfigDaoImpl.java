/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.patterns.IGRuntimeConfigurationDao;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.model.NestdaddySearchConfig;
import ai.gebo.nestdaddysearch.handler.repository.GNestdaddySearchApiCredentialsRepository;

@Service
public class NestdaddySearchConfigDaoImpl implements IGRuntimeConfigurationDao<NestdaddySearchConfig> {
	private static final Logger LOGGER = LoggerFactory.getLogger(NestdaddySearchConfigDaoImpl.class);

	@Autowired
	GNestdaddySearchApiCredentialsRepository repository;
	@Autowired
	IGeboSecretsAccessService secretService;

	@Override
	public List<NestdaddySearchConfig> getConfigurations() {
		List<GNestdaddySearchApiCredentials> list = repository.findAll();
		List<NestdaddySearchConfig> configs = new ArrayList<NestdaddySearchConfig>();
		try {
			for (GNestdaddySearchApiCredentials x : list) {
				AbstractGeboSecretContent data = secretService.getSecretContentById(x.getSecretCode());
				NestdaddySearchConfig config = new NestdaddySearchConfig();
				config.setApiKey(((GeboTokenContent) data).getToken());
				config.setEnabled(true);
				configs.add(config);
			}
		} catch (Throwable th) {
			LOGGER.error("Error in reading nestdaddy search config", th);
		}
		return configs;
	}

	@Override
	public NestdaddySearchConfig findByCode(String code) {
		return null;
	}
}
