package ai.gebo.core.messages;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import lombok.Data;

/**
 * The end of the documents discovery of an ingestion, sent to the REGISTRATION
 * step after every content the discovery found: the step deletes what the
 * reading tells deleted. As {@link GContentRegistrationPayload} it is never sent
 * to another service.
 */
@Data
public class GContentRegistrationEndPayload extends GBaseMessagePayload {
	/** The job the discovery read for. */
	private String jobId = null;
	/** The data source read, its code and parent project, and a reference to it. */
	private GCentralizedProjectEndpoint endPoint = null;
	/** The knowledge base of the job. */
	private String knowledgeBaseCode = null;
	/** The project of the job. */
	private String projectCode = null;
	/**
	 * Whether the reading met everything the data source still holds: a reading of
	 * the whole data source that ended with no error. What it did not meet is then
	 * gone from the data source and is deleted.
	 */
	private boolean deletingNotMet = false;
	/**
	 * The codes of the documents their source reported deleted in the session and
	 * did not hand over again live: the stores holding their contents are erased.
	 */
	private List<String> deletedBySource = new ArrayList<String>();
}
