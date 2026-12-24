/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.model;

import java.util.Map;

/**
 * What every jinfer model configuration carries beside its chosen model: the companion files it
 * loads with the model, keyed by capability ({@code media} for a multimodal projector,
 * {@code speculation} for a draft head, {@code lexicon} or {@code voice} for speech), each a model
 * reference or a local path.
 */
public interface IGJinferModelConfig {
	public Map<String, String> getCompanions();
}
