/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.actions;

import java.util.Date;
import java.util.List;

import ai.gebo.architecture.ai.files.GConversationFile;

/**
 * An action request as who asked for it knows it: what was asked for and what came of it.
 *
 * @param operationId its unique operation identifier
 * @param action      what it does, in a line
 * @param status      where it is
 * @param requestedAt when it was asked for
 * @param decidedBy   who decided on it, null while nobody did
 * @param decidedAt   when
 * @param message     what they wrote with their decision, null for nothing
 * @param result      what the called system answered, or why it did not succeed
 * @param files       the files the called system returned, kept in the conversation; never null
 */
public record ActionRequestState(String operationId, String action, ActionRequestStatus status, Date requestedAt,
		String decidedBy, Date decidedAt, String message, String result, List<GConversationFile> files) {
}
