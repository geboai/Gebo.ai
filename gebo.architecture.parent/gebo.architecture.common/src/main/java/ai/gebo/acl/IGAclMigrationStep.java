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
 * A part of the one-time passage of an installation to the ACL-only model that
 * a module does on its own records, after the access lists of every
 * configuration were converted to ACLs and the children took their parent's.
 * Run once: the migration records the steps that ended without an error by
 * their {@link #getId()}.
 */
public interface IGAclMigrationStep {

	/** The name the step is recorded with; never changes once released. */
	public String getId();

	/**
	 * Does the step.
	 *
	 * @return how many records it changed
	 */
	public long migrate();
}
