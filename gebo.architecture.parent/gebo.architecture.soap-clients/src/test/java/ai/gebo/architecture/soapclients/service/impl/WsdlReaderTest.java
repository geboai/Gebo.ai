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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.soapclients.model.SoapBindingStyle;
import ai.gebo.architecture.soapclients.model.SoapDescribedPort;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import ai.gebo.architecture.soapclients.service.SoapDescriptionException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class WsdlReaderTest {
	private static final JsonMapper JSON = JsonMapper.builder().build();

	static byte[] resource(String name) throws Exception {
		try (InputStream in = WsdlReaderTest.class.getResourceAsStream("/" + name)) {
			return in.readAllBytes();
		}
	}

	static SoapDescription read(String name, URI from) throws Exception {
		return WsdlReader.read(resource(name), from, location -> {
			throw new SoapDescriptionException("no import expected: " + location);
		}, 10, 12);
	}

	private static SoapOperation operation(SoapDescription description, String binding, String name) {
		return description.operationsByBinding().get(binding).stream().filter(x -> x.getOperationName().equals(name))
				.findFirst().orElseThrow();
	}

	@Test
	void theDocumentLiteralPortsAndOperationsAreRead() throws Exception {
		final SoapDescription description = read("calculator.wsdl", URI.create("http://calculator.example.com/c?wsdl"));
		assertEquals("Calculator", description.title());
		assertEquals(2, description.ports().size());
		final SoapDescribedPort soap11 = description.ports().get(0);
		assertEquals("CalculatorSoap", soap11.getPortName());
		assertEquals(SoapVersion.SOAP_11, soap11.getSoapVersion());
		assertEquals("http://calculator.example.com/calculator.asmx", soap11.getAddress());
		assertNull(soap11.getAddressing());
		final SoapDescribedPort soap12 = description.ports().get(1);
		assertEquals(SoapVersion.SOAP_12, soap12.getSoapVersion());
		// the policy it refers to asks for WS-Addressing and a UsernameToken
		assertEquals(Boolean.TRUE, soap12.getAddressing());
		assertEquals(List.of("CalculatorSoap12"), description.usernameToken());
		assertTrue(description.x509Token().isEmpty());

		final SoapOperation add = operation(description, "CalculatorSoap", "Add");
		assertEquals("Add", add.getName());
		assertEquals("http://tempuri.org/Add", add.getSoapAction());
		assertEquals("http://tempuri.org/Calculator/AddRequest", add.getAddressingAction());
		assertEquals(SoapBindingStyle.DOCUMENT, add.getStyle());
		assertEquals("Adds two integers.", add.getDescription());
		assertNull(add.getNotUsableWhy());
		// the wrapper is unwrapped: its children are the arguments
		final JsonNode schema = JSON.readTree(add.getInputSchema());
		assertEquals("integer", schema.path("properties").path("intA").path("type").asString());
		assertEquals("The first number", schema.path("properties").path("intA").path("description").asString());
		assertEquals(List.of("intA", "intB"), texts(schema.path("required")));
		assertEquals(1, add.getInputParts().size());
		assertNull(add.getInputParts().get(0).getArgument());
		assertEquals("http://tempuri.org/", add.getInputParts().get(0).getNode().getNamespace());
		// the name says it only adds: a person allows it; GetHistory only reads
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, add.confirmationOrProposed());
		assertEquals(ToolCallConfirmation.NOT_NEEDED,
				operation(description, "CalculatorSoap", "GetHistory").confirmationOrProposed());
	}

	@Test
	void complexTypesHeadersAndRpcAreRead() throws Exception {
		final SoapDescription description = read("orders.wsdl", URI.create("http://orders.example.com/svc?wsdl"));
		assertEquals("OrdersService", description.title());
		// a relative address is read from the address of the WSDL
		assertEquals("http://orders.example.com/orders", description.ports().get(0).getAddress());

		final SoapOperation create = operation(description, "OrdersBinding", "CreateOrder");
		assertNull(create.getNotUsableWhy());
		assertEquals(2, create.getInputParts().size());
		assertEquals(Boolean.TRUE, create.getInputParts().get(0).getHeader());
		assertEquals("auth", create.getInputParts().get(0).getArgument());
		final JsonNode properties = JSON.readTree(create.getInputSchema()).path("properties");
		// an extension has the children of its base, then its own, and the attributes
		final JsonNode customer = properties.path("customer");
		assertEquals(List.of("name", "id", "vip"), names(customer.path("properties")));
		assertEquals(List.of("name", "id"), texts(customer.path("required")));
		assertEquals(List.of("NEW", "SHIPPED"), texts(properties.path("status").path("enum")));
		assertEquals("array", properties.path("codes").path("type").asString());
		assertEquals("integer", properties.path("codes").path("items").path("type").asString());
		assertEquals("array", properties.path("line").path("type").asString());
		assertEquals("integer", properties.path("line").path("items").path("properties").path("quantity")
				.path("type").asString());
		// simple content with an attribute: its text is the value
		assertEquals(List.of("value", "currency"), names(properties.path("total").path("properties")));
		assertEquals("number", properties.path("total").path("properties").path("value").path("type").asString());
		// a type that contains itself is followed once
		assertEquals(List.of("label"), names(properties.path("category").path("properties")));
		// one of a choice: none is required
		final List<String> required = texts(JSON.readTree(create.getInputSchema()).path("required"));
		assertFalse(required.contains("email"));
		assertTrue(required.contains("auth"));
		assertTrue(required.contains("line"));
		assertEquals("apiKey",
				names(properties.path("auth").path("properties")).get(0));

		final SoapOperation count = operation(description, "OrdersBinding", "CountOrders");
		assertEquals(SoapBindingStyle.RPC, count.getStyle());
		assertEquals("urn:example:orders:rpc", count.getRpcNamespace());
		final JsonNode countProperties = JSON.readTree(count.getInputSchema()).path("properties");
		assertEquals("date", countProperties.path("from").path("format").asString());
		assertEquals(List.of("NEW", "SHIPPED"), texts(countProperties.path("status").path("enum")));

		final SoapOperation legacy = operation(description, "LegacyBinding", "CountOrders");
		assertNotNull(legacy.getNotUsableWhy());
		assertTrue(legacy.getNotUsableWhy().contains("encoded"));
		assertNull(legacy.getInputSchema());
	}

	@Test
	void aDocumentImportsNothingAndADoctypeIsRefused() throws Exception {
		final String wsdl = """
				<definitions xmlns="http://schemas.xmlsoap.org/wsdl/" targetNamespace="urn:x">
				  <import namespace="urn:y" location="other.wsdl"/>
				</definitions>""";
		final SoapDescriptionException relative = assertThrows(SoapDescriptionException.class,
				() -> WsdlReader.read(wsdl.getBytes(StandardCharsets.UTF_8), null, x -> new byte[0], 10, 12));
		assertTrue(relative.getMessage().contains("give the address of the WSDL"), relative.getMessage());
		final String entities = """
				<?xml version="1.0"?>
				<!DOCTYPE definitions [<!ENTITY e SYSTEM "file:///etc/passwd">]>
				<definitions xmlns="http://schemas.xmlsoap.org/wsdl/">&e;</definitions>""";
		final SoapDescriptionException doctype = assertThrows(SoapDescriptionException.class,
				() -> WsdlReader.read(entities.getBytes(StandardCharsets.UTF_8), null, x -> new byte[0], 10, 12));
		assertTrue(doctype.getMessage().contains("DOCTYPE"), doctype.getMessage());
		final SoapDescriptionException wsdl20 = assertThrows(SoapDescriptionException.class,
				() -> WsdlReader.read("<description xmlns=\"http://www.w3.org/ns/wsdl\"/>".getBytes(), null,
						x -> new byte[0], 10, 12));
		assertTrue(wsdl20.getMessage().contains("WSDL 2.0"));
	}

	@Test
	void theImportedSchemasAreReadThroughTheFetcher() throws Exception {
		final String wsdl = """
				<definitions xmlns="http://schemas.xmlsoap.org/wsdl/" xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/"
				    xmlns:t="urn:t" xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="urn:w" xmlns:w="urn:w">
				  <types>
				    <xs:schema targetNamespace="urn:w"><xs:import namespace="urn:t" schemaLocation="types.xsd"/></xs:schema>
				  </types>
				  <message name="In"><part name="p" element="t:Ping"/></message>
				  <portType name="P"><operation name="Ping"><input message="w:In"/></operation></portType>
				  <binding name="B" type="w:P"><soap:binding style="document" transport="http://schemas.xmlsoap.org/soap/http"/>
				    <operation name="Ping"><soap:operation soapAction=""/><input><soap:body use="literal"/></input></operation>
				  </binding>
				  <service name="S"><port name="Port" binding="w:B"><soap:address location="http://h.example/s"/></port></service>
				</definitions>""";
		final String types = """
				<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema" targetNamespace="urn:t" elementFormDefault="qualified">
				  <xs:element name="Ping"><xs:complexType><xs:sequence>
				    <xs:element name="text" type="xs:string"/></xs:sequence></xs:complexType></xs:element>
				</xs:schema>""";
		final List<URI> fetched = new ArrayList<>();
		final SoapDescription description = WsdlReader.read(wsdl.getBytes(StandardCharsets.UTF_8),
				URI.create("http://h.example/s?wsdl"), location -> {
					fetched.add(location);
					return types.getBytes(StandardCharsets.UTF_8);
				}, 10, 12);
		assertEquals(List.of(URI.create("http://h.example/types.xsd")), fetched);
		final SoapOperation ping = description.operationsByBinding().get("B").get(0);
		assertNull(ping.getNotUsableWhy());
		assertEquals("urn:t", ping.getInputParts().get(0).getNode().getChildren().get(0).getNamespace());
		assertEquals(List.of("text"), texts(JSON.readTree(ping.getInputSchema()).path("required")));

		// an imported schema with a DOCTYPE is refused in any encoding, before XmlSchema parses it
		final String entities = "<?xml version=\"1.0\" encoding=\"UTF-16\"?>\n"
				+ "<!DOCTYPE xs:schema [<!ENTITY e SYSTEM \"file:///etc/passwd\">]>\n" + types;
		final SoapDescriptionException doctype = assertThrows(SoapDescriptionException.class,
				() -> WsdlReader.read(wsdl.getBytes(StandardCharsets.UTF_8), URI.create("http://h.example/s?wsdl"),
						location -> entities.getBytes(StandardCharsets.UTF_16), 10, 12));
		assertTrue(doctype.getMessage().contains("types.xsd"), doctype.getMessage());
	}

	static List<String> texts(JsonNode array) {
		final List<String> found = new ArrayList<>();
		array.forEach(x -> found.add(x.asString()));
		return found;
	}

	static List<String> names(JsonNode object) {
		final List<String> found = new ArrayList<>();
		for (Map.Entry<String, JsonNode> entry : object.properties()) {
			found.add(entry.getKey());
		}
		return found;
	}
}
