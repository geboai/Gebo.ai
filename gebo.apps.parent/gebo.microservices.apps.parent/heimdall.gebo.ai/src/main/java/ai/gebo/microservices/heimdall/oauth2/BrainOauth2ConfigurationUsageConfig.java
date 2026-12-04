/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.heimdall.oauth2;

import java.time.Duration;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webclient.WebClientCustomizer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.microservices.cluster.config.GeboClusterClientConfigSupport;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.config.GeboMicroservicesTopologyProperties;
import ai.gebo.security.services.IGeboSystemUserService;

/**
 * Wires {@link BrainOauth2ConfigurationUsage}, the one call heimdall makes to
 * another service.
 *
 * <p>
 * Brain is reached as the other services reach heimdall (see
 * {@link GeboClusterClientConfigSupport}): through the topology, with a
 * load-balanced WebClient, unless the topology is switched off; then at
 * {@code ai.gebo.oauth2.uses.client.base-url}, with a plain one.
 * </p>
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(BrainOauth2ConfigurationUsesClientProperties.class)
public class BrainOauth2ConfigurationUsageConfig {

	static final String WEB_CLIENT_BUILDER_BEAN = "brainOauth2ConfigurationUsesLbWebClientBuilder";
	static final String WEB_CLIENT_BEAN = "brainOauth2ConfigurationUsesWebClient";
	/** The property brain's address is bound from when the topology is off. */
	static final String BASE_URL_PROPERTY = BrainOauth2ConfigurationUsesClientProperties.PREFIX + ".base-url";
	/** The property the wait for brain's answer is bound from. */
	static final String TIMEOUT_PROPERTY = BrainOauth2ConfigurationUsesClientProperties.PREFIX + ".timeout";

	/**
	 * A dedicated {@link LoadBalanced @LoadBalanced} builder, so that brain's
	 * discovery service-id ({@code brain-gebo-ai}) is resolved to a live instance
	 * rather than looked up in the DNS. Only with the topology on.
	 */
	@Bean(name = WEB_CLIENT_BUILDER_BEAN)
	@ConditionalOnProperty(prefix = GeboMicroservicesTopologyProperties.PREFIX, name = GeboMicroservicesTopologyProperties.ENABLED, havingValue = "true", matchIfMissing = true)
	@LoadBalanced
	public WebClient.Builder brainOauth2ConfigurationUsesLbWebClientBuilder(
			ObjectProvider<WebClientCustomizer> customizers) {
		return GeboClusterClientConfigSupport.customizedWebClientBuilder(customizers);
	}

	@Bean(name = WEB_CLIENT_BEAN)
	@ConditionalOnProperty(prefix = GeboMicroservicesTopologyProperties.PREFIX, name = GeboMicroservicesTopologyProperties.ENABLED, havingValue = "true", matchIfMissing = true)
	public WebClient brainOauth2ConfigurationUsesWebClient(
			@Qualifier(WEB_CLIENT_BUILDER_BEAN) WebClient.Builder builder) {
		return builder.build();
	}

	/**
	 * With the topology off, brain's {@code base-url} is a real address, called with
	 * a plain WebClient: a load-balanced one would look its host up as a discovery
	 * service-id, and find none.
	 */
	@Bean(name = WEB_CLIENT_BEAN)
	@ConditionalOnProperty(prefix = GeboMicroservicesTopologyProperties.PREFIX, name = GeboMicroservicesTopologyProperties.ENABLED, havingValue = "false")
	public WebClient brainOauth2ConfigurationUsesDirectWebClient(ObjectProvider<WebClientCustomizer> customizers) {
		return GeboClusterClientConfigSupport.customizedWebClientBuilder(customizers).build();
	}

	@Bean
	public BrainOauth2ConfigurationUsage brainOauth2ConfigurationUsage(
			@Qualifier(WEB_CLIENT_BEAN) WebClient webClient,
			ObjectProvider<GeboMicroserviceUrlResolver> topologyResolver, IGeboSystemUserService systemUserService,
			BrainOauth2ConfigurationUsesClientProperties properties) {
		Duration timeout = properties.getTimeout();
		if (timeout == null || timeout.isZero() || timeout.isNegative()) {
			throw new IllegalStateException(TIMEOUT_PROPERTY + " must be positive, it is " + timeout);
		}
		GeboMicroserviceUrlResolver urlResolver = GeboClusterClientConfigSupport.ownerUrlResolver(topologyResolver,
				properties.getMicroserviceId(), properties.getBaseUrl(), BASE_URL_PROPERTY);
		return new BrainOauth2ConfigurationUsage(webClient, urlResolver, systemUserService::createToken,
				properties.getMicroserviceId(), properties.getBasePath(), timeout);
	}
}
