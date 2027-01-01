/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.Cleaner;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.chat.Models;
import com.qxotic.jinfer.spring.ai.JinferTranscriptionModel;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.model.GTranscriptModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.GModelVoiceTests;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableTranscriptModel;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.jinfer.model.GJinferTranscriptModelChoice;
import ai.gebo.llms.jinfer.model.GJinferTranscriptModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.model.OperationStatus;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;

/**
 * Speech recognition models Gebo.ai runs itself through jinfer, from GGUF files in the local
 * models folder. WAV, AIFF and AU are decoded by the JVM; the browsers' webm recordings need
 * ffmpeg on the PATH of the node.
 */
@Service
@AllArgsConstructor
public class JinferTranscriptModelConfigurationSupportService implements
		IGTranscriptModelConfigurationSupportService<GJinferTranscriptModelChoice, GJinferTranscriptModelConfig> {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferTranscriptModelConfigurationSupportService.class);

	static final GTranscriptModelType type = new GTranscriptModelType();
	static {
		type.setCode("transcript-jinfer");
		type.setDescription(
				"Jinfer: speech recognition models Gebo.ai runs itself (in-process, no external server)");
		type.setModelConfigurationClass(GJinferTranscriptModelConfig.class.getName());
		type.setProviderId(JinferModelSupport.PROVIDER_ID);
		type.setProviderName(JinferModelSupport.PROVIDER_NAME);
	}

	/** A transcription model has no settings of its own beside its files. */
	record TranscriptionPipelineSettings() {
	}

	final JinferModelSupport support;
	final ModelRuntimeConfigureHandler configureHandler;
	final ObservationRegistry observationRegistry;

	class JinferConfigurableTranscriptModel
			extends GAbstractConfigurableTranscriptModel<GJinferTranscriptModelConfig, JinferPooledTranscriptionModel> {
		private Cleaner.Cleanable lease = null;

		@Override
		public void initialize(GJinferTranscriptModelConfig config, GTranscriptModelType type)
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
		protected JinferPooledTranscriptionModel configureModel(GJinferTranscriptModelConfig config,
				GTranscriptModelType type) throws LLMConfigException {
			final JinferPipelines.Spec spec = support.spec(config, "transcription",
					new TranscriptionPipelineSettings());
			final String name = "transcription model " + JinferModelSupport.nameOf(config);
			final JinferPipelines.Lease<JinferTranscriptionModel> pipelines = support.pipelines().acquire(name, spec,
					Models::loadTranscription, loaded -> {
						final JinferTranscriptionModel.Builder builder = JinferTranscriptionModel.builder()
								.model(loaded);
						if (observationRegistry != null) {
							builder.observationRegistry(observationRegistry);
						}
						return builder.build();
					}, true);
			final JinferPooledTranscriptionModel model = new JinferPooledTranscriptionModel(pipelines, name);
			lease = support.pipelines().releaseWhenUnreachable(model, pipelines);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + name + " configured, up to " + pipelines.parallelism() + " requests at once");
			}
			return model;
		}

		/** WAV is decoded everywhere, what the browsers record only where ffmpeg is. */
		@Override
		public String getRecordingMimeType() {
			return GModelVoiceTests.WAV;
		}

		/** The text of a recording in any format jinfer decodes on this node. */
		@Override
		public String call(InputStream audioResource) throws LLMConfigException, IOException {
			final byte[] audio;
			try (InputStream in = audioResource) {
				audio = in.readAllBytes();
			}
			try {
				return model.transcribe(audio);
			} catch (RuntimeException e) {
				throw new IOException("jinfer cannot transcribe the recording (" + audio.length
						+ " bytes): WAV, AIFF and AU are decoded by the JVM, any other format needs ffmpeg on the PATH - "
						+ e.getMessage(), e);
			}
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
	public GTranscriptModelType getType() {
		return type;
	}

	@Override
	public IGConfigurableTranscriptModel<GJinferTranscriptModelConfig> create(GJinferTranscriptModelConfig config)
			throws LLMConfigException {
		final JinferConfigurableTranscriptModel model = new JinferConfigurableTranscriptModel();
		model.initialize(config, type);
		return model;
	}

	@Override
	public OperationStatus<List<GJinferTranscriptModelChoice>> getModelChoices(GJinferTranscriptModelConfig config) {
		return OperationStatus
				.of(support.choices(JinferModelKind.TRANSCRIPT, GJinferTranscriptModelChoice::new, config));
	}

	@Override
	public GJinferTranscriptModelConfig createBaseConfiguration(String presetModel) {
		final GJinferTranscriptModelConfig clean = new GJinferTranscriptModelConfig();
		clean.setModelTypeCode(type.getCode());
		clean.setChoosedModel(new GJinferTranscriptModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("transcription model " + presetModel);
		clean.setDescription("Jinfer transcription model " + presetModel);
		support.preset(clean, presetModel);
		return clean;
	}

	@Override
	public OperationStatus<GJinferTranscriptModelConfig> insertAndConfigure(GJinferTranscriptModelConfig config)
			throws GeboPersistenceException, LLMConfigException {
		return configureHandler.insertAndConfigure(config, type);
	}
}
