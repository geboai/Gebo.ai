/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl;

import java.net.URI;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.acl.IGIngestedChunksAclUpdater;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.cluster.chunksacl.IngestedChunksAcl;
import ai.gebo.microservices.topology.GeboMicroservice;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;

/** Changes the ACL of the chunks kept by another service of the cluster. */
public class RestIngestedChunksAclUpdater implements IGIngestedChunksAclUpdater {
	private static final Logger LOGGER = LoggerFactory.getLogger(RestIngestedChunksAclUpdater.class);

	private final StoreKind storeKind;
	private final String moduleId;
	private final String basePath;
	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final IGeboCallerTokenPropagator tokenPropagator;

	/** @param moduleId the messaging module of the service that keeps the stores of this kind */
	public RestIngestedChunksAclUpdater(StoreKind storeKind, String moduleId, String basePath,
			WebClient webClient, GeboMicroserviceUrlResolver urlResolver, IGeboCallerTokenPropagator tokenPropagator) {
		this.storeKind = storeKind;
		this.moduleId = moduleId;
		this.basePath = basePath;
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
	}

	@Override
	public StoreKind getStoreKind() {
		return storeKind;
	}

	/** The service that keeps the stores, null when the cluster has none. */
	private String owner() {
		return urlResolver.topology().forMessagingModuleId(moduleId).map(GeboMicroservice::getMicroserviceId)
				.orElse(null);
	}

	private <T> T ask(String owner, String operation, List<String> documentCodes, List<Integer> aclAliases,
			Class<T> answer) {
		LOGGER.debug("{} of {} documents to {}", operation, documentCodes.size(), owner);
		final String url = urlResolver.urlForMicroserviceId(owner, basePath + "/" + operation).orElseThrow();
		final T answered = webClient.post().uri(URI.create(url)).headers(headers -> {
			final String token = tokenPropagator.currentToken();
			if (StringUtils.hasText(token)) {
				headers.setBearerAuth(token);
			}
		}).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
				.bodyValue(new IngestedChunksAcl(storeKind, documentCodes, aclAliases)).retrieve().bodyToMono(answer)
				.block();
		if (answered == null) {
			throw new IllegalStateException(owner + " gave no answer to " + operation);
		}
		return answered;
	}

	@Override
	public void setAcl(List<String> documentCodes, List<Integer> aclAliases) {
		final String owner = owner();
		if (owner != null && ask(owner, "setIngestedChunksAcl", documentCodes, aclAliases, Boolean.class)) {
			return;
		}
		if (storeKind == StoreKind.VECTORS) {
			throw new IllegalStateException("No service of the cluster has a vector store to update");
		}
		LOGGER.debug("No service of the cluster has a store of kind {}: no chunks there", storeKind);
	}

	@Override
	public long countWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases) {
		final String owner = owner();
		return owner != null
				? ask(owner, "countIngestedChunksWithOtherAcl", documentCodes, aclAliases, Long.class)
				: 0;
	}
}
