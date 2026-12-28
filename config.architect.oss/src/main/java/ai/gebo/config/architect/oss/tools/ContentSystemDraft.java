/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.tools;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A new content system as the configuration architect drafts it for the fast setup
 * form of its type: what every type of system has and is no secret. The credentials
 * the system is signed in with are written by the administrator in the form, never
 * drafted.
 */
@Data
@NoArgsConstructor
@JsonClassDescription("A new content system: the fields of its fast setup form that you may propose")
public class ContentSystemDraft {
	@JsonPropertyDescription("The name the administrator gives the system, as it will be listed")
	private String description = null;
	@JsonPropertyDescription("The address of the system, exactly as the administrator gave it: never made up."
			+ " Leave it out when you were not told it")
	private String baseUri = null;
}
