/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.model;

import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import java.util.List;

import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.model.IGObjectWithSecurity;
import lombok.Data;

/**
 * An operation of a registered web service: a tool of the platform when the
 * administrator chose it. It is known by its method and its path; its name is given
 * at the first reading and stays, since the agents are given their tools by name.
 */
@Data
public class OpenApiOperation implements IAclInheritingResource, IGObjectWithSecurity {
	/** The name of the tool, without the prefix of the service. */
	private String name = null;
	private String method = null;
	/** The path in the service, its parameters between braces. */
	private String path = null;
	/** The group the service describes it in, to find it in a long list. */
	private String group = null;
	/** What it does, as the service describes it. */
	private String description = null;
	/** What it does in the words of the administrator; blank: the ones of the service. */
	private String ownDescription = null;
	/** Whether the administrator chose it: only then it is a tool. */
	private Boolean exported = null;
	/**
	 * What comes before each call: nothing, it is called directly; a person allows it
	 * while the agents wait - the user in the conversation, a human in the loop where
	 * nobody is in it; or it is an action request, decided and performed later while the
	 * agents go on. Null, as when it was just described: by what its method does (see
	 * {@link #confirmationOrProposed()}).
	 */
	private ToolCallConfirmation confirmation = null;
	private Boolean deprecated = null;
	/** Why it cannot be a tool, when it cannot. */
	private String notUsableWhy = null;

	/** It was not in the description at the reading before the last. */
	private Boolean added = null;
	/** It is not in the description any more: it is not a tool until it comes back. */
	private Boolean removed = null;

	/**
	 * The arguments as JSON Schema. It is kept, with {@link #arguments}, for the
	 * exported operations only: the description is read again for the others when
	 * they are chosen.
	 */
	private String inputSchema = null;
	private List<OpenApiArgument> arguments = null;
	/** The media type the body is sent as, null when there is no body. */
	private String bodyContentType = null;
	/** Whether the body is always sent, also when none of its properties is given. */
	private Boolean bodyRequired = null;
	/** The media types the service describes for what it answers. */
	private List<String> answerContentTypes = null;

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

	/** What tells an operation apart in a service. */
	public String key() {
		return method + " " + path;
	}

	/**
	 * What comes before its calls: what the administrator set, else a person allows
	 * every method but the ones that only read, the agents waiting.
	 */
	public ToolCallConfirmation confirmationOrProposed() {
		if (confirmation != null) {
			return confirmation;
		}
		return "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)
				? ToolCallConfirmation.NOT_NEEDED
				: ToolCallConfirmation.AGENTS_WAIT;
	}

	/** Whether the operation is a tool now. */
	public boolean offered() {
		return Boolean.TRUE.equals(exported) && !Boolean.TRUE.equals(removed) && notUsableWhy == null && name != null;
	}
}
