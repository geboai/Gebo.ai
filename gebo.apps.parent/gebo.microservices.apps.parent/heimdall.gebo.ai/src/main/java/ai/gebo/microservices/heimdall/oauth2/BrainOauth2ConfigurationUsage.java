/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.heimdall.oauth2;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;

/**
 * The uses of an OAuth2 configuration kept by brain, asked of brain.
 *
 * <p>
 * The OAuth2 configurations are administered here, on heimdall, while the remote
 * A2A agents and the MCP servers that get their tokens through one are registered
 * on brain, with the beans that report them. Without this bean heimdall saw none
 * of those uses: it deleted a configuration an agent or a server still needed, and
 * its form showed it unused. Brain answers with every use its beans report
 * ({@code Oauth2ConfigurationUsesClusterController} of {@code brain.gebo.ai}).
 * </p>
 *
 * <p>
 * <b>Fails closed.</b> When brain cannot be reached, does not answer in time or
 * answers an error, the uses it keeps cannot be ruled out: they are reported as one
 * use that says so ({@link #NOT_VERIFIABLE}), so the configuration is not deleted
 * and its form shows it used until brain answers again.
 * </p>
 *
 * <p>
 * Brain is asked as the platform's system identity, with a token minted for each
 * call: what uses a configuration does not depend on who asks, and the
 * administrator's own token may be one brain cannot validate on its own. Only
 * heimdall packages this class: the monolith keeps the agents, the servers and
 * their beans in one process and asks nothing.
 * </p>
 */
public class BrainOauth2ConfigurationUsage implements IGOauth2ConfigurationUsage {

	private static final Logger LOGGER = LoggerFactory.getLogger(BrainOauth2ConfigurationUsage.class);

	/** The use reported when brain's cannot be verified. */
	public static final String NOT_VERIFIABLE = "the remote A2A agents and MCP servers of the brain service "
			+ "(it does not answer now, so they cannot be checked)";

	private static final ParameterizedTypeReference<List<String>> USES = new ParameterizedTypeReference<>() {
	};

	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final Supplier<String> serviceToken;
	private final String microserviceId;
	private final String basePath;
	private final Duration timeout;

	public BrainOauth2ConfigurationUsage(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			Supplier<String> serviceToken, String microserviceId, String basePath, Duration timeout) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.serviceToken = serviceToken;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath);
		this.timeout = timeout;
	}

	@Override
	public List<String> usesOf(String registrationId) {
		if (registrationId == null) {
			return List.of();
		}
		try {
			List<String> uses = webClient.get().uri(uri(registrationId))
					.headers(headers -> headers.setBearerAuth(serviceToken.get()))
					.accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(USES).block(timeout);
			if (uses == null) {
				throw new IllegalStateException("no answer");
			}
			return uses;
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot ask {} what uses the OAuth2 configuration {}, it is reported as used: {}",
					microserviceId, registrationId, e.getMessage());
			return List.of(NOT_VERIFIABLE);
		}
	}

	// The value is a URI variable: expanded after the template is encoded, it is
	// encoded strictly, so a '+' reaches brain as "%2B" and not as a space.
	private URI uri(String registrationId) {
		String baseUrl = urlResolver.baseUrlForMicroserviceId(microserviceId).orElseThrow(
				() -> new IllegalStateException("Cannot resolve the base url of '" + microserviceId + "'"));
		return UriComponentsBuilder.fromUriString(baseUrl + "/" + basePath + "/oauth2ConfigurationUses")
				.queryParam("registrationId", "{registrationId}").encode().buildAndExpand(registrationId).toUri();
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
