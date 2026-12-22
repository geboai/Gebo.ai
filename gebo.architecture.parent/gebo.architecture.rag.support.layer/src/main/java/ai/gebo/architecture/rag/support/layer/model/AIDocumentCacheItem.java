/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.architecture.rag.support.layer.model;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.ai.document.Document;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.tokenizer.TokenCountEstimator;

import ai.gebo.document.model.GeboDocument;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.GBaseObject;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

/**
 * RagDocumentCacheItem class represents a cache item for a document in a
 * retrieval-augmented generation system. It extends GBaseObject and is
 * annotated for MongoDB document storage. It stores the document's text, token
 * size, byte size, and last modification time. AI generated comments
 */
@org.springframework.data.mongodb.core.mapping.Document
@Data
@EntityDescription(description = "A cached document text of the retrieval augmented generation, with its token and byte size")
public class AIDocumentCacheItem extends GBaseObject {

	/**
	 * Shared, because building one is far more expensive than using one: a
	 * JTokkitTokenCountEstimator loads the whole cl100k encoding table in its
	 * constructor (~40ms measured) while estimating 48k characters costs ~1ms.
	 * of(...) runs once per cached document, so constructing it there paid that
	 * cost on every document of an ingestion. The estimator is stateless and
	 * thread safe, exactly like the static instances the rest of the codebase
	 * already keeps (ITokensCountable, AbstractChatService, DocumentsChunkServiceImpl).
	 */
	private static final TokenCountEstimator TOKENS_ESTIMATOR = new JTokkitTokenCountEstimator();
	// Stores the actual textual content of the document
	private String text = null;

	// Stores the estimated count of tokens in the text
	private Long tokensSize = null;

	// Stores the size of the document in bytes
	private Long bytesSize = null;

	// Stores the timestamp of when the document was last modified
	private Long lastModified = null;

	// Metadata associated with the document
	private Map<String, Object> metaData = new HashMap<String, Object>();

	/**
	 * Factory method to create a RagDocumentCacheItem from a stream of Document
	 * objects. Aggregates the text from each Document and calculates token and byte
	 * sizes.
	 *
	 * @param documents a stream of Document objects
	 * @return a populated RagDocumentCacheItem instance
	 */
	public static AIDocumentCacheItem of(Stream<Document> documents) {
		final AIDocumentCacheItem item = new AIDocumentCacheItem();
		final StringBuffer buffer = new StringBuffer();
		documents.forEach(x -> {
			if (item.metaData.isEmpty()) {
				item.metaData.putAll(x.getMetadata()); // Populates metadata if not already populated
			}
			String text = x.getText();
			if (text != null) {
				buffer.append(text); // Appends text to the buffer
				buffer.append("\n");
			}
		});
		item.text = buffer.toString();
		int tokenCount = TOKENS_ESTIMATOR.estimate(item.text); // Estimates the token count
		item.tokensSize = Long.valueOf(tokenCount);
		item.bytesSize = Long.valueOf(item.text.length() * 2); // Estimates the byte size assuming 2 bytes per character
		return item;
	}

	private static Map<String, Object> add(Map<String, Object>... m1) {
		Map<String, Object> m = new HashMap<>();
		if (m1 != null && m1.length > 0) {
			for (Map<String, Object> map : m1) {
				if (map != null) {
					m.putAll(map);
				}
			}
		}
		return m;
	}

	public static AIDocumentCacheItem of(GeboDocument geboDocument) {
		Map<String, Object> metas = new HashMap<>();
		if (geboDocument.getId() != null) {
			metas.put(DocumentMetaInfos.CONTENT_CODE, geboDocument.getId());
		}
		if (geboDocument.getName() != null) {
			metas.put(DocumentMetaInfos.GEBO_FILE_NAME, geboDocument.getName());
		}
		if (geboDocument.getContentType() != null) {
			metas.put(DocumentMetaInfos.CONTENT_TYPE, geboDocument.getContentType());
		}
		if (geboDocument.getExtension() != null) {
			metas.put(DocumentMetaInfos.CONTENT_EXTENSION, geboDocument.getExtension());
		}
		Map<String, Object> additional = geboDocument.getAdditionalAttributes();
		Map<String, Object> custom = geboDocument.getCustomMetaData();
		final Map<String, Object> joined = add(metas, additional, custom);
		Stream<Document> stream = (geboDocument.getTexts().stream()
				.filter(x -> x.getContent() != null && x.getContent().trim().length() > 0)
				.map(fragment -> new Document(fragment.getUniqueCode(), fragment.getContent(),
						add(joined, fragment.getCustomMetaData()))));
		return of(stream);
	}
}