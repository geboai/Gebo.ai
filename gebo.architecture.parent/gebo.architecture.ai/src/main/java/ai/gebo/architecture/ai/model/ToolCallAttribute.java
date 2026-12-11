/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A row of what a person reads of a call to a tool before allowing it, an attribute
 * and its value: first what is called, then each argument the model gave.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ToolCallAttribute {
	/** What a row is about; a client names the known ones in the language of who reads. */
	public enum Kind {
		/** The tool, for one that says nothing more of what it calls. */
		TOOL,
		/** The remote service that is called. */
		SERVICE,
		/** Where the service is. */
		ENDPOINT,
		/** The operation of the service. */
		OPERATION,
		/** What the call does, in words. */
		DESCRIPTION,
		/** An argument of the call. */
		PARAMETER
	}

	private Kind kind = null;
	/** The name of the attribute: the one of the argument, for a parameter. */
	private String attribute = null;
	/** What the attribute is, when that is described. */
	private String description = null;
	private String value = null;

	public static ToolCallAttribute of(Kind kind, String attribute, String value) {
		return new ToolCallAttribute(kind, attribute, null, value);
	}
}
