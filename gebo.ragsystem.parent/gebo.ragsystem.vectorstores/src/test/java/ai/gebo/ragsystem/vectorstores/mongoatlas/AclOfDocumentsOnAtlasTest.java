/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.mongoatlas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.mongodb.atlas.MongoDBAtlasVectorStore;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.llms.abstraction.layer.vectorstores.IGExtendedVectorStore;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract.CountingEmbeddings;

/** The searches of a real Atlas find the stored vectors, by the ACL they were given last. */
@Tag("containers")
@Testcontainers(disabledWithoutDocker = true)
class AclOfDocumentsOnAtlasTest {
	@Container
	static final GenericContainer<?> ATLAS = new GenericContainer<>(
			DockerImageName.parse("mongodb/mongodb-atlas-local:8.0")).withExposedPorts(27017)
			.waitingFor(Wait.forHealthcheck().withStartupTimeout(Duration.ofMinutes(3)));

	@Test
	void theSearchesFollowTheAclOfTheVectors() throws Exception {
		try (MongoClient client = MongoClients.create("mongodb://" + ATLAS.getHost() + ":"
				+ ATLAS.getMappedPort(27017) + "/?directConnection=true")) {
			final MongoTemplate mongo = new MongoTemplate(client, "test");
			final CountingEmbeddings embeddings = new CountingEmbeddings();
			try (IGExtendedVectorStore store = new MongoDBAtlasVectorStoreFactory(mongo).create(model("vectors"),
					embeddings)) {
				final List<Document> vectors = AclOfDocumentsContract.vectors();
				store.add(vectors);
				awaitIndexOn(mongo, "vectors", "embedding");
				awaitFoundWith(store, 7, Set.of("kb/p/ds/a.pdf", "kb/p/ds/b (1).pdf", "kb/p/ds/other.pdf"));
				final int embedded = embeddings.embedded.get();
				searches = 0;

				store.setAclOfDocuments(List.of("kb/p/ds/a.pdf", "kb/p/ds/b (1).pdf"), List.of(12, 5));

				awaitFoundWith(store, 12, Set.of("kb/p/ds/a.pdf", "kb/p/ds/b (1).pdf"));
				awaitFoundWith(store, 7, Set.of("kb/p/ds/other.pdf"));

				store.setAclOfDocuments(List.of("kb/p/ds/a.pdf", "kb/p/ds/b (1).pdf"), List.of(3, 7));
				AclOfDocumentsContract.byDocument(store, vectors);
				assertEquals(embedded + searches, embeddings.embedded.get(), "only the searches embed their text");
			}
		}
	}

	/** An installation of before: its index is on a field no vector is in, and is corrected at the start. */
	@Test
	void anIndexOnAnotherFieldIsPointedToTheVectorsAlreadyStored() throws Exception {
		try (MongoClient client = MongoClients.create("mongodb://" + ATLAS.getHost() + ":"
				+ ATLAS.getMappedPort(27017) + "/?directConnection=true")) {
			final MongoTemplate mongo = new MongoTemplate(client, "test");
			final CountingEmbeddings embeddings = new CountingEmbeddings();
			MongoDBAtlasSearchIndexReconciler.reconcile(mongo, embeddings, "old", "old-index", "old-embed-path",
					DocumentMetaInfos.ALL_ATTRIBUTES);
			MongoDBAtlasVectorStore.builder(mongo, embeddings).collectionName("old").vectorIndexName("old-index")
					.pathName("old-embed-path").build().add(AclOfDocumentsContract.vectors());
			awaitIndexOn(mongo, "old", "old-embed-path");
			final int embedded = embeddings.embedded.get();

			try (IGExtendedVectorStore store = new MongoDBAtlasVectorStoreFactory(mongo).create(model("old"),
					embeddings)) {
				assertEquals(embedded, embeddings.embedded.get(), "no document is embedded again");
				awaitIndexOn(mongo, "old", "embedding");
				awaitFoundWith(store, 7, Set.of("kb/p/ds/a.pdf", "kb/p/ds/b (1).pdf", "kb/p/ds/other.pdf"));
			}
			assertEquals(List.of(), MongoDBAtlasSearchIndexReconciler.reconcile(mongo, embeddings, "old", "old-index",
					"embedding", DocumentMetaInfos.ALL_ATTRIBUTES), "the filter fields are all still there");
		}
	}

	private static GBaseEmbeddingModelConfig<?> model(String code) {
		final GBaseEmbeddingModelConfig<?> model = new GBaseEmbeddingModelConfig<>();
		model.setCode(code);
		return model;
	}

	private int searches = 0;

	/** Atlas builds the index in the background and refuses the searches until it is ready. */
	private void awaitIndexOn(MongoTemplate mongo, String collection, String path) throws Exception {
		final long end = System.nanoTime() + Duration.ofSeconds(90).toNanos();
		org.bson.Document index;
		do {
			index = mongo.getCollection(collection).listSearchIndexes().first();
			if (index != null && index.getBoolean("queryable", false) && "READY".equals(index.getString("status"))
					&& index.get("latestDefinition", org.bson.Document.class)
							.getList("fields", org.bson.Document.class).stream()
							.anyMatch(x -> path.equals(x.getString("path")))) {
				return;
			}
			Thread.sleep(500);
		} while (System.nanoTime() < end);
		fail("the vector index is not ready to be searched: " + index);
	}

	/** Atlas follows the collection with a short delay. */
	private void awaitFoundWith(IGExtendedVectorStore store, int acl, Set<String> documents) throws Exception {
		final long end = System.nanoTime() + Duration.ofSeconds(90).toNanos();
		Set<String> found;
		do {
			searches++;
			found = new TreeSet<>();
			for (Document x : store.similaritySearch(SearchRequest.builder().query("text").topK(20)
					.similarityThresholdAll()
					.filterExpression(
							new FilterExpressionBuilder().in(DocumentMetaInfos.GEBO_ACL_ALIASES, acl).build())
					.build())) {
				found.add((String) x.getMetadata().get(DocumentMetaInfos.CONTENT_CODE));
			}
			if (found.equals(documents)) {
				return;
			}
			Thread.sleep(500);
		} while (System.nanoTime() < end);
		assertEquals(documents, found, "found with the ACL " + acl);
	}
}
