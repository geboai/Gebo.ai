/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.architecture.buildsystems.abstraction.layer.IGBuildSystemHandlerRepositoryPattern;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.github.handler.IGGitHubAccessTokenProvider;
import ai.gebo.github.handler.IGGitHubContentManagementSystemHandler;
import ai.gebo.github.handler.IGGitHubVirtualFilesystemConsumingService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.systems.abstraction.layer.IGLocalPersistentFolderDiscoveryService;

/**
 * The default GitHub consuming service and handler, replaceable by beans of
 * the same interfaces.
 */
@Configuration
public class GGitHubDefaultBeansConfig {
	@Bean
	@ConditionalOnMissingBean(IGGitHubVirtualFilesystemConsumingService.class)
	public IGGitHubVirtualFilesystemConsumingService githubVirtualFilesystemConsumingService(
			IGDocumentReferenceFactory documentFactory, GitHubApiClientFactory clientFactory,
			IGLocalPersistentFolderDiscoveryService localFolderDiscoveryService) {
		return new GGitHubRemoteVirtualFilesystemConsumingServiceImpl(documentFactory, clientFactory,
				localFolderDiscoveryService);
	}

	/**
	 * The token of a system: its personal access token, unless another way of
	 * obtaining tokens is configured.
	 */
	@Bean
	@ConditionalOnMissingBean(IGGitHubAccessTokenProvider.class)
	public IGGitHubAccessTokenProvider githubAccessTokenProvider(IGeboSecretsAccessService secretService) {
		return new GitHubPersonalAccessTokenProvider(secretService);
	}

	@Bean
	@ConditionalOnMissingBean(IGGitHubContentManagementSystemHandler.class)
	public IGGitHubContentManagementSystemHandler githubContentManagementHandler(
			IGBuildSystemHandlerRepositoryPattern buildSystemHandlerRepository,
			IGDocumentReferenceFactory contentHandler, GitHubSystemsConfigurationDao systemsDao,
			GitHubProjectEndpointConfigurationDao endpointsDao,
			IGLocalPersistentFolderDiscoveryService localFolderDiscoveryService,
			IGPersistentObjectManager persistentObjectManager, IGMessageBroker messageBroker,
			IGGitHubVirtualFilesystemConsumingService consumingService,
			IGDocumentReferenceIngestionHandler ingestionHandler) {
		return new GitHubContentManagementHandlerImpl(buildSystemHandlerRepository, contentHandler, systemsDao,
				endpointsDao, localFolderDiscoveryService, persistentObjectManager, messageBroker, consumingService,
				ingestionHandler);
	}
}
