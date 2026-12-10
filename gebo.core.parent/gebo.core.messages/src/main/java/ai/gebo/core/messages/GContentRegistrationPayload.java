package ai.gebo.core.messages;

import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import lombok.Data;

/**
 * A content the documents discovery of an ingestion found, a document or a
 * folder, sent to the REGISTRATION step to save its record. The step is the
 * dispatcher of the handler that found it, in the same module and process: this
 * payload is never sent to another service.
 */
@Data
public class GContentRegistrationPayload extends GBaseMessagePayload {
	/** The job the discovery reads for. */
	private String jobId = null;
	/** The data source read, its code and parent project, and a reference to it. */
	private GCentralizedProjectEndpoint endPoint = null;
	/** The knowledge base of the job, the context of the steps that follow. */
	private String knowledgeBaseCode = null;
	/** The project of the job, the context of the steps that follow. */
	private String projectCode = null;
	/** The document, folder or other content record found, to save. */
	private GBaseVersionableObject content = null;
	/**
	 * What the discovery chose to ingest of the content: sent on to the
	 * tokenization once the content is saved. Null for a content only saved (a
	 * folder, a duplicate, a document deleted, not processable or skipped).
	 */
	private GDocumentReferencePayload ingestionPayload = null;
}
