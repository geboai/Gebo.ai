/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * Settings of the registered web services, bound from {@code application.yml}
 * under {@code ai.gebo.openapi.clients}.
 */
@Configuration
@ConfigurationProperties(value = "ai.gebo.openapi.clients")
@Data
public class OpenApiClientsConfig {

	/**
	 * How long, in seconds, a call to a web service waits for its answer, for the
	 * services that set no time of their own. Defaults to one minute.
	 */
	private int requestTimeoutSeconds = 60;

	/** The largest OpenAPI description read, in bytes. Defaults to 20 MB. */
	private int maxDescriptionBytes = 20 * 1024 * 1024;

	/** The largest answer of a web service read, in bytes. Defaults to 20 MB. */
	private int maxAnswerBytes = 20 * 1024 * 1024;

	/**
	 * How many characters of a text answer the tool gives. What is longer is cut,
	 * and kept whole as a file of the conversation the tool is called for, when
	 * there is one. Defaults to 100,000.
	 */
	private int maxAnswerCharacters = 100_000;

	/**
	 * How long, in seconds, an OAuth2 access token is used again before another is
	 * asked for. A token refused by the service before that is asked for again at
	 * once. Defaults to 5 minutes.
	 */
	private long accessTokenTtlSeconds = 300;
}
