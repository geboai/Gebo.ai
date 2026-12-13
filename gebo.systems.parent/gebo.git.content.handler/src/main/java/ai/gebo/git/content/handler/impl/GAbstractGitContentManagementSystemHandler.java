/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.git.content.handler.impl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.Repository;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.architecture.buildsystems.abstraction.layer.IGBuildSystemHandlerRepositoryPattern;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.git.content.handler.GGitContentManagementSystem;
import ai.gebo.git.content.handler.GGitProjectEndpoint;
import ai.gebo.git.content.handler.IGBaseGitContentManagementSystemHandler;
import ai.gebo.git.support.GitRepositorySync;
import ai.gebo.git.support.GitSyncResult;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.systems.GBuildSystem;
import ai.gebo.model.GUserMessage;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.systems.abstraction.layer.GAbstractContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemConfigurationDao;
import ai.gebo.systems.abstraction.layer.IGContentsAccessErrorConsumer;
import ai.gebo.systems.abstraction.layer.IGLocalPersistentFolderDiscoveryService;
import ai.gebo.systems.abstraction.layer.IGProjectEndpointRuntimeConfigurationDao;
import ai.gebo.systems.abstraction.layer.NoContentConsumingSessionParam;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError.ContentsAccessedObjectType;

/**
 * AI generated comments
 * 
 * Abstract class for Git content management system handlers that provides
 * implementation for interacting with Git repositories through JGit.
 * 
 * @param <SystemIntegrationConfigType> Type of Git content management system
 *                                      configuration
 * @param <EndpointConfigType>          Type of Git project endpoint
 *                                      configuration
 */
