/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.cluster;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;

/**
 * Brain tells heimdall every use its beans report of an OAuth2 configuration, and
 * only to the services of the cluster.
 */
class Oauth2ConfigurationUsesClusterControllerTest {

	private static final String URL = "/api/cluster/Oauth2ConfigurationUsesController/oauth2ConfigurationUses";
	private static final String HEIMDALL_IP = "10.0.0.7";
	private static final String GATEWAY_IP = "10.0.0.9";

	private IGOauth2ConfigurationUsage agents;
	private IGOauth2ConfigurationUsage mcpServers;
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		agents = mock(IGOauth2ConfigurationUsage.class);
		mcpServers = mock(IGOauth2ConfigurationUsage.class);
		StaticListableBeanFactory beans = new StaticListableBeanFactory();
		beans.addBean("agents", agents);
		beans.addBean("mcpServers", mcpServers);
		ObjectProvider<IGOauth2ConfigurationUsage> usages = beans.getBeanProvider(IGOauth2ConfigurationUsage.class);
		mvc = MockMvcBuilders.standaloneSetup(new Oauth2ConfigurationUsesClusterController(usages, participants()))
				.build();
	}

	@Test
	void everyUseOfTheLocalBeansIsTold() throws Exception {
		when(agents.usesOf("keycloak")).thenReturn(List.of("the remote A2A agent Billing (billing)"));
		when(mcpServers.usesOf("keycloak")).thenReturn(List.of("the MCP server tickets"));

		mvc.perform(get(URL).param("registrationId", "keycloak").with(from(HEIMDALL_IP))
				.accept(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(content().json("[\"the remote A2A agent Billing (billing)\",\"the MCP server tickets\"]",
						JsonCompareMode.STRICT));
	}

	@Test
	void aConfigurationNothingUsesHasNoUse() throws Exception {
		when(agents.usesOf("unused")).thenReturn(List.of());
		when(mcpServers.usesOf("unused")).thenReturn(null);

		mvc.perform(get(URL).param("registrationId", "unused").with(from(HEIMDALL_IP))
				.accept(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(content().json("[]", JsonCompareMode.STRICT));
	}

	@Test
	void whatTheGatewayForwardsIsRefusedBeforeAnyUseIsAsked() throws Exception {
		mvc.perform(get(URL).param("registrationId", "keycloak").with(from(GATEWAY_IP))
				.accept(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());

		verifyNoInteractions(agents, mcpServers);
	}

	@Test
	void anUnregisteredAddressIsRefused() throws Exception {
		mvc.perform(get(URL).param("registrationId", "keycloak").with(from("192.168.1.50"))
				.accept(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());

		verifyNoInteractions(agents, mcpServers);
	}

	/**
	 * Heimdall is registered and is a participant; the gateway is registered and is
	 * not (what it forwards comes from the edge).
	 */
	private static GeboClusterParticipants participants() {
		Map<String, List<String>> registry = Map.of("heimdall-gebo-ai", List.of(HEIMDALL_IP), "gateway-gebo-ai",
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
	private static RequestPostProcessor from(String remoteAddress) {
		return request -> {
			request.setRemoteAddr(remoteAddress);
			return request;
		};
	}
}
