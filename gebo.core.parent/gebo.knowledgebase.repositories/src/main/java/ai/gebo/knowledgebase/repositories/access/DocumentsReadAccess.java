/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.knowledgebase.repositories.access;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import lombok.AllArgsConstructor;

/** The access to the documents kept by this application. */
@Service
@AllArgsConstructor
public class DocumentsReadAccess implements IGDocumentsReadAccess {
	private static final Logger LOGGER = LoggerFactory.getLogger(DocumentsReadAccess.class);
	private final DocumentReferenceRepository documents;
	private final DocumentParentsAccess parentsAccess;

	@Override
	public Set<String> readable(Collection<String> documentCodes, List<Integer> readerAliases) {
		final List<String> asked = documentCodes == null ? List.of()
				: documentCodes.stream().filter(Objects::nonNull).distinct().toList();
		if (asked.isEmpty() || readerAliases == null || readerAliases.isEmpty()) {
			return Set.of();
		}
		final Set<String> readable = new LinkedHashSet<>();
		documents.findDocumentReferenceViewByCodeInAndAclAliasesIn(asked, readerAliases)
				.forEach(view -> readable.add(view.getCode()));
		readable.removeAll(parentsAccess.hiddenByParents(readable, readerAliases));
		LOGGER.debug("readable(...): {} of {} document(s) kept here", readable.size(), asked.size());
		return readable;
	}

	@Override
	public Set<String> hiddenFromSearch(Collection<String> documentCodes, List<Integer> readerAliases) {
		return parentsAccess.hiddenByParents(documentCodes, readerAliases);
	}
}
