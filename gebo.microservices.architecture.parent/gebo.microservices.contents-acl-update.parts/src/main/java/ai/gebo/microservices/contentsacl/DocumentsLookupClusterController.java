/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import ai.gebo.knowledgebase.repositories.access.DocumentsLookupPage;
import ai.gebo.knowledgebase.repositories.access.DocumentsLookupQuery;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsLookup;
import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The records of the documents of this service, for brain that shows them and does not
 * keep them: only the services of the cluster are answered.
 */
@RestController
@RequestMapping("${ai.gebo.acl.documents-lookup.cluster-base-path:api/cluster/DocumentsLookupController}")
public class DocumentsLookupClusterController {
	private final IGDocumentsLookup documents;
	private final GeboClusterParticipants participants;

	public DocumentsLookupClusterController(IGDocumentsLookup documents, GeboClusterParticipants participants) {
		this.documents = documents;
		this.participants = participants;
	}

	/** Whole records, their ACL included: it is brain that checks it. */
	@PostMapping(value = "findDocumentsByCodes", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GDocumentReference> infrastructureFindDocumentsByCodes(@RequestBody DocumentsLookupQuery query,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return documents.findByCodes(query.getDocumentCodes());
	}

	@PostMapping(value = "findDocumentViewsByCodes", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public DocumentsLookupPage infrastructureFindDocumentViewsByCodes(@RequestBody DocumentsLookupQuery query,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		final List<DocumentReferenceView> found = documents.findViewsByCodes(query.getDocumentCodes(),
				query.aliasesOfReader());
		return DocumentsLookupPage.of(found, found.size());
	}

	@PostMapping(value = "searchDocumentViewsByName", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public DocumentsLookupPage infrastructureSearchDocumentViewsByName(@RequestBody DocumentsLookupQuery query,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		if (query.getLimit() == null) {
			final List<DocumentReferenceView> found = documents.searchViewsByName(query.getKnowledgeBaseCodes(),
					query.getName(), query.aliasesOfReader());
			return DocumentsLookupPage.of(found, found.size());
		}
		final Page<DocumentReferenceView> found = documents.searchViewsByName(query.getKnowledgeBaseCodes(),
				query.getName(), query.aliasesOfReader(), PageRequest.of(0, query.getLimit(), query.order()));
		return DocumentsLookupPage.of(found.getContent(), found.getTotalElements());
	}
}
