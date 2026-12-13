/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service;

import java.util.List;

import javax.net.ssl.SSLException;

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
}
