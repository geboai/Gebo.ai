/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contents;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.architecture.documents.access.IGDocumentContentStreamer;
import ai.gebo.architecture.documents.cache.client.DocumentContentStreamerWithCacheRestClient;
import ai.gebo.architecture.documents.cache.client.config.DocumentsCacheClientProperties;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.systems.abstraction.layer.impl.GMonolithicDocumentContentStreamerImpl;

/**
 * The reading of the contents in brain. The client of the chunker's cache leaves its
 * place to the streamer of the content handlers, that brain has in its classpath with the
 * hierarchy of the contents and cannot use.
 */
@Configuration
public class BrainContentsConfig {
	@Bean
	@Primary
	public IGDocumentContentStreamer brainDocumentContentStreamer(GMonolithicDocumentContentStreamerImpl here,
			@Qualifier("documentsCacheClientWebClient") WebClient documentsCacheClientWebClient,
			GeboMicroserviceUrlResolver urlResolver, DocumentsCacheClientProperties properties,
			IGeboCallerTokenPropagator tokenPropagator, ISearchServiceRepositoryPattern searchServices) {
		return new BrainDocumentContentStreamer(here,
				new DocumentContentStreamerWithCacheRestClient(documentsCacheClientWebClient, urlResolver,
						properties.getMicroserviceId(), tokenPropagator),
				searchServices);
	}
}
