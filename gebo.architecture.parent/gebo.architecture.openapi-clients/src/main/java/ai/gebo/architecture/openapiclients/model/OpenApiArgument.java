/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.model;

import lombok.Data;

/**
 * An argument of the tool an operation is exported as, and where its value goes in
 * the request. The tool has one flat list of arguments: the parameters of the
 * operation and, when its body is an object, the properties of the body.
 */
@Data
public class OpenApiArgument {
	/** The name in the tool: letters, digits, {@code _ . -} only. */
	private String name = null;
	/** The name in the request, as the service describes it. */
	private String wireName = null;
	private OpenApiArgumentPlace place = null;
	private Boolean required = null;
	/** How a list or an object is written (the OpenAPI {@code style}). */
	private String style = null;
	private Boolean explode = null;
	private Boolean allowReserved = null;
	/** The media type of the value, when the service describes one: a parameter or a part written as JSON. */
	private String contentType = null;
	/** Whether the value names a file of the conversation, whose content is sent. */
	private Boolean file = null;
}
