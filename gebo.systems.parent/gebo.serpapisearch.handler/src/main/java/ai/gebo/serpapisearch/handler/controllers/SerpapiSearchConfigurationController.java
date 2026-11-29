/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.serpapisearch.handler.controllers;

import ai.gebo.architecture.search.service.WebSearchConnectionCheck;
import ai.gebo.model.OperationStatus;
import ai.gebo.serpapisearch.handler.impl.SerpapiSearchTestService;
import java.util.List;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.setup.model.ComponentSetupStatus;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.serpapisearch.handler.model.GSerpapiSearchApiCredentials;
import ai.gebo.serpapisearch.handler.model.SerpapiSearchConfig;
import ai.gebo.serpapisearch.handler.repository.GSerpapiSearchApiCredentialsRepository;
import ai.gebo.security.services.ConfigurationAuditSupport;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

/** Admin CRUD + fast setup for SerpApi web-search credentials. */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping(value = "api/admin/SerpapiSearchConfigurationController")
@AllArgsConstructor
public class SerpapiSearchConfigurationController {

	private final GSerpapiSearchApiCredentialsRepository repository;
	private final IGPersistentObjectManager persistentObjectManager;
	private final IGeboSecretsAccessService secretAccessService;
	private final SerpapiSearchTestService testService;
	/**
	 * The changes to the web search credentials are security events: they decide
	 * which external search service the questions of the users are sent to.
	 */
	private final IGSecurityAuditLoggerService securityAuditLoggerService;

	@GetMapping(value = "searchGSerpapiSearchApiCredentialsByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GSerpapiSearchApiCredentials searchGSerpapiSearchApiCredentialsByCode(@RequestParam("code") String code) {
		Optional<GSerpapiSearchApiCredentials> entry = repository.findById(code);
		return entry.orElse(null);
	}

	@PostMapping(value = "insertGSerpapiSearchApiCredentials", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GSerpapiSearchApiCredentials> insertGSerpapiSearchApiCredentials(
			@Valid @RequestBody GSerpapiSearchApiCredentials value) {
		// the settings are tested with one search first, as the content systems are:
		// refused, nothing is stored and the administrator reads why
		final OperationStatus<GSerpapiSearchApiCredentials> tested = testService.test(value);
		if (tested.isHasErrorMessages()) {
			return tested;
		}
		// created on entry, so the event's caller stack points at this endpoint
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.getDetails().put("provider", "serpapi");
		return WebSearchConnectionCheck.saved(tested, ConfigurationAuditSupport.audited(securityAuditLoggerService, event,
				SecurityAuditTaxonomy.EventType.SEARCH_CONFIGURATION, SecurityAuditTaxonomy.Action.WEB_SEARCH_CONFIG_INSERT,
				SecurityAuditTaxonomy.ResourceType.WEB_SEARCH_CONFIG, value != null ? value.getCode() : null, null,
				() -> repository.insert(value)));
	}

	@PostMapping(value = "updateGSerpapiSearchApiCredentials", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GSerpapiSearchApiCredentials> updateGSerpapiSearchApiCredentials(
			@Valid @RequestBody GSerpapiSearchApiCredentials value) {
		// the settings are tested with one search first, as the content systems are:
		// refused, nothing is stored and the administrator reads why
		final OperationStatus<GSerpapiSearchApiCredentials> tested = testService.test(value);
		if (tested.isHasErrorMessages()) {
			return tested;
		}
		// created on entry, so the event's caller stack points at this endpoint
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.getDetails().put("provider", "serpapi");
		return WebSearchConnectionCheck.saved(tested, ConfigurationAuditSupport.audited(securityAuditLoggerService, event,
				SecurityAuditTaxonomy.EventType.SEARCH_CONFIGURATION, SecurityAuditTaxonomy.Action.WEB_SEARCH_CONFIG_UPDATE,
				SecurityAuditTaxonomy.ResourceType.WEB_SEARCH_CONFIG, value != null ? value.getCode() : null, null,
				() -> repository.save(value)));
	}

	@PostMapping(value = "deleteGSerpapiSearchApiCredentials", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void deleteGSerpapiSearchApiCredentials(@Valid @RequestBody GSerpapiSearchApiCredentials value) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.getDetails().put("provider", "serpapi");
		ConfigurationAuditSupport.auditedVoid(securityAuditLoggerService, event,
				SecurityAuditTaxonomy.EventType.SEARCH_CONFIGURATION, SecurityAuditTaxonomy.Action.WEB_SEARCH_CONFIG_DELETE,
				SecurityAuditTaxonomy.ResourceType.WEB_SEARCH_CONFIG, value != null ? value.getCode() : null, null,
				() -> repository.delete(value));
	}

	@GetMapping(value = "getSerpapiSearchStatus", produces = MediaType.APPLICATION_JSON_VALUE)
	public ComponentSetupStatus getSerpapiSearchStatus() {
		ComponentSetupStatus status = new ComponentSetupStatus();
		status.isSetup = repository.count() > 0l;
		return status;
	}

	@GetMapping(value = "getSerpapiSearchApiCredentials", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GSerpapiSearchApiCredentials> getSerpapiSearchApiCredentials() {
		return repository.findAll();
	}

	@PostMapping(value = "fastInsertSerpapiSearchApiCredentials", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GSerpapiSearchApiCredentials> fastInsertSerpapiSearchApiCredentials(
			@RequestBody @Valid @NotNull SerpapiSearchConfig config)
			throws GeboCryptSecretException, GeboPersistenceException {
		// the settings are tested with one search first, as the content systems are:
		// refused, nothing is stored and the administrator reads why
		final OperationStatus<GSerpapiSearchApiCredentials> tested = testService.<GSerpapiSearchApiCredentials>test(config.getApiKey(), null);
		if (tested.isHasErrorMessages()) {
			return tested;
		}
		GeboTokenContent tokenContent = new GeboTokenContent();
		tokenContent.setToken(config.getApiKey());
		tokenContent.setUser("nouser@info.com");
		String secret = secretAccessService.storeSecret(tokenContent, "SerpApi search credentials", "serpapi-search");
		GSerpapiSearchApiCredentials credentials = new GSerpapiSearchApiCredentials();
		credentials.setSecretCode(secret);
		credentials.setDescription("SerpApi search credentials");
		// the API key was stored as a secret above, an event of the secret store; this one
		// records the search configuration created, its code taken from what was saved
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.getDetails().put("provider", "serpapi");
		event.getDetails().put("fastSetup", true);
		return WebSearchConnectionCheck.saved(tested, ConfigurationAuditSupport.audited(securityAuditLoggerService, event,
				SecurityAuditTaxonomy.EventType.SEARCH_CONFIGURATION, SecurityAuditTaxonomy.Action.WEB_SEARCH_CONFIG_INSERT,
				SecurityAuditTaxonomy.ResourceType.WEB_SEARCH_CONFIG, null, null,
				() -> persistentObjectManager.insert(credentials)));
	}
}
