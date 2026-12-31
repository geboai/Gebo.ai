/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.chunksacl.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.acl.IGIngestedChunksAclUpdater;
import ai.gebo.acl.IGIngestedChunksAclUpdater.StoreKind;
import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.microservices.cluster.chunksacl.IngestedChunksAcl;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Changes the ACL of the chunks in the stores of this service, for the content
 * services: only the services of the cluster are answered.
 */
@RestController
@RequestMapping("${ai.gebo.acl.contents-update.chunks-cluster-base-path:api/cluster/IngestedChunksAclController}")
public class IngestedChunksAclClusterController {
	private static final Logger LOGGER = LoggerFactory.getLogger(IngestedChunksAclClusterController.class);

	private final ObjectProvider<IGIngestedChunksAclUpdater> stores;
	private final GeboClusterParticipants participants;

	public IngestedChunksAclClusterController(ObjectProvider<IGIngestedChunksAclUpdater> stores,
			GeboClusterParticipants participants) {
		this.stores = stores;
		this.participants = participants;
	}

	private List<IGIngestedChunksAclUpdater> storesOf(StoreKind kind) {
		return stores.stream().filter(x -> x.getStoreKind() == kind).toList();
	}

	/**
	 * Writes the ACL on the chunks of the documents.
	 *
	 * @return false when this service has no store of that kind, as with the full-text
	 *         index switched off
	 */
	@PostMapping(value = "setIngestedChunksAcl", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public boolean infrastructureSetIngestedChunksAcl(@RequestBody IngestedChunksAcl chunks, HttpServletRequest request)
			throws Exception {
		ClusterParticipantsGuard.check(participants, request);
		final List<IGIngestedChunksAclUpdater> updaters = storesOf(chunks.store());
		LOGGER.debug("ACL of the chunks of {} documents, in {} store(s) of kind {}", chunks.documentCodes().size(),
				updaters.size(), chunks.store());
		LOGGER.trace("Chunks ACL: {}", chunks);
		for (IGIngestedChunksAclUpdater updater : updaters) {
			updater.setAcl(chunks.documentCodes(), chunks.aclAliases());
		}
		return !updaters.isEmpty();
	}

	/** How many chunks of the documents have another ACL. */
	@PostMapping(value = "countIngestedChunksWithOtherAcl", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public long infrastructureCountIngestedChunksWithOtherAcl(@RequestBody IngestedChunksAcl chunks,
			HttpServletRequest request) throws Exception {
		ClusterParticipantsGuard.check(participants, request);
		long count = 0;
		for (IGIngestedChunksAclUpdater updater : storesOf(chunks.store())) {
			count += updater.countWithOtherAcl(chunks.documentCodes(), chunks.aclAliases());
		}
		LOGGER.debug("Chunks of {} documents with another ACL in the stores of kind {}: {}",
				chunks.documentCodes().size(), chunks.store(), count);
		return count;
	}
}
