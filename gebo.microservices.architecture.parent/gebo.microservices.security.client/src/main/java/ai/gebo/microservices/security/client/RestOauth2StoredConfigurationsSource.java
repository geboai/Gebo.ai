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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2StoredConfigurationsSource;

/**
 * The stored OAuth2 configurations, asked of the service that keeps them
 * (heimdall).
 *
 * <p>
 * A service that does not own the security store has none of its own: before
 * this, it could verify no token of an identity provider, since the configuration
 * that says which provider is trusted, for which audience, was saved on heimdall
 * only. The configurations DAO of such a service reads the stored configurations
 * through this (heimdall does not package this module).
 * </p>
 *
 * <ul>
 * <li>The list is kept for a short time: a configuration saved, changed or
 * deleted on heimdall reaches every service within that time.</li>
 * <li>When heimdall does not answer there are no stored configurations, and
 * nothing is kept: the tokens of their providers are refused until it answers
 * again. A service that cannot tell which providers are trusted must not accept
 * their tokens.</li>
 * <li>Each read gives copies: what is kept is never the object a caller
 * completes with the provider's endpoints and its client.</li>
 * </ul>
 */
public class RestOauth2StoredConfigurationsSource implements IGOauth2StoredConfigurationsSource {
	private static final Logger LOGGER = LoggerFactory.getLogger(RestOauth2StoredConfigurationsSource.class);
	private static final String ALL = "all";
	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String microserviceId;
	private final String basePath;
	private final GeboTtlCache cache;

	public RestOauth2StoredConfigurationsSource(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, String microserviceId, String basePath, GeboTtlCache cache) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath);
		this.cache = cache;
	}

	@Override
	public List<Oauth2RuntimeConfiguration> getConfigurations() {
		List<Oauth2RuntimeConfiguration> kept;
		try {
			kept = cache.get(ALL, this::ask);
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot ask {} for the stored oauth2 configurations, there are none until it answers: {}",
					microserviceId, e.getMessage());
			return new ArrayList<>();
		}
		List<Oauth2RuntimeConfiguration> copies = new ArrayList<>();
		for (Oauth2RuntimeConfiguration configuration : kept) {
			copies.add(new Oauth2RuntimeConfiguration(configuration));
		}
		return copies;
	}

	@Override
	public Oauth2RuntimeConfiguration findByCode(String code) {
		if (code == null) {
			return null;
		}
		for (Oauth2RuntimeConfiguration configuration : getConfigurations()) {
			if (code.equals(configuration.getRegistrationId())) {
				return configuration;
			}
		}
		return null;
	}

	private List<Oauth2RuntimeConfiguration> ask() {
		List<Oauth2RuntimeConfiguration> stored = webClient.get().uri(uri("findStoredOauth2Configurations"))
				.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
				.bodyToFlux(Oauth2RuntimeConfiguration.class).collectList().block();
		if (stored == null) {
			throw new IllegalStateException("no answer");
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{} gave {} stored oauth2 configuration(s)", microserviceId, stored.size());
		}
		return stored;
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
