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

import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.model.IGObjectWithSecurity;
import lombok.Data;

/** An operation of the port of a SOAP web service: a tool, when the administrator chooses it. */
@Data
public class SoapOperation implements IAclInheritingResource, IGObjectWithSecurity {
	/** The name of the tool, without the prefix of the service. */
	private String name = null;
	/** Its name in the WSDL: it tells it apart in the port. */
	private String operationName = null;
	/** The SOAP action of its binding, sent with each call; blank when there is none. */
	private String soapAction = null;
	/** The WS-Addressing action of its input, when the WSDL declares one. */
	private String addressingAction = null;
	private SoapBindingStyle style = null;
	/** RPC only: the namespace of the element named after the operation. */
	private String rpcNamespace = null;
	/** What it does, as the WSDL describes it. */
	private String description = null;
	/** What it does in the words of the administrator; blank: the ones of the WSDL. */
	private String ownDescription = null;
	/** Whether the administrator chose it: only then it is a tool. */
	private Boolean exported = null;
	/**
	 * What comes before each call: nothing, it is called directly; a person allows it
	 * while the agents wait; or it is an action request, decided later. Null, as when
	 * it was just described: by what its name says it does (see
	 * {@link #confirmationOrProposed()}).
	 */
	private ToolCallConfirmation confirmation = null;
	/** Why it cannot be a tool, when it cannot. */
	private String notUsableWhy = null;
	/** It was not in the WSDL at the reading before the last. */
	private Boolean added = null;
	/** It is not in the WSDL any more: it is not a tool until it comes back. */
	private Boolean removed = null;

	/**
	 * The arguments as JSON Schema. It is kept, with {@link #inputParts}, for the
	 * exported operations only: the WSDL is read again for the others when they are
	 * chosen.
	 */
	private String inputSchema = null;
	/** The parts of its input message, with the XML each is written as. */
	private List<SoapPart> inputParts = null;

	private List<String> accessibleGroups = null;
	private List<String> accessibleUsers = null;
	private Boolean accessibleToAll = null;
	private List<Integer> aclAliases = null;
	/** False: the operation has a list of its own. Null or true: who may use the service may call it. */
	private Boolean aclInherited = null;

	@Override
	public String owner() {
		return "system";
	}

	/** What tells an operation apart in a port. */
	public String key() {
		return operationName;
	}

	/**
	 * What comes before its calls: what the administrator set, else nothing for an
	 * operation whose name says it only reads ({@code getX}, {@code findX},
	 * {@code ListX}...), a person allowing all the others while the agents wait.
	 */
	public ToolCallConfirmation confirmationOrProposed() {
		if (confirmation != null) {
			return confirmation;
		}
		return readsOnly(operationName) ? ToolCallConfirmation.NOT_NEEDED : ToolCallConfirmation.AGENTS_WAIT;
	}

	private static final List<String> READING = List.of("get", "find", "list", "search", "query", "read", "lookup",
			"fetch", "retrieve", "check", "count", "describe", "is", "has", "validate", "verify", "convert",
			"calculate", "compute");

	/** Whether the name begins with a verb that only reads, as a word of its own. */
	static boolean readsOnly(String operationName) {
		if (operationName == null) {
			return false;
		}
		final String lower = operationName.toLowerCase(java.util.Locale.ROOT);
		for (String verb : READING) {
			if (lower.startsWith(verb) && (lower.length() == verb.length()
					|| !Character.isLowerCase(operationName.charAt(verb.length()))
					|| operationName.charAt(verb.length()) == '_')) {
				return true;
			}
		}
		return false;
	}

	/** Whether the operation is a tool now. */
	public boolean offered() {
		return Boolean.TRUE.equals(exported) && !Boolean.TRUE.equals(removed) && notUsableWhy == null && name != null;
	}
}
