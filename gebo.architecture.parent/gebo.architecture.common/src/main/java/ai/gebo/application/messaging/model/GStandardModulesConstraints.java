/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.application.messaging.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the constraints for standard modules within the application. This
 * class provides static references to various module names used throughout the
 * application.
 * 
 * Gebo.ai comment agent
 */
public class GStandardModulesConstraints {
	public static final boolean UNDER_DEVELOPMENT_FEATURES_ENABLED = System.getProperty("under-development") != null
			&& System.getProperty("under-development").equalsIgnoreCase("true");
	// Constants for module names
	public static final String CORE_MODULE = "core-module";
	/**
	 * The jobs/workflows-concentrator module: hosts
	 * {@code user-messages-concentrator-component}, externalized out of
	 * {@code core-module} into its own
	 * {@code gebo.architecture.workflows-concentrator} module so it can be split
	 * into its own deployable independently of the rest of core-module's components
	 * (mongo-dispose-documents-component, end-of-workflow-compute-service,
	 * session-shrinker), which stay put.
	 */
	public static final String JOBS_MASTER = "jobs-master-module";
	public static final String BRAIN_MODULE = "brain-module";
	public static final String SHARED_FILESYSTEM_MODULE = "shared-filesystem-module";
	public static final String UPLOADS_MODULE = "uploads-module";
	public static final String USERSPACE_MODULE = "userspace-module";
	public static final String VECTORIZATOR_MODULE = "vectorizator-module";
	public static final String GIT_MODULE = "git-module";
	public static final String SHAREPOINT_MODULE = "sharepoint-module";
	public static final String FULLTEXT_MODULE = "fulltext-module";
	public static final String ATLASSIAN_CONFLUENCE_MODULE = "confluence-module";
	public static final String ATLASSIAN_JIRA_MODULE = "jira-module";
	public static final String GOOGLE_DRIVE_MODULE = "google-drive-module";
	public static final String MCP_CLIENT_MODULE = "mcp-client-module";
	public static final String AWS_S3_MODULE = "aws-s3-module";
	public static final String WEBDAB_CMS_MODULE = "webdab-cms-module";
	public static final String REDMINE_MODULE = "redmine-module";
	public static final String GLPI_MODULE = "glpi-module";
	public static final String OPENPROJECT_MODULE = "openproject-module";
	public static final String ZAMMAD_MODULE = "zammad-module";
	public static final String GITHUB_MODULE = "github-module";
	public static final String ASYNC_PUBLISHING_JOB_MODULE = "async-publishing-job-module";
	public static final String ASYNC_PUBLISHING_JOB_COMPONENT = "async-publishing-job-component";

	public static final String CONTENT_CHANGES_NOTIFICATION_MODULE = "content-changes-notification-module";
	public static final String CONTENT_CHANGES_NOTIFICATION_COMPONENT = "content-changes-notification-component";
	/**
	 * A workflow step addressed in the module of the component that routes to it:
	 * the workflow router puts the sender's module in its place. It is never a
	 * module of the topology, no message is ever sent to it.
	 */
	public static final String ROUTING_SENDER_MODULE = "@routing-sender-module";
	/**
	 * A workflow step played by the component that routes to it: the workflow
	 * router puts the sender's component in its place. With
	 * {@link #ROUTING_SENDER_MODULE} the step is the sender itself, one component of
	 * the topology for each module that runs the step before it.
	 */
	public static final String ROUTING_SENDER_COMPONENT = "@routing-sender-component";
	/**
	 * The job-status broadcast system-id hosted alongside
	 * {@link #ASYNC_PUBLISHING_JOB_COMPONENT} under whichever module id a given
	 * deployment assigns (the shared constant above on the monolith, each
	 * content-handler's own module id under microservices).
	 */
	public static final String JOB_STATUS_NOTIFIER = "job-status-notifier";
	public static final String SCHEDULER_MODULE = "scheduler-module";
	public static final String INTEGRATION_MODULE = "integration-module";
	public static final String SCHEDULER_COMPONENT = "scheduler-component";
	public static final String TOKENIZER_MODULE = "tokenizer-module";
	public static final String TOKENIZER_COMPONENT = "tokenizer-component";
	/**
	 * The receiver, in {@link #TOKENIZER_MODULE} where the documents cache is, of the
	 * documents a CHECK_DOCUMENTS_CHANGES job discovers: it compares each with its
	 * snapshot and tells the changes to {@link #CONTENT_CHANGES_NOTIFICATION_COMPONENT}.
	 */
	public static final String DOCUMENTS_CHANGES_CHECK_COMPONENT = "documents-changes-check-component";

	public static final String WORKFLOW_STATUS_MODULE = "workflow-status-module";

	public static final String KNOWLEDGE_GRAPH_MODULE = "knowledge-graph-module";
	public static final String KNOWLEDGE_GRAPH_COMPONENT = "knowledge-graph-component";
	public static final String KNOWLEDGE_GRAPH_DISPOSE_COMPONENT = "knowledge-graph-dispose-component";

