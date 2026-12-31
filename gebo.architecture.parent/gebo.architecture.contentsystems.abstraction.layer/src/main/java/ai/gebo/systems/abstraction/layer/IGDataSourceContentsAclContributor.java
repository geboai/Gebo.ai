/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.systems.abstraction.layer;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;

/**
 * Adds entries to the ACL the contents of a data source are published with.
 * <p>
 * The root folder of what a data source publishes takes the data source's ACL,
 * which is made of READ entries: every folder and document below copies it
 * unless a connector gives it its own. A module whose features need other
 * grants on those contents (writing in them, for instance) registers a bean of
 * this type: what it returns is added to the root folder's ACL at every
 * publication, and so reaches the folders and the documents the same way.
 * </p>
 * <p>
 * A change of what a contributor returns is a change of the ACL of the
 * documents: they are ingested again at the next publication, as for any other
 * change of their ACL.
 * </p>
 */
public interface IGDataSourceContentsAclContributor {
	/**
	 * @param endpoint the data source being published
	 * @return the alias numbers to add to those of the data source; null or empty
	 *         for none
	 */
	public List<Integer> additionalAclAliases(GProjectEndpoint endpoint);

	/**
	 * The ACL the contents of a data source are published with: the data source's,
	 * and what the contributors add to it. A data source without an ACL publishes
	 * contents without one, whatever is added: they are for the administrators only.
	 */
	public static List<Integer> contentsAclOf(GProjectEndpoint endpoint,
			Iterable<IGDataSourceContentsAclContributor> contributors) {
		final List<Integer> own = endpoint.getAclAliases();
		if (own == null || own.isEmpty() || contributors == null) {
			return own;
		}
		final List<Integer> acl = new ArrayList<Integer>(own);
		for (IGDataSourceContentsAclContributor contributor : contributors) {
			final List<Integer> added = contributor.additionalAclAliases(endpoint);
			if (added == null) {
				continue;
			}
			for (Integer alias : added) {
				if (alias != null && !acl.contains(alias)) {
					acl.add(alias);
				}
			}
		}
		return acl;
	}
}
