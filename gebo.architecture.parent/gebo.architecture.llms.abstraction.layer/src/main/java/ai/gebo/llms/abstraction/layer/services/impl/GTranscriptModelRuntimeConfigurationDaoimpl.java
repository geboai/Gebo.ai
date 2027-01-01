/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.abstraction.layer.services.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.llms.abstraction.layer.cluster.GAbstractClusteredModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.cluster.GLlmModelClusterCategory;
import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelConfigurationSupportServiceRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;

/**
 * AI generated comments
 *
 * Implementation of runtime configuration DAO for transcript models, responsible
 * for managing lifecycle and configuration of transcript models within the application.
 */
@Component
@Scope("singleton")
public class GTranscriptModelRuntimeConfigurationDaoimpl
		extends GAbstractClusteredModelRuntimeConfigurationDao<IGConfigurableTranscriptModel, GBaseTranscriptModelConfig>
		implements IGTranscriptModelRuntimeConfigurationDao {

	/** A new model takes the default role only after it heard the test recording. */
	@Override
	protected void voiceChecked(GBaseTranscriptModelConfig config, boolean added) {
		if (added && config.getVoiceCheck() != null
				&& config.getVoiceCheck().getOutcome() != GModelVoiceCheck.Outcome.PASSED) {
			config.setDefaultModel(false);
		}
	}

	@Override
	protected GLlmModelClusterCategory getClusterCategory() {
		return GLlmModelClusterCategory.TRANSCRIPT;
	}

	// Logger for logging runtime information and errors
	static Logger LOGGER = LoggerFactory.getLogger(GTranscriptModelRuntimeConfigurationDaoimpl.class);
	
	// JSON object mapper for processing configurations
	static ObjectMapper mapper = new ObjectMapper();
	
	// Autowired repository pattern for supporting model configuration operations
	@Autowired
	IGTranscriptModelConfigurationSupportServiceRepositoryPattern supportRepoPattern;

	// Autowired manager for handling persistence of objects
	@Autowired
	IGPersistentObjectManager persistentObjectManager;

	/**
	 * Default constructor initializing the configuration with empty static models list.
	 */
	public GTranscriptModelRuntimeConfigurationDaoimpl() {
		super(new ArrayList<IGConfigurableTranscriptModel>(), null);
	}

	/**
	 * Adds a configurable transcript model to the static configuration list.
	 * @param element the model to be added
	 */
	// Accounts every transcription call; optional so a context without usage tracking
	// still registers its models, unrecorded.
	@Autowired(required = false)
	LLMUsageRecorder usageRecorder;

	@Override
	public void add(IGConfigurableTranscriptModel element) {
		this.staticConfigs.add(withUsageRecording(element));
	}

	/**
	 * Wraps a model so that its calls are recorded as usage, once: every model enters
	 * this DAO through add() or addRuntimeByConfig(), both of which wrap.
	 */
	private IGConfigurableTranscriptModel withUsageRecording(IGConfigurableTranscriptModel model) {
		attachProviderDealPricing(model);
		if (model == null || usageRecorder == null || model instanceof UsageRecordingTranscriptModel) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Transcript model code=" + (model != null ? model.getCode() : null)
						+ " registered without a new usage wrapper: recorder="
						+ (usageRecorder != null ? "present" : "absent"));
			}
			return model;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Transcript model code=" + model.getCode() + " wrapped for usage recording");
		}
		return new UsageRecordingTranscriptModel<>(model, usageRecorder);
	}

	/**
	 * Adds a new runtime configuration for a transcript model based on provided configuration.
	 * Throws LLMConfigException if the model type cannot be identified.
	 * 
	 * @param config the base configuration for the transcript model
	 * @throws LLMConfigException if model configuration is invalid or unsupported
	 */
	@Override
	public void addRuntimeByConfig(GBaseTranscriptModelConfig config) throws LLMConfigException {
		IGTranscriptModelConfigurationSupportService handler = supportRepoPattern.findImplementation(x -> {
			return x.getType().getCode().equals(config.getModelTypeCode());
		});
		if (handler == null) {
			LOGGER.error("Received in configuration a transcript model with type=>" + config.getModelTypeCode()
					+ " that is not found");
			throw new LLMConfigException("Cannot find transcript model with type=>" + config.getModelTypeCode());
		}
		try {
			LOGGER.info("Initializing transcript model with configuration:" + mapper.writeValueAsString(config));
		} catch (JacksonException e) {
			// No action needed for this catch
		}
		IGConfigurableTranscriptModel model = handler.create(config);
		LOGGER.info("Initialized chatModel successfully");
		this.staticConfigs.add(withUsageRecording(model));
	}

	/**
	 * Deletes a configuration by code. Currently not implemented.
	 * 
	 * @param code the code of the configuration to delete
	 * @throws LLMConfigException 
	 */
	@Override
	public void deleteByCode(String code) throws LLMConfigException {
		IGConfigurableTranscriptModel item = this.findByCode(code);
		if (item != null) {
			staticConfigs.remove(item);
			item.delete();
		}
	}

	/**
	 * Finds a configurable transcript model by its code.
	 * 
	 * @param code the code identifying the transcript model
	 * @return the transcript model with the specified code, or null if not found
	 */
	@Override
	public IGConfigurableTranscriptModel findByCode(String code) {
		return findByPredicate(x -> x.getCode() != null && x.getCode().equals(code));
	}

	/**
	 * Initializes transcript models dynamically. Invoked once this DAO's own
	 * application context finishes refreshing.
	 */
	@Override
	protected void initializeRuntimeModels() {
		LOGGER.info("Begin initalizing transcript  models dinamically");
		try {
			List<GBaseTranscriptModelConfig> configs = persistentObjectManager
					.findAllExtendingType(GBaseTranscriptModelConfig.class);
			for (GBaseTranscriptModelConfig config : configs) {
				try {
					addRuntimeByConfig(config);
				} catch (Throwable e) {
					// A single model that cannot be allocated (revoked key, provider down, stale
					// configuration) must never keep the whole application from starting: report
					// it and carry on with the remaining models.
					LOGGER.error("Cannot initialize the transcript model with code=>" + config.getCode(), e);
				}
			}
		} catch (GeboPersistenceException e) {
			LOGGER.error("Cannot read the transcript models configuration", e);
		}
		LOGGER.info("End initalizing transcript  models dinamically");
	}
}