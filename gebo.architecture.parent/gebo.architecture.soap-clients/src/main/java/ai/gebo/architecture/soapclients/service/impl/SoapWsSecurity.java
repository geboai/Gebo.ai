/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import javax.xml.XMLConstants;
import javax.xml.crypto.dom.DOMStructure;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import ai.gebo.architecture.soapclients.model.SoapKeyReference;
import ai.gebo.architecture.soapclients.model.SoapPasswordType;
import ai.gebo.architecture.soapclients.model.SoapSignatureAlgorithm;
import ai.gebo.architecture.soapclients.model.SoapVersion;

/**
 * The WS-Security header of a message (OASIS Web Services Security 1.0 and 1.1): a
 * timestamp, a UsernameToken, and an X.509 signature of the body, of the timestamp,
 * of the UsernameToken and of the WS-Addressing headers, made with the XML signature
 * of the JDK (exclusive canonicalization).
 */
final class SoapWsSecurity {
	static final String WSSE = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd";
	static final String WSU = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd";
	private static final String TOKEN_PROFILE = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0";
	private static final String X509_PROFILE = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-x509-token-profile-1.0";
	private static final String MESSAGE_SECURITY = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-soap-message-security-1.0";
	static final String PASSWORD_TEXT = TOKEN_PROFILE + "#PasswordText";
	static final String PASSWORD_DIGEST = TOKEN_PROFILE + "#PasswordDigest";
	static final String X509_V3 = X509_PROFILE + "#X509v3";
	private static final String BASE64 = MESSAGE_SECURITY + "#Base64Binary";
	private static final SecureRandom RANDOM = new SecureRandom();

	/** What the header has: null for what it has not. */
	record Settings(Integer timestampTtlSeconds, String username, String password, SoapPasswordType passwordType,
			SoapCredentials.Credential signer, SoapSignatureAlgorithm algorithm, SoapKeyReference keyReference) {
	}

	private SoapWsSecurity() {
	}

	/** Puts the WS-Security header in an envelope, the signature last: nothing can change afterwards. */
	static void secure(SoapEnvelopeWriter.Envelope envelope, Settings settings) throws Exception {
		final Document document = envelope.document();
		Element header = envelope.header();
		if (header == null) {
			header = document.createElementNS(envelope.namespace(), "soap:Header");
			document.getDocumentElement().insertBefore(header, envelope.body());
		}
		// declared on the envelope: the body and the other headers signed have a wsu:Id, and
		// what is signed has to be written as it was canonicalized
		final Element root = document.getDocumentElement();
		root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:wsse", WSSE);
		root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:wsu", WSU);
		final Element security = document.createElementNS(WSSE, "wsse:Security");
		security.setAttributeNS(envelope.namespace(), "soap:mustUnderstand",
				envelope.version() == SoapVersion.SOAP_12 ? "true" : "1");
		header.insertBefore(security, header.getFirstChild());
		final List<Element> signed = new ArrayList<>();
		if (settings.timestampTtlSeconds() != null) {
			signed.add(timestamp(security, settings.timestampTtlSeconds()));
		}
		if (settings.username() != null) {
			signed.add(usernameToken(security, settings));
		}
		if (settings.signer() != null) {
			signed.add(0, identified(envelope.body(), "Body"));
			for (Element addressing : envelope.addressing()) {
				signed.add(identified(addressing, "WSA"));
			}
			sign(security, signed, settings);
		}
	}

	private static Element timestamp(Element security, int ttlSeconds) {
		final Document document = security.getOwnerDocument();
		final Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
		final Element timestamp = document.createElementNS(WSU, "wsu:Timestamp");
		final Element created = document.createElementNS(WSU, "wsu:Created");
		created.setTextContent(now.toString());
		final Element expires = document.createElementNS(WSU, "wsu:Expires");
		expires.setTextContent(now.plusSeconds(ttlSeconds).toString());
		timestamp.appendChild(created);
		timestamp.appendChild(expires);
		security.appendChild(timestamp);
		return identified(timestamp, "TS");
	}

	private static Element usernameToken(Element security, Settings settings) throws Exception {
		final Document document = security.getOwnerDocument();
		final Element token = document.createElementNS(WSSE, "wsse:UsernameToken");
		final Element username = document.createElementNS(WSSE, "wsse:Username");
		username.setTextContent(settings.username());
		token.appendChild(username);
		final byte[] nonce = new byte[16];
		RANDOM.nextBytes(nonce);
		final String created = Instant.now().truncatedTo(ChronoUnit.MILLIS).toString();
		final Element password = document.createElementNS(WSSE, "wsse:Password");
		final String secret = settings.password() != null ? settings.password() : "";
		if (settings.passwordType() == SoapPasswordType.DIGEST) {
			password.setAttribute("Type", PASSWORD_DIGEST);
			password.setTextContent(digest(nonce, created, secret));
		} else {
			password.setAttribute("Type", PASSWORD_TEXT);
			password.setTextContent(secret);
		}
		token.appendChild(password);
		final Element nonceElement = document.createElementNS(WSSE, "wsse:Nonce");
		nonceElement.setAttribute("EncodingType", BASE64);
		nonceElement.setTextContent(Base64.getEncoder().encodeToString(nonce));
		token.appendChild(nonceElement);
		final Element createdElement = document.createElementNS(WSU, "wsu:Created");
		createdElement.setTextContent(created);
		token.appendChild(createdElement);
		security.appendChild(token);
		return identified(token, "UsernameToken");
	}

