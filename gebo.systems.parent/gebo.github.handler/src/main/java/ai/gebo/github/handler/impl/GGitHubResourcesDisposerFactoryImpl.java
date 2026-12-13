/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.IGGitHubContentManagementSystemHandler;
import ai.gebo.github.handler.repositories.GitHubProjectEndpointRepository;
import ai.gebo.systems.abstraction.layer.GAbstractResourcesDisposerFactory;
import ai.gebo.systems.abstraction.layer.IGLocalPersistentFolderDiscoveryService;

/**
 * Disposes what a deleted GitHub data source leaves: its jobs, the ingestion
 * acknowledgements of its contents and the data source itself. The data source's
 * documents and stores are erased by the other receivers of the deletion; the
 * local git copies of its repositories' sources, kept in its own folder, are
 * deleted here.
 */
@Component
@Scope("singleton")
public class GGitHubResourcesDisposerFactoryImpl extends GAbstractResourcesDisposerFactory<GGitHubProjectEndpoint> {

	public GGitHubResourcesDisposerFactoryImpl(IGLocalPersistentFolderDiscoveryService persistenceFolderDiscoverer,
			IGGitHubContentManagementSystemHandler moduleHandler, GitHubProjectEndpointRepository endpointRepository, JobStatusRepository jobStatusRepo,
			IGPersistentObjectManager persistentObjectManager) {
		super(persistenceFolderDiscoverer, moduleHandler, endpointRepository, jobStatusRepo, persistentObjectManager);
	}

	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.GITHUB_MODULE;
	}

	@Override
	protected boolean isCanBeDisposedResources(GGitHubProjectEndpoint endpoint) {
		// the local git copies of the repositories' sources
		return true;
	}

	@Override
	protected void disposeResources(GGitHubProjectEndpoint endpoint, String contentManagementSystemCode) {
		super.disposeFileSystem(endpoint, contentManagementSystemCode);
	}
}
