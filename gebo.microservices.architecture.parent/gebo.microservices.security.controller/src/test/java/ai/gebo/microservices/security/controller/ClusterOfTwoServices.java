/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.controller;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;

/**
 * The cluster the security cluster controllers are tested in: brain is registered
 * and is a participant, the gateway is registered and is not (what it forwards
 * comes from the edge).
 */
final class ClusterOfTwoServices {

	static final String BRAIN_IP = "10.0.0.5";
	static final String GATEWAY_IP = "10.0.0.9";

	private ClusterOfTwoServices() {
	}

	static GeboClusterParticipants participants() {
		Map<String, List<String>> registry = Map.of("brain-gebo-ai", List.of(BRAIN_IP), "gateway-gebo-ai",
				List.of(GATEWAY_IP));
		DiscoveryClient discovery = new DiscoveryClient() {

			@Override
			public String description() {
				return "test";
			}

			@Override
			public List<String> getServices() {
				return List.copyOf(registry.keySet());
			}

			@Override
			public List<ServiceInstance> getInstances(String serviceId) {
				List<ServiceInstance> instances = new ArrayList<>();
				for (String host : registry.getOrDefault(serviceId, List.of())) {
					instances.add(new DefaultServiceInstance(serviceId + "#" + host, serviceId, host, 13000, false));
				}
				return instances;
			}
		};
		return new GeboClusterParticipants(discovery, GeboMicroservicesTopology.defaults(), List.of(), List.of(),
				Duration.ofSeconds(30));
	}

	/** The request comes from this address, as the guard reads it. */
	static RequestPostProcessor from(String remoteAddress) {
		return request -> {
			request.setRemoteAddr(remoteAddress);
			return request;
		};
	}
}
