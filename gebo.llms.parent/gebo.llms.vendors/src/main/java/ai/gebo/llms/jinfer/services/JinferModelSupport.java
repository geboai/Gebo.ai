/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.hub.ModelStore;

import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.jinfer.config.JinferCatalog;
import ai.gebo.llms.jinfer.hub.JinferCompanionResolver;
import ai.gebo.llms.jinfer.hub.JinferModelStoreService;
import ai.gebo.llms.jinfer.model.IGJinferModelChoice;
import ai.gebo.llms.jinfer.model.IGJinferModelConfig;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * What the six jinfer model kinds share: the model choices (the catalog's for the kind, then the
 * files already downloaded, then the configuration's own), the local files a configuration starts
 * from, and the pipelines registry.
 */
@Service
public class JinferModelSupport {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferModelSupport.class);
	/** the provider id of every jinfer model type */
	public static final String PROVIDER_ID = "jinfer";
	/** The readable name of the provider, see GModelType.providerName. */
	public static final String PROVIDER_NAME = "Jinfer (in-process)";

	private final JinferModelStoreService store;
	private final JinferCatalog catalog;
	private final JinferPipelines pipelines;
	private final JinferCompanionResolver companions;

	public JinferModelSupport(JinferModelStoreService store, JinferCatalog catalog, JinferPipelines pipelines,
			JinferCompanionResolver companions) {
		this.store = store;
		this.catalog = catalog;
		this.pipelines = pipelines;
		this.companions = companions;
	}

	public JinferCompanionResolver companions() {
		return companions;
	}

	public JinferModelStoreService store() {
		return store;
	}

	public JinferCatalog catalog() {
		return catalog;
	}

	public JinferPipelines pipelines() {
		return pipelines;
	}

	/**
	 * The model choices of a kind: the catalog's models of that kind first, then every other model
	 * file in the folder of that kind (an admin may have downloaded any GGUF), then the configuration's
	 * own choice when neither lists it. Each says whether its files are already downloaded.
	 */
	public <C extends GBaseModelChoice & IGJinferModelChoice> List<C> choices(JinferModelKind kind,
			Supplier<C> factory, GBaseModelConfig<?> config) {
		final List<C> choices = new ArrayList<>();
		final Set<String> listed = new LinkedHashSet<>();
		for (JinferCatalog.JinferCatalogEntry entry : catalog.ofKind(kind)) {
			final C choice = factory.get();
			choice.setCode(entry.getRef());
			choice.setDescription(entry.getDescription() != null ? entry.getDescription() : entry.getRef());
			choice.setInformativeUrl(entry.getInformativeUrl());
			choice.setCompanions(new HashMap<>(entry.getCompanions()));
			choice.setInCatalog(true);
			fillCached(kind, choice);
			choices.add(choice);
			listed.add(entry.getRef());
		}
		List<ModelStore.Cached> cached = List.of();
		try {
			cached = store.cached(kind);
		} catch (RuntimeException e) {
			LOGGER.error("Cannot list the jinfer models folder", e);
		}
		// a catalog reference selects a file (owner/repo:Q8_0) and a downloaded file is named by its
		// path in the repository: the two meet on the local file they resolve to
		final Set<java.nio.file.Path> listedFiles = new HashSet<>();
		for (C choice : choices) {
			store.findCached(kind, choice.getCode()).ifPresent(listedFiles::add);
			if (choice.getCompanions() != null) {
				for (String companion : choice.getCompanions().values()) {
					store.findCached(kind, companion).ifPresent(listedFiles::add);
				}
			}
		}
		for (ModelStore.Cached file : cached) {
			if (listed.contains(file.ref()) || isCompanionOfListed(file.ref(), choices)) {
				continue;
			}
			if (!file.ref().toLowerCase(java.util.Locale.ROOT).endsWith(".gguf")) {
				// a companion file (a lexicon, a voice) is not a model to choose
				continue;
			}
			final java.util.Optional<Path> local = store.findCached(kind, file.ref());
			if (local.map(listedFiles::contains).orElse(false)) {
				continue;
			}
			if (local.isPresent() && companions.isCompanionFile(kind, local.get())) {
				// a voice of a speech model, next to its model: chosen with the model, not as one
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("jinfer " + kind + " file " + file.ref() + " is a companion of a model of its folder");
				}
				continue;
			}
			final C choice = factory.get();
			choice.setCode(file.ref());
			choice.setDescription("Downloaded: " + file.ref());
			choice.setInCatalog(false);
			choice.setCached(true);
			choice.setSizeBytes(file.sizeBytes());
			choices.add(choice);
			listed.add(file.ref());
		}
		if (config != null && config.getChoosedModel() != null && config.getChoosedModel().getCode() != null
				&& !listed.contains(config.getChoosedModel().getCode())) {
			final C choice = factory.get();
			choice.setCode(config.getChoosedModel().getCode());
			choice.setDescription(config.getChoosedModel().getDescription() != null
					? config.getChoosedModel().getDescription()
					: config.getChoosedModel().getCode());
			choice.setInCatalog(false);
			if (config instanceof IGJinferModelConfig jinfer && jinfer.getCompanions() != null) {
				choice.setCompanions(new HashMap<>(jinfer.getCompanions()));
			}
			fillCached(kind, choice);
			choices.add(choice);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + kind + " choices: " + choices.size() + " ("
					+ choices.stream().filter(x -> Boolean.TRUE.equals(x.getCached())).count() + " downloaded)");
		}
		return choices;
	}

	private boolean isCompanionOfListed(String ref, List<? extends IGJinferModelChoice> choices) {
		return choices.stream().anyMatch(x -> x.getCompanions() != null && x.getCompanions().containsValue(ref));
	}

	private void fillCached(JinferModelKind kind, IGJinferModelChoice choice) {
		final var found = store.findCached(kind, choice.getCode());
		final boolean cached = found.isPresent() && store.isCached(kind, choice.getCode(), choice.getCompanions());
		choice.setCached(cached);
		if (found.isPresent()) {
			try {
				choice.setSizeBytes(java.nio.file.Files.size(found.get()));
			} catch (java.io.IOException e) {
				LOGGER.warn("Cannot read the size of " + found.get() + ": " + e.getMessage());
			}
		}
	}

	/** The model reference a configuration chose, refused when it chose none. */
	public String modelRef(GBaseModelConfig<?> config) throws LLMConfigException {
		if (config.getChoosedModel() == null || config.getChoosedModel().getCode() == null
				|| config.getChoosedModel().getCode().isBlank()) {
			throw new LLMConfigException("The jinfer model configuration " + config.getCode() + " chose no model");
		}
		return config.getChoosedModel().getCode().trim();
	}

	/**
	 * The pool spec of a configuration: its model file and companion files, all required in the
	 * local folder (a model starts only from files already downloaded), the loader and settings.
	 * The companions the configuration names (the catalog's, a chosen voice) come first; jinfer's
	 * other companions of the model are the files found next to it in its repository folder.
	 */
	public JinferPipelines.Spec spec(GBaseModelConfig<?> config, String loader, Object settings)
			throws LLMConfigException {
		final String ref = modelRef(config);
		final JinferModelKind kind = JinferModelKind.of(config);
		if (kind == null) {
			throw new LLMConfigException("The jinfer model configuration " + config.getCode() + " is of no known kind");
		}
		final Path model = store.requireCached(kind, "model", ref);
		final Map<String, String> named = config instanceof IGJinferModelConfig jinfer ? jinfer.getCompanions() : null;
		final Map<String, Path> files = new java.util.LinkedHashMap<>(store.requireCachedCompanions(kind, named));
		companions.localCompanions(kind, model, files.keySet()).forEach(files::putIfAbsent);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + kind + " configuration " + config.getCode() + " loads " + model.getFileName()
					+ " with the companions " + files);
		}
		return new JinferPipelines.Spec(loader, model, files, settings);
	}

	/** The name the logs give a configuration's model. */
	public static String nameOf(GBaseModelConfig<?> config) {
		return config.getCode() + " (" + (config.getChoosedModel() != null ? config.getChoosedModel().getCode() : null)
				+ ")";
	}

	/**
	 * A base configuration of a kind preset on a model: the catalog's companions of that model go
	 * with it.
	 */
	public void preset(IGJinferModelConfig config, String presetModel) {
		final JinferCatalog.JinferCatalogEntry entry = catalog.find(presetModel);
		if (entry != null && entry.getCompanions() != null && !entry.getCompanions().isEmpty()) {
			config.getCompanions().putAll(entry.getCompanions());
		}
	}
}
