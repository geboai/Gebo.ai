/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package org.springframework.ai.vectorstore;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Changes the metadata of a vector of a {@link SimpleVectorStore} keeping the vector
 * itself, which Spring AI holds in a type of this package only: adding the document
 * again would embed it again.
 */
public final class SimpleVectorStoreMetadata {
	private SimpleVectorStoreMetadata() {
	}

	/** Merges the metadata into those of the vector; false when there is no such vector. */
	public static boolean merge(Map<String, ?> store, String id, Map<String, Object> metadata) {
		@SuppressWarnings("unchecked")
		final Map<String, SimpleVectorStoreContent> vectors = (Map<String, SimpleVectorStoreContent>) store;
		return vectors.computeIfPresent(id, (key, stored) -> {
			final Map<String, Object> merged = new LinkedHashMap<>(stored.getMetadata());
			merged.putAll(metadata);
			return new SimpleVectorStoreContent(stored.getId(), stored.getText(), merged, stored.getEmbedding());
		}) != null;
	}
}
