/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.hub.ModelStore;

import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.jinfer.config.JinferCatalog;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.llms.jinfer.hub.model.JinferCachedModel;
import ai.gebo.llms.jinfer.hub.model.JinferCatalogModel;
import ai.gebo.model.OperationStatus;
import lombok.AllArgsConstructor;

/**
 * The local models folder as the admin screens see it: the files with the configurations using
 * them, and their removal, refused for a file a configuration still loads.
 */
@Service
@AllArgsConstructor
public class JinferHubService {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferHubService.class);

	final JinferModelStoreService store;
	final JinferDownloadService downloads;
	final JinferModelsActivator activator;
	final JinferCatalog catalog;

	/** The codes of the configurations of a kind loading the file a reference names (as model or companion). */
	public List<String> usedBy(JinferModelKind kind, String ref) {
		final Optional<Path> file = store.findCached(kind, ref);
		final List<String> codes = new ArrayList<>();
		for (GBaseModelConfig<?> config : configurationsOf(kind)) {
			for (String used : JinferModelsActivator.refsOf(config)) {
				if (used.equals(ref) || (file.isPresent() && file.equals(store.findCached(kind, used)))) {
					codes.add(config.getCode());
					break;
				}
			}
		}
		return codes;
	}

	private List<GBaseModelConfig<?>> configurationsOf(JinferModelKind kind) {
		return activator.configurations().stream().filter(x -> JinferModelKind.of(x) == kind).toList();
	}

	/** The kind a catalog entry is downloaded as: the one asked for when it has it, else its first. */
	private static JinferModelKind kindOf(JinferCatalog.JinferCatalogEntry entry, JinferModelKind asked) {
		if (asked != null && entry.getKinds() != null && entry.getKinds().contains(asked)) {
			return asked;
		}
		return entry.getKinds() != null && !entry.getKinds().isEmpty() ? entry.getKinds().get(0) : null;
	}

	/**
	 * The models of the bundled catalog (those of a kind, or all of them when none is given) with
	 * the state of their files in the folder of their kind: a catalog reference selects a file of a
	 * repository (such as {@code owner/repo:Q8_0}), so it is compared with the downloaded files by
	 * the file it resolves to, never by its text.
	 */
	public List<JinferCatalogModel> catalogModels(JinferModelKind kind) {
		final List<JinferCatalogModel> out = new ArrayList<>();
		for (JinferCatalog.JinferCatalogEntry entry : kind != null ? catalog.ofKind(kind) : catalog.getModels()) {
			final JinferModelKind entryKind = kindOf(entry, kind);
			if (entryKind == null) {
				continue;
			}
			final JinferCatalogModel model = new JinferCatalogModel();
			model.setRef(entry.getRef());
			model.setKinds(new ArrayList<>(entry.getKinds()));
			model.setDescription(entry.getDescription());
			model.setInformativeUrl(entry.getInformativeUrl());
			model.setCompanions(new HashMap<>(entry.getCompanions()));
			model.setPresetDefault(entry.isPresetDefault());
			model.setCached(store.isCached(entryKind, entry.getRef(), entry.getCompanions()));
			long bytes = 0;
			boolean any = false;
			final List<String> files = new ArrayList<>();
			files.add(entry.getRef());
			files.addAll(entry.getCompanions().values());
			for (String ref : files) {
				final Optional<Path> file = store.findCached(entryKind, ref);
				if (file.isPresent()) {
					try {
						bytes += Files.size(file.get());
						any = true;
					} catch (IOException e) {
						LOGGER.warn("Cannot read the size of " + file.get(), e);
					}
				}
			}
			model.setSizeBytes(any ? bytes : null);
			out.add(model);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer catalog" + (kind != null ? " of " + kind : "") + ": " + out.size() + " model(s), "
					+ out.stream().filter(JinferCatalogModel::isCached).count() + " downloaded");
		}
		return out;
	}

	/** The local file of every catalog model and companion of a kind already downloaded, with its catalog reference. */
	private Map<Path, String> catalogFiles(JinferModelKind kind) {
		final Map<Path, String> files = new HashMap<>();
		for (JinferCatalog.JinferCatalogEntry entry : catalog.ofKind(kind)) {
			store.findCached(kind, entry.getRef()).ifPresent(path -> files.putIfAbsent(path, entry.getRef()));
			for (String companion : entry.getCompanions().values()) {
				store.findCached(kind, companion).ifPresent(path -> files.putIfAbsent(path, entry.getRef()));
			}
		}
		return files;
	}

	/**
	 * Every model file in the folder of a kind (in the folders of every kind when none is given),
	 * with the configurations loading it.
	 */
	public List<JinferCachedModel> cached(JinferModelKind kind) {
		final List<JinferCachedModel> out = new ArrayList<>();
		for (JinferModelKind each : kind != null ? List.of(kind) : List.of(JinferModelKind.values())) {
			final List<GBaseModelConfig<?>> configurations = configurationsOf(each);
			final Map<Path, String> catalogFiles = catalogFiles(each);
			for (ModelStore.Cached cached : store.cached(each)) {
				final Optional<Path> file = store.findCached(each, cached.ref());
				final List<String> codes = new ArrayList<>();
				for (GBaseModelConfig<?> config : configurations) {
					for (String used : JinferModelsActivator.refsOf(config)) {
						if (used.equals(cached.ref())
								|| (file.isPresent() && file.equals(store.findCached(each, used)))) {
							codes.add(config.getCode());
							break;
						}
					}
				}
				out.add(new JinferCachedModel(each, cached.ref(), cached.sizeBytes(), codes,
						file.map(catalogFiles::get).orElse(null)));
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer models area holds " + out.size() + " model file(s)" + (kind != null ? " of " + kind : ""));
		}
		return out;
	}

	/** Removes a model file of a kind, unless a configuration of that kind loads it or it is downloading. */
	public OperationStatus<Boolean> remove(JinferModelKind kind, String ref) {
		if (kind == null) {
			return OperationStatus.ofError("The kind of the model is required",
					"Tell the kind of the model whose file is to be removed");
		}
		final List<String> codes = usedBy(kind, ref);
		if (!codes.isEmpty()) {
			return OperationStatus.ofError("The model is used by the configurations " + codes,
					"Delete those model configurations first: '" + ref + "' is still loaded by " + codes);
		}
		if (downloads.isDownloading(kind, ref)) {
			return OperationStatus.ofError("The model is downloading",
					"'" + ref + "' is being downloaded on this node: retry when the download ends");
		}
		return OperationStatus.of(store.remove(kind, ref));
	}
}
