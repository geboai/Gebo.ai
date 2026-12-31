/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.local;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;

import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract;
import ai.gebo.ragsystem.vectorstores.AclOfDocumentsContract.CountingEmbeddings;
import ai.gebo.ragsystem.vectorstores.local.model.LocalConfig;

/** Changes the ACL of vectors of the embedded store, which keeps the vectors it has. */
class AclOfDocumentsInTheLocalStoreTest {
	@TempDir
	Path directory;

	@Test
	void theAclChangesWithoutEmbeddingAgain() throws Exception {
		final CountingEmbeddings embeddings = new CountingEmbeddings();
		final GeboLocalVectorStore store = new GeboLocalVectorStore(directory.resolve("vectors.json"),
				new LocalConfig(), embeddings);
		final List<Document> vectors = AclOfDocumentsContract.vectors();
		store.add(vectors);
		final int embedded = embeddings.embedded.get();

		AclOfDocumentsContract.byId(store, vectors);
		store.setAclOfDocuments(List.of("kb/p/ds/a.pdf"), List.of(3, 7));
		AclOfDocumentsContract.byDocument(store, vectors);

		assertEquals(embedded, embeddings.embedded.get());
		assertEquals(vectors.size(), store
				.similaritySearch(SearchRequest.builder().query("text").topK(10).similarityThreshold(0.9).build()).size(),
				"the vectors are the ones stored");

		store.flush();
		final GeboLocalVectorStore opened = new GeboLocalVectorStore(directory.resolve("vectors.json"),
				new LocalConfig(), embeddings);
		assertEquals(0, opened.countDocumentsVectorsWithOtherAcl(List.of("kb/p/ds/none.pdf"), List.of(4)));
	}
}
