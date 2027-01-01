/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.qdrant;

import static io.qdrant.client.ConditionFactory.matchKeyword;
import static io.qdrant.client.PointIdFactory.id;
import static io.qdrant.client.ValueFactory.value;
import static io.qdrant.client.VectorsFactory.vectors;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import ai.gebo.model.DocumentMetaInfos;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.PayloadSchemaInfo;
import io.qdrant.client.grpc.Collections.PayloadSchemaType;
import io.qdrant.client.grpc.Collections.VectorParams;
import io.qdrant.client.grpc.Common.Filter;
import io.qdrant.client.grpc.Points.PointStruct;

/**
 * Runs the creation of the payload indexes on a real Qdrant. Skipped where docker is
 * not available.
 */
@Tag("containers")
@Testcontainers(disabledWithoutDocker = true)
class QdrantPayloadIndexesTest {
	@Container
	static final GenericContainer<?> QDRANT = new GenericContainer<>(DockerImageName.parse("qdrant/qdrant:v1"))
			.withExposedPorts(6333, 6334).waitingFor(Wait.forHttp("/readyz").forPort(6333));

	private static QdrantClient connect() {
		return new QdrantClient(
				QdrantGrpcClient.newBuilder(QDRANT.getHost(), QDRANT.getMappedPort(6334), false).build());
	}

	private static PointStruct vector(long number, String dataSource) {
		return PointStruct.newBuilder().setId(id(number)).setVectors(vectors(1f, 0f))
				.putAllPayload(Map.of(DocumentMetaInfos.PROJECT_ENDPOINT_CODE, value(dataSource))).build();
	}

	@Test
	void theVectorsAreIndexedByDocumentAndDataSourceOnce() throws Exception {
		try (QdrantClient client = connect()) {
			client.createCollectionAsync("vectors",
					VectorParams.newBuilder().setSize(2).setDistance(Distance.Cosine).build()).get();
			// written before the indexes: a collection of an earlier version
			client.upsertAsync("vectors", List.of(vector(1, "ds-1"), vector(2, "ds-2"))).get();

			QdrantPayloadIndexes.ensure(client, "vectors");
			QdrantPayloadIndexes.ensure(client, "vectors");

			// Qdrant builds them after it answered
			Map<String, PayloadSchemaInfo> indexes = Map.of();
			for (int i = 0; i < 100 && indexes.size() < QdrantPayloadIndexes.KEYWORDS.size(); i++) {
				Thread.sleep(100);
				indexes = client.getCollectionInfoAsync("vectors").get().getPayloadSchemaMap();
			}
			for (String field : QdrantPayloadIndexes.KEYWORDS) {
				assertEquals(PayloadSchemaType.Keyword, indexes.get(field).getDataType(), field);
			}
			assertEquals(1l, client.countAsync("vectors",
					Filter.newBuilder().addMust(matchKeyword(DocumentMetaInfos.PROJECT_ENDPOINT_CODE, "ds-1")).build(),
					true).get());
		}
	}

	@Test
	void aCollectionThatCannotBeIndexedDoesNotStopTheStart() {
		try (QdrantClient client = connect()) {
			assertDoesNotThrow(() -> QdrantPayloadIndexes.ensure(client, "missing"));
		}
	}
}
