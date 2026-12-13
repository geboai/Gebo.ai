/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service;

import ai.gebo.architecture.openapiclients.service.WebServiceDescriptionAsks;

/** Why a WSDL cannot be read, in words for the administrator. */
public class SoapDescriptionException extends Exception {
	private static final long serialVersionUID = 1L;
	/** What the address of the WSDL asked for when it refused it, null when it is not that. */
	private final WebServiceDescriptionAsks asks;

	public SoapDescriptionException(String message) {
		this(message, (WebServiceDescriptionAsks) null);
	}

	public SoapDescriptionException(String message, Throwable cause) {
		super(message, cause);
		this.asks = null;
	}

	public SoapDescriptionException(String message, WebServiceDescriptionAsks asks) {
		super(message);
		this.asks = asks;
	}

	public WebServiceDescriptionAsks getAsks() {
		return asks;
	}
}
