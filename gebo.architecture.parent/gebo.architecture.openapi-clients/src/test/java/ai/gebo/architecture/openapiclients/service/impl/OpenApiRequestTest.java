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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import tools.jackson.databind.json.JsonMapper;

/** How the arguments of a tool are written in the request: each stays a value, where the service reads it. */
class OpenApiRequestTest {
	private static final JsonMapper JSON = JsonMapper.builder().build();
	private OpenApiDescription orders;
	private OpenApiDescription warehouse;

	@BeforeEach
	void read() throws Exception {
		orders = OpenApiDescriptionReader.read(OpenApiDescriptionReaderTest.resource("orders-3.1.yaml"), null);
		warehouse = OpenApiDescriptionReader.read(OpenApiDescriptionReaderTest.resource("warehouse-swagger2.json"),
				null);
	}

	private OpenApiRequest request(OpenApiDescription description, String key, String given) throws Exception {
		return OpenApiRequest.of("https://erp.example.com/v1/",
				OpenApiDescriptionReaderTest.operation(description, key), JSON.readTree(given),
				where -> new OpenApiRequest.SentFile(where.substring(where.lastIndexOf('/') + 1), "application/pdf",
						("content of " + where).getBytes(StandardCharsets.UTF_8)));
	}

	private static String body(OpenApiRequest request) {
		return request.body() != null ? new String(request.body(), StandardCharsets.UTF_8) : null;
	}

	@Test
	void aValueInThePathNeverBecomesAnotherPath() throws Exception {
		final URI uri = request(orders, "GET /orders/{orderId}",
				"{\"orderId\":\"../../admin?x=1#y\",\"fields\":[\"a,b\",\"c\"]}").uri();
		assertEquals("https://erp.example.com/v1/orders/..%2F..%2Fadmin%3Fx%3D1%23y?fields=a%2Cb,c", uri.toString());
		for (String wrong : new String[] { "..", ".", "" }) {
			assertTrue(assertThrows(IllegalArgumentException.class,
					() -> request(orders, "GET /orders/{orderId}", "{\"orderId\":\"" + wrong + "\"}")).getMessage()
					.contains("orderId"));
		}
	}

	@Test
	void whatIsRequiredAndMissingIsNamed() {
		assertEquals("these arguments are required and were not given: customer, lines",
				assertThrows(IllegalArgumentException.class, () -> request(orders, "POST /orders", "{\"note\":\"x\"}"))
						.getMessage());
	}

	@Test
	void theQueryIsWrittenAsTheServiceDescribesIt() throws Exception {
		assertEquals("https://erp.example.com/v1/orders?filter%5Bstatus%5D=open%20%26%20late&limit=5&where=%7B%22a%22%3A1%7D",
				request(orders, "GET /orders",
						"{\"filter\":{\"status\":\"open & late\"},\"limit\":5,\"where\":{\"a\":1}}").uri().toString());
		assertEquals("https://erp.example.com/v1/stock?sites=Rome,Milan&kinds=a&kinds=b",
				request(warehouse, "GET /stock", "{\"sites\":[\"Rome\",\"Milan\"],\"kinds\":[\"a\",\"b\"]}").uri()
						.toString());
		assertEquals("https://erp.example.com/v1/stock",
				request(warehouse, "GET /stock", "{\"sites\":null}").uri().toString());
	}

	@Test
	void aHeaderCannotHaveLineBreaks() throws Exception {
		assertEquals("run 7", request(orders, "GET /orders/{orderId}", "{\"orderId\":\"1\",\"X-Trace\":\"run 7\"}")
				.headers().get("X-Trace"));
		assertThrows(IllegalArgumentException.class, () -> request(orders, "GET /orders/{orderId}",
				"{\"orderId\":\"1\",\"X-Trace\":\"a\\r\\nX-Other: b\"}"));
	}

	@Test
	void theBodyIsTheObjectOfItsProperties() throws Exception {
		final OpenApiRequest request = request(orders, "POST /orders",
				"{\"customer\":\"ACME\",\"lines\":[{\"product\":\"p\",\"quantity\":2}],\"priority\":null}");
		assertEquals("{\"customer\":\"ACME\",\"lines\":[{\"product\":\"p\",\"quantity\":2}]}", body(request));
		assertEquals("application/json", request.headers().get("Content-Type"));
		assertEquals("[{\"name\":\"a\"}]", body(request(orders, "PUT /categories", "{\"body\":[{\"name\":\"a\"}]}")));
		assertNull(body(request(orders, "PUT /categories", "{}")), "a body that is not required is not sent empty");
	}

	@Test
	void theFilesAreSentWithTheirNameAndTheirKind() throws Exception {
		final OpenApiRequest request = request(orders, "POST /orders/{orderId}/letter",
				"{\"orderId\":\"7\",\"letter\":\"generated:out/letter.pdf\",\"labels\":[\"a\",\"b\"]}");
		final String type = request.headers().get("Content-Type");
		final String boundary = type.substring(type.indexOf("boundary=") + 9);
		assertEquals("--" + boundary + "\r\nContent-Disposition: form-data; name=\"letter\"; filename=\"letter.pdf\"\r\n"
				+ "Content-Type: application/pdf\r\n\r\ncontent of generated:out/letter.pdf\r\n--" + boundary
				+ "\r\nContent-Disposition: form-data; name=\"labels\"\r\n\r\na\r\n--" + boundary
				+ "\r\nContent-Disposition: form-data; name=\"labels\"\r\n\r\nb\r\n--" + boundary + "--\r\n",
				body(request));
		final OpenApiRequest scan = request(orders, "PUT /orders/{orderId}/scan",
				"{\"orderId\":\"7\",\"body\":\"generated:scan.pdf\"}");
		assertEquals("content of generated:scan.pdf", body(scan));
		assertEquals("application/pdf", scan.headers().get("Content-Type"));
	}

	@Test
	void theCredentialsTakeThePlaceOfWhatAnArgumentGave() throws Exception {
		final OpenApiRequest request = request(orders, "GET /orders", "{\"limit\":5}");
		request.queryParameter("limit", "key&1");
		request.header("x-trace", "a");
		request.header("X-Trace", "b");
		request.cookie("session", "s 1");
		assertEquals("limit=key%261", request.uri().getRawQuery());
		assertEquals("b", request.headers().get("X-Trace"));
		assertEquals(2, request.headers().size());
		assertEquals("session=s%201", request.headers().get("Cookie"));
	}
}
