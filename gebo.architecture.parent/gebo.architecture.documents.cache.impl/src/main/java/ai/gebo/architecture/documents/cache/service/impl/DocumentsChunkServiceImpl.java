package ai.gebo.architecture.documents.cache.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.Flow.Publisher;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter.Builder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

import ai.gebo.architecture.ai.model.ITokensCountable;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.documents.cache.config.GeboDocumentsCacheConfig;
import ai.gebo.architecture.documents.cache.model.AbstractChunkingSpecs;
import ai.gebo.architecture.documents.cache.model.ChunkingPolicy;
import ai.gebo.architecture.documents.cache.model.ChunkingParams;
import ai.gebo.architecture.documents.cache.model.DocumentChunk;
import ai.gebo.architecture.documents.cache.model.DocumentChunkType;
import ai.gebo.architecture.documents.cache.model.DocumentChunkingResponse;
import ai.gebo.architecture.documents.cache.model.DocumentChunksSet;
import ai.gebo.architecture.documents.cache.model.IDocumentChunkWithRef;
import ai.gebo.architecture.documents.cache.model.TextChunkingSpecs;
import ai.gebo.architecture.documents.cache.repository.ChunkingSessionRepository;
import ai.gebo.architecture.documents.cache.repository.DocumentChunkOperationRepository;
import ai.gebo.architecture.documents.cache.service.DocumentCacheAccessException;
import ai.gebo.architecture.documents.cache.service.IDocumentsCacheService;
import ai.gebo.architecture.documents.cache.service.IDocumentsChunkService;
import ai.gebo.architecture.documents.cache.service.impl.model.ChunkingSession;
import ai.gebo.architecture.documents.cache.service.impl.model.DocumentChunkOperation;
import ai.gebo.architecture.documents.cache.service.impl.model.DocumentHeaderContext;
import ai.gebo.architecture.multithreading.IGeboThreadManager;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.service.IKeywordMatcherService;
import ai.gebo.config.service.IGGeboConfigService;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.IGComponentOriginatedDocument;
import ai.gebo.model.base.TypedInputStream;
import ai.gebo.security.services.ReactiveIdentityUtil;
import ai.gebo.system.ingestion.GeboIngestionException;
import ai.gebo.system.ingestion.IGAIDocumentMetaDataEnricher;
import ai.gebo.system.ingestion.ContentHash;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.system.ingestion.IGLanguageDetector;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler.IngestionHandlerData;
import ai.gebo.system.ingestion.model.MetaDataHeaderInfos;
import jakarta.el.MethodNotFoundException;
import reactor.core.Exceptions;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.ParallelFlux;
import reactor.core.scheduler.Scheduler;

@Service

