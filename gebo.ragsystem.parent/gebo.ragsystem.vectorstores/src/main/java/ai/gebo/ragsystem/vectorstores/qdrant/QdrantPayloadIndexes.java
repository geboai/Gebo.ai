/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.qdrant;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.model.DocumentMetaInfos;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections.PayloadSchemaInfo;
import io.qdrant.client.grpc.Collections.PayloadSchemaType;
import lombok.experimental.UtilityClass;

/**
 * The payload indexes of a Qdrant collection on the metadata its vectors are found
 * by, the document and the data source: without them a filter reads every point.
 */
@UtilityClass
class QdrantPayloadIndexes {
	private static final Logger LOGGER = LoggerFactory.getLogger(QdrantPayloadIndexes.class);
	static final List<String> KEYWORDS = List.of(DocumentMetaInfos.CONTENT_CODE,
			DocumentMetaInfos.PROJECT_ENDPOINT_CODE);

	/**
	 * Creates the missing ones, without waiting for Qdrant to build them. Never fails:
	 * a filter gives the same results without its index, only slower.
	 */
	static void ensure(QdrantClient client, String collectionName) {
		try {
			final Map<String, PayloadSchemaInfo> existing = client.getCollectionInfoAsync(collectionName).get()
					.getPayloadSchemaMap();
			for (String field : KEYWORDS) {
				if (existing.containsKey(field)) {
					LOGGER.debug("Qdrant collection {}: {} is indexed already", collectionName, field);
					continue;
				}
				client.createPayloadIndexAsync(collectionName, field, PayloadSchemaType.Keyword, null, false, null,
						null).get();
				LOGGER.info("Qdrant collection {}: index on {} asked", collectionName, field);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			LOGGER.warn("Qdrant collection " + collectionName + ": interrupted creating its payload indexes");
		} catch (Exception e) {
			LOGGER.warn("Qdrant collection " + collectionName
					+ ": could not create its payload indexes, the filters on documents and data sources stay slow", e);
		}
	}
}
