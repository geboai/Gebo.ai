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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.openapiclients.model.OpenApiArgument;
import ai.gebo.architecture.openapiclients.model.OpenApiArgumentPlace;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiDescribedAuthentication;
import ai.gebo.architecture.openapiclients.model.OpenApiKeyLocation;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.service.OpenApiDescriptionException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** What is read of the OpenAPI descriptions: the addresses, the ways to authenticate, the operations as tools. */
class OpenApiDescriptionReaderTest {
	private static final JsonMapper JSON = JsonMapper.builder().build();

	static String resource(String name) throws Exception {
		try (InputStream in = OpenApiDescriptionReaderTest.class.getResourceAsStream("/" + name)) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	static OpenApiOperation operation(OpenApiDescription description, String key) {
		return description.operations().stream().filter(x -> key.equals(x.key())).findFirst().orElseThrow();
	}

	private static OpenApiDescription orders() throws Exception {
		return OpenApiDescriptionReader.read(resource("orders-3.1.yaml"),
				URI.create("https://erp.example.com/docs/openapi.yaml"));
	}

	private static JsonNode schema(OpenApiOperation operation) {
		return JSON.readTree(operation.getInputSchema());
	}

	private static List<String> names(OpenApiOperation operation) {
		return operation.getArguments().stream().map(OpenApiArgument::getName).toList();
	}

	private static OpenApiArgument argument(OpenApiOperation operation, String name) {
		return operation.getArguments().stream().filter(x -> name.equals(x.getName())).findFirst().orElseThrow();
	}

	@Test
	void theAddressesAreTheOnesDeclaredWithTheirVariablesAndTheRelativeOnes() throws Exception {
		final OpenApiDescription description = orders();
		assertEquals("Orders of the company", description.title());
		assertEquals(List.of("https://eu.orders.example.com/v1", "https://erp.example.com/v1"),
				description.addresses());
		assertEquals(List.of("https://eu.orders.example.com/v1"),
				OpenApiDescriptionReader.read(resource("orders-3.1.yaml"), null).addresses(),
				"a document has no address of its own");
	}

	@Test
	void theAddressesOfThePathsAndOfTheOperationsAreProposedBeforeTheOneTheDescriptionWasReadAt() throws Exception {
		final String paths = """
				paths:
				  /v1/forecast:
				    servers:
				      - url: https://api.weather.example.com
				      - url: https://customer-api.weather.example.com
				    get:
				      operationId: forecast
				      responses: {'200': {description: ok}}
				  /v1/archive:
				    get:
				      operationId: archive
				      servers:
				        - url: https://archive.weather.example.com/{version}
				          variables: {version: {default: v2}}
				      responses: {'200': {description: ok}}
				""";
		final URI from = URI.create("https://raw.example.org/weather/openapi.yml");
		assertEquals(
				List.of("https://api.weather.example.com", "https://customer-api.weather.example.com",
						"https://archive.weather.example.com/v2", "https://raw.example.org"),
				OpenApiDescriptionReader.read("openapi: 3.1.0\ninfo: {title: Weather, version: '1'}\n" + paths, from)
						.addresses(),
				"with no address of the description, the ones of its paths come first");
		assertEquals(
				List.of("https://weather.example.com/api", "https://api.weather.example.com",
						"https://customer-api.weather.example.com", "https://archive.weather.example.com/v2"),
				OpenApiDescriptionReader.read("openapi: 3.0.3\ninfo: {title: Weather, version: '1'}\n"
						+ "servers:\n  - url: https://weather.example.com/api\n" + paths, from).addresses(),
				"the address of the description first, then the ones of its paths");
	}

	@Test
	void theWaysToAuthenticateAreTheOnesOfThePlatformWhenItHasThem() throws Exception {
		final List<OpenApiDescribedAuthentication> ways = orders().authentications();
		assertEquals(List.of("key", "sso", "machine"), ways.stream().map(x -> x.getName()).toList());
		assertEquals(OpenApiAuthenticationType.API_KEY, ways.get(0).getType());
		assertEquals("X-Api-Key", ways.get(0).getApiKeyName());
		assertEquals(OpenApiKeyLocation.HEADER, ways.get(0).getApiKeyLocation());
		assertNull(ways.get(1).getType(), "the sign-in of a person is not one of them");
		assertEquals(OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS, ways.get(2).getType());
		assertEquals("https://sso.example.com/token", ways.get(2).getTokenUrl());
		assertEquals(List.of("orders.read", "orders.write"), ways.get(2).getScopes());
	}

	@Test
	void anOperationIsAToolWithTheParametersOfItsPathAndItsOwn() throws Exception {
		final OpenApiOperation read = operation(orders(), "GET /orders/{orderId}");
		assertEquals("getOrder", read.getName());
		assertEquals("orders", read.getGroup());
		assertEquals("Reads an order. It gives its lines too.", read.getDescription(), "the summary is not said twice");
		assertEquals(List.of("orderId", "fields", "X-Trace"), names(read),
				"the key and the accepted types are not for who calls the tool");
		assertEquals(OpenApiArgumentPlace.PATH, argument(read, "orderId").getPlace());
		assertEquals(Boolean.FALSE, argument(read, "fields").getExplode());
		assertEquals("The number of the order", schema(read).at("/properties/orderId/description").asString());
		assertEquals("[\"orderId\"]", schema(read).get("required").toString());
		assertEquals(List.of("application/json"), read.getAnswerContentTypes());

		final OpenApiOperation delete = operation(orders(), "DELETE /orders/{orderId}");
		assertEquals("delete_orders_orderId", delete.getName(), "named by its call when it has no name");
		assertEquals(Boolean.TRUE, delete.getDeprecated());
	}

	@Test
	void theNamesAreOnesEveryModelProviderTakes() throws Exception {
		final OpenApiOperation list = operation(orders(), "GET /orders");
		assertEquals("list_orders_all", list.getName());
		assertEquals("integer", schema(list).at("/properties/limit/type").asString(), "or null is left out");
		assertEquals(20, schema(list).at("/properties/limit/default").asInt());
		assertEquals("deepObject", argument(list, "filter").getStyle());
		assertEquals("application/json", argument(list, "where").getContentType());
		for (OpenApiOperation operation : orders().operations()) {
			assertTrue(operation.getName().matches("[A-Za-z0-9_-]{1,48}"), operation.getName());
		}
	}

	@Test
	void thePropertiesOfTheBodyAreArgumentsOfTheTool() throws Exception {
		final OpenApiOperation create = operation(orders(), "POST /orders");
		assertEquals("application/json", create.getBodyContentType(), "JSON when the service takes it");
		assertEquals(List.of("customer", "lines", "note", "priority"), names(create),
				"of all the parts, without what only the service writes");
		final JsonNode schema = schema(create);
		assertEquals("[\"customer\",\"lines\"]", schema.get("required").toString());
		assertEquals("Who ordered. For example: ACME", schema.at("/properties/customer/description").asString());
		assertEquals("integer", schema.at("/properties/lines/items/properties/quantity/type").asString(),
				"the structures it names are in their place");
		assertEquals(0, schema.at("/properties/lines/items/properties/quantity/exclusiveMinimum").asInt());
		assertEquals("string", schema.at("/properties/note/type").asString());
		assertEquals("[\"low\",\"high\"]", schema.at("/properties/priority/enum").toString());
		assertFalse(create.getInputSchema().contains("$ref"));
	}

	@Test
	void aStructureThatContainsItselfIsGivenOnceAndNamedAfter() throws Exception {
		final OpenApiOperation put = operation(orders(), "PUT /categories");
		assertEquals(List.of("body"), names(put), "a list is the body itself");
		final JsonNode category = schema(put).at("/properties/body/items");
		assertEquals("array", category.at("/properties/children/type").asString());
		assertEquals("A group of products. The same structure as Category, again.",
				category.at("/properties/children/items/description").asString());
		assertNull(schema(put).get("required"));
	}

	@Test
	void aFileIsGivenByWhereItIs() throws Exception {
		final OpenApiOperation attach = operation(orders(), "POST /orders/{orderId}/letter");
		assertEquals(List.of("orderId", "letter", "body_orderId", "labels"), names(attach),
				"the same name in two places of the request is told apart");
		assertEquals("orderId", argument(attach, "body_orderId").getWireName());
		assertEquals(Boolean.TRUE, argument(attach, "letter").getFile());
		assertNull(argument(attach, "letter").getRequired(), "the body itself is not required");
		assertTrue(schema(attach).at("/properties/letter/description").asString().contains("location:path"));

		final OpenApiOperation scan = operation(orders(), "PUT /orders/{orderId}/scan");
		assertEquals("application/pdf", scan.getBodyContentType());
		assertEquals(Boolean.TRUE, argument(scan, "body").getFile());
		assertEquals(Boolean.TRUE, argument(scan, "body").getRequired());
	}

	@Test
	void anOperationThatCouldOnlyBeCalledWrongSaysWhy() throws Exception {
		final OpenApiOperation broken = operation(orders(), "GET /broken/{id}");
		assertEquals("The parameter id of its path is not described", broken.getNotUsableWhy());
		broken.setExported(true);
		assertFalse(broken.offered());
	}

	@Test
	void swagger2IsReadToo() throws Exception {
		final OpenApiDescription description = OpenApiDescriptionReader.read(resource("warehouse-swagger2.json"), null);
		assertEquals(List.of("https://warehouse.example.com/api", "http://warehouse.example.com/api"),
				description.addresses(), "the secure one first");
		assertEquals(List.of(OpenApiAuthenticationType.BASIC, OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS),
				description.authentications().stream().map(x -> x.getType()).toList());
		final OpenApiOperation stock = operation(description, "GET /stock");
		assertEquals(List.of("page", "sites", "kinds"), names(stock));
		assertEquals(0, schema(stock).at("/properties/page/exclusiveMinimum").asInt(), "a yes or no becomes the limit");
		assertNull(schema(stock).at("/properties/page").get("minimum"));
		assertEquals(Boolean.FALSE, argument(stock, "sites").getExplode());
		assertEquals(Boolean.TRUE, argument(stock, "kinds").getExplode());
		final OpenApiOperation move = operation(description, "POST /stock");
		assertEquals(List.of("product", "quantity"), names(move));
		assertEquals(Boolean.TRUE, argument(move, "product").getRequired());
		final OpenApiOperation photo = operation(description, "POST /photos");
		assertEquals("multipart/form-data", photo.getBodyContentType());
		assertEquals(Boolean.TRUE, argument(photo, "photo").getFile());
	}

	@Test
	void whatIsNotADescriptionSaysWhatItIs() {
		assertTrue(refused("<!DOCTYPE html><html></html>").contains("web page"));
		assertTrue(refused("{\"name\":\"x\"}").contains("neither"));
		assertTrue(refused("{\"openapi\":\"4.0.0\"}").contains("4.0.0"));
		assertTrue(refused("{\"openapi\":").contains("cannot be read as JSON"));
		assertTrue(refused("openapi: [3.1").contains("cannot be read as YAML"));
		assertTrue(refused("  ").contains("empty"));
		assertTrue(refused("only words").contains("not an OpenAPI description"));
	}

	private static String refused(String text) {
		return assertThrows(OpenApiDescriptionException.class, () -> OpenApiDescriptionReader.read(text, null))
				.getMessage();
	}

	@Test
	void whatIsDescribedInAnotherDocumentIsNeverFetched() throws Exception {
		final OpenApiDescription description = OpenApiDescriptionReader.read("""
				openapi: 3.0.3
				info: { title: Elsewhere, version: '1' }
				paths:
				  /a:
				    post:
				      requestBody: { $ref: 'https://other.example.com/bodies.yaml#/Body' }
				      responses: {}
				  /b:
				    post:
				      requestBody:
				        content:
				          application/json:
				            schema:
				              type: object
				              properties: { size: { $ref: 'sizes.yaml#/Size' } }
				      responses: {}
				""", null);
		assertEquals("Its body is described in another document", operation(description, "POST /a").getNotUsableWhy());
		assertEquals("Its structure is described elsewhere: Size.",
				schema(operation(description, "POST /b")).at("/properties/size/description").asString());
		assertNotNull(operation(description, "POST /b").getInputSchema());
	}
}
