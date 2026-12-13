/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.model;


/** What a node of the XML of a message is. */
public enum SoapNodeKind {
	/** An element, with its children, its attributes or its text. */
	ELEMENT,
	/** An attribute of the element it is a child of. */
	ATTRIBUTE,
	/** The text of an element of simple content that also has attributes. */
	TEXT;
}
