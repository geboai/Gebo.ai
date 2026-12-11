/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.model.ToolCallAttribute.Kind;

/** The arguments of a call as a person reads them: every one, its value and what it is. */
class ToolCallAttributesTest {
	private static final String SCHEMA = """
			{"type":"object","$defs":{"Line":{"type":"object","properties":{
			  "product":{"type":"string","description":"The code of the product"},"quantity":{"type":"integer"}}}},
			 "properties":{
			  "customer":{"type":"object","description":"Who orders","properties":{
			    "name":{"type":"string","description":"As on the invoice"},"address":{"type":"object"}}},
			  "lines":{"type":"array","items":{"$ref":"#/$defs/Line"}},
			  "urgent":{"type":"boolean","description":"Sent the same day"},
			  "labels":{"type":"array","items":{"type":"string"}}}}
			""";

	private static List<String> rows(List<ToolCallAttribute> attributes) {
		return attributes.stream().map(x -> x.getAttribute() + " = " + x.getValue()
				+ (x.getDescription() != null ? " (" + x.getDescription() + ")" : "")).toList();
	}

	@Test
	void eachValueIsARowWithWhatTheToolSaysOfIt() {
		assertEquals(
				List.of("customer.name = Bianchi (As on the invoice)", "customer.address.city = Pavia",
						"lines[1].product = P-1 (The code of the product)", "lines[1].quantity = 3",
						"lines[2].product = P-2 (The code of the product)", "lines[2].quantity = 1",
						"urgent = true (Sent the same day)", "labels = new, web", "note = null"),
				rows(ToolCallAttributes.parametersOf(SCHEMA, """
						{"customer":{"name":"Bianchi","address":{"city":"Pavia"}},
						 "lines":[{"product":"P-1","quantity":3},{"product":"P-2","quantity":1}],
						 "urgent":true,"labels":["new","web"],"note":null}""")));
	}

	private static String line(String description, ToolCallAttribute... others) {
		final List<ToolCallAttribute> attributes = new ArrayList<>(List.of(others));
		if (description != null) {
			attributes.add(ToolCallAttribute.of(ToolCallAttribute.Kind.DESCRIPTION, "What it does", description));
		}
		return ToolCallAttributes.lineOf("erp_createOrder", attributes);
	}

	@Test
	void aLineSaysWhatTheCallDoesAndWhoDoesIt() {
		final ToolCallAttribute erp = ToolCallAttribute.of(ToolCallAttribute.Kind.SERVICE, "Web service", "ERP");
		final ToolCallAttribute operation = ToolCallAttribute.of(ToolCallAttribute.Kind.OPERATION, "Operation", "POST /orders");
		assertEquals("Creates an order (ERP)", line("Creates an order.", erp, operation));
		assertEquals("Creates e.g. an order (erp_createOrder)", line("Creates e.g. an order. It needs a customer.\nAnd more"));
		assertEquals("POST /orders of ERP", line(null, erp, operation));
		assertEquals("POST /orders", line(" ", operation));
		assertEquals("erp_createOrder", line(null));
		final String cut = line("word ".repeat(60), erp);
		assertTrue(cut.endsWith("word… (ERP)") && cut.length() < 160, cut);
	}

	@Test
	void nothingIsHiddenOfWhatIsTooLongOrNotReadable() {
		final StringBuilder many = new StringBuilder("{\"lines\":[");
		for (int i = 0; i < 200; i++) {
			many.append(i > 0 ? "," : "").append("{\"product\":\"P-").append(i).append("\"}");
		}
		final List<ToolCallAttribute> together = ToolCallAttributes.parametersOf(SCHEMA, many.append("]}").toString());
		assertEquals(1, together.size(), "together, not cut");
		assertTrue(together.get(0).getValue().contains("P-0\"") && together.get(0).getValue().contains("P-199"));

		assertEquals(List.of("arguments = [1, 2"), rows(ToolCallAttributes.parametersOf(SCHEMA, "[1, 2")));
		assertEquals(List.of("a = 1"), rows(ToolCallAttributes.parametersOf("not a schema", "{\"a\":1}")));
		assertEquals(List.of("empty = {}", "none = []"),
				rows(ToolCallAttributes.parametersOf(null, "{\"empty\":{},\"none\":[]}")));
		assertEquals(List.of("labels = [\"a,b\",\"c\"]"),
				rows(ToolCallAttributes.parametersOf(null, "{\"labels\":[\"a,b\",\"c\"]}")),
				"two values are not taken for three");
		assertEquals(List.of(), ToolCallAttributes.parametersOf(SCHEMA, null));
	}

	@Test
	void aToolThatSaysNothingMoreIsToldByItsDefinition() {
		final List<ToolCallAttribute> attributes = ToolCallAttributes.of("deleteDocument", "Deletes a document.", "{}",
				"{\"id\":\"doc-1\"}");
		assertEquals(List.of(Kind.TOOL, Kind.DESCRIPTION, Kind.PARAMETER),
				attributes.stream().map(ToolCallAttribute::getKind).toList());
		assertEquals(List.of("Tool = deleteDocument", "What it does = Deletes a document.", "id = doc-1"),
				rows(attributes));
	}
}
