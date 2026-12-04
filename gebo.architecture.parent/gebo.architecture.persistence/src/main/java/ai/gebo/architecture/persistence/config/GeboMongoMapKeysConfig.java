/*
 * Copyright (c) 2025+ Gebo.ai
 * Licensed under the Mozilla Public License 2.0 (MPL 2.0) with Data Protection Clauses.
 * See LICENSE file in the project root for full license information.
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 */
package ai.gebo.architecture.persistence.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;

/**
 * Map keys with dots are stored as they are. A map keyed by a path, a host name or a
 * file name (a share like /opt/gebo.ai/shares, a server like files.example.com) is
 * otherwise refused on save ("Map key ... contains dots but no replacement was
 * configured"). MongoDB stores field names with dots since 5.0; no query of Gebo reads a
 * map entry by its key as a path. Keys without dots, and the documents already stored,
 * are written and read as before.
 * <p>
 * Applied to every {@link MappingMongoConverter}: the one Spring Boot configures and
 * the one {@link MongoConfig} declares.
 */
@Configuration
public class GeboMongoMapKeysConfig {

	private static final Logger LOGGER = LoggerFactory.getLogger(GeboMongoMapKeysConfig.class);

	@Bean
	static BeanPostProcessor geboMongoMapKeysPreserver() {
		return new MapKeysPreserver();
	}

	/** Sets every Mongo mapping converter to store map keys with dots as they are. */
	static class MapKeysPreserver implements BeanPostProcessor {
		@Override
		public Object postProcessAfterInitialization(Object bean, String beanName) {
			if (bean instanceof MappingMongoConverter converter) {
				converter.preserveMapKeys(true);
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Mongo converter " + beanName + ": map keys with dots stored as they are");
				}
			}
			return bean;
		}
	}
}
