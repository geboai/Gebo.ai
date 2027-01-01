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
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;

/**
 * The records of the documents, wherever they are kept: the database of the application,
 * or those of the content services when the platform runs as microservices. Who serves a
 * user reads them here and never from the repository, that knows only its own database.
 */
public interface IGDocumentsLookup {
	/**
	 * The documents with these codes, those that are found. Their ACL is not looked at:
	 * it is for the caller to check, as for a document read from the repository.
	 */
	public List<GDocumentReference> findByCodes(Collection<String> codes);

	/** As {@link #findByCodes}, for one document. */
	public default Optional<GDocumentReference> findByCode(String code) {
		return code == null ? Optional.empty() : findByCodes(List.of(code)).stream().findFirst();
	}

	/**
	 * The views of the documents with these codes the reader may read.
	 *
	 * @param readerAliases the ACL alias numbers of the reader, null for who reads every
	 *                      document
	 */
	public List<DocumentReferenceView> findViewsByCodes(Collection<String> codes, List<Integer> readerAliases);

	/**
	 * The views of the documents of some knowledge bases whose name contains a text, that
	 * the reader may read.
	 *
	 * @param readerAliases as in {@link #findViewsByCodes}
	 */
	public List<DocumentReferenceView> searchViewsByName(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases);

	/** A page of {@link #searchViewsByName(List, String, List)}. */
	public Page<DocumentReferenceView> searchViewsByName(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases, Pageable pageable);
}
