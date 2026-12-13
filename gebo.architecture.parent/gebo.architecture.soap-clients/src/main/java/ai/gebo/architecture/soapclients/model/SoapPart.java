/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.model;


import lombok.Data;

/** A part of the input message of an operation, and the XML it is written as. */
@Data
public class SoapPart {
	/** Its name in the WSDL message. */
	private String name = null;
	/** Whether it goes in the header of the envelope, not in its body. */
	private Boolean header = null;
	/** The element it is written as. */
	private SoapNode node = null;
	/**
	 * The argument that holds its content; null when the operation has no other part
	 * in its body: the arguments of the tool are then the children of its element.
	 */
	private String argument = null;
}
