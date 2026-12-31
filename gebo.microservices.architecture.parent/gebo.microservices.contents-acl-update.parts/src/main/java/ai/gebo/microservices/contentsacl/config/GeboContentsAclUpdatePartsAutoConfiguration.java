/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.webclient.WebClientCustomizer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.acl.IGIngestedChunksAclUpdater.StoreKind;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.cluster.config.GeboClusterClientConfigSupport;
import ai.gebo.microservices.cluster.config.GeboClusterCommonsAutoConfiguration;
import ai.gebo.microservices.contentsacl.RestIngestedChunksAclUpdater;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.config.GeboMicroservicesTopologyAutoConfiguration;

/**
 * Lets a content service change the ACL of the chunks of its documents, which are in
 * the stores of other services.
 */
@AutoConfiguration(after = { GeboMicroservicesTopologyAutoConfiguration.class,
		GeboClusterCommonsAutoConfiguration.class })
@ConditionalOnBean(GeboMicroserviceUrlResolver.class)
public class GeboContentsAclUpdatePartsAutoConfiguration {
	static final String WEB_CLIENT_BUILDER_BEAN = "geboIngestedChunksAclLbWebClientBuilder";
	private static final String BASE_PATH = "${ai.gebo.acl.contents-update.chunks-cluster-base-path:api/cluster/IngestedChunksAclController}";

	@Bean(name = WEB_CLIENT_BUILDER_BEAN)
	@LoadBalanced
	public WebClient.Builder geboIngestedChunksAclLbWebClientBuilder(ObjectProvider<WebClientCustomizer> customizers) {
		return GeboClusterClientConfigSupport.customizedWebClientBuilder(customizers);
	}

	@Bean
	public RestIngestedChunksAclUpdater remoteVectorsAclUpdater(
			@Qualifier(WEB_CLIENT_BUILDER_BEAN) WebClient.Builder builder, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, @Value(BASE_PATH) String basePath) {
		return new RestIngestedChunksAclUpdater(StoreKind.VECTORS, GStandardModulesConstraints.VECTORIZATOR_MODULE,
				basePath, builder.build(), urlResolver, tokenPropagator);
	}

	@Bean
	public RestIngestedChunksAclUpdater remoteFullTextAclUpdater(
			@Qualifier(WEB_CLIENT_BUILDER_BEAN) WebClient.Builder builder, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, @Value(BASE_PATH) String basePath) {
		return new RestIngestedChunksAclUpdater(StoreKind.FULL_TEXT, GStandardModulesConstraints.FULLTEXT_MODULE,
				basePath, builder.build(), urlResolver, tokenPropagator);
	}
}
