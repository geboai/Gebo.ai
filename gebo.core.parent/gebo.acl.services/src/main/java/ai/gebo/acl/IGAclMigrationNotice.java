/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.acl;

/**
 * Tells the administrators what the one-time passage of an installation to the
 * ACL-only model leaves them to do. Implemented where the application can reach
 * its administrators; a deployment without an implementation tells nobody, and
 * what had to be told stays in the log.
 */
public interface IGAclMigrationNotice {
	/**
	 * @param key     what the notice is about; telling again under the same key
	 *                replaces what was told before
	 * @param summary a short title
	 * @param detail  the full text
	 */
	public void tellAdministrators(String key, String summary, String detail);
}
