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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.mapping.Property;
import org.opensearch.client.opensearch._types.mapping.TypeMapping;
import org.opensearch.client.opensearch.indices.GetMappingRequest;
import org.opensearch.client.opensearch.indices.GetMappingResponse;
import org.opensearch.client.opensearch.indices.OpenSearchIndicesClient;
import org.opensearch.client.opensearch.indices.PutMappingRequest;
import org.opensearch.client.opensearch.indices.get_mapping.IndexMappingRecord;
import org.opensearch.client.util.ObjectBuilder;

/**
 * Pins the check of {@code acl_aliases} on an index that already exists: mapped as
 * {@code long} when missing, left alone when numeric, only reported otherwise, and
 * never failing the start.
 */
class OpenSearchAclAliasesMappingTest {

	private OpenSearchIndicesClient indices;
	private OpenSearchClient client;

	@BeforeEach
	void setUp() {
		indices = mock(OpenSearchIndicesClient.class);
		client = mock(OpenSearchClient.class);
		when(client.indices()).thenReturn(indices);
	}

	@SuppressWarnings("unchecked")
	private void mapped(Map<String, Property> properties) throws Exception {
		GetMappingResponse response = GetMappingResponse.of(r -> r.result(Map.of("kb_chunks",
				IndexMappingRecord.of(i -> i.mappings(TypeMapping.of(t -> t.properties(properties)))))));
		when(indices.getMapping(any(Function.class))).thenReturn(response);
	}

	@SuppressWarnings("unchecked")
	@Test
	void aMissingFieldIsMappedAsLong() throws Exception {
		mapped(Map.of("content", Property.of(p -> p.text(t -> t))));

		OpenSearchIndexBootstrapConfig.ensureAclAliasesMapping(client, "kb_chunks");

		ArgumentCaptor<Function<PutMappingRequest.Builder, ObjectBuilder<PutMappingRequest>>> put = ArgumentCaptor
				.forClass(Function.class);
		verify(indices).putMapping(put.capture());
		PutMappingRequest request = put.getValue().apply(new PutMappingRequest.Builder()).build();
		assertEquals("kb_chunks", request.index().get(0));
		assertTrue(request.properties().get(OpenSearchIndexBootstrapConfig.ACL_ALIASES_FIELD).isLong());
	}

	@SuppressWarnings("unchecked")
	@Test
	void aNumericFieldIsLeftAsItIs() throws Exception {
		mapped(Map.of(OpenSearchIndexBootstrapConfig.ACL_ALIASES_FIELD, Property.of(p -> p.long_(n -> n))));

		OpenSearchIndexBootstrapConfig.ensureAclAliasesMapping(client, "kb_chunks");

		verify(indices, never()).putMapping(any(Function.class));
	}

	@SuppressWarnings("unchecked")
	@Test
	void aFieldOfAnotherTypeIsOnlyReported() throws Exception {
		mapped(Map.of(OpenSearchIndexBootstrapConfig.ACL_ALIASES_FIELD, Property.of(p -> p.keyword(k -> k))));

		OpenSearchIndexBootstrapConfig.ensureAclAliasesMapping(client, "kb_chunks");

		verify(indices, never()).putMapping(any(Function.class));
	}

	@SuppressWarnings("unchecked")
	@Test
	void anUnreachableIndexDoesNotFailTheStart() throws Exception {
		when(indices.getMapping(any(Function.class))).thenThrow(new java.io.IOException("down"));

		OpenSearchIndexBootstrapConfig.ensureAclAliasesMapping(client, "kb_chunks");

		verify(indices, never()).putMapping(any(Function.class));
	}
}
