/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.controllers;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.service.OpenApiServiceManagementService;
import ai.gebo.architecture.utils.DataPage;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.services.ConfigurationAuditSupport;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

/** The administration of the web services registered from their OpenAPI description. */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/OpenApiServiceConfigController")
@AllArgsConstructor
public class OpenApiServiceConfigController {

	private final OpenApiServiceManagementService managementService;
	/**
	 * A change of a web service is a security event: the tools send their arguments to
	 * it, and who may call each of them is part of its registration.
	 */
	private final IGSecurityAuditLoggerService securityAuditLoggerService;
	private final OpenApiClientsConfig settings;

	/** Reads the OpenAPI description of a registration and gives its operations, saving nothing. */
	@PostMapping(value = "readOpenApiDescription", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<OpenApiServiceConfig> readOpenApiDescription(
			@RequestBody @Valid @NotNull OpenApiServiceConfig config) {
		return managementService.readDescription(config);
	}

	@PostMapping(value = "insertOpenApiServiceConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<OpenApiServiceConfig> insertOpenApiServiceConfig(
			@RequestBody @Valid @NotNull OpenApiServiceConfig config) {
		return audited(SecurityAuditTaxonomy.Action.OPENAPI_SERVICE_INSERT, config, config,
				securityAuditLoggerService.newSecurityEvent(), () -> managementService.insert(config));
	}

	@PostMapping(value = "updateOpenApiServiceConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<OpenApiServiceConfig> updateOpenApiServiceConfig(
			@RequestBody @Valid @NotNull OpenApiServiceConfig config) {
		return audited(SecurityAuditTaxonomy.Action.OPENAPI_SERVICE_UPDATE, config, config,
				securityAuditLoggerService.newSecurityEvent(), () -> managementService.update(config));
	}

	@DeleteMapping(value = "deleteOpenApiServiceConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<Boolean> deleteOpenApiServiceConfig(
			@RequestBody @Valid @NotNull OpenApiServiceConfig config) {
		return audited(SecurityAuditTaxonomy.Action.OPENAPI_SERVICE_DELETE, config, null,
				securityAuditLoggerService.newSecurityEvent(), () -> managementService.delete(config));
	}

	/** The event is created by the endpoint, so that its caller stack points there. */
	private <T> T audited(String action, OpenApiServiceConfig config, OpenApiServiceConfig access, SecurityEvent event,
			ConfigurationAuditSupport.AuditedOperation<T, RuntimeException> change) {
		return ConfigurationAuditSupport.audited(securityAuditLoggerService, event,
				SecurityAuditTaxonomy.EventType.INTEROPERABILITY_CONFIGURATION, action,
				SecurityAuditTaxonomy.ResourceType.OPENAPI_SERVICE, config.getCode(), access, change);
	}

	@GetMapping(value = "findOpenApiServiceConfigByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<OpenApiServiceConfig> findOpenApiServiceConfigByCode(@RequestParam("code") String code) {
		return managementService.findByCode(code);
	}

	/** The time, in seconds, a call waits for its answer when the web service sets none of its own. */
	@GetMapping(value = "getOpenApiDefaultRequestTimeoutSeconds", produces = MediaType.APPLICATION_JSON_VALUE)
	public Integer getOpenApiDefaultRequestTimeoutSeconds() {
		return settings.getRequestTimeoutSeconds();
	}

	/** A page of the registered web services, without the text of their descriptions. */
	@PostMapping(value = "listOpenApiServiceConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Page<OpenApiServiceConfig> listOpenApiServiceConfig(@RequestBody @Valid @NotNull DataPage page) {
		return managementService.list(page.toPageable());
	}
}
