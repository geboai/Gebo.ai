/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import ai.gebo.knowledgebase.repositories.access.DocumentsLookupPage;
import ai.gebo.knowledgebase.repositories.access.DocumentsLookupQuery;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsLookup;

/**
 * The records of the documents in the cluster: the content services keep them, each is
 * asked for its own. The documents of a service that does not answer are not found until
 * it does.
 */
public class ClusterDocumentsLookup implements IGDocumentsLookup {
	private static final Logger LOGGER = LoggerFactory.getLogger(ClusterDocumentsLookup.class);
	private static final ParameterizedTypeReference<List<GDocumentReference>> DOCUMENTS = new ParameterizedTypeReference<>() {
	};
	private static final ParameterizedTypeReference<DocumentsLookupPage> VIEWS = new ParameterizedTypeReference<>() {
	};
	private final ContentServicesQuestions questions;
	private final String basePath;

	ClusterDocumentsLookup(ContentServicesQuestions questions, String basePath) {
		this.questions = questions;
		this.basePath = basePath;
	}

	@Override
	public List<GDocumentReference> findByCodes(Collection<String> codes) {
		final DocumentsLookupQuery query = byCodes(codes);
		if (query.getDocumentCodes().isEmpty()) {
			return List.of();
		}
		final List<GDocumentReference> found = questions.ask(basePath + "/findDocumentsByCodes", query, DOCUMENTS)
				.stream().flatMap(List::stream).toList();
		LOGGER.debug("findByCodes(...): {} of {} document(s) found in the content services", found.size(),
				query.getDocumentCodes().size());
		return found;
	}

	@Override
	public List<DocumentReferenceView> findViewsByCodes(Collection<String> codes, List<Integer> readerAliases) {
		final DocumentsLookupQuery query = byCodes(codes).readBy(readerAliases);
		if (query.getDocumentCodes().isEmpty()) {
			return List.of();
		}
		return views(questions.ask(basePath + "/findDocumentViewsByCodes", query, VIEWS));
	}

	@Override
	public List<DocumentReferenceView> searchViewsByName(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases) {
		return views(search(byName(knowledgeBaseCodes, name, readerAliases)));
	}

	/**
	 * Which documents of a service are in a page depends on those of the others: each one
	 * is asked for its first ones, up to the end of the page, that are then put in order.
	 */
	@Override
	public Page<DocumentReferenceView> searchViewsByName(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases, Pageable pageable) {
		final DocumentsLookupQuery query = byName(knowledgeBaseCodes, name, readerAliases).sortedBy(pageable.getSort());
		if (pageable.isPaged()) {
			query.setLimit((int) Math.min(Integer.MAX_VALUE, pageable.getOffset() + pageable.getPageSize()));
		}
		final List<DocumentsLookupPage> answers = search(query);
		final List<DocumentReferenceView> found = new ArrayList<>(views(answers));
		if (pageable.getSort().isSorted()) {
			found.sort(inOrder(pageable.getSort()));
		}
		final long total = answers.stream().mapToLong(DocumentsLookupPage::getTotal).sum();
		final List<DocumentReferenceView> page = pageable.isPaged()
				? found.stream().skip(pageable.getOffset()).limit(pageable.getPageSize()).toList()
				: found;
		LOGGER.debug("searchViewsByName(..., {}): {} of {} document(s) of the content services", pageable, page.size(),
				total);
		return new PageImpl<>(page, pageable, total);
	}

	private List<DocumentsLookupPage> search(DocumentsLookupQuery query) {
		return query.getKnowledgeBaseCodes().isEmpty() ? List.of()
				: questions.ask(basePath + "/searchDocumentViewsByName", query, VIEWS);
	}

	private static List<DocumentReferenceView> views(List<DocumentsLookupPage> answers) {
		return answers.stream().flatMap(answer -> answer.getDocuments().stream()).map(DocumentReferenceView.class::cast)
				.toList();
	}

	private static DocumentsLookupQuery byCodes(Collection<String> codes) {
		final DocumentsLookupQuery query = new DocumentsLookupQuery();
		if (codes != null) {
			query.setDocumentCodes(codes.stream().filter(Objects::nonNull).distinct().toList());
		}
		return query;
	}

	private static DocumentsLookupQuery byName(List<String> knowledgeBaseCodes, String name,
			List<Integer> readerAliases) {
		final DocumentsLookupQuery query = new DocumentsLookupQuery().readBy(readerAliases);
		query.setKnowledgeBaseCodes(knowledgeBaseCodes != null ? knowledgeBaseCodes : List.of());
		query.setName(name);
		return query;
	}

	/** As the database of each service puts them: those without a value first. */
	private static Comparator<DocumentReferenceView> inOrder(Sort sort) {
		Comparator<DocumentReferenceView> order = null;
		for (Sort.Order by : sort) {
			final Comparator<Comparable<Object>> values = Comparator.nullsFirst(Comparator.naturalOrder());
			final Comparator<DocumentReferenceView> one = Comparator.comparing(view -> value(view, by.getProperty()),
					by.isDescending() ? values.reversed() : values);
			order = order == null ? one : order.thenComparing(one);
		}
		return order;
	}

	/** Null for what the views do not have: the services have then ordered them, each its own. */
	@SuppressWarnings("unchecked")
	private static Comparable<Object> value(DocumentReferenceView view, String property) {
		final BeanWrapperImpl bean = new BeanWrapperImpl(view);
		final Object value = bean.isReadableProperty(property) ? bean.getPropertyValue(property) : null;
		return value instanceof Comparable<?> comparable ? (Comparable<Object>) comparable : null;
	}
}
