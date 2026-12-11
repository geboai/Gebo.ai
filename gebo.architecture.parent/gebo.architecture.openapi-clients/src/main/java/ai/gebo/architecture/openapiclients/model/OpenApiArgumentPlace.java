/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.model;

/** Where an argument of an operation goes in its request. */
public enum OpenApiArgumentPlace {
	/** In the path, in the place of its name between braces. */
	PATH,
	/** In the query. */
	QUERY,
	/** In a header. */
	HEADER,
	/** In a cookie. */
	COOKIE,
	/** A property of the body. */
	BODY_PROPERTY,
	/** The body itself. */
	BODY
}
