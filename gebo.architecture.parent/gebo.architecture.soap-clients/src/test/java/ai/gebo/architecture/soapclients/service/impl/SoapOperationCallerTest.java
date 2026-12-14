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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsParameters;
import com.sun.net.httpserver.HttpsServer;

import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.service.WebServiceDescriptionAsks;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiAuthenticator;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiHttpClient;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiRequest;
import ai.gebo.architecture.openapiclients.service.impl.WebServiceToolCallAudit;
import ai.gebo.architecture.soapclients.config.SoapClientsConfig;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapPasswordType;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;

/** The calls to a SOAP web service, over HTTP and over mutual TLS. */
class SoapOperationCallerTest {
	private static final String ANSWER = """
			<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
			  <soap:Body><AddResponse xmlns="http://tempuri.org/"><AddResult>5</AddResult></AddResponse></soap:Body>
			</soap:Envelope>""";
	private static final String FAULT = """
			<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
			  <soap:Body><soap:Fault><faultcode>soap:Client</faultcode>
			    <faultstring>Server was unable to read request.</faultstring>
			    <detail><Problem xmlns="urn:x">intA is missing</Problem></detail></soap:Fault></soap:Body>
			</soap:Envelope>""";

	private final IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
	private final Map<String, String> received = new ConcurrentHashMap<>();
	private final List<SecurityEvent> events = new CopyOnWriteArrayList<>();
	private HttpServer server;
	private SoapOperationCaller caller;
	private OpenApiHttpClient http;

