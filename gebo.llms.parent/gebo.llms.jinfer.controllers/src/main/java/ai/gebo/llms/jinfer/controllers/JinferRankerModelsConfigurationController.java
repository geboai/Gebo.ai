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
import ai.gebo.llms.abstraction.layer.controllers.BaseRankerModelsConfigurationCRUDController;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelRuntimeConfigurationDao;
import ai.gebo.llms.jinfer.model.GJinferRankerModelChoice;
import ai.gebo.llms.jinfer.model.GJinferRankerModelConfig;
import ai.gebo.llms.jinfer.services.JinferRankerModelConfigurationSupportService;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.services.IGSecurityAuditLoggerService;

/**
 * The reranking model configurations Gebo.ai runs itself through jinfer. A configuration is saved
 * only when its model files are already in the local models folder of this node.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/JinferRankerModelsConfigurationController")
public class JinferRankerModelsConfigurationController
		extends BaseRankerModelsConfigurationCRUDController<GJinferRankerModelConfig, GJinferRankerModelChoice> {

	public JinferRankerModelsConfigurationController(IGPersistentObjectManager persistentObjectManager,
			IGRankerModelRuntimeConfigurationDao modelRuntimeConfigurationDao, JinferRankerModelConfigurationSupportService supportService,
			IGSecurityAuditLoggerService securityAuditLoggerService) {
		super(persistentObjectManager, modelRuntimeConfigurationDao, GJinferRankerModelConfig.class, supportService,
				securityAuditLoggerService);
	}

	@PostMapping(value = "insertJinferRankerModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GJinferRankerModelConfig> insertJinferRankerModelConfig(@RequestBody GJinferRankerModelConfig config) {
		return super.insert(config);
	}

	@PostMapping(value = "updateJinferRankerModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GJinferRankerModelConfig> updateJinferRankerModelConfig(@RequestBody GJinferRankerModelConfig config) {
		return super.update(config);
	}

	@PostMapping(value = "deleteJinferRankerModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<Boolean> deleteJinferRankerModelConfig(@RequestBody GJinferRankerModelConfig config) {
		return super.delete(config);
	}

	@GetMapping(value = "findJinferRankerModelConfigByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GJinferRankerModelConfig findJinferRankerModelConfigByCode(@RequestParam("code") String code)
			throws GeboPersistenceException {
		return super.findByCode(code);
	}

	@PostMapping(value = "getJinferRankerModels", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<List<GJinferRankerModelChoice>> getJinferRankerModels(@RequestBody GJinferRankerModelConfig config) {
		return super.getModelChoices(config);
	}
}
