/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.llmexchange.model;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A page of the application to show to the person a conversation is held with: sent in
 * the conversation's stream while an answer is written, the application showing the
 * conversation moves to the page. It is an event of the stream only, never a part of
 * the conversation kept: reading the conversation again moves nowhere.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GUserInterfaceNavigation {
	/** The route of the page in the application, as ui/admin/users-groups: never an address outside it. */
	@NotNull
	private String route = null;
}
