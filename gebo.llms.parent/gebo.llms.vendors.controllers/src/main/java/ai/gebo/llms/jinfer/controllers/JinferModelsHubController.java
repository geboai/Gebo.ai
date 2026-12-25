/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.llms.jinfer.hub.JinferCompanionResolver;
import ai.gebo.llms.jinfer.hub.JinferDownloadService;
import ai.gebo.llms.jinfer.hub.JinferHubCredentials;
import ai.gebo.llms.jinfer.hub.JinferHubSearchService;
import ai.gebo.llms.jinfer.hub.JinferHubService;
import ai.gebo.llms.jinfer.hub.JinferModelStoreService;
import ai.gebo.llms.jinfer.hub.model.JinferCachedModel;
import ai.gebo.llms.jinfer.hub.model.JinferCatalogModel;
import ai.gebo.llms.jinfer.hub.model.JinferDownloadRequest;
import ai.gebo.llms.jinfer.hub.model.JinferDownloadStatus;
import ai.gebo.llms.jinfer.hub.model.JinferHubSearchPage;
import ai.gebo.llms.jinfer.hub.model.JinferModelCompanion;
import ai.gebo.llms.jinfer.hub.model.JinferRemoteFile;
import ai.gebo.llms.jinfer.hub.model.JinferRemoteModelInfo;
import ai.gebo.llms.jinfer.hub.model.JinferRuntimeInfo;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import ai.gebo.model.OperationStatus;
import lombok.AllArgsConstructor;

/**
 * The local models folder of this node and the hubs behind it: what this node offers to run
 * models, the files already downloaded, the files of a repository, the background downloads and
 * the removal of a file no configuration uses. Every answer is about the node serving the request.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/JinferModelsHubController")
@AllArgsConstructor
public class JinferModelsHubController {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferModelsHubController.class);

	final JinferModelStoreService store;
	final JinferDownloadService downloads;
	final JinferHubService hub;
	final JinferHubCredentials credentials;
	final JinferHubSearchService search;
	final JinferCompanionResolver companions;

	@GetMapping(value = "getJinferRuntimeInfo", produces = MediaType.APPLICATION_JSON_VALUE)
	public JinferRuntimeInfo getJinferRuntimeInfo() {
		return store.runtimeInfo();
	}

	/** The catalog's models of a kind (all of them without a kind), with the state of their files. */
	@GetMapping(value = "getJinferCatalogModels", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<JinferCatalogModel> getJinferCatalogModels(
			@RequestParam(value = "kind", required = false) JinferModelKind kind) {
		return hub.catalogModels(kind);
	}

	/** The model files in the folder of a kind (in every kind's folder without a kind). */
	@GetMapping(value = "getJinferCachedModels", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<JinferCachedModel> getJinferCachedModels(
			@RequestParam(value = "kind", required = false) JinferModelKind kind) {
		return hub.cached(kind);
	}

	/**
	 * One page of the Hugging Face repositories jinfer runs as a kind whose name holds
	 * {@code filter}, the most downloaded first, searched with the editor's token when it chose one.
	 */
	@GetMapping(value = "searchJinferHubModels", produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<JinferHubSearchPage> searchJinferHubModels(@RequestParam("kind") JinferModelKind kind,
			@RequestParam(value = "filter", required = false) String filter,
			@RequestParam(value = "page", required = false, defaultValue = "0") int page,
			@RequestParam(value = "secretCode", required = false) String secretCode) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + kind + " Hugging Face search requested: '" + filter + "' page " + page);
		}
		try {
			return OperationStatus.of(search.search(kind, filter, page, credentials.token(secretCode)));
		} catch (Throwable e) {
			LOGGER.error("Cannot search Hugging Face for jinfer " + kind + " models", e);
			return OperationStatus.of(e);
		}
	}

	@GetMapping(value = "getJinferRepositoryFiles", produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<List<JinferRemoteFile>> getJinferRepositoryFiles(@RequestParam("kind") JinferModelKind kind,
			@RequestParam("repository") String repository,
			@RequestParam(value = "secretCode", required = false) String secretCode) {
		try {
			return OperationStatus.of(store.repositoryFiles(kind, repository, credentials.token(secretCode)));
		} catch (Throwable e) {
			LOGGER.error("Cannot list the jinfer repository " + repository, e);
			return OperationStatus.of(e);
		}
	}

	@GetMapping(value = "describeJinferModel", produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<JinferRemoteModelInfo> describeJinferModel(@RequestParam("kind") JinferModelKind kind,
			@RequestParam("ref") String ref,
			@RequestParam(value = "secretCode", required = false) String secretCode) {
		try {
			return OperationStatus.of(store.describe(kind, ref, credentials.token(secretCode)));
		} catch (Throwable e) {
			LOGGER.error("Cannot describe the jinfer model " + ref, e);
			return OperationStatus.of(e);
		}
	}

	@PostMapping(value = "startJinferDownload", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<JinferDownloadStatus> startJinferDownload(@RequestBody JinferDownloadRequest request) {
		LOGGER.info("jinfer " + request.getKind() + " download requested: " + request.getRef() + " companions "
				+ request.getCompanions());
		try {
			return OperationStatus.of(downloads.start(request.getKind(), request.getRef(), request.getCompanions(),
					request.getSecretCode()));
		} catch (Throwable e) {
			LOGGER.error("Cannot start the jinfer download of " + request.getRef(), e);
			return OperationStatus.of(e);
		}
	}

	@GetMapping(value = "getJinferDownloadStatus", produces = MediaType.APPLICATION_JSON_VALUE)
	public JinferDownloadStatus getJinferDownloadStatus(@RequestParam("kind") JinferModelKind kind,
			@RequestParam("ref") String ref) {
		return downloads.status(kind, ref);
	}

	@GetMapping(value = "getJinferDownloads", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<JinferDownloadStatus> getJinferDownloads() {
		return downloads.all();
	}

	/**
	 * The companion files a downloaded model loads with: those jinfer declares for its architecture,
	 * each with the files of its repository folder that can serve it; the request's companions are
	 * those the configuration names. Empty for a model not downloaded on this node.
	 */
	@PostMapping(value = "describeJinferModelCompanions", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<List<JinferModelCompanion>> describeJinferModelCompanions(
			@RequestBody JinferDownloadRequest request) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + request.getKind() + " companions asked for " + request.getRef() + " naming "
					+ request.getCompanions());
		}
		try {
			final List<JinferModelCompanion> described = store.findCached(request.getKind(), request.getRef())
					.map(model -> companions.describe(request.getKind(), model, request.getCompanions()))
					.orElse(List.of());
			return OperationStatus.of(described);
		} catch (Throwable e) {
			LOGGER.error("Cannot describe the companions of the jinfer model " + request.getRef(), e);
			return OperationStatus.of(e);
		}
	}

	@PostMapping(value = "removeJinferCachedModel", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<Boolean> removeJinferCachedModel(@RequestBody JinferDownloadRequest request) {
		LOGGER.info("jinfer " + request.getKind() + " model removal requested: " + request.getRef());
		try {
			return hub.remove(request.getKind(), request.getRef());
		} catch (Throwable e) {
			LOGGER.error("Cannot remove the jinfer model " + request.getRef(), e);
			return OperationStatus.of(e);
		}
	}
}
