/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * What a model reference resolves to on its hub, without downloading it: the repository file it
 * selects (its {@code :QUANT} or {@code /path}), the file size when the hub states it, and whether
 * the file is already in the local models folder.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JinferRemoteModelInfo {
	private String ref = null;
	private String file = null;
	private Long sizeBytes = null;
	private Boolean cached = null;
}
