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
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import ai.gebo.llms.jinfer.hub.model.JinferDownloadStatus;
import ai.gebo.llms.jinfer.hub.model.JinferDownloadStatus.State;
import ai.gebo.llms.jinfer.hub.model.JinferRemoteModelInfo;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * Downloads models into the folder of their kind in this node's models area in the background, one
 * virtual thread per requested model, the model and its companions fetched together. A download is
 * known by its kind and its model reference: the same model asked for two kinds goes in two folders.
 * Asking again for a model already downloading returns the running download. An optional Hugging
 * Face token (a secret code) opens gated or private repositories.
 * <p>
 * Once downloaded, the header of the model tells its kind ({@link JinferModelClassifier}): when it
 * proves the model is of another kind than the one asked for, the model and its companions are
 * moved to the folder of that kind, and the download says so ({@code storedKind}). A header that
 * does not prove a kind leaves the files where they were asked for. A completed download publishes
 * a {@link JinferModelsDownloadedEvent} for the kind holding the files, so the configurations
 * waiting for them can start.
 */
@Service
public class JinferDownloadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferDownloadService.class);

	private final JinferModelStoreService storeService;
	private final JinferModelClassifier classifier;
	private final JinferHubCredentials credentials;
	private final ApplicationEventPublisher publisher;
	private final JinferCompanionResolver companions;
	private final Map<String, JinferDownloadStatus> downloads = new ConcurrentHashMap<>();

	public JinferDownloadService(JinferModelStoreService storeService, JinferModelClassifier classifier,
			JinferHubCredentials credentials, ApplicationEventPublisher publisher, JinferCompanionResolver companions) {
		this.storeService = storeService;
		this.classifier = classifier;
		this.credentials = credentials;
		this.publisher = publisher;
		this.companions = companions;
	}

	/**
	 * Starts downloading a model and its companions, or returns the download of that model already
	 * running. What is already in the folder is not downloaded again.
	 */
	public JinferDownloadStatus start(JinferModelKind kind, String ref, Map<String, String> companions) {
		return start(kind, ref, companions, null);
	}

	/**
	 * As {@link #start(JinferModelKind, String, Map)}, asking Hugging Face with the token of a secret
	 * when a code is given; an unreadable secret is refused here, not in the background.
	 */
	public JinferDownloadStatus start(JinferModelKind kind, String ref, Map<String, String> companions,
			String secretCode) {
		if (kind == null) {
			throw new IllegalArgumentException("The kind of the model to download is required");
		}
		if (ref == null || ref.isBlank()) {
			throw new IllegalArgumentException("A model reference is required");
		}
		final String model = ref.trim();
		final String key = key(kind, model);
		final List<String> files = new ArrayList<>();
		files.add(model);
		final Map<String, String> wanted = new LinkedHashMap<>();
		if (companions != null) {
			companions.forEach((capability, companion) -> {
				if (companion != null && !companion.isBlank()) {
					wanted.put(capability, companion.trim());
					files.add(companion.trim());
				}
			});
		}
		for (String file : files) {
			// a local path is not downloaded; a URL is refused here, not in the background
			if (!JinferModelStoreService.isRef(file) && storeService.findCached(kind, file).isEmpty()) {
				throw new IllegalArgumentException("'" + file
						+ "' is neither a model reference (owner/repository[:QUANT]) nor a file on this node");
			}
		}
		final String token = credentials.token(secretCode);
		final JinferDownloadStatus[] started = new JinferDownloadStatus[1];
		final JinferDownloadStatus status = downloads.compute(key, (k, existing) -> {
			if (existing != null && existing.getState() == State.RUNNING) {
				return existing;
			}
			final JinferDownloadStatus fresh = new JinferDownloadStatus();
			fresh.setKind(kind);
			fresh.setRef(model);
			fresh.setCompanions(wanted);
			fresh.setFiles(files);
			fresh.setState(State.RUNNING);
			fresh.setStartedAt(new Date());
			fresh.setNode(JinferModelStoreService.nodeName());
			started[0] = fresh;
			return fresh;
		});
		if (started[0] == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer download of " + key + " already running since " + status.getStartedAt());
			}
			return status;
		}
		if (storeService.isOffline()) {
			fail(status, "This node runs jinfer offline: nothing is downloaded");
			return status;
		}
		LOGGER.info("Starting the jinfer download of " + files + " into " + storeService.root(kind)
				+ (token != null ? " with the Hugging Face token " + secretCode : ""));
		Thread.ofVirtual().name("jinfer-download-" + key).start(() -> run(status, token));
		return status;
	}

	private void run(JinferDownloadStatus status, String token) {
		final long begin = System.currentTimeMillis();
		long expected = 0;
		boolean sizesKnown = true;
		for (String file : status.getFiles()) {
			if (storeService.findCached(status.getKind(), file).isPresent()) {
				continue;
			}
			try {
				final JinferRemoteModelInfo info = storeService.describe(status.getKind(), file, token);
				if (info.getSizeBytes() != null) {
					expected += info.getSizeBytes();
				} else {
					sizesKnown = false;
				}
			} catch (IOException | RuntimeException e) {
				sizesKnown = false;
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Cannot tell the size of " + file + " before downloading it: " + e.getMessage());
				}
			}
		}
		if (sizesKnown) {
			status.setExpectedBytes(expected);
		}
		try {
			List<Path> paths = storeService.download(status.getKind(), status.getFiles(), token);
			final JinferModelKind stored = coherentKind(status, paths.get(0));
			if (stored != status.getKind()) {
				paths = storeService.relocate(status.getKind(), stored, status.getFiles());
			}
			status.setStoredKind(stored);
			downloadCompanions(status, stored, paths.get(0), token);
			status.setState(State.COMPLETED);
			status.setEndedAt(new Date());
			LOGGER.info("jinfer download of " + status.getRef() + " completed in "
					+ (System.currentTimeMillis() - begin) / 1000 + "s: " + paths);
			publisher.publishEvent(new JinferModelsDownloadedEvent(stored, List.copyOf(status.getFiles())));
		} catch (Throwable e) {
			LOGGER.error("jinfer download of " + status.getRef() + " failed", e);
			String error = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
			if (token == null && error.contains("gated or private")) {
				// jinfer's own source names its environment variable: in Gebo.ai the token is chosen in the editor
				error += ". In Gebo.ai, choose a Hugging Face token in the model editor";
			}
			fail(status, error);
		}
	}

	/**
	 * The kind whose folder is to hold a downloaded model: the kind asked for, unless the model's
	 * header proves another. A file whose header cannot be read, or that proves no kind (a companion,
	 * an architecture no port loads, a header leaving several kinds open), stays where it was asked.
	 */
	JinferModelKind coherentKind(JinferDownloadStatus status, Path model) {
		final String name = model.getFileName().toString().toLowerCase(java.util.Locale.ROOT);
		if (!name.endsWith(".gguf")) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer file " + model.getFileName() + " is not a GGUF model: kept in the "
						+ status.getKind().folderName() + " folder");
			}
			return status.getKind();
		}
		try {
			final JinferModelClassifier.Classification classification = classifier.classify(model);
			if (classification.evident() == null) {
				if (!classification.possible().isEmpty() && !classification.possible().contains(status.getKind())) {
					LOGGER.warn("jinfer model " + status.getRef() + " (" + classification.architecture()
							+ ") cannot be loaded as " + status.getKind() + ", only as " + classification.possible()
							+ ", and its header does not tell which: kept in the " + status.getKind().folderName()
							+ " folder");
				} else if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("jinfer model " + status.getRef() + ": " + classification.reason() + ": kept in the "
							+ status.getKind().folderName() + " folder");
				}
				return status.getKind();
			}
			if (classification.evident() != status.getKind()) {
				LOGGER.warn("jinfer model " + status.getRef() + " was downloaded as " + status.getKind()
						+ " but is a " + classification.evident() + " model (" + classification.reason()
						+ "): moving it to the " + classification.evident().folderName() + " folder");
			} else if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer model " + status.getRef() + " is a " + classification.evident() + " model, as asked ("
						+ classification.reason() + ")");
			}
			return classification.evident();
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Cannot read the header of the jinfer model " + model + ": kept in the "
					+ status.getKind().folderName() + " folder", e);
			return status.getKind();
		}
	}

	/**
	 * Downloads, into the folder of the kind holding the model, the companion files jinfer declares
	 * for its architecture and its repository carries (a projector, a lexicon, the voices), those the
	 * download names itself left out; they join the files and the companions of the download.
	 */
	void downloadCompanions(JinferDownloadStatus status, JinferModelKind kind, Path model, String token)
			throws IOException {
		final List<JinferCompanionResolver.RepositoryFile> wanted = companions.remoteCompanions(kind,
				status.getRef(), model, status.getCompanions().keySet(), token);
		if (wanted.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer model " + status.getRef() + " has no companion to download");
			}
			return;
		}
		final List<String> refs = new ArrayList<>();
		long expected = status.getExpectedBytes() != null ? status.getExpectedBytes() : 0;
		boolean sizesKnown = status.getExpectedBytes() != null;
		for (JinferCompanionResolver.RepositoryFile file : wanted) {
			refs.add(companions.refOf(kind, model, file.path()));
			if (file.sizeBytes() >= 0 && storeService.findCached(kind, refs.get(refs.size() - 1)).isEmpty()) {
				expected += file.sizeBytes();
			} else if (file.sizeBytes() < 0) {
				sizesKnown = false;
			}
		}
		if (sizesKnown) {
			status.setExpectedBytes(expected);
		}
		final List<String> files = new ArrayList<>(status.getFiles());
		refs.stream().filter(ref -> !files.contains(ref)).forEach(files::add);
		status.setFiles(files);
		LOGGER.info("Downloading the " + refs.size() + " companion file(s) of the jinfer model " + status.getRef()
				+ " into " + storeService.root(kind) + ": " + refs);
		storeService.download(kind, refs, token);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer companions of " + status.getRef() + " downloaded: " + refs);
		}
	}

	private void fail(JinferDownloadStatus status, String error) {
		status.setError(error);
		status.setEndedAt(new Date());
		status.setState(State.FAILED);
	}

	private static String key(JinferModelKind kind, String ref) {
		return kind + ":" + ref;
	}

	/** The download of a model of a kind on this node, the running or the last one, or null. */
	public JinferDownloadStatus status(JinferModelKind kind, String ref) {
		return kind != null && ref != null ? downloads.get(key(kind, ref.trim())) : null;
	}

	/** Every download this node ran since it started, the latest first. */
	public List<JinferDownloadStatus> all() {
		return downloads.values().stream()
				.sorted(Comparator.comparing(JinferDownloadStatus::getStartedAt).reversed()).toList();
	}

	/** Whether a download of this reference (as model or companion) of a kind is running on this node. */
	public boolean isDownloading(JinferModelKind kind, String ref) {
		return ref != null && downloads.values().stream().anyMatch(x -> x.getState() == State.RUNNING
				&& x.getKind() == kind && x.getFiles().contains(ref.trim()));
	}
}
