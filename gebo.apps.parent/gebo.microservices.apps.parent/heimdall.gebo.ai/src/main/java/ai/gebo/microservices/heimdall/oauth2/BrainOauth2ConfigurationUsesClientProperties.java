/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.heimdall.oauth2;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * How heimdall asks brain what uses an OAuth2 configuration, bound from
 * {@code ai.gebo.oauth2.uses.client.*}:
 *
 * <pre>
 * ai.gebo.oauth2.uses.client:
 *   microservice-id: brain_gebo_ai
 *   base-path: api/cluster/Oauth2ConfigurationUsesController
 *   timeout: 5s
 * </pre>
 *
 * <p>
 * Brain's address is resolved from the topology, as heimdall's is by the other
 * services' clients, so it follows the deployment's addressing strategy. Only with
 * the topology switched off ({@code gebo.microservices.topology.enabled=false}) is
 * it named, with {@link #getBaseUrl() base-url}. There is no token: heimdall
 * presents one it mints for the platform's system identity.
 * </p>
 */
@ConfigurationProperties(prefix = BrainOauth2ConfigurationUsesClientProperties.PREFIX)
public class BrainOauth2ConfigurationUsesClientProperties {

	/** Prefix of this configuration. */
	public static final String PREFIX = "ai.gebo.oauth2.uses.client";

	/** Id of the microservice that keeps the remote A2A agents and the MCP servers. */
	private String microserviceId = "brain_gebo_ai";

	/**
	 * Brain's base url, context path included, called with a plain WebClient - no
	 * discovery. Read only with the topology switched off, and then required; with
	 * the topology on it is ignored, with a warning.
	 */
	private String baseUrl;

	/**
	 * Base path of brain's endpoint. Must match
	 * {@code ai.gebo.oauth2.uses.cluster.base-path} on brain.
	 */
	private String basePath = "api/cluster/Oauth2ConfigurationUsesController";

	/**
	 * How long heimdall waits for brain's answer, connection included. Past it the
	 * uses kept by brain are reported as not verifiable, and the configuration is
	 * not deleted. The administrator waits this long at most, on a delete and when
	 * the configuration's form opens.
	 */
	private Duration timeout = Duration.ofSeconds(5);

	public String getMicroserviceId() {
		return microserviceId;
	}

	public void setMicroserviceId(String microserviceId) {
		this.microserviceId = microserviceId;
	}

	public String getBaseUrl() {
		return baseUrl;
	}

	public void setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
	}

	public String getBasePath() {
		return basePath;
	}

	public void setBasePath(String basePath) {
		this.basePath = basePath;
	}

	public Duration getTimeout() {
		return timeout;
	}

	public void setTimeout(Duration timeout) {
		this.timeout = timeout;
	}
}
