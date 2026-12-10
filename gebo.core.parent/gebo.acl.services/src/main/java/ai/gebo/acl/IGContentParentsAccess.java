/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.acl;

import java.util.List;

/**
 * The second half of the reading rule of a content: a child of a content nobody
 * lets the user read is not readable either, whatever its own ACL says. Its own
 * ACL is the first half, checked by who asks this.
 */
public interface IGContentParentsAccess {
	/**
	 * Whether every parent of the content, up to the top one, is readable by who owns
	 * the alias numbers. True for a content with no parent, or whose parent was never
	 * stored: its own ACL is then the only rule.
	 */
	boolean areParentsReadable(IContentAclResource content, List<Integer> readerAliases);
}
