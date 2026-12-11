/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.openapiclients.controllers.OpenApiServiceConfigController;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiDescriptionSource;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.repository.OpenApiServiceConfigRepository;
import ai.gebo.architecture.utils.DataPage;
import ai.gebo.llms.abstraction.layer.controllers.FunctionsLookupController;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboTokenContent;

/**
 * A web service registered from its OpenAPI description over the real path: the
 * administrator reads its description and chooses operations through the
 * administration controller, the operations chosen are in the chooser of the tools,
 * and a call reaches the web service with the credentials kept in the platform.
 */
public class OpenApiServicesIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String CATEGORY = "OPENAPI_WEB_SERVICES_TOOLS";

	@Autowired
	private OpenApiServiceConfigController controller;
	@Autowired
	private OpenApiServiceConfigRepository repository;
	@Autowired
	private FunctionsLookupController chooser;
	@Autowired
	private ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern tools;

	private HttpServer server;
	private String address;
	private final List<String> calls = new CopyOnWriteArrayList<>();

	@BeforeEach
	public void startTheWebService() throws Exception {
		repository.deleteAll();
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		address = "http://127.0.0.1:" + server.getAddress().getPort();
		final String description = """
				openapi: 3.0.3
				info: { title: Stock, version: '2' }
				servers: [ { url: /api } ]
				paths:
				  /products/{code}:
				    get:
				      operationId: getProduct
				      summary: Reads a product and how many there are
				      parameters: [ { name: code, in: path, required: true, schema: { type: string } } ]
				      responses: { '200': { description: ok } }
				  /movements:
				    post:
				      operationId: addMovement
				      summary: Adds a movement of the stock
				      requestBody:
				        required: true
				        content:
				          application/json:
				            schema:
				              type: object
				              required: [product, quantity]
				              properties: { product: { type: string }, quantity: { type: integer } }
				      responses: { '201': { description: created } }
				components: { securitySchemes: { key: { type: http, scheme: bearer } } }
				""";
		server.createContext("/openapi.yaml", exchange -> answer(exchange, 200, description));
		server.createContext("/api", exchange -> {
			final String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			calls.add(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " " + body);
			final boolean known = "Bearer key-of-the-stock"
					.equals(exchange.getRequestHeaders().getFirst("Authorization"));
			answer(exchange, known ? 200 : 401, known ? "{\"there\":12}" : "{\"error\":\"who are you\"}");
		});
		server.start();
	}

	private static void answer(com.sun.net.httpserver.HttpExchange exchange, int status, String text)
			throws java.io.IOException {
		final byte[] body = text.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "application/json");
		exchange.sendResponseHeaders(status, body.length);
		exchange.getResponseBody().write(body);
		exchange.close();
	}

	@AfterEach
	public void stopTheWebService() {
		server.stop(0);
		repository.deleteAll();
	}

	private static OpenApiServiceConfig done(OperationStatus<OpenApiServiceConfig> status) {
		assertFalse(status.isHasErrorMessages(), () -> status.getMessages().stream().map(x -> x.getDetail()).toList() + "");
		return status.getResult();
	}

	private static OpenApiOperation operation(OpenApiServiceConfig service, String name) {
		return service.getOperations().stream().filter(x -> name.equals(x.getName())).findFirst().orElseThrow();
	}

	private List<ToolReference> offered() {
		return chooser.getAllFunctionsTree(null).stream().filter(x -> CATEGORY.equals(x.getCategory().getCode()))
				.flatMap(x -> x.getToolsReference().stream()).toList();
	}

	private ToolCallback tool(String name) {
		return tools.getTools().stream().filter(x -> name.equals(x.getToolDefinition().name())).findFirst()
				.orElseThrow();
	}

	@Test
	public void theOperationsChosenAreInTheChooserAndReachTheWebService() throws Exception {
		final OpenApiServiceConfig given = new OpenApiServiceConfig();
		given.setDescriptionSource(OpenApiDescriptionSource.ADDRESS);
		given.setDescriptionUrl(address + "/openapi.yaml");
		final OpenApiServiceConfig read = done(controller.readOpenApiDescription(given));
		assertEquals(address + "/api", read.getBaseUrl());
		assertEquals("stock_", read.getExportingPrefix());
		assertEquals(OpenApiAuthenticationType.BEARER, read.getAuthenticationType());
		assertEquals(0, repository.count(), "reading saves nothing");

		final GeboTokenContent token = new GeboTokenContent();
		token.setUser("platform");
		token.setToken("key-of-the-stock");
		read.setSecretCode(secretsAccessService.storeSecret(token, "Stock", "openapi-client"));
		assertEquals(GeboSecretType.TOKEN, secretsAccessService.getSecretInfoById(read.getSecretCode()).getSecretType());
		operation(read, "getProduct").setExported(true);
		final OpenApiServiceConfig saved = done(controller.insertOpenApiServiceConfig(read));

		assertEquals(List.of("stock_getProduct"), offered().stream().map(x -> x.getName()).toList(),
				"the ones that were not chosen are not tools");
		assertEquals("Stock: GET /products/{code}. Reads a product and how many there are",
				offered().get(0).getUserUIfunctionDescription());
		assertTrue(chooser.getAllLocalFunctionsTree(null).stream().noneMatch(x -> CATEGORY.equals(x.getCategory().getCode())),
				"they are external tools, and are not offered where only the local ones are");
		assertTrue(chooser.getToolSourceInfos().stream().anyMatch(x -> "Web services tools".equals(x.getDescription())));
		assertEquals("{\"there\":12}", tool("stock_getProduct").call("{\"code\":\"a/b\"}"));
		assertEquals(List.of("GET /api/products/a%2Fb "), calls);

		// what the page reads back, and an operation chosen later
		final OpenApiServiceConfig listed = controller.listOpenApiServiceConfig(firstPage()).getContent().get(0);
		assertNull(operation(listed, "addMovement").getInputSchema(), "kept without its details");
		final OpenApiServiceConfig opened = controller.findOpenApiServiceConfigByCode(saved.getCode()).getResult();
		operation(opened, "addMovement").setExported(true);
		done(controller.updateOpenApiServiceConfig(opened));
		assertEquals(2, offered().size());
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, operation(opened, "addMovement").getConfirmation(), "it writes: proposed so");
		assertEquals(IGConfirmableToolCallback.NOT_CONFIRMED,
				tool("stock_addMovement").call("{\"product\":\"x\",\"quantity\":3}"), "nobody was asked");
		assertEquals(1, calls.size(), "nothing reached the web service");
		operation(opened, "addMovement").setConfirmation(ToolCallConfirmation.NOT_NEEDED);
		done(controller.updateOpenApiServiceConfig(opened));
		assertEquals("{\"there\":12}", tool("stock_addMovement").call("{\"product\":\"x\",\"quantity\":3}"));
		assertEquals("POST /api/movements {\"product\":\"x\",\"quantity\":3}", calls.get(1));

		assertEquals(Boolean.TRUE, controller.deleteOpenApiServiceConfig(opened).getResult());
		assertEquals(0, offered().size());
	}

	private static DataPage firstPage() {
		final DataPage page = new DataPage();
		page.setPage(0);
		page.setPageSize(10);
		return page;
	}

	@Test
	public void aDescriptionGivenAsADocumentIsKeptOutOfTheLists() {
		final OpenApiServiceConfig given = new OpenApiServiceConfig();
		given.setDescriptionSource(OpenApiDescriptionSource.DOCUMENT);
		given.setDescriptionContent("{\"openapi\":\"3.1.0\",\"info\":{\"title\":\"Open\",\"version\":\"1\"},"
				+ "\"servers\":[{\"url\":\"" + address + "/api\"}],"
				+ "\"paths\":{\"/ping\":{\"get\":{\"operationId\":\"ping\",\"responses\":{}}}}}");
		final OpenApiServiceConfig read = done(controller.readOpenApiDescription(given));
		operation(read, "ping").setExported(true);
		final OpenApiServiceConfig saved = done(controller.insertOpenApiServiceConfig(read));
		assertNull(controller.listOpenApiServiceConfig(firstPage()).getContent().get(0).getDescriptionContent());
		assertNotNull(controller.findOpenApiServiceConfigByCode(saved.getCode()).getResult().getDescriptionContent());
		assertEquals("ERROR: the web service answered HTTP 401 Unauthorized: {\"error\":\"who are you\"}",
				tool("open_ping").call("{}"));
	}
}
