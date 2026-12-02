/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub.model;

import java.util.HashMap;
import java.util.Map;

import ai.gebo.llms.jinfer.model.JinferModelKind;
import lombok.Data;

/**
 * A model to download, with the companion files it loads with, into the folder of its kind in the
 * models area (or to remove from there).
 */
@Data
public class JinferDownloadRequest {
	private JinferModelKind kind = null;
	private String ref = null;
	private Map<String, String> companions = new HashMap<>();
	/**
	 * The code of an optional Hugging Face access token (a TOKEN secret): needed only for gated or
	 * private repositories, and it raises the hub's download rate limits.
	 */
	private String secretCode = null;
}
