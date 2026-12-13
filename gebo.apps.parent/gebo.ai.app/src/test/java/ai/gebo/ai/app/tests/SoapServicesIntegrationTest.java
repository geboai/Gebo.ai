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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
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
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.soapclients.controllers.SoapServiceConfigController;
import ai.gebo.architecture.soapclients.model.SoapDescriptionSource;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapPasswordType;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import ai.gebo.architecture.soapclients.repository.SoapServiceConfigRepository;
import ai.gebo.architecture.utils.DataPage;
import ai.gebo.llms.abstraction.layer.controllers.FunctionsLookupController;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;

/**
 * A SOAP web service registered from its WSDL over the real path: the administrator
 * reads the WSDL and chooses operations through the administration controller, the
 * operations chosen are in the chooser of the tools, and a call reaches the web service
 * with the HTTP credentials and the WS-Security header made from the secrets kept in
 * the platform.
 */
public class SoapServicesIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String CATEGORY = "SOAP_WEB_SERVICES_TOOLS";
	private static final String ANSWER = """
			<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"><soap:Body>
			<GetHistoryResponse xmlns="http://tempuri.org/"><entry>2+3=5</entry><entry>4+4=8</entry></GetHistoryResponse>
			</soap:Body></soap:Envelope>""";

	@Autowired
	private SoapServiceConfigController controller;
	@Autowired
	private SoapServiceConfigRepository repository;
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
		final String wsdl = wsdl(address + "/calculator.asmx");
		server.createContext("/calculator.asmx", exchange -> {
			if ("GET".equals(exchange.getRequestMethod())) {
				answer(exchange, 200, "text/xml", wsdl);
				return;
			}
			final String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			calls.add(exchange.getRequestHeaders().getFirst("SOAPAction") + " " + body);
			final boolean known = ("Basic " + Base64.getEncoder()
					.encodeToString("platform:s3cret".getBytes(StandardCharsets.UTF_8)))
					.equals(exchange.getRequestHeaders().getFirst("Authorization"));
			answer(exchange, known ? 200 : 401, "text/xml; charset=utf-8", known ? ANSWER : "who are you");
		});
		server.start();
	}

	private static String wsdl(String location) {
		return """
				<?xml version="1.0" encoding="utf-8"?>
				<wsdl:definitions xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/" xmlns:tns="http://tempuri.org/"
				  xmlns:s="http://www.w3.org/2001/XMLSchema" xmlns:wsdl="http://schemas.xmlsoap.org/wsdl/" targetNamespace="http://tempuri.org/">
				  <wsdl:types>
				    <s:schema elementFormDefault="qualified" targetNamespace="http://tempuri.org/">
				      <s:element name="Add"><s:complexType><s:sequence>
				        <s:element name="intA" type="s:int"/><s:element name="intB" type="s:int"/>
				      </s:sequence></s:complexType></s:element>
				      <s:element name="AddResponse"><s:complexType><s:sequence><s:element name="AddResult" type="s:int"/></s:sequence></s:complexType></s:element>
				      <s:element name="GetHistory"><s:complexType><s:sequence><s:element minOccurs="0" name="last" type="s:int"/></s:sequence></s:complexType></s:element>
				      <s:element name="GetHistoryResponse"><s:complexType><s:sequence>
				        <s:element minOccurs="0" maxOccurs="unbounded" name="entry" type="s:string"/>
				      </s:sequence></s:complexType></s:element>
				    </s:schema>
				  </wsdl:types>
				  <wsdl:message name="AddIn"><wsdl:part name="parameters" element="tns:Add"/></wsdl:message>
				  <wsdl:message name="AddOut"><wsdl:part name="parameters" element="tns:AddResponse"/></wsdl:message>
				  <wsdl:message name="HistoryIn"><wsdl:part name="parameters" element="tns:GetHistory"/></wsdl:message>
				  <wsdl:message name="HistoryOut"><wsdl:part name="parameters" element="tns:GetHistoryResponse"/></wsdl:message>
				  <wsdl:portType name="CalculatorSoap">
				    <wsdl:operation name="Add"><wsdl:documentation>Adds two integers.</wsdl:documentation>
				      <wsdl:input message="tns:AddIn"/><wsdl:output message="tns:AddOut"/></wsdl:operation>
				    <wsdl:operation name="GetHistory"><wsdl:documentation>The last additions.</wsdl:documentation>
				      <wsdl:input message="tns:HistoryIn"/><wsdl:output message="tns:HistoryOut"/></wsdl:operation>
				  </wsdl:portType>
				  <wsdl:binding name="CalculatorSoap" type="tns:CalculatorSoap">
				    <soap:binding transport="http://schemas.xmlsoap.org/soap/http"/>
				    <wsdl:operation name="Add"><soap:operation soapAction="http://tempuri.org/Add" style="document"/>
				      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output></wsdl:operation>
				    <wsdl:operation name="GetHistory"><soap:operation soapAction="http://tempuri.org/GetHistory" style="document"/>
				      <wsdl:input><soap:body use="literal"/></wsdl:input><wsdl:output><soap:body use="literal"/></wsdl:output></wsdl:operation>
				  </wsdl:binding>
				  <wsdl:service name="Calculator">
				    <wsdl:port name="CalculatorSoap" binding="tns:CalculatorSoap"><soap:address location="%s"/></wsdl:port>
				  </wsdl:service>
				</wsdl:definitions>
				""".formatted(location);
	}

	private static void answer(com.sun.net.httpserver.HttpExchange exchange, int status, String type, String text)
			throws java.io.IOException {
		final byte[] body = text.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", type);
		exchange.sendResponseHeaders(status, body.length);
		exchange.getResponseBody().write(body);
		exchange.close();
	}

	@AfterEach
	public void stopTheWebService() {
		server.stop(0);
		repository.deleteAll();
	}

	private static SoapServiceConfig done(OperationStatus<SoapServiceConfig> status) {
		assertFalse(status.isHasErrorMessages(), () -> status.getMessages().stream().map(x -> x.getDetail()).toList() + "");
		return status.getResult();
	}

	private static SoapOperation operation(SoapServiceConfig service, String name) {
		return service.getOperations().stream().filter(x -> name.equals(x.getOperationName())).findFirst().orElseThrow();
	}

	private List<ToolReference> offered() {
		return chooser.getAllFunctionsTree(null).stream().filter(x -> CATEGORY.equals(x.getCategory().getCode()))
				.flatMap(x -> x.getToolsReference().stream()).toList();
	}

	private ToolCallback tool(String name) {
		return tools.getTools().stream().filter(x -> name.equals(x.getToolDefinition().name())).findFirst()
				.orElseThrow();
	}

	private static DataPage firstPage() {
		final DataPage page = new DataPage();
		page.setPage(0);
		page.setPageSize(10);
		return page;
	}

	@Test
	public void theOperationsChosenAreInTheChooserAndReachTheWebServiceSecured() throws Exception {
		final SoapServiceConfig given = new SoapServiceConfig();
		given.setDescriptionSource(SoapDescriptionSource.ADDRESS);
		given.setDescriptionUrl(address + "/calculator.asmx?wsdl");
		final SoapServiceConfig read = done(controller.readSoapDescription(given));
		assertEquals(address + "/calculator.asmx", read.getEndpointUrl());
		assertEquals(SoapVersion.SOAP_11, read.getSoapVersion());
		assertEquals("CalculatorSoap", read.getPortName());
		assertEquals("calculator_", read.getExportingPrefix());
		assertEquals(OpenApiAuthenticationType.NONE, read.getAuthenticationType());
		assertEquals(0, repository.count(), "reading saves nothing");

		final GeboUsernamePasswordContent user = new GeboUsernamePasswordContent();
		user.setUsername("platform");
		user.setPassword("s3cret");
		final String secret = secretsAccessService.storeSecret(user, "Calculator", "soap-tools");
		read.setAuthenticationType(OpenApiAuthenticationType.BASIC);
		read.setSecretCode(secret);
		read.setWssUsernameToken(Boolean.TRUE);
		read.setWssUsernameSecretCode(secret);
		read.setWssPasswordType(SoapPasswordType.DIGEST);
		operation(read, "GetHistory").setExported(true);
		final SoapServiceConfig saved = done(controller.insertSoapServiceConfig(read));

		assertEquals(List.of("calculator_GetHistory"), offered().stream().map(x -> x.getName()).toList(),
				"the ones that were not chosen are not tools");
		assertEquals("Calculator: GetHistory. The last additions.", offered().get(0).getUserUIfunctionDescription());
		assertTrue(chooser.getToolSourceInfos().stream().anyMatch(x -> "SOAP web services tools".equals(x.getDescription())));
		assertEquals(ToolCallConfirmation.NOT_NEEDED, operation(saved, "GetHistory").getConfirmation(),
				"it reads: proposed so");
		assertEquals("<GetHistoryResponse>\n  <entry>2+3=5</entry>\n  <entry>4+4=8</entry>\n</GetHistoryResponse>",
				tool("calculator_GetHistory").call("{\"last\":2}"));
		assertEquals(1, calls.size());
		assertTrue(calls.get(0).startsWith("\"http://tempuri.org/GetHistory\" "), calls.get(0));
		assertTrue(calls.get(0).contains("<ns1:last>2</ns1:last>"), calls.get(0));
		assertTrue(calls.get(0).contains("wsse:UsernameToken") && calls.get(0).contains("#PasswordDigest"), calls.get(0));
		assertFalse(calls.get(0).contains("s3cret"), "the password is not sent");

		// what the page reads back, and an operation chosen later
		final SoapServiceConfig listed = controller.listSoapServiceConfig(firstPage()).getContent().get(0);
		assertNull(operation(listed, "Add").getInputSchema(), "kept without its details");
		final SoapServiceConfig opened = controller.findSoapServiceConfigByCode(saved.getCode()).getResult();
		operation(opened, "Add").setExported(true);
		done(controller.updateSoapServiceConfig(opened));
		assertEquals(2, offered().size());
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, operation(opened, "Add").getConfirmation(), "it writes: proposed so");
		assertEquals(IGConfirmableToolCallback.NOT_CONFIRMED, tool("calculator_Add").call("{\"intA\":2,\"intB\":3}"),
				"nobody was asked");
		assertEquals(1, calls.size(), "nothing reached the web service");

		assertEquals(Boolean.TRUE, controller.deleteSoapServiceConfig(opened).getResult());
		assertEquals(0, offered().size());
	}

	@Test
	public void aWsdlGivenAsADocumentIsKeptOutOfTheListsAndTheRefusalIsTold() {
		final SoapServiceConfig given = new SoapServiceConfig();
		given.setDescriptionSource(SoapDescriptionSource.DOCUMENT);
		given.setDescriptionContent(wsdl(address + "/calculator.asmx"));
		final SoapServiceConfig read = done(controller.readSoapDescription(given));
		operation(read, "GetHistory").setExported(true);
		final SoapServiceConfig saved = done(controller.insertSoapServiceConfig(read));
		assertNull(controller.listSoapServiceConfig(firstPage()).getContent().get(0).getDescriptionContent());
		assertEquals(given.getDescriptionContent(),
				controller.findSoapServiceConfigByCode(saved.getCode()).getResult().getDescriptionContent());
		final String refused = tool("calculator_GetHistory").call("{}");
		assertTrue(refused.startsWith("ERROR: ") && refused.contains("401"), refused);
	}
}
