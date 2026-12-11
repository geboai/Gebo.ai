/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer;

import ai.gebo.acl.IGAclLifecycle;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.security.Provider.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.DataEndpoint;
import ai.gebo.application.messaging.model.DataEndpointAccess;
import ai.gebo.application.messaging.model.DataEndpointLocality;
import ai.gebo.application.messaging.model.GDataFlowMetaInfos;
import ai.gebo.application.messaging.model.GStandardDataFlowEndpoints;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.architecture.search.service.SearchSources;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.DataTransformationInfo;
import ai.gebo.application.messaging.model.DataTransformationMetaInfo;
import ai.gebo.application.messaging.model.GMessagingComponentRef;
import ai.gebo.application.messaging.model.MetaEndpointType;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowStatusHandler;
import ai.gebo.application.messaging.workflow.IWorkflowStatusHandlerRepositoryPattern;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowItem;
import ai.gebo.application.messaging.workflow.model.ComputedWorkflowStructure;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.architecture.buildsystems.abstraction.layer.IGBuildSystemHandler;
import ai.gebo.architecture.buildsystems.abstraction.layer.IGBuildSystemHandlerRepositoryPattern;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.patterns.IGRuntimeModuleComponent;
import ai.gebo.architecture.patterns.model.GModuleUseInfo;
import ai.gebo.architecture.patterns.model.GModuleUseInfo.MInfoType;
import ai.gebo.architecture.patterns.model.GModuleUseInfo.ModuleType;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.document.model.GeboDocument;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDependencyTree;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.contents.GSoftwareArtifact;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.BuildSystemRef;
import ai.gebo.knlowledgebase.model.systems.GBuildSystem;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystemType;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.model.base.GeboComponentInfo;
import ai.gebo.model.base.TypedInputStream;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.system.ingestion.GeboIngestionException;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError.ContentsAccessedObjectType;
import jakarta.el.MethodNotFoundException;

