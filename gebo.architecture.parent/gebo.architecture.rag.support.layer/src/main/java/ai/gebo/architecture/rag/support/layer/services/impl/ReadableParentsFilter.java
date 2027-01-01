/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.rag.support.layer.services.impl;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.rag.support.layer.model.AIDocumentReferenceItem;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentsSet;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsReadAccess;
import lombok.AllArgsConstructor;

/**
 * Takes out of what a search found the childs of the documents the user may not
 * read. The stores filter each chunk by the ACL of its own document only.
 */
@Component
@AllArgsConstructor
public class ReadableParentsFilter {
	private static final Logger LOGGER = LoggerFactory.getLogger(ReadableParentsFilter.class);
	private final IGDocumentsReadAccess documentsAccess;

	/**
	 * @param found      what a search found, changed in place
	 * @param aclAliases the aliases the search was filtered by; null when it was not
	 * @return found
	 */
	AIDocumentsSet filter(AIDocumentsSet found, List<Integer> aclAliases) {
		if (found == null || aclAliases == null || found.getDocumentItems().isEmpty()) {
			return found;
		}
		final Set<String> hidden = documentsAccess.hiddenFromSearch(
				found.getDocumentItems().stream().map(AIDocumentReferenceItem::getCode).toList(), aclAliases);
		if (!hidden.isEmpty()) {
			found.getDocumentItems().removeIf(item -> hidden.contains(item.getCode()));
			found.recalculateSize();
			LOGGER.debug("Search: {} document(s) left out, the user may not read one of their parents", hidden.size());
		}
		return found;
	}
}
