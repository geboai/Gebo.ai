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
import com.qxotic.jinfer.spring.ai.JinferEmbeddingModel;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GEmbeddingModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.IGModelChoiceMetaInfoEnricherService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.abstraction.layer.vectorstores.IGVectorStoreFactoryProvider;
import ai.gebo.llms.jinfer.model.GJinferEmbeddingModelChoice;
import ai.gebo.llms.jinfer.model.GJinferEmbeddingModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.llms.models.metainfos.ModelMetaInfo;
import ai.gebo.model.OperationStatus;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;

/** Embedding models Gebo.ai runs itself through jinfer, from GGUF files in the local models folder. */
@Service
@AllArgsConstructor
public class JinferEmbeddingModelConfigurationSupportService
		implements IGEmbeddingModelConfigurationSupportService<GJinferEmbeddingModelChoice, GJinferEmbeddingModelConfig> {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferEmbeddingModelConfigurationSupportService.class);
	/** the longest sequence jinfer embeds when no capacity is configured: min(4096, the model's) */
	static final int JINFER_DEFAULT_CONTEXT = 4096;

	static final GEmbeddingModelType type = new GEmbeddingModelType();
	static {
		type.setCode("embedding-jinfer");
		type.setDescription("Jinfer: embedding models Gebo.ai runs itself (in-process, no external server)");
		type.setModelConfigurationClass(GJinferEmbeddingModelConfig.class.getName());
		type.setProviderId(JinferModelSupport.PROVIDER_ID);
		type.setProviderName(JinferModelSupport.PROVIDER_NAME);
	}

	record EmbeddingPipelineSettings(Integer contextCapacity, Integer dimensions) {
	}

	final JinferModelSupport support;
	final IGVectorStoreFactoryProvider storeFactoryProvider;
	final IGModelChoiceMetaInfoEnricherService choiceEnricher;
	final ModelRuntimeConfigureHandler configureHandler;
	final ObservationRegistry observationRegistry;

	class JinferConfigurableEmbeddingModel
			extends GAbstractConfigurableEmbeddingModel<GJinferEmbeddingModelConfig, JinferPooledEmbeddingModel> {
		private Cleaner.Cleanable lease = null;

		JinferConfigurableEmbeddingModel() {
			super(storeFactoryProvider, JinferEmbeddingModelConfigurationSupportService.this.observationRegistry);
		}

		@Override
		public void initialize(GJinferEmbeddingModelConfig config, GEmbeddingModelType type) throws LLMConfigException {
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
		protected JinferPooledEmbeddingModel configureModel(GJinferEmbeddingModelConfig config,
				GEmbeddingModelType type) throws LLMConfigException {
			final EmbeddingPipelineSettings settings = new EmbeddingPipelineSettings(config.getContextCapacity(),
					config.getDimensions());
			final JinferPipelines.Spec spec = support.spec(config, "embedding", settings);
			final String name = "embedding model " + JinferModelSupport.nameOf(config);
			final JinferPipelines.Lease<JinferEmbeddingModel> pipelines = support.pipelines().acquire(name, spec,
					(model, arena, companions) -> Models.loadEmbedder(model, arena, companions, null), loaded -> {
						final JinferEmbeddingModel.Builder builder = JinferEmbeddingModel.builder().model(loaded);
						if (settings.contextCapacity() != null) {
							builder.contextCapacity(settings.contextCapacity());
						}
						if (settings.dimensions() != null && settings.dimensions() > 0) {
							builder.dimensions(settings.dimensions());
						}
						if (observationRegistry != null) {
							builder.observationRegistry(observationRegistry);
						}
						return builder.build();
					}, false);
			final JinferPooledEmbeddingModel model = new JinferPooledEmbeddingModel(pipelines, name);
			lease = support.pipelines().releaseWhenUnreachable(model, pipelines);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + name + " configured (context capacity " + settings.contextCapacity()
						+ ", dimensions " + settings.dimensions() + ", up to " + pipelines.parallelism()
						+ " requests at once)");
			}
			return model;
		}

		/** The longest text one embedding takes: the pipelines' context capacity. */
		@Override
		public int getTokenizationThreshold() {
			final Integer capacity = config != null ? config.getContextCapacity() : null;
			return capacity != null && capacity > 0 ? capacity : JINFER_DEFAULT_CONTEXT;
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
	public GEmbeddingModelType getType() {
		return type;
	}

	@Override
	public IGConfigurableEmbeddingModel<GJinferEmbeddingModelConfig> create(GJinferEmbeddingModelConfig config)
			throws LLMConfigException {
		final JinferConfigurableEmbeddingModel model = new JinferConfigurableEmbeddingModel();
		model.initialize(config, type);
		return model;
	}

	@Override
	public OperationStatus<List<GJinferEmbeddingModelChoice>> getModelChoices(GJinferEmbeddingModelConfig config) {
		final List<GJinferEmbeddingModelChoice> choices = support.choices(JinferModelKind.EMBEDDING,
				GJinferEmbeddingModelChoice::new, config);
		choiceEnricher.enrichEmbeddingModelMetaInfos(JinferModelSupport.PROVIDER_ID, choices,
				(choice) -> new ModelMetaInfo());
		return OperationStatus.of(choices);
	}

	@Override
	public GJinferEmbeddingModelConfig createBaseConfiguration(String presetModel) {
		final GJinferEmbeddingModelConfig clean = new GJinferEmbeddingModelConfig();
		clean.setModelTypeCode(type.getCode());
		clean.setChoosedModel(new GJinferEmbeddingModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("embedding model " + presetModel);
		clean.setDescription("Jinfer embedding model " + presetModel);
		support.preset(clean, presetModel);
		return clean;
	}

	@Override
	public OperationStatus<GJinferEmbeddingModelConfig> insertAndConfigure(GJinferEmbeddingModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}
}
