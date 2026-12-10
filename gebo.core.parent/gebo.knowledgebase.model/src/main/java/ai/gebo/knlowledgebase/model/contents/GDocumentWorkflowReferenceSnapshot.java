/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.knlowledgebase.model.contents;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import lombok.Data;

/**
 * AI generated comments Represents a snapshot of a document reference in the
 * system, memorized relative to a workflow identification data storing basic
 * metadata about the document.
 */
@Document
@Data
public class GDocumentWorkflowReferenceSnapshot {
	@Data
	public static class DocumentWorkflowStepReference {
		private String documentCode = null;
		private String workflowType = null;
		private String workflowId = null;
		private String workflowStepId = null;
		private String correlationId=null;
	}
	@Id
	private DocumentWorkflowStepReference id=null;
	// The count of tokens in the document
	private Integer tokensCount = null;
	// The hash code of the document
	private String hash = null;
	// The size of the document file in bytes
	private Long fileSize = null;
	// The date the document was last modified
	private Date modifiedDate = null;
	// The data source, project and knowledge base of the document: the snapshot is
	// deleted with them
	private GObjectRef<GProjectEndpoint> projectEndpointReference = null;
	private String parentProjectCode = null;
	private String rootKnowledgebaseCode = null;
	// Flag indicating whether the document is deleted
	private Boolean deleted = null;

}