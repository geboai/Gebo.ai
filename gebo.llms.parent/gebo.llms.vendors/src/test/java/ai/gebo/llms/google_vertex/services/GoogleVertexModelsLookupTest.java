/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


package ai.gebo.llms.google_vertex.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.abstraction.layer.services.IGModelChoiceMetaInfoEnricherService;
import ai.gebo.llms.google_vertex.model.GGoogleVertexChatModelChoice;
import ai.gebo.llms.google_vertex.model.GGoogleVertexChatModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboGoogleJsonSecretContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * The models Vertex AI lists to a service account key, against a server of this
 * test playing Google's token address and models list.
 */
class GoogleVertexModelsLookupTest {
	private static final String TOKEN = "{\"access_token\":\"t\",\"expires_in\":3600,\"token_type\":\"Bearer\"}";
	private static final String MODELS = "{\"publisherModels\":[{\"name\":\"publishers/google/models/gemini-4-hydrogen\"}]}";

	private HttpServer google;
	private GoogleVertexChatModelConfigurationSupportService service;
	private GGoogleVertexChatModelConfig config;

	@BeforeEach
	void setUp() throws Exception {
		google = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		google.start();
		final String address = "http://127.0.0.1:" + google.getAddress().getPort();
		final KeyPairGenerator keys = KeyPairGenerator.getInstance("RSA");
		keys.initialize(2048);
		final GeboGoogleJsonSecretContent key = new GeboGoogleJsonSecretContent();
		key.setJsonContent(new ObjectMapper().writeValueAsString(Map.of("type", "service_account", "project_id",
				"my-project", "private_key_id", "k", "client_id", "1", "client_email",
				"gebo@my-project.iam.gserviceaccount.com", "token_uri", address + "/token", "private_key",
				"-----BEGIN PRIVATE KEY-----\n"
						+ Base64.getMimeEncoder().encodeToString(keys.generateKeyPair().getPrivate().getEncoded())
						+ "\n-----END PRIVATE KEY-----\n")));
		final IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		when(secrets.getSecretContentById(any())).thenReturn(key);
		final IGLlmsServiceClientsProviderFactory clients = mock(IGLlmsServiceClientsProviderFactory.class,
				RETURNS_DEEP_STUBS);
		when(clients.get(any()).getClientConfig().getReadTimeoutMs()).thenReturn(5_000L);
		when(clients.get(any()).getClientConfig().getMaxRetryAttempts()).thenReturn(1);
		final VertexAIConfigurator configurator = new VertexAIConfigurator();
		ReflectionTestUtils.setField(configurator, "secretService", secrets);
		ReflectionTestUtils.setField(configurator, "serviceClientsProviderFactory", clients);
		service = new GoogleVertexChatModelConfigurationSupportService(null, configurator, clients, null, null, null,
				null, null, null, mock(IGModelChoiceMetaInfoEnricherService.class));
		config = new GGoogleVertexChatModelConfig();
		config.setApiSecretCode("key");
		config.setBaseUrl(address);
	}

	@AfterEach
	void tearDown() {
		google.stop(0);
	}

	@Test
	void aGoodKeyIsOfferedTheModelsVertexLists() {
		answers("/token", 200, TOKEN);
		answers("/v1", 200, MODELS);

		final OperationStatus<List<GGoogleVertexChatModelChoice>> status = service.getModelChoices(config);

		assertEquals(List.of("gemini-4-hydrogen"), codes(status), () -> told(status));
		assertFalse(status.isHasErrorMessages() || status.isHasWarnMessages());
	}

	@Test
	void aKeyGoogleRefusesIsAnError() {
		answers("/token", 400, "{\"error\":\"invalid_grant\",\"error_description\":\"Invalid JWT Signature.\"}");

		assertTrue(service.getModelChoices(config).isHasErrorMessages());
	}

	@Test
	void aKeyVertexRefusesIsAnError() {
		answers("/token", 200, TOKEN);
		answers("/v1", 401, "{\"error\":{\"code\":401,\"message\":\"refused\",\"status\":\"UNAUTHENTICATED\"}}");

		assertTrue(service.getModelChoices(config).isHasErrorMessages());
	}

	@Test
	void aGoodKeyNotAllowedToListTheModelsIsWarnedAndOfferedTheKnownOnes() {
		answers("/token", 200, TOKEN);
		answers("/v1", 403, "{\"error\":{\"code\":403,\"message\":\"denied\",\"status\":\"PERMISSION_DENIED\"}}");

		final OperationStatus<List<GGoogleVertexChatModelChoice>> status = service.getModelChoices(config);

		assertFalse(status.isHasErrorMessages(), () -> told(status));
		assertTrue(status.isHasWarnMessages());
		assertFalse(codes(status).isEmpty());
	}

	private void answers(String path, int code, String json) {
		google.createContext(path, exchange -> {
			final byte[] body = json.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(code, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
	}

	private static List<String> codes(OperationStatus<List<GGoogleVertexChatModelChoice>> status) {
		return status.getResult().stream().map(GGoogleVertexChatModelChoice::getCode).toList();
	}

	private static String told(OperationStatus<?> status) {
		return status.getMessages().stream().map(m -> m.getSummary() + ": " + m.getDetail()).toList().toString();
	}
}
