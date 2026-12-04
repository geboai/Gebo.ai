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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ai.gebo.llms.jinfer.model.JinferModelKind;
import lombok.Data;

/**
 * A model of the bundled catalog as the models folder of this node holds it: whether the model and
 * every companion file are downloaded, and the size on disk of the files already there.
 */
@Data
public class JinferCatalogModel {
	private String ref = null;
	private List<JinferModelKind> kinds = new ArrayList<>();
	private String description = null;
	private String informativeUrl = null;
	private Map<String, String> companions = new HashMap<>();
	private boolean presetDefault = false;
	/** the model and all its companions are in the local folder */
	private boolean cached = false;
	/** the bytes on disk of the files of this model already downloaded */
	private Long sizeBytes = null;
}
