/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.documents.cache.service.impl.model;

import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GProject;
import lombok.Data;

/**
 * What the header of a document's chunks says of its knowledge base, project and data
 * source, as its ingestion message carries them: read once when the publishing starts,
 * by the service of the data source. A service that chunks the documents of others
 * stores none of the three.
 */
@Data
public class DocumentHeaderContext {
	private String knowledgeBaseCode = null;
	private String knowledgeBaseDescription = null;
	private String projectCode = null;
	private String projectDescription = null;
	private String catalogingCriteria = null;

	public static DocumentHeaderContext of(GDocumentReferencePayload ingested) {
		final DocumentHeaderContext context = new DocumentHeaderContext();
		if (ingested.getKnowledgeBase() != null) {
			context.setKnowledgeBaseCode(ingested.getKnowledgeBase().getCode());
			context.setKnowledgeBaseDescription(ingested.getKnowledgeBase().getDescription());
		}
		if (ingested.getProject() != null) {
			context.setProjectCode(ingested.getProject().getCode());
			context.setProjectDescription(ingested.getProject().getDescription());
		}
		if (ingested.getEndPoint() != null) {
			context.setCatalogingCriteria(ingested.getEndPoint().getCatalogingCriteria());
		}
		return context;
	}

	public GKnowledgeBase toKnowledgeBase() {
		if (knowledgeBaseCode == null) {
			return null;
		}
		final GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode(knowledgeBaseCode);
		knowledgeBase.setDescription(knowledgeBaseDescription);
		return knowledgeBase;
	}

	public GProject toProject() {
		if (projectCode == null) {
			return null;
		}
		final GProject project = new GProject();
		project.setCode(projectCode);
		project.setDescription(projectDescription);
		return project;
	}

	public GCentralizedProjectEndpoint toEndpoint() {
		final GCentralizedProjectEndpoint endpoint = new GCentralizedProjectEndpoint();
		endpoint.setCatalogingCriteria(catalogingCriteria);
		return endpoint;
	}
}
