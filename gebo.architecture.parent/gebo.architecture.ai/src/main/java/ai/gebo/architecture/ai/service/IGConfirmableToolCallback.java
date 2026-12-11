/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.service;

import java.util.List;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;

/**
 * A tool that knows by itself whether a person must allow each of its calls, because
 * who registered it said so, whoever makes the call.
 * <p>
 * A tool that needs it refuses the plain {@link #call(String)} and
 * {@link #call(String, ToolContext)}: what runs it without asking anybody gets a
 * refusal, not the effect. The software that did ask, and was answered yes, calls
 * {@link #callConfirmed(String, ToolContext)}.
 */
public interface IGConfirmableToolCallback extends ToolCallback {
	/** What a call gets where nobody was asked to allow it. */
	String NOT_CONFIRMED = "This tool runs only once a person allows the call, and nobody can be asked"
			+ " here: it was not run. Go on without it, or say what you would have run.";

	/** Whether a person must allow each call, and what the agents do meanwhile; never null. */
	ToolCallConfirmation getConfirmation();

	/** Whether a person must allow each call before it runs. */
	default boolean isConfirmationNeeded() {
		return getConfirmation() != ToolCallConfirmation.NOT_NEEDED;
	}

	/**
	 * What the person asked to allow a call reads of it, in the order it is shown;
	 * null when the tool has nothing to say beside its description and its arguments.
	 *
	 * @param toolInput the arguments the model gave, as it gave them
	 */
	List<ToolCallAttribute> attributesOf(String toolInput);

	/** Runs a call a person allowed. */
	String callConfirmed(String toolInput, ToolContext toolContext);

	/** Whether a person must allow each call of the tool, by what the tool says. */
	static boolean needsConfirmation(ToolCallback tool) {
		return confirmationOf(tool) != ToolCallConfirmation.NOT_NEEDED;
	}

	/** What the tool says comes before its calls: nothing, for one that says nothing. */
	static ToolCallConfirmation confirmationOf(ToolCallback tool) {
		return tool instanceof IGConfirmableToolCallback confirmable ? confirmable.getConfirmation()
				: ToolCallConfirmation.NOT_NEEDED;
	}
}
