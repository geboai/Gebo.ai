/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * Settings of the registered SOAP web services, bound from {@code application.yml}
 * under {@code ai.gebo.soap.clients}. The time a call waits for its answer, for the
 * services that set none, is the one of the web services registered from their
 * OpenAPI description ({@code ai.gebo.openapi.clients.request-timeout-seconds}): both
 * use the same HTTP client.
 */
@Configuration
@ConfigurationProperties(value = "ai.gebo.soap.clients")
@Data
public class SoapClientsConfig {
	/** The largest WSDL, or document it imports, read, in bytes. Defaults to 20 MB. */
	private int maxDescriptionBytes = 20 * 1024 * 1024;
	/** How many documents a WSDL can import, schemas included. Defaults to 100. */
	private int maxImportedDocuments = 100;
	/** The largest answer of a web service read, in bytes. Defaults to 20 MB. */
	private int maxAnswerBytes = 20 * 1024 * 1024;
	/**
	 * How many characters of an answer the tool gives. What is longer is cut, and
	 * kept whole as a file of the conversation the tool is called for, when there is
	 * one. Defaults to 100,000.
	 */
	private int maxAnswerCharacters = 100_000;
	/**
	 * How deep the XML of the arguments of a tool is read from the schemas: what is
	 * deeper is left out of the arguments. Defaults to 12.
	 */
	private int maxArgumentsDepth = 12;
}
