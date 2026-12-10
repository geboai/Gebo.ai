/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.knowledgebase.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import ai.gebo.architecture.persistence.IGBaseMongoDBRepository;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot;
import ai.gebo.knlowledgebase.model.contents.GDocumentWorkflowReferenceSnapshot.DocumentWorkflowStepReference;

/**
 * AI generated comments This interface defines a repository for managing
 * instances of {@link GDocumentWorkflowReferenceSnapshot}. It extends
 * {@link IGBaseMongoDBRepository} to inherit common MongoDB repository
 * functionalities.
 */
public interface DocumentWorkflowReferenceSnapshotRepository
		extends MongoRepository<GDocumentWorkflowReferenceSnapshot, DocumentWorkflowStepReference> {
	/** Deletes the snapshots a workflow left for a correlation id. */
	public long deleteByIdWorkflowTypeAndIdWorkflowIdAndIdCorrelationId(String workflowType, String workflowId,
			String correlationId);

	/** Deletes the snapshots of the documents of a data source. */
	@Query(value = "{ 'projectEndpointReference.className' : ?0, 'projectEndpointReference.code' : ?1 }", delete = true)
	public long deleteByDataSource(String className, String code);

	/** Deletes the snapshots of the documents of a project. */
	public long deleteByParentProjectCode(String code);

	/** Deletes the snapshots of the documents of a knowledge base. */
	public long deleteByRootKnowledgebaseCode(String code);
}
