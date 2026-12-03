/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.opensearch.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.hc.core5.http.HttpHost;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch._types.Refresh;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.opensearch.core.search.Hit;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import ai.gebo.architecture.fulltext.model.FullTextChunk;
import ai.gebo.architecture.fulltext.model.FullTextDocument;
import ai.gebo.architecture.opensearch.service.impl.OpenSearchFullTextChunkIndexService;
import ai.gebo.model.DocumentMetaInfos;

/**
 * Runs the in-place ACL change on a real OpenSearch: the index as the bootstrap makes
 * it, chunks as the indexer writes them, the Painless script of the change, and the
 * ACL filter of the searches ({@code terms} on {@code acl_aliases}). Skipped where
 * docker is not available.
 */
@Testcontainers(disabledWithoutDocker = true)
class FullTextAclOnARealIndexTest {
	private static final String INDEX = "kb_chunks";
	private static final String DOC_A = "kbsource:kb/p/s/a.pdf";
	private static final String DOC_B = "kbsource:kb/p/s/b.pdf";

	@Container
	static final GenericContainer<?> OPENSEARCH = new GenericContainer<>(
			DockerImageName.parse("opensearchproject/opensearch:3"))
			.withEnv("discovery.type", "single-node").withEnv("DISABLE_SECURITY_PLUGIN", "true")
			.withEnv("DISABLE_INSTALL_DEMO_CONFIG", "true").withEnv("OPENSEARCH_JAVA_OPTS", "-Xms512m -Xmx512m")
			.withExposedPorts(9200)
			.waitingFor(Wait.forHttp("/_cluster/health").forPort(9200).forStatusCode(200))
			.withStartupTimeout(Duration.ofMinutes(4));

	private static OpenSearchClient client;
	private OpenSearchFullTextChunkIndexService service;

	@BeforeAll
	static void connect() throws Exception {
		// the transport handles gzip itself, as in OpenSearchInitialization
		client = new OpenSearchClient(ApacheHttpClient5TransportBuilder
				.builder(new HttpHost("http", OPENSEARCH.getHost(), OPENSEARCH.getMappedPort(9200)))
				.setHttpClientConfigCallback(b -> b.disableContentCompression()).build());
	}

	@AfterAll
	static void disconnect() throws Exception {
		if (client != null) {
			client._transport().close();
		}
	}

	@BeforeEach
	void freshIndex() throws Exception {
		if (client.indices().exists(e -> e.index(INDEX)).value()) {
			client.indices().delete(d -> d.index(INDEX));
		}
		OpenSearchIndexBootstrapConfig.ensureKbChunksIndex(client, INDEX);
		service = new OpenSearchFullTextChunkIndexService(client);
		service.bulkUpsertChunks(List.of(chunk(DOC_A, "a1", List.of(7, 3)), chunk(DOC_A, "a2", List.of(3, 7)),
				chunk(DOC_B, "b1", List.of(3, 7))));
		client.indices().refresh(r -> r.index(INDEX));
	}

	private static FullTextChunk chunk(String documentCode, String id, List<Integer> acl) {
		FullTextDocument document = new FullTextDocument();
		document.setCode(documentCode);
		document.setTitle(documentCode);
		Map<String, Object> meta = new HashMap<>();
		meta.put(DocumentMetaInfos.GEBO_ACL_ALIASES, new ArrayList<>(acl));
		meta.put(DocumentMetaInfos.CONTENT_CODE, documentCode.substring("kbsource:".length()));
		FullTextChunk chunk = new FullTextChunk();
		chunk.setId(id);
		chunk.setContent("the text of " + id);
		chunk.setDocument(document);
		chunk.setMetaData(meta);
		return chunk;
	}

	@SuppressWarnings("rawtypes")
	private Map<String, Map> sources() throws Exception {
		SearchResponse<Map> response = client.search(s -> s.index(INDEX).size(100), Map.class);
		Map<String, Map> out = new HashMap<>();
		for (Hit<Map> hit : response.hits().hits()) {
			out.put(hit.id(), hit.source());
		}
		return out;
	}

	/** The chunk ids the ACL filter of the searches lets an alias see. */
	@SuppressWarnings("rawtypes")
	private List<String> visibleTo(int alias) throws Exception {
		SearchResponse<Map> response = client.search(s -> s.index(INDEX).size(100)
				.query(q -> q.bool(b -> b.filter(f -> f.terms(t -> t.field("acl_aliases")
						.terms(v -> v.value(List.of(FieldValue.of(alias)))))))),
				Map.class);
		return response.hits().hits().stream().map(Hit::id).sorted().toList();
	}

	@Test
	void theIndexMapsTheAclAsLongAndTheIndexerWritesItSorted() throws Exception {
		assertEquals(List.of(3, 7), sources().get("a1").get("acl_aliases"));
		assertEquals(List.of("a1", "a2", "b1"), visibleTo(7));
	}

	@SuppressWarnings("rawtypes")
	@Test
	void anAclChangeReachesOnlyTheChunksOfItsDocumentInBothPlaces() throws Exception {
		assertEquals(2L, service.updateAclAliases(DOC_A, List.of(12, 5, 12)));

		Map<String, Map> sources = sources();
		for (String id : List.of("a1", "a2")) {
			assertEquals(List.of(5, 12), sources.get(id).get("acl_aliases"));
			assertEquals(List.of(5, 12), ((Map) sources.get(id).get("meta")).get(DocumentMetaInfos.GEBO_ACL_ALIASES));
		}
		assertEquals(List.of(3, 7), sources.get("b1").get("acl_aliases"));
		assertEquals(List.of("a1", "a2"), visibleTo(12));
		assertEquals(List.of("b1"), visibleTo(7));
	}

	@Test
	void theSameAclAgainChangesNothing() throws Exception {
		assertEquals(0L, service.updateAclAliases(DOC_A, List.of(7, 3)));
	}

	@SuppressWarnings("rawtypes")
	@Test
	void noAclRemovesItFromBothPlaces() throws Exception {
		assertEquals(2L, service.updateAclAliases(DOC_A, List.of()));

		Map<String, Map> sources = sources();
		assertNull(sources.get("a1").get("acl_aliases"));
		assertFalse(((Map) sources.get("a1").get("meta")).containsKey(DocumentMetaInfos.GEBO_ACL_ALIASES));
		assertEquals(List.of("b1"), visibleTo(3));
		assertEquals(0L, service.updateAclAliases(DOC_A, null));
	}

	@Test
	void aDocumentWithoutChunksIsNoError() throws Exception {
		assertEquals(0L, service.updateAclAliases("kbsource:kb/p/s/none.pdf", List.of(1)));
	}

	@Test
	void anIndexMadeWithoutTheAclMappingGetsItAtStart() throws Exception {
		client.indices().delete(d -> d.index(INDEX));
		client.indices().create(c -> c.index(INDEX).mappings(m -> m.properties("content", p -> p.text(t -> t))));

		OpenSearchIndexBootstrapConfig.ensureAclAliasesMapping(client, INDEX);

		assertEquals(true, client.indices().getMapping(g -> g.index(INDEX)).result().get(INDEX).mappings()
				.properties().get("acl_aliases").isLong());
	}
}
