/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer.impl;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.acl.ContentAccessPolicy;
import ai.gebo.application.messaging.model.GContentAclHandshakePayload;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowStepEnabledHandler;
import ai.gebo.application.messaging.workflow.IWorkflowStepEnabledHandlerRepositoryPattern;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.core.messages.GAbstractContentMessageFragmentPayload;
import ai.gebo.core.messages.GAbstractContentMessageFragmentPayload.MessageFragmentType;
import ai.gebo.core.messages.GContentEmbeddingHandshakePayload;
import ai.gebo.core.messages.GDocumentMessageFragmentPayload;
import ai.gebo.document.model.GeboDocument;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.system.ingestion.GeboIngestionException;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler.IngestionHandlerData;
import ai.gebo.system.ingestion.IGDocumentsHashingService;
import ai.gebo.systems.abstraction.layer.IGContentDispatchingEvaluator;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.systems.abstraction.layer.impl.repository.ContentAclStateRepository;
import ai.gebo.systems.abstraction.layer.impl.repository.ContentHandshakeDataRepository;
import ai.gebo.systems.abstraction.layer.model.ContentAclState;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;

/**
 * AI generated comments Implementation of the IGContentDispatchingEvaluator
 * interface. This class evaluates and manages the dispatching of content based
 * on different policies.
 */
@Service
public class GContentDispatchingEvaluatorImpl implements IGContentDispatchingEvaluator {
	private static final Logger LOGGER = LoggerFactory.getLogger(GContentDispatchingEvaluatorImpl.class);

	// Repositories and services to manage the storage and handling of content.
	@Autowired
	ContentHandshakeDataRepository chRepository;

	@Autowired
	IGDocumentReferenceIngestionHandler ingestionHandler;

	@Autowired
	IGDocumentsHashingService hashingService;

	/** The ACL the stores confirmed on the chunks of each content. */
	@Autowired
	ContentAclStateRepository aclStateRepository;

	/**
	 * Tells whether the platform is in ACL mode; absent, it is not. Resolved when a
	 * crawl asks, not at start: like the step enablers below, it must not make this
	 * bean wait for others.
	 */
	@Autowired
	ObjectProvider<IGSecurityService> securityService;

	/**
	 * Tells whether full-text indexing is enabled for a crawl's contents. Resolved when
	 * a crawl asks, not at start: the step enablers reach, through the search and tool
	 * services, the content handlers' consuming services, which need this evaluator.
	 * Injected directly, they made a cycle that stopped the application from starting.
	 */
	@Autowired
	ObjectProvider<IWorkflowStepEnabledHandlerRepositoryPattern> stepEnablers;

	// Service for estimating token counts in documents.
	JTokkitTokenCountEstimator tokenCountEstimator = new JTokkitTokenCountEstimator();

	/**
	 * Default constructor.
	 */
	public GContentDispatchingEvaluatorImpl() {

	}

