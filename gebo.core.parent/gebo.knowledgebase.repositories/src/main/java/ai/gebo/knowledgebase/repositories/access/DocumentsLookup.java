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
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import lombok.AllArgsConstructor;

/** The records of the documents kept in the database of the application itself. */
@Service
@AllArgsConstructor
public class DocumentsLookup implements IGDocumentsLookup {
	private static final Logger LOGGER = LoggerFactory.getLogger(DocumentsLookup.class);
	private final DocumentReferenceRepository documents;
	private final DocumentParentsAccess parentsAccess;

	@Override
	public List<GDocumentReference> findByCodes(Collection<String> codes) {
		final List<String> asked = distinct(codes);
		final List<GDocumentReference> found = asked.isEmpty() ? List.of() : documents.findAllById(asked);
		LOGGER.debug("findByCodes(...): {} of {} document(s) kept here", found.size(), asked.size());
		return found;
	}

	@Override
	public List<DocumentReferenceView> findViewsByCodes(Collection<String> codes, List<Integer> readerAliases) {
		final List<String> asked = distinct(codes);
		if (asked.isEmpty()) {
			return List.of();
		}
		final List<DocumentReferenceView> found = readerAliases == null
				? documents.findDocumentReferenceViewByCodeIn(asked)
				: withReadableParents(documents.findDocumentReferenceViewByCodeInAndAclAliasesIn(asked, readerAliases),
						readerAliases);
		LOGGER.debug("findViewsByCodes(...): {} of {} document(s) kept here, ACL enforced: {}", found.size(),
				asked.size(), readerAliases != null);
		return found;
	}

	@Override
	public List<DocumentReferenceView> searchViewsByName(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases) {
		final List<DocumentReferenceView> found = readerAliases == null
				? documents.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContains(knowledgeBaseCodes, name)
				: withReadableParents(
						documents.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContainsAndAclAliasesIn(
								knowledgeBaseCodes, name, readerAliases),
						readerAliases);
		LOGGER.debug("searchViewsByName(...): {} document(s) kept here, ACL enforced: {}", found.size(),
				readerAliases != null);
		return found;
	}

	@Override
	public Page<DocumentReferenceView> searchViewsByName(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases, Pageable pageable) {
		final Page<DocumentReferenceView> found = searchPage(knowledgeBaseCodes, name, readerAliases, pageable);
		LOGGER.debug("searchViewsByName(..., {}): {} of {} document(s) kept here, ACL enforced: {}", pageable,
				found.getNumberOfElements(), found.getTotalElements(), readerAliases != null);
		return found;
	}

	private Page<DocumentReferenceView> searchPage(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases, Pageable pageable) {
		if (readerAliases == null) {
			return documents.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContains(knowledgeBaseCodes, name,
					pageable);
		}
		// left out by the query, for the pages and their total to be right
		final Set<String> unreadableParents = parentsAccess
				.unreadableParents(Criteria.where("rootKnowledgebaseCode").in(knowledgeBaseCodes).and("name")
						.regex(Pattern.quote(name)).and("aclAliases").in(readerAliases), readerAliases);
		return unreadableParents.isEmpty()
				? documents.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContainsAndAclAliasesIn(
						knowledgeBaseCodes, name, readerAliases, pageable)
				: documents
						.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContainsAndAclAliasesInAndParentDocumentCodeNotIn(
								knowledgeBaseCodes, name, readerAliases, unreadableParents, pageable);
	}

	/** The documents without the childs of those the reader may not read. */
	private List<DocumentReferenceView> withReadableParents(List<DocumentReferenceView> views,
			List<Integer> readerAliases) {
		return parentsAccess.withReadableParents(views, DocumentReferenceView::getCode,
				DocumentReferenceView::getParentDocumentCode, readerAliases);
	}

	private static List<String> distinct(Collection<String> codes) {
		return codes == null ? List.of() : codes.stream().filter(Objects::nonNull).distinct().toList();
	}
}
