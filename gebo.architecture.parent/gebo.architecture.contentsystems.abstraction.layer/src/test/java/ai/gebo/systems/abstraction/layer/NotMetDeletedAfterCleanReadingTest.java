/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.systems.abstraction.layer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.workflow.IWorkflowRouter;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumerFactory;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.projects.AbstractContentConsumingSessionParam;
import ai.gebo.knlowledgebase.model.projects.GVirtualFilesystemProjectEndpoint;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.DocumentWorkflowReferenceSnapshotRepository;
import ai.gebo.knowledgebase.repositories.VirtualFolderRepository;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.systems.abstraction.layer.IGDocumentReferenceEnricherMapFactory.EnricherMappers;
import ai.gebo.systems.abstraction.layer.RemoteVirtualFileSystemContentConsumingSessionParam.OperationType;
import ai.gebo.systems.abstraction.layer.RemoteVirtualFileSystemContentConsumingSessionParam.VirtualFileSystemOperation;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError.ContentsAccessedObjectType;

/**
 * At the end of a reading of the whole data source with no error, what the reading did
 * not meet is deleted, documents and folders alike: the documents' stores are erased,
 * their ingestion forgotten and they are counted deleted. A reading with an error, one
 * that failed (an Error too), a session fed with what its caller found changed, one
 * reading only what its operations add, one of a data source selecting nothing and
 * one of a handler whose data sources keep what their source no longer has delete
 * nothing. What a reading meets is not deleted however it is then handled.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
class NotMetDeletedAfterCleanReadingTest {
	private static final String JOB = "the-job";
	private static final String ROOT = "kb/project/source";

	/** The records of the data source, by code, as the repositories hold them. */
	private final Map<String, GAbstractVirtualFilesystemObject> stored = new LinkedHashMap<>();
	private IGContentManagementSystemHandler handler;
	private IGMessageBroker broker;
	private IGContentDispatchingEvaluator evaluator;
	private DocumentReferenceRepository documents;
	private VirtualFolderRepository folders;
	private GVirtualFilesystemProjectEndpoint endpoint;
	private GJobStatus job;

	@BeforeEach
	void setUp() {
		stored.clear();
		handler = mock(IGContentManagementSystemHandler.class);
		when(handler.isNothingSelected(any())).thenCallRealMethod();
		when(handler.isDeletingNotMetContents()).thenCallRealMethod();
		broker = mock(IGMessageBroker.class);
		when(broker.checkReceivingComponentPresent(anyString(), anyString())).thenReturn(true);
		evaluator = mock(IGContentDispatchingEvaluator.class);
		documents = mock(DocumentReferenceRepository.class);
		folders = mock(VirtualFolderRepository.class);
		when(documents.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
				anyString(), anyString(), anyString()))
				.thenAnswer(call -> notMet(GDocumentReference.class, call.getArgument(2)).stream());
		when(folders.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndDeletedFalseAndLastesJobIdNot(
				anyString(), anyString(), anyString()))
				.thenAnswer(call -> notMet(GVirtualFolder.class, call.getArgument(2)).stream());
		when(documents.save(any(GDocumentReference.class))).thenAnswer(call -> save(call.getArgument(0)));
		endpoint = new GVirtualFilesystemProjectEndpoint();
		endpoint.setCode("source");
		endpoint.setPaths(new ArrayList<VFilesystemReference>(List.of(new VFilesystemReference())));
		job = new GJobStatus();
		job.setCode(JOB);
	}

	private <T extends GAbstractVirtualFilesystemObject> List<T> notMet(Class<T> type, String jobCode) {
		final List<T> found = new ArrayList<>();
		for (GAbstractVirtualFilesystemObject record : stored.values()) {
			if (type.isInstance(record) && !Boolean.TRUE.equals(record.getDeleted())
					&& !jobCode.equals(record.getLastesJobId())) {
				found.add(type.cast(copy(record)));
			}
		}
		return found;
	}

	private GAbstractVirtualFilesystemObject save(GAbstractVirtualFilesystemObject record) {
		stored.put(record.getCode(), copy(record));
		return record;
	}

	private static GAbstractVirtualFilesystemObject copy(GAbstractVirtualFilesystemObject record) {
		final GAbstractVirtualFilesystemObject copy = record instanceof GDocumentReference ? new GDocumentReference()
				: new GVirtualFolder();
		copy.setCode(record.getCode());
		copy.setDeleted(record.getDeleted());
		copy.setLastesJobId(record.getLastesJobId());
		return copy;
	}

	private static GDocumentReference document(String code) {
		final GDocumentReference document = new GDocumentReference();
		document.setCode(code);
		return document;
	}

	private static GVirtualFolder folder(String code) {
		final GVirtualFolder folder = new GVirtualFolder();
		folder.setCode(code);
		return folder;
	}

	/** Records an earlier reading left: met by a job before this one. */
	private void earlier(GAbstractVirtualFilesystemObject... records) {
		for (GAbstractVirtualFilesystemObject record : records) {
			record.setLastesJobId("an-earlier-job");
			save(record);
		}
	}

	/** The dispatcher of the data source, its consumer saving into the records. */
	private GIOCModuleContentsDispatcher dispatcher() throws Exception {
		final IGContentConsumerFactory consumerFactory = mock(IGContentConsumerFactory.class);
		when(consumerFactory.create(any())).thenReturn(new IGContentConsumer() {
			@Override
			public void accept(GBaseVersionableObject t) {
				save((GAbstractVirtualFilesystemObject) t);
			}

			@Override
			public void endConsuming() {
			}
		});
		final IGDocumentReferenceEnricherMapFactory mappers = mock(IGDocumentReferenceEnricherMapFactory.class);
		when(mappers.mappers(any())).thenReturn(new EnricherMappers(Function.identity(), Function.identity()));
		return new GIOCModuleContentsDispatcher(handler, broker, consumerFactory, evaluator, mappers,
				mock(DocumentWorkflowReferenceSnapshotRepository.class), documents, folders, mock(IWorkflowRouter.class));
	}

	/** A session of the data source: the reading meets what is given, then the session ends. */
	private IGContentsAccessErrorConsumer session(AbstractContentConsumingSessionParam param,
			GAbstractVirtualFilesystemObject... met) throws Exception {
		final IGIOCModuleContentsDispatcher.Consumers consumers = dispatcher().dispatchContentsConsumers(endpoint,
				param, job);
		for (GAbstractVirtualFilesystemObject item : met) {
			consumers.getContentConsumer().accept(item);
		}
		consumers.getContentConsumer().endConsuming();
		return consumers.getErrorConsumer();
	}

	private boolean deleted(String code) {
		return Boolean.TRUE.equals(stored.get(code).getDeleted());
	}

	/** The codes sent to the store erasers, each erasure once (the three erasers get the same). */
	private Set<String> erased() {
		final ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker, org.mockito.Mockito.atLeast(0)).accept(sent.capture());
		final Set<String> codes = new HashSet<>();
		for (GMessageEnvelope message : sent.getAllValues()) {
			if (message.getPayload() instanceof GInternalDeletionMessagePayload deletion) {
				codes.addAll(deletion.getCodes4deletion());
			}
		}
		return codes;
	}

	/** The deleted documents the session's last stats message counts. */
	private long countedDeleted() {
		final ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker, org.mockito.Mockito.atLeast(0)).accept(sent.capture());
		for (GMessageEnvelope message : sent.getAllValues()) {
			if (message.getPayload() instanceof GContentsProcessingStatusUpdatePayload stats
					&& Boolean.TRUE.equals(stats.getLastMessage())) {
				return stats.getBatchDeletedDocuments();
			}
		}
		throw new AssertionError("no last stats message");
	}

	@Test
	void aCleanWholeReadingDeletesTheDocumentsAndFoldersItDidNotMeet() throws Exception {
		earlier(folder(ROOT), folder(ROOT + "/kept"), document(ROOT + "/kept/a.txt"), folder(ROOT + "/deselected"),
				document(ROOT + "/deselected/b.txt"), document(ROOT + "/deselected/c.txt"));

		session(null, folder(ROOT), folder(ROOT + "/kept"), document(ROOT + "/kept/a.txt"));

		assertTrue(deleted(ROOT + "/deselected/b.txt"));
		assertTrue(deleted(ROOT + "/deselected/c.txt"));
		assertTrue(deleted(ROOT + "/deselected"), "a folder not met is deleted as a document");
		assertFalse(deleted(ROOT + "/kept/a.txt"));
		assertFalse(deleted(ROOT + "/kept"));
		assertFalse(deleted(ROOT));
		assertEquals(Set.of(ROOT + "/deselected/b.txt", ROOT + "/deselected/c.txt"), erased(),
				"the stores of the documents deleted are erased, a folder has none");
		verify(evaluator).forgetIngested(Set.of(ROOT + "/deselected/b.txt", ROOT + "/deselected/c.txt"));
		assertEquals(2, countedDeleted());
		verify(handler, never()).checkUpdatedOrDeleted(any(), any(), any());
	}

	@Test
	void aMovedItemLeavesItsOldCopyDeletedAndItsNewOneLive() throws Exception {
		earlier(folder(ROOT), folder(ROOT + "/old"), document(ROOT + "/old/moved.txt"), folder(ROOT + "/new"));

		session(null, folder(ROOT), folder(ROOT + "/old"), folder(ROOT + "/new"), document(ROOT + "/new/moved.txt"));

		assertTrue(deleted(ROOT + "/old/moved.txt"), "the old copy");
		assertFalse(deleted(ROOT + "/new/moved.txt"), "the new one");
		assertEquals(Set.of(ROOT + "/old/moved.txt"), erased());
	}

	@Test
	void whatTheReadingMetAndThenFilteredIsNotDeletedTwice() throws Exception {
		final GDocumentReference skipped = document(ROOT + "/skipped.bin");
		skipped.setSkippedVectorizationContent(true);
		final GDocumentReference withheld = document(ROOT + "/withheld.txt");
		withheld.setDeleted(true);
		earlier(folder(ROOT), document(ROOT + "/skipped.bin"), document(ROOT + "/twice.txt"),
				document(ROOT + "/withheld.txt"));

		session(null, folder(ROOT), skipped, document(ROOT + "/twice.txt"), document(ROOT + "/twice.txt"), withheld);

		assertFalse(deleted(ROOT + "/skipped.bin"), "an extension not vectorized is met");
		assertFalse(deleted(ROOT + "/twice.txt"), "a duplicate is met");
		assertTrue(deleted(ROOT + "/withheld.txt"), "handed over deleted (an ACL not resolved): deleted");
		assertEquals(Set.of(ROOT + "/withheld.txt"), erased());
		verify(evaluator).forgetIngested(Set.of(ROOT + "/withheld.txt"));
		assertEquals(1, countedDeleted(), "counted once");
	}

	@Test
	void aReadingWithAnAccessErrorDeletesNothing() throws Exception {
		earlier(folder(ROOT), document(ROOT + "/unreadable/a.txt"), folder(ROOT + "/unreadable"));
		final IGIOCModuleContentsDispatcher.Consumers consumers = dispatcher().dispatchContentsConsumers(endpoint,
				null, job);
		consumers.getContentConsumer().accept(folder(ROOT));
		consumers.getErrorConsumer().accept(ContentsAccessError.of(new RuntimeException("listing refused"),
				ContentsAccessedObjectType.FOLDER, ROOT + "/unreadable"));
		consumers.getContentConsumer().endConsuming();

		assertFalse(deleted(ROOT + "/unreadable/a.txt"));
		assertFalse(deleted(ROOT + "/unreadable"));
		assertTrue(erased().isEmpty());
	}

	@Test
	void aReadingThatFailedWithAnErrorDeletesNothing() throws Exception {
		earlier(folder(ROOT), document(ROOT + "/a.txt"));
		doThrow(new StackOverflowError("too deep")).when(handler).consume(any(), any(), any(), any(), any());

		assertThrows(StackOverflowError.class, () -> dispatcher().dispatchContents(endpoint, null, job));

		assertFalse(deleted(ROOT + "/a.txt"), "the failure is an error of the session");
		assertTrue(erased().isEmpty());
	}

	@Test
	void aSessionFedWithWhatChangedDeletesNothingElse() throws Exception {
		earlier(folder(ROOT), document(ROOT + "/a.txt"), document(ROOT + "/b.txt"));

		session(new ChangedContentsConsumingSessionParam(), folder(ROOT), document(ROOT + "/b.txt"));

		assertFalse(deleted(ROOT + "/a.txt"));
		assertTrue(erased().isEmpty());
	}

	@Test
	void aSessionReadingWhatItsOperationsAddDeletesNothing() throws Exception {
		earlier(folder(ROOT), document(ROOT + "/a.txt"));
		final RemoteVirtualFileSystemContentConsumingSessionParam incremental = new RemoteVirtualFileSystemContentConsumingSessionParam();
		incremental.getOperations().add(new VirtualFileSystemOperation(OperationType.ADD, new VFilesystemReference()));

		session(incremental, folder(ROOT), document(ROOT + "/added.txt"));

		assertFalse(deleted(ROOT + "/a.txt"));
		assertTrue(erased().isEmpty());
	}

	@Test
	void aSessionWithNoOperationReadsTheWholeDataSource() throws Exception {
		earlier(folder(ROOT), document(ROOT + "/a.txt"));

		session(new RemoteVirtualFileSystemContentConsumingSessionParam(), folder(ROOT));

		assertTrue(deleted(ROOT + "/a.txt"));
	}

	@Test
	void aHandlerKeepingWhatItsSourceNoLongerHasDeletesNothing() throws Exception {
		earlier(folder(ROOT), folder(ROOT + "/archived"), document(ROOT + "/archived/mail.eml"));
		when(handler.isDeletingNotMetContents()).thenReturn(false);

		session(null, folder(ROOT));

		assertFalse(deleted(ROOT + "/archived/mail.eml"), "kept as in an archive");
		assertFalse(deleted(ROOT + "/archived"), "and its folder");
		assertTrue(erased().isEmpty());
		assertEquals(0, countedDeleted());
	}

	@Test
	void aDataSourceSelectingNothingDeletesNothing() throws Exception {
		earlier(folder(ROOT), document(ROOT + "/archive/a.txt"), folder(ROOT + "/archive"));
		endpoint.setPaths(new ArrayList<VFilesystemReference>());

		session(null, folder(ROOT));

		assertFalse(deleted(ROOT + "/archive/a.txt"));
		assertFalse(deleted(ROOT + "/archive"));
		assertTrue(erased().isEmpty());

		endpoint.setPaths(null);
		session(null, folder(ROOT));
		assertFalse(deleted(ROOT + "/archive/a.txt"), "no paths at all, the same");
	}
}