	/**
	 * Evaluate and store the content handshake data from a payload.
	 *
	 * @param handshake The content embedding handshake payload.
	 */
	@Override
	public void evaluateContentHandshake(GContentEmbeddingHandshakePayload handshake) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Ingestion acknowledged for content:" + handshake.getContentCode() + " hash:"
					+ handshake.getHash() + " modificationDate:" + handshake.getModificationDate() + " fileSize:"
					+ handshake.getFileSize() + " processed:" + handshake.getProcessed());
		}
		chRepository.save(ContentHandshakeData.of(handshake));
	}

	@Override
	public void forgetIngested(java.util.Collection<String> contentCodes) {
		if (contentCodes == null || contentCodes.isEmpty()) {
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Forgetting the ingestion acknowledgements of " + contentCodes.size()
					+ " content(s) whose stores were erased");
		}
		chRepository.deleteByContentCodeIn(new java.util.ArrayList<String>(contentCodes));
		// their chunks are gone from the stores: no ACL is held on them any more
		aclStateRepository.deleteByContentCodeIn(contentCodes);
	}

	@Override
	public long forgetIngestedOfDataSource(String projectCode, String endpointCode) {
		if (projectCode == null || endpointCode == null) {
			LOGGER.warn("Cannot forget the ingestion acknowledgements of the data source " + endpointCode
					+ " of project " + projectCode + ": a code is missing");
			return 0;
		}
		final String regex = dataSourceContentsRegex(projectCode, endpointCode);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Forgetting the ingestion acknowledgements of the data source " + endpointCode
					+ " of project " + projectCode + " (content codes matching " + regex + ")");
		}
		final long forgotten = chRepository.deleteByContentCodeMatching(regex);
		final long aclStatesForgotten = aclStateRepository.deleteByContentCodeMatching(regex);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Forgotten " + aclStatesForgotten + " confirmed chunk ACL(s) of the data source " + endpointCode);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Forgotten " + forgotten + " ingestion acknowledgement(s) of the data source " + endpointCode);
		}
		return forgotten;
	}

	/**
	 * The regular expression of the codes of a data source's contents:
	 * {@code <any knowledge base>/<project>/<data source>/} at the start, the codes
	 * matched literally. A knowledge base code holds no {@code /}.
	 */
	static String dataSourceContentsRegex(String projectCode, String endpointCode) {
		return "^[^/]+/" + literal(projectCode) + "/" + literal(endpointCode) + "/";
	}

	/**
	 * The text as a literal of a regular expression: every character that is not a
	 * letter or a digit escaped (a backslash before it is always literal, in Java
	 * as in MongoDB's PCRE).
	 */
	private static String literal(String text) {
		final StringBuilder sb = new StringBuilder(text.length() * 2);
		for (int i = 0; i < text.length(); i++) {
			final char c = text.charAt(i);
			if (!Character.isLetterOrDigit(c)) {
				sb.append('\\');
			}
			sb.append(c);
		}
		return sb.toString();
	}

	/**
	 * The newest acknowledgement first by when it was received (the ones stored
	 * before it was recorded have none), then by the content's modification date.
	 */
	private static final Comparator<ContentHandshakeData> NEWEST_LAST = Comparator
			.comparing(ContentHandshakeData::getReceivedDate, Comparator.nullsFirst(Comparator.naturalOrder()))
			.thenComparing(ContentHandshakeData::getModificationDate,
					Comparator.nullsFirst(Comparator.naturalOrder()));

	/**
	 * The ACL as the stores hold it on the chunks: distinct, sorted, without nulls;
	 * empty for none (null and empty are the same: no ACL on the chunks).
	 */
	static List<Integer> normalizedAcl(List<Integer> aclAliases) {
		if (aclAliases == null) {
			return List.of();
		}
		return aclAliases.stream().filter(java.util.Objects::nonNull).distinct().sorted().toList();
	}

	/** Whether the platform filters contents by their ACL. */
	boolean isAclMode() {
		final IGSecurityService security = securityService != null ? securityService.getIfAvailable() : null;
		return security != null && security.getPlatformContentAccessPolicy() == ContentAccessPolicy.ACL_BASED;
	}

	/**
	 * Whether full-text indexing is enabled for the contents of this context, asked as
	 * the workflow router asks it before forwarding a content to the full-text indexer.
	 */
	boolean isFullTextIndexingEnabled(WorkflowContext context) {
		final IWorkflowStepEnabledHandlerRepositoryPattern enablers = stepEnablers != null
				? stepEnablers.getIfAvailable()
				: null;
		if (enablers == null) {
			return false;
		}
		final IWorkflowStepEnabledHandler handler = enablers.findByWorkflowsTypeAndWorkflowIdAndWorkflowStepId(
				GWorkflowType.STANDARD, GStandardWorkflow.INGESTION.name(),
				GStandardWorkflowStep.FULLTEXT_INDEXING.name());
		return handler != null && handler.isEnabled(GStandardWorkflow.INGESTION.name(),
				GStandardWorkflowStep.FULLTEXT_INDEXING.name(), context);
	}

	@Override
	public boolean isFullTextAclToUpdate(GDocumentReference docref, ContentHandshakeData lastIngested,
			WorkflowContext context) {
		if (docref == null || docref.getCode() == null || !isAclMode() || !isFullTextIndexingEnabled(context)) {
			return false;
		}
		final List<Integer> reported = normalizedAcl(docref.getAclAliases());
		final ContentAclState state = aclStateRepository.findById(docref.getCode()).orElse(null);
		final List<Integer> confirmed = state != null ? state.getFullTextAclAliases() : null;
		final boolean toUpdate;
		if (confirmed == null) {
			// never confirmed: its chunks carry the ACL of their indexing, unknown here
			// (indexed before the ACL was recorded). A content never ingested gets its
			// ACL when it is indexed, and the indexer confirms it then.
			toUpdate = lastIngested != null;
		} else {
			toUpdate = !normalizedAcl(confirmed).equals(reported);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Full-text ACL of " + docref.getCode() + ": "
					+ (confirmed == null ? (lastIngested != null ? "never confirmed" : "never ingested")
							: (toUpdate ? "changed at its source" : "unchanged"))
					+ (toUpdate ? ", to be updated" : ""));
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Full-text ACL of " + docref.getCode() + " confirmed:" + confirmed + " reported:" + reported);
		}
		return toUpdate;
	}

	@Override
	public void evaluateAclHandshake(GContentAclHandshakePayload handshake) {
		if (handshake == null || handshake.getContentCode() == null) {
			LOGGER.warn("Chunk ACL acknowledgement without a content code, ignored");
			return;
		}
		if (!GContentAclHandshakePayload.FULLTEXT_STORE.equals(handshake.getStore())) {
			LOGGER.warn("Chunk ACL acknowledgement of " + handshake.getContentCode() + " from an unknown store "
					+ handshake.getStore() + ", ignored");
			return;
		}
		final ContentAclState state = aclStateRepository.findById(handshake.getContentCode()).orElseGet(() -> {
			final ContentAclState created = new ContentAclState();
			created.setContentCode(handshake.getContentCode());
			return created;
		});
		state.setFullTextAclAliases(normalizedAcl(handshake.getAclAliases()));
		state.setFullTextConfirmedDate(new Date());
		aclStateRepository.save(state);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Full-text ACL of " + handshake.getContentCode() + " confirmed ("
					+ handshake.getChunksChanged() + " chunk(s) changed)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Full-text ACL of " + handshake.getContentCode() + " is " + state.getFullTextAclAliases());
		}
	}

	@Override
	public ContentHandshakeData lastIngested(String contentCode) {
		if (contentCode == null) {
			return null;
		}
		ContentHandshakeData last = null;
		try (Stream<ContentHandshakeData> acks = chRepository.findByContentCode(contentCode)) {
			last = acks.filter(x -> x.getProcessed() != null && x.getProcessed()).max(NEWEST_LAST).orElse(null);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("lastIngested(" + contentCode + ") => "
					+ (last != null
							? "hash:" + last.getHash() + " modificationDate:" + last.getModificationDate()
									+ " fileSize:" + last.getFileSize()
							: "never ingested"));
		}
		return last;
	}

	/**
	 * Streams content based on the given evaluation policy.
	 *
	 * @param policy       The streaming policy to apply.
	 * @param reference    The document reference.
	 * @param handler      The content management system handler.
	 * @param handlerCache A cache for handler operations.
	 * @return A stream of content message fragments, or null if not processable.
	 * @throws GeboIngestionException if ingestion fails.
	 */
	@Override
	public Stream<GAbstractContentMessageFragmentPayload> stream(SendEvaluationPolicy policy,
			GDocumentReference reference, IGContentManagementSystemHandler handler, Map<String, Object> handlerCache)
			throws GeboIngestionException {
		if (LOGGER.isDebugEnabled() && reference != null) {
			LOGGER.debug("Handling stream(...," + reference.getCode() + ",...)");
		}
		boolean sendData = false;
		try {
			switch (policy) {
			case SEND_ALWAYS: {
				return streamData(reference, handler, handlerCache);
			}

			case SEND_SUCCESSFULLY_ONCE: {
				long howMany = chRepository.countByContentCodeAndProcessedTrue(reference.getCode());
				if (howMany <= 0) {
					return streamData(reference, handler, handlerCache);
				}
			}
				break;
			case TIMESTAMP_HASH_POLICY: {
				long howMany = chRepository.countByContentCodeAndProcessedTrue(reference.getCode());
				if (howMany <= 0) {
					return streamData(reference, handler, handlerCache);
				}
				return streamConsideringTimestampAndHash(reference, handler, handlerCache);
			}

			}
		} catch (Throwable e) {
			throw new GeboIngestionException("Cant' handle streaming for " + reference.getCode(), e);
		} finally {
		}
		return null;
	}

	/**
	 * Computes the number of estimated tokens in a given payload and updates it.
	 *
	 * @param payload The document message fragment payload.
	 */
	private void computeTokensCount(GDocumentMessageFragmentPayload payload) {
		int estimatedTokens = 0;
		if (payload.getDocuments() != null) {
			for (Document d : payload.getDocuments()) {
				if (d.isText()) {
					String text = d.getText();
					estimatedTokens += tokenCountEstimator.estimate(text);
				} else if (d.getMedia() != null) {
					// Media-specific estimation could be added here.
				}

			}
		}
		payload.setEstimatedTokens(estimatedTokens);
	}

	/**
	 * Internal method for streaming document references into message fragments.
	 *
	 * @param reference The document reference.
	 * @param data      The ingestion handler data.
	 * @param hash      The document hash, if applicable.
	 * @return A stream of content message fragments.
	 */
	private Stream<GAbstractContentMessageFragmentPayload> internalStream(GDocumentReference reference,
			IngestionHandlerData data, String hash) {
		if (LOGGER.isDebugEnabled() && reference != null) {
			LOGGER.debug("Doing internal streaming of=>" + reference.getCode());
		}
		if (data.isSingleMessageRappresentable()) {
			GDocumentMessageFragmentPayload payload = new GDocumentMessageFragmentPayload();
			payload.setDocumentReference(reference);
			payload.setHashableContent(data.isHashableContent());
			payload.setRequiresEmbeddingHandshake(true);
			payload.setFragmentType(MessageFragmentType.SINGLE_FRAGMENT);
			payload.setDocuments(data.getStream().toList());
			computeTokensCount(payload);
			if (payload.getDocuments().isEmpty()) {
				return Stream.of();
			}
			if (hash != null) {
				payload.setHash(hash);
			}
			if (data.isHashableContent() && hash == null) {
				try {
					payload.setHash(hashingService.recalculateHash(payload.getDocuments()));
				} catch (NoSuchAlgorithmException | IOException e) {
					LOGGER.error("Error computing hash", e);
				}
			}
			return Stream.of(payload);
		} else {
			return chunked(data.getStream(), DOCUMENTS_CHUNKS_NR).map(x -> {
				GDocumentMessageFragmentPayload payload = new GDocumentMessageFragmentPayload();
				payload.setDocumentReference(reference);
				payload.setDocuments(x);
				payload.setHashableContent(data.isHashableContent());
				payload.setRequiresEmbeddingHandshake(true);
				payload.setFragmentType(MessageFragmentType.STREAM_FRAGMENT);
				computeTokensCount(payload);
				return payload;
			});
		}
	}

	/**
	 * Streams content by considering both timestamp and hash.
	 *
	 * @param reference    The document reference.
	 * @param handler      The content management system handler.
	 * @param handlerCache A cache for handler operations.
	 * @return A stream of content message fragments, or null if no valid data.
	 * @throws GeboIngestionException            if ingestion fails.
	 * @throws IOException                       if an I/O error occurs.
	 * @throws GeboContentHandlerSystemException if content handling fails.
	 * @throws NoSuchAlgorithmException          if hash calculation fails.
	 */
	private Stream<GAbstractContentMessageFragmentPayload> streamConsideringTimestampAndHash(
			GDocumentReference reference, IGContentManagementSystemHandler handler, Map<String, Object> handlerCache)
			throws GeboIngestionException, IOException, GeboContentHandlerSystemException, NoSuchAlgorithmException {
		IngestionHandlerData data = ingestionHandler.handleContent(reference,
				handler.streamContent(StreamingPurpose.INGESTING, reference, handlerCache));
		if (data.isUnmanagedContent()) {
			reference.setUnmanagedContentType(true);
			return null;
		}
		if (!data.isHashableContent() || reference.getModificationDate() == null) {
			return internalStream(reference, data, null);
		}
		TreeMap<Date, List<ContentHandshakeData>> bymodificationDate = new TreeMap<>();
		List<ContentHandshakeData> withoutDate = new ArrayList<>();
		// closed when read: the stream holds an open cursor on the database
		try (Stream<ContentHandshakeData> found = chRepository.findByContentCode(reference.getCode())) {
			Stream<ContentHandshakeData> feedbacks = found;
			if (feedbacks != null) {
				feedbacks = feedbacks.filter(x -> {
					return x.getProcessed() != null && x.getProcessed();
				});
				feedbacks.forEach(x -> {
					if (x.getModificationDate() != null) {
						if (!bymodificationDate.containsKey(x.getModificationDate())) {
							bymodificationDate.put(x.getModificationDate(), new ArrayList<>());
						}
						bymodificationDate.get(x.getModificationDate()).add(x);
					} else if (x.getCreationdDate() != null) {
						if (!bymodificationDate.containsKey(x.getCreationdDate())) {
							bymodificationDate.put(x.getCreationdDate(), new ArrayList<>());
						}
						bymodificationDate.get(x.getCreationdDate()).add(x);
					} else {
						withoutDate.add(x);
					}
				});
			}
		}
		List<ContentHandshakeData> instances = bymodificationDate.get(reference.getModificationDate());
		if (instances == null) {
			return internalStream(reference, data, null);
		}
		List<Document> forhash = data.getStream().toList();
		String hash = hashingService.recalculateHash(forhash);
		// Replace again stream
		data.setStream(forhash.stream());
		if (!instances.stream().anyMatch(x -> {
			return x.getHash() != null && x.getHash().equals(hash);
		})) {
			return internalStream(reference, data, hash);
		}
		return null;
	}

	// Number of documents to be chunked together while streaming.
	private final static int DOCUMENTS_CHUNKS_NR = 30;

	/**
	 * Divides a stream into chunks of specified size.
	 *
	 * @param stream    the stream to be chunked.
	 * @param chunkSize the size of each chunk.
	 * @param <T>       the type of elements in the stream.
	 * @return a stream of lists, each containing a chunk of the input stream.
	 */
	static <T> Stream<List<T>> chunked(Stream<T> stream, int chunkSize) {
		AtomicInteger index = new AtomicInteger(0);

		return stream.collect(Collectors.groupingBy(x -> index.getAndIncrement() / chunkSize)).entrySet().stream()
				.sorted(Map.Entry.comparingByKey()).map(Map.Entry::getValue);
	}

	/**
	 * Streams data for a given document reference.
	 *
	 * @param reference the reference to the document.
	 * @param handler   the content management system handler.
	 * @param cache     the cache for the handler.
	 * @return a stream of content message fragments, or null if not applicable.
	 * @throws GeboIngestionException            if ingestion fails.
	 * @throws IOException                       if an I/O error occurs.
	 * @throws GeboContentHandlerSystemException if content handling fails.
	 * @throws NoSuchAlgorithmException          if hash calculation fails.
	 */
	private Stream<GAbstractContentMessageFragmentPayload> streamData(GDocumentReference reference,
			IGContentManagementSystemHandler handler, Map cache)
			throws GeboIngestionException, IOException, GeboContentHandlerSystemException, NoSuchAlgorithmException {
		IngestionHandlerData data = null;
		if (handler.isIngestedAsGeboDocument()) {
			GeboDocument geboDocument = handler.readDocument(reference, cache);
			data = ingestionHandler.handleContent(reference, geboDocument);
		} else {
			data = ingestionHandler.handleContent(reference,
					handler.streamContent(StreamingPurpose.INGESTING, reference, cache));

		}
		if (data.isUnmanagedContent()) {
			reference.setUnmanagedContentType(true);
			return null;
		}
		return internalStream(reference, data, null);
	}

	/**
	 * Determines if a given document reference is processable based on the
	 * evaluation policy.
	 *
	 * @param evaluationPolicy the evaluation policy to apply.
	 * @param docref           the document reference to check.
	 * @param handler          the content management system handler.
	 * @param handlerCache     the cache for handler operations.
	 * @return true if the document is processable; false otherwise.
	 */
	@Override
	public boolean isProcessable(SendEvaluationPolicy evaluationPolicy, GDocumentReference docref,
			IGContentManagementSystemHandler handler, Map<String, Object> handlerCache) {

		return ingestionHandler.isProcessable(docref);
	}

}