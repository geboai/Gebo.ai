/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.model;


import java.util.List;

import lombok.Data;

/**
 * A node of the XML a message is written as, read from the schemas of the WSDL: an
 * element, an attribute, or the text of an element. A tool argument goes to each; the
 * XML is written in the order of the nodes, the one the schema wants.
 */
@Data
public class SoapNode {
	private SoapNodeKind kind = SoapNodeKind.ELEMENT;
	/** The local name in the XML. */
	private String name = null;
	/** The namespace in the XML; null: the name is not qualified. */
	private String namespace = null;
	/** The name of its argument: the name in the XML, unless another child of the same element has it. */
	private String argument = null;
	/**
	 * The built-in XML Schema type its text is of ({@code string}, {@code int},
	 * {@code dateTime}...); null for an element with children.
	 */
	private String type = null;
	/** How many times it is there at least: 0, it can be left out. */
	private int minOccurs = 1;
	/** How many times it can be there at most: -1, without a limit. */
	private int maxOccurs = 1;
	/** Whether it can be sent empty, marked as nil. */
	private Boolean nillable = null;
	/** The values it can take, when the schema lists them. */
	private List<String> enumeration = null;
	/** What the schema says of it. */
	private String description = null;
	/** Its attributes, its text and its child elements, in order. */
	private List<SoapNode> children = null;

	/** Whether it repeats: its argument is a list. */
	public boolean repeated() {
		return maxOccurs < 0 || maxOccurs > 1;
	}
}
