package ai.gebo.ragsystem.content.fulltext.processor.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;

import ai.gebo.application.messaging.IGBatchMessagesReceiver;
import ai.gebo.application.messaging.IGMessagePayloadType;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GMessagesBatchPayload;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.architecture.documents.cache.model.DocumentChunk;
import ai.gebo.architecture.documents.cache.model.DocumentChunkingResponse;
import ai.gebo.architecture.documents.cache.service.IDocumentsChunkService;
import ai.gebo.architecture.fulltext.model.FullTextChunk;
import ai.gebo.architecture.fulltext.model.FullTextDocument;
import ai.gebo.architecture.fulltext.service.IGFullTextIngestionService;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.core.messages.GContentEmbeddingHandshakePayload;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.model.DocumentMetaInfos;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FullTextIndexingBatchMessageReceiver implements IGBatchMessagesReceiver {
	private static final String KBSOURCE = "kbsource:";
	protected final IGRuntimeBinder runtimeBinder;
	protected static final Logger LOGGER = LoggerFactory.getLogger(FullTextIndexingBatchMessageReceiver.class);

	@Override
	public void acceptMessages(GMessageEnvelope<GMessagesBatchPayload> messages) {
		GContentFullTextEmitterComponent emitter = runtimeBinder
				.getImplementationOf(GContentFullTextEmitterComponent.class);
		IDocumentsChunkService chunkingService = runtimeBinder.getImplementationOf(IDocumentsChunkService.class);
		IGFullTextIngestionService ingestionService = runtimeBinder
				.getImplementationOf(IGFullTextIngestionService.class);

		GMessagesBatchPayload payloads = messages.getPayload();

		for (int i = 0; i < payloads.size(); i++) {

			GMessageEnvelope singleMsg = (GMessageEnvelope) payloads.get(i);
			if (singleMsg.getPayload() instanceof GDocumentReferencePayload p) {
				GContentsProcessingStatusUpdatePayload status = new GContentsProcessingStatusUpdatePayload();
				status.setBatchDocumentsInput(1l);
				status.setJobId(p.getJobId());
				status.setWorkflowType(GWorkflowType.STANDARD.name());
				status.setWorkflowId(GStandardWorkflow.INGESTION.name());
				status.setWorkflowStepId(GStandardWorkflowStep.FULLTEXT_INDEXING.name());
				GDocumentReference docref = p.getDocumentReference();
				long tokensTotal = 0;
				try {
					String chunkingSession = chunkingService.retrieveChunkingSession("job:" + p.getJobId());
					DocumentChunkingResponse chunkResponse = chunkingService.getCachedChunkSet(docref, chunkingSession);
					FullTextDocument ftDoc = new FullTextDocument();
					ftDoc.setCode(KBSOURCE + docref.getCode());
					ingestionService.deleteDocuments(List.of(ftDoc));
					while (chunkResponse != null && !chunkResponse.isEmpty()) {
						// the full-text index takes text: a chunk holding an image, a recording or a
						// video as it is (see DocumentChunkType) is not for it
						List<DocumentChunk> fragmentsSet = chunkResponse.getCurrentChunkSet().getChunks().stream()
								.filter(DocumentChunk::holdsText).toList();

						if (!fragmentsSet.isEmpty()) {
							for (DocumentChunk f : fragmentsSet) {
								tokensTotal += f.getTokensSize();
							}
							List<FullTextChunk> fragments = translateFragments(fragmentsSet, docref);
							ingestionService.upsert(fragments);
						}
						if (chunkResponse.getNextChunkSetId() != null) {
							chunkResponse = chunkingService.getNextChunkSet(docref, chunkResponse.getId(),
									chunkResponse.getNextChunkSetId(), chunkingSession);
						} else
							chunkResponse = null;
					}
				} catch (Throwable th) {
					LOGGER.error("Exception in acceptMessages(..) indexing the document "
							+ (docref != null ? docref.getCode() : null) + " of job " + p.getJobId(), th);
					status.setBatchDocumentsProcessingErrors(1);
					notifyFailure(emitter, p);
				} finally {
					status.setTokensProcessed(tokensTotal);
					status.setBatchDocumentsProcessed(1);
					GMessageEnvelope<GContentsProcessingStatusUpdatePayload> envelope = GMessageEnvelope
							.newMessageFrom(emitter, status);
					envelope.setTargetModule(GStandardModulesConstraints.JOBS_MASTER);
					envelope.setTargetComponent(GStandardModulesConstraints.USER_MESSAGES_CONCENTRATOR_COMPONENT);
					envelope.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
					try {
						emitter.send(envelope);
					} catch (Throwable th) {
						LOGGER.error("Exception sending processing ack", th);
					}
				}
			}
		}

	}

	/**
	 * Tells the content handler of the document that the full-text index does not hold
	 * it as it is now: its old chunks may still be there, with the ACL they had. The
	 * embedding step acknowledges the document whatever happens here, and without this
	 * the next publication would find it unchanged and never index it again.
	 */
	private void notifyFailure(GContentFullTextEmitterComponent emitter, GDocumentReferencePayload payload) {
		try {
			final GDocumentReference document = payload.getDocumentReference();
			if (document == null || !Boolean.TRUE.equals(payload.getRequiresEmbeddingHandshake())) {
				return;
			}
			final String contentHandlerModule = document.getMessagingModuleId() != null
					? document.getMessagingModuleId()
					: (document.getOriginComponent() != null ? document.getOriginComponent().getMessagingModuleId()
							: null);
			if (contentHandlerModule == null) {
				LOGGER.warn("The document " + document.getCode() + " does not tell its content handler:"
						+ " its failed full-text indexing cannot be notified");
				return;
			}
			final GMessageEnvelope<GContentEmbeddingHandshakePayload> failure = GMessageEnvelope
					.newMessageFrom(emitter, GContentEmbeddingHandshakePayload.failed(payload));
			failure.setTargetModule(contentHandlerModule);
			failure.setTargetComponent(GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT);
			failure.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Notifying the failed full-text indexing of:" + document.getCode() + " job:"
						+ payload.getJobId() + " to module:" + contentHandlerModule);
			}
			emitter.send(failure);
		} catch (Throwable th) {
			LOGGER.error("Exception notifying a failed full-text indexing", th);
		}
	}

	private List<FullTextChunk> translateFragments(List<DocumentChunk> fragmentsSet, GDocumentReference docref) {
		final FullTextDocument ftDoc = new FullTextDocument();
		ftDoc.setCode(docref.getCode());
		DocumentChunk c = fragmentsSet.get(0);
		String title = (String) c.getMetaData().get(DocumentMetaInfos.TITLE);
		String name = (String) c.getMetaData().get(DocumentMetaInfos.GEBO_FILE_NAME);
		if (title != null) {
			ftDoc.setTitle(title);
		} else
			ftDoc.setTitle(name);
		ftDoc.setCode(KBSOURCE + docref.getCode());
		List<FullTextChunk> out = fragmentsSet.stream().map(entry -> {
			FullTextChunk f = new FullTextChunk();
			f.setContent(entry.getChunkData());
			f.setId(entry.getId());
			f.setDocument(ftDoc);
			f.setPosition(entry.getChunkPosition() != null ? entry.getChunkPosition().intValue() : 0);
			f.setMetaData(entry.getMetaData());
			f.setTokensLength(entry.getTokensSize() != null ? entry.getTokensSize().longValue() : 0);
			f.setLang(
					entry.getMetaData() != null ? (String) entry.getMetaData().get(DocumentMetaInfos.LANGUAGE) : null);
			return f;
		}).toList();
		return out;
	}

}
