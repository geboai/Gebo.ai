/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ragsystem.content.fulltext.processor.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GMessagesBatchPayload;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.documents.cache.service.IDocumentsChunkService;
import ai.gebo.architecture.fulltext.service.IGFullTextIngestionService;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.core.messages.GContentEmbeddingHandshakePayload;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;

/**
 * Pins that a document the full-text index could not write is told to its content
 * handler, with the job it belongs to: the embedding step acknowledges it all the
 * same, and its old chunks, with their old ACL, would stay in the index.
 */
class FullTextFailureIsNotifiedTest {

	private IGMessageBroker broker;
	private IGFullTextIngestionService ingestion;
	private GContentFullTextEmitterComponent emitter;
	private FullTextIndexingBatchMessageReceiver receiver;

	@BeforeEach
	void setUp() {
		broker = mock(IGMessageBroker.class);
		ingestion = mock(IGFullTextIngestionService.class);
		emitter = new GContentFullTextEmitterComponent(broker);
		final IGRuntimeBinder binder = mock(IGRuntimeBinder.class);
		when(binder.getImplementationOf(GContentFullTextEmitterComponent.class)).thenReturn(emitter);
		when(binder.getImplementationOf(IDocumentsChunkService.class)).thenReturn(mock(IDocumentsChunkService.class));
		when(binder.getImplementationOf(IGFullTextIngestionService.class)).thenReturn(ingestion);
		receiver = new FullTextIndexingBatchMessageReceiver(binder);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private List<GMessageEnvelope> index(boolean requiresHandshake) {
		final GDocumentReference document = new GDocumentReference();
		document.setCode("kb/project/source/doc-1");
		document.setMessagingModuleId("jira-module");
		final GDocumentReferencePayload payload = new GDocumentReferencePayload();
		payload.setDocumentReference(document);
		payload.setJobId("job-1");
		payload.setRequiresEmbeddingHandshake(requiresHandshake);
		final GMessageEnvelope<GDocumentReferencePayload> single = new GMessageEnvelope<>();
		single.setPayload(payload);
		final GMessagesBatchPayload batch = new GMessagesBatchPayload();
		batch.add(single);
		final GMessageEnvelope<GMessagesBatchPayload> envelope = new GMessageEnvelope<>();
		envelope.setPayload(batch);

		receiver.acceptMessages(envelope);

		final ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker, atLeastOnce()).accept(sent.capture());
		return sent.getAllValues().stream()
				.filter(x -> x.getPayload() instanceof GContentEmbeddingHandshakePayload).toList();
	}

	@Test
	void aDocumentTheIndexCannotWriteIsToldToItsContentHandler() throws Exception {
		doThrow(new RuntimeException("index not reachable")).when(ingestion).deleteDocuments(anyList());

		final List<GMessageEnvelope> failures = index(true);

		assertEquals(1, failures.size());
		final GMessageEnvelope<?> sent = failures.get(0);
		assertEquals("jira-module", sent.getTargetModule());
		assertEquals(GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT, sent.getTargetComponent());
		assertTrue(emitter.getEmittedPayloadTypes().contains(sent.getPayloadType()),
				"the broker refuses a type the emitter does not declare");
		final GContentEmbeddingHandshakePayload failure = (GContentEmbeddingHandshakePayload) sent.getPayload();
		assertEquals("kb/project/source/doc-1", failure.getContentCode());
		assertEquals("job-1", failure.getJobId());
		assertEquals(Boolean.FALSE, failure.getProcessed());
	}

	@Test
	void aDocumentIndexedTellsNothing() throws Exception {
		assertEquals(0, index(true).size());
		verify(ingestion).deleteDocuments(any());
	}

	@Test
	void aDocumentNobodyWaitsTheAcknowledgementOfTellsNothing() throws Exception {
		doThrow(new RuntimeException("index not reachable")).when(ingestion).deleteDocuments(anyList());

		assertEquals(0, index(false).size());
	}
}
