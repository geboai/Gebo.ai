/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.security.GeneralSecurityException;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedKeyManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * What the address of a description (an OpenAPI document, a WSDL) asked for when it
 * refused to give it. The message that says so carries {@link #messageKey()}, and the
 * editors of the web services highlight the fields to fill by it.
 */
public enum WebServiceDescriptionAsks {
	/** HTTP credentials (it answered 401 or 403): the way to authenticate and its secret. */
	CREDENTIALS,
	/** A client certificate: it refused the TLS handshake without one, or the one given. */
	CLIENT_CERTIFICATE;

	private static final Logger LOGGER = LoggerFactory.getLogger(WebServiceDescriptionAsks.class);

	/** The alerts a server sends when it wants a client certificate, or refuses the one it was given. */
	private static final List<String> CERTIFICATE_ALERTS = List.of("certificate_required", "bad_certificate",
			"certificate_unknown", "unsupported_certificate", "certificate_revoked", "certificate_expired",
			"access_denied");

	/** The key of the message that says what was asked for. */
	public String messageKey() {
		return "WEB_SERVICE_DESCRIPTION_ASKS_" + name();
	}

	/** Whether an HTTP status is a refusal for lack of (or for wrong) credentials. */
	public static boolean refusesCredentials(int status) {
		return status == 401 || status == 403;
	}

	/**
	 * Whether a failure is the TLS handshake refused by the server for its client
	 * certificate: an alert it sent, not one this installation raised on the certificate
	 * of the server (which is a matter of trust, not of credentials).
	 */
	public static boolean refusesTheCertificate(Throwable failure) {
		for (Throwable why = failure; why != null; why = why.getCause() != why ? why.getCause() : null) {
			if (why instanceof SSLException && why.getMessage() != null
					&& why.getMessage().contains("Received fatal alert")
					&& CERTIFICATE_ALERTS.stream().anyMatch(why.getMessage()::contains)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether the server of an https address asks for a client certificate: one TLS
	 * handshake, without a certificate and sending nothing else, with a key manager
	 * that only records whether the server sent a certificate request. Unlike the
	 * alert of a refused handshake, which under TLS 1.3 races the first request (the
	 * client may only see the connection closed), the request is seen in every TLS
	 * version. Servers are trusted as for every other call: a server this installation
	 * does not trust fails before, and is not reported as asking for a certificate.
	 */
	public static boolean asksForACertificate(URI location, int timeoutMillis) {
		return asksForACertificate(location, timeoutMillis, null);
	}

	/** As {@link #asksForACertificate(URI, int)}, trusting the servers the trust managers trust. */
	public static boolean asksForACertificate(URI location, int timeoutMillis, TrustManager[] trust) {
		if (location == null || !"https".equalsIgnoreCase(location.getScheme()) || location.getHost() == null) {
			return false;
		}
		final AtomicBoolean asked = new AtomicBoolean();
		final int port = location.getPort() > 0 ? location.getPort() : 443;
		try {
			final SSLContext probe = SSLContext.getInstance("TLS");
			probe.init(new KeyManager[] { new CertificateRequestRecorder(asked) }, trust, null);
			try (Socket plain = new Socket()) {
				plain.connect(new InetSocketAddress(location.getHost(), port), timeoutMillis);
				plain.setSoTimeout(timeoutMillis);
				try (SSLSocket tls = (SSLSocket) probe.getSocketFactory().createSocket(plain, location.getHost(), port,
						false)) {
					tls.startHandshake();
				}
			}
		} catch (IOException | GeneralSecurityException | RuntimeException e) {
			LOGGER.debug("The probe handshake with {} ended with {}", location, e.toString());
		}
		LOGGER.debug("The server of {} {} a client certificate", location, asked.get() ? "asks for" : "does not ask for");
		return asked.get();
	}

	/** A key manager without keys that records whether the server asked for a client certificate. */
	private static final class CertificateRequestRecorder extends X509ExtendedKeyManager {
		private final AtomicBoolean asked;

		CertificateRequestRecorder(AtomicBoolean asked) {
			this.asked = asked;
		}

		@Override
		public String chooseClientAlias(String[] keyType, Principal[] issuers, Socket socket) {
			asked.set(true);
			return null;
		}

		@Override
		public String chooseEngineClientAlias(String[] keyType, Principal[] issuers, SSLEngine engine) {
			asked.set(true);
			return null;
		}

		@Override
		public String[] getClientAliases(String keyType, Principal[] issuers) {
			return null;
		}

		@Override
		public String[] getServerAliases(String keyType, Principal[] issuers) {
			return null;
		}

		@Override
		public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
			return null;
		}

		@Override
		public X509Certificate[] getCertificateChain(String alias) {
			return null;
		}

		@Override
		public PrivateKey getPrivateKey(String alias) {
			return null;
		}
	}
}