public abstract class GAbstractContentManagementSystemHandler<SystemIntegrationType extends GContentManagementSystem, ProjectEndpointType extends GProjectEndpoint, ContentConsumingSessionParamType extends AbstractContentConsumingSessionParam>
		implements
		IGContentManagementSystemHandler<SystemIntegrationType, ProjectEndpointType, ContentConsumingSessionParamType>,
		IGRuntimeModuleComponent {

	// Logger for the handler
	protected final Logger LOGGER = LoggerFactory.getLogger(getClass());

	// Repository for build system handlers
	protected IGBuildSystemHandlerRepositoryPattern buildSystemHandlerRepository = null;

	// Factory for creating document references
	protected IGDocumentReferenceFactory contentHandler = null;

	// DAO for content management system configurations
	protected IGContentManagementSystemConfigurationDao<SystemIntegrationType> configurationsDao = null;

	// DAO for project endpoint runtime configurations
	protected IGProjectEndpointRuntimeConfigurationDao<ProjectEndpointType> endpointsDao = null;

	// Service for discovering local persistent folders
	protected IGLocalPersistentFolderDiscoveryService localFolderDiscoveryService = null;

	// Manager for persistent objects
	protected IGPersistentObjectManager persistentObjectManager = null;

	// Looks up the GProject/GKnowledgeBase hierarchy a project endpoint hangs off of.
	// Field-injected (unlike the constructor-injected fields above) so adding it does
	// not ripple through every concrete subclass's constructor across every
	// content-handler module.
	@Autowired
	protected IGKnowledgeBaseHierarchyLookupService knowledgeBaseHierarchyLookupService;

	// Same field-injection rationale as knowledgeBaseHierarchyLookupService above.
	@Autowired
	protected IGSecurityAuditLoggerService securityAuditLoggerService;

	/**
	 * What the modules add to the ACL the contents of a data source are published
	 * with (see {@link IGDataSourceContentsAclContributor}); none in a deployment
	 * without such a module.
	 */
	@Autowired
	protected ObjectProvider<IGDataSourceContentsAclContributor> contentsAclContributors;

	// Resolves the active STANDARD ingestion workflow so a data source can be linked
	// to the pipeline steps actually enabled for it. Held through an ObjectProvider
	// and resolved lazily at getDataFlowMetaInfos() call time, NOT injected eagerly:
	// the workflow subsystem depends transitively back on content handlers (via the
	// step-enabled handlers -> graph/chat/search services -> the remote-filesystem
	// search+consuming beans, which are themselves handlers), so a direct field
	// injection here forms a startup bean cycle. The compliance register is read
	// long after context refresh, so lazy resolution avoids the cycle while still
	// giving the live repository. Absent (compute-workflow not deployed) -> the
	// handler still reports its source endpoints, just without the connecting edges.
	@Autowired
	protected ObjectProvider<IWorkflowStatusHandlerRepositoryPattern> workflowStatusHandlerRepositoryProvider;

	// The search services, to link a data source to the live search of its system.
	// Resolved lazily for the same bean-cycle reason as the workflow repository above:
	// the remote-filesystem search beans among them are built on content handlers.
	@Autowired
	protected ObjectProvider<ISearchServiceRepositoryPattern> searchServicesProvider;

	// Message broker for system messaging
	protected IGMessageBroker messageBroker = null;

	// Handler for document reference ingestion
	protected IGDocumentReferenceIngestionHandler ingestionHandler = null;

	/**
	 * Constructor for initializing the content management system handler.
	 * 
	 * @param buildSystemHandlerRepository The repository pattern for build system
	 *                                     handlers.
	 * @param contentHandler               The factory for content handling.
	 * @param configurationsDao            The DAO for configurations.
	 * @param endpointsDao                 The DAO for endpoint configurations.
	 * @param localFolderDiscoveryService  Service for discovering local folders.
	 * @param persistentObjectManager      The manager for persistent objects.
	 * @param messageBroker                The message broker for the system.
	 * @param ingestionHandler             The ingestion handler for document
	 *                                     references.
	 */
	public GAbstractContentManagementSystemHandler(IGBuildSystemHandlerRepositoryPattern buildSystemHandlerRepository,
			IGDocumentReferenceFactory contentHandler,
			IGContentManagementSystemConfigurationDao<SystemIntegrationType> configurationsDao,
			IGProjectEndpointRuntimeConfigurationDao<ProjectEndpointType> endpointsDao,
			IGLocalPersistentFolderDiscoveryService localFolderDiscoveryService,
			IGPersistentObjectManager persistentObjectManager, IGMessageBroker messageBroker,
			IGDocumentReferenceIngestionHandler ingestionHandler) {
		this.buildSystemHandlerRepository = buildSystemHandlerRepository;
		this.contentHandler = contentHandler;
		this.configurationsDao = configurationsDao;
		this.endpointsDao = endpointsDao;
		this.localFolderDiscoveryService = localFolderDiscoveryService;
		this.persistentObjectManager = persistentObjectManager;
		this.messageBroker = messageBroker;
		this.ingestionHandler = ingestionHandler;
	}

	/**
	 * Consumes the document by processing it, checking if it's an archive, and
	 * handling it accordingly.
	 *
	 * @param endpoint         The project endpoint.
	 * @param hierarchy        The virtual folder hierarchy.
	 * @param file             The file path.
	 * @param consumer         The content consumer.
	 * @param messagesConsumer The messages consumer.
	 * @param errorConsumer    The error consumer.
	 * @throws GeboContentHandlerSystemException If an error occurs during document
	 *                                           handling.
	 */
	protected void consumeDocument(ProjectEndpointType endpoint, GVirtualFolder hierarchy, Path file,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin extractDocument(....,file:" + file.toAbsolutePath().toString() + ")");
		}
		try {
			GDocumentReference document = contentHandler.createReference(file, hierarchy.getCode(), hierarchy.getUri(),
					null, endpoint, hierarchy, getMessagingModuleId(), getMessagingSystemId());
			document.setParentVirtualFolderCode(hierarchy.getCode());
			boolean manageArchive = endpoint.getOpenZips() != null && endpoint.getOpenZips();

			if (isArchive(document)) {
				if (manageArchive) {
					consumeArchive(document, endpoint, hierarchy, file, consumer, messagesConsumer, errorConsumer);
				}
			} else {
				consumer.accept(document);
			}
		} catch (Throwable th) {
			try {
				// the error consumer tells it to whoever follows the job
				errorConsumer.accept(ContentsAccessError.of(th, ContentsAccessedObjectType.RESOURCE, file.toString()));
			} catch (Throwable e) {
			}
			LOGGER.error("document extraction error", th);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End extractDocument(....,file:" + file.toAbsolutePath().toString() + ")");
		}
	}

	/**
	 * Determines if a given document reference is an archive.
	 *
	 * @param reference The document reference to check.
	 * @return true if the reference is an archive, otherwise false.
	 */
	protected boolean isArchive(GDocumentReference reference) {
		return isZip(reference);
	}

	/**
	 * Determines if a given document reference is a ZIP file.
	 *
	 * @param reference The document reference to check.
	 * @return true if the reference is a ZIP file, otherwise false.
	 */
	protected boolean isZip(GDocumentReference reference) {
		return reference.getExtension() != null && (reference.getExtension().equalsIgnoreCase(".zip")
				|| reference.getExtension().equalsIgnoreCase(".gz"));
	}

	/**
	 * Consumes and processes the content of a ZIP archive.
	 *
	 * @param document         The document reference.
	 * @param endpoint         The project endpoint.
	 * @param hierarchy        The folder hierarchy.
	 * @param file             The file path.
	 * @param consumer         The content consumer.
	 * @param messagesConsumer The messages consumer.
	 * @param errorConsumer    The error consumer.
	 * @throws GeboContentHandlerSystemException If an error occurs during archive
	 *                                           handling.
	 */
	protected void consumeArchive(GDocumentReference document, ProjectEndpointType endpoint, GVirtualFolder hierarchy,
			Path file, IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {
		GVirtualFolder baseFolder = new GVirtualFolder(document);
		baseFolder.setParentVirtualFolderCode(hierarchy.getParentVirtualFolderCode());
		String relativePath = hierarchy.getRelativePath();
		if (relativePath == null) {
			relativePath = "";
		}
		relativePath += "/" + document.getName();
		baseFolder.setRelativePath(relativePath);
		consumer.accept(baseFolder);
		try {
			if (isZip(document)) {
				consumer.accept(document);
				messagesConsumer
						.accept(GUserMessage.infoMessage("Analyzing archive:" + file.toAbsolutePath().toString(),
								"Trying opening archive and read contents"));
				final List<GBaseVersionableObject> contents = new ArrayList<GBaseVersionableObject>();
				final List<GUserMessage> userMessages = new ArrayList<GUserMessage>();
				final IGContentConsumer cachedConsumer = new IGContentConsumer() {
					@Override
					public void accept(GBaseVersionableObject t) {
						contents.add(t);
					}

					@Override
					public void endConsuming() {
					}
				};
				final IGUserMessagesConsumer cachedUserMessageConsumer = new IGUserMessagesConsumer() {
					@Override
					public void accept(GUserMessage t) {
						userMessages.add(t);
					}

					@Override
					public void endConsuming() {
					}
				};
				final ZipFile zipFile = new ZipFile(file.toAbsolutePath().toString());
				;
				try {
					Stream<? extends ZipEntry> stream = zipFile.stream();
					stream.forEach(x -> {
						try {
							consumeZipArchiveEntry(file, x, zipFile, endpoint, baseFolder, cachedConsumer,
									cachedUserMessageConsumer, errorConsumer);
						} catch (GeboContentHandlerSystemException e) {
							LOGGER.error("Error accessing archive " + file, e);
							messagesConsumer.accept(GUserMessage.errorMessage("Error reading archive:" + file, e));
						}
					});
				} finally {
					try {
						zipFile.close();
					} catch (Throwable th) {
					}
					for (GBaseVersionableObject c : contents) {
						try {
							consumer.accept(c);
						} catch (Throwable th) {
						}
					}
					for (GUserMessage um : userMessages) {
						try {
							messagesConsumer.accept(um);
						} catch (Throwable th) {
						}
					}
				}
			}
		} catch (Throwable e) {
			// the error consumer tells it to whoever follows the job
			errorConsumer.accept(ContentsAccessError.of(e, ContentsAccessedObjectType.FOLDER, file.toString()));
			LOGGER.error("Error accessing archive " + file, e);
		}
	}

	/**
	 * Consumes a single entry within a ZIP archive.
	 *
	 * @param originalFile     The original file path.
	 * @param entry            The ZIP entry.
	 * @param zipFile          The ZIP file object.
	 * @param endpoint         The project endpoint.
	 * @param baseFolder       The base folder structure.
	 * @param consumer         The content consumer.
	 * @param messagesConsumer The messages consumer.
	 * @param errorConsumer    The error consumer.
	 * @throws GeboContentHandlerSystemException If an error occurs during entry
	 *                                           consumption.
	 */
	protected void consumeZipArchiveEntry(Path originalFile, ZipEntry entry, ZipFile zipFile,
			ProjectEndpointType endpoint, GVirtualFolder baseFolder, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer)
			throws GeboContentHandlerSystemException {
		String path = entry.getName();
		if (entry.isDirectory()) {
			GVirtualFolder childFolder = createChildItem(baseFolder, endpoint, path, path, path);
			childFolder.setAbsolutePath(baseFolder.getAbsolutePath() + "/" + path);
			childFolder.setAbsoluteArchivePath(originalFile.toAbsolutePath().toString());
			childFolder.setArchiveInternalPath(path);
			childFolder.setNestedInArchive(true);
			childFolder.setRelativePath(baseFolder.getRelativePath() + "/" + path);
			consumer.accept(childFolder);
			messagesConsumer.accept(GUserMessage
					.infoMessage("Scanning archive subfolder: " + zipFile.getName() + " " + path, "scanning folder"));
		} else {
			try {
				messagesConsumer.accept(GUserMessage.infoMessage(
						"Analyzing archive:" + zipFile.getName() + " entry: " + entry.getName(),
						"Trying opening archive and read contents"));
				GDocumentReference document = contentHandler.createArchiveReference(originalFile, zipFile, entry,
						baseFolder.getCode(), endpoint, baseFolder, getMessagingModuleId(), getMessagingSystemId());
				document.setParentVirtualFolderCode(baseFolder.getCode());
				consumer.accept(document);
				messagesConsumer.accept(GUserMessage.successMessage(
						"Analyzed archive:" + zipFile.getName() + " entry: " + entry.getName(), "Done successfully"));
			} catch (Throwable e) {
				// the error consumer tells it to whoever follows the job
				errorConsumer.accept(ContentsAccessError.of(e, ContentsAccessedObjectType.RESOURCE, path));
				LOGGER.error("Error accessing archive " + originalFile.getFileName() + " entry: " + entry.getName(), e);
			}
		}
	}

	/**
	 * Handles consumption of documents marked as deleted.
	 *
	 * @param endpoint         The project endpoint.
	 * @param hierarchy        The folder hierarchy.
	 * @param file             The file path.
	 * @param consumer         The content consumer.
	 * @param messagesConsumer The messages consumer.
	 * @param errorConsumer    The error consumer.
	 * @throws GeboContentHandlerSystemException If an error occurs during document
	 *                                           handling.
	 */
	protected void consumeDeletedDocument(ProjectEndpointType endpoint, GVirtualFolder hierarchy, Path file,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin extractDocument(....,file:" + file.toAbsolutePath() + ")");
		}
		try {
			GDocumentReference document = contentHandler.createDeletedReference(file, hierarchy.getCode(),
					hierarchy.getUri(), null, endpoint, getMessagingModuleId(), getMessagingSystemId());
			document.setParentVirtualFolderCode(hierarchy.getCode());

			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End extractDocument(....,file:" + file.toAbsolutePath() + ")");
			}
			consumer.accept(document);
			messagesConsumer.accept(GUserMessage.successMessage("Managed deleted " + file.getFileName(),
					"Managed deleted file:" + file.getFileName() + " with code:" + document.getCode()));
		} catch (Throwable e) {
			try {
				LOGGER.error("Error handling deletion", e);
				messagesConsumer
						.accept(GUserMessage.errorMessage("Error handling deletion of " + file.toAbsolutePath(), e));
			} catch (Throwable e1) {
			}
		}
	}

	/**
	 * Retrieve the content management system associated with a project endpoint.
	 *
	 * @param projectEndPoint The project endpoint.
	 * @return The content management system.
	 * @throws GeboContentHandlerSystemException If retrieval fails.
	 */
	public abstract SystemIntegrationType getSystem(ProjectEndpointType projectEndPoint)
			throws GeboContentHandlerSystemException;

	/**
	 * Consumes content from a project endpoint, processing with a consumer and
	 * handling messages and errors.
	 * 
	 * @param consumer         The content consumer.
	 * @param messagesConsumer The messages consumer.
	 * @param errorConsumer    The error consumer.
	 * @param endpoint         The project endpoint.
	 *
	 * @throws GeboContentHandlerSystemException If an error occurs during
	 *                                           consumption.
	 */
	@Override
	public void consume(ProjectEndpointType endpoint, ContentConsumingSessionParamType sessionParam,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {
		// Logged once per sync run (not per document/file) to avoid flooding the
		// audit log - consumeImplementation() below fans out to potentially
		// thousands of per-file reads during a single ingestion crawl.
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			consumeInternal(endpoint, sessionParam, consumer, messagesConsumer, errorConsumer);
			logDataAccessEvent(event, endpoint, SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboContentHandlerSystemException e) {
			logDataAccessEvent(event, endpoint, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	@Override
	public List<GDocumentReference> readDocumentTree(ProjectEndpointType endpoint, GDocumentReference document)
			throws GeboContentHandlerSystemException {
		if (document.getTreeRoot() == null) {
			return List.of(document);
		}
		final SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			final List<GDocumentReference> tree = readDocumentTreeImplementation(getSystem(endpoint), endpoint, document);
			final GProject project = knowledgeBaseHierarchyLookupService.findProjectByCode(endpoint.getParentProjectCode());
			for (GDocumentReference part : tree) {
				// as the reading of the whole data source leaves them
				part.setProjectEndpointReference(GObjectRef.of(endpoint));
				if (project != null) {
					part.setParentProjectCode(project.getCode());
					part.setRootKnowledgebaseCode(project.getRootKnowledgeBaseCode());
				}
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Tree of the document " + document.getCode() + " read again from "
						+ document.getTreeRoot().getDocumentCode() + ": " + tree.size() + " document(s)");
			}
			logDataAccessEvent(event, endpoint, SecurityAuditTaxonomy.Outcome.SUCCESS);
			return tree;
		} catch (GeboPersistenceException e) {
			logDataAccessEvent(event, endpoint, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw new GeboContentHandlerSystemException(
					"Cannot look up the project of the data source " + endpoint.getCode(), e);
		} catch (RuntimeException | GeboContentHandlerSystemException e) {
			logDataAccessEvent(event, endpoint, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Reads the tree of a document that is part of one, see
	 * {@link #readDocumentTree(GProjectEndpoint, GDocumentReference)}. A handler
	 * whose documents have childs implements it.
	 *
	 * @param system   The system of the data source.
	 * @param endpoint The data source.
	 * @param document The document, its {@link GDocumentReference#getTreeRoot()} set.
	 */
	protected List<GDocumentReference> readDocumentTreeImplementation(SystemIntegrationType system,
			ProjectEndpointType endpoint, GDocumentReference document) throws GeboContentHandlerSystemException {
		throw new GeboContentHandlerSystemException("The handler " + getMessagingSystemId()
				+ " does not read the tree of the document " + document.getCode());
	}

	// Takes an already-created SecurityEvent (never calls newSecurityEvent()
	// itself) so newSecurityEvent()'s caller-stack capture points at consume()
	// - the real API entry point - not at this shared helper.
	private void logDataAccessEvent(SecurityEvent event, ProjectEndpointType endpoint, String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.INTEGRATION_DATA_ACCESS);
		event.setCategory(SecurityAuditTaxonomy.Category.INTEGRATION_DATA_ACCESS);
		event.setAction(SecurityAuditTaxonomy.Action.INTEGRATION_DATA_CONSUME);
		event.setResourceId(endpoint != null ? endpoint.getCode() : null);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}

	private void consumeInternal(ProjectEndpointType endpoint, ContentConsumingSessionParamType sessionParam,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {

		SystemIntegrationType contentManagementSystem = getSystem(endpoint);
		List<GBuildSystem> buildSystems = new ArrayList<GBuildSystem>();
		if (endpoint.getBuildSystemsRefs() != null) {
			for (BuildSystemRef buildSystemConfig : endpoint.getBuildSystemsRefs()) {
				IGBuildSystemHandler handler = buildSystemHandlerRepository
						.findByCode(buildSystemConfig.getBuildSystemTypeCode());
				if (handler == null)
					throw new GeboContentHandlerSystemException(
							"Unknown build system type:" + buildSystemConfig.getBuildSystemTypeCode());
				GBuildSystem buildSystem = handler
						.findConfigurationByCode(buildSystemConfig.getBuildSystemConfigCode());
				buildSystems.add(buildSystem);
			}
		}

		consumeImplementation(contentManagementSystem, buildSystems, endpoint, sessionParam, consumer, messagesConsumer,
				errorConsumer);
	}

	/**
	 * Abstract method to implement the actual content consumption logic.
	 *
	 * @param contentManagementConfig The content management configuration.
	 * @param buildSystems            The list of build systems.
	 * @param endpoint                The project endpoint.
	 * @param sessionParam            TODO
	 * @param consumer                The content consumer.
	 * @param messagesConsumer        The messages consumer.
	 * @param errorConsumer           The error consumer.
	 * @throws GeboContentHandlerSystemException If an exception occurs during
	 *                                           implementation.
	 */
	abstract protected void consumeImplementation(SystemIntegrationType contentManagementConfig,
			List<GBuildSystem> buildSystems, ProjectEndpointType endpoint,
			ContentConsumingSessionParamType sessionParam, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer)
			throws GeboContentHandlerSystemException;

	/**
	 * Creates the root virtual folder item.
	 *
	 * @param contentManagementSystem The content management system.
	 * @param endpoint                The project endpoint.
	 * @return The root virtual folder item.
	 * @throws GeboContentHandlerSystemException If an error occurs during creation.
	 */
	protected GVirtualFolder createRootItem(SystemIntegrationType contentManagementSystem, ProjectEndpointType endpoint)
			throws GeboContentHandlerSystemException {
		GVirtualFolder rootItem = new GVirtualFolder();
		try {
			GProject project = knowledgeBaseHierarchyLookupService.findProjectByCode(endpoint.getParentProjectCode());
			rootItem.setCode(project.getRootKnowledgeBaseCode() + "/" + project.getCode() + "/" + endpoint.getCode());
			rootItem.setDescription(endpoint.getDescription());
			rootItem.setRootKnowledgebaseCode(project.getRootKnowledgeBaseCode());
			rootItem.setParentProjectCode(project.getCode());
			rootItem.setParentVirtualFolderCode(null);
			rootItem.setName(".");
			rootItem.setRelativePath("");
			rootItem.setProjectEndpointReference(GObjectRef.of(endpoint));
			rootItem.setParentVirtualFolderCode(null);
			rootItem.setMessagingModuleId(getMessagingSystemId());
			rootItem.setAclAliases(contentsAclOf(endpoint));
			return rootItem;
		} catch (GeboPersistenceException e) {
			throw new GeboContentHandlerSystemException("exception in createRootItem(...)", e);
		}
	}

	/**
	 * The ACL the contents of a data source are published with: the data source's,
	 * and what the modules add to it (see
	 * {@link IGDataSourceContentsAclContributor}). A data source without an ACL
	 * publishes contents without one, whatever is added: they are for the
	 * administrators only.
	 */
	protected List<Integer> contentsAclOf(ProjectEndpointType endpoint) {
		final List<Integer> own = endpoint.getAclAliases();
		if (own == null || own.isEmpty() || contentsAclContributors == null) {
			return own;
		}
		final List<Integer> acl = new ArrayList<Integer>(own);
		for (IGDataSourceContentsAclContributor contributor : contentsAclContributors) {
			final List<Integer> added = contributor.additionalAclAliases(endpoint);
			if (added == null) {
				continue;
			}
			for (Integer alias : added) {
				if (alias != null && !acl.contains(alias)) {
					acl.add(alias);
				}
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Data source " + endpoint.getCode() + ": its contents are published with " + own.size()
					+ " aliases of its own and " + (acl.size() - own.size()) + " added by the modules");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Data source " + endpoint.getCode() + " contents ACL: " + acl);
		}
		return acl;
	}

	/**
	 * Creates a child item under a parent virtual folder.
	 *
	 * @param parent   The parent virtual folder.
	 * @param endpoint The project endpoint.
	 * @param codePart The part for the code.
	 * @param name     The name of the child item.
	 * @param urlPart  The URL part.
	 * @return The created child virtual folder item.
	 * @throws GeboContentHandlerSystemException If an error occurs during creation.
	 */
	protected GVirtualFolder createChildItem(GVirtualFolder parent, ProjectEndpointType endpoint, String codePart,
			String name, String urlPart) throws GeboContentHandlerSystemException {
		GVirtualFolder childItem = new GVirtualFolder();
		childItem.setCode(parent.getCode() + "/" + codePart);
		childItem.setDescription(name);
		childItem.setRootKnowledgebaseCode(parent.getRootKnowledgebaseCode());
		childItem.setParentProjectCode(parent.getParentProjectCode());
		childItem.setParentVirtualFolderCode(parent.getCode());
		childItem.setName(name);
		childItem.setRelativePath((parent.getRelativePath() != null ? (parent.getRelativePath() + "/") : "") + urlPart);
		childItem.setProjectEndpointReference(GObjectRef.of(endpoint));
		childItem.setMessagingModuleId(getMessagingSystemId());
		childItem.setUri(parent.getUri() + "/" + urlPart);
		// a folder with no ACL of its own takes its parent folder's
		IGAclLifecycle.inherit(childItem, parent);
		return childItem;
	}

	/**
	 * Consumes resources from the specified file path and processes them.
	 *
	 * @param actualItem               The current folder item.
	 * @param contentManagementSystem  The content management system.
	 * @param buildSystems             The list of build systems.
	 * @param endpoint                 The project endpoint.
	 * @param file                     The file path.
	 * @param handleFileCheckPredicate Predicate to check files.
	 * @param consumer                 The content consumer.
	 * @param messagesConsumer         The messages consumer.
	 * @param errorConsumer            The error consumer.
	 * @throws GeboContentHandlerSystemException If an error occurs during
	 *                                           consumption.
	 */
	protected void consume(GVirtualFolder actualItem, SystemIntegrationType contentManagementSystem,
			List<GBuildSystem> buildSystems, ProjectEndpointType endpoint, Path file,
			Predicate<Path> handleFileCheckPredicate, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer)
			throws GeboContentHandlerSystemException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin extract(....,file:" + file.toAbsolutePath().toString() + ")");
		}

		if (Files.isDirectory(file)) {
			messagesConsumer.accept(GUserMessage.infoMessage("Analizyng folder:" + file.toString(),
					"Analizyng folder:" + file.toString() + " code:" + actualItem.getCode()));
			for (GBuildSystem gBuildSystem : buildSystems) {
				IGBuildSystemHandler buildSystem = buildSystemHandlerRepository
						.findByCode(gBuildSystem.getBuildSystemTypeCode());
				List<GDependencyTree> trees = buildSystem.extractDeliverablesMetaInfos(gBuildSystem, actualItem, file);
				if (trees != null) {
					trees.forEach(consumer);
					for (GDependencyTree t : trees) {
						GSoftwareArtifact artifact = new GSoftwareArtifact(t);
						consumer.accept(artifact);
					}
				}
				buildSystem.consumeCustomAdditionalMetaInformations(gBuildSystem, actualItem, file, consumer);
			}
			final List<Path> folders = new ArrayList<Path>();
			final List<Path> files = new ArrayList<Path>();
			// closed once listed: an open stream holds a file handle, one per folder read
			try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(file)) {
				directoryStream.forEach(x -> {
					if (Files.isDirectory(x)) {
						folders.add(x);
					} else {
						files.add(x);
					}
				});
			} catch (IOException | DirectoryIteratorException e) {
				// a folder that cannot be listed is skipped and the rest of the data source is
				// read: the error consumer tells it to whoever follows the job, counts it, and
				// keeps the end of session check from telling its contents deleted
				errorConsumer.accept(ContentsAccessError.of(e, ContentsAccessedObjectType.FOLDER, file.toString()));
				LOGGER.error("Cannot access path:" + file.toString(), e);
				return;
			}
			if (!files.isEmpty()) {
				for (Path actualfile : files) {
					consumeDocument(endpoint, actualItem, actualfile, consumer, messagesConsumer, errorConsumer);
				}
			}
			for (Path folder : folders) {
				String pathPart = folder.getFileName().toString();
				GVirtualFolder folderlItem = createChildItem(actualItem, endpoint, pathPart, pathPart, pathPart);
				folderlItem.setAbsolutePath(folder.toAbsolutePath().toString());
				try {
					FileTime mt = Files.getLastModifiedTime(folder);
					folderlItem.setModificationDate(new Date(mt.toMillis()));
				} catch (Throwable t) {
				}
				consumer.accept(folderlItem);
				consume(folderlItem, contentManagementSystem, buildSystems, endpoint, folder, handleFileCheckPredicate,
						consumer, messagesConsumer, errorConsumer);
			}
		} else if (Files.exists(file)) {
			consumeDocument(endpoint, actualItem, file, consumer, messagesConsumer, errorConsumer);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End extract(....,file:" + file.toAbsolutePath() + ")");
		}
	}

	/**
	 * Gets all configurations for the content management systems.
	 *
	 * @return A list of content management system configurations.
	 */
	public List<SystemIntegrationType> getConfigurations() {
		return new ArrayList(this.configurationsDao.getConfigurations());
	}

	/**
	 * Resolves a configuration by code through the DAO, which answers from the
	 * declared systems before the stored ones.
	 *
	 * @param code The system code.
	 * @return The matching system, or {@code null} when there is none.
	 */
	public SystemIntegrationType findConfiguration(String code) {
		return this.configurationsDao.findByCode(code);
	}

	/**
	 * Whether the code is declared in the configuration. Only a DAO built on
	 * {@link GAbstractContentManagementSystemConfigurationDao} can have
	 * declarations at all; every other one answers false, which is the truth for a
	 * handler whose systems only ever come from its repository.
	 *
	 * @param code The system code.
	 * @return true when the code is declared in the configuration.
	 */
	public boolean isDeclaredInConfiguration(String code) {
		return this.configurationsDao instanceof GAbstractContentManagementSystemConfigurationDao<?> declaring
				&& declaring.isDeclaredInConfiguration(code);
	}

	/**
	 * Resolves a data source by code through the endpoint DAO.
	 *
	 * @param code The data source code.
	 * @return The matching data source, or {@code null} when there is none.
	 */
	public ProjectEndpointType findDataSource(String code) {
		return this.endpointsDao.findByCode(code);
	}

	/**
	 * The data sources of one project, read through the endpoint DAO so the
	 * declared ones are listed beside the stored ones.
	 *
	 * @param parentProjectCode The project code.
	 * @return The data sources of that project.
	 */
	public List<ProjectEndpointType> findDataSourcesByProject(String parentProjectCode) {
		return this.endpointsDao.findListByPredicate((x) -> {
			return parentProjectCode != null && parentProjectCode.equals(x.getParentProjectCode());
		});
	}

	/**
	 * Gets the component type of the system.
	 *
	 * @return The component type.
	 */
	@Override
	public SystemComponentType getComponentType() {
		return SystemComponentType.APPLICATION_COMPONENT;
	}

	/**
	 * Accepts a message envelope, currently not implemented.
	 *
	 * @param t The message envelope.
	 */
	@Override
	public void accept(GMessageEnvelope t) {
		throw new MethodNotFoundException(
				"The call of accept(..) on class " + getClass().getName() + " has not been properly implemented");
	}

	/**
	 * Gets the list of accepted payload types.
	 *
	 * @return A list of string-based payload types.
	 */
	@Override
	public List<String> getAcceptedPayloadTypes() {
		return List.of();
	}

	/**
	 * Gets the messaging system ID.
	 *
	 * @return The messaging system ID.
	 */
	@Override
	public String getMessagingSystemId() {
		return "Content.Handler." + getHandledSystemType().getCode();
	}

	/**
	 * Determines whether every payload type is accepted.
	 *
	 * @return false, implying selective payload acceptance.
	 */
	@Override
	public boolean isAcceptEveryPayloadType() {
		return false;
	}

	/**
	 * Streams content based on a document reference.
	 * 
	 * @param reference The document reference.
	 * @param cache     A cache of objects.
	 *
	 * @return An InputStream for the document content.
	 * @throws GeboContentHandlerSystemException If an error occurs during
	 *                                           streaming.
	 * @throws IOException                       If an IO exception occurs.
	 */
	@Override
	public TypedInputStream streamContent(StreamingPurpose streamingPurpose, GDocumentReference reference,
			Map<String, Object> cache) throws GeboContentHandlerSystemException, IOException {
		InputStream is = null;
		if (reference.getNestedInArchive() != null && reference.getNestedInArchive()) {
			final ZipFile zipFile = new ZipFile(reference.getAbsoluteArchivePath());
			ZipEntry entry = zipFile.getEntry(reference.getArchiveInternalPath());
			BufferedInputStream bis = new BufferedInputStream(zipFile.getInputStream(entry)) {
				final ZipFile zip = zipFile;

				public void close() throws IOException {
					try {
						super.close();
					} catch (Throwable th) {
					}
					try {
						zip.close();
					} catch (Throwable th) {
					}
				};
			};
			is = zipFile.getInputStream(entry);
		} else if (reference.getArtificiallyGeneratedContent() != null
				&& reference.getArtificiallyGeneratedContent().trim().length() > 0) {
			is = new ByteArrayInputStream(reference.getArtificiallyGeneratedContent().getBytes());
		} else if (reference.getAbsolutePath() != null) {
			Path path = Path.of(reference.getAbsolutePath());
			is = Files.newInputStream(path, StandardOpenOption.READ);
		} else
			return null;
		return TypedInputStream.of(is, reference.getContentType(), reference.getExtension());
	}

	/**
	 * Gets module use information for the current system.
	 *
	 * @return A list of module use info.
	 */
	@Override
	public List<GModuleUseInfo> getModuleUseInfo() {
		List<GModuleUseInfo> modules = new ArrayList<GModuleUseInfo>();
		List<SystemIntegrationType> configs = getConfigurations();
		GContentManagementSystemType type = getHandledSystemType();
		GModuleUseInfo baseinfo = new GModuleUseInfo();
		baseinfo.setModuleId(getMessagingModuleId());
		baseinfo.setHandlerId(type.getCode());
		baseinfo.setInfoType(MInfoType.EXISTENCE);
		baseinfo.setModuleType(ModuleType.CONTENT);
		baseinfo.setUsed(false);
		List<ProjectEndpointType> cfgs = endpointsDao.getConfigurations();
		baseinfo.setUsed(cfgs.size() > 0);
		modules.add(baseinfo);
		TreeMap<String, GModuleUseInfo> uses = new TreeMap<String, GModuleUseInfo>();
		for (ProjectEndpointType projectEndpointType : cfgs) {
			try {
				SystemIntegrationType system = getSystem(projectEndpointType);
				String typeCode = system.getContentManagementSystemType();
				if (!uses.containsKey(typeCode)) {
					GModuleUseInfo thisInfo = new GModuleUseInfo(baseinfo);
					thisInfo.setSpecsCode(typeCode);
					uses.put(typeCode, thisInfo);
					modules.add(thisInfo);
				}
				GModuleUseInfo entry = uses.get(typeCode);
				entry.setConfigNumbers(entry.getConfigNumbers() + 1);
				entry.setUsed(true);
				entry.setInfoType(MInfoType.SETUP);
			} catch (GeboContentHandlerSystemException e) {
				LOGGER.error("Exception in module use stats", e);
			}
		}
		return modules;
	}

	/**
	 * Reports this content handler's <b>data sources</b> for the compliance
	 * register: one input endpoint per configured project endpoint, the point at
	 * which documents enter the installation.
	 *
	 * <p>
	 * The same two DAOs {@link #getModuleUseInfo()} already walks supply the data -
	 * {@code endpointsDao.getConfigurations()} for the configured endpoints and
	 * {@link #getSystem(GProjectEndpoint)} for the system each hangs off - so this
	 * is the base-class implementation shared by every content handler
	 * (git, filesystem, uploads, sharepoint, confluence, jira, aws-s3,
	 * googledrive, mcp-client, integration, userspace, webdav) at once.
	 * </p>
	 *
	 * <p>
	 * The locator is built from the system's {@code baseUri} and the endpoint code
	 * through {@link DataEndpoint#setEndpoint(String)}, so any credential embedded
	 * in the URI is stripped before it is stored. Locality is only asserted when
	 * it can be established from the locator - a corporate source over a real DNS
	 * name is left undetermined rather than guessed. Every source is marked as
	 * carrying personal data: ingested documents are in scope for the record of
	 * processing activities regardless of the connector.
	 * </p>
	 */
	@Override
	public GDataFlowMetaInfos getDataFlowMetaInfos() {
		List<ProjectEndpointType> endpoints = endpointsDao.getConfigurations();
		if (endpoints == null || endpoints.isEmpty()) {
			// A handler with no configured endpoint is not a data source yet; keep
			// it out of the register rather than showing an empty connector.
			return null;
		}
		GDataFlowMetaInfos flow = new GDataFlowMetaInfos();
		flow.setComponent(new GeboComponentInfo(getMessagingModuleId(), getMessagingSystemId()));
		// named for the reader by the system type this handler serves
		flow.setDescription(getHandledSystemType() != null ? getHandledSystemType().getDescription() : null);
		String product = getHandledSystemType() != null ? getHandledSystemType().getCode() : "content source";
		// projects and knowledge bases already looked up for this report, by code
		final Map<String, Object> hierarchy = new HashMap<String, Object>();
		for (ProjectEndpointType endpoint : endpoints) {
			if (endpoint == null || endpoint.getCode() == null) {
				continue;
			}
			String baseUri = null;
			SystemIntegrationType system = null;
			try {
				system = getSystem(endpoint);
				if (system != null) {
					baseUri = system.getBaseUri();
				}
			} catch (GeboContentHandlerSystemException e) {
				LOGGER.error("Exception building data-flow source endpoint for " + endpoint.getCode(), e);
			}
			DataEndpoint source = new DataEndpoint();
			source.setId("source-" + endpoint.getCode());
			source.setDescription(endpoint.getDescription() != null ? endpoint.getDescription() : endpoint.getCode());
			source.setProduct(product);
			// baseUri may be null for connectors that carry no single address
			// (e.g. uploads); the endpoint code alone still identifies the source.
			source.setEndpoint(baseUri != null ? baseUri : product + ":" + endpoint.getCode());
			source.setInput(true);
			source.setTypes(new ArrayList<MetaEndpointType>(List.of(MetaEndpointType.DOCUMENTS)));
			// Personal-data status is the data controller's classification of this
			// source, not an assumption; downstream flows inherit it by propagation.
			source.setPersonalData(Boolean.TRUE.equals(endpoint.getPersonalData()));
			source.setLocality(DataEndpointLocality.hintFromLocator(source.getEndpoint()));
			flow.getDataEndpoints().add(source);
			addWorkflowLinks(flow, source, endpoint);
			addLiveSearchLinks(flow, source, system);
			source.setAccess(dataSourceAccess(endpoint, source, hierarchy));
		}
		return flow.getDataEndpoints().isEmpty() ? null : flow;
	}

	/**
	 * Who may reach the documents of a data source, as the platform checks it:
	 * retrieving them in chat and search is granted by its knowledge base, browsing
	 * them by its project (both a READ, {@code filterCanDoAction}), and in the ACL
	 * model each document by the ACL entries it carries, which the data source sets
	 * on the root folder of what it ingests.
	 *
	 * @param endpoint  the data source
	 * @param source    its register endpoint
	 * @param hierarchy projects and knowledge bases already looked up, by code
	 * @return the access rules, never null
	 */
	private List<DataEndpointAccess> dataSourceAccess(ProjectEndpointType endpoint, DataEndpoint source,
			Map<String, Object> hierarchy) {
		final List<DataEndpointAccess> rules = new ArrayList<DataEndpointAccess>();
		final GProject project = (GProject) lookup(hierarchy, "project:" + endpoint.getParentProjectCode(),
				() -> knowledgeBaseHierarchyLookupService.findProjectByCode(endpoint.getParentProjectCode()));
		final String kbCode = project != null ? project.getRootKnowledgeBaseCode() : null;
		final GKnowledgeBase knowledgeBase = (GKnowledgeBase) lookup(hierarchy, "kb:" + kbCode,
				() -> knowledgeBaseHierarchyLookupService.findKnowledgeBaseByCode(kbCode));
		if (knowledgeBase != null) {
			rules.add(DataEndpointAccess
					.of(knowledgeBase, "Knowledge base '" + nameOf(knowledgeBase.getDescription(), kbCode) + "'",
							"Retrieving its documents in chat and search", DataEndpointAccess.Mechanism.CONTENT)
					.withAclAliases(knowledgeBase.getAclAliases()));
		}
		if (project != null) {
			rules.add(DataEndpointAccess
					.of(project, "Project '" + nameOf(project.getDescription(), project.getCode()) + "'",
							"Browsing its documents", DataEndpointAccess.Mechanism.CONTENT)
					.withAclAliases(project.getAclAliases()));
		}
		final DataEndpointAccess documents = new DataEndpointAccess();
		documents.setGrantedBy("Data source '" + source.getDescription() + "'");
		documents.setScope("Retrieving each of its documents");
		documents.setMechanism(DataEndpointAccess.Mechanism.ACL_ONLY);
		documents.setNote("Set on the root folder of what it ingests; a connector can set its own entries "
				+ "on the folders it reads from the source system.");
		documents.withAclAliases(endpoint.getAclAliases());
		rules.add(documents);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Data source " + endpoint.getCode() + " access: knowledge base=" + kbCode + " found="
					+ (knowledgeBase != null) + " project=" + endpoint.getParentProjectCode() + " found="
					+ (project != null) + " document ACL aliases="
					+ (endpoint.getAclAliases() != null ? endpoint.getAclAliases().size() : 0));
		}
		return rules;
	}

	/** A lookup throwing the platform's persistence exception. */
	private static interface HierarchyLookup {
		Object find() throws GeboPersistenceException;
	}

	/** A project or knowledge base, looked up once per report; null when missing or unreadable. */
	private Object lookup(Map<String, Object> hierarchy, String key, HierarchyLookup lookup) {
		if (knowledgeBaseHierarchyLookupService == null || key.endsWith(":null")) {
			return null;
		}
		if (hierarchy.containsKey(key)) {
			return hierarchy.get(key);
		}
		Object found = null;
		try {
			found = lookup.find();
		} catch (GeboPersistenceException | RuntimeException e) {
			LOGGER.error("Cannot read " + key + " for the access of a data-flow source", e);
		}
		hierarchy.put(key, found);
		return found;
	}

	private static String nameOf(String description, String code) {
		return description != null && !description.isBlank() ? description : code;
	}

	/**
	 * Connects this data source to the pipeline components it actually flows
	 * through, using the live workflow structure rather than a fixed assumption.
	 *
	 * <p>
	 * The STANDARD/INGESTION workflow ({@code GStandardWorkflowStep}) routes
	 * {@code DOCUMENT_DISCOVERY -> REGISTRATION -> TOKENIZATION -> {EMBEDDING, GRAPHEXTRACTION,
	 * FULLTEXT_INDEXING}}, and which of the optional steps are on is decided per
	 * data source by {@code IWorkflowStepEnabledHandler}. {@code IWorkflowStatusHandler.getWorkflowStructure(...)}
	 * returns exactly that resolved tree for this source's {@link WorkflowContext},
	 * so the edges drawn here are the ones this endpoint is really wired to - not
	 * every step the platform could run.
	 * </p>
	 *
	 * <p>
	 * Each workflow step maps to a messaging component
	 * ({@code GStandardWorkflowStep.getTargetComponent()}); the destination
	 * endpoints are the ones those components publish into the same register
	 * (the tokenizer's chunk cache, the vectorizator's vector store, the
	 * full-text index). A downstream edge is emitted only when that component is
	 * actually running on this node ({@code messageBroker.checkReceivingComponentPresent}),
	 * so an enabled-but-undeployed step does not draw an edge to a store that
	 * is not there.
	 * </p>
	 */
	private void addWorkflowLinks(GDataFlowMetaInfos flow, DataEndpoint source, ProjectEndpointType endpoint) {
		IWorkflowStatusHandlerRepositoryPattern workflowStatusHandlerRepositoryPattern = workflowStatusHandlerRepositoryProvider != null
				? workflowStatusHandlerRepositoryProvider.getIfAvailable()
				: null;
		if (workflowStatusHandlerRepositoryPattern == null) {
			return;
		}
		WorkflowContext context = buildWorkflowContext(endpoint);
		if (context == null) {
			return;
		}
		List<IWorkflowStatusHandler> handlers = workflowStatusHandlerRepositoryPattern
				.findByWorkflowsTypeAndWorkflowId(GWorkflowType.STANDARD, GStandardWorkflow.INGESTION.name());
		if (handlers == null || handlers.isEmpty()) {
			return;
		}
		ComputedWorkflowStructure structure;
		try {
			structure = handlers.get(0).getWorkflowStructure(GWorkflowType.STANDARD.name(),
					GStandardWorkflow.INGESTION.name(), context);
		} catch (RuntimeException e) {
			LOGGER.error("Exception computing workflow structure for data-flow links of " + endpoint.getCode(), e);
			return;
		}
		if (structure == null || structure.getRootStep() == null) {
			return;
		}
		Set<String> enabledSteps = new HashSet<String>();
		collectEnabledSteps(structure.getRootStep(), enabledSteps);

		// TOKENIZATION is the mandatory first processing step; connecting the source
		// to it is what turns a floating data-source node into the head of a flow.
		// The target component comes from GStandardWorkflowStep itself - the same
		// enum the router uses to route the real message traffic - so this view and
		// the runtime pipeline can never disagree on where a step runs.
		GMessagingComponentRef tokenizer = GStandardWorkflowStep.TOKENIZATION.getTargetComponent();
		if (!enabledSteps.contains(GStandardWorkflowStep.TOKENIZATION.name()) || !messageBroker
				.checkReceivingComponentPresent(tokenizer.getModuleId(), tokenizer.getComponentId())) {
			return;
		}
		String chunkEndpointId = crossRef(tokenizer, GStandardDataFlowEndpoints.CHUNK_CACHE);
		DataTransformationMetaInfo ingestEngine = DataTransformationMetaInfo.of("ingest-" + endpoint.getCode(),
				"Document ingestion and chunking", List.of(MetaEndpointType.DOCUMENTS), List.of(MetaEndpointType.CHUNK));
		flow.getEngines().add(ingestEngine);
		flow.getTransformations().add(DataTransformationInfo.of("ingest-flow-" + endpoint.getCode(),
				"Documents from '" + source.getDescription() + "' are ingested and chunked", ingestEngine,
				flow.qualifiedId(source.getId()), chunkEndpointId));

		// Optional downstream steps: one edge from the chunk cache to each enabled,
		// deployed indexing store. Only the store's endpoint id is a local
		// convention here; the component that owns it is taken from the workflow
		// step's own target, not restated.
		addDownstreamLink(flow, endpoint, enabledSteps, chunkEndpointId, GStandardWorkflowStep.EMBEDDING,
				GStandardDataFlowEndpoints.VECTOR_STORE, MetaEndpointType.VECTORIAL_DATABASE, "Embedding / semantic indexing");
		addDownstreamLink(flow, endpoint, enabledSteps, chunkEndpointId, GStandardWorkflowStep.FULLTEXT_INDEXING,
				GStandardDataFlowEndpoints.FULLTEXT_INDEX, MetaEndpointType.FULLTEXT_INDEX, "Full-text indexing");
		addDownstreamLink(flow, endpoint, enabledSteps, chunkEndpointId, GStandardWorkflowStep.GRAPHEXTRACTION,
				GStandardDataFlowEndpoints.KNOWLEDGE_GRAPH, MetaEndpointType.GRAPH_DATABASE, "Knowledge-graph extraction");
	}

	/**
	 * Links a data source to the live search of its system: a search service searching
	 * the system the data source is defined on (the remote-filesystem searches search the
	 * systems their content handler is configured with) returns the content the data
	 * source ingests, so a data source flagged as holding personal data makes that search
	 * source hold them as well. Linked only when someone can search the system
	 * ({@link SearchSources#searchable}), as the search sources component reports it.
	 */
	private void addLiveSearchLinks(GDataFlowMetaInfos flow, DataEndpoint source, SystemIntegrationType system) {
		if (system == null || system.getCode() == null || searchServicesProvider == null) {
			return;
		}
		final ISearchServiceRepositoryPattern searchServices = searchServicesProvider.getIfAvailable();
		if (searchServices == null) {
			return;
		}
		final String systemType = getHandledSystemType() != null ? getHandledSystemType().getCode() : null;
		for (ISearchService service : SearchSources.searchable(searchServices)) {
			for (SearchableSystemMetaData searched : SearchSources.systems(service)) {
				if (!(searched.getSystemConfigurationReference() instanceof GContentManagementSystem configured)
						|| !system.getCode().equals(configured.getCode()) || systemType == null
						|| !systemType.equals(configured.getContentManagementSystemType())) {
					continue;
				}
				final String searchSource = GStandardDataFlowEndpoints.searchSourceRef(service.getId(),
						SearchSources.systemCode(searched));
				DataTransformationMetaInfo engine = DataTransformationMetaInfo.of(
						"live-search-" + service.getId() + "-" + source.getId(), "Live search of the system",
						List.of(MetaEndpointType.DOCUMENTS), List.of(MetaEndpointType.DOCUMENTS));
				flow.getEngines().add(engine);
				flow.getTransformations().add(DataTransformationInfo.of(
						"live-search-flow-" + service.getId() + "-" + source.getId(),
						"The content of '" + source.getDescription() + "' is also searched live by " + service.getId(),
						engine, flow.qualifiedId(source.getId()), searchSource));
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Data source:" + source.getId() + " on system:" + system.getCode()
							+ " is searched live by:" + service.getId());
				}
			}
		}
	}

	private void addDownstreamLink(GDataFlowMetaInfos flow, ProjectEndpointType endpoint, Set<String> enabledSteps,
			String chunkEndpointId, GStandardWorkflowStep step, String endpointLocalId, MetaEndpointType producedType,
			String description) {
		GMessagingComponentRef target = step.getTargetComponent();
		if (!enabledSteps.contains(step.name())
				|| !messageBroker.checkReceivingComponentPresent(target.getModuleId(), target.getComponentId())) {
			return;
		}
		DataTransformationMetaInfo engine = DataTransformationMetaInfo.of(step.name().toLowerCase() + "-" + endpoint.getCode(),
				description, List.of(MetaEndpointType.CHUNK), List.of(producedType));
		flow.getEngines().add(engine);
		flow.getTransformations().add(DataTransformationInfo.of(step.name().toLowerCase() + "-flow-" + endpoint.getCode(),
				description + " of '" + endpoint.getCode() + "'", engine, chunkEndpointId,
				crossRef(target, endpointLocalId)));
	}

	/**
	 * Qualified id of an endpoint owned by the component a workflow step targets.
	 * The component identity comes from {@code GStandardWorkflowStep}; only the
	 * endpoint's local id is supplied by the caller.
	 */
	private String crossRef(GMessagingComponentRef component, String endpointLocalId) {
		return GDataFlowMetaInfos.qualifiedId(new GeboComponentInfo(component.getModuleId(), component.getComponentId()),
				endpointLocalId);
	}

	private void collectEnabledSteps(ComputedWorkflowItem item, Set<String> out) {
		if (item == null) {
			return;
		}
		if (item.isEnabledStep() && item.getWorkflowStepId() != null) {
			out.add(item.getWorkflowStepId().toUpperCase());
		}
		if (item.getChilds() != null) {
			for (ComputedWorkflowItem child : item.getChilds()) {
				collectEnabledSteps(child, out);
			}
		}
	}

	private WorkflowContext buildWorkflowContext(ProjectEndpointType endpoint) {
		try {
			String projectCode = endpoint.getParentProjectCode();
			if (projectCode == null) {
				return null;
			}
			GProject project = knowledgeBaseHierarchyLookupService.findProjectByCode(projectCode);
			String knowledgeBaseCode = project != null ? project.getRootKnowledgeBaseCode() : null;
			if (knowledgeBaseCode == null) {
				return null;
			}
			return new WorkflowContext(knowledgeBaseCode, projectCode, GObjectRef.of(endpoint));
		} catch (GeboPersistenceException e) {
			LOGGER.error("Exception building workflow context for " + endpoint.getCode(), e);
			return null;
		}
	}

	/**
	 * Modifies a virtual file system object as a child under a specified root
	 * folder.
	 *
	 * @param root                    The root folder.
	 * @param virtualFileSystemObject The virtual file system object.
	 */
	public void modifyAsChild(GVirtualFolder root, GAbstractVirtualFilesystemObject virtualFileSystemObject) {
		virtualFileSystemObject.setParentVirtualFolderCode(root.getCode());
		virtualFileSystemObject.setRelativePath(root.getRelativePath() + "/" + virtualFileSystemObject.getName());
		if (virtualFileSystemObject.getParentProjectCode() == null) {
			virtualFileSystemObject.setParentProjectCode(root.getParentProjectCode());
		}
		if (virtualFileSystemObject.getRootKnowledgebaseCode() == null) {
			virtualFileSystemObject.setRootKnowledgebaseCode(root.getRootKnowledgebaseCode());
		}
		if (virtualFileSystemObject.getProjectEndpointReference() == null) {
			virtualFileSystemObject.setProjectEndpointReference(root.getProjectEndpointReference());
		}
	}

	/**
	 * Check if items have been updated or deleted.
	 *
	 * @param endpoint      The project endpoint.
	 * @param itemsToCheck  The items to check.
	 * @param errorConsumer The error consumer.
	 * @return A stream of items to be checked.
	 * @throws GeboContentHandlerSystemException If an error occurs during the
	 *                                           check.
	 */
	@Override
	public Stream<GAbstractVirtualFilesystemObject> checkUpdatedOrDeleted(ProjectEndpointType endpoint,
			Stream<GAbstractVirtualFilesystemObject> itemsToCheck, IGContentsAccessErrorConsumer errorConsumer)
			throws GeboContentHandlerSystemException {

		return itemsToCheck.map(x -> {
			if (x.getAbsolutePath() != null && (x.getNestedInArchive() == null || !x.getNestedInArchive())) {
				Path path = Path.of(x.getAbsolutePath());
				if (Files.exists(path)) {
					x.setDeleted(false);
					try {
						FileTime mtime = Files.getLastModifiedTime(path);
						x.setModificationDate(Date.from(mtime.toInstant()));
						if (x instanceof GDocumentReference) {
							GDocumentReference r = (GDocumentReference) x;
							r.setFileSize(Files.size(path));
						}
					} catch (Throwable e) {
					}
				} else {
					x.setDeleted(true);
					x.setModificationDate(new Date());
				}
			}
			return x;
		});
	}

	/**
	 * Reads a document based on its reference.
	 *
	 * @param reference The document reference.
	 * @param cache     A cache for storing state.
	 * @return A GeboDocument object.
	 * @throws GeboContentHandlerSystemException If an error occurs during reading.
	 * @throws IOException                       If an IO exception occurs.
	 * @throws GeboIngestionException            If an ingestion error occurs.
	 */
	@Override
	public GeboDocument readDocument(GDocumentReference reference, Map<String, Object> cache)
			throws GeboContentHandlerSystemException, IOException, GeboIngestionException {
		if (ingestionHandler.isHandled(reference)) {
			TypedInputStream stream = streamContent(StreamingPurpose.SERVING, reference, cache);
			if (stream == null || stream.getInputStream() == null)
				return null;
			return ingestionHandler.handleDocument(reference, stream != null ? stream.getInputStream() : null);
		}
		return null;
	}
}