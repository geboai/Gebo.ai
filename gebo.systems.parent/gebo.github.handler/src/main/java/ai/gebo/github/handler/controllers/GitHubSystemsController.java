/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.controllers;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.multithreading.IGEntityProcessingRunnableFactoryRepositoryPattern;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.replicator.service.IEntityReplicationService;
import ai.gebo.jobs.services.IGGeboIngestionJobQueueService;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystemType;
import ai.gebo.knlowledgebase.model.systems.GSystemRole;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.IGGitHubContentManagementSystemHandler;
import ai.gebo.github.handler.impl.GitHubContentManagementHandlerImpl;
import ai.gebo.github.handler.impl.GitHubSystemsTestService;
import ai.gebo.github.handler.model.GitHubAddressCheckRequest;
import ai.gebo.github.handler.model.GitHubAddressCheck;
import ai.gebo.github.handler.impl.GitHubAddressService;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.systems.abstraction.layer.controllers.GAbstractSystemsArchitectureController;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ai.gebo.model.annotations.GAgentDraftable;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;

/**
 * Administration of the GitHub systems and data sources.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping(value = "api/admin/GitHubSystemsController")
public class GitHubSystemsController
		extends GAbstractSystemsArchitectureController<GGitHubSystem, GGitHubProjectEndpoint> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubSystemsController.class);

	@Component
	@Scope("singleton")
	public static class GitHubControllerEmitter extends ControllerNestedEmitter {
		@Override
		public String getMessagingModuleId() {
			return GStandardModulesConstraints.GITHUB_MODULE;
		}
	}

	private final IGGitHubContentManagementSystemHandler handler;
	private final IGeboSecretsAccessService secretAccessService;
	private final GitHubSystemsTestService testService;
	private final GitHubAddressService addressService;

	public GitHubSystemsController(IGPersistentObjectManager persistentObjectManager, IGMessageBroker messageBroker,
			GitHubControllerEmitter controllerEmitter, IGSecurityService securityService,
			IGGitHubContentManagementSystemHandler handler, IGeboSecretsAccessService secretAccessService,
			IGEntityProcessingRunnableFactoryRepositoryPattern entityProcessingRunnableFactory,
			GitHubSystemsTestService testService, IGGeboIngestionJobQueueService jobQueueService,
			IEntityReplicationService replicationService, GitHubAddressService addressService) {
		super(persistentObjectManager, messageBroker, controllerEmitter, securityService,
				entityProcessingRunnableFactory, jobQueueService, replicationService);
		this.handler = handler;
		this.secretAccessService = secretAccessService;
		this.testService = testService;
		this.addressService = addressService;
	}

	/**
	 * What a GitHub address typed in a form stands for, checked on its server:
	 * without credentials while they are not given, with public access, with a
	 * typed token or with a stored identity.
	 */
	@PostMapping(value = "checkGitHubAddress", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GitHubAddressCheck> checkGitHubAddress(@RequestBody GitHubAddressCheckRequest request) {
		return addressService.check(request);
	}

	/**
	 * The saved system with what the test found besides success: warnings and
	 * notes the administrator should read (what will not be read, duplicates).
	 */
	private static OperationStatus<GGitHubSystem> saved(GGitHubSystem system, OperationStatus<GGitHubSystem> test) {
		OperationStatus<GGitHubSystem> status = OperationStatus.of(system);
		for (GUserMessage message : test.getMessages()) {
			if (message.getSeverity() == GUserMessage.MsgServerity.warn
					|| message.getSeverity() == GUserMessage.MsgServerity.info) {
				status.getMessages().add(message);
			}
		}
		return status;
	}

	@GetMapping(value = "getGitHubSystemType", produces = MediaType.APPLICATION_JSON_VALUE)
	public GContentManagementSystemType getGitHubSystemType() {
		return handler.getHandledSystemType();
	}

	@GetMapping(value = "getGitHubSystems", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GGitHubSystem> getGitHubSystems() {
		return handler.getConfigurations();
	}

	@GetMapping(value = "findGitHubSystemByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GGitHubSystem findGitHubSystemByCode(@RequestParam("code") String code) throws GeboPersistenceException {
		return handler.findConfiguration(code);
	}

	@PostMapping(value = "findGitHubEndpointsByQbe", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public List<GGitHubProjectEndpoint> findGitHubEndpointsByQbe(@RequestBody GGitHubProjectEndpoint qbe)
			throws GeboPersistenceException {
		return findEndpointByQbe(qbe);
	}

	@GetMapping(value = "findGitHubEndpointsByProject", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GGitHubProjectEndpoint> findGitHubEndpointsByProject(
			@RequestParam("parentProjectCode") String parentProjectCode) throws GeboPersistenceException {
		return handler.findDataSourcesByProject(parentProjectCode);
	}

	@GetMapping(value = "findGitHubEndpointByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GGitHubProjectEndpoint findGitHubEndpointByCode(@RequestParam("code") String code)
			throws GeboPersistenceException {
		return handler.findDataSource(code);
	}

	@PostMapping(value = "testGitHubSystem", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GGitHubSystem> testGitHubSystem(@RequestBody GGitHubSystem system) {
		return testService.testGitHubSystem(system);
	}

	@PostMapping(value = "insertGitHubSystem", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GGitHubSystem> insertGitHubSystem(@RequestBody GGitHubSystem system)
			throws GeboPersistenceException {
		system.setContentManagementSystemType(GitHubContentManagementHandlerImpl.GITHUB);
		OperationStatus<GGitHubSystem> status = testService.testGitHubSystem(system);
		if (status.isHasErrorMessages()) {
			return status;
		}
		return saved(insertSystem(system), status);
	}

	@PostMapping(value = "updateGitHubSystem", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GGitHubSystem> updateGitHubSystem(@RequestBody GGitHubSystem system)
			throws GeboPersistenceException {
		system.setContentManagementSystemType(GitHubContentManagementHandlerImpl.GITHUB);
		OperationStatus<GGitHubSystem> status = testService.testGitHubSystem(system);
		if (status.isHasErrorMessages()) {
			return status;
		}
		return saved(updateSystem(system), status);
	}

	@PostMapping(value = "deleteGitHubSystem", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void deleteGitHubSystem(@RequestBody GGitHubSystem system) throws GeboPersistenceException {
		deleteSystem(system);
	}

	@PostMapping(value = "insertGitHubEndpoint", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GGitHubProjectEndpoint insertGitHubEndpoint(@RequestBody GGitHubProjectEndpoint endpoint)
			throws GeboPersistenceException {
		return insertEndpoint(endpoint);
	}

	@PostMapping(value = "updateGitHubEndpoint", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GGitHubProjectEndpoint updateGitHubEndpoint(@RequestBody GGitHubProjectEndpoint endpoint)
			throws GeboPersistenceException {
		return updateEndpoint(endpoint);
	}

	@PostMapping(value = "deleteGitHubEndpoint", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void deleteGitHubEndpoint(@RequestBody GGitHubProjectEndpoint endpoint) throws GeboPersistenceException {
		deleteEndpoint(endpoint);
	}

	@PostMapping(value = "publishGitHubEndpoint", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GJobStatus> publishGitHubEndpoint(@RequestBody GGitHubProjectEndpoint endpoint) {
		return publish(endpoint);
	}

	/**
	 * What the fast setup of a GitHub system asks: the base URI (empty for
	 * github.com, https://&lt;host&gt;/api/v3 for an Enterprise Server), a
	 * description, the personal access token and the owners to list besides
	 * the token's own ones.
	 */
	public static class FastGitHubSystemInsertRequest {
		public String baseUri = null;
		@NotNull
		@GAgentDraftable(description = IGContentManagementSystemHandler.DRAFTED_SYSTEM_NAME)
		public String description = null;
		/** The personal access token; none with public access or with an identity. */
		public String token = null;
		/** A stored identity (secret) to read with, instead of a token typed here. */
		public String secretCode = null;
		/**
		 * The web address of the owner the system reads (https://github.com/acme,
		 * https://git.acme.local/platform); it gives the base URI and the owner,
		 * baseUri and owners are then not used.
		 */
		@GAgentDraftable(description = "The web address of the GitHub user or organization the system reads, exactly as the "
				+ "administrator gave it: as https://github.com/acme, or the address on a GitHub Enterprise "
				+ "server. Never made up: leave it out when you were not told it")
		public String address = null;
		public List<String> owners = null;
		/** Read without credentials: the public repositories of the owners only. */
		@GAgentDraftable(description = "true to read only the public repositories, with no credentials; false, as the form "
				+ "opens, to read what the credentials the administrator writes can read, private "
				+ "repositories included")
		public Boolean publicAccess = null;
	}

	@PostMapping(value = "fastGitHubConfig", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GGitHubSystem> fastGitHubConfig(@Valid @RequestBody FastGitHubSystemInsertRequest data) {
		String secretId = null;
		boolean publicAccess = Boolean.TRUE.equals(data.publicAccess);
		boolean identity = !publicAccess && data.secretCode != null && !data.secretCode.isBlank();
		if (!publicAccess && !identity && (data.token == null || data.token.isBlank())) {
			OperationStatus<GGitHubSystem> status = new OperationStatus<GGitHubSystem>();
			status.getMessages().add(GUserMessage.errorMessage("No credentials",
					"Give a personal access token or an identity, or choose public access"));
			return status;
		}
		try {
			if (!publicAccess && !identity) {
				GeboTokenContent secret = new GeboTokenContent();
				secret.setToken(data.token);
				secretId = secretAccessService.storeSecret(secret, "GitHub system " + data.description + " account",
						GitHubContentManagementHandlerImpl.GITHUB);
			}
			GGitHubSystem system = new GGitHubSystem();
			system.setPublicAccess(publicAccess ? Boolean.TRUE : null);
			system.setBaseUri(data.baseUri);
			system.setDescription(data.description);
			system.setSecretCode(identity ? data.secretCode : secretId);
			if (data.address != null && !data.address.isBlank()) {
				system.setAddress(data.address.trim());
			} else if (data.owners != null) {
				system.setOwners(new ArrayList<String>(data.owners));
			}
			system.setUsedCapabilities(List.of(GSystemRole.DOCUMENTS_MANAGEMENT));
			system.setCreationDate(new Date());
			system.setModificationDate(new Date());
			system.setContentManagementSystemType(GitHubContentManagementHandlerImpl.GITHUB);
			OperationStatus<GGitHubSystem> status = testService.testGitHubSystem(system);
			if (status.isHasErrorMessages()) {
				if (secretId != null) {
					secretAccessService.deleteSecret(secretId);
				}
				return status;
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Fast GitHub setup of {} with the owners {}{}", system.getBaseUri(), system.getOwners(),
						publicAccess ? ", public access" : "");
			}
			return saved(insertSystem(system, true), status);
		} catch (Throwable th) {
			LOGGER.error("Error inserting the GitHub system " + (data.address != null ? data.address : data.baseUri),
					th);
			if (secretId != null) {
				try {
					secretAccessService.deleteSecret(secretId);
				} catch (Throwable deleteError) {
					LOGGER.error("Failed to roll back the GitHub secret " + secretId, deleteError);
				}
			}
			OperationStatus<GGitHubSystem> status = new OperationStatus<GGitHubSystem>();
			status.getMessages().add(GUserMessage.errorMessage("Cannot set up the GitHub system", th));
			return status;
		}
	}

	@Override
	protected boolean isDeclaredInConfiguration(GGitHubSystem system) {
		return system != null && handler.isDeclaredInConfiguration(system.getCode());
	}
}
