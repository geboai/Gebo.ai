/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webclient.WebClientCustomizer;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.aclupdate.ContentsAclUpdateConfig;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdateService;
import ai.gebo.core.contents.security.services.impl.KnowledgeContentAclPolicy;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsLookup;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.cluster.config.GeboClusterClientConfigSupport;
import ai.gebo.microservices.topology.GeboDataSourceHandlerModules;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;

/**
 * The update of the contents ACL and the access to the documents in the cluster: brain
 * has the hierarchy, the content services the contents.
 */
@Configuration
public class BrainContentsAclUpdateConfig {
	static final String WEB_CLIENT_BUILDER_BEAN = "geboContentsAclUpdateLbWebClientBuilder";

	@Bean(name = WEB_CLIENT_BUILDER_BEAN)
	@LoadBalanced
	public WebClient.Builder geboContentsAclUpdateLbWebClientBuilder(ObjectProvider<WebClientCustomizer> customizers) {
		return GeboClusterClientConfigSupport.customizedWebClientBuilder(customizers);
	}

	@Bean
	public ContentsAclUpdatePartsClient contentsAclUpdatePartsClient(
			@Qualifier(WEB_CLIENT_BUILDER_BEAN) WebClient.Builder builder, GeboMicroserviceUrlResolver urlResolver,
			DiscoveryClient discovery, IGeboCallerTokenPropagator tokenPropagator,
			@Value("${ai.gebo.acl.contents-update.parts-cluster-base-path:api/cluster/ContentsAclUpdatePartController}") String basePath) {
		return new ContentsAclUpdatePartsClient(builder.build(), urlResolver, discovery, tokenPropagator, basePath);
	}

	@Bean
	ContentServicesQuestions contentServicesQuestions(@Qualifier(WEB_CLIENT_BUILDER_BEAN) WebClient.Builder builder,
			GeboMicroserviceUrlResolver urlResolver, ContentsAclUpdatePartsClient contentServices,
			IGeboCallerTokenPropagator tokenPropagator) {
		// the records of many documents do not fit the 256 KB an answer is limited to by default
		final WebClient webClient = builder.clone().codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(-1)).build();
		return new ContentServicesQuestions(webClient, urlResolver, contentServices, tokenPropagator);
	}

	/**
	 * Takes the place of those that look for the documents, and for their parents, in the
	 * database of the service itself.
	 */
	@Bean
	@Primary
	public ClusterDocumentsReadAccess clusterDocumentsReadAccess(ContentServicesQuestions questions,
			@Value("${ai.gebo.acl.documents-read-access.cluster-base-path:api/cluster/DocumentsReadAccessController}") String basePath) {
		return new ClusterDocumentsReadAccess(questions, basePath);
	}

	/** Takes the place of the one that reads the documents from the database of the service itself. */
	@Bean
	@Primary
	public IGDocumentsLookup clusterDocumentsLookup(ContentServicesQuestions questions,
			@Value("${ai.gebo.acl.documents-lookup.cluster-base-path:api/cluster/DocumentsLookupController}") String basePath) {
		return new ClusterDocumentsLookup(questions, basePath);
	}

	/** Takes the place of the one that updates the contents kept by the service itself: brain keeps none. */
	@Bean
	@Primary
	public IGContentsAclUpdateService clusterContentsAclUpdateService(IGPersistentObjectManager persistence,
			KnowledgeContentAclPolicy hierarchy, GeboDataSourceHandlerModules handlerModules,
			ContentsAclUpdatePartsClient parts, ContentsAclUpdateConfig config) {
		return new ClusterContentsAclUpdateServiceImpl(persistence, hierarchy, handlerModules, parts, config);
	}
}
