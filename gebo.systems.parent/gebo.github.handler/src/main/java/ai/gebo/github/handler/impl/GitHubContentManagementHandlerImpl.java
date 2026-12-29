/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystemType;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.IGGitHubContentManagementSystemHandler;
import ai.gebo.github.handler.IGGitHubVirtualFilesystemConsumingService;
import ai.gebo.github.handler.GitHubResourceReference;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.IGLocalPersistentFolderDiscoveryService;
import ai.gebo.github.handler.controllers.GitHubSystemsController;

/**
 * The GitHub content handler.
 */
public class GitHubContentManagementHandlerImpl extends
		GAbstractRemoteVirtualFilesystemContentManagementSystemHandler<GGitHubSystem, GGitHubProjectEndpoint, GitHubResourceReference, IGGitHubVirtualFilesystemConsumingService>
		implements IGGitHubContentManagementSystemHandler {
	public static final String GITHUB = "GITHUB";
	private static final GContentManagementSystemType systemType = new GContentManagementSystemType();
	static {
		systemType.setCode(GITHUB);
		systemType.setDescription("GitHub and GitHub Enterprise Server repositories");
	}

	public GitHubContentManagementHandlerImpl(IGDocumentReferenceFactory contentHandler, GitHubSystemsConfigurationDao systemsDao,
			GitHubProjectEndpointConfigurationDao endpointsDao,
			IGLocalPersistentFolderDiscoveryService localFolderDiscoveryService,
			IGPersistentObjectManager persistentObjectManager, IGMessageBroker messageBroker,
			IGGitHubVirtualFilesystemConsumingService consumingService,
			IGDocumentReferenceIngestionHandler ingestionHandler) {
		super(contentHandler, systemsDao, endpointsDao, localFolderDiscoveryService,
				persistentObjectManager, messageBroker, consumingService, ingestionHandler);
	}

	@Override
	public GContentManagementSystemType getHandledSystemType() {
		return systemType;
	}

	/** The request of the fast setup of a system of this type: what an agent may propose of it is marked there. */
	@Override
	public Class<?> getFastSetupRequestType() {
		return GitHubSystemsController.FastGitHubSystemInsertRequest.class;
	}

	@Override
	public GGitHubProjectEndpoint findProjectEndPoint(String systemCode, String projectEndpointCode)
			throws GeboContentHandlerSystemException {
		return endpointsDao.findByCode(projectEndpointCode);
	}

	@Override
	public boolean isManagedEndpoint(GProjectEndpoint endpoint) {
		return endpoint instanceof GGitHubProjectEndpoint;
	}

	@Override
	public GGitHubSystem getSystem(GGitHubProjectEndpoint projectEndPoint) throws GeboContentHandlerSystemException {
		return configurationsDao.findByCode(projectEndPoint.getGithubSystemCode());
	}

	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.GITHUB_MODULE;
	}
}
