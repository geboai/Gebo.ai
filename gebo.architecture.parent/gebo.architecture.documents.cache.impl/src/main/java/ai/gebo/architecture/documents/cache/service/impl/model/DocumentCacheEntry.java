package ai.gebo.architecture.documents.cache.service.impl.model;

import org.springframework.data.mongodb.core.index.HashIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.architecture.documents.cache.service.impl.AbstractCachedEntry;
import lombok.Data;

@Document
@Data
public class DocumentCacheEntry extends AbstractCachedEntry {

	private String jsonGeboDocumentName = null;
	private String binaryDocumentName = null;
	private String extension = null;
	private String contentType = null;
	/**
	 * The size the source told for the document when this copy was taken, null when
	 * it told none: a document now told of another size is read again.
	 */
	private Long fileSize = null;
	/** The SHA-256 (hex) of the bytes of this copy, computed while it was taken. */
	private String contentHash = null;
	@HashIndexed
	private String chunkingSessionId = null;
}
