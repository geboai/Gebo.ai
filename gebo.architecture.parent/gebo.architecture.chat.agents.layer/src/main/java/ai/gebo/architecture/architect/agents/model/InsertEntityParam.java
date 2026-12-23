/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.model;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;
import lombok.NoArgsConstructor;

/** What the model gives the tool asking the user to insert an entity. */
@Data
@NoArgsConstructor
@JsonClassDescription("What the user is asked to insert, and the texts shown to them")
public class InsertEntityParam {
	@JsonPropertyDescription("UI settings: the texts the user will see")
	private EntityDialogSettings dialog = null;
	@JsonPropertyDescription("Why you need the user to do it, written for the user")
	private String whyNeeded = null;
	@JsonProperty(required = false)
	@JsonPropertyDescription("Notes to yourself: the very values and results you worked out so far, not just that you have them,"
			+ " and what you plan to do next. The user does not see them; you get them back when the user is done")
	private String notesForLater = null;
}
