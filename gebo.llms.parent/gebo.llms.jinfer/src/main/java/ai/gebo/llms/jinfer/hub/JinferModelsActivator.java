/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseDecisionModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseRankerModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTextToSpeachModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGDecisionModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGRuntimeModelConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.jinfer.model.IGJinferModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.llms.jinfer.repository.JinferChatModelConfigRepository;
import ai.gebo.llms.jinfer.repository.JinferDecisionModelConfigRepository;
import ai.gebo.llms.jinfer.repository.JinferEmbeddingModelConfigRepository;
import ai.gebo.llms.jinfer.repository.JinferRankerModelConfigRepository;
import ai.gebo.llms.jinfer.repository.JinferTextToSpeechModelConfigRepository;
import ai.gebo.llms.jinfer.repository.JinferTranscriptModelConfigRepository;
import lombok.AllArgsConstructor;

/**
 * Starts the jinfer model configurations whose files this node does not have yet. A configuration
 * is saved only once its files are downloaded on the node saving it, but another node (or this
 * one, after its models folder was emptied) may lack them: at startup their download begins, and
 * when a download completes every configuration it completes is started on this node.
 */
@Service
@AllArgsConstructor
public class JinferModelsActivator {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferModelsActivator.class);

	final JinferModelStoreService store;
	final JinferDownloadService downloads;
	final IGRuntimeBinder runtimeBinder;
	final JinferChatModelConfigRepository chatRepository;
	final JinferEmbeddingModelConfigRepository embeddingRepository;
	final JinferRankerModelConfigRepository rankerRepository;
	final JinferDecisionModelConfigRepository decisionRepository;
	final JinferTextToSpeechModelConfigRepository speechRepository;
	final JinferTranscriptModelConfigRepository transcriptRepository;

	/** Every jinfer configuration, of every kind. */
	public List<GBaseModelConfig<?>> configurations() {
		final List<GBaseModelConfig<?>> all = new ArrayList<>();
		all.addAll(chatRepository.findAll());
		all.addAll(embeddingRepository.findAll());
		all.addAll(rankerRepository.findAll());
		all.addAll(decisionRepository.findAll());
		all.addAll(speechRepository.findAll());
		all.addAll(transcriptRepository.findAll());
		return all;
	}

	/** The model reference and companion references of a configuration. */
	public static List<String> refsOf(GBaseModelConfig<?> config) {
		final List<String> refs = new ArrayList<>();
		if (config.getChoosedModel() != null && config.getChoosedModel().getCode() != null) {
			refs.add(config.getChoosedModel().getCode().trim());
		}
		if (config instanceof IGJinferModelConfig jinfer && jinfer.getCompanions() != null) {
			jinfer.getCompanions().values().stream().filter(x -> x != null && !x.isBlank()).map(String::trim)
					.forEach(refs::add);
		}
		return refs;
	}

	static Map<String, String> companionsOf(GBaseModelConfig<?> config) {
		return config instanceof IGJinferModelConfig jinfer && jinfer.getCompanions() != null ? jinfer.getCompanions()
				: Map.of();
	}

	/** Downloads the files of the configurations this node lacks. */
	@EventListener(ApplicationReadyEvent.class)
	public void downloadMissing() {
		final List<GBaseModelConfig<?>> configurations;
		try {
			configurations = configurations();
		} catch (RuntimeException e) {
			LOGGER.error("Cannot read the jinfer model configurations", e);
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Checking the files of " + configurations.size() + " jinfer model configuration(s)");
		}
		for (GBaseModelConfig<?> config : configurations) {
			final List<String> refs = refsOf(config);
			final JinferModelKind kind = JinferModelKind.of(config);
			if (refs.isEmpty() || kind == null) {
				continue;
			}
			final List<String> missing = store.missing(kind, refs.get(0), companionsOf(config));
			if (missing.isEmpty()) {
				continue;
			}
			if (store.isOffline()) {
				LOGGER.warn("The jinfer model configuration " + config.getCode() + " cannot start: " + missing
						+ " not in the " + kind.folderName() + " folder of this offline node");
				continue;
			}
			LOGGER.info("The jinfer model configuration " + config.getCode() + " lacks " + missing
					+ " on this node: downloading");
			try {
				downloads.start(kind, refs.get(0), companionsOf(config), config.getApiSecretCode());
			} catch (RuntimeException e) {
				LOGGER.error("Cannot download the files of the jinfer model configuration " + config.getCode(), e);
			}
		}
	}

	/** Starts the configurations a completed download gave every file to. */
	@EventListener
	public void onDownloaded(JinferModelsDownloadedEvent event) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + event.kind() + " download completed: " + event.refs());
		}
		for (GBaseModelConfig<?> config : configurations()) {
			final List<String> refs = refsOf(config);
			if (refs.isEmpty() || refs.stream().noneMatch(event.refs()::contains)) {
				continue;
			}
			final JinferModelKind kind = JinferModelKind.of(config);
			if (kind != event.kind()) {
				if (kind != null && event.refs().contains(refs.get(0)) && !store.isCached(kind, refs.get(0), companionsOf(config))) {
					LOGGER.warn("The jinfer model configuration " + config.getCode() + " is a " + kind + " model but "
							+ refs.get(0) + " is a " + event.kind() + " model: its files went to the "
							+ event.kind().folderName() + " folder and the configuration cannot start");
				}
				continue;
			}
			if (!store.isCached(event.kind(), refs.get(0), companionsOf(config))) {
				continue;
			}
			try {
				activate(config);
			} catch (Throwable e) {
				LOGGER.error("Cannot start the jinfer model configuration " + config.getCode()
						+ " after its download", e);
			}
		}
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private void activate(GBaseModelConfig<?> config) throws Exception {
		final IGRuntimeModelConfigurationDao dao;
		if (config instanceof GBaseChatModelConfig) {
			dao = runtimeBinder.getImplementationOf(IGChatModelRuntimeConfigurationDao.class);
		} else if (config instanceof GBaseEmbeddingModelConfig) {
			dao = runtimeBinder.getImplementationOf(IGEmbeddingModelRuntimeConfigurationDao.class);
		} else if (config instanceof GBaseRankerModelConfig) {
			dao = runtimeBinder.getImplementationOf(IGRankerModelRuntimeConfigurationDao.class);
		} else if (config instanceof GBaseDecisionModelConfig) {
			dao = runtimeBinder.getImplementationOf(IGDecisionModelRuntimeConfigurationDao.class);
		} else if (config instanceof GBaseTextToSpeachModelConfig) {
			dao = runtimeBinder.getImplementationOf(IGTextToSpeechModelRuntimeConfigurationDao.class);
		} else if (config instanceof GBaseTranscriptModelConfig) {
			dao = runtimeBinder.getImplementationOf(IGTranscriptModelRuntimeConfigurationDao.class);
		} else {
			return;
		}
		if (dao == null) {
			LOGGER.warn("No runtime for the jinfer model configuration " + config.getCode() + " on this node");
			return;
		}
		if (dao.findByCode(config.getCode()) != null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The jinfer model configuration " + config.getCode() + " already runs on this node");
			}
			return;
		}
		// this node only: each node starts a model when its own files are there
		dao.addRuntimeByConfig(config);
		LOGGER.info("The jinfer model configuration " + config.getCode() + " started after its download");
	}
}
