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
 * Asking again for a model already downloading returns the running download. A completed download
 * publishes a {@link JinferModelsDownloadedEvent}, so the configurations waiting for those files
 * can start.
 */
@Service
public class JinferDownloadService {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferDownloadService.class);

	private final JinferModelStoreService storeService;
	private final ApplicationEventPublisher publisher;
	private final Map<String, JinferDownloadStatus> downloads = new ConcurrentHashMap<>();

	public JinferDownloadService(JinferModelStoreService storeService, ApplicationEventPublisher publisher) {
		this.storeService = storeService;
		this.publisher = publisher;
	}

	/**
	 * Starts downloading a model and its companions, or returns the download of that model already
	 * running. What is already in the folder is not downloaded again.
	 */
	public JinferDownloadStatus start(JinferModelKind kind, String ref, Map<String, String> companions) {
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
		LOGGER.info("Starting the jinfer download of " + files + " into " + storeService.root(kind));
		Thread.ofVirtual().name("jinfer-download-" + key).start(() -> run(status));
		return status;
	}

	private void run(JinferDownloadStatus status) {
		final long begin = System.currentTimeMillis();
		long expected = 0;
		boolean sizesKnown = true;
		for (String file : status.getFiles()) {
			if (storeService.findCached(status.getKind(), file).isPresent()) {
				continue;
			}
			try {
				final JinferRemoteModelInfo info = storeService.describe(status.getKind(), file);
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
			final List<Path> paths = storeService.download(status.getKind(), status.getFiles());
			status.setState(State.COMPLETED);
			status.setEndedAt(new Date());
			LOGGER.info("jinfer download of " + status.getRef() + " completed in "
					+ (System.currentTimeMillis() - begin) / 1000 + "s: " + paths);
			publisher.publishEvent(new JinferModelsDownloadedEvent(status.getKind(), List.copyOf(status.getFiles())));
		} catch (Throwable e) {
			LOGGER.error("jinfer download of " + status.getRef() + " failed", e);
			fail(status, e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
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
