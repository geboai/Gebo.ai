/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import ai.gebo.application.messaging.IGMessageReceiver;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.document.model.GeboDocument;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GVirtualFilesystemProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystemType;
import ai.gebo.model.base.TypedInputStream;
import ai.gebo.system.ingestion.GeboIngestionException;

/**
 * AI generated comments Handler interface for managing interactions with
 * content management systems. Provides methods for consuming and processing
 * content from various endpoints.
 * 
 * @param <SystemIntegrationType> The type of the content management system
 *                                being integrated.
 * @param <ProjectEndpointType>   The type of the project endpoint being used.
 */
public interface IGContentManagementSystemHandler<SystemIntegrationType extends GContentManagementSystem, ProjectEndpointType extends GProjectEndpoint, ContentConsumingSessionParamType extends AbstractContentConsumingSessionParam>
		extends IGMessageReceiver {

	/**
	 * Retrieves the type of the system being handled by this handler.
	 *
	 * @return A GContentManagementSystemType representing the type of system
	 *         managed.
	 */
	public GContentManagementSystemType getHandledSystemType();

	/** What an agent is told of the name of a system it drafts for the fast setup of a type. */
	public static final String DRAFTED_SYSTEM_NAME = "The name the administrator gives the system, as it will be listed";
	/** What an agent is told of the address of a system it drafts for the fast setup of a type. */
	public static final String DRAFTED_SYSTEM_ADDRESS = "The address of the system, exactly as the administrator gave it:"
			+ " never made up. Leave it out when you were not told it";

	/**
	 * The request of the fast setup of a system of this type, the one the operation
	 * of its controller takes: the form asking only what is needed to connect. Its
	 * fields marked {@link ai.gebo.model.annotations.GAgentDraftable} are what an agent
	 * may propose when it asks the administrator to connect a system, the form opening
	 * with them; its other fields, the credentials, are the administrator's alone.
	 *
	 * @return the class of the request, null when the type has no fast setup
	 */
	public default Class<?> getFastSetupRequestType() {
		return null;
	}

	/**
	 * Consumes content from the specified project endpoint using the given
	 * consumers.
	 *
	 * @param projectEndpoint  The endpoint from which to consume content.
	 * @param sessionParam TODO
	 * @param consumer         The content consumer to handle the content.
	 * @param messagesConsumer The consumer to handle user messages.
	 * @param errorConsumer    The consumer to handle access errors.
	 * @throws GeboContentHandlerSystemException If an error occurs during content
	 *                                           consumption.
	 */
	public void consume(ProjectEndpointType projectEndpoint, ContentConsumingSessionParamType sessionParam,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer)
			throws GeboContentHandlerSystemException;

	/**
	 * Finds a project endpoint using specified system and project codes.
	 *
	 * @param systemCode          The system code to identify the system.
	 * @param projectEndpointCode The project endpoint code to locate the specific
	 *                            endpoint.
	 * @return The project endpoint matching the specified codes.
	 * @throws GeboContentHandlerSystemException If the project endpoint cannot be
	 *                                           found.
	 */
	public ProjectEndpointType findProjectEndPoint(String systemCode, String projectEndpointCode)
			throws GeboContentHandlerSystemException;

	/**
	 * Retrieves the configurations for all systems managed by the handler.
	 *
	 * @return A list of system configurations.
	 */
	public List<SystemIntegrationType> getConfigurations();

	/**
	 * Resolves one of those configurations by its code, through the same DAO -
	 * so a system declared in {@code ai.gebo.<content handler>.systems} is found
	 * exactly like one an admin created through the UI, and the admin screens can
	 * open what {@link #getConfigurations()} listed.
	 *
	 * @param code The system code.
	 * @return The matching system, or {@code null} when there is none.
	 */
	public SystemIntegrationType findConfiguration(String code);

	/**
	 * Tells whether the given system code is one the deployment declares in
	 * {@code ai.gebo.<content handler>.systems}, rather than one an admin created.
	 * A declared code is the configuration's answer and always wins over a stored
	 * record, so the admin write paths refuse it instead of persisting something
	 * the read chain would ignore.
	 *
	 * @param code The system code.
	 * @return true when the code is declared in the configuration.
	 */
	public boolean isDeclaredInConfiguration(String code);

	/**
	 * Resolves a data source by its code through the endpoint DAO, so a declared
	 * one is found exactly like a stored one.
	 *
	 * @param code The data source code.
	 * @return The matching data source, or {@code null} when there is none.
	 */
	public ProjectEndpointType findDataSource(String code);

	/**
	 * The data sources feeding one knowledge base project, declared and stored
	 * alike - what a project screen lists. Reading them through the DAO rather than
	 * the repository is what makes a declared source appear under its project.
	 *
	 * @param parentProjectCode The project code.
	 * @return The data sources of that project.
	 */
	public List<ProjectEndpointType> findDataSourcesByProject(String parentProjectCode);

	/**
	 * Checks if a given project endpoint is managed by this handler.
	 *
	 * @param endpoint The project endpoint to check.
	 * @return true if the endpoint is managed, false otherwise.
	 */
	public boolean isManagedEndpoint(GProjectEndpoint endpoint);

	/**
	 * Retrieves the system associated with the specified project endpoint.
	 *
	 * @param projectEndPoint The project endpoint associated with the system.
	 * @return The system linked to the specified endpoint.
	 * @throws GeboContentHandlerSystemException If an error occurs during
	 *                                           retrieval.
	 */
	public SystemIntegrationType getSystem(ProjectEndpointType projectEndPoint)
			throws GeboContentHandlerSystemException;

	/**
	 * Streams content from a given document reference.
	 * 
	 * @param streamingPurpose TODO
	 * @param reference        The document reference for the content to stream.
	 * @param cache            A map to cache previously accessed content.
	 *
	 * @return An InputStream to stream the document content.
	 * @throws GeboContentHandlerSystemException If an error occurs accessing the
	 *                                           content.
	 * @throws IOException                       If an I/O error occurs.
	 */
	public TypedInputStream streamContent(StreamingPurpose streamingPurpose, GDocumentReference reference,
			Map<String, Object> cache) throws GeboContentHandlerSystemException, IOException;

	/**
	 * Reads and returns a document from a specified reference.
	 *
	 * @param reference The reference to the document to read.
	 * @param cache     A map to cache document data.
	 * @return A GeboDocument object representing the document content.
	 * @throws GeboContentHandlerSystemException If an error occurs in the handler
	 *                                           system.
	 * @throws IOException                       If an I/O error occurs.
	 * @throws GeboIngestionException            If an error occurs during document
	 *                                           ingestion.
	 */
	public GeboDocument readDocument(GDocumentReference reference, Map<String, Object> cache)
			throws GeboContentHandlerSystemException, IOException, GeboIngestionException;

	/**
	 * Reads again, from the source, the whole tree of documents one of them is part
	 * of: a ticket with its notes and its attachments, a page with its attachments,
	 * an e-mail with its attachments and what its archives hold. Any document of the
	 * tree can be given; the tree is always read from its root
	 * ({@link GDocumentReference#getTreeRoot()}). Nothing is registered nor ingested,
	 * and the documents have the codes a reading of the data source gives them.
	 * <p>
	 * A ticket under another ticket, or a page under another page, is the root of its
	 * own tree: it is not in the tree of its parent.
	 *
	 * @param endpoint The data source the document is in.
	 * @param document A document of the tree.
	 * @return The documents of the tree, the root first and every document before its
	 *         childs; the given document alone when it is part of no tree; empty when
	 *         the root is no more in the source.
	 * @throws GeboContentHandlerSystemException If the tree cannot be read whole: a
	 *                                           part of it is never returned.
	 */
	public default List<GDocumentReference> readDocumentTree(ProjectEndpointType endpoint, GDocumentReference document)
			throws GeboContentHandlerSystemException {
		return List.of(document);
	}

	public default boolean isIngestedAsGeboDocument() {
		return false;
	}

	/**
	 * Checks the status of virtual filesystem objects to determine if they are
	 * updated or deleted.
	 *
	 * @param endpoint      The endpoint representing the project context.
	 * @param itemsToCheck  The stream of filesystem objects to check.
	 * @param errorConsumer The consumer to handle access errors.
	 * @return A stream of filesystem objects that are updated or deleted.
	 * @throws GeboContentHandlerSystemException If a system error occurs.
	 */
	public Stream<GAbstractVirtualFilesystemObject> checkUpdatedOrDeleted(ProjectEndpointType endpoint,
			Stream<GAbstractVirtualFilesystemObject> itemsToCheck, IGContentsAccessErrorConsumer errorConsumer)
			throws GeboContentHandlerSystemException;

	/**
	 * Whether the data source selects nothing to read. A whole reading of it meets
	 * nothing of what it holds, and does not tell it deleted. True for a virtual
	 * filesystem data source with no selected path; a handler whose data sources
	 * select what they read in another way tells it for them.
	 *
	 * @param endpoint The data source
	 * @return true when it has no selected path
	 */
	public default boolean isNothingSelected(ProjectEndpointType endpoint) {
		return endpoint instanceof GVirtualFilesystemProjectEndpoint selecting
				&& (selecting.getPaths() == null || selecting.getPaths().isEmpty());
	}

	/**
	 * Whether a whole reading of this handler's data sources, ended with no error,
	 * deletes what it did not meet. A handler whose data sources keep what their
	 * source no longer holds, as an archive does, answers false: nothing is deleted
	 * at the end of their readings, neither documents nor folders.
	 *
	 * @return true by default
	 */
	public default boolean isDeletingNotMetContents() {
		return true;
	}

	/****************************************************
	 * Returns true if this handler caches files or accesses file in an accessible
	 * filesystem
	 * 
	 * @return
	 */
	public boolean isContentsOnLocalFilesystem();
}