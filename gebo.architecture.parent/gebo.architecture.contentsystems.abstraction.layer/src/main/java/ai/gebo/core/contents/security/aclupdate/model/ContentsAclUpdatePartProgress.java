/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** How far the part of an update done by one service is. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContentsAclUpdatePartProgress {
	private ContentsAclUpdateProgress progress = null;
	/** Whether nothing is left to do but completing it together with the other parts. */
	private boolean contentsDone = false;
}
