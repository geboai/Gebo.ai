/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;

import ai.gebo.llms.abstraction.layer.vectorstores.IGExtendedVectorStore;
import ai.gebo.llms.abstraction.layer.vectorstores.model.AclMetadata;
import ai.gebo.llms.abstraction.layer.vectorstores.model.VectorizedFragmentMetadata;
import ai.gebo.model.DocumentMetaInfos;

/** What a change of the ACL of documents must do, the same on every vector store. */
public final class AclOfDocumentsContract {
	/** Embeds every text the same, and counts what it embeds. */
	public static class CountingEmbeddings implements EmbeddingModel {
		public final AtomicInteger embedded = new AtomicInteger();

		@Override
		public EmbeddingResponse call(EmbeddingRequest request) {
			final List<Embedding> out = new ArrayList<>();
			for (int i = 0; i < request.getInstructions().size(); i++) {
				embedded.incrementAndGet();
				out.add(new Embedding(new float[] { 1f, 0.5f }, i));
			}
			return new EmbeddingResponse(out);
		}

		@Override
		public float[] embed(Document document) {
			embedded.incrementAndGet();
			return new float[] { 1f, 0.5f };
		}

		@Override
		public int dimensions() {
			return 2;
		}
	}

	private AclOfDocumentsContract() {
	}

	public static Document vector(String documentCode, List<Integer> acl) {
		final Map<String, Object> metadata = new HashMap<>();
		metadata.put(DocumentMetaInfos.CONTENT_CODE, documentCode);
		metadata.put(DocumentMetaInfos.TITLE, "title of " + documentCode);
		if (acl != null) {
			metadata.put(DocumentMetaInfos.GEBO_ACL_ALIASES, new ArrayList<>(acl));
		}
		return new Document(UUID.randomUUID().toString(), "text of " + documentCode, metadata);
	}

	/** For a store that finds the vectors by document code. */
	public static void byDocument(IGExtendedVectorStore store, List<Document> added) throws Exception {
		assertTrue(store.isAclOfDocumentsSupported());
		final List<String> two = List.of("kb/p/ds/a.pdf", "kb/p/ds/b (1).pdf");
		assertEquals(0, store.countDocumentsVectorsWithOtherAcl(two, List.of(3, 7)), "the order does not count");
		assertEquals(3, store.countDocumentsVectorsWithOtherAcl(two, List.of(7)), "one more is another ACL");
		assertEquals(3, store.countDocumentsVectorsWithOtherAcl(two, List.of(3, 5, 7)), "one less is another ACL");
		assertEquals(3, store.countDocumentsVectorsWithOtherAcl(two, List.of()));
		assertEquals(1, store.countDocumentsVectorsWithOtherAcl(List.of("kb/p/ds/none.pdf"), List.of(3)),
				"no ACL is another one");
		assertEquals(0, store.countDocumentsVectorsWithOtherAcl(List.of("kb/p/ds/none.pdf"), List.of()));

		store.setAclOfDocuments(two, List.of(12, 5));

		assertEquals(0, store.countDocumentsVectorsWithOtherAcl(two, List.of(5, 12)));
		assertEquals(3, store.countDocumentsVectorsWithOtherAcl(two, List.of(3, 7)));
		assertEquals(0, store.countDocumentsVectorsWithOtherAcl(List.of("kb/p/ds/other.pdf"), List.of(3, 7)),
				"the vectors of other documents keep theirs");

		store.setAclOfDocuments(two, List.of());
		assertEquals(0, store.countDocumentsVectorsWithOtherAcl(two, List.of()));
		store.setAclOfDocuments(List.of("kb/p/ds/none.pdf"), List.of(4));
		assertEquals(0, store.countDocumentsVectorsWithOtherAcl(List.of("kb/p/ds/none.pdf"), List.of(4)));
	}

	/** For a store that finds the vectors by id. */
	public static void byId(IGExtendedVectorStore store, List<Document> added) throws Exception {
		final List<String> ids = added.stream().map(Document::getId).toList();
		store.patchMetadataByIds(List.of(
				new VectorizedFragmentMetadata(ids.get(0), Map.of(DocumentMetaInfos.GEBO_ACL_ALIASES, List.of(12, 5))),
				new VectorizedFragmentMetadata(UUID.randomUUID().toString(),
						Map.of(DocumentMetaInfos.GEBO_ACL_ALIASES, List.of(1)))));

		final Map<String, Map<String, Object>> read = new HashMap<>();
		store.readMetadataByIds(ids).forEach(x -> read.put(x.getId(), x.getMetadata()));
		assertEquals(ids.size(), read.size());
		assertTrue(AclMetadata.isAcl(read.get(ids.get(0)), List.of(5, 12)), read.toString());
		assertTrue(AclMetadata.isAcl(read.get(ids.get(1)), List.of(3, 7)), read.toString());
		assertEquals("title of kb/p/ds/a.pdf", read.get(ids.get(0)).get(DocumentMetaInfos.TITLE));
		assertEquals(added.get(0).getMetadata().keySet(), read.get(ids.get(0)).keySet(), "the metadata and only them");
	}

	public static List<Document> vectors() {
		return List.of(vector("kb/p/ds/a.pdf", List.of(3, 7)), vector("kb/p/ds/a.pdf", List.of(7, 3)),
				vector("kb/p/ds/b (1).pdf", List.of(3, 7)), vector("kb/p/ds/other.pdf", List.of(3, 7)),
				vector("kb/p/ds/none.pdf", null));
	}
}
