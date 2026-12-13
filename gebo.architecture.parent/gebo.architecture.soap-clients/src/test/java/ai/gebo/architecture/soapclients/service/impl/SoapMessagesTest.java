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

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import ai.gebo.architecture.soapclients.model.SoapKeyReference;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapPasswordType;
import ai.gebo.architecture.soapclients.model.SoapSignatureAlgorithm;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import tools.jackson.databind.json.JsonMapper;

/** The envelopes written from the arguments of the tools, and their WS-Security. */
class SoapMessagesTest {
	private static final JsonMapper JSON = JsonMapper.builder().build();

	private static SoapOperation operation(String wsdl, String binding, String name) throws Exception {
		return WsdlReaderTest.read(wsdl, URI.create("http://h.example/s?wsdl")).operationsByBinding().get(binding)
				.stream().filter(x -> x.getOperationName().equals(name)).findFirst().orElseThrow();
	}

	private static Document reread(SoapEnvelopeWriter.Envelope envelope) throws Exception {
		return SoapXml.parse(SoapXml.write(envelope.document()));
	}

	private static Element only(Document document, String namespace, String name) {
		final NodeList found = document.getElementsByTagNameNS(namespace, name);
		assertEquals(1, found.getLength(), name);
		return (Element) found.item(0);
	}

	@Test
	void aWrappedDocumentOperationIsWrittenWithTheNamesOfItsSchema() throws Exception {
		final SoapEnvelopeWriter.Envelope envelope = SoapEnvelopeWriter.write(SoapVersion.SOAP_11,
				operation("calculator.wsdl", "CalculatorSoap", "Add"), JSON.readTree("{\"intB\":3,\"intA\":2.0}"),
				"http://h.example/s", false);
		final Document written = reread(envelope);
		assertEquals(SoapXml.SOAP_11_ENVELOPE, written.getDocumentElement().getNamespaceURI());
		// no header without something to put there
		assertEquals(0, written.getElementsByTagNameNS(SoapXml.SOAP_11_ENVELOPE, "Header").getLength());
		final Element add = only(written, "http://tempuri.org/", "Add");
		final List<Element> children = SoapXml.children(add);
		// in the order of the schema, a whole number written as one
		assertEquals("intA", children.get(0).getLocalName());
		assertEquals("2", children.get(0).getTextContent());
		assertEquals("http://tempuri.org/", children.get(1).getNamespaceURI());
		assertEquals("3", children.get(1).getTextContent());

		final IllegalArgumentException missing = assertThrows(IllegalArgumentException.class,
				() -> SoapEnvelopeWriter.write(SoapVersion.SOAP_11, operation("calculator.wsdl", "CalculatorSoap", "Add"),
						JSON.readTree("{\"intA\":2}"), "http://h.example/s", false));
		assertTrue(missing.getMessage().contains("intB"), missing.getMessage());
		final IllegalArgumentException fraction = assertThrows(IllegalArgumentException.class,
				() -> SoapEnvelopeWriter.write(SoapVersion.SOAP_11, operation("calculator.wsdl", "CalculatorSoap", "Add"),
						JSON.readTree("{\"intA\":2.5,\"intB\":1}"), "http://h.example/s", false));
		assertTrue(fraction.getMessage().contains("whole number"), fraction.getMessage());
	}

	@Test
	void anArgumentStaysAValue() throws Exception {
		final Document written = reread(SoapEnvelopeWriter.write(SoapVersion.SOAP_11,
				operation("calculator.wsdl", "CalculatorSoap", "GetHistory"),
				JSON.readTree("{\"last\":\"</last><evil/>\"}"), "http://h.example/s", false));
		assertEquals(0, written.getElementsByTagName("evil").getLength());
		assertEquals("</last><evil/>", only(written, "http://tempuri.org/", "last").getTextContent());
	}

