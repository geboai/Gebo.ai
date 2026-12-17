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
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;
import lombok.NoArgsConstructor;

/** The texts the user reads beside the form of the entity. */
@Data
@NoArgsConstructor
@JsonClassDescription("Texts the user will see in the UI")
public class EntityDialogSettings {
	@JsonPropertyDescription("dialog title")
	private String stepTitle = null;
	@JsonPropertyDescription("dialog detailed indications")
	private String stepDetailedIndications = null;
}
