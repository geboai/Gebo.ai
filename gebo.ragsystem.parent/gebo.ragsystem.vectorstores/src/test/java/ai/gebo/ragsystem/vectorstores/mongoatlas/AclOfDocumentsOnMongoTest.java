/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.mongoatlas;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract;

/**
 * Changes the ACL of vectors stored as Spring AI stores them for Atlas, on an ordinary
 * MongoDB: only the searches need Atlas. Skipped where docker is not available.
 */
@Tag("containers")
@Testcontainers(disabledWithoutDocker = true)
class AclOfDocumentsOnMongoTest {
	@Container
	static final GenericContainer<?> MONGO = new GenericContainer<>(DockerImageName.parse("mongo:8.2"))
			.withExposedPorts(27017);

	@Test
	void theAclOfVectorsChangesByDocument() throws Exception {
		try (MongoClient client = MongoClients
				.create("mongodb://" + MONGO.getHost() + ":" + MONGO.getMappedPort(27017))) {
			final MongoTemplate mongo = new MongoTemplate(client, "test");
			final List<Document> vectors = AclOfDocumentsContract.vectors();
			for (Document vector : vectors) {
				mongo.save(new org.bson.Document(Map.of("_id", vector.getId(), "content", vector.getText(), "metadata",
						vector.getMetadata(), "embedding", List.of(1d, 0.5d))), "vectors");
			}
			final MongoDBAtlasExtendedVectorStore store = new MongoDBAtlasExtendedVectorStore(null, mongo, "vectors");
			store.ensureDocumentIndex();

			AclOfDocumentsContract.byDocument(store, vectors);

			assertTrue(mongo.indexOps("vectors").getIndexInfo().stream()
					.anyMatch(x -> x.isIndexForFields(List.of(MongoDBAtlasExtendedVectorStore.DOCUMENT))));
		}
	}
}
