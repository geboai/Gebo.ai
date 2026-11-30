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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.services.IGIssuedTokenRevocationChecker;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * Whether a token was revoked, asked of the service that keeps the revocations
 * (heimdall: its sessions and its generated API keys).
 *
 * <p>
 * A service that does not own the users validates a token locally, by its
 * signature, and before this checker had no revocation checker at all: a session
 * an administrator ended, or an API key that was deleted, kept working on it until
 * the token expired. This checker is registered on every such service (heimdall
 * does not package this module) and the token provider asks it as it asks the
 * local ones.
 * </p>
 *
 * <ul>
 * <li>Only tokens something can revoke are asked about: those of a session (a
 * login), the API keys and the provider tokens. The tokens the services mint for
 * each other have none of the three and are never asked about, as on heimdall,
 * where no checker revokes them either.</li>
 * <li>An answer is kept for a short time per session (per key, per provider
 * token): a revocation reaches every service within that time. The tokens of one
 * session share their answer, since a session is what is revoked.</li>
 * <li>When heimdall does not answer, the token is refused, and nothing is kept: a
 * service that cannot tell must not accept what may have been revoked. Without
 * heimdall a service could not load the user of the token anyway.</li>
 * </ul>
 */
public class RestIssuedTokenRevocationChecker implements IGIssuedTokenRevocationChecker {

	private static final Logger LOGGER = LoggerFactory.getLogger(RestIssuedTokenRevocationChecker.class);

	/**
	 * The claims heimdall's checkers tell a revocation by; only these are sent. The
	 * subject goes along for heimdall's log line of a revoked token.
	 */
	static final List<String> REVOCATION_CLAIMS = List.of(LocalJwtTokenProvider.SESSION_ID_CLAIM,
			LocalJwtTokenProvider.API_KEY_CLAIM, LocalJwtTokenProvider.OAUTH2_TOKEN_CLAIM, "sub");

	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String microserviceId;
	private final String basePath;
	private final GeboTtlCache cache;

	public RestIssuedTokenRevocationChecker(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, String microserviceId, String basePath, GeboTtlCache cache) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath);
		this.cache = cache;
	}

	@Override
	public boolean isRevoked(String tokenId, Map<String, Object> claims) {
		String revocable = revocableIdOf(tokenId, claims);
		if (revocable == null) {
			return false;
		}
		try {
			Boolean revoked = cache.get(revocable, () -> ask(tokenId, claims));
			return !Boolean.FALSE.equals(revoked);
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot ask {} whether a token was revoked, the token is refused: {}", microserviceId,
					e.getMessage());
			return true;
		}
	}

	/**
	 * What the revocation of a token is kept under: its session, or the token itself
	 * for an API key and a provider token, which are their own session. {@code null}
	 * for a token nothing can revoke.
	 */
	static String revocableIdOf(String tokenId, Map<String, Object> claims) {
		if (tokenId == null || claims == null) {
			return null;
		}
		Object sessionId = claims.get(LocalJwtTokenProvider.SESSION_ID_CLAIM);
		if (sessionId != null && StringUtils.hasText(sessionId.toString())) {
			return "session:" + sessionId;
		}
		if (Boolean.TRUE.equals(claims.get(LocalJwtTokenProvider.API_KEY_CLAIM))
				|| Boolean.TRUE.equals(claims.get(LocalJwtTokenProvider.OAUTH2_TOKEN_CLAIM))) {
			return "token:" + tokenId;
		}
		return null;
	}

	private Boolean ask(String tokenId, Map<String, Object> claims) {
		Map<String, Object> sent = new LinkedHashMap<>();
		for (String name : REVOCATION_CLAIMS) {
			Object value = claims.get(name);
			if (value != null) {
				sent.put(name, value instanceof Boolean ? value : value.toString());
			}
		}
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("tokenId", tokenId);
		body.put("claims", sent);
		try {
			Boolean revoked = webClient.post().uri(uri("isTokenRevoked")).headers(this::applyCallerToken)
					.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
					.retrieve().bodyToMono(Boolean.class).block();
			if (revoked == null) {
				throw new IllegalStateException("no answer");
			}
			return revoked;
		} catch (WebClientResponseException e) {
			throw new IllegalStateException("isTokenRevoked answered " + e.getStatusCode(), e);
		}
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
