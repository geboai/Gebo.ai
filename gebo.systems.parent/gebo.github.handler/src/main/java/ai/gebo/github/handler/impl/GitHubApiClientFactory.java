/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.net.http.HttpClient;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubAccessToken;
import ai.gebo.github.handler.IGGitHubAccessTokenProvider;
import ai.gebo.restintegration.abstraction.layer.GeboHttpClientObservations;
import io.micrometer.observation.ObservationRegistry;

/**
 * Builds authenticated {@link GitHubConnection}s from a system: its base URI
 * (github.com when empty) and the token {@link IGGitHubAccessTokenProvider}
 * reads from its stored secret, sent as the Authorization header, never as a
 * URL parameter.
 */
@Service
public class GitHubApiClientFactory {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubApiClientFactory.class);
	static final String USER_AGENT = "Gebo.ai";
	private final IGGitHubAccessTokenProvider tokenProvider;
	private final GitHubSystemsConfigurationDao systemsDao;
	private final ObjectProvider<ObservationRegistry> observationRegistry;

	public GitHubApiClientFactory(IGGitHubAccessTokenProvider tokenProvider, GitHubSystemsConfigurationDao systemsDao,
			ObjectProvider<ObservationRegistry> observationRegistry) {
		this.tokenProvider = tokenProvider;
		this.systemsDao = systemsDao;
		this.observationRegistry = observationRegistry;
	}

	/** The connection to a system by code, declared or stored. */
	public GitHubConnection getConnection(String systemCode) throws GeboCryptSecretException {
		GGitHubSystem system = systemsDao.findByCode(systemCode);
		if (system == null) {
			throw new IllegalArgumentException("No GitHub system found: " + systemCode);
		}
		return getConnection(system);
	}

	public GitHubConnection getConnection(GGitHubSystem system) throws GeboCryptSecretException {
		return getConnection(system, (SearchCallParameters) null);
	}

	/**
	 * The connection to a system, with the timeouts of a search call when given
	 * (the REST and GraphQL calls; the downloads keep their own).
	 */
	public GitHubConnection getConnection(GGitHubSystem system, SearchCallParameters searchParameters)
			throws GeboCryptSecretException {
		// public access: no credentials, the token provider is not asked
		GitHubAccessToken access = GGitHubSystem.isPublicAccess(system) ? null : tokenProvider.access(system);
		return getConnection(system, access, searchParameters);
	}

	/**
	 * The connection to the server of a system with the given access, none for
	 * public access: a token typed in a form, checked before it is stored.
	 */
	public GitHubConnection getConnection(GGitHubSystem system, GitHubAccessToken access) {
		return getConnection(system, access, null);
	}

	private GitHubConnection getConnection(GGitHubSystem system, GitHubAccessToken access,
			SearchCallParameters searchParameters) {
		String baseUri = normalizeBaseUri(system.getBaseUri());
		String token = access != null ? access.token() : null;
		ObservationRegistry registry = GeboHttpClientObservations.registryOf(observationRegistry);
		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		if (searchParameters != null) {
			requestFactory.setConnectTimeout(searchParameters.connectTimeout());
			requestFactory.setReadTimeout(searchParameters.readTimeout());
		}
		RestTemplate restTemplate = GeboHttpClientObservations
				.observed(new RestTemplate(new BufferingClientHttpRequestFactory(requestFactory)), registry);
		ApiClient apiClient = new ApiClient(restTemplate);
		apiClient.setBasePath(baseUri);
		if (token != null) {
			apiClient.setApiKey(token);
		}
		apiClient.setUserAgent(USER_AGENT);
		ApiClient graphQlClient = new ApiClient(restTemplate);
		graphQlClient.setBasePath(GitHubGraphQlClient.graphQlUrl(baseUri));
		if (token != null) {
			graphQlClient.setApiKey(token);
		}
		graphQlClient.setUserAgent(USER_AGENT);
		// downloads stream (no buffering) and see GitHub's redirects to its storage
		HttpClient httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER)
				.connectTimeout(Duration.ofSeconds(30)).build();
		RestClient downloads = GeboHttpClientObservations
				.observed(RestClient.builder().requestFactory(new JdkClientHttpRequestFactory(httpClient))
						.defaultHeader("User-Agent", USER_AGENT), registry)
				.build();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub connection to {} for the system {} ({}){}", baseUri, system.getCode(),
					access == null ? "public access, no token" : access.installation() ? "installation token" : "user token",
					searchParameters != null ? " with the search timeouts " + searchParameters : "");
		}
		return new GitHubConnection(apiClient, new GitHubGraphQlClient(graphQlClient), downloads, baseUri, token,
				access != null && access.installation());
	}

	/**
	 * The REST API base without trailing slashes, github.com's when empty. An
	 * Enterprise Server is given as https://&lt;host&gt;/api/v3; its bare address
	 * (https://&lt;host&gt;) gets the /api/v3.
	 */
	static String normalizeBaseUri(String baseUri) {
		return GitHubAddress.apiBaseUriOf(baseUri);
	}
}
