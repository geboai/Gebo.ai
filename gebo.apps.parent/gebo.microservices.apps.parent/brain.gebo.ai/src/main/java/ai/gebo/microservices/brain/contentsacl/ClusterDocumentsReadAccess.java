/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.knowledgebase.repositories.access.DocumentsReadAccessQuery;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsReadAccess;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * The access to the documents in the cluster: the content services keep them, each is
 * asked for its own, all at the same time. A document no service says is readable is not:
 * the documents of a service that does not answer are left out until it does.
 */
public class ClusterDocumentsReadAccess implements IGDocumentsReadAccess {
	private static final Logger LOGGER = LoggerFactory.getLogger(ClusterDocumentsReadAccess.class);
	private static final ParameterizedTypeReference<Set<String>> CODES = new ParameterizedTypeReference<>() {
	};

	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final ContentsAclUpdatePartsClient contentServices;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String basePath;

	public ClusterDocumentsReadAccess(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			ContentsAclUpdatePartsClient contentServices, IGeboCallerTokenPropagator tokenPropagator, String basePath) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.contentServices = contentServices;
		this.tokenPropagator = tokenPropagator;
		this.basePath = basePath;
	}

	@Override
	public Set<String> readable(Collection<String> documentCodes, List<Integer> readerAliases) {
		final List<String> asked = documentCodes == null ? List.of()
				: documentCodes.stream().filter(Objects::nonNull).distinct().toList();
		if (asked.isEmpty() || readerAliases == null || readerAliases.isEmpty()) {
			return Set.of();
		}
		final DocumentsReadAccessQuery query = new DocumentsReadAccessQuery(asked, readerAliases);
		final List<String> services = contentServices.contentServices();
		// of this thread: the calls are made on others
		final String token = tokenPropagator.currentToken();
		final Set<String> readable = new LinkedHashSet<>();
		Flux.fromIterable(services).flatMap(service -> ask(service, query, token), Math.max(1, services.size()))
				.collectList().block().forEach(readable::addAll);
		readable.retainAll(asked);
		LOGGER.debug("readable(...): {} of {} document(s), asked to {}", readable.size(), asked.size(), services);
		return readable;
	}

	/** Those not readable: their parents are known only where they are kept. */
	@Override
	public Set<String> hiddenFromSearch(Collection<String> documentCodes, List<Integer> readerAliases) {
		final Set<String> hidden = new LinkedHashSet<>();
		if (documentCodes != null) {
			documentCodes.stream().filter(Objects::nonNull).forEach(hidden::add);
		}
		hidden.removeAll(readable(hidden, readerAliases));
		return hidden;
	}

	private Mono<Set<String>> ask(String service, DocumentsReadAccessQuery query, String token) {
		return Mono.justOrEmpty(urlResolver.urlForMicroserviceId(service, basePath + "/findReadableDocuments"))
				.flatMap(url -> webClient.post().uri(url).headers(headers -> {
					if (StringUtils.hasText(token)) {
						headers.setBearerAuth(token);
					}
				}).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(query)
						.retrieve().bodyToMono(CODES))
				.onErrorResume(failure -> {
					LOGGER.warn("The content service {} does not tell which documents may be read: its documents are"
							+ " left out ({})", service, failure.toString());
					return Mono.empty();
				});
	}
}
