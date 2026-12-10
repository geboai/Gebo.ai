package ai.gebo.architecture.documents.cache.service;

import java.io.IOException;

import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.model.base.IGComponentOriginatedDocument;
import ai.gebo.model.base.TypedInputStream;

public interface IDocumentsCacheService {

	public TypedInputStream streamDocument(StreamingPurpose streamingPurpose, IGComponentOriginatedDocument reference)
			throws DocumentCacheAccessException, IOException;

	/**
	 * Makes the cache hold the document as it is now, read from its source unless the
	 * copy in cache is up to date, and tells the hash of its bytes. Who reads the
	 * document next gets that copy.
	 *
	 * @return the SHA-256 of the content, in hex; null when the source gives no content
	 */
	public String cacheDocument(StreamingPurpose streamingPurpose, IGComponentOriginatedDocument reference)
			throws DocumentCacheAccessException, IOException;
}
