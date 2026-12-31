/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ragsystem.vectorstores.mongoatlas;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.mongodb.MongoCommandException;
import com.mongodb.client.MongoCollection;

import ai.gebo.model.DocumentMetaInfos;
import lombok.experimental.UtilityClass;

/**
 * Keeps the MongoDB Atlas vector search index of a vector store in step with the
 * metadata the platform filters on ({@link DocumentMetaInfos#ALL_ATTRIBUTES}):
 * creates the index when it is missing, as Spring AI defines it, and adds to an
 * existing one the {@code filter} fields it lacks - the keys added after it was
 * created. An existing index whose vector field is not the one of the vectors (the
 * versions before 2.0.0 declared another, and no search found anything) is pointed to
 * it: Atlas builds it again from the vectors already stored. Spring AI never alters an index, and a filter on a path the index does not
 * declare is an error. Only Atlas (or a {@code mongot}) serves search indexes: on a
 * plain {@code mongod} this logs a warning and changes nothing.
 */
@UtilityClass
public class MongoDBAtlasSearchIndexReconciler {
	private static final Logger LOGGER = LoggerFactory.getLogger(MongoDBAtlasSearchIndexReconciler.class);
	static final String METADATA_PREFIX = "metadata.";
	static final String FIELDS = "fields";
	static final String FILTER = "filter";
	static final String VECTOR = "vector";
	/** How long the start waits for an index to be dropped, before leaving its creation to the next one. */
	private static final Duration DROP_PATIENCE = Duration.ofMinutes(1);

	/**
	 * Creates or completes the index; a failure is logged, the store is used as it is.
	 *
	 * @return the metadata fields added to an existing index
	 */
	public static List<String> reconcile(MongoTemplate mongoTemplate, EmbeddingModel embeddingModel,
			String collectionName, String indexName, String embeddingPath, List<String> fields) {
		try {
			if (!mongoTemplate.collectionExists(collectionName)) {
				mongoTemplate.createCollection(collectionName);
			}
			final MongoCollection<Document> collection = mongoTemplate.getCollection(collectionName);
			final Document index = collection.listSearchIndexes().name(indexName).first();
			if (index == null) {
				final List<Document> definition = new ArrayList<>();
				definition.add(new Document("type", VECTOR).append("path", embeddingPath)
						.append("numDimensions", embeddingModel.dimensions()).append("similarity", "cosine"));
				for (String field : fields) {
					definition.add(filter(field));
				}
				create(mongoTemplate, collectionName, indexName, definition);
				LOGGER.info("MongoDB Atlas vector search index " + indexName + " created with " + fields.size()
						+ " metadata filter field(s)");
				return List.of();
			}
			final Document latest = index.get("latestDefinition", Document.class);
			final List<Document> existing = latest != null ? latest.getList(FIELDS, Document.class, List.of())
					: List.of();
			final Set<String> declared = new LinkedHashSet<>();
			for (Document field : existing) {
				if (FILTER.equals(field.getString("type")) && field.getString("path") != null) {
					declared.add(field.getString("path"));
				}
			}
			final List<String> missing = new ArrayList<>();
			for (String field : fields) {
				if (!declared.contains(METADATA_PREFIX + field)) {
					missing.add(field);
				}
			}
			final List<Document> completed = withVectorField(existing, embeddingPath);
			final boolean vectorFieldChanged = !completed.equals(existing);
			if (missing.isEmpty() && !vectorFieldChanged) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("MongoDB Atlas vector search index " + indexName + " declares every metadata field");
				}
				return List.of();
			}
			for (String field : missing) {
				completed.add(filter(field));
			}
			try {
				collection.updateSearchIndex(indexName, new Document(FIELDS, completed));
			} catch (MongoCommandException refused) {
				if (!vectorFieldChanged) {
					throw refused;
				}
				// some servers (the local Atlas) update no vector index: this one never found
				// a vector, nothing is lost in making it again
				LOGGER.info("MongoDB Atlas vector search index " + indexName + " is made again, its update is refused: "
						+ refused.getErrorMessage());
				if (!drop(collection, indexName)) {
					LOGGER.warn("MongoDB Atlas vector search index " + indexName
							+ " is still being dropped: it is created at the next start, no search finds anything until then");
					return List.of();
				}
				create(mongoTemplate, collectionName, indexName, completed);
			}
			if (vectorFieldChanged) {
				LOGGER.info("MongoDB Atlas vector search index " + indexName + ": its vector field is now "
						+ embeddingPath + ", the searches find the stored vectors when Atlas has built it again");
			}
			if (!missing.isEmpty()) {
				LOGGER.info("MongoDB Atlas vector search index " + indexName + ": added the metadata filter field(s) "
						+ missing);
			}
			return missing;
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot create or complete the MongoDB Atlas vector search index " + indexName
					+ ": a metadata field it lacks has to be added by hand as a filter field on metadata.<KEY>: "
					+ e.getMessage());
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Atlas index reconciliation failure", e);
			}
			return List.of();
		}
	}

	private static void create(MongoTemplate mongoTemplate, String collectionName, String indexName,
			List<Document> fields) {
		mongoTemplate.executeCommand(new Document("createSearchIndexes", collectionName).append("indexes",
				List.of(new Document("name", indexName).append("type", "vectorSearch").append("definition",
						new Document(FIELDS, fields)))));
	}

	/** Atlas drops an index in the background: true when it is gone. */
	private static boolean drop(MongoCollection<Document> collection, String indexName) {
		collection.dropSearchIndex(indexName);
		final long end = System.nanoTime() + DROP_PATIENCE.toNanos();
		while (collection.listSearchIndexes().name(indexName).first() != null) {
			if (System.nanoTime() > end) {
				return false;
			}
			try {
				Thread.sleep(500);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return false;
			}
		}
		return true;
	}

	/** The fields of an index with its vector field on the path of the vectors; a copy. */
	private static List<Document> withVectorField(List<Document> fields, String embeddingPath) {
		final List<Document> out = new ArrayList<>();
		for (Document field : fields) {
			out.add(VECTOR.equals(field.getString("type")) ? new Document(field).append("path", embeddingPath) : field);
		}
		return out;
	}

	private static Document filter(String field) {
		return new Document("type", FILTER).append("path", METADATA_PREFIX + field);
	}
}
