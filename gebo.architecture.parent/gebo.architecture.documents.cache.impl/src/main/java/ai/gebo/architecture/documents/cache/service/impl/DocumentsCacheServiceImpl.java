package ai.gebo.architecture.documents.cache.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.documents.access.DocumentContentStreamerException;
import ai.gebo.architecture.documents.access.IGDocumentContentStreamer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.documents.cache.config.DocumentsCacheTtlConfig;
import ai.gebo.architecture.documents.cache.repository.DocumentCacheEntryRepository;
import ai.gebo.architecture.documents.cache.service.DocumentCacheAccessException;
import ai.gebo.architecture.documents.cache.service.IDocumentsCacheService;
import ai.gebo.architecture.documents.cache.service.impl.model.DocumentCacheEntry;
import ai.gebo.config.service.IGGeboConfigService;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.model.base.IGComponentOriginatedDocument;
import ai.gebo.model.base.TypedInputStream;

@Service
public class DocumentsCacheServiceImpl
		extends AbstractCacheEntryCleanupService<DocumentCacheEntry, DocumentCacheEntryRepository>
		implements IDocumentsCacheService {

	private static final String ERROR_ACCESSING_DOCUMENT = "Error accessing document";
	private final IGDocumentContentStreamer documentContentStreamer;
	private final IGGeboConfigService configService;
	private final static Logger LOGGER = LoggerFactory.getLogger(DocumentsCacheServiceImpl.class);
	private final static String FILESCACHEFOLDER = ".FCACHE";

	public DocumentsCacheServiceImpl(

			IGGeboConfigService configService, DocumentCacheEntryRepository repository,
			IGDocumentContentStreamer documentContentStreamer, DocumentsCacheTtlConfig ttlConfig) {
		// a copy lives this long after its last access (ai.gebo.documents-cache.ttl-seconds)
		super(repository, ttlConfig.ttlMillis());
		this.documentContentStreamer = documentContentStreamer;
		this.configService = configService;

	}

	/**
	 * The copies not accessed for their time to live deleted, records and files: the
	 * expiry of this cache only (the chunk cache's chunks are read later, by the steps of
	 * their session, and are released with it).
	 */
	@Scheduled(initialDelay = 10000, fixedRate = 120000)
	public void expireCopies() {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("expireCopies() the copies not accessed for " + cacheLastUsedMillisecondAgoExpiration / 1000
					+ " s");
		}
		checkExpirationTick();
	}

	@Override
	public TypedInputStream streamDocument(StreamingPurpose streamingPurpose, IGComponentOriginatedDocument reference)
			throws DocumentCacheAccessException, IOException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin streamDocument(" + reference.getCode() + ");");
		}
		final DocumentCacheEntry copy = upToDateCopy(streamingPurpose, reference);
		if (copy == null) {
			return null;
		}
		return TypedInputStream.of(Files.newInputStream(fileOf(copy), StandardOpenOption.READ), copy.getContentType(),
				copy.getExtension());
	}

	@Override
	public String cacheDocument(StreamingPurpose streamingPurpose, IGComponentOriginatedDocument reference)
			throws DocumentCacheAccessException, IOException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin cacheDocument(" + reference.getCode() + ")");
		}
		final DocumentCacheEntry copy = upToDateCopy(streamingPurpose, reference);
		if (copy != null && copy.getContentHash() == null) {
			// a copy taken before the hashes were kept
			final MessageDigest digest = newDigest();
			try (InputStream is = new DigestInputStream(Files.newInputStream(fileOf(copy), StandardOpenOption.READ),
					digest)) {
				is.transferTo(OutputStream.nullOutputStream());
			}
			copy.setContentHash(HexFormat.of().formatHex(digest.digest()));
			repository.save(copy);
		}
		final String hash = copy != null ? copy.getContentHash() : null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End cacheDocument(" + reference.getCode() + ") => " + hash);
		}
		return hash;
	}

	private Path fileOf(DocumentCacheEntry entry) {
		return Path.of(configService.getGeboWorkDirectory(), FILESCACHEFOLDER, entry.getBinaryDocumentName());
	}

	/** The size the source tells for the document, null when it tells none. */
	private static Long sizeOf(IGComponentOriginatedDocument reference) {
		return reference instanceof GDocumentReference document ? document.getFileSize() : null;
	}

	/**
	 * Whether a copy is of an older version of the document: the document modified
	 * after the copy was taken, or told of another size than then. A date or a size
	 * not known tells nothing.
	 */
	private static boolean isStale(DocumentCacheEntry copy, Path file, IGComponentOriginatedDocument reference)
			throws IOException {
		final Date modificationDate = reference.getModificationDate();
		final Long size = sizeOf(reference);
		final boolean modifiedSince = modificationDate != null
				&& modificationDate.getTime() > Files.getLastModifiedTime(file).toMillis();
		final boolean otherSize = size != null && copy.getFileSize() != null && !size.equals(copy.getFileSize());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Copy of " + reference.getCode() + " modified since:" + modifiedSince + " size now:" + size
					+ " when copied:" + copy.getFileSize() + " => "
					+ (modifiedSince || otherSize ? "read again" : "served"));
		}
		return modifiedSince || otherSize;
	}

	/**
	 * The copy of the document as it is now: the one in cache when it is up to date,
	 * otherwise one just read from the source. Null when the source gives no content.
	 */
	private DocumentCacheEntry upToDateCopy(StreamingPurpose streamingPurpose, IGComponentOriginatedDocument reference)
			throws IOException, DocumentCacheAccessException {
		Optional<DocumentCacheEntry> inCacheCopy = repository.findById(reference.getCode());
		if (inCacheCopy.isPresent() && inCacheCopy.get().getBinaryDocumentName() != null) {
			final DocumentCacheEntry cacheEntry = inCacheCopy.get();
			Path filePath = fileOf(cacheEntry);
			if (Files.exists(filePath)) {
				if (!isStale(cacheEntry, filePath, reference)) {
					cacheEntry.setLastAccessed(new Date());
					repository.save(cacheEntry);
					return cacheEntry;
				}
				// a stale copy: its file too goes
				cleanupResources(cacheEntry);
			}
			repository.delete(cacheEntry);
		}
		String newFileName = UUID.randomUUID().toString() + "-" + System.currentTimeMillis();
		DocumentCacheEntry cacheEntry = new DocumentCacheEntry();
		cacheEntry.setBinaryDocumentName(newFileName);
		cacheEntry.setId(reference.getCode());
		cacheEntry.setLastAccessed(new Date());
		cacheEntry.setFileSize(sizeOf(reference));
		Path cacheFolder = Path.of(configService.getGeboWorkDirectory(), FILESCACHEFOLDER);
		Files.createDirectories(cacheFolder);
		Path filePath = fileOf(cacheEntry);
		try {
			TypedInputStream tis = documentContentStreamer.streamContent(streamingPurpose, reference);
			if (tis != null && tis.getInputStream() != null) {
				final MessageDigest digest = newDigest();
				Files.copy(new DigestInputStream(tis.getInputStream(), digest), filePath);
				try {
					tis.getInputStream().close();
				} catch (Throwable t) {
				}
				cacheEntry.setContentHash(HexFormat.of().formatHex(digest.digest()));
				cacheEntry.setContentType(tis.getContentType());
				// served with the copy too: the readers choose how to read by it
				cacheEntry.setExtension(tis.getExtension());
				repository.save(cacheEntry);
				return cacheEntry;
			}
			return null;
		} catch (DocumentContentStreamerException | IOException e) {
			LOGGER.error(ERROR_ACCESSING_DOCUMENT, e);
			throw new DocumentCacheAccessException(ERROR_ACCESSING_DOCUMENT, e);
		}

	}

	private static MessageDigest newDigest() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 not available", e);
		}
	}

	@Override
	protected void cleanupResources(DocumentCacheEntry data) {
		Path path = Path.of(configService.getGeboWorkDirectory(), FILESCACHEFOLDER, data.getBinaryDocumentName());
		if (Files.exists(path)) {
			try {
				Files.delete(path);
			} catch (IOException e) {
				LOGGER.warn("Cannot delete file" + path, e);
			}
		} else {
			LOGGER.warn("Cannot delete file" + path + " because it does not exist");
		}

	}

}
