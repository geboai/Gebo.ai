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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GContentAclChangePayload;
import ai.gebo.application.messaging.model.GContentAclHandshakePayload;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.fulltext.model.FullTextDocument;
import ai.gebo.architecture.fulltext.service.FullTextException;
import ai.gebo.architecture.fulltext.service.IGFullTextIngestionService;
import ai.gebo.core.messages.GDeletedKnowledgeBasePayload;
import ai.gebo.core.messages.GDeletedProjectEndpointPayload;
import ai.gebo.core.messages.GDeletedProjectPayload;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GCentralizedProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.ragsystem.content.fulltext.processor.config.GeboFullTextProcessorConfig;

/**
 * Pins the full-text index's erasure component: each deletion the store erasers
 * receive deletes the chunks of what it names, matched as the indexer stored them,
 * and an error of the index never stops the deletion of the other stores.
 */
class FullTextDisposerMessageReceiverImplTest {

	private IGFullTextIngestionService ingestion;
	private IGMessageBroker broker;
	private FullTextDisposerMessageReceiverImpl.FullTextDisposer disposer;

	@BeforeEach
	void setUp() {
		ingestion = mock(IGFullTextIngestionService.class);
		broker = mock(IGMessageBroker.class);
		FullTextDisposerMessageReceiverImpl factory = new FullTextDisposerMessageReceiverImpl(
				new GeboFullTextProcessorConfig());
		disposer = factory.new FullTextDisposer(ingestion, new GContentFullTextEmitterComponent(broker));
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void deliver(Object payload) {
		GMessageEnvelope envelope = new GMessageEnvelope();
		envelope.setPayload((ai.gebo.application.messaging.IGMessagePayloadType) payload);
		disposer.accept(envelope);
	}

	@Test
	void itIsTheFullTextIndexErasureComponent() {
		FullTextDisposerMessageReceiverImpl factory = new FullTextDisposerMessageReceiverImpl(
				new GeboFullTextProcessorConfig());
		assertEquals(GStandardModulesConstraints.FULLTEXT_MODULE, factory.getMessagingModuleId());
		assertEquals(GStandardModulesConstraints.FULLTEXT_DISPOSE_COMPONENT, factory.getMessagingSystemId());
		assertEquals(List.of(GDeletedProjectEndpointPayload.class.getName(),
				GInternalDeletionMessagePayload.class.getName(), GDeletedProjectPayload.class.getName(),
				GDeletedKnowledgeBasePayload.class.getName(), GContentAclChangePayload.class.getName()),
				factory.getAcceptedPayloadTypes());
	}

	@SuppressWarnings("unchecked")
	@Test
	void deletedDocumentsLoseTheirChunksByTheCodeTheIndexerGaveThem() throws Exception {
		GInternalDeletionMessagePayload payload = new GInternalDeletionMessagePayload();
		payload.setObjectsType(GInternalDeletionMessagePayload.ObjectType.DOCUMENTREF);
		payload.setCodes4deletion(List.of("kb/project/source/a.pdf"));

		deliver(payload);

		ArgumentCaptor<List<FullTextDocument>> documents = ArgumentCaptor.forClass(List.class);
		verify(ingestion).deleteDocuments(documents.capture());
		assertEquals(IGFullTextIngestionService.KBSOURCE + "kb/project/source/a.pdf",
				documents.getValue().get(0).getCode());
	}

	@Test
	void aDeletedDataSourceLosesTheChunksOfItsProjectAndCode() throws Exception {
		GCentralizedProjectEndpoint endpoint = new GCentralizedProjectEndpoint();
		endpoint.setCode("source");
		endpoint.setParentProjectCode("project");

		deliver(new GDeletedProjectEndpointPayload(endpoint));

		verify(ingestion).deleteByProjectEndpoint("project", "source");
	}

	@Test
	void aDeletedProjectAndADeletedKnowledgeBaseLoseTheirChunks() throws Exception {
		GProject project = new GProject();
		project.setCode("project");
		GDeletedProjectPayload projectPayload = new GDeletedProjectPayload();
		projectPayload.setProject(project);
		GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode("kb");
		GDeletedKnowledgeBasePayload knowledgeBasePayload = new GDeletedKnowledgeBasePayload();
		knowledgeBasePayload.setKnowledgeBase(knowledgeBase);

		deliver(projectPayload);
		deliver(knowledgeBasePayload);

		verify(ingestion).deleteByProject("project");
		verify(ingestion).deleteByKnowledgeBase("kb");
	}

	@Test
	void anIndexErrorDoesNotStopTheOtherErasers() throws Exception {
		when(ingestion.deleteByProject(anyString())).thenThrow(new FullTextException("down", null));
		GProject project = new GProject();
		project.setCode("project");
		GDeletedProjectPayload payload = new GDeletedProjectPayload();
		payload.setProject(project);

		// logged, not rethrown
		deliver(payload);

		verify(ingestion).deleteByProject("project");
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void withoutTheFullTextIndexADeletionIsReceivedWithNothingToErase() {
		// no ingestion service: the full-text index is not deployed (ai.gebo.opensearch.enabled off)
		FullTextDisposerMessageReceiverImpl factory = new FullTextDisposerMessageReceiverImpl(
				new GeboFullTextProcessorConfig());
		factory.beanFactory = new DefaultListableBeanFactory();
		GProject project = new GProject();
		project.setCode("project");
		GDeletedProjectPayload payload = new GDeletedProjectPayload();
		payload.setProject(project);
		GMessageEnvelope envelope = new GMessageEnvelope();
		envelope.setPayload(payload);

		factory.create().accept(envelope);
	}

	@Test
	void withTheFullTextIndexTheFactoryErasesThroughItsIngestionService() throws Exception {
		FullTextDisposerMessageReceiverImpl factory = new FullTextDisposerMessageReceiverImpl(
				new GeboFullTextProcessorConfig());
		DefaultListableBeanFactory beans = new DefaultListableBeanFactory();
		beans.registerSingleton("fullTextIngestionService", ingestion);
		factory.beanFactory = beans;
		GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode("kb");
		GDeletedKnowledgeBasePayload payload = new GDeletedKnowledgeBasePayload();
		payload.setKnowledgeBase(knowledgeBase);
		disposer = (FullTextDisposerMessageReceiverImpl.FullTextDisposer) factory.create();

		deliver(payload);

		verify(ingestion).deleteByKnowledgeBase("kb");
	}

	@Test
	void anInternalDeletionOfAnotherKindTouchesNoChunk() throws Exception {
		GInternalDeletionMessagePayload payload = new GInternalDeletionMessagePayload();
		for (GInternalDeletionMessagePayload.ObjectType type : GInternalDeletionMessagePayload.ObjectType.values()) {
			if (type != GInternalDeletionMessagePayload.ObjectType.DOCUMENTREF) {
				payload.setObjectsType(type);
				deliver(payload);
			}
		}
		verifyNoInteractions(ingestion);
	}

	// --- ACL changes ----------------------------------------------------------------

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private GMessageEnvelope aclChangeFromTheContentHandler(List<Integer> acl) {
		GMessageEnvelope envelope = new GMessageEnvelope();
		envelope.setPayload(new GContentAclChangePayload("kb/project/source/a.pdf", acl, "job-1"));
		envelope.setSourceModule("filesystem-module");
		envelope.setSourceComponent(GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT);
		return envelope;
	}

	@SuppressWarnings("unchecked")
	@Test
	void anAclChangeSetsTheChunksAclByTheCodeTheIndexerGaveThemAndIsAcknowledged() throws Exception {
		when(ingestion.updateAclAliases(anyString(), org.mockito.ArgumentMatchers.anyList())).thenReturn(4L);

		disposer.accept(aclChangeFromTheContentHandler(List.of(9, 3, 3)));

		verify(ingestion).updateAclAliases(IGFullTextIngestionService.KBSOURCE + "kb/project/source/a.pdf",
				List.of(9, 3, 3));
		ArgumentCaptor<GMessageEnvelope<GContentAclHandshakePayload>> sent = ArgumentCaptor
				.forClass(GMessageEnvelope.class);
		verify(broker).accept(sent.capture());
		GMessageEnvelope<GContentAclHandshakePayload> ack = sent.getValue();
		assertEquals("filesystem-module", ack.getTargetModule());
		assertEquals(GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT, ack.getTargetComponent());
		assertEquals(GStandardModulesConstraints.FULLTEXT_MODULE, ack.getSourceModule());
		assertEquals("kb/project/source/a.pdf", ack.getPayload().getContentCode());
		assertEquals(GContentAclHandshakePayload.FULLTEXT_STORE, ack.getPayload().getStore());
		assertEquals(List.of(3, 9), ack.getPayload().getAclAliases());
		assertEquals(4L, ack.getPayload().getChunksChanged());
	}

	@Test
	void aFailedAclChangeIsNotAcknowledgedSoTheNextCrawlSendsItAgain() throws Exception {
		when(ingestion.updateAclAliases(anyString(), org.mockito.ArgumentMatchers.anyList()))
				.thenThrow(new FullTextException("down", null));

		// logged, not rethrown
		disposer.accept(aclChangeFromTheContentHandler(List.of(3)));

		verifyNoInteractions(broker);
	}

	@SuppressWarnings("rawtypes")
	@Test
	void withoutTheFullTextIndexAnAclChangeChangesNothing() {
		FullTextDisposerMessageReceiverImpl factory = new FullTextDisposerMessageReceiverImpl(
				new GeboFullTextProcessorConfig());
		factory.beanFactory = new DefaultListableBeanFactory();
		GMessageEnvelope envelope = aclChangeFromTheContentHandler(List.of(3));

		factory.create().accept(envelope);

		verifyNoInteractions(broker);
	}
}
