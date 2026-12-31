/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.architecture.opensearch.service.impl;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import ai.gebo.acl.IGIngestedChunksAclUpdater;
import ai.gebo.architecture.fulltext.service.IGFullTextIngestionService;
import lombok.AllArgsConstructor;

/** Changes the ACL of the chunks of documents in the full-text index, when there is one. */
@ConditionalOnProperty(prefix = "ai.gebo.opensearch", name = "enabled", havingValue = "true")
@Component
@AllArgsConstructor
public class FullTextIndexAclUpdater implements IGIngestedChunksAclUpdater {
	private final OpenSearchFullTextChunkIndexService indexService;

	@Override
	public StoreKind getStoreKind() {
		return StoreKind.FULL_TEXT;
	}

	private static List<String> indexed(List<String> documentCodes) {
		return documentCodes.stream().map(code -> IGFullTextIngestionService.KBSOURCE + code).toList();
	}

	@Override
	public void setAcl(List<String> documentCodes, List<Integer> aclAliases) throws Exception {
		indexService.setAclOfDocuments(indexed(documentCodes), aclAliases);
	}

	@Override
	public long countWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases) throws Exception {
		return indexService.countWithOtherAcl(indexed(documentCodes), aclAliases);
	}
}