	// Constants for component names
	public static final String RESOURCES_DISPOSE_COMPONENT = "resources-dispose-component";
	public static final String MODULE_IOC_DISPATCHER_COMPONENT = "module-ioc-dispatcher-component";
	public static final String FULLTEXT_INDEXING_COMPONENT = "fulltext-indexing-component";
	public static final String FULLTEXT_DISPOSE_COMPONENT = "fulltext-dispose-component";
	public static final String MONGO_DISPOSE_DOCUMENTS_COMPONENT = "mongo-dispose-documents-component";
	public static final String VECTORIZATION_DISPOSE_COMPONENT = "vectorization-dispose-component";
	public static final String VECTORIZATION_COMPONENT = "vectorization-component";
	public static final String VECTORIZATION_EMITTER_COMPONENT = "vectorization-emitter-component";
	public static final String ARCHITECTURE_MASTER_COMPONENT = "architecture-master-component";
	public static final String ARCHITECTURE_EMITTER_COMPONENT = "architecture-emitter-component";
	public static final String SYSTEM_SETTINGS_CONTROLLER_COMPONENT = "system-settings-controller-component";
	public static final String USER_MESSAGES_CONCENTRATOR_COMPONENT = "user-messages-concentrator-component";
	public static final String END_OF_WORKFLOW_COMPUTE_SERVICE = "end-of-workflow-compute-service";
	/**
	 * The GJobStatus entity-replication receiver hosted on tyr
	 * (gebo.architecture.replicator's {@code GAbstractReplicatorReceiverService}):
	 * the launching content-handler microservice writes a GJobStatus into its OWN
	 * Mongo, so tyr's JobStatusController/GeboWorkflowsStatsServiceImpl - reading
	 * from tyr's separate Mongo - would otherwise never see it.
	 */
	public static final String JOB_STATUS_REPLICATION_RECEIVER = "job-status-replication-receiver";
	/**
	 * The LLM usage-tracking concentrator: hosts the receiver in
	 * {@code gebo.architecture.compute.workflow} (module
	 * {@code ai.gebo.architecture.llms.usage}) that persists {@code LLMUsageDetail}
	 * on behalf of every LLM-hosting microservice's
	 * {@code LLMSUsageCrudServiceImpl} emitter.
	 */
	public static final String LLMS_USAGE_MONITOR = "LLMS-USAGE-MONITOR";
	public static final String USAGE_CONCENTRATOR = "USAGE-CONCENTRATOR";
	// Lists of modules categorized by their type
	public static final List<String> EXTERNAl_MODULES = new ArrayList<String>();
	public static final List<String> UNDER_DEVELOPMENT_MODULES = of();
	public static final List<String> ALL_MODULES = of(CORE_MODULE, JOBS_MASTER, SHARED_FILESYSTEM_MODULE,
			UPLOADS_MODULE, VECTORIZATOR_MODULE, GIT_MODULE, ATLASSIAN_CONFLUENCE_MODULE, ATLASSIAN_JIRA_MODULE,
			SHAREPOINT_MODULE, FULLTEXT_MODULE, USERSPACE_MODULE, ASYNC_PUBLISHING_JOB_MODULE, SCHEDULER_MODULE,
			GOOGLE_DRIVE_MODULE, MCP_CLIENT_MODULE, AWS_S3_MODULE, WEBDAB_CMS_MODULE, REDMINE_MODULE, GLPI_MODULE,
			OPENPROJECT_MODULE, ZAMMAD_MODULE, GITHUB_MODULE);
	public static final List<String> COMMUNITY_MODULES = of(CORE_MODULE, JOBS_MASTER, SHARED_FILESYSTEM_MODULE,
			UPLOADS_MODULE, VECTORIZATOR_MODULE, GIT_MODULE, ATLASSIAN_CONFLUENCE_MODULE, ATLASSIAN_JIRA_MODULE,
			FULLTEXT_MODULE, USERSPACE_MODULE, SHAREPOINT_MODULE, ASYNC_PUBLISHING_JOB_MODULE, SCHEDULER_MODULE,
			GOOGLE_DRIVE_MODULE, MCP_CLIENT_MODULE, AWS_S3_MODULE, WEBDAB_CMS_MODULE, REDMINE_MODULE, GLPI_MODULE,
			OPENPROJECT_MODULE, ZAMMAD_MODULE, GITHUB_MODULE);

	static {
		// Check system property to determine if UNDER_DEVELOPMENT modules should be
		// added to other lists

		if (UNDER_DEVELOPMENT_FEATURES_ENABLED) {
			// If in under-development mode, include under-development modules in all and
			// community categories
			ALL_MODULES.addAll(UNDER_DEVELOPMENT_MODULES);
			COMMUNITY_MODULES.addAll(UNDER_DEVELOPMENT_MODULES);
		}
	}

	/**
	 * Creates a list from the given parameters.
	 * 
	 * @param params Array of string parameters to be included in the list.
	 * @return A list containing all given parameters.
	 */
	private static List<String> of(String... params) {
		return new ArrayList<String>(List.of(params));
	}

}