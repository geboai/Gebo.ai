/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.handler_resolver.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import ai.gebo.architecture.environment.conditional.ConditionalOnMicroservices;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.microservices.handler_resolver.TopologyDataSourceToMessagingComponentResolverService;
import ai.gebo.microservices.topology.GeboDataSourceHandlerModules;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;
import ai.gebo.microservices.topology.config.GeboMicroservicesTopologyAutoConfiguration;

/**
 * Publishes, in the microservices architecture, the topology-driven
 * {@link IGDataSourceToMessagingComponentResolverService}: on every service that
 * has the topology, unless one is defined already.
 */
@AutoConfiguration(after = GeboMicroservicesTopologyAutoConfiguration.class)
@ConditionalOnMicroservices
@ConditionalOnBean({ GeboDataSourceHandlerModules.class, GeboMicroservicesTopology.class })
public class GeboDataSourceResolverAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean(IGDataSourceToMessagingComponentResolverService.class)
	public IGDataSourceToMessagingComponentResolverService topologyDataSourceToMessagingComponentResolverService(
			GeboDataSourceHandlerModules handlerModules, GeboMicroservicesTopology topology) {
		return new TopologyDataSourceToMessagingComponentResolverService(handlerModules, topology);
	}
}
