/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.microservices.security.client;

import java.net.URI;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.services.IGExternalTokenSessionDirectory;

/**
 * Which session a provider token belongs to, asked of the service that completes
 * the single sign-on logins (heimdall).
 *
 * <p>
 * A login hands out the provider's token and, as the provider renews it, the
 * tokens that follow: all of one session, which a logout ends. Only heimdall
 * knows that. A service that does not own the security store took each token for
 * a session of its own: the sessions list grew one line per token and service,
 * and the logout of the login was asked about under a session nobody had
 * revoked. With this directory, such a service files the token under the session
 * of its login, as heimdall does (heimdall does not package this module).
 * </p>
 *
 * <ul>
 * <li>An answer is kept for a short time per token, "none" included: a token of
 * another application of the provider is a session of its own, and is not asked
 * about at every request.</li>
 * <li>When heimdall does not answer, the token is taken for a session of its
 * own, and nothing is kept. It is not accepted for that: whether it was revoked
 * is asked of heimdall too, and that answer missing refuses it.</li>
 * </ul>
 */
public class RestExternalTokenSessionDirectory implements IGExternalTokenSessionDirectory {
	private static final Logger LOGGER = LoggerFactory.getLogger(RestExternalTokenSessionDirectory.class);
	private static final ParameterizedTypeReference<Map<String, Object>> ANSWER = new ParameterizedTypeReference<>() {
	};
	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String microserviceId;
	private final String basePath;
	private final GeboTtlCache cache;

	public RestExternalTokenSessionDirectory(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, String microserviceId, String basePath, GeboTtlCache cache) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath);
		this.cache = cache;
	}

	@Override
	public String sessionIdOfToken(String tokenId) {
		if (tokenId == null) {
			return null;
		}
		try {
			return cache.get(tokenId, () -> ask(tokenId));
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot ask {} which session a provider token belongs to, it is taken for a session of "
					+ "its own: {}", microserviceId, e.getMessage());
			return null;
		}
	}

	private String ask(String tokenId) {
		Map<String, Object> answer = webClient.post().uri(uri("findSessionOfExternalToken"))
				.headers(this::applyCallerToken).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON).bodyValue(Map.of("tokenId", tokenId)).retrieve()
				.bodyToMono(ANSWER).block();
		if (answer == null) {
			throw new IllegalStateException("no answer");
		}
		Object sessionId = answer.get("sessionId");
		String session = sessionId != null && StringUtils.hasText(sessionId.toString()) ? sessionId.toString()
				: null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{} says the provider token {} is of session {}", microserviceId, tokenId, session);
		}
		return session;
	}

	private void applyCallerToken(HttpHeaders headers) {
		String token = tokenPropagator.currentToken();
		if (StringUtils.hasText(token)) {
			headers.setBearerAuth(token);
		}
	}

	private URI uri(String endpoint) {
		return UriComponentsBuilder.fromUriString(baseUrl() + "/" + basePath + "/" + endpoint).build().encode()
				.toUri();
	}

	private String baseUrl() {
		Optional<String> baseUrl = urlResolver.baseUrlForMicroserviceId(microserviceId);
		return baseUrl.orElseThrow(() -> new IllegalStateException("Cannot resolve the base url of the security "
				+ "microservice '" + microserviceId + "'"));
	}

	private static String trimSlashes(String path) {
		String trimmed = path == null ? "" : path.trim();
		while (trimmed.startsWith("/")) {
			trimmed = trimmed.substring(1);
		}
		while (trimmed.endsWith("/")) {
			trimmed = trimmed.substring(0, trimmed.length() - 1);
		}
		return trimmed;
	}
}
