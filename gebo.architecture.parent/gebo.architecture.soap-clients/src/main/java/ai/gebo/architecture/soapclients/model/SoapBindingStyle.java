/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.model;


/** How the body of the messages of an operation is written (the style of its WSDL binding). */
public enum SoapBindingStyle {
	/** The body holds the elements of the parts, as their schema declares them. */
	DOCUMENT,
	/** The body holds an element named after the operation, a child for each part. */
	RPC;
}
