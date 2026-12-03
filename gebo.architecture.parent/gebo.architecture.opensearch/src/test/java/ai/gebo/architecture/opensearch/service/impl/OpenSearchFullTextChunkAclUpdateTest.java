/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.opensearch.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.Conflicts;
import org.opensearch.client.opensearch._types.Refresh;
import org.opensearch.client.opensearch.core.UpdateByQueryRequest;
import org.opensearch.client.opensearch.core.UpdateByQueryResponse;
import org.opensearch.client.opensearch._types.BulkByScrollFailure;

/**
 * Pins the in-place ACL change of a document's chunks: selected as the deletions
 * select them ({@code document_code}), set by the script with the ACL normalized as
 * the indexer writes it, and a partial failure reported rather than counted.
 */
class OpenSearchFullTextChunkAclUpdateTest {

	private OpenSearchClient client;
	private UpdateByQueryResponse response;
	private OpenSearchFullTextChunkIndexService service;

	@BeforeEach
	void setUp() throws Exception {
		client = mock(OpenSearchClient.class);
		response = mock(UpdateByQueryResponse.class);
		when(response.updated()).thenReturn(3L);
		when(response.noops()).thenReturn(1L);
		when(response.failures()).thenReturn(List.of());
		when(client.updateByQuery(any(UpdateByQueryRequest.class))).thenReturn(response);
		service = new OpenSearchFullTextChunkIndexService(client);
	}

	private UpdateByQueryRequest sent() throws Exception {
		ArgumentCaptor<UpdateByQueryRequest> request = ArgumentCaptor.forClass(UpdateByQueryRequest.class);
		verify(client).updateByQuery(request.capture());
		return request.getValue();
	}

	@Test
	void theChunksOfTheDocumentGetTheNormalizedAclByScript() throws Exception {
		assertEquals(3L, service.updateAclAliases(" kbsource:kb/p/s/a.pdf ", Arrays.asList(9, null, 3, 9)));

		UpdateByQueryRequest request = sent();
		assertEquals(List.of("kb_chunks"), request.index());
		assertEquals("document_code", request.query().term().field());
		assertEquals("kbsource:kb/p/s/a.pdf", request.query().term().value().stringValue());
		assertEquals(OpenSearchFullTextChunkIndexService.SET_ACL_SCRIPT, request.script().inline().source());
		assertEquals(List.of(3, 9), request.script().inline().params().get("acl").to(List.class));
		assertEquals(Conflicts.Proceed, request.conflicts());
		assertEquals(Refresh.True, request.refresh());
	}

	@Test
	void noAclIsSentAsAnEmptyList() throws Exception {
		service.updateAclAliases("kbsource:a", null);

		assertEquals(List.of(), sent().script().inline().params().get("acl").to(List.class));
	}

	@Test
	void aDocumentCodeIsRequired() {
		assertThrows(IllegalArgumentException.class, () -> service.updateAclAliases(" ", List.of(1)));
		verifyNoInteractions(client);
	}

	@Test
	void chunksTheIndexCouldNotChangeAreAnError() throws Exception {
		when(response.failures()).thenReturn(List.of(mock(BulkByScrollFailure.class)));

		assertThrows(IllegalStateException.class, () -> service.updateAclAliases("kbsource:a", List.of(1)));
	}

	@Test
	void theAclIsDistinctSortedAndWithoutNulls() {
		assertEquals(List.of(1, 2, 5), OpenSearchFullTextChunkIndexService.normalizedAcl(Arrays.asList(5, 1, null, 2, 5)));
		assertEquals(List.of(), OpenSearchFullTextChunkIndexService.normalizedAcl(null));
	}
}
