/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.mongoatlas;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.vectorstore.mongodb.atlas.MongoDBAtlasVectorStore;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import ai.gebo.llms.abstraction.layer.vectorstores.GExtendedVectorStoreWrapper;
import ai.gebo.model.DocumentMetaInfos;

/**
 * The vectors of a collection searched by Atlas, which are ordinary records of it: a
 * change of their metadata is an ordinary update, that Atlas follows by itself.
 */
class MongoDBAtlasExtendedVectorStore extends GExtendedVectorStoreWrapper<MongoDBAtlasVectorStore> {
	private static final Logger LOGGER = LoggerFactory.getLogger(MongoDBAtlasExtendedVectorStore.class);
	/** Where Spring AI keeps the metadata of a vector. */
	private static final String METADATA = "metadata.";
	static final String DOCUMENT = METADATA + DocumentMetaInfos.CONTENT_CODE;
	static final String ACL = METADATA + DocumentMetaInfos.GEBO_ACL_ALIASES;
	private final MongoOperations mongo;
	private final String collectionName;

	MongoDBAtlasExtendedVectorStore(MongoDBAtlasVectorStore vectorStore, MongoOperations mongo,
			String collectionName) {
		super(vectorStore);
		this.mongo = mongo;
		this.collectionName = collectionName;
	}

	/**
	 * The search index serves the searches only: finding the vectors of a document in
	 * an update needs an ordinary one. Never fails: without it an update is slower.
	 */
	void ensureDocumentIndex() {
		try {
			mongo.indexOps(collectionName).createIndex(new Index().on(DOCUMENT, Sort.Direction.ASC));
		} catch (RuntimeException e) {
			LOGGER.warn("Collection " + collectionName + ": could not index " + DOCUMENT
					+ ", finding the vectors of a document stays slow", e);
		}
	}

	@Override
	public boolean isAclOfDocumentsSupported() {
		return true;
	}

	@Override
	public void setAclOfDocuments(List<String> documentCodes, List<Integer> aclAliases) {
		mongo.updateMulti(Query.query(Criteria.where(DOCUMENT).in(documentCodes)),
				new Update().set(ACL, aclAliases != null ? aclAliases : List.of()), collectionName);
	}

	@Override
	public long countDocumentsVectorsWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases) {
		final Criteria other;
		if (aclAliases == null || aclAliases.isEmpty()) {
			other = Criteria.where(ACL + ".0").exists(true);
		} else {
			// lacks one of them, or has one that is none of them
			other = new Criteria().orOperator(Criteria.where(ACL).not().all(aclAliases),
					Criteria.where(ACL).elemMatch(new Criteria().nin(aclAliases)));
		}
		return mongo.count(
				Query.query(new Criteria().andOperator(Criteria.where(DOCUMENT).in(documentCodes), other)),
				collectionName);
	}
}
