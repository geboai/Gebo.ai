/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import java.net.URI;
import java.util.List;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.topology.GeboMicroservice;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver.Strategy;

/** Asks the content services their part of an update of the contents ACL. */
public class ContentsAclUpdatePartsClient {
	private static final Logger LOGGER = LoggerFactory.getLogger(ContentsAclUpdatePartsClient.class);

	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final DiscoveryClient discovery;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String basePath;

	public ContentsAclUpdatePartsClient(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			DiscoveryClient discovery, IGeboCallerTokenPropagator tokenPropagator, String basePath) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.discovery = discovery;
		this.tokenPropagator = tokenPropagator;
		this.basePath = basePath;
	}

	/**
	 * The content services that are running: an installation may have only some of
	 * those of the topology.
	 */
	public List<String> contentServices() {
		return urlResolver.microserviceIdsForMessagingSystemId(GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT)
				.stream().filter(this::isRunning).toList();
	}

	private boolean isRunning(String microserviceId) {
		final boolean running = urlResolver.getStrategy() != Strategy.LOAD_BALANCER
				|| !discovery.getInstances(GeboMicroservice.toDiscoveryServiceId(microserviceId)).isEmpty();
		if (!running) {
			LOGGER.debug("The content service {} is not running: contents it may have are left as they are",
					microserviceId);
		}
		return running;
	}

	/** The content service that keeps the data sources read by a messaging module, null when it is not known. */
	public String contentServiceOf(String moduleId) {
		return urlResolver.topology().forMessagingModuleId(moduleId).map(GeboMicroservice::getMicroserviceId)
				.orElse(null);
	}

	public ContentsAclUpdateStatus getStatus(String microserviceId, ContentsAclUpdateScope scope) {
		return post(microserviceId, "getContentsAclUpdatePartStatus", scope, ContentsAclUpdateStatus.class);
	}

	/** @throws IllegalStateException when the service refuses it, with its reason */
	public ContentsAclUpdatePartProgress start(String microserviceId, ContentsAclUpdateScope scope) {
		try {
			return post(microserviceId, "startContentsAclUpdatePart", scope, ContentsAclUpdatePartProgress.class);
		} catch (WebClientResponseException.Conflict refused) {
			throw new IllegalStateException(refused.getResponseBodyAsString(), refused);
		}
	}

	/** Null when the service does not know the part. */
	public ContentsAclUpdatePartProgress getProgress(String microserviceId, String jobId) {
		return webClient.get()
				.uri(uri(microserviceId, "getContentsAclUpdatePartProgress",
						uri -> uri.queryParam("jobId", "{jobId}").build(jobId)))
				.headers(this::applyToken).accept(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(ContentsAclUpdatePartProgress.class).block();
	}

	/** Null when the service does not know the part. */
	public ContentsAclUpdatePartProgress stop(String microserviceId, String jobId, boolean restore) {
		return webClient.post()
				.uri(uri(microserviceId, "stopContentsAclUpdatePart",
						uri -> uri.queryParam("jobId", "{jobId}").queryParam("restore", "{restore}").build(jobId,
								restore)))
				.headers(this::applyToken).accept(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(ContentsAclUpdatePartProgress.class).block();
	}

	/** Null when the service does not know the part. */
	public ContentsAclUpdatePartProgress complete(String microserviceId, String jobId) {
		return webClient.post()
				.uri(uri(microserviceId, "completeContentsAclUpdatePart",
						uri -> uri.queryParam("jobId", "{jobId}").build(jobId)))
				.headers(this::applyToken).accept(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(ContentsAclUpdatePartProgress.class).block();
	}

	private <T> T post(String microserviceId, String operation, ContentsAclUpdateScope scope, Class<T> answer) {
		LOGGER.debug("{} to {} for {}", operation, microserviceId, scope);
		return webClient.post().uri(uri(microserviceId, operation, uri -> uri.build())).headers(this::applyToken)
				.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(scope).retrieve()
				.bodyToMono(answer).block();
	}

	private URI uri(String microserviceId, String operation, Function<UriBuilder, URI> parameters) {
		final String url = urlResolver.urlForMicroserviceId(microserviceId, basePath + "/" + operation)
				.orElseThrow(() -> new IllegalStateException(microserviceId + " is not in the topology"));
		return parameters.apply(UriComponentsBuilder.fromUriString(url).encode());
	}

	private void applyToken(HttpHeaders headers) {
		final String token = tokenPropagator.currentToken();
		if (StringUtils.hasText(token)) {
			headers.setBearerAuth(token);
		}
	}
}
