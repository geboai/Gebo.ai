/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.service.WebServiceDescriptionAsks;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiAuthenticator;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiHttpClient;
import ai.gebo.architecture.soapclients.config.SoapClientsConfig;
import ai.gebo.architecture.soapclients.model.SoapDescriptionSource;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;
import ai.gebo.architecture.soapclients.repository.SoapServiceConfigRepository;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityService;

/** Reading the WSDL of a web service that protects it. */
class SoapServiceManagementServiceTest {
	private static final String ADA = "Basic "
			+ Base64.getEncoder().encodeToString("ada:s3cret".getBytes(StandardCharsets.UTF_8));
	private final IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
	private SoapServiceManagementServiceImpl service;
	private HttpServer server;
	private String address;
	private int readings = 0;
	private int refused = 0;

	@BeforeEach
	void start() throws Exception {
		final byte[] wsdl = WsdlReaderTest.resource("calculator.wsdl");
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		address = "http://127.0.0.1:" + server.getAddress().getPort() + "/calculator.asmx?wsdl";
		server.createContext("/calculator.asmx", exchange -> {
			readings++;
			final boolean known = ADA.equals(exchange.getRequestHeaders().getFirst("Authorization"));
			if (!known) {
				refused++;
			}
			final byte[] body = known ? wsdl : "who are you".getBytes(StandardCharsets.UTF_8);
			if (!known) {
				exchange.getResponseHeaders().add("WWW-Authenticate", "Basic realm=\"calculator\"");
			}
			exchange.sendResponseHeaders(known ? 200 : 401, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
		final OpenApiClientsConfig httpSettings = new OpenApiClientsConfig();
		service = new SoapServiceManagementServiceImpl(mock(SoapServiceConfigRepository.class),
				mock(IGSecurityService.class), secrets,
				new OpenApiHttpClient(httpSettings, TestCertificates.provider(null)),
				new OpenApiAuthenticator(secrets, null, httpSettings), new SoapCredentials(secrets),
				new SoapClientsConfig(), TestCertificates.provider(null));
		for (String[] user : new String[][] { { "user", "s3cret" }, { "wrong", "guess" } }) {
			final GeboUsernamePasswordContent content = new GeboUsernamePasswordContent();
			content.setUsername("ada");
			content.setPassword(user[1]);
			when(secrets.getSecretContentById(user[0])).thenReturn(content);
		}
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private SoapServiceConfig atItsAddress() {
		final SoapServiceConfig config = new SoapServiceConfig();
		config.setDescriptionSource(SoapDescriptionSource.ADDRESS);
		config.setDescriptionUrl(address);
		return config;
	}

	private static String said(OperationStatus<?> status) {
		return String.join("; ", status.getMessages().stream().map(x -> x.getSummary() + ": " + x.getDetail()).toList());
	}

	private static String keyOf(OperationStatus<?> status) {
		return status.getMessages().stream().filter(x -> x.getSeverity() == MsgServerity.error).map(GUserMessage::getKey)
				.findFirst().orElse(null);
	}

	@Test
	void aProtectedWsdlAsksForCredentialsAndIsReadWithTheChosenOnes() {
		final SoapServiceConfig config = atItsAddress();
		OperationStatus<SoapServiceConfig> status = service.readDescription(config);
		assertTrue(status.isHasErrorMessages());
		assertTrue(said(status).contains("HTTP 401: it asks for credentials"), said(status));
		assertEquals(WebServiceDescriptionAsks.CREDENTIALS.messageKey(), keyOf(status), "the editor highlights them");

		config.setAuthenticationType(OpenApiAuthenticationType.BASIC);
		config.setSecretCode("wrong");
		status = service.readDescription(config);
		assertTrue(said(status).contains("to the credentials of the chosen secret"), said(status));
		assertEquals(WebServiceDescriptionAsks.CREDENTIALS.messageKey(), keyOf(status));

		// no address of the service yet: the WSDL is where the credentials are asked for
		config.setSecretCode("user");
		readings = 0;
		refused = 0;
		status = service.readDescription(config);
		assertFalse(status.isHasErrorMessages(), said(status));
		assertEquals(2, readings, "first without the credentials, then with them");
		assertEquals(1, refused);
		assertTrue(said(status).contains("Read with the credentials"), said(status));
		final SoapServiceConfig read = status.getResult();
		assertEquals(OpenApiAuthenticationType.BASIC, read.getAuthenticationType(), "registered with the service");
		assertEquals("user", read.getSecretCode());
		assertEquals("http://calculator.example.com/calculator.asmx", read.getEndpointUrl());
		assertFalse(read.getOperations().isEmpty());
	}
}
