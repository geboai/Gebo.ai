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

import ai.gebo.llms.abstraction.layer.vectorstores.IGExtendedVectorStore;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract.CountingEmbeddings;

/** The searches of a real Atlas find the vectors by the ACL they were given last. */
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
			MongoDBAtlasSearchIndexReconciler.reconcile(mongo, embeddings, "vectors", "vectors-index", "embedding",
					DocumentMetaInfos.ALL_ATTRIBUTES);
			try (IGExtendedVectorStore store = new MongoDBAtlasExtendedVectorStore(
					MongoDBAtlasVectorStore.builder(mongo, embeddings).collectionName("vectors")
							.vectorIndexName("vectors-index").pathName("embedding").build(),
					mongo, "vectors")) {
				final List<Document> vectors = AclOfDocumentsContract.vectors();
				store.add(vectors);
				awaitQueryableIndex(mongo);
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

	private int searches = 0;

	/** Atlas builds the index in the background and refuses the searches until it is ready. */
	private void awaitQueryableIndex(MongoTemplate mongo) throws Exception {
		final long end = System.nanoTime() + Duration.ofSeconds(90).toNanos();
		org.bson.Document index;
		do {
			index = mongo.getCollection("vectors").listSearchIndexes().first();
			if (index != null && index.getBoolean("queryable", false)) {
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
