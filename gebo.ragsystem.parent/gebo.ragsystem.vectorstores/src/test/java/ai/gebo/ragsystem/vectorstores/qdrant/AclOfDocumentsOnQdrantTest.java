/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.qdrant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.llms.abstraction.layer.vectorstores.IGExtendedVectorStore;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract.CountingEmbeddings;
import ai.gebo.ragsystem.vectorstores.qdrant.model.QdrantConfig;

/** Changes the ACL of vectors of a real Qdrant. Skipped where docker is not available. */
@Tag("containers")
@Testcontainers(disabledWithoutDocker = true)
class AclOfDocumentsOnQdrantTest {
	@Container
	static final GenericContainer<?> QDRANT = new GenericContainer<>(DockerImageName.parse("qdrant/qdrant:v1"))
			.withExposedPorts(6333, 6334).waitingFor(Wait.forHttp("/readyz").forPort(6333));

	@Test
	void theAclOfVectorsChangesByDocument() throws Exception {
		final QdrantConfig config = new QdrantConfig();
		config.setHost(QDRANT.getHost());
		config.setPort(QDRANT.getMappedPort(6334));
		config.setTls(false);
		final GBaseEmbeddingModelConfig<?> model = new GBaseEmbeddingModelConfig<>();
		model.setCode("vectors");
		final CountingEmbeddings embeddings = new CountingEmbeddings();
		try (IGExtendedVectorStore store = new QdrantVectorStoreFactory(config).create(model, embeddings)) {
			final List<Document> vectors = AclOfDocumentsContract.vectors();
			store.add(vectors);
			final int embedded = embeddings.embedded.get();

			AclOfDocumentsContract.byDocument(store, vectors);

			assertEquals(embedded, embeddings.embedded.get());
		}
	}
}
