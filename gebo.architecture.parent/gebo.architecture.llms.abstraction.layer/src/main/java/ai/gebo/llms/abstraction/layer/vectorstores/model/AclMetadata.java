/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.abstraction.layer.vectorstores.model;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ai.gebo.model.DocumentMetaInfos;

/** Reads the ACL in the metadata of a vector, whose numbers each store gives in its own type. */
public final class AclMetadata {
	private AclMetadata() {
	}

	/** Whether the metadata hold exactly these alias numbers, whatever their order. */
	public static boolean isAcl(Map<String, Object> metadata, List<Integer> aclAliases) {
		final Set<Long> stored = new HashSet<>();
		if (metadata != null && metadata.get(DocumentMetaInfos.GEBO_ACL_ALIASES) instanceof Collection<?> aliases) {
			for (Object alias : aliases) {
				if (alias instanceof Number number) {
					stored.add(number.longValue());
				}
			}
		}
		final Set<Long> asked = new HashSet<>();
		if (aclAliases != null) {
			aclAliases.forEach(alias -> asked.add(alias.longValue()));
		}
		return stored.equals(asked);
	}
}