	@Test
	void headersAttributesListsAndUnqualifiedElementsAreWritten() throws Exception {
		final String arguments = """
				{"auth":{"apiKey":"k-1"},
				 "customer":{"id":"C7","name":"Ada","vip":true},
				 "status":"NEW","codes":[1,2,3],
				 "line":[{"sku":"A","quantity":1},{"sku":"B","quantity":2}],
				 "total":{"value":12.50,"currency":"EUR"},
				 "email":"ada@example.com"}""";
		final SoapEnvelopeWriter.Envelope envelope = SoapEnvelopeWriter.write(SoapVersion.SOAP_11,
				operation("orders.wsdl", "OrdersBinding", "CreateOrder"), JSON.readTree(arguments),
				"http://h.example/s", false);
		final Document written = reread(envelope);
		final Element header = only(written, SoapXml.SOAP_11_ENVELOPE, "Header");
		final Element credentials = SoapXml.children(header).get(0);
		assertEquals("Credentials", credentials.getLocalName());
		assertEquals("urn:example:orders:types", credentials.getNamespaceURI());
		// elementFormDefault unqualified: the children have no namespace
		assertNull(SoapXml.children(credentials).get(0).getNamespaceURI());
		final Element create = only(written, "urn:example:orders:types", "CreateOrder");
		final List<Element> children = SoapXml.children(create);
		assertEquals(List.of("customer", "status", "codes", "line", "line", "total", "email"),
				children.stream().map(Element::getLocalName).toList());
		assertEquals("C7", children.get(0).getAttribute("id"));
		assertEquals("Ada", SoapXml.children(children.get(0)).get(0).getTextContent());
		assertEquals("1 2 3", children.get(2).getTextContent());
		assertEquals("12.5", children.get(5).getTextContent());
		assertEquals("EUR", children.get(5).getAttribute("currency"));

		final IllegalArgumentException missing = assertThrows(IllegalArgumentException.class,
				() -> SoapEnvelopeWriter.write(SoapVersion.SOAP_11, operation("orders.wsdl", "OrdersBinding", "CreateOrder"),
						JSON.readTree("{\"customer\":{\"name\":\"Ada\"},\"status\":\"NEW\",\"total\":1}"),
						"http://h.example/s", false));
		assertTrue(missing.getMessage().contains("auth"), missing.getMessage());
		assertTrue(missing.getMessage().contains("customer.id"), missing.getMessage());
		assertTrue(missing.getMessage().contains("line"), missing.getMessage());
	}

	@Test
	void anRpcOperationIsWrappedInAnElementNamedAfterIt() throws Exception {
		final Document written = reread(SoapEnvelopeWriter.write(SoapVersion.SOAP_12,
				operation("orders.wsdl", "OrdersBinding", "CountOrders"),
				JSON.readTree("{\"from\":\"2026-01-01\",\"status\":\"SHIPPED\"}"), "http://h.example/s", true));
		assertEquals(SoapXml.SOAP_12_ENVELOPE, written.getDocumentElement().getNamespaceURI());
		final Element count = only(written, "urn:example:orders:rpc", "CountOrders");
		assertEquals(List.of("from", "status"),
				SoapXml.children(count).stream().map(Element::getLocalName).toList());
		assertNull(SoapXml.children(count).get(0).getNamespaceURI());
		// WS-Addressing: the action falls back to the SOAP action
		assertEquals("urn:CountOrders", only(written, SoapEnvelopeWriter.WSA, "Action").getTextContent());
		assertEquals("http://h.example/s", only(written, SoapEnvelopeWriter.WSA, "To").getTextContent());
		assertTrue(only(written, SoapEnvelopeWriter.WSA, "MessageID").getTextContent().startsWith("urn:uuid:"));
	}

	@Test
	void theUsernameTokenCarriesTheDigestOfThePassword() throws Exception {
		final SoapEnvelopeWriter.Envelope envelope = SoapEnvelopeWriter.write(SoapVersion.SOAP_11,
				operation("calculator.wsdl", "CalculatorSoap", "Add"), JSON.readTree("{\"intA\":1,\"intB\":2}"),
				"http://h.example/s", false);
		SoapWsSecurity.secure(envelope,
				new SoapWsSecurity.Settings(300, "ada", "s3cret", SoapPasswordType.DIGEST, null, null, null));
		final Document written = reread(envelope);
		final Element password = only(written, SoapWsSecurity.WSSE, "Password");
		assertEquals(SoapWsSecurity.PASSWORD_DIGEST, password.getAttribute("Type"));
		final byte[] nonce = Base64.getDecoder().decode(only(written, SoapWsSecurity.WSSE, "Nonce").getTextContent());
		final Element token = only(written, SoapWsSecurity.WSSE, "UsernameToken");
		final String created = SoapXml.child(token, SoapWsSecurity.WSU, "Created").getTextContent();
		assertEquals(SoapWsSecurity.digest(nonce, created, "s3cret"), password.getTextContent());
		assertFalse(new String(SoapXml.write(written), StandardCharsets.UTF_8).contains("s3cret"));
		assertEquals("ada", only(written, SoapWsSecurity.WSSE, "Username").getTextContent());
		assertNotNull(only(written, SoapWsSecurity.WSU, "Timestamp"));
		assertEquals("1", only(written, SoapWsSecurity.WSSE, "Security")
				.getAttributeNS(SoapXml.SOAP_11_ENVELOPE, "mustUnderstand"));
	}

