/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.lang.ref.Cleaner;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.chat.Models;
import com.qxotic.jinfer.spring.ai.JinferDecisionModel;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GDecisionModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableDecisionModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableDecisionModel;
import ai.gebo.llms.abstraction.layer.services.IGDecisionModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.jinfer.model.GJinferDecisionModelChoice;
import ai.gebo.llms.jinfer.model.GJinferDecisionModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.model.OperationStatus;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;

/**
 * Decision models Gebo.ai runs itself through jinfer (Liquid d1), from GGUF files in the local
 * models folder: they answer typed questions about a text with probabilities.
 */
@Service
@AllArgsConstructor
public class JinferDecisionModelConfigurationSupportService
		implements IGDecisionModelConfigurationSupportService<GJinferDecisionModelChoice, GJinferDecisionModelConfig> {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferDecisionModelConfigurationSupportService.class);

	static final GDecisionModelType type = new GDecisionModelType();
	static {
		type.setCode("decision-jinfer");
		type.setDescription("Jinfer: decision models Gebo.ai runs itself (in-process, no external server)");
		type.setModelConfigurationClass(GJinferDecisionModelConfig.class.getName());
		type.setProviderId(JinferModelSupport.PROVIDER_ID);
		type.setProviderName(JinferModelSupport.PROVIDER_NAME);
	}

	record DecisionPipelineSettings(Integer contextCapacity, Boolean independent) {
	}

	final JinferModelSupport support;
	final ModelRuntimeConfigureHandler configureHandler;
	final ObservationRegistry observationRegistry;

	class JinferConfigurableDecisionModel
			extends GAbstractConfigurableDecisionModel<GJinferDecisionModelConfig, JinferPooledDecisionModel> {
		private Cleaner.Cleanable lease = null;

		JinferConfigurableDecisionModel() {
			super(JinferDecisionModelConfigurationSupportService.this.observationRegistry);
		}

		@Override
		public void initialize(GJinferDecisionModelConfig config, GDecisionModelType type) throws LLMConfigException {
			final Cleaner.Cleanable previous = lease;
			try {
				super.initialize(config, type);
			} finally {
				if (previous != null && previous != lease) {
					previous.clean();
				}
			}
		}

		@Override
		protected JinferPooledDecisionModel configureModel(GJinferDecisionModelConfig config, GDecisionModelType type)
				throws LLMConfigException {
			final DecisionPipelineSettings settings = new DecisionPipelineSettings(config.getContextCapacity(),
					config.getIndependent());
			final JinferPipelines.Spec spec = support.spec(config, "decision", settings);
			final String name = "decision model " + JinferModelSupport.nameOf(config);
			final JinferPipelines.Lease<JinferDecisionModel> pipelines = support.pipelines().acquire(name, spec,
					Models::loadDecisionModel, loaded -> {
						final JinferDecisionModel.Builder builder = JinferDecisionModel.builder().model(loaded);
						if (settings.contextCapacity() != null) {
							builder.contextCapacity(settings.contextCapacity());
						}
						if (settings.independent() != null) {
							builder.independent(settings.independent());
						}
						if (observationRegistry != null) {
							builder.observationRegistry(observationRegistry);
						}
						return builder.build();
					}, false);
			final JinferPooledDecisionModel model = new JinferPooledDecisionModel(pipelines, name);
			lease = support.pipelines().releaseWhenUnreachable(model, pipelines);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + name + " configured (context capacity " + settings.contextCapacity()
						+ ", independent " + settings.independent() + ", up to " + pipelines.parallelism()
						+ " requests at once)");
			}
			return model;
		}

		@Override
		public void delete() throws LLMConfigException {
			if (lease != null) {
				lease.clean();
			}
			super.delete();
		}
	}

	@Override
	public GDecisionModelType getType() {
		return type;
	}

	@Override
	public IGConfigurableDecisionModel<GJinferDecisionModelConfig> create(GJinferDecisionModelConfig config)
			throws LLMConfigException {
		final JinferConfigurableDecisionModel model = new JinferConfigurableDecisionModel();
		model.initialize(config, type);
		return model;
	}

	@Override
	public OperationStatus<List<GJinferDecisionModelChoice>> getModelChoices(GJinferDecisionModelConfig config) {
		return OperationStatus.of(support.choices(JinferModelKind.DECISION, GJinferDecisionModelChoice::new, config));
	}

	@Override
	public GJinferDecisionModelConfig createBaseConfiguration(String presetModel) {
		final GJinferDecisionModelConfig clean = new GJinferDecisionModelConfig();
		clean.setModelTypeCode(type.getCode());
		clean.setChoosedModel(new GJinferDecisionModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("decision model " + presetModel);
		clean.setDescription("Jinfer decision model " + presetModel);
		support.preset(clean, presetModel);
		return clean;
	}

	@Override
	public OperationStatus<GJinferDecisionModelConfig> insertAndConfigure(GJinferDecisionModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}
}
