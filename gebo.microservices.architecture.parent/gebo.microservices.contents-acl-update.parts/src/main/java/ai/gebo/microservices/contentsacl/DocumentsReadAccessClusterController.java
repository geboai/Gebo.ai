/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl;

import java.util.Set;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.knowledgebase.repositories.access.DocumentsReadAccessQuery;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsReadAccess;
import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Which documents of this service a reader may read, for brain that searches them and
 * does not keep them: only the services of the cluster are answered.
 */
@RestController
@RequestMapping("${ai.gebo.acl.documents-read-access.cluster-base-path:api/cluster/DocumentsReadAccessController}")
public class DocumentsReadAccessClusterController {
	private final IGDocumentsReadAccess documentsAccess;
	private final GeboClusterParticipants participants;

	public DocumentsReadAccessClusterController(IGDocumentsReadAccess documentsAccess,
			GeboClusterParticipants participants) {
		this.documentsAccess = documentsAccess;
		this.participants = participants;
	}

	@PostMapping(value = "findReadableDocuments", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public Set<String> infrastructureFindReadableDocuments(@RequestBody DocumentsReadAccessQuery query,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return documentsAccess.readable(query.getDocumentCodes(), query.getReaderAliases());
	}
}