	/** The digest of the password: Base64(SHA-1(nonce + created + password)). */
	static String digest(byte[] nonce, String created, String password) throws Exception {
		final MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
		sha1.update(nonce);
		sha1.update(created.getBytes(StandardCharsets.UTF_8));
		sha1.update(password.getBytes(StandardCharsets.UTF_8));
		return Base64.getEncoder().encodeToString(sha1.digest());
	}

	/** Gives an element a wsu:Id, the signature refers to it by. */
	private static Element identified(Element element, String kind) {
		if (!element.hasAttributeNS(WSU, "Id")) {
			element.setAttributeNS(WSU, "wsu:Id", kind + "-" + UUID.randomUUID());
		}
		element.setIdAttributeNS(WSU, "Id", true);
		return element;
	}

	private static void sign(Element security, List<Element> signed, Settings settings) throws Exception {
		final Document document = security.getOwnerDocument();
		final SoapCredentials.Credential signer = settings.signer();
		final SoapSignatureAlgorithm algorithm = settings.algorithm() != null ? settings.algorithm()
				: "EC".equals(signer.key().getAlgorithm()) ? SoapSignatureAlgorithm.ECDSA_SHA256
						: SoapSignatureAlgorithm.RSA_SHA256;
		final boolean ec = "EC".equals(signer.key().getAlgorithm());
		if (ec != (algorithm == SoapSignatureAlgorithm.ECDSA_SHA256)) {
			throw new IllegalStateException("the key of the certificate is an " + signer.key().getAlgorithm()
					+ " key: it cannot sign with " + algorithm);
		}
		// the token of the certificate, before the signature that refers to it
		Element token = null;
		if (settings.keyReference() != SoapKeyReference.ISSUER_SERIAL) {
			token = document.createElementNS(WSSE, "wsse:BinarySecurityToken");
			token.setAttribute("EncodingType", BASE64);
			token.setAttribute("ValueType", X509_V3);
			token.setTextContent(Base64.getEncoder().encodeToString(signer.certificate().getEncoded()));
			// after the timestamp, which comes first
			final Element first = SoapXml.children(security).stream().findFirst().orElse(null);
			security.insertBefore(token, first != null && "Timestamp".equals(first.getLocalName())
					? first.getNextSibling()
					: first);
			identified(token, "X509");
		}
		final XMLSignatureFactory factory = XMLSignatureFactory.getInstance("DOM");
		final List<Reference> references = new ArrayList<>();
		for (Element element : signed) {
			references.add(factory.newReference("#" + element.getAttributeNS(WSU, "Id"),
					factory.newDigestMethod(algorithm.digestUri(), null),
					List.of(factory.newTransform(CanonicalizationMethod.EXCLUSIVE, (TransformParameterSpec) null)),
					null, null));
		}
		final SignedInfo info = factory.newSignedInfo(
				factory.newCanonicalizationMethod(CanonicalizationMethod.EXCLUSIVE, (C14NMethodParameterSpec) null),
				factory.newSignatureMethod(algorithm.signatureUri(), null), references);
		final Element reference = document.createElementNS(WSSE, "wsse:SecurityTokenReference");
		if (token != null) {
			final Element direct = document.createElementNS(WSSE, "wsse:Reference");
			direct.setAttribute("URI", "#" + token.getAttributeNS(WSU, "Id"));
			direct.setAttribute("ValueType", X509_V3);
			reference.appendChild(direct);
		} else {
			final String ds = XMLSignature.XMLNS;
			final Element data = document.createElementNS(ds, "ds:X509Data");
			final Element issuerSerial = document.createElementNS(ds, "ds:X509IssuerSerial");
			final Element issuer = document.createElementNS(ds, "ds:X509IssuerName");
			issuer.setTextContent(signer.certificate().getIssuerX500Principal().getName());
			final Element serial = document.createElementNS(ds, "ds:X509SerialNumber");
			serial.setTextContent(signer.certificate().getSerialNumber().toString());
			issuerSerial.appendChild(issuer);
			issuerSerial.appendChild(serial);
			data.appendChild(issuerSerial);
			reference.appendChild(data);
		}
		final KeyInfoFactory keyInfos = factory.getKeyInfoFactory();
		final KeyInfo keyInfo = keyInfos.newKeyInfo(List.of(new DOMStructure(reference)));
		final DOMSignContext context = new DOMSignContext(signer.key(), security);
		context.setDefaultNamespacePrefix("ds");
		for (Element element : signed) {
			context.setIdAttributeNS(element, WSU, "Id");
		}
		final XMLSignature signature = factory.newXMLSignature(info, keyInfo);
		signature.sign(context);
	}
}
