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
import com.qxotic.jinfer.spring.ai.JinferDocumentPostProcessor;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GModelPricingConditions;
import ai.gebo.llms.abstraction.layer.model.GRankerModelType;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableRankerModel;
import ai.gebo.llms.abstraction.layer.services.IGProviderDealPricedModel;
import ai.gebo.llms.abstraction.layer.services.IGProviderDealService;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.jinfer.model.GJinferRankerModelChoice;
import ai.gebo.llms.jinfer.model.GJinferRankerModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.model.OperationStatus;
import ai.gebo.ranker.model.RankerModel;
import lombok.AllArgsConstructor;

/**
 * Reranking models Gebo.ai runs itself through jinfer, from GGUF files in the local models folder:
 * a reranker scores each document against the query (Qwen3-Reranker: the probability the model
 * would answer yes).
 */
@Service
@AllArgsConstructor
public class JinferRankerModelConfigurationSupportService
		implements IGRankerModelConfigurationSupportService<GJinferRankerModelChoice, GJinferRankerModelConfig> {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferRankerModelConfigurationSupportService.class);

	static final GRankerModelType type = new GRankerModelType();
	static {
		type.setCode("ranker-jinfer");
		type.setDescription("Jinfer: reranking models Gebo.ai runs itself (in-process, no external server)");
		type.setModelConfigurationClass(GJinferRankerModelConfig.class.getName());
		type.setProviderId(JinferModelSupport.PROVIDER_ID);
		type.setProviderName(JinferModelSupport.PROVIDER_NAME);
	}

	record RankerPipelineSettings(Integer contextCapacity, String instruction, Double minScore) {
	}

	final JinferModelSupport support;
	final ModelRuntimeConfigureHandler configureHandler;

	class JinferConfigurableRankerModel implements IGConfigurableRankerModel<GJinferRankerModelConfig>,
			IGProviderDealPricedModel {
		private volatile IGProviderDealService providerDealService = null;
		private GJinferRankerModelConfig config = null;
		private GRankerModelType type = null;
		private JinferPooledRankerModel model = null;
		private Cleaner.Cleanable lease = null;

		@Override
		public void setProviderDealService(IGProviderDealService providerDealService) {
			this.providerDealService = providerDealService;
		}

		@Override
		public GModelPricingConditions getPricingConditions() {
			return IGProviderDealPricedModel.dealOrProviderApiPricing(providerDealService, this);
		}

		@Override
		public String getCode() {
			return config != null ? config.getCode() : null;
		}

		@Override
		public String getDescription() {
			return config != null ? config.getDescription() : null;
		}

		@Override
		public GRankerModelType getType() {
			return type;
		}

		@Override
		public void initialize(GJinferRankerModelConfig config, GRankerModelType type) throws LLMConfigException {
			this.type = type;
			reconfigure(config);
		}

		@Override
		public synchronized void reconfigure(GJinferRankerModelConfig config) throws LLMConfigException {
			final RankerPipelineSettings settings = new RankerPipelineSettings(config.getContextCapacity(),
					config.getInstruction() != null && !config.getInstruction().isBlank() ? config.getInstruction()
							: null,
					config.getMinScore());
			final JinferPipelines.Spec spec = support.spec(config, "reranker", settings);
			final String name = "ranker " + JinferModelSupport.nameOf(config);
			final JinferPipelines.Lease<JinferDocumentPostProcessor> pipelines = support.pipelines().acquire(name,
					spec, (model, arena, companions) -> Models.loadReranker(model, arena), loaded -> {
						final JinferDocumentPostProcessor.Builder builder = JinferDocumentPostProcessor.builder()
								.model(loaded);
						if (settings.contextCapacity() != null) {
							builder.contextCapacity(settings.contextCapacity());
						}
						if (settings.instruction() != null) {
							builder.instruction(settings.instruction());
						}
						if (settings.minScore() != null) {
							builder.minScore(settings.minScore());
						}
						return builder.build();
					}, false);
			final Cleaner.Cleanable previous = lease;
			this.model = new JinferPooledRankerModel(pipelines, name);
			this.lease = support.pipelines().releaseWhenUnreachable(model, pipelines);
			this.config = config;
			if (previous != null) {
				previous.clean();
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + name + " configured (context capacity " + settings.contextCapacity()
						+ ", min score " + settings.minScore() + ", up to " + pipelines.parallelism()
						+ " requests at once)");
			}
		}

		@Override
		public GJinferRankerModelConfig getConfig() {
			return config;
		}

		@Override
		public synchronized void delete() throws LLMConfigException {
			if (lease != null) {
				lease.clean();
				lease = null;
			}
			model = null;
		}

		@Override
		public RankerModel getRankerModel() {
			return model;
		}
	}

	@Override
	public GRankerModelType getType() {
		return type;
	}

	@Override
	public IGConfigurableRankerModel create(GJinferRankerModelConfig config) throws LLMConfigException {
		final JinferConfigurableRankerModel model = new JinferConfigurableRankerModel();
		model.initialize(config, type);
		return model;
	}

	/** Every choice: a jinfer reranker is not told apart by "rerank" in its name. */
	@Override
	public OperationStatus<List<GJinferRankerModelChoice>> getModelChoices(GJinferRankerModelConfig config) {
		return getRawModelChoices(config);
	}

	@Override
	public OperationStatus<List<GJinferRankerModelChoice>> getRawModelChoices(GJinferRankerModelConfig config) {
		return OperationStatus.of(support.choices(JinferModelKind.RANKER, GJinferRankerModelChoice::new, config));
	}

	@Override
	public GJinferRankerModelConfig createBaseConfiguration(String presetModel) {
		final GJinferRankerModelConfig clean = new GJinferRankerModelConfig();
		clean.setModelTypeCode(type.getCode());
		clean.setChoosedModel(new GJinferRankerModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("ranker model " + presetModel);
		clean.setDescription("Jinfer ranker model " + presetModel);
		support.preset(clean, presetModel);
		return clean;
	}

	@Override
	public OperationStatus<GJinferRankerModelConfig> insertAndConfigure(GJinferRankerModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}
}
