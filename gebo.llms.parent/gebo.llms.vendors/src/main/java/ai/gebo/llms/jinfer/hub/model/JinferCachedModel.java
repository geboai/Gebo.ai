/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub.model;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.llms.jinfer.model.JinferModelKind;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A model file in the folder of its kind in the models area: the kind, the reference that asks for it again, its size on disk
 * and the codes of the model configurations that load it (as model or as companion). A file some
 * configuration uses is not removed. A file of a model of the bundled catalog (the model or one of
 * its companions) names that model's catalog reference.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JinferCachedModel {
	private JinferModelKind kind = null;
	private String ref = null;
	private Long sizeBytes = null;
	private List<String> usedBy = new ArrayList<>();
	/** the catalog model this file belongs to, as model or companion; null for any other file */
	private String catalogRef = null;
}
