/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.services.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import ai.gebo.config.architect.oss.services.IMcpServersRegistryService;
import ai.gebo.mcp.registry.client.api.ServersApi;
import ai.gebo.mcp.registry.client.invoker.ApiClient;
import ai.gebo.mcp.registry.client.model.ServerListResponse;
import ai.gebo.mcp.registry.client.model.ServerResponse;
import ai.gebo.restintegration.abstraction.layer.GeboHttpClientObservations;
import io.micrometer.observation.ObservationRegistry;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reads the registry of the MCP servers with its generated client
 * (gebo.mcp.registry.client), the official registry unless the installation names
 * another one that answers the same API ({@link #REGISTRY_ADDRESS_PROPERTY}).
 * <p>
 * The registry is public and asks no credential: what is sent to it is the text looked
 * for, nothing of the installation or of who asks.
 */
@Service
public class McpServersRegistryServiceImpl implements IMcpServersRegistryService {
	private static final Logger LOGGER = LoggerFactory.getLogger(McpServersRegistryServiceImpl.class);
	/** The address of the registry asked. */
	public static final String REGISTRY_ADDRESS_PROPERTY = "ai.gebo.config.architect.oss.mcp-registry-address";
	public static final String OFFICIAL_REGISTRY_ADDRESS = "https://registry.modelcontextprotocol.io";
	private static final String LATEST = "latest";
	/** The most a page of the registry holds. */
	private static final long PAGE_SIZE = 100;
	/** A name matched by more servers than these pages hold is a name to make more precise. */
	private static final int MAX_PAGES = 3;
	private static final int CONNECT_TIMEOUT_MILLIS = 5_000;
	private static final int READ_TIMEOUT_MILLIS = 20_000;
	/** A value the registry adds to one of its lists later is read as null instead of failing the page. */
	private static final JsonMapper MAPPER = ApiClient.createDefaultMapper(null).rebuild()
			.enable(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL).build();
	private final String registryAddress;
	private final ObjectProvider<ObservationRegistry> observationRegistry;

	public McpServersRegistryServiceImpl(
			@Value("${" + REGISTRY_ADDRESS_PROPERTY + ":" + OFFICIAL_REGISTRY_ADDRESS + "}") String registryAddress,
			ObjectProvider<ObservationRegistry> observationRegistry) {
		String address = registryAddress != null && !registryAddress.isBlank() ? registryAddress.trim()
				: OFFICIAL_REGISTRY_ADDRESS;
		while (address.endsWith("/")) {
			address = address.substring(0, address.length() - 1);
		}
		this.registryAddress = address;
		this.observationRegistry = observationRegistry;
	}

	@Override
	public String getRegistryAddress() {
		return registryAddress;
	}

	@Override
	public List<ServerResponse> findByName(String name) throws McpServersRegistryException {
		final ServersApi api = new ServersApi(client());
		final List<ServerResponse> found = new ArrayList<>();
		String cursor = null;
		int pages = 0;
		try {
			do {
				final ServerListResponse page = api.listServersV01(cursor, PAGE_SIZE, null, name, LATEST, null);
				pages++;
				if (page.getServers() != null) {
					found.addAll(page.getServers());
				}
				cursor = page.getMetadata() != null ? page.getMetadata().getNextCursor() : null;
			} while (cursor != null && !cursor.isBlank() && pages < MAX_PAGES);
		} catch (RuntimeException e) {
			throw new McpServersRegistryException("The MCP servers registry " + registryAddress + " did not answer", e);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("MCP servers registry " + registryAddress + " name:" + name + " server(s) read:" + found.size()
					+ " page(s):" + pages + " more:" + (cursor != null && !cursor.isBlank()));
		}
		return found;
	}

	private ApiClient client() {
		final SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(CONNECT_TIMEOUT_MILLIS);
		requestFactory.setReadTimeout(READ_TIMEOUT_MILLIS);
		RestClient.Builder builder = ApiClient.buildRestClientBuilder(MAPPER).requestFactory(requestFactory);
		builder = GeboHttpClientObservations.observed(builder,
				GeboHttpClientObservations.registryOf(observationRegistry));
		final ApiClient client = new ApiClient(builder.build());
		client.setBasePath(registryAddress);
		return client;
	}
}