	@Test
	void theSignatureIsValidForTheCertificateWithEitherReference() throws Exception {
		for (SoapKeyReference reference : SoapKeyReference.values()) {
			final TestCertificates.Made made = TestCertificates.rsa("signer");
			final SoapCredentials.Credential signer = SoapCredentials.read(TestCertificates.pem(made));
			final SoapEnvelopeWriter.Envelope envelope = SoapEnvelopeWriter.write(SoapVersion.SOAP_12,
					operation("calculator.wsdl", "CalculatorSoap12", "Add"), JSON.readTree("{\"intA\":1,\"intB\":2}"),
					"https://h.example/s", true);
			SoapWsSecurity.secure(envelope, new SoapWsSecurity.Settings(300, "ada", "pw", SoapPasswordType.TEXT, signer,
					SoapSignatureAlgorithm.RSA_SHA256, reference));
			final Document written = reread(envelope);
			// the body, the timestamp, the token and the four WS-Addressing headers are signed
			assertEquals(7, written.getElementsByTagNameNS(XMLSignature.XMLNS, "Reference").getLength());
			assertEquals(reference == SoapKeyReference.BINARY_SECURITY_TOKEN ? 1 : 0,
					written.getElementsByTagNameNS(SoapWsSecurity.WSSE, "BinarySecurityToken").getLength());
			assertTrue(valid(written, made), reference.name());
			// a change of the body after the signature is seen
			only(written, "http://tempuri.org/", "intA").setTextContent("100");
			assertFalse(valid(written, made), reference.name());
		}
	}

	@Test
	void anEcKeySignsWithEcdsa() throws Exception {
		final TestCertificates.Made made = TestCertificates.ec("ec-signer");
		final SoapCredentials.Credential signer = SoapCredentials.read(TestCertificates.pkcs12(made, "pw"));
		final SoapEnvelopeWriter.Envelope envelope = SoapEnvelopeWriter.write(SoapVersion.SOAP_11,
				operation("calculator.wsdl", "CalculatorSoap", "Add"), JSON.readTree("{\"intA\":1,\"intB\":2}"),
				"https://h.example/s", false);
		assertThrows(IllegalStateException.class, () -> SoapWsSecurity.secure(envelope, new SoapWsSecurity.Settings(
				300, null, null, null, signer, SoapSignatureAlgorithm.RSA_SHA256, null)));
		final SoapEnvelopeWriter.Envelope again = SoapEnvelopeWriter.write(SoapVersion.SOAP_11,
				operation("calculator.wsdl", "CalculatorSoap", "Add"), JSON.readTree("{\"intA\":1,\"intB\":2}"),
				"https://h.example/s", false);
		SoapWsSecurity.secure(again, new SoapWsSecurity.Settings(300, null, null, null, signer, null, null));
		assertTrue(valid(reread(again), made));
	}

	@Test
	void aCertificateWithTheKeyOfAnotherIsRefused() throws Exception {
		final TestCertificates.Made one = TestCertificates.rsa("one");
		final TestCertificates.Made other = TestCertificates.rsa("other");
		final var content = TestCertificates.pem(one);
		content.setPrivateKey(TestCertificates.pem("PRIVATE KEY", other.keys().getPrivate().getEncoded()));
		final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
				() -> SoapCredentials.read(content));
		assertTrue(refused.getMessage().contains("not the one of the certificate"), refused.getMessage());
		final var wrongPassword = TestCertificates.pkcs12(one, "right");
		wrongPassword.setPassword("wrong");
		assertThrows(IllegalArgumentException.class, () -> SoapCredentials.read(wrongPassword));
	}

	/** Validates the signature as a service would: with the certificate it has. */
	private static boolean valid(Document written, TestCertificates.Made made) throws Exception {
		final Element signature = only(written, XMLSignature.XMLNS, "Signature");
		final DOMValidateContext context = new DOMValidateContext(made.certificate().getPublicKey(), signature);
		final NodeList all = written.getElementsByTagNameNS("*", "*");
		for (int i = 0; i < all.getLength(); i++) {
			final Element element = (Element) all.item(i);
			if (element.hasAttributeNS(SoapWsSecurity.WSU, "Id")) {
				context.setIdAttributeNS(element, SoapWsSecurity.WSU, "Id");
			}
		}
		return XMLSignatureFactory.getInstance("DOM").unmarshalXMLSignature(context).validate(context);
	}
}