public class DocumentsChunkServiceImpl
		extends AbstractCacheEntryCleanupService<DocumentChunkOperation, DocumentChunkOperationRepository>
		implements IDocumentsChunkService {

	private static final String ERROR_ACCESSING_DOCUMENT = "Error accessing document";
	private static final String CANNOT_SERIALIZE_SEARCH_RESULT = "Cannot serialize searchResult";
	private final DocumentChunkOperationRepository documentChunkOperationRepository;
	private static final String CHUNKS_CACHE_DIRECTORY_NAME = ".CHCACHE";
	/**
	 * The metadata header of a document's chunks - knowledge base, project, data source,
	 * category. A document being ingested brings the first three with its message
	 * ({@code context}), read once when its publishing started: nothing is looked up.
	 * Otherwise they are looked up here, and the one that cannot be found is missing in
	 * the header: enrichment is best effort and never aborts the batch.
	 */
	private MetaDataHeaderInfos metaDataHeaderOf(Document doc, GDocumentReference dr, DocumentHeaderContext context) {
		if (context != null) {
			return this.metaDataEnricher.createMetaDataHeader(List.of(doc), dr, context.toKnowledgeBase(),
					context.toProject(), context.toEndpoint());
		}
		final GProject project = dr.getParentProjectCode() == null ? null
				: lookup(dr, "project",
						() -> persistentObjectManager.findById(GProject.class, dr.getParentProjectCode()));
		final GKnowledgeBase knowledgeBase = dr.getRootKnowledgebaseCode() == null ? null
				: lookup(dr, "knowledge base",
						() -> persistentObjectManager.findById(GKnowledgeBase.class, dr.getRootKnowledgebaseCode()));
		final GProjectEndpoint endpoint = dr.getProjectEndpointReference() == null ? null
				: lookup(dr, "data source", () -> persistentObjectManager
						.findByReference(dr.getProjectEndpointReference(), GProjectEndpoint.class));
		return this.metaDataEnricher.createMetaDataHeader(List.of(doc), dr, knowledgeBase, project, endpoint);
	}

	private interface Lookup<T> {
		T find() throws GeboPersistenceException;
	}

	/** What is found, or null: the class of a data source is only in its own service. */
	private static <T> T lookup(GDocumentReference dr, String what, Lookup<T> lookup) {
		try {
			return lookup.find();
		} catch (GeboPersistenceException e) {
			LOGGER.warn("Could not resolve the " + what + " of document " + dr.getCode()
					+ ": its chunks' metadata header goes without it", e);
			return null;
		}
	}

	/** The bytes of media a chunk set holds before it is written and another begun. */
	static final long MEDIA_BYTES_PER_CHUNK_SET = 8L * 1024 * 1024;
	private final static Map<String, TokenTextSplitter> splittersCache = new Hashtable<String, TokenTextSplitter>();
	static {
		get(TextChunkingSpecs.DEFAULT_SPECS);
	}
	private final GeboDocumentsCacheConfig cacheConfig;
	private final IDocumentsCacheService cacheService;
	private final IGGeboConfigService configService;
	private final IGAIDocumentMetaDataEnricher metaDataEnricher;
	private final IGDocumentReferenceIngestionHandler ingestionHandler;
	private final IGDocumentReferenceFactory docReferenceFactory;
	private final IGPersistentObjectManager persistentObjectManager;
	private final IGeboThreadManager geboThreadManager;
	private final IKeywordMatcherService keywordMatcherService;
	private final IGLanguageDetector languageDetector;
	/** Shorter texts are not detected: the detector says so itself, it often gives nothing. */
	static final int MIN_LANGUAGE_DETECTION_CHARS = 30;
	/** A detected language below this probability is not trusted. */
	static final double MIN_LANGUAGE_CONFIDENCE = 0.5;
	private final ChunkingSessionRepository chunkingSessionRepo;
	private final static JTokkitTokenCountEstimator estimator = new JTokkitTokenCountEstimator();
	private final static ObjectMapper objectMapper = new ObjectMapper();
	private final static Logger LOGGER = LoggerFactory.getLogger(DocumentsChunkServiceImpl.class);
	private final static long ttlCacheIt = 10 * 60 * 1000;// tokenizing request has 5 minute validity
	private final Scheduler chunkingScheduler;

	public DocumentsChunkServiceImpl(IDocumentsCacheService cacheService, IGGeboConfigService configService,
			DocumentChunkOperationRepository chunkOperationRepository, IGAIDocumentMetaDataEnricher metaDataEnricher,
			IGDocumentReferenceIngestionHandler ingestionHandler, IGDocumentReferenceFactory docReferenceFactory,
			IGeboThreadManager geboThreadManager, IGPersistentObjectManager persistentObjectManager,
			GeboDocumentsCacheConfig cacheConfig, ChunkingSessionRepository chunkingSessionRepo,
			DocumentChunkOperationRepository documentChunkOperationRepository,
			IKeywordMatcherService keywordMatcherService, IGLanguageDetector languageDetector) {
		super(chunkOperationRepository, ttlCacheIt);
		this.cacheService = cacheService;
		this.configService = configService;
		this.ingestionHandler = ingestionHandler;
		this.persistentObjectManager = persistentObjectManager;
		this.metaDataEnricher = metaDataEnricher;
		this.docReferenceFactory = docReferenceFactory;
		this.geboThreadManager = geboThreadManager;
		this.chunkingScheduler = geboThreadManager.getScheduler();
		this.cacheConfig = cacheConfig;
		this.chunkingSessionRepo = chunkingSessionRepo;
		this.documentChunkOperationRepository = documentChunkOperationRepository;
		this.keywordMatcherService = keywordMatcherService;
		this.languageDetector = languageDetector;
	}

	/**
	 * The language of the matching keywords (most often written by a model, in any
	 * language), detected once for the whole document; null when they are too short or
	 * the detection is not trusted.
	 */
	String keywordsLanguage(List<String> keywords) {
		if (keywords == null || keywords.isEmpty() || languageDetector == null) {
			return null;
		}
		final String text = String.join(" ", keywords);
		if (text.length() < MIN_LANGUAGE_DETECTION_CHARS) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("keywordsLanguage(...) " + text.length() + " character(s) of keywords, too short to detect");
			}
			return null;
		}
		try {
			final IGLanguageDetector.DetectedLanguage detected = languageDetector.detect(text);
			final String language = detected != null && detected.getConfidence() >= MIN_LANGUAGE_CONFIDENCE
					&& detected.getLanguage() != null && !detected.getLanguage().isBlank() ? detected.getLanguage()
							: null;
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("keywordsLanguage(...) detected:" + detected + " used:" + language);
			}
			return language;
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Cannot detect the language of the matching keywords, their stop words fall back: " + e);
			return null;
		}
	}

	/**
	 * The languages whose stop words a chunk is matched with: the keywords' and the
	 * chunk's own, as the ingestion detected it, when trusted.
	 */
	static List<String> matchingLanguages(String keywordsLanguage, Map<String, Object> chunkMetadata) {
		final List<String> languages = new ArrayList<String>(2);
		if (keywordsLanguage != null) {
			languages.add(keywordsLanguage);
		}
		final Object language = chunkMetadata != null ? chunkMetadata.get(DocumentMetaInfos.LANGUAGE) : null;
		final Object confidence = chunkMetadata != null ? chunkMetadata.get(DocumentMetaInfos.LANGUAGE_CONFIDENCE)
				: null;
		double trust = 0;
		if (confidence instanceof Number number) {
			trust = number.doubleValue();
		} else if (confidence != null) {
			try {
				trust = Double.parseDouble(confidence.toString());
			} catch (NumberFormatException e) {
				trust = 0;
			}
		}
		if (language != null && !language.toString().isBlank() && trust >= MIN_LANGUAGE_CONFIDENCE
				&& !languages.contains(language.toString())) {
			languages.add(language.toString());
		}
		return languages;
	}

	@Override
	public DocumentChunkingResponse getChunkSet(IGComponentOriginatedDocument document, ChunkingParams params,
			String chunkSessionId) throws DocumentCacheAccessException, IOException {
		return getChunkSet(document, params, chunkSessionId, null);
	}

	private DocumentChunkingResponse getChunkSet(IGComponentOriginatedDocument document, ChunkingParams params,
			String chunkSessionId, DocumentHeaderContext headerContext)
			throws DocumentCacheAccessException, IOException {
		checkExistence(chunkSessionId);
		if (params.getChunkingPolicy() != null
				&& params.getChunkingPolicy() == ChunkingPolicy.MATCHING_CHUNKS_AFTER_THREASHOLD
				&& (params.getTokensThreashold() == null || params.getTokensThreashold() <= 0)) {
			throw new IllegalStateException(
					"When the chunking policy is MATCHING_CHUNKS_AFTER_THREASHOLD tokensThreashold is to be >0");
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin getChunk(" + document.getCode() + ",...)");
		}
		List<AbstractChunkingSpecs> chunkingSpecs = params.getChunkingSpecs();
		final boolean enrichWithMetaData = params.isEnrichWithMetaData();
		final boolean samplingMode = params.isSamplingMode();
		final long sampledTokens = params.getSampledTokens();
		final long tokensPerChunkSet = params.getTokensPerChunkSet();
		// Take work directory
		String workDirectory = configService.getGeboWorkDirectory();
		// If caching folder do not exist create it
		Path rootCachePath = Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME);
		Files.createDirectories(rootCachePath);
		// if no chunking specification is added than is an invalid call
		if (chunkingSpecs == null || chunkingSpecs.isEmpty())
			throw new DocumentCacheAccessException("No chunking specs");
		// the media asked beside the texts (images, recordings, videos): the ones the readers
		// give are returned as they are, whole, each a chunk of its kind; none asked, none
		// returned. A sample of a document, and the chunks picked by keywords, are text only
		final java.util.Set<DocumentChunkType> mediaAsked = new java.util.HashSet<>();
		if (!samplingMode && (params.getChunkingPolicy() == null
				|| params.getChunkingPolicy() == ChunkingPolicy.SPLIT_CHUNKS)) {
			chunkingSpecs.stream().filter(x -> x.getChunkType() != null && x.getChunkType().isMedia())
					.forEach(x -> mediaAsked.add(x.getChunkType()));
		}
		// the chunks already made of this document version with the same parameters, by any
		// session, whose files are here: reused, the session recording its own record
		final DocumentChunkingResponse reused = reuse(document, params, chunkSessionId, headerContext);
		if (reused != null) {
			return reused;
		}
		// We have to calculate chunking from scratch
		Optional<AbstractChunkingSpecs> textConfig = chunkingSpecs.stream()
				.filter(x -> x.getChunkType() == DocumentChunkType.TEXT).findFirst();
		final DocumentChunkingResponse response = new DocumentChunkingResponse();
		final List<Throwable> exceptions = new ArrayList<Throwable>();
		TokenTextSplitter tokensplitter = null;
		if (textConfig.get() instanceof TextChunkingSpecs textSpecs) {

			tokensplitter = get(textSpecs);
		}
		final TokenTextSplitter usedSplitter = tokensplitter;

		response.setEmpty(true);
		// We ask the cacheService to stream the document
		TypedInputStream is = null;
		try {
			is = this.cacheService.streamDocument(StreamingPurpose.INGESTING, document);

			if (is != null && is.getInputStream() != null) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Doing raw ingestion");
				}

				IngestionHandlerData content = null;
				if (document instanceof GDocumentReference dr) {
					content = ingestionHandler.handleContent(dr, is);
				} else if (document instanceof SearchResult searchResult) {

					GDocumentReference fakeDr = encodeDocumentReference(document, is, searchResult);
					content = ingestionHandler.handleContent(fakeDr, is);
				} else
					throw new RuntimeException("Unknown reference object type");

				if (!content.isUnmanagedContent()) {
					// if we have an handled content from the ingestion layer we proceed
					Stream<Document> docsStream = mediaAsked.isEmpty() ? content.getStream()
							: content.getStreamWithMedia();
					// We use streaming so huge files or huge datasets are streamed directly to the
					// disk in chunks without heavy memory use
					// Start filling the chunkOperation to remain saved in mongodb for later use and
					// next chunk calls
					final DocumentChunkOperation chunkOperation = new DocumentChunkOperation();
					final List<DocumentChunksSet> chunkSets = new ArrayList<DocumentChunksSet>();
					chunkOperation.setEnrichWithMetaData(enrichWithMetaData);
					chunkOperation.setHeaderContext(headerContext);
					chunkOperation.setChunkingSpecs(chunkingSpecs);
					// what makes the chunks reusable by another session, and producible again
					chunkOperation.setChunkingParams(params);
					chunkOperation.setDocumentModificationDate(document.getModificationDate());
					// the ACL the chunks' metadata carry: chunks made under another ACL are not reused
					chunkOperation.setAclAliases(aclOf(document));
					chunkOperation.setOriginalDocumentCode(document.getCode());
					chunkOperation.setChunkingSessionId(chunkSessionId);
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Start looping contents stream");
					}
					final boolean chunkAll = params.getChunkingPolicy() == null
							|| params.getChunkingPolicy() == ChunkingPolicy.SPLIT_CHUNKS;
					// the stop words ignored in the matching keywords are the ones of their
					// language and of each chunk's (see matchingLanguages)
					final String keywordsLanguage = chunkAll ? null : keywordsLanguage(params.getMatchingKeywords());
					final AtomicLong atomicLong = new AtomicLong(0l);
					final AtomicBoolean samplingBudgetReached = new AtomicBoolean(false);
					// the hash of the whole text, computed while it is read: what tells a changed
					// document from one only touched (a sample reads part of it: no hash)
					final ContentHash contentHash = samplingMode ? null : new ContentHash();
					docsStream.forEach(doc -> {
						if (samplingBudgetReached.get())
							return;
						if (contentHash != null && doc.isText()) {
							contentHash.add(doc.getText());
						}
						if (!doc.isText()) {
							// a media of the document: returned as it is, whole, when its kind was asked
							try {
								final org.springframework.ai.content.Media media = doc.getMedia();
								final String mediaType = media != null && media.getMimeType() != null
										? media.getMimeType().toString()
										: null;
								final DocumentChunkType kind = DocumentChunkType.ofMediaMimeType(mediaType);
								if (kind == null || !mediaAsked.contains(kind)) {
									return;
								}
								final byte[] bytes = media.getDataAsByteArray();
								final DocumentChunk chunk = DocumentChunk.ofMedia(document.getCode(), mediaType, bytes,
										doc.getMetadata());
								if (chunk == null) {
									return;
								}
								// the header the text chunks open with, for whoever writes the media as text
								if (enrichWithMetaData && document instanceof GDocumentReference dr) {
									try {
										final MetaDataHeaderInfos header = metaDataHeaderOf(doc, dr, headerContext);
										if (header != null && header.metaDataHeader != null
												&& !header.metaDataHeader.isBlank()) {
											chunk.getMetaData().put(DocumentMetaInfos.GEBO_EMBEDDING_METADATA,
													header.metaDataHeader);
										}
									} catch (RuntimeException noHeader) {
										LOGGER.debug("No metadata header for a media of " + document.getCode() + ": "
												+ noHeader);
									}
								}
								if (contentHash != null) {
									// a changed image changes the document, as a changed text does
									contentHash.add(mediaType + ":" + bytes.length + ":" + java.util.Arrays.hashCode(bytes));
								}
								chunk.setChunkPosition(atomicLong.incrementAndGet());
								chunk.setBytesSize((long) bytes.length);
								chunk.setTokensSize(0l);
								chunk.setChunkingSessionId(chunkSessionId);
								chunk.getMetaData().put(DocumentMetaInfos.GEBO_BYTES_LENGTH, bytes.length);
								response.setEmpty(false);
								chunkOperation.setTotalBytesSize(chunkOperation.getTotalBytesSize() + bytes.length);
								chunkOperation.setTotalChunks(chunkOperation.getTotalChunks() + 1);
								DocumentChunksSet currentChunkSet = null;
								if (chunkSets.isEmpty()) {
									currentChunkSet = new DocumentChunksSet();
									currentChunkSet.setChunkingSessionId(chunkSessionId);
									chunkSets.add(currentChunkSet);
									chunkOperation.getChunkSetsList().add(currentChunkSet.getId());
								} else {
									currentChunkSet = chunkSets.get(0);
								}
								currentChunkSet.getChunks().add(chunk);
								currentChunkSet.setTotalBytes(currentChunkSet.getTotalBytes() + chunk.getBytesSize());
								// a set holding media is written once it weighs enough: its files stay of a
								// size that is read and sent in one piece
								if (currentChunkSet.getTotalBytes() > MEDIA_BYTES_PER_CHUNK_SET) {
									Path writtenFile = Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME,
											currentChunkSet.getId());
									objectMapper.writeValue(writtenFile.toFile(), currentChunkSet);
									chunkSets.clear();
								}
								if (response.getCurrentChunkSet() == null) {
									response.setCurrentChunkSet(currentChunkSet);
								}
								if (LOGGER.isDebugEnabled()) {
									LOGGER.debug("document " + document.getCode() + " media chunk " + kind + " "
											+ mediaType + " of " + bytes.length + " byte(s) at position "
											+ chunk.getChunkPosition());
								}
							} catch (Throwable th) {
								LOGGER.error("Exception in taking a media of file " + document.getCode(), th);
								exceptions.add(th);
							}
							return;
						}
						try {
							MetaDataHeaderInfos metaDataHeader = null;
							// We calculate metaDataHeader if enrichWithMetaData is true (it will be the
							// same metadata for all other chunks)
							if (enrichWithMetaData && metaDataHeader == null && doc.isText()
									&& document instanceof GDocumentReference dr) {
								metaDataHeader = metaDataHeaderOf(doc, dr, headerContext);
							}
							// discard zero length contents
							if (usedSplitter != null && doc.isText() && doc.getText() != null
									&& doc.getText().trim().length() > 0) {

								List<Document> outContents = usedSplitter.split(doc);
								if (enrichWithMetaData && metaDataHeader != null) {
									List<Document> withMetaData = new ArrayList<Document>();
									for (Document thisDoc : outContents) {
										withMetaData.add(this.metaDataEnricher.enrich(thisDoc, metaDataHeader));
									}
									outContents = withMetaData;
								}

								// the document is empty when none of its pages gives a chunk (see below),
								// not when its last page gives none: a page number alone, under the least
								// chunk length, took a whole document for an empty file
								for (Document _document : outContents) {
									// the position in the document, counted on every split chunk: a chunk left
									// out by a matching policy keeps its place, so consecutive positions are
									// contiguous text
									final long position = atomicLong.incrementAndGet();
									boolean considerChunk = chunkAll;
									int bytesSize = _document.getText() != null ? _document.getText().length() * 2 : 0;
									int tokensSize = _document.getText() != null && _document.isText()
											? estimator.estimate(_document.getText())
											: 0;
									long currentTokensLength = chunkOperation.getTotalTokensSize()
											+ ((long) tokensSize);
									if (!chunkAll && params.getChunkingPolicy() != null) {
										int nhits = 1;
										if (params.getKeywordHits() != null && params.getKeywordHits() > 0) {
											nhits = params.getKeywordHits();
										}
										switch (params.getChunkingPolicy()) {
										case MATCHING_CHUNKS_AFTER_THREASHOLD: {

											if (currentTokensLength >= params.getTokensThreashold().longValue()) {

												considerChunk = this.keywordMatcherService.isMatching(
														params.getMatchingKeywords(), _document.getText(), nhits,
														matchingLanguages(keywordsLanguage, _document.getMetadata()));
											} else {
												considerChunk = true;
											}
										}
											break;
										case ONLY_MATCHING_CHUNKS: {
											considerChunk = this.keywordMatcherService.isMatching(
													params.getMatchingKeywords(), _document.getText(), nhits,
													matchingLanguages(keywordsLanguage, _document.getMetadata()));
										}
											break;
										}
									}
									if (samplingMode) {
										if (currentTokensLength > sampledTokens)
											samplingBudgetReached.set(true);
									}
									if (considerChunk) {
										_document.getMetadata().put(DocumentMetaInfos.GEBO_BYTES_LENGTH, bytesSize);
										_document.getMetadata().put(DocumentMetaInfos.GEBO_TOKEN_LENGTH, tokensSize);
										response.setEmpty(false);
										DocumentChunk chunk = DocumentChunk.ofText(document.getCode(),
												_document.getText(), _document.getMetadata());
										chunk.setChunkPosition(position);

										chunk.setBytesSize((long) bytesSize);
										chunk.setTokensSize((long) tokensSize);
										chunk.setChunkingSessionId(chunkSessionId);
										chunkOperation.setTotalBytesSize(
												chunkOperation.getTotalBytesSize() + ((long) bytesSize));
										chunkOperation.setTotalTokensSize(
												chunkOperation.getTotalTokensSize() + ((long) tokensSize));
										chunkOperation.setTotalChunks(chunkOperation.getTotalChunks() + 1);
										DocumentChunksSet currentChunkSet = null;
										if (chunkSets.isEmpty()) {
											currentChunkSet = new DocumentChunksSet();
											currentChunkSet.setChunkingSessionId(chunkSessionId);
											chunkSets.add(currentChunkSet);
											chunkOperation.getChunkSetsList().add(currentChunkSet.getId());
										} else {
											currentChunkSet = chunkSets.get(0);
										}
										currentChunkSet.getChunks().add(chunk);
										currentChunkSet
												.setTotalBytes(currentChunkSet.getTotalBytes() + chunk.getBytesSize());
										currentChunkSet.setTotalTokens(
												currentChunkSet.getTotalTokens() + chunk.getTokensSize());

										if ((!samplingMode) && currentChunkSet.getTotalTokens() > tokensPerChunkSet) {
											Path writtenFile = Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME,
													currentChunkSet.getId());
											if (LOGGER.isDebugEnabled()) {
												LOGGER.debug("document " + document.getCode() + " Writing chunk=>"
														+ currentChunkSet.getId() + " tokens=>"
														+ currentChunkSet.getTotalTokens());
											}
											objectMapper.writeValue(writtenFile.toFile(), currentChunkSet);
											chunkSets.clear();
										}
										if (response.getCurrentChunkSet() == null) {
											response.setCurrentChunkSet(currentChunkSet);
										}
									}
								}

							}
						} catch (Throwable th) {
							LOGGER.error("Exception in reading file " + document.getCode(), th);
							exceptions.add(th);
						}

					});
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("End looping contents stream");
					}
					if (!exceptions.isEmpty()) {
						// the chunk sets written so far are no cache: no record will name them
						cleanupResources(chunkOperation);
						throw new DocumentCacheAccessException("Cannot split in chunk because of an exception",
								exceptions);
					}
					// the count the positions refer to, on the chunks returned now: the chunk sets
					// read later get it from the operation (see getNextChunkSet). A sample is
					// merged below into a single chunk, 1 of 1, whatever it was read from
					chunkOperation.setDocumentChunks(samplingMode ? 1l : atomicLong.get());
					if (response.getCurrentChunkSet() != null && response.getCurrentChunkSet().getChunks() != null) {
						for (DocumentChunk chunk : response.getCurrentChunkSet().getChunks()) {
							chunk.setChunksCount(atomicLong.get());
						}
					}
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("document " + document.getCode() + " split into " + atomicLong.get()
								+ " chunk(s), " + chunkOperation.getTotalChunks() + " kept by policy:"
								+ params.getChunkingPolicy() + ", " + chunkOperation.getTotalTokensSize() + " (tok) "
								+ chunkOperation.getTotalBytesSize() + " byte(s)");
					}
					if (contentHash != null) {
						chunkOperation.setContentHash(contentHash.hex());
						response.setContentHash(chunkOperation.getContentHash());
						if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("document " + document.getCode() + " text hash:" + chunkOperation.getContentHash()
									+ " over " + contentHash.getTexts() + " text(s)");
						}
					}
					if (!chunkSets.isEmpty()) {
						DocumentChunksSet currentChunkSet = chunkSets.get(0);
						if (samplingMode) {
							currentChunkSet = this.mergeInSingleton(chunkSets, sampledTokens);
							chunkOperation.setChunkSetsList(List.of(currentChunkSet.getId()));
							response.setCurrentChunkSet(currentChunkSet);
						}
						Path writtenFile = Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME, currentChunkSet.getId());
						if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("document " + document.getCode() + " Writing chunk=>" + currentChunkSet.getId()
									+ " tokens=>" + currentChunkSet.getTotalTokens());
						}
						objectMapper.writeValue(writtenFile.toFile(), currentChunkSet);
						chunkSets.clear();
					}
					if (!chunkOperation.getChunkSetsList().isEmpty() && chunkSessionId != null
							&& !exists(chunkSessionId)) {
						// the session no longer exists (its retention passed while this chunking ran):
						// nothing will read these chunks. A session only disposed meanwhile still
						// records them, its files released after the grace period
						LOGGER.warn("Chunking of " + document.getCode() + " ended after its session " + chunkSessionId
								+ " was deleted: its " + chunkOperation.getChunkSetsList().size()
								+ " chunk set(s) deleted, not recorded");
						cleanupResources(chunkOperation);
						return response;
					}
					if (!chunkOperation.getChunkSetsList().isEmpty()) {
						response.setId(chunkOperation.getId());
						chunkOperation.setLastAccessed(new Date());

						response.setTotalBytesSize(chunkOperation.getTotalBytesSize());
						response.setTotalTokensSize(chunkOperation.getTotalTokensSize());
						response.setTotalChunksNumber(chunkOperation.getTotalChunks());
						response.setChunkingSessionId(chunkSessionId);
						repository.insert(chunkOperation);
						int index = chunkOperation.getChunkSetsList().indexOf(response.getCurrentChunkSet().getId());
						if (chunkOperation.getChunkSetsList().size() > index + 1) {
							response.setNextChunkSetId(chunkOperation.getChunkSetsList().get(index + 1));
						}
						if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("Saved chunking operation for (" + document.getCode() + ",...) nchunks="
									+ chunkOperation.getChunkSetsList().size());
						}
					}

				}
			}
		} catch (GeboContentHandlerSystemException | GeboIngestionException e) {
			LOGGER.error(ERROR_ACCESSING_DOCUMENT, e);
			throw new DocumentCacheAccessException(ERROR_ACCESSING_DOCUMENT, e);
		} finally {
			try {
				is.getInputStream().close();
			} catch (Throwable t) {
			}
		}
		if (LOGGER.isDebugEnabled())

		{
			LOGGER.debug("End getChunk(" + document.getCode() + ",...)");
		}
		return response;

	}

	private GDocumentReference encodeDocumentReference(IGComponentOriginatedDocument document, TypedInputStream is,
			SearchResult searchResult) throws GeboContentHandlerSystemException {
		String code = searchResult.getCode();
		String uriCandidate1 = searchResult.getResultReference() != null
				&& searchResult.getResultReference().getUri() != null ? searchResult.getResultReference().getUri()
						: null;
		String nameCandidate1 = searchResult.getResultReference() != null
				&& searchResult.getResultReference().getName() != null ? searchResult.getResultReference().getName()
						: null;
		String nameCandidate2 = null;
		if (searchResult.getNavigationReference() != null) {
			if ((searchResult.getNavigationReference().path != null
					&& searchResult.getNavigationReference().path.name != null)) {
				nameCandidate2 = searchResult.getNavigationReference().path.name;
			}
		}
		String uri = uriCandidate1 != null ? uriCandidate1 : code;
		String name = nameCandidate1 != null ? nameCandidate1 : nameCandidate2 != null ? nameCandidate2 : uri;

		GDocumentReference fakeDr = docReferenceFactory.createReference(uri, name, is.getContentType(),
				is.getExtension(), null, document.getOriginComponent().getMessagingModuleId(),
				document.getOriginComponent().getMessagingComponentId());
		// createReference() defaults the code to the URL; use the search result's own unique
		// code so the ingested Document's CONTENT_CODE is the SearchResult identity (matching
		// the internal path, where CONTENT_CODE is the GDocumentReference code), which lets a
		// ref built upstream from the typed SearchResult be joined to this Document by getCode().
		fakeDr.setCode(code);
		fakeDr.getCustomMetaInfos().put(DocumentMetaInfos.CONTENT_CODE, code);
		fakeDr.getCustomMetaInfos().put(DocumentMetaInfos.GEBO_FILE_NAME, name);
		if (uriCandidate1 != null)
			fakeDr.getCustomMetaInfos().put(DocumentMetaInfos.CONTENT_ORIGINAL_URL, uriCandidate1);
		try {

			String searchResultJSON = objectMapper.writeValueAsString(searchResult);
			fakeDr.getCustomMetaInfos().put(DocumentMetaInfos.GEBO_EXTERNAL_SEARCH_RESULT_JSON, searchResultJSON);
		} catch (Throwable th) {
			LOGGER.error(CANNOT_SERIALIZE_SEARCH_RESULT, th);
		}
		return fakeDr;
	}

	private DocumentChunksSet mergeInSingleton(List<DocumentChunksSet> chunkSets, long sampledTokens) {
		DocumentChunksSet singleton = chunkSets.get(0);
		DocumentChunk singletonChunk = new DocumentChunk();
		singletonChunk.setChunkingSessionId(singleton.getChunkingSessionId());
		singletonChunk.setChunkPosition(1l);
		singletonChunk.setMetaData(new HashMap<>());
		singletonChunk.setId(UUID.randomUUID().toString());

		List<DocumentChunk> chunks = new ArrayList<>();
		for (DocumentChunksSet set : chunkSets) {
			chunks.addAll(set.getChunks());
		}
		StringBuffer buffer = new StringBuffer();
		long tokensSize = 0;
		for (DocumentChunk documentChunk : chunks) {
			if (singletonChunk.getMimeType() == null)
				singletonChunk.setMimeType(documentChunk.getMimeType());
			if (singletonChunk.getOriginalDocumentCode() == null)
				singletonChunk.setOriginalDocumentCode(documentChunk.getOriginalDocumentCode());
			if (singletonChunk.getMetaData().isEmpty() && documentChunk.getMetaData() != null) {
				singletonChunk.getMetaData().putAll(documentChunk.getMetaData());
			}
			if (tokensSize + documentChunk.getTokensSize() < sampledTokens) {
				buffer.append(documentChunk.getChunkData());
				buffer.append("...");
				tokensSize += documentChunk.getTokensSize();
			} else {
				double tokensBudget = (sampledTokens - tokensSize);
				double trailSize = Math.min(tokensBudget * 4.2, documentChunk.getChunkData().length() - 1);
				String fragment = documentChunk.getChunkData().substring(0, (int) trailSize);
				buffer.append(fragment);
				break;
			}
		}
		singletonChunk.setChunkData(buffer.toString());
		singletonChunk.setChunksCount(1l);
		singletonChunk.setBytesSize((long) singletonChunk.getChunkData().length());
		singletonChunk.setTokensSize((long) ITokensCountable.stringsTokensSize(singletonChunk.getChunkData()));
		singleton.setChunks(List.of(singletonChunk));
		singleton.setTotalBytes(singletonChunk.getBytesSize());
		singleton.setTotalTokens(singletonChunk.getTokensSize());
		return singleton;
	}

	private boolean sameKeyWords(List<String> matchingKeywords, List<String> filteredKeywords) {
		TreeMap<String, Boolean> m1 = new TreeMap<String, Boolean>();
		if (matchingKeywords != null) {
			matchingKeywords.forEach(x -> {
				m1.put(x.toLowerCase(), true);
			});
		}
		TreeMap<String, Boolean> m2 = new TreeMap<String, Boolean>();
		if (filteredKeywords != null) {
			filteredKeywords.forEach(x -> {
				m2.put(x.toLowerCase(), true);
			});
		}
		return m1.toString().equals(m2.toString());
	}

	@Override
	public DocumentChunkingResponse getNextChunkSet(IGComponentOriginatedDocument document, String chunkRequestId,
			String chunkId, String chunkSessionId) throws DocumentCacheAccessException, IOException {
		checkExistence(chunkSessionId);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin getNextChunk(" + document.getCode() + ",'" + chunkRequestId + "','" + chunkId + "')");
		}
		Optional<DocumentChunkOperation> optionalChunkOperation = repository.findById(chunkRequestId);
		if (optionalChunkOperation.isEmpty())
			throw new DocumentCacheAccessException("Chunk operation invalid id or expired id =>" + chunkRequestId);
		DocumentChunkOperation operation = optionalChunkOperation.get();
		int index = operation.getChunkSetsList().indexOf(chunkId);
		if (index >= 0) {
			String workDirectory = configService.getGeboWorkDirectory();
			Path fileToRead = Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME, chunkId);
			if (!Files.exists(fileToRead)) {
				// released (its session disposed, the grace passed) or written on another
				// instance: the chunks are produced again, and read on from the same set
				final String target = chunkSessionId != null ? chunkSessionId : operation.getChunkingSessionId();
				final DocumentChunkOperation again = produceAgain(document, operation, target);
				if (again == null) {
					throw new DocumentCacheAccessException(
							"Chunk set " + chunkId + " of the chunking operation " + chunkRequestId + " is gone");
				}
				if (index >= again.getChunkSetsList().size()) {
					// the document gives fewer chunk sets now (its current content changed)
					LOGGER.warn("Chunks of document " + document.getCode() + " produced again in "
							+ again.getChunkSetsList().size() + " set(s), set " + (index + 1)
							+ " asked: no more chunks");
					final DocumentChunkingResponse none = new DocumentChunkingResponse();
					none.setEmpty(true);
					none.setId(again.getId());
					none.setChunkingSessionId(target);
					return none;
				}
				return getNextChunkSet(document, again.getId(), again.getChunkSetsList().get(index), target);
			}
			DocumentChunkingResponse response = new DocumentChunkingResponse();
			response.setEmpty(false);
			DocumentChunksSet chunkSet = objectMapper.readValue(fileToRead.toFile(), DocumentChunksSet.class);
			if (chunkSet.getChunks() != null) {
				// the count the positions refer to; an operation written before it was recorded
				// only knows the kept chunks
				final long documentChunks = operation.getDocumentChunks() > 0 ? operation.getDocumentChunks()
						: operation.getTotalChunks();
				for (DocumentChunk chunk : chunkSet.getChunks()) {
					chunk.setChunksCount(documentChunks);
					// a chunk file may be shared by sessions: the chunks read are the reader's
					if (chunkSessionId != null) {
						chunk.setChunkingSessionId(chunkSessionId);
					}
				}
			}
			if (chunkSessionId != null) {
				chunkSet.setChunkingSessionId(chunkSessionId);
			}
			response.setCurrentChunkSet(chunkSet);
			response.setId(chunkRequestId);
			response.setTotalChunksNumber(operation.getTotalChunks());
			response.setTotalBytesSize(operation.getTotalBytesSize());
			response.setTotalTokensSize(operation.getTotalTokensSize());
			response.setChunkingSessionId(chunkSessionId);
			response.setContentHash(operation.getContentHash());
			if (index < operation.getChunkSetsList().size() - 1) {
				String nextChunk = operation.getChunkSetsList().get(index + 1);
				response.setNextChunkSetId(nextChunk);
			}
			operation.setLastAccessed(new Date());
			// a record disposed meanwhile (its session ended) is not written again
			if (this.repository.existsById(operation.getId())) {
				this.repository.save(operation);
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End getNextChunk(" + document.getCode() + ",'" + chunkRequestId + "','" + chunkId + "')");
			}
			return response;
		} else
			throw new DocumentCacheAccessException(chunkId + " not part of the chunking operation " + chunkRequestId);

	}

	/**
	 * Whether the chunk files of an operation are in this work directory: an operation
	 * recorded by another instance (its own work directory) or whose files were cleaned
	 * up is no cache.
	 */
	private boolean hasChunkFiles(DocumentChunkOperation operation) {
		if (operation.getChunkSetsList() == null || operation.getChunkSetsList().isEmpty()) {
			return false;
		}
		final String workDirectory = configService.getGeboWorkDirectory();
		for (String chunkSetId : operation.getChunkSetsList()) {
			if (!Files.exists(Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME, chunkSetId))) {
				// a disposed session's files are released after the grace period: no anomaly
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Cached chunks of document " + operation.getOriginalDocumentCode() + " (operation "
							+ operation.getId() + ", session " + operation.getChunkingSessionId()
							+ ") have no file " + chunkSetId + " here: not used");
				}
				return false;
			}
		}
		return true;
	}

	/** The most recent records first. */
	private static final Comparator<DocumentChunkOperation> NEWEST_FIRST = Comparator
			.comparing(DocumentChunkOperation::getCreated, Comparator.nullsLast(Comparator.reverseOrder()));

	/**
	 * Whether two chunkings give the same chunks: every chunking parameter equal, the
	 * matching keywords in any order and case. False when either is unknown (a record
	 * written before the parameters were recorded).
	 */
	boolean sameChunking(ChunkingParams recorded, ChunkingParams asked) {
		if (recorded == null || asked == null) {
			return false;
		}
		final List<AbstractChunkingSpecs> recordedSpecs = recorded.getChunkingSpecs() != null
				? recorded.getChunkingSpecs()
				: List.of();
		final List<AbstractChunkingSpecs> askedSpecs = asked.getChunkingSpecs() != null ? asked.getChunkingSpecs()
				: List.of();
		return recorded.getChunkingPolicy() == asked.getChunkingPolicy()
				&& Objects.equals(recorded.getTokensThreashold(), asked.getTokensThreashold())
				&& Objects.equals(recorded.getKeywordHits(), asked.getKeywordHits())
				&& sameKeyWords(recorded.getMatchingKeywords(), asked.getMatchingKeywords())
				&& recordedSpecs.equals(askedSpecs) && recorded.isEnrichWithMetaData() == asked.isEnrichWithMetaData()
				&& recorded.getTokensPerChunkSet() == asked.getTokensPerChunkSet()
				&& recorded.isSamplingMode() == asked.isSamplingMode()
				&& recorded.getSampledTokens() == asked.getSampledTokens();
	}

	/**
	 * The ACL a document's chunks carry in their metadata, normalized: the document
	 * reference's (the ingestion handler writes it into every chunk), none for any other
	 * document (a search result).
	 */
	static List<Integer> aclOf(IGComponentOriginatedDocument document) {
		return GDocumentReferencePayload
				.normalizedAclAliases(document instanceof GDocumentReference dr ? dr.getAclAliases() : null);
	}

	/**
	 * Whether a record's chunks carry the ACL the document has now. False for a record
	 * written before its ACL was recorded: its chunks' ACL is unknown.
	 */
	static boolean sameAcl(DocumentChunkOperation recorded, IGComponentOriginatedDocument document) {
		return recorded.getAclAliases() != null
				&& GDocumentReferencePayload.normalizedAclAliases(recorded.getAclAliases()).equals(aclOf(document));
	}

	/**
	 * The chunks already made of this version of the document with the same parameters
	 * and under the same ACL (the chunks carry it in their metadata: an ACL changed alone
	 * makes them again), by any session, whose files are in this work directory; null when
	 * there are none. Another session's chunks are recorded for this session too (its own
	 * record, naming the same files): sessions never share a record, and the files stay
	 * while a record of a living session names them (see OrphanedCacheEntriesCleaner).
	 * Chunks opened by another header than the one asked are not reused either.
	 */
	private DocumentChunkingResponse reuse(IGComponentOriginatedDocument document, ChunkingParams params,
			String chunkSessionId, DocumentHeaderContext headerContext) throws DocumentCacheAccessException, IOException {
		final List<DocumentChunkOperation> records = repository.findByOriginalDocumentCode(document.getCode());
		final List<DocumentChunkOperation> sameVersion = records.stream()
				.filter(op -> sameChunking(op.getChunkingParams(), params)
						&& Objects.equals(op.getDocumentModificationDate(), document.getModificationDate())
						&& (headerContext == null || !params.isEnrichWithMetaData()
								|| headerContext.equals(op.getHeaderContext())))
				.toList();
		final Optional<DocumentChunkOperation> same = sameVersion.stream().filter(op -> sameAcl(op, document))
				.sorted(NEWEST_FIRST).filter(this::hasChunkFiles).findFirst();
		if (same.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				if (sameVersion.isEmpty()) {
					LOGGER.debug("reuse(" + document.getCode()
							+ ") no chunks of this version with these parameters here (" + records.size()
							+ " record(s) of the document): chunking it for session " + chunkSessionId);
				} else {
					LOGGER.debug("reuse(" + document.getCode() + ") " + sameVersion.size()
							+ " record(s) of this version with these parameters, none with its files here under its ACL "
							+ aclOf(document) + " (recorded: "
							+ sameVersion.stream().map(DocumentChunkOperation::getAclAliases).toList()
							+ "): chunking it for session " + chunkSessionId);
				}
			}
			return null;
		}
		final DocumentChunkOperation source = same.get();
		if (chunkSessionId != null && chunkSessionId.equals(source.getChunkingSessionId())) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("reuse(" + document.getCode() + ") already chunked in session " + chunkSessionId
						+ " (operation " + source.getId() + ")");
			}
			return getNextChunkSet(document, source.getId(), source.getChunkSetsList().get(0), chunkSessionId);
		}
		// the files' grace restarts before the record naming them is written: a cleaner
		// releasing them meanwhile finds them too young
		touch(source);
		final DocumentChunkOperation own = new DocumentChunkOperation();
		own.setOriginalDocumentCode(source.getOriginalDocumentCode());
		own.setChunkSetsList(new ArrayList<>(source.getChunkSetsList()));
		own.setChunkingSpecs(source.getChunkingSpecs());
		own.setChunkingParams(source.getChunkingParams());
		own.setDocumentModificationDate(source.getDocumentModificationDate());
		own.setAclAliases(source.getAclAliases());
		own.setEnrichWithMetaData(source.isEnrichWithMetaData());
		own.setHeaderContext(source.getHeaderContext());
		own.setTotalBytesSize(source.getTotalBytesSize());
		own.setTotalTokensSize(source.getTotalTokensSize());
		own.setTotalChunks(source.getTotalChunks());
		own.setDocumentChunks(source.getDocumentChunks());
		own.setContentHash(source.getContentHash());
		own.setChunkingSessionId(chunkSessionId);
		repository.insert(own);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("reuse(" + document.getCode() + ") the chunks of session " + source.getChunkingSessionId()
					+ " (operation " + source.getId() + ", " + source.getChunkSetsList().size()
					+ " file(s)) recorded for session " + chunkSessionId + " as operation " + own.getId());
		}
		return getNextChunkSet(document, own.getId(), own.getChunkSetsList().get(0), chunkSessionId);
	}

	/**
	 * The chunks of a record whose files are gone (released after its session's disposal,
	 * or on another instance), produced again in {@code chunkSessionId} with the record's
	 * parameters, from the document as the documents cache gives it now (its current
	 * version once its cached copy expired): the record that replaces it, null when it
	 * can not be produced again.
	 */
	private DocumentChunkOperation produceAgain(IGComponentOriginatedDocument document, DocumentChunkOperation stale,
			String chunkSessionId) throws DocumentCacheAccessException, IOException {
		if (stale.getChunkingParams() == null) {
			LOGGER.warn("Chunks of document " + document.getCode() + " (operation " + stale.getId()
					+ ") are gone and can not be produced again: their chunking parameters were not recorded");
			return null;
		}
		if (chunkSessionId != null && !exists(chunkSessionId)) {
			LOGGER.warn("Chunks of document " + document.getCode() + " (operation " + stale.getId()
					+ ") are gone and can not be produced again: their session " + chunkSessionId + " was deleted");
			return null;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Producing again the chunks of document " + document.getCode() + " (operation "
					+ stale.getId() + " of session " + stale.getChunkingSessionId() + ", files gone) for session "
					+ chunkSessionId + ", from its current content");
		}
		final DocumentChunkingResponse produced = getChunkSet(document, stale.getChunkingParams(), chunkSessionId,
				stale.getHeaderContext());
		final Optional<DocumentChunkOperation> again = produced != null && produced.getId() != null
				? repository.findById(produced.getId())
				: Optional.empty();
		if (again.isEmpty()) {
			LOGGER.warn("Chunks of document " + document.getCode() + " produced again: the document gives none now");
			return null;
		}
		if (Objects.equals(stale.getChunkingSessionId(), chunkSessionId) && !stale.getId().equals(again.get().getId())) {
			// replaced by the record just written
			repository.delete(stale);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Produced again the chunks of document " + document.getCode() + " as operation "
					+ again.get().getId() + " (" + again.get().getChunkSetsList().size() + " file(s))");
		}
		return again.get();
	}

	/**
	 * Restarts the grace period of a record's chunk files (their last modified time set to
	 * now): the cleaner releases a file only once older than it.
	 */
	private void touch(DocumentChunkOperation operation) {
		final String workDirectory = configService.getGeboWorkDirectory();
		final java.nio.file.attribute.FileTime now = java.nio.file.attribute.FileTime
				.fromMillis(System.currentTimeMillis());
		for (String chunkSetId : operation.getChunkSetsList()) {
			final Path file = Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME, chunkSetId);
			try {
				if (Files.exists(file)) {
					Files.setLastModifiedTime(file, now);
				}
			} catch (IOException e) {
				LOGGER.warn("Cannot restart the grace period of the chunk file " + file + ": " + e);
			}
		}
	}

	@Override
	protected void cleanupResources(DocumentChunkOperation data) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin cleanupResources(..)");
		}
		String workDirectory = configService.getGeboWorkDirectory();
		data.getChunkSetsList().stream().forEach(fileName -> {
			try {
				Path path = Path.of(workDirectory, CHUNKS_CACHE_DIRECTORY_NAME, fileName);
				if (Files.exists(path)) {
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Deleting path:" + path);
					}
					Files.delete(path);
				} else {
					LOGGER.warn("File " + path.toString() + " not found");
				}
			} catch (IOException exc) {
				LOGGER.warn("Exception while deleting " + fileName, exc);
			}
		});
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End cleanupResources(..)");
		}
	}

	@Override
	public DocumentChunkingResponse prepareChunks(IGComponentOriginatedDocument document, ChunkingParams chunkingSpecs,
			String chunkingSessionId) throws DocumentCacheAccessException, IOException {
		return prepareChunks(document, chunkingSpecs, chunkingSessionId, null);
	}

	@Override
	public DocumentChunkingResponse prepareIngestedChunks(GDocumentReferencePayload ingested,
			ChunkingParams chunkingSpecs, String chunkingSessionId) throws DocumentCacheAccessException, IOException {
		return prepareChunks(ingested.getDocumentReference(), chunkingSpecs, chunkingSessionId,
				DocumentHeaderContext.of(ingested));
	}

	private DocumentChunkingResponse prepareChunks(IGComponentOriginatedDocument document, ChunkingParams chunkingSpecs,
			String chunkingSessionId, DocumentHeaderContext headerContext)
			throws DocumentCacheAccessException, IOException {
		checkExistence(chunkingSessionId);

		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin prepareChunks(" + document.getCode() + "..)");
		}
		DocumentChunkingResponse firstChunk;

		firstChunk = getChunkSet(document, chunkingSpecs, chunkingSessionId, headerContext);

		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End prepareChunks(" + document.getCode() + "..)");
		}
		return firstChunk;

	}

	@Override
	public DocumentChunkingResponse getCachedChunkSet(IGComponentOriginatedDocument document, String chunkSessionId)
			throws DocumentCacheAccessException, IOException {
		checkExistence(chunkSessionId);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin getCachedChunk(" + document.getCode() + "..)");
		}
		List<DocumentChunkOperation> data = repository.findByOriginalDocumentCode(document.getCode());
		// the chunks of this chunking session, else of another session of the same reference
		// (a job whose session was opened twice): never the chunks another caller made of
		// the same document (a tool's sample, a keyword filtered chunking). A record whose
		// chunk files are gone (released after its session's disposal, or on another
		// instance) has its chunks produced again
		List<DocumentChunkOperation> candidates = data.stream()
				.filter(op -> chunkSessionId != null && chunkSessionId.equals(op.getChunkingSessionId()))
				.sorted(NEWEST_FIRST).toList();
		if (candidates.isEmpty()) {
			final Set<String> sameReference = sessionsOfTheSameReference(chunkSessionId);
			if (!sameReference.isEmpty()) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("getCachedChunk(" + document.getCode() + "..) no chunks in session " + chunkSessionId
							+ ": looking in the other session(s) of its reference " + sameReference);
				}
				candidates = data.stream().filter(op -> sameReference.contains(op.getChunkingSessionId()))
						.sorted(NEWEST_FIRST).toList();
			}
		}
		Optional<DocumentChunkOperation> chosen = candidates.stream().filter(this::hasChunkFiles).findFirst();
		if (chosen.isEmpty() && !candidates.isEmpty()) {
			final Optional<DocumentChunkOperation> producible = candidates.stream()
					.filter(op -> op.getChunkingParams() != null).findFirst();
			final DocumentChunkOperation again = producible.isPresent()
					? produceAgain(document, producible.get(),
							chunkSessionId != null ? chunkSessionId : producible.get().getChunkingSessionId())
					: null;
			if (again != null) {
				chosen = Optional.of(again);
			}
		}
		if (chosen.isPresent()) {
			DocumentChunkOperation entry = chosen.get();
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End getCachedChunk(" + document.getCode() + "..) getting next chunk of operation "
						+ entry.getId() + " of session " + entry.getChunkingSessionId() + " (" + data.size()
						+ " operation(s) for the document, asked session " + chunkSessionId + ")");
			}
			return getNextChunkSet(document, entry.getId(), entry.getChunkSetsList().get(0), chunkSessionId);
		}

		LOGGER.error("Chunks for document " + document.getCode() + " have not been found in the chunking session "
				+ chunkSessionId + " (" + data.size() + " operation(s) of other sessions for the document)");

		throw new DocumentCacheAccessException("No existing cached chunks");
	}

	/**
	 * The other sessions with the reference of {@code chunkSessionId} (a job's session
	 * opened twice): none when it is null or no longer exists.
	 */
	private Set<String> sessionsOfTheSameReference(String chunkSessionId) {
		if (chunkSessionId == null) {
			return Set.of();
		}
		final Optional<ChunkingSession> session = chunkingSessionRepo.findById(chunkSessionId);
		if (session.isEmpty() || session.get().getChunkingReference() == null) {
			return Set.of();
		}
		final Set<String> ids = new HashSet<>();
		for (ChunkingSession other : chunkingSessionRepo.findByChunkingReference(session.get().getChunkingReference())) {
			if (other.getCode() != null && !other.getCode().equals(chunkSessionId)) {
				ids.add(other.getCode());
			}
		}
		return ids;
	}

	public Flux<IDocumentChunkWithRef> streamChunks(IGComponentOriginatedDocument document,
			ChunkingParams chunkingSpecs, String chunkSessionId) {
		checkExistence(chunkSessionId);
		return this.streamChunksSingle(document, chunkingSpecs, chunkSessionId);
	}

	private Flux<IDocumentChunkWithRef> streamChunksSingle(IGComponentOriginatedDocument document,
			ChunkingParams chunkingSpecs, String chunkingSessionId) {
		final ReactiveIdentityUtil runAs = ReactiveIdentityUtil.create();
		checkExistence(chunkingSessionId);
		boolean enrichWithMetaData = chunkingSpecs.isEnrichWithMetaData();
		long tokensPerChunkSet = chunkingSpecs.getTokensPerChunkSet();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Running streamChunksSingle(" + document.getCode() + ",.....)");
		}
		return Mono.fromCallable(() -> unchecked(() -> {

			return runAs.doRunAsWithReturnAndException(() -> {
				try {
					DocumentChunkingResponse response = prepareChunks(document, chunkingSpecs, chunkingSessionId);
					return response;
				} catch (Throwable th) {
					LOGGER.error("Error in call to prepareChunks(...)", th);
					return null;
				}
			});

		})).subscribeOn(chunkingScheduler).filter(x -> x != null)
				.flatMapMany(firstResponse -> Flux.just(firstResponse).expand(resp -> {
					String nextId = resp.getNextChunkSetId();
					if (nextId == null)
						return Mono.empty();

					return Mono.fromCallable(() -> unchecked(() -> {
						return runAs.doRunAsWithReturnAndException(() -> {
							return getNextChunkSet(document, resp.getId(), nextId, chunkingSessionId);
						});
					})).subscribeOn(chunkingScheduler);
				}).concatMap(resp -> {
					var set = resp.getCurrentChunkSet();
					var chunks = (set != null && set.getChunks() != null) ? set.getChunks() : List.<DocumentChunk>of();
					var mapped = chunks.stream().map(x -> IDocumentChunkWithRef.of(x, document)).toList();
					return Flux.fromIterable(mapped);
				})).onErrorResume(exc -> {
					String msg = "Error while loading resource to be chunked";
					LOGGER.error(msg, exc);
					return Flux.just(IDocumentChunkWithRef.ofError(document, msg, exc));
				});
	}

	public ParallelFlux<IDocumentChunkWithRef> streamChunks(List<? extends IGComponentOriginatedDocument> documents,
			ChunkingParams chunkingSpecs, String chunkSessionId, int docConcurrency) {
		checkExistence(chunkSessionId);
		final ReactiveIdentityUtil runAs = ReactiveIdentityUtil.create();
		return Flux.fromIterable(documents).parallel(docConcurrency).runOn(chunkingScheduler).flatMap(doc -> {
			return runAs.doRunAsWithReturn(() -> {
				return streamChunksSingle(doc, chunkingSpecs, chunkSessionId);
			});
		});

	}

	@FunctionalInterface
	private interface CheckedSupplier<T> {
		T get() throws Exception;
	}

	private static <T> T unchecked(CheckedSupplier<T> s) {
		try {
			return s.get();
		} catch (Exception e) {
			throw Exceptions.propagate(e);
		}
	}

	@Override
	public ParallelFlux<IDocumentChunkWithRef> streamChunks(
			org.reactivestreams.Publisher<List<? extends IGComponentOriginatedDocument>> documentsPublisher,
			ChunkingParams chunkingSpecs, String chunkSessionId, int docConcurrency) {
		checkExistence(chunkSessionId);
		final ReactiveIdentityUtil runAs = ReactiveIdentityUtil.create();
		ParallelFlux<IDocumentChunkWithRef> out = Flux.from(documentsPublisher).flatMapIterable(list -> list)
				.parallel(docConcurrency).runOn(chunkingScheduler).flatMap(doc -> Flux.defer(() -> {
					return runAs.doRunAsWithReturn(() -> {
						return streamChunksSingle(doc, chunkingSpecs, chunkSessionId);
					});
				}));
		return out;
	}

	@Override
	public String createChunkingSession(String reference) {
		final List<ChunkingSession> existing = chunkingSessionRepo.findByChunkingReference(reference);
		if (!existing.isEmpty()) {
			final ChunkingSession previous = existing.get(0);
			if (previous.disposed()) {
				// the procedure of this reference ran before and ended (a disposed session is
				// kept for the retention): it runs again in the same session, reopened
				previous.setLogicalDeletionTimestamp(null);
				previous.setDateModified(new Date());
				chunkingSessionRepo.save(previous);
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("createChunkingSession(" + reference + ") reopened the disposed session "
							+ previous.getCode());
				}
				return previous.getCode();
			}
			throw new IllegalStateException("The chunking session with reference " + reference + " already exists");
		}
		ChunkingSession session = new ChunkingSession();
		session.setCode(UUID.randomUUID().toString());
		session.setChunkingReference(reference);
		session.setDateCreated(new Date());
		session.setDateModified(new Date());
		try {
			chunkingSessionRepo.insert(session);
		} catch (DuplicateKeyException e) {
			// created meanwhile by a concurrent caller (the reference is unique, see
			// ChunkCacheIndexes)
			throw new IllegalStateException("The chunking session with reference " + reference + " already exists",
					e);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("createChunkingSession(" + reference + ") created session " + session.getCode());
		}
		return session.getCode();
	}

	private boolean exists(String chunkingSessionId) {
		Optional<ChunkingSession> opt = chunkingSessionRepo.findById(chunkingSessionId);
		return opt.isPresent();
	}

	private void checkExistence(String chunkingSessionId) {
		if (chunkingSessionId != null) {
			if (!exists(chunkingSessionId))
				throw new IllegalStateException("chunkSessionId=" + chunkingSessionId + " does not exist");
		}
	}

	@Override
	public String retrieveChunkingSession(String reference) {
		List<ChunkingSession> data = chunkingSessionRepo.findByChunkingReference(reference);
		if (data.isEmpty())
			return null;
		else
			return data.get(0).getCode();
	}

	@Override
	public void disposeChunkingSession(String chunkSessionId) {
		// a caller disposes its session as it ends, also when its request was cancelled:
		// the cancellation interrupts its thread, and MongoDB refuses to work on an
		// interrupted thread (the session and its files would stay). The interruption is
		// put aside while disposing and given back to the caller
		final boolean interrupted = Thread.interrupted();
		if (interrupted) {
			LOGGER.warn("disposeChunkingSession(" + chunkSessionId
					+ ") called on an interrupted thread (its request cancelled): disposed anyway");
		}
		try {
			dispose(chunkSessionId);
		} finally {
			if (interrupted) {
				Thread.currentThread().interrupt();
			}
		}
	}

	/**
	 * The disposal is logical: the session is marked disposed and keeps its records for the
	 * retention, so a late read of its chunks produces them again; its chunk files are
	 * touched, their grace period starting now, and go once no record of a living session
	 * names them (see OrphanedCacheEntriesCleaner).
	 */
	private void dispose(String chunkSessionId) {
		// disposing a session already disposed (or never created) is nothing to do: every
		// end of its caller may dispose it
		final Optional<ChunkingSession> found = chunkSessionId != null ? chunkingSessionRepo.findById(chunkSessionId)
				: Optional.empty();
		if (found.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("disposeChunkingSession(" + chunkSessionId + ") no such session: nothing to dispose");
			}
			return;
		}
		final ChunkingSession session = found.get();
		if (session.disposed()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("disposeChunkingSession(" + chunkSessionId + ") already disposed at "
						+ session.getLogicalDeletionTimestamp());
			}
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin disposeChunkingSession(" + chunkSessionId + ") of " + session.getChunkingReference());
		}
		int records = 0;
		try (Stream<DocumentChunkOperation> stream = documentChunkOperationRepository
				.findByChunkingSessionId(chunkSessionId)) {
			for (DocumentChunkOperation op : (Iterable<DocumentChunkOperation>) stream::iterator) {
				touch(op);
				records++;
			}
		}
		final Date now = new Date();
		session.setLogicalDeletionTimestamp(now);
		session.setDateModified(now);
		chunkingSessionRepo.save(session);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End disposeChunkingSession(" + chunkSessionId + ") disposed with " + records
					+ " record(s) kept, their files released after the grace period");
		}
	}

	static TokenTextSplitter get(TextChunkingSpecs specs) {
		final String key = specs.toString();
		TokenTextSplitter object = null;
		if ((object = splittersCache.get(key)) == null) {
			synchronized (splittersCache) {
				splittersCache.put(key, object = createTokenizer(specs));
			}
		}
		return object;
	}

	static TokenTextSplitter createTokenizer(TextChunkingSpecs textSpecs) {
		Builder builder = TokenTextSplitter.builder();
		builder.withChunkSize(textSpecs.getDefaultChunkSize());
		builder.withKeepSeparator(textSpecs.isKeepSeparator());
		builder.withMinChunkSizeChars(textSpecs.getMinChunkSizeChars());
		builder.withMinChunkLengthToEmbed(textSpecs.getMinChunkLengthToEmbed());
		builder.withMaxNumChunks(textSpecs.getMaxNumChunks());
		return builder.build();
	}
}
