/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiDescriptionSource;
import ai.gebo.architecture.openapiclients.model.OpenApiKeyLocation;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.repository.OpenApiServiceConfigRepository;
import ai.gebo.architecture.openapiclients.service.WebServiceDescriptionAsks;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityService;

/** The administration of the registered web services: reading their description, choosing operations, saving. */
class OpenApiServiceManagementServiceTest {
	private final Map<String, OpenApiServiceConfig> stored = new LinkedHashMap<>();
	private final OpenApiServiceConfigRepository repository = mock(OpenApiServiceConfigRepository.class);
	private final IGSecurityService security = mock(IGSecurityService.class);
	private final IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
	private OpenApiServiceManagementServiceImpl service;
	private HttpServer server;
	private String address;
	private String description;
	private String neededKey;
	private int readings = 0;

	@BeforeEach
	void start() throws Exception {
		description = OpenApiDescriptionReaderTest.resource("orders-3.1.yaml");
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		address = "http://127.0.0.1:" + server.getAddress().getPort();
		server.createContext("/openapi.yaml", exchange -> {
			readings++;
			final boolean refused = neededKey != null
					&& !neededKey.equals(exchange.getRequestHeaders().getFirst("X-Api-Key"));
			final byte[] body = (refused ? "no" : description).getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(refused ? 401 : 200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
		final OpenApiClientsConfig settings = new OpenApiClientsConfig();
		service = new OpenApiServiceManagementServiceImpl(repository, security, secrets,
				new OpenApiHttpClient(settings, TestObjects.provider(null)),
				new OpenApiAuthenticator(secrets, null, settings), settings,
				TestObjects.provider(new OpenApiToolNames(repository)));
		when(repository.findById(any())).thenAnswer(x -> Optional.ofNullable(stored.get(x.getArgument(0))));
		when(repository.existsById(any())).thenAnswer(x -> stored.containsKey(x.getArgument(0)));
		when(repository.findAllWithTools()).thenAnswer(x -> List.copyOf(stored.values()));
		for (boolean insert : new boolean[] { true, false }) {
			final org.mockito.stubbing.Answer<Object> keeps = x -> {
				final OpenApiServiceConfig config = x.getArgument(0);
				stored.put(config.getCode(), config);
				return config;
			};
			if (insert) {
				when(repository.insert(any(OpenApiServiceConfig.class))).thenAnswer(keeps);
			} else {
				when(repository.save(any())).thenAnswer(keeps);
			}
		}
		final SecretInfo token = mock(SecretInfo.class);
		when(token.getSecretType()).thenReturn(GeboSecretType.TOKEN);
		when(secrets.getSecretInfoById("key")).thenReturn(token);
		final GeboTokenContent content = new GeboTokenContent();
		content.setToken("k-1");
		when(secrets.getSecretContentById("key")).thenReturn(content);
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private OpenApiServiceConfig atItsAddress() {
		final OpenApiServiceConfig config = new OpenApiServiceConfig();
		config.setDescriptionSource(OpenApiDescriptionSource.ADDRESS);
		config.setDescriptionUrl(address + "/openapi.yaml");
		return config;
	}

	private static OpenApiServiceConfig done(OperationStatus<OpenApiServiceConfig> status) {
		assertFalse(status.isHasErrorMessages(), () -> said(status));
		return status.getResult();
	}

	private static String said(OperationStatus<?> status) {
		return String.join("; ", status.getMessages().stream().map(x -> x.getSummary() + ": " + x.getDetail()).toList());
	}

	private static OpenApiOperation operation(OpenApiServiceConfig config, String key) {
		return config.getOperations().stream().filter(x -> key.equals(x.key())).findFirst().orElse(null);
	}

	private OpenApiServiceConfig registered() {
		final OpenApiServiceConfig config = done(service.readDescription(atItsAddress()));
		config.setSecretCode("key");
		operation(config, "GET /orders/{orderId}").setExported(true);
		return done(service.insert(config));
	}

	@Test
	void theFirstReadingProposesWhatTheDescriptionSaysAndChoosesNothing() {
		final OpenApiServiceConfig read = done(service.readDescription(atItsAddress()));
		assertEquals("Orders of the company", read.getDescription());
		assertEquals("https://eu.orders.example.com/v1", read.getBaseUrl());
		assertEquals("orders_of_the_", read.getExportingPrefix().substring(0, 14));
		assertEquals(OpenApiAuthenticationType.API_KEY, read.getAuthenticationType());
		assertEquals("X-Api-Key", read.getApiKeyName());
		assertEquals(OpenApiKeyLocation.HEADER, read.getApiKeyLocation());
		assertEquals(8, read.getOperations().size());
		assertTrue(read.getOperations().stream().noneMatch(OpenApiOperation::offered));
		assertTrue(read.getOperations().stream().allMatch(x -> x.getAdded() == null), "at first everything is new");
		assertTrue(stored.isEmpty());
	}

	@Test
	void onlyTheOperationsChosenAreKeptWithTheirDetails() {
		final OpenApiServiceConfig saved = registered();
		assertNotNull(saved.getCode());
		final OpenApiOperation chosen = operation(saved, "GET /orders/{orderId}");
		assertTrue(chosen.offered());
		assertNotNull(chosen.getInputSchema());
		assertNull(operation(saved, "POST /orders").getInputSchema());
		assertEquals(1, readings, "nothing is read again when it is saved");

		operation(saved, "POST /orders").setExported(true);
		final OpenApiServiceConfig again = done(service.update(saved));
		assertNotNull(operation(again, "POST /orders").getInputSchema(), "read again for the one just chosen");
		assertEquals(4, operation(again, "POST /orders").getArguments().size());
		assertEquals(2, readings);
	}

	@Test
	void aNewReadingKeepsWhatWasChosenAndTellsWhatIsNewAndWhatIsGone() {
		final OpenApiServiceConfig saved = registered();
		operation(saved, "GET /orders/{orderId}").setOwnDescription("Reads one order by its number");
		operation(saved, "GET /orders/{orderId}").setAclInherited(false);
		operation(saved, "GET /orders/{orderId}").setAclAliases(List.of(7));
		saved.setBaseUrl("https://erp.example.com/v1");
		operation(saved, "PUT /categories").setExported(true);
		done(service.update(saved));
		description = description.replace("operationId: getOrder", "operationId: readOneOrder")
				.replace("  /categories:", "  /groups:").replace("  /broken/{id}:", "  /fine:");

		final OperationStatus<OpenApiServiceConfig> status = service.readDescription(saved);
		final OpenApiServiceConfig read = done(status);

		final OpenApiOperation kept = operation(read, "GET /orders/{orderId}");
		assertEquals("getOrder", kept.getName(), "the agents know the tool by its name");
		assertEquals("Reads one order by its number", kept.getOwnDescription());
		assertEquals(List.of(7), kept.getAclAliases());
		assertTrue(kept.offered());
		assertEquals("https://erp.example.com/v1", read.getBaseUrl(), "what the administrator set stays");
		assertTrue(operation(read, "PUT /groups").getAdded());
		assertNull(operation(read, "PUT /groups").getExported());
		assertTrue(operation(read, "PUT /categories").getRemoved());
		assertFalse(operation(read, "PUT /categories").offered(), "it is not a tool until it comes back");
		assertNull(operation(read, "GET /broken/{id}"), "one that was not chosen leaves with the description");
		assertTrue(said(status).contains("2 new, 1 gone"), said(status));
	}

	@Test
	void aDocumentIsKeptAndReadAgainFromThere() {
		final OpenApiServiceConfig config = new OpenApiServiceConfig();
		config.setDescriptionSource(OpenApiDescriptionSource.DOCUMENT);
		config.setDescriptionContent(description);
		final OpenApiServiceConfig read = done(service.readDescription(config));
		read.setSecretCode("key");
		final OpenApiServiceConfig saved = done(service.insert(read));
		final OpenApiServiceConfig fromTheList = new OpenApiServiceConfig();
		org.springframework.beans.BeanUtils.copyProperties(saved, fromTheList);
		fromTheList.setDescriptionContent(null);
		operation(fromTheList, "POST /orders").setExported(true);
		final OpenApiServiceConfig updated = done(service.update(fromTheList));
		assertEquals(description, updated.getDescriptionContent());
		assertNotNull(operation(updated, "POST /orders").getInputSchema());
		assertEquals(0, readings);
	}

	private static String keyOf(OperationStatus<?> status) {
		return status.getMessages().stream().filter(x -> x.getSeverity() == MsgServerity.error).map(GUserMessage::getKey)
				.findFirst().orElse(null);
	}

	@Test
	void aProtectedDescriptionAsksForCredentialsAndIsReadWithTheChosenOnes() throws Exception {
		neededKey = "k-1";
		final OpenApiServiceConfig config = atItsAddress();
		OperationStatus<OpenApiServiceConfig> status = service.readDescription(config);
		assertTrue(said(status).contains("HTTP 401: it asks for credentials"), said(status));
		assertEquals(WebServiceDescriptionAsks.CREDENTIALS.messageKey(), keyOf(status), "the editor highlights them");

		config.setAuthenticationType(OpenApiAuthenticationType.API_KEY);
		config.setApiKeyName("X-Api-Key");
		config.setApiKeyLocation(OpenApiKeyLocation.HEADER);
		final GeboTokenContent wrong = new GeboTokenContent();
		wrong.setToken("k-2");
		final SecretInfo wrongInfo = mock(SecretInfo.class);
		when(wrongInfo.getSecretType()).thenReturn(GeboSecretType.TOKEN);
		when(secrets.getSecretInfoById("wrong")).thenReturn(wrongInfo);
		when(secrets.getSecretContentById("wrong")).thenReturn(wrong);
		config.setSecretCode("wrong");
		status = service.readDescription(config);
		assertTrue(said(status).contains("to the credentials of the chosen secret"), said(status));
		assertEquals(WebServiceDescriptionAsks.CREDENTIALS.messageKey(), keyOf(status));

		// no address of the service yet: the description is where the credentials are asked for
		config.setSecretCode("key");
		readings = 0;
		status = service.readDescription(config);
		final OpenApiServiceConfig read = done(status);
		assertEquals(8, read.getOperations().size());
		assertEquals(2, readings, "first without the credentials, then with them");
		assertTrue(said(status).contains("Read with the credentials"), said(status));
		assertEquals(OpenApiAuthenticationType.API_KEY, read.getAuthenticationType(), "registered with the service");
		assertEquals("key", read.getSecretCode());
	}

	@Test
	void anOpenDescriptionIsReadWithoutCredentialsEvenWhenTheyAreChosen() {
		final OpenApiServiceConfig config = atItsAddress();
		config.setAuthenticationType(OpenApiAuthenticationType.API_KEY);
		config.setApiKeyName("X-Api-Key");
		config.setApiKeyLocation(OpenApiKeyLocation.HEADER);
		config.setSecretCode("key");
		final OperationStatus<OpenApiServiceConfig> status = service.readDescription(config);
		done(status);
		assertEquals(1, readings);
		assertFalse(said(status).contains("Read with the credentials"), said(status));
	}

	@Test
	void whatIsWrongIsSaidBeforeSaving() {
		final OpenApiServiceConfig config = done(service.readDescription(atItsAddress()));
		assertTrue(said(service.insert(config)).contains("Choose the secret"));
		config.setSecretCode("gone");
		assertTrue(said(service.insert(config)).contains("not there any more"));
		config.setSecretCode("key");
		config.setAuthenticationType(OpenApiAuthenticationType.AWS_SIGNATURE);
		assertTrue(said(service.insert(config)).contains("of the kind TOKEN"));
		config.setAuthenticationType(OpenApiAuthenticationType.API_KEY);
		config.setApiKeyName("Content-Type");
		assertTrue(said(service.insert(config)).contains("cannot be the name of a header"));
		config.setApiKeyName("X Key");
		assertTrue(said(service.insert(config)).contains("cannot be the name of a header"));
		config.setApiKeyName("X-Key");
		for (String wrong : new String[] { null, "ftp://a.example.com", "https://u:p@a.example.com",
				"https://a.example.com?x=1", "not an address" }) {
			config.setBaseUrl(wrong);
			assertTrue(said(service.insert(config)).contains("The address of the web service is not right"), wrong);
		}
		config.setBaseUrl("https://a.example.com");
		config.setExportingPrefix("a prefix");
		assertTrue(said(service.insert(config)).contains("prefix"));
		config.setExportingPrefix("orders_");
		operation(config, "GET /broken/{id}").setExported(true);
		assertTrue(said(service.insert(config)).contains("The parameter id of its path is not described"));
		assertTrue(stored.isEmpty());
		operation(config, "GET /broken/{id}").setExported(false);
		done(service.insert(config));
	}

	@Test
	void twoServicesCannotGiveAToolTheSameName() {
		registered();
		final OpenApiServiceConfig other = done(service.readDescription(atItsAddress()));
		other.setSecretCode("key");
		operation(other, "GET /orders/{orderId}").setExported(true);
		assertTrue(said(service.insert(other)).contains("give this one another prefix"));
		other.setExportingPrefix("second_");
		done(service.insert(other));
		assertEquals(2, stored.size());
	}

	@Test
	void theAccessOfAnOperationFollowsItsServiceUnlessItHasItsOwn() {
		final OpenApiServiceConfig saved = registered();
		saved.setAclAliases(List.of(1, 2));
		operation(saved, "POST /orders").setAclInherited(false);
		operation(saved, "POST /orders").setAclAliases(List.of(3));
		final OpenApiServiceConfig updated = done(service.update(saved));
		assertEquals(List.of(1, 2), operation(updated, "GET /orders/{orderId}").getAclAliases());
		assertEquals(List.of(3), operation(updated, "POST /orders").getAclAliases());
	}

	@Test
	void onlyWhoRegisteredItChangesIt() {
		final OpenApiServiceConfig saved = registered();
		doThrow(new SecurityException("no")).when(security).checkBeingCreator(any());
		assertTrue(said(service.update(saved)).contains("Not allowed"));
		assertTrue(said(service.delete(saved)).contains("Not allowed"));
		assertEquals(1, stored.size());
	}

	@Test
	void aDescriptionThatIsNotThereSaysWhere() throws IOException {
		final OpenApiServiceConfig config = atItsAddress();
		config.setDescriptionUrl(address + "/nothing");
		assertTrue(said(service.readDescription(config)).contains("/nothing answers HTTP 404"));
		config.setDescriptionUrl("file:///etc/passwd");
		assertTrue(said(service.readDescription(config)).contains("The address of the description is not right"));
		server.stop(0);
		config.setDescriptionUrl(address + "/openapi.yaml");
		assertTrue(said(service.readDescription(config)).contains("There is no answer from"));
	}

	@Test
	void theAdministratorSaysWhichOperationsAreConfirmed() {
		final OpenApiServiceConfig read = done(service.readDescription(atItsAddress()));
		assertEquals(ToolCallConfirmation.NOT_NEEDED, operation(read, "GET /orders/{orderId}").getConfirmation(), "it only reads");
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, operation(read, "POST /orders").getConfirmation(), "proposed for what writes");

		read.setSecretCode("key");
		operation(read, "GET /orders/{orderId}").setExported(true);
		operation(read, "GET /orders/{orderId}").setConfirmation(ToolCallConfirmation.AGENTS_WAIT);
		operation(read, "POST /orders").setExported(true);
		operation(read, "POST /orders").setConfirmation(ToolCallConfirmation.NOT_NEEDED);
		final OpenApiServiceConfig saved = done(service.insert(read));
		final OpenApiServiceConfig again = done(service.readDescription(saved));
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, operation(again, "GET /orders/{orderId}").getConfirmation());
		assertEquals(ToolCallConfirmation.NOT_NEEDED, operation(again, "POST /orders").getConfirmation(), "a new reading keeps it");

		operation(again, "POST /orders").setConfirmation(null);
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, operation(done(service.update(again)), "POST /orders").getConfirmation(),
				"one that is not said is never called directly by mistake");
	}
}