	@BeforeEach
	void start() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/calc", exchange -> {
			final String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			received.put("body", body);
			received.put("contentType", String.valueOf(exchange.getRequestHeaders().getFirst("Content-Type")));
			received.put("soapAction", String.valueOf(exchange.getRequestHeaders().getFirst("SOAPAction")));
			received.put("authorization", String.valueOf(exchange.getRequestHeaders().getFirst("Authorization")));
			final boolean fault = body.contains("<ns1:intA>13</ns1:intA>");
			final byte[] answer = (fault ? FAULT : ANSWER).getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "text/xml; charset=utf-8");
			exchange.sendResponseHeaders(fault ? 500 : 200, answer.length);
			exchange.getResponseBody().write(answer);
			exchange.close();
		});
		server.start();
		final OpenApiClientsConfig httpSettings = new OpenApiClientsConfig();
		http = new OpenApiHttpClient(httpSettings, TestCertificates.provider(null));
		caller = new SoapOperationCaller(new SoapClientsConfig(), http,
				new OpenApiAuthenticator(secrets, null, httpSettings), new SoapCredentials(secrets), secrets,
				TestCertificates.provider(null), new WebServiceToolCallAudit(new IGSecurityAuditLoggerService() {
					@Override
					public void log(SecurityEvent event) {
						events.add(event);
					}

					@Override
					public SecurityEvent newSecurityEvent() {
						return new SecurityEvent(null, "someone", null, "test", null, null, null, null, null);
					}
				}));
		final GeboUsernamePasswordContent user = new GeboUsernamePasswordContent();
		user.setUsername("ada");
		user.setPassword("s3cret");
		when(secrets.getSecretContentById("user")).thenReturn(user);
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private SoapServiceConfig service(SoapVersion version) {
		final SoapServiceConfig service = new SoapServiceConfig();
		service.setCode("calc");
		service.setDescription("Calculator");
		service.setEndpointUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/calc");
		service.setSoapVersion(version);
		service.setAuthenticationType(OpenApiAuthenticationType.BASIC);
		service.setSecretCode("user");
		service.setWssUsernameToken(Boolean.TRUE);
		service.setWssUsernameSecretCode("user");
		service.setWssPasswordType(SoapPasswordType.DIGEST);
		return service;
	}

	private static SoapOperation add(String binding) throws Exception {
		return WsdlReaderTest.read("calculator.wsdl", URI.create("http://h.example/s?wsdl")).operationsByBinding()
				.get(binding).stream().filter(x -> x.getOperationName().equals("Add")).findFirst().orElseThrow();
	}

	@Test
	void aCallIsAuthenticatedSecuredAndItsAnswerIsRead() throws Exception {
		final String result = caller.call(service(SoapVersion.SOAP_11), add("CalculatorSoap"), "calc_Add",
				"{\"intA\":2,\"intB\":3}", null);
		assertEquals("<AddResponse>\n  <AddResult>5</AddResult>\n</AddResponse>", result);
		assertEquals("\"http://tempuri.org/Add\"", received.get("soapAction"));
		assertEquals("text/xml; charset=utf-8", received.get("contentType"));
		assertEquals("Basic " + Base64.getEncoder().encodeToString("ada:s3cret".getBytes(StandardCharsets.UTF_8)),
				received.get("authorization"));
		assertTrue(received.get("body").contains("wsse:UsernameToken"), received.get("body"));
		assertTrue(received.get("body").contains("#PasswordDigest"), received.get("body"));
		assertTrue(!received.get("body").contains("s3cret"), received.get("body"));
	}

	@Test
	void aSoap12CallSaysItsActionInTheMediaType() throws Exception {
		caller.call(service(SoapVersion.SOAP_12), add("CalculatorSoap12"), "calc_Add", "{\"intA\":2,\"intB\":3}",
				null);
		assertEquals("application/soap+xml; charset=utf-8; action=\"http://tempuri.org/Add\"",
				received.get("contentType"));
		assertTrue(received.get("body").contains("http://www.w3.org/2003/05/soap-envelope"));
	}

	@Test
	void aFaultAndWrongArgumentsAreErrors() throws Exception {
		final String fault = caller.call(service(SoapVersion.SOAP_11), add("CalculatorSoap"), "calc_Add",
				"{\"intA\":13,\"intB\":3}", null);
		assertTrue(fault.startsWith(SoapOperationCaller.ERROR + "the web service answered with a SOAP fault (HTTP 500"),
				fault);
		assertTrue(fault.contains("code soap:Client; Server was unable to read request.; detail:"), fault);
		assertTrue(fault.contains("<Problem>intA is missing</Problem>"), fault);
		final String wrong = caller.call(service(SoapVersion.SOAP_11), add("CalculatorSoap"), "calc_Add",
				"{\"intA\":2}", null);
		assertEquals(SoapOperationCaller.ERROR + "these arguments are required and were not given: intB", wrong);
	}

	@Test
	void eachCallIsInTheSecurityLogWithoutCredentialsArgumentsNorAnswer() throws Exception {
		final SoapServiceConfig service = service(SoapVersion.SOAP_11);
		caller.call(service, add("CalculatorSoap"), "calc_Add", "{\"intA\":2,\"intB\":3}", null);
		caller.call(service, add("CalculatorSoap"), "calc_Add", "{\"intA\":13,\"intB\":3}", null);
		caller.refused(service, add("CalculatorSoap"), "calc_Add", null);
		assertEquals(3, events.size());
		final SecurityEvent done = events.get(0);
		assertEquals("toolInvocation", done.getEventType());
		assertEquals("soapToolCall", done.getAction());
		assertEquals("soapService", done.getResourceType());
		assertEquals("calc", done.getResourceId());
		assertEquals("success", done.getOutcome());
		assertEquals("Add", done.getDetails().get("operation"));
		assertEquals("calc_Add", done.getDetails().get("tool"));
		assertEquals(service.getEndpointUrl(), done.getDetails().get("address"));
		assertEquals(200, done.getDetails().get("httpStatus"));
		final SecurityEvent fault = events.get(1);
		assertEquals("failure", fault.getOutcome());
		assertEquals(500, fault.getDetails().get("httpStatus"));
		assertEquals("denied", events.get(2).getOutcome());
		for (SecurityEvent event : events) {
			assertFalse(event.toString().contains("s3cret"), "no credential in the security log");
			assertFalse(event.toString().contains("intA"), "no argument in the security log");
			assertFalse(event.toString().contains("AddResult"), "no answer in the security log");
		}
	}

	@Test
	void theRootPartOfAnMtomAnswerIsRead() {
		final String multipart = "--uuid:1\r\nContent-Type: application/xop+xml\r\n\r\n" + ANSWER
				+ "\r\n--uuid:1\r\nContent-Type: image/png\r\n\r\nPNG\r\n--uuid:1--\r\n";
		final HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Type", "multipart/related; type=\"application/xop+xml\"; boundary=\"uuid:1\"");
		final String result = caller.render(
				new OpenApiHttpClient.Answer(200, headers, multipart.getBytes(StandardCharsets.UTF_8), false), "t",
				null);
		assertEquals("<AddResponse>\n  <AddResult>5</AddResult>\n</AddResponse>", result);
	}

	@Test
	void theClientCertificateIsPresentedToAServerThatAsksForIt() throws Exception {
		final TestCertificates.Made serverIdentity = TestCertificates.rsa("server");
		final TestCertificates.Made clientIdentity = TestCertificates.rsa("client");
		final HttpsServer secured = HttpsServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		final SSLContext serverTls = context(serverIdentity, clientIdentity.certificate());
		secured.setHttpsConfigurator(new HttpsConfigurator(serverTls) {
			@Override
			public void configure(HttpsParameters parameters) {
				final var ssl = serverTls.getDefaultSSLParameters();
				ssl.setNeedClientAuth(true);
				parameters.setSSLParameters(ssl);
			}
		});
		secured.createContext("/", exchange -> {
			final byte[] answer = "who are you".getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(200, answer.length);
			exchange.getResponseBody().write(answer);
			exchange.close();
		});
		secured.start();
		try {
			final String address = "https://127.0.0.1:" + secured.getAddress().getPort() + "/";
			final SoapCredentials.Credential client = SoapCredentials.read(TestCertificates.pem(clientIdentity));
			final SSLContext withCertificate = context(
					new TestCertificates.Made(
							new java.security.KeyPair(clientIdentity.certificate().getPublicKey(), client.key()),
							client.certificate()),
					serverIdentity.certificate());
			final OpenApiHttpClient.Answer answer = http.send(OpenApiRequest.get(address), 5, 1000, withCertificate);
			assertEquals(200, answer.status());
			// without the certificate, the server refuses the handshake; the alert may race the
			// request (TLS 1.3), the probe sees the server ask for a certificate in any case
			final SSLContext withoutCertificate = context(null, serverIdentity.certificate());
			assertThrows(org.springframework.web.client.ResourceAccessException.class,
					() -> http.send(OpenApiRequest.get(address), 5, 1000, withoutCertificate));
			final TrustManager[] trustingTheServer = trusting(serverIdentity.certificate());
			assertTrue(WebServiceDescriptionAsks.asksForACertificate(java.net.URI.create(address), 5000,
					trustingTheServer));
			// nor does an untrusted server count as asking: it fails before
			assertFalse(WebServiceDescriptionAsks.asksForACertificate(java.net.URI.create(address), 5000,
					trusting(clientIdentity.certificate())));
			// a server this installation does not trust is not a matter of credentials
			final SSLContext notTrusting = context(clientIdentity, clientIdentity.certificate());
			final Exception untrusted = assertThrows(org.springframework.web.client.ResourceAccessException.class,
					() -> http.send(OpenApiRequest.get(address), 5, 1000, notTrusting));
			assertFalse(WebServiceDescriptionAsks.refusesTheCertificate(untrusted), untrusted::toString);
		} finally {
			secured.stop(0);
		}
	}

	/** A TLS context with an identity, trusting one certificate. */
	private static SSLContext context(TestCertificates.Made identity, X509Certificate trusted) throws Exception {
		final char[] none = new char[0];
		KeyManagerFactory keys = null;
		if (identity != null) {
			final KeyStore keystore = KeyStore.getInstance("PKCS12");
			keystore.load(null, none);
			keystore.setKeyEntry("me", identity.keys().getPrivate(), none,
					new X509Certificate[] { identity.certificate() });
			keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
			keys.init(keystore, none);
		}
		final SSLContext context = SSLContext.getInstance("TLS");
		context.init(keys != null ? keys.getKeyManagers() : null, trusting(trusted), null);
		return context;
	}

	/** Trust managers trusting one certificate. */
	private static TrustManager[] trusting(X509Certificate trusted) throws Exception {
		final char[] none = new char[0];
		final KeyStore trust = KeyStore.getInstance("PKCS12");
		trust.load(null, none);
		trust.setCertificateEntry("trusted", trusted);
		final TrustManagerFactory trusting = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
		trusting.init(trust);
		return trusting.getTrustManagers();
	}
}
