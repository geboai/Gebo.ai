/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;

import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Asks the same thing to the content services that are running, all at the same time, on
 * behalf of the user: brain does not know which of them keeps a document. A service that
 * does not answer is as one that has nothing.
 */
class ContentServicesQuestions {
	private static final Logger LOGGER = LoggerFactory.getLogger(ContentServicesQuestions.class);
	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final ContentsAclUpdatePartsClient contentServices;
	private final IGeboCallerTokenPropagator tokenPropagator;

	ContentServicesQuestions(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			ContentsAclUpdatePartsClient contentServices, IGeboCallerTokenPropagator tokenPropagator) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.contentServices = contentServices;
		this.tokenPropagator = tokenPropagator;
	}

	/** The answers, in the order of the services. */
	<T> List<T> ask(String path, Object question, ParameterizedTypeReference<T> answer) {
		final List<String> services = contentServices.contentServices();
		// of this thread: the calls are made on others
		final String token = tokenPropagator.currentToken();
		LOGGER.debug("{} asked to {}", path, services);
		return Flux.fromIterable(services).flatMapSequential(service -> askOne(service, path, question, answer, token),
				Math.max(1, services.size())).collectList().block();
	}

	private <T> Mono<T> askOne(String service, String path, Object question, ParameterizedTypeReference<T> answer,
			String token) {
		return Mono.justOrEmpty(urlResolver.urlForMicroserviceId(service, path))
				.flatMap(url -> webClient.post().uri(url).headers(headers -> {
					if (StringUtils.hasText(token)) {
						headers.setBearerAuth(token);
					}
				}).contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(question)
						.retrieve().bodyToMono(answer))
				.onErrorResume(failure -> {
					LOGGER.warn("The content service {} does not answer to {}: its documents are left out ({})", service,
							path, failure.toString());
					return Mono.empty();
				});
	}
}
