/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;

import ai.gebo.acl.IContentAclResource;
import ai.gebo.acl.IGContentParentsAccess;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.access.DocumentsReadAccessQuery;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsReadAccess;

/**
 * The access to the documents in the cluster: the content services keep them, each is
 * asked for its own, all at the same time. A document no service says is readable is not:
 * the documents of a service that does not answer are left out until it does.
 */
public class ClusterDocumentsReadAccess implements IGDocumentsReadAccess, IGContentParentsAccess {
	private static final Logger LOGGER = LoggerFactory.getLogger(ClusterDocumentsReadAccess.class);
	private static final ParameterizedTypeReference<Set<String>> CODES = new ParameterizedTypeReference<>() {
	};

	private final ContentServicesQuestions questions;
	private final String basePath;

	ClusterDocumentsReadAccess(ContentServicesQuestions questions, String basePath) {
		this.questions = questions;
		this.basePath = basePath;
	}

	@Override
	public Set<String> readable(Collection<String> documentCodes, List<Integer> readerAliases) {
		final List<String> asked = documentCodes == null ? List.of()
				: documentCodes.stream().filter(Objects::nonNull).distinct().toList();
		if (asked.isEmpty() || readerAliases == null || readerAliases.isEmpty()) {
			return Set.of();
		}
		final DocumentsReadAccessQuery query = new DocumentsReadAccessQuery(asked, readerAliases);
		final Set<String> readable = new LinkedHashSet<>();
		questions.ask(basePath + "/findReadableDocuments", query, CODES).forEach(readable::addAll);
		readable.retainAll(asked);
		LOGGER.debug("readable(...): {} of {} document(s) of the content services", readable.size(), asked.size());
		return readable;
	}

	/** Those not readable: their parents are known only where they are kept. */
	@Override
	public Set<String> hiddenFromSearch(Collection<String> documentCodes, List<Integer> readerAliases) {
		final Set<String> hidden = new LinkedHashSet<>();
		if (documentCodes != null) {
			documentCodes.stream().filter(Objects::nonNull).forEach(hidden::add);
		}
		hidden.removeAll(readable(hidden, readerAliases));
		return hidden;
	}

	/** Brain does not have the parents of a document it was given: the service that keeps them tells. */
	@Override
	public boolean areParentsReadable(IContentAclResource content, List<Integer> readerAliases) {
		if (!(content instanceof GDocumentReference document) || document.getParentDocumentCode() == null) {
			return true;
		}
		return readable(List.of(document.getCode()), readerAliases).contains(document.getCode());
	}
}
