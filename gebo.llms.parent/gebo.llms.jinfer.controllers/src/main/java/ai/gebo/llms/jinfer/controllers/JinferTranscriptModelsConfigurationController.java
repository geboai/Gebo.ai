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
import ai.gebo.llms.abstraction.layer.controllers.BaseTranscriptModelsConfigurationCRUDController;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.jinfer.model.GJinferTranscriptModelChoice;
import ai.gebo.llms.jinfer.model.GJinferTranscriptModelConfig;
import ai.gebo.llms.jinfer.services.JinferTranscriptModelConfigurationSupportService;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.services.IGSecurityAuditLoggerService;

/**
 * The speech recognition model configurations Gebo.ai runs itself through jinfer. A configuration is saved
 * only when its model files are already in the local models folder of this node.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/JinferTranscriptModelsConfigurationController")
public class JinferTranscriptModelsConfigurationController
		extends BaseTranscriptModelsConfigurationCRUDController<GJinferTranscriptModelConfig, GJinferTranscriptModelChoice, JinferTranscriptModelConfigurationSupportService> {

	public JinferTranscriptModelsConfigurationController(IGPersistentObjectManager persistentObjectManager,
			IGTranscriptModelRuntimeConfigurationDao modelRuntimeConfigurationDao, JinferTranscriptModelConfigurationSupportService supportService,
			IGSecurityAuditLoggerService securityAuditLoggerService) {
		super(persistentObjectManager, modelRuntimeConfigurationDao, GJinferTranscriptModelConfig.class, supportService,
				securityAuditLoggerService);
	}

	@PostMapping(value = "insertJinferTranscriptModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GJinferTranscriptModelConfig> insertJinferTranscriptModelConfig(@RequestBody GJinferTranscriptModelConfig config) {
		return super.insert(config);
	}

	@PostMapping(value = "updateJinferTranscriptModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GJinferTranscriptModelConfig> updateJinferTranscriptModelConfig(@RequestBody GJinferTranscriptModelConfig config) {
		return super.update(config);
	}

	@PostMapping(value = "deleteJinferTranscriptModelConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<Boolean> deleteJinferTranscriptModelConfig(@RequestBody GJinferTranscriptModelConfig config) {
		return super.delete(config);
	}

	@GetMapping(value = "findJinferTranscriptModelConfigByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GJinferTranscriptModelConfig findJinferTranscriptModelConfigByCode(@RequestParam("code") String code)
			throws GeboPersistenceException {
		return super.findByCode(code);
	}

	@PostMapping(value = "getJinferTranscriptModels", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<List<GJinferTranscriptModelChoice>> getJinferTranscriptModels(@RequestBody GJinferTranscriptModelConfig config) {
		return super.getModelChoices(config);
	}
}
