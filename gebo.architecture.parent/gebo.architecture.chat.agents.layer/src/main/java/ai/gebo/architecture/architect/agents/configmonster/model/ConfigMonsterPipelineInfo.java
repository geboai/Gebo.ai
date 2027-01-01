/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** A config monster pipeline as the administrator chooses it. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfigMonsterPipelineInfo {
	@NotNull
	private String pipelineId = null;
	@NotNull
	private String title = null;
	/** Shown under the title; null when the pipeline has none. */
	private String subtitle = null;
}
