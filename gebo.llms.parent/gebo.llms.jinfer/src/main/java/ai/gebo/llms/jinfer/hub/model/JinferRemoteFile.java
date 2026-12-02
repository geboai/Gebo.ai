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
 * A file of a model repository as the hub lists it: its repository-relative path, its size, the
 * model reference naming exactly this file, and whether it is already in the local models folder.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JinferRemoteFile {
	private String path = null;
	private Long sizeBytes = null;
	private String ref = null;
	private Boolean cached = null;
}
