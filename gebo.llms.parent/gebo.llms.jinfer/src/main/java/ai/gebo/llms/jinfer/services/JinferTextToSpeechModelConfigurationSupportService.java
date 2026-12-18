/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.ref.Cleaner;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.chat.Models;
import com.qxotic.jinfer.spring.ai.JinferSpeechModel;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GTextToSpeechModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.jinfer.model.GJinferTextToSpeechModelChoice;
import ai.gebo.llms.jinfer.model.GJinferTextToSpeechModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.model.OperationStatus;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;

/**
 * Speech models Gebo.ai runs itself through jinfer, from GGUF files in the local models folder
 * (with a pronunciation lexicon as their "lexicon" companion). The audio is WAV.
 */
@Service
@AllArgsConstructor
public class JinferTextToSpeechModelConfigurationSupportService implements
		IGTextToSpeechModelConfigurationSupportService<GJinferTextToSpeechModelChoice, GJinferTextToSpeechModelConfig> {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferTextToSpeechModelConfigurationSupportService.class);

	static final GTextToSpeechModelType type = new GTextToSpeechModelType();
	static {
		type.setCode("tts-jinfer");
		type.setDescription("Jinfer: speech models Gebo.ai runs itself (in-process, no external server)");
		type.setModelConfigurationClass(GJinferTextToSpeechModelConfig.class.getName());
		type.setProviderId(JinferModelSupport.PROVIDER_ID);
		type.setProviderName(JinferModelSupport.PROVIDER_NAME);
	}

	record SpeechPipelineSettings(Double speed, Integer maxInputChars) {
	}

	final JinferModelSupport support;
	final ModelRuntimeConfigureHandler configureHandler;
	final ObservationRegistry observationRegistry;

	class JinferConfigurableTextToSpeechModel
			extends GAbstractConfigurableTextToSpeechModel<GJinferTextToSpeechModelConfig, JinferPooledSpeechModel> {
		private Cleaner.Cleanable lease = null;

		@Override
		public void initialize(GJinferTextToSpeechModelConfig config, GTextToSpeechModelType type)
				throws LLMConfigException {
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
		protected JinferPooledSpeechModel configureModel(GJinferTextToSpeechModelConfig config,
				GTextToSpeechModelType type) throws LLMConfigException {
			final SpeechPipelineSettings settings = new SpeechPipelineSettings(config.getSpeed(),
					config.getMaxInputChars());
			final JinferPipelines.Spec spec = support.spec(config, "speech", settings);
			final String name = "speech model " + JinferModelSupport.nameOf(config);
			final JinferPipelines.Lease<JinferSpeechModel> pipelines = support.pipelines().acquire(name, spec,
					Models::loadSpeech, loaded -> {
						final JinferSpeechModel.Builder builder = JinferSpeechModel.builder().model(loaded);
						if (settings.speed() != null && settings.speed() > 0) {
							builder.speed(settings.speed());
						}
						if (settings.maxInputChars() != null && settings.maxInputChars() > 0) {
							builder.maxInputChars(settings.maxInputChars());
						}
						if (observationRegistry != null) {
							builder.observationRegistry(observationRegistry);
						}
						return builder.build();
					}, true);
			final JinferPooledSpeechModel model = new JinferPooledSpeechModel(pipelines, name);
			lease = support.pipelines().releaseWhenUnreachable(model, pipelines);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + name + " configured (speed " + settings.speed() + ", up to "
						+ pipelines.parallelism() + " requests at once)");
			}
			return model;
		}

		/** The text spoken, as WAV. */
		@Override
		public InputStream call(String text) {
			return new ByteArrayInputStream(model.call(text));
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
	public GTextToSpeechModelType getType() {
		return type;
	}

	@Override
	public IGConfigurableTextToSpeechModel<GJinferTextToSpeechModelConfig> create(
			GJinferTextToSpeechModelConfig config) throws LLMConfigException {
		final JinferConfigurableTextToSpeechModel model = new JinferConfigurableTextToSpeechModel();
		model.initialize(config, type);
		return model;
	}

	@Override
	public OperationStatus<List<GJinferTextToSpeechModelChoice>> getModelChoices(
			GJinferTextToSpeechModelConfig config) {
		return OperationStatus
				.of(support.choices(JinferModelKind.TEXT_TO_SPEECH, GJinferTextToSpeechModelChoice::new, config));
	}

	@Override
	public GJinferTextToSpeechModelConfig createBaseConfiguration(String presetModel) {
		final GJinferTextToSpeechModelConfig clean = new GJinferTextToSpeechModelConfig();
		clean.setModelTypeCode(type.getCode());
		clean.setChoosedModel(new GJinferTextToSpeechModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("speech model " + presetModel);
		clean.setDescription("Jinfer speech model " + presetModel);
		support.preset(clean, presetModel);
		return clean;
	}

	@Override
	public OperationStatus<GJinferTextToSpeechModelConfig> insertAndConfigure(GJinferTextToSpeechModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}
}
