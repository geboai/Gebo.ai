/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.controllers;

import java.util.List;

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
import ai.gebo.llms.abstraction.layer.controllers.BaseChatModelsConfigurationController;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.jinfer.model.GJinferChatModelChoice;
import ai.gebo.llms.jinfer.model.GJinferChatModelConfig;
import ai.gebo.llms.jinfer.services.JinferChatModelConfigurationSupportService;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.services.IGSecurityAuditLoggerService;

/**
 * The chat model configurations Gebo.ai runs itself through jinfer. A configuration is saved
 * only when its model files are already in the local models folder of this node.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/JinferChatModelsConfigurationController")
public class JinferChatModelsConfigurationController
		extends BaseChatModelsConfigurationController<GJinferChatModelConfig, GJinferChatModelChoice, JinferChatModelConfigurationSupportService> {

	public JinferChatModelsConfigurationController(IGPersistentObjectManager persistentObjectManager,
			IGChatModelRuntimeConfigurationDao modelRuntimeConfigurationDao, JinferChatModelConfigurationSupportService supportService,
			IGSecurityAuditLoggerService securityAuditLoggerService) {
		super(persistentObjectManager, modelRuntimeConfigurationDao, GJinferChatModelConfig.class, supportService,
				securityAuditLoggerService);
	}

	@PostMapping(value = "insertJinferChatModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GJinferChatModelConfig> insertJinferChatModelConfig(@RequestBody GJinferChatModelConfig config) {
		return super.insert(config);
	}

	@PostMapping(value = "updateJinferChatModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GJinferChatModelConfig> updateJinferChatModelConfig(@RequestBody GJinferChatModelConfig config) {
		return super.update(config);
	}

	@PostMapping(value = "deleteJinferChatModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<Boolean> deleteJinferChatModelConfig(@RequestBody GJinferChatModelConfig config) {
		return super.delete(config);
	}

	@GetMapping(value = "findJinferChatModelConfigByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GJinferChatModelConfig findJinferChatModelConfigByCode(@RequestParam("code") String code)
			throws GeboPersistenceException {
		return super.findByCode(code);
	}

	@PostMapping(value = "getJinferChatModels", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<List<GJinferChatModelChoice>> getJinferChatModels(@RequestBody GJinferChatModelConfig config) {
		return super.getModelChoices(config);
	}
}
