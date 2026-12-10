/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.knowledgebase.repositories.access;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import ai.gebo.acl.IContentAclResource;
import ai.gebo.acl.IGContentParentsAccess;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;

/**
 * The child documents (the attachments of a ticket, of an e-mail) whose parent the
 * user may not read: they are not readable, whatever their own ACL says, and so are
 * the childs of theirs. A deleted parent keeps its ACL and counts; one never
 * stored does not, the child's own ACL is then the only rule.
 *
 * <p>
 * It is asked of the parents when the documents are read, never written in the
 * child's ACL: a user may read the two through different entries (a group for the
 * ticket, their own name for the attachment), which no single list of entries tells.
 * </p>
 */
@Service
public class DocumentParentsAccess implements IGContentParentsAccess {
	private static final Logger LOGGER = LoggerFactory.getLogger(DocumentParentsAccess.class);
	static final String ID = "_id";
	static final String PARENT_DOCUMENT_CODE = "parentDocumentCode";
	static final String ACL_ALIASES = "aclAliases";
	private static final String ANCESTORS = "ancestors";

	private final MongoOperations mongoOperations;

	public DocumentParentsAccess(MongoOperations mongoOperations) {
		this.mongoOperations = mongoOperations;
	}

	/**
	 * The codes of the parents of the documents matching the criteria that are not
	 * readable with the alias numbers, or are below one that is not: a document is
	 * hidden by its parents when its parentDocumentCode is one of these. Only the
	 * documents with a parent are looked at, each parent once.
	 */
	public Set<String> unreadableParents(Criteria documents, List<Integer> readerAliases) {
		final List<Integer> aliases = readerAliases != null ? readerAliases : List.of();
		final String collection = mongoOperations.getCollectionName(GDocumentReference.class);
		final Aggregation aggregation = Aggregation.newAggregation(
				Aggregation.match(new Criteria().andOperator(documents, Criteria.where(PARENT_DOCUMENT_CODE).ne(null))),
				Aggregation.group(PARENT_DOCUMENT_CODE),
				// the parent itself, then its own parents
				context -> new Document("$graphLookup",
						new Document("from", collection).append("startWith", "$" + ID)
								.append("connectFromField", PARENT_DOCUMENT_CODE).append("connectToField", ID)
								.append("as", ANCESTORS)),
				context -> new Document("$match", new Document(ANCESTORS, new Document("$elemMatch",
						new Document(ACL_ALIASES, new Document("$nin", aliases))))),
				context -> new Document("$project", new Document(ID, 1)));
		final Set<String> unreadable = new LinkedHashSet<>();
		for (Document parent : mongoOperations.aggregate(aggregation, GDocumentReference.class, Document.class)) {
			unreadable.add(parent.getString(ID));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("unreadableParents(...) -> " + unreadable.size() + " parent document(s)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("unreadableParents(...) -> " + unreadable);
		}
		return unreadable;
	}

	/** The documents no parent hides, in their order: those with no parent cost no query. */
	public List<GDocumentReference> withReadableParents(List<GDocumentReference> documents,
			List<Integer> readerAliases) {
		return withReadableParents(documents, GDocumentReference::getCode, GDocumentReference::getParentDocumentCode,
				readerAliases);
	}

	/** As {@link #withReadableParents(List, List)}, for the views of the documents. */
	public <T> List<T> withReadableParents(List<T> documents, Function<T, String> code,
			Function<T, String> parentDocumentCode, List<Integer> readerAliases) {
		final List<String> childs = documents.stream().filter(x -> parentDocumentCode.apply(x) != null).map(code)
				.toList();
		if (childs.isEmpty()) {
			return documents;
		}
		final Set<String> unreadable = unreadableParents(Criteria.where(ID).in(childs), readerAliases);
		return unreadable.isEmpty() ? documents
				: documents.stream().filter(
						x -> parentDocumentCode.apply(x) == null || !unreadable.contains(parentDocumentCode.apply(x)))
						.toList();
	}

	/** The codes, among those given, of the documents hidden by one of their parents. */
	public Set<String> hiddenByParents(Collection<String> documentCodes, List<Integer> readerAliases) {
		final List<String> codes = documentCodes != null
				? documentCodes.stream().filter(Objects::nonNull).distinct().toList()
				: List.of();
		if (codes.isEmpty()) {
			return Set.of();
		}
		final Set<String> unreadable = unreadableParents(Criteria.where(ID).in(codes), readerAliases);
		if (unreadable.isEmpty()) {
			return Set.of();
		}
		final Query query = new Query(Criteria.where(ID).in(codes).and(PARENT_DOCUMENT_CODE).in(unreadable));
		query.fields().include(ID);
		final Set<String> hidden = new LinkedHashSet<>();
		mongoOperations.find(query, GDocumentReference.class).forEach(x -> hidden.add(x.getCode()));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("hiddenByParents(...) " + hidden.size() + " of " + codes.size()
					+ " document(s) have a parent the user cannot read");
		}
		return hidden;
	}

	@Override
	public boolean areParentsReadable(IContentAclResource content, List<Integer> readerAliases) {
		if (!(content instanceof GDocumentReference document) || document.getParentDocumentCode() == null) {
			return true;
		}
		return !withReadableParents(List.of(document), readerAliases).isEmpty();
	}
}
