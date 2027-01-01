/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.redis;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import ai.gebo.llms.abstraction.layer.model.GBaseEmbeddingModelConfig;
import ai.gebo.llms.abstraction.layer.vectorstores.IGExtendedVectorStore;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract;
import ai.gebo.ragsystem.vectorstores.redis.model.RedisConfig;

/** Changes the ACL of vectors of a real Redis. Skipped where docker is not available. */
@Tag("containers")
@Testcontainers(disabledWithoutDocker = true)
class AclOfDocumentsOnRedisTest {
	@Container
	static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:8.12-alpine"))
			.withExposedPorts(6379);

	@Test
	void theAclOfVectorsChangesById() throws Exception {
		final RedisConfig config = new RedisConfig();
		config.setHost(REDIS.getHost());
		config.setPort(REDIS.getMappedPort(6379));
		final GBaseEmbeddingModelConfig<?> model = new GBaseEmbeddingModelConfig<>();
		model.setCode("vectors");
		final IGExtendedVectorStore store = new RedisVectorStoreFactory(config).create(model,
				new AclOfDocumentsContract.CountingEmbeddings());
		final List<Document> vectors = AclOfDocumentsContract.vectors();
		store.add(vectors);

		AclOfDocumentsContract.byId(store, vectors);
	}
}