public abstract class GAbstractGitContentManagementSystemHandler<SystemIntegrationConfigType extends GGitContentManagementSystem, EndpointConfigType extends GGitProjectEndpoint>
		extends GAbstractContentManagementSystemHandler<SystemIntegrationConfigType, EndpointConfigType,NoContentConsumingSessionParam>
		implements IGBaseGitContentManagementSystemHandler<SystemIntegrationConfigType, EndpointConfigType> {
	/** Service for accessing secrets, primarily for repository credentials */
	IGeboSecretsAccessService secretsAccessService = null;

	/**
	 * Constructor for the Git content management system handler.
	 * 
	 * @param buildSystemHandlerRepository          Repository pattern for build
	 *                                              system handlers
	 * @param contentHandler                        Factory for document references
	 * @param configurationsDao                     DAO for content management
	 *                                              system configurations
	 * @param endpointsDao                          DAO for project endpoint runtime
	 *                                              configurations
	 * @param secretsAccessService                  Service for accessing secrets
	 * @param localPersistentFolderDiscoveryService Service for discovering local
	 *                                              persistent folders
	 * @param persistentObjectManager               Manager for persistent objects
	 * @param messageBroker                         Broker for messages
	 * @param ingestionHandler                      Handler for document reference
	 *                                              ingestion
	 */
	public GAbstractGitContentManagementSystemHandler(
			IGBuildSystemHandlerRepositoryPattern buildSystemHandlerRepository,
			IGDocumentReferenceFactory contentHandler,
			IGContentManagementSystemConfigurationDao<SystemIntegrationConfigType> configurationsDao,
			IGProjectEndpointRuntimeConfigurationDao<EndpointConfigType> endpointsDao,
			IGeboSecretsAccessService secretsAccessService,
			IGLocalPersistentFolderDiscoveryService localPersistentFolderDiscoveryService,
			IGPersistentObjectManager persistentObjectManager, IGMessageBroker messageBroker,
			IGDocumentReferenceIngestionHandler ingestionHandler) {
		super(buildSystemHandlerRepository, contentHandler, configurationsDao, endpointsDao,
				localPersistentFolderDiscoveryService, persistentObjectManager, messageBroker, ingestionHandler);
		this.secretsAccessService = secretsAccessService;

	}

	/**
	 * Implements the content consumption process for Git repositories: the local
	 * copy of the data source's branch (a shallow copy, the last commit only) is
	 * cloned or brought to the remote branch, a force push and a changed remote
	 * or branch included, then its files are consumed. With alwaysClone the copy
	 * is deleted first, so it is cloned again at every run.
	 * 
	 * @param contentManagementConfig Configuration for the content management
	 *                                system
	 * @param buildSystems            List of build systems
	 * @param endpoint                Endpoint configuration for the Git repository
	 * @param consumer                Consumer for the repository content
	 * @param messagesConsumer        Consumer for user messages
	 * @param errorConsumer           Consumer for content access errors
	 * @throws GeboContentHandlerSystemException If there's an error in handling the
	 *                                           content
	 */
	@Override
	protected void consumeImplementation(SystemIntegrationConfigType contentManagementConfig,
			List<GBuildSystem> buildSystems, EndpointConfigType endpoint,NoContentConsumingSessionParam param, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer)
			throws GeboContentHandlerSystemException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin extract(rootItem,contentManagementConfig,buildSystems,endpoint)");
		}
		try {
			GVirtualFolder rootItem = createRootItem(contentManagementConfig, endpoint);
			consumer.accept(rootItem);
			GitAccess access = GitAccess.of(contentManagementConfig, endpoint, secretsAccessService);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Remote repository handling: " + endpoint.getRepositoryUri() + " branch "
						+ endpoint.getBranch() + (access.isPublicAccess() ? " public" : " with credentials"));
			}
			String localFolder = localFolderDiscoveryService.getLocalPersistentFolder(contentManagementConfig,
					endpoint);
			File folder2analyze = new File(localFolder);
			GitSyncResult synced;
			// nobody else changes the copy meanwhile (deleting and bringing it up to date)
			ReentrantLock copyLock = GitRepositorySync.lockOf(folder2analyze);
			copyLock.lock();
			try {
				if (Boolean.TRUE.equals(endpoint.getAlwaysClone()) && folder2analyze.exists()) {
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("alwaysClone: deleting the local copy " + folder2analyze);
					}
					GitRepositorySync.deleteRecursively(folder2analyze.toPath());
				}
				boolean hadCopy = GitRepositorySync.isGitRepository(folder2analyze);
				messagesConsumer.accept(GUserMessage.infoMessage(
						hadCopy ? "Try to update the local git repo " : "Try to clone in local git repo ",
						(hadCopy ? "Try to bring the local git repo up to date with the remote address:"
								: "Try to clone in local git repo with remote address:") + endpoint.getRepositoryUri()));
				synced = GitRepositorySync.sync(access.remote(endpoint), folder2analyze);
			} finally {
				copyLock.unlock();
			}
			messagesConsumer.accept(GUserMessage.successMessage(
					synced.cloned() ? "Cloned git repo with success " : "Updated local git repo with success ",
					(synced.cloned() ? "Cloned git repo with success with remote address:"
							: "Updated the local git repo with success with remote address:")
							+ endpoint.getRepositoryUri() + ", branch " + synced.branch() + " at commit "
							+ synced.headCommit()));
			if (folder2analyze.exists() && folder2analyze.isDirectory()) {
				try (Git git = Git.open(folder2analyze)) {
					consumeGitMetaInformations(git, consumer);
				}
				super.consume(rootItem, contentManagementConfig, buildSystems, endpoint,
						Path.of(folder2analyze.getAbsolutePath()), (Path) -> {
							return !(Files.exists(Path, LinkOption.NOFOLLOW_LINKS)
									&& Path.getFileName().toString().equalsIgnoreCase(".git"));
						}, consumer, messagesConsumer, errorConsumer);
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("End extract(rootItem,contentManagementConfig,buildSystems,endpoint)");
				}
			} else {
				throw new GeboContentHandlerSystemException(
						"The repository " + endpoint.getRepositoryUri() + " does not exist or is not a directory");
			}
		} catch (Throwable th) {
			LOGGER.error("Exception in extract(..)", th);
			errorConsumer.accept(ContentsAccessError.of(th, ContentsAccessedObjectType.FOLDER, getId()));
			throw new GeboContentHandlerSystemException("exception in extract(.....)", th);
		}
	}

	/**
	 * Recursively removes a file or directory.
	 * 
	 * @param file File or directory to remove
	 * @throws GeboContentHandlerSystemException If the file or directory cannot be
	 *                                           deleted
	 */
	protected void removeRecursively(File file) throws GeboContentHandlerSystemException {
		if (file.isDirectory()) {
			File files[] = file.listFiles();
			for (int i = 0; i < files.length; i++) {
				File _file = files[i];
				removeRecursively(_file);
			}
			if (!file.delete()) {
				throw new GeboContentHandlerSystemException("Cannot delete " + file.getAbsolutePath());
			}
		} else {
			if (!file.delete()) {
				throw new GeboContentHandlerSystemException("Cannot delete " + file.getAbsolutePath());
			}
		}
	}

	/**
	 * Consumes Git meta information from the repository. Currently a placeholder
	 * for future implementation.
	 * 
	 * @param git      Git object representing the repository
	 * @param consumer Consumer for the content
	 */
	protected void consumeGitMetaInformations(Git git, IGContentConsumer consumer) {
		Repository repository = git.getRepository();
		// Empty implementation, likely to be extended in subclasses
	}

	@Override
	public boolean isContentsOnLocalFilesystem() {

		return true;
	}

}