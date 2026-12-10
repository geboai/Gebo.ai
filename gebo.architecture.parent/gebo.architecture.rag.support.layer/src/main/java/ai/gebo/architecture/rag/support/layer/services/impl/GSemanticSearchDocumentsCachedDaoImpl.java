/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.architecture.rag.support.layer.services.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SearchRequest.Builder;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder.Op;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentFragment;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentReferenceItem;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentsSet;
import ai.gebo.architecture.rag.support.layer.model.RagQueryOptions;
import ai.gebo.architecture.rag.support.layer.model.RagQueryOptions.CompletenessLevel;
import ai.gebo.architecture.rag.support.layer.model.SemanticSearchMetaDataFilter;
import ai.gebo.architecture.rag.support.layer.repository.RagDocumentCacheItemRepository;
import ai.gebo.architecture.rag.support.layer.services.IGSemanticSearchDocumentsCachedDao;
import ai.gebo.config.service.IGGeboConfigService;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.DocumentWorkflowReferenceSnapshotRepository;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGVectorSearchRestrictingFilterExpressionFactory;

import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IAclGrantedAccessorService;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import jakarta.el.MethodNotFoundException;

/**
 * Implementation of the IGRagDocumentsCachedDao interface, responsible for
 * managing cached documents within the RAG (Retrieval-Augmented Generation)
 * framework.
 * 
 * AI generated comments
 */
@Component
@Scope("singleton")
public class GSemanticSearchDocumentsCachedDaoImpl implements IGSemanticSearchDocumentsCachedDao {
	private static final Logger LOGGER = LoggerFactory.getLogger(GSemanticSearchDocumentsCachedDaoImpl.class);

	@Autowired
	IGGeboConfigService geboConfigService;

	@Autowired
	IGPersistentObjectManager persistentObject;

	@Autowired
	RagDocumentCacheItemRepository cacheItemsRepository;

	@Autowired
	IGDocumentReferenceIngestionHandler ingestionHandler;

	@Autowired
	DocumentWorkflowReferenceSnapshotRepository documentSnapshotRepository;

	@Autowired
	AIDocumentsCacheService cacheService;

	@Autowired
	SimilaritySearchService searchService;

	@Autowired(required = false)
	List<IGVectorSearchRestrictingFilterExpressionFactory> vectorSearchRestrictingFactories;
	@Autowired
	IAclGrantedAccessorService accessorService;
	@Autowired
	IGSecurityService securityService;
	@Autowired
	ReadableParentsFilter readableParents;

	public GSemanticSearchDocumentsCachedDaoImpl() {

	}

	/**
	 * Creates a SearchRequest based on given filter conditions.
	 * 
	 * @param conditions The filter conditions for search.
	 * @return A constructed SearchRequest.
	 */
	private SearchRequest createSearchOnFilters(String conditions) {
		Builder builder = SearchRequest.builder();
		builder.filterExpression(conditions);
		builder.query("ricerca full");
		builder.similarityThresholdAll();
		builder.topK(1000000000);
		SearchRequest searchRequest = builder.build();
		return searchRequest;
	}

	/**
	 * Constructs an IN expression for a field using a list of IDs.
	 * 
	 * @param field The field name.
	 * @param ids   The list of IDs.
	 * @return The constructed IN expression as a string.
	 */
	private String inExpression(String field, List<String> ids) {
		String _expression = field + " IN [";
		for (int i = 0; i < ids.size(); i++) {
			_expression += "'" + ids.get(i) + "'";
			if (i < ids.size() - 1) {
				_expression += ",";
			}
		}
		_expression += "]";
		return _expression;
	}

	private SearchRequest createSimilarityQuery(RagQueryOptions options, String query,
			SemanticSearchMetaDataFilter semanticSearchMetaDataFilter) {
		
		SearchRequest.Builder builder = SearchRequest.builder().query(query);

		if (options.getTopK() > 0) {
			builder.topK(options.getTopK());
		}

		if (options.getSimilarityThreashold() > 0.0) {
			builder.similarityThreshold(options.getSimilarityThreashold());
		}

		builder.filterExpression(semanticSearchMetaDataFilter.build());

		return builder.build();
	}

	/** What the vector store finds, without the childs of the documents the user may not read. */
	private AIDocumentsSet executeSearch(SearchRequest searchRequest, IGConfigurableEmbeddingModel<?> embeddingModel,
			SemanticSearchMetaDataFilter semanticSearchMetaDataFilter) {
		return readableParents.filter(searchService.executeSearch(searchRequest, embeddingModel),
				semanticSearchMetaDataFilter.getAclAliases());
	}

	/** Whether the ACL of a document read by its code gives a read to the filter's aliases; all do without them. */
	private static boolean isReadable(GDocumentReference document, List<Integer> aclAliases) {
		return aclAliases == null || (document.getAclAliases() != null
				&& document.getAclAliases().stream().anyMatch(aclAliases::contains));
	}

	@Override
	public AIDocumentsSet chatWithDocumentsSearch(String query,
			SemanticSearchMetaDataFilter semanticSearchMetaDataFilter, RagQueryOptions ragQueryOptions,
			IGConfigurableEmbeddingModel<?> embeddingModel, UserInfos user) {

		if (ragQueryOptions.getMaxTokens() > 0) {

			return loadDocumentsWithTokenBudget(query, semanticSearchMetaDataFilter, ragQueryOptions, embeddingModel,
					user);

		} else
			return loadDocumentsFullContents(semanticSearchMetaDataFilter, user);
	}

	/**
	 * Loads full document contents without considering the token count.
	 * 
	 * @param codes          List of document codes.
	 * @param knowledgeBases List of knowledge bases.
	 * @param user
	 * @return The result containing full document contents.
	 */
	private AIDocumentsSet loadDocumentsFullContents(SemanticSearchMetaDataFilter semanticSearchMetaDataFilter,
			UserInfos user) {
		try {
			AIDocumentsSet result = new AIDocumentsSet();
			final Map<String, GObjectRef<GProjectEndpoint>> endpointsCache = new HashMap<String, GObjectRef<GProjectEndpoint>>();
			final Map<String, List<GDocumentReference>> documentsCache = new HashMap<String, List<GDocumentReference>>();
			List<GDocumentReference> documents = semanticSearchMetaDataFilter.getCodesList() != null
					&& !semanticSearchMetaDataFilter.getCodesList().isEmpty()
							? persistentObject.findAllByIds(GDocumentReference.class,
									semanticSearchMetaDataFilter.getCodesList())
							: List.of();
			documents.stream()
					.filter(x -> x.getRootKnowledgebaseCode() != null
							&& semanticSearchMetaDataFilter.getKnowledgeBasesCodes() != null
							&& semanticSearchMetaDataFilter.getKnowledgeBasesCodes()
									.contains(x.getRootKnowledgebaseCode())
							&& x.getProjectEndpointReference() != null
							&& isReadable(x, semanticSearchMetaDataFilter.getAclAliases()))
					.forEach(x -> {
						String className = x.getProjectEndpointReference().getClassName();
						String endPointCode = x.getProjectEndpointReference().getCode();
						String key = className + "|" + endPointCode;
						if (!endpointsCache.containsKey(key))
							endpointsCache.put(key, x.getProjectEndpointReference());
						if (!documentsCache.containsKey(key)) {
							documentsCache.put(key, new ArrayList<GDocumentReference>());
						}
						documentsCache.get(key).add(x);
					});

			for (Map.Entry<String, GObjectRef<GProjectEndpoint>> entry : endpointsCache.entrySet()) {
				String key = entry.getKey();
				GObjectRef<GProjectEndpoint> objectRef = entry.getValue();
				List<GDocumentReference> docList = documentsCache.get(key);
				try {
					cacheService.addCachedOrRetrieve(objectRef, docList, result);
				} catch (Throwable th) {
					LOGGER.error("Error in documents cache operations", th);
				}
			}
			result.recalculateSize();
			return readableParents.filter(result, semanticSearchMetaDataFilter.getAclAliases());
		} catch (GeboPersistenceException e) {
			throw new RuntimeException("Exception accessing persistence", e);
		} finally {
		}
	}

	@Override
	public AIDocumentsSet semanticSearchOnDocumentsList(String query,
			SemanticSearchMetaDataFilter semanticSearchMetaDataFilter, RagQueryOptions options,
			IGConfigurableEmbeddingModel<?> embeddingModel, UserInfos user) {
		List<String> codes = semanticSearchMetaDataFilter.getCodesList();
		List<String> knowledgeBases = semanticSearchMetaDataFilter.getKnowledgeBasesCodes();
		if (codes == null || codes.isEmpty() || knowledgeBases == null || knowledgeBases.isEmpty())
			return new AIDocumentsSet();

		SearchRequest searchRequest = null;
		switch (options.getCompleteness()) {
		case FULL_DOCUMENTS: {
			if (options.getMaxTokens() <= 0)
				return loadDocumentsFullContents(semanticSearchMetaDataFilter, user);
			else
				return loadDocumentsWithTokenBudget(query, semanticSearchMetaDataFilter, options, embeddingModel, user);
		}
		default: {
			searchRequest = createSimilarityQuery(options, query, semanticSearchMetaDataFilter);
		}
		}
		AIDocumentsSet result = executeSearch(searchRequest, embeddingModel, semanticSearchMetaDataFilter);
		if (options.getMaxTokens() > 0) {
			if (result.getTokensSize() > options.getMaxTokens()) {
				return decreaseSemanticSearchResultWithBudget(query, result, options, knowledgeBases, embeddingModel);
			}
		}
		return result;
	}

	@Override
	public AIDocumentsSet semanticSearch(String query, SemanticSearchMetaDataFilter semanticSearchMetaDataFilter,
			RagQueryOptions options, IGConfigurableEmbeddingModel<?> embeddingModel, UserInfos user) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin semanticSearch({" + query.length() + " chars},...)");
		}
		if (semanticSearchMetaDataFilter.getKnowledgeBasesCodes() == null
				|| semanticSearchMetaDataFilter.getKnowledgeBasesCodes().isEmpty())
			return new AIDocumentsSet();

		SearchRequest searchRequest = null;
		searchRequest = createSimilarityQuery(options, query, semanticSearchMetaDataFilter);
		CompletenessLevel completeness = options.getCompleteness();
		if (completeness == null) {
			completeness = CompletenessLevel.STRICT_QUERY_RELATED;
		}
		AIDocumentsSet result = executeSearch(searchRequest, embeddingModel, semanticSearchMetaDataFilter);
		switch (completeness) {
		case STRICT_QUERY_RELATED: {

		}
			break;
		case FULL_DOCUMENTS: {

			result = chatWithDocumentsSearch(query, semanticSearchMetaDataFilter, options, embeddingModel, user);
		}
			break;
		case MAX_TOKENS: {
			if (options.getMaxTokens() <= 0)
				throw new RuntimeException(
						"Running a semanticSearch with MAX_TOKEN and no specified tokens budget makes no sense");
			if (options.getMaxTokens() >= result.getTokensSize()) {
				// return result;
			} else {
				result = decreaseSemanticSearchResultWithBudget(query, result, options,
						semanticSearchMetaDataFilter.getKnowledgeBasesCodes(), embeddingModel);
			}

		}
			break;
		default: {
			throw new MethodNotFoundException(
					"Cannot search with " + options.getCompleteness().name() + " not yet implemented");
		}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End semanticSearch({" + query.length() + " chars},...)=>" + print(result));
		}
		return result;
	}

	/**
	 * Removes contents to stay within the token budget.
	 * 
	 * @param query          The search query.
	 * @param result         The search result.
	 * @param options        The query options.
	 * @param knowledgeBases The list of knowledge bases.
	 * @param embeddingModel The embedding model to use.
	 * @return The adjusted result that fits within the token budget.
	 */
	private AIDocumentsSet decreaseSemanticSearchResultWithBudget(String query, AIDocumentsSet result,
			RagQueryOptions options, List<String> knowledgeBases, IGConfigurableEmbeddingModel<?> embeddingModel) {
		result.recalculateSize();
		boolean continueRemoving = result.getTokensSize() > options.getMaxTokens();
		for (int i = result.getDocumentItems().size() - 1; continueRemoving && i >= 0; i--) {
			AIDocumentReferenceItem docreference = result.getDocumentItems().get(i);
			for (int w = docreference.getFragments().size() - 1; continueRemoving && w >= 0; w--) {
				docreference.getFragments().remove(w);
				result.recalculateSize();
				continueRemoving = result.getTokensSize() > options.getMaxTokens();
			}
			if (continueRemoving) {
				result.getDocumentItems().remove(i);
			}
		}
		return result;
	}

	/**
	 * Fills context window with available tokens that are coherent with the query.
	 * 
	 * @param query           The search query.
	 * @param ragQueryOptions The query options.
	 * @param codes           The list of document codes.
	 * @param knowledgeBases  The list of knowledge bases.
	 * @param embeddingModel  The embedding model used.
	 * @param user
	 * @return The result containing tokens that fit within the budget.
	 */
	private AIDocumentsSet loadDocumentsWithTokenBudget(String query,
			SemanticSearchMetaDataFilter semanticSearchMetaDataFilter, RagQueryOptions options,
			IGConfigurableEmbeddingModel<?> embeddingModel, UserInfos user) {

		AIDocumentsSet result = loadDocumentsFullContents(semanticSearchMetaDataFilter, user);

		// if token budget is set and loaded documents are too heavy
		if (options.getMaxTokens() > 0 && result.getTokensSize() > options.getMaxTokens()) {
			final Map<String, AIDocumentReferenceItem> perCodeFullContents = new HashMap<String, AIDocumentReferenceItem>();
			result.getDocumentItems().forEach(x -> {
				perCodeFullContents.put(x.getCode(), x);
			});

			SearchRequest searchRequest = null;
			RagQueryOptions restrictOptions = new RagQueryOptions(options);
			restrictOptions.setSimilarityThreashold(0.5);
			restrictOptions.setTopK(4 * (semanticSearchMetaDataFilter.getCodesList() != null
					? semanticSearchMetaDataFilter.getCodesList().size()
					: 5));
			List<Integer> aclAliases = accessorService.fromUser(user).getAllOwnedAclAliases();
			// Running a search on the documents base
			searchRequest = createSimilarityQuery(restrictOptions, query, semanticSearchMetaDataFilter);
			final AIDocumentsSet partializedResults = executeSearch(searchRequest, embeddingModel, semanticSearchMetaDataFilter);
			// Ordering by token weight in results which is the most significant document
			// if this ordering fails at least document fragments will be organized with
			// most relevant document's fragment on top so it is pretty coherent
			// in a "per relevance" order
			partializedResults.orderByDocumentWeight();
			result = new AIDocumentsSet();

			final long tokensBudget = options.getMaxTokens();
			for (int i = 0; i < partializedResults.getDocumentItems().size(); i++) {
				AIDocumentReferenceItem document = partializedResults.getDocumentItems().get(i);
				AIDocumentReferenceItem fullVersion = perCodeFullContents.get(document.getCode());
				if (fullVersion == null) {
					LOGGER.warn("Full content for:" + document.getCode() + " has not been loaded");
					result.getDocumentItems().add(document);
					result.recalculateSize();
				} else {
					if (tokensBudget > (result.getTokensSize() + fullVersion.getTokensSize())) {
						result.getDocumentItems().add(fullVersion);
						result.recalculateSize();
					} else if (tokensBudget > (result.getTokensSize() + document.getTokensSize())) {
						result.getDocumentItems().add(document);
						result.recalculateSize();
					}
				}
			}

		}
		cleanWithoutSegments(result);
		return result;
	}

	/**
	 * Performs a multi-hop semantic search using the initial query to refine the
	 * subsequent queries.
	 * 
	 * @param initialQuery         The initial query string.
	 * @param options              The query options.
	 * @param embeddingModel       The embedding model used.
	 * @param firstSearchThreshold The threshold for the first hop.
	 * @param otherSearchThreshold The threshold for subsequent hops.
	 * @return The final search result after multiple hops.
	 */
	public AIDocumentsSet multiHopSemanticSearch(String initialQuery,
			SemanticSearchMetaDataFilter semanticSearchMetaDataFilter, RagQueryOptions options,
			IGConfigurableEmbeddingModel<?> embeddingModel, Double firstSearchThreshold, Double otherSearchThreshold,
			UserInfos user) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin multiHopSemanticSearch({" + initialQuery.length() + " chars}, " + options + ", "
					+ semanticSearchMetaDataFilter + ", " + firstSearchThreshold + ", " + otherSearchThreshold + ")");
		}
		if (options.getMaxTokens() <= 0) {
			throw new IllegalArgumentException("Token budget richiesto per multi-hop");
		}
		if (firstSearchThreshold != null) {
			options.setSimilarityThreashold(firstSearchThreshold);
		}
		// First hop: retrieve fragments most similar to the initial query
		AIDocumentsSet result = semanticSearch(initialQuery, semanticSearchMetaDataFilter, options, embeddingModel,
				user);

		// If there are tokens remaining, use the retrieved content as a basis for a
		// second query
		long tokensFirstHop = result.getTokensSize();
		long remainingTokens = options.getMaxTokens() - tokensFirstHop;
		List<Document> newContextSlices = result.aiDocumentsList();
		if (remainingTokens > 100 && newContextSlices.size() < options.getTopK()) { // leave a minimum buffer

			if (!newContextSlices.isEmpty()) {
				for (Document item : newContextSlices) {
					if (item.getText() != null) {
						String refinedQuery = initialQuery + "\n[CONTEXT]\n" + item.getText() + "[/CONTEXT]";
						RagQueryOptions secondHopOptions = new RagQueryOptions(options);
						if (otherSearchThreshold != null) {
							secondHopOptions.setSimilarityThreashold(otherSearchThreshold);
						}
						secondHopOptions.setMaxTokens(remainingTokens);
						AIDocumentsSet secondHop = semanticSearch(refinedQuery, semanticSearchMetaDataFilter,
								secondHopOptions, embeddingModel, user);
						result = mergeResults(result, secondHop, options.getMaxTokens());
						long tokensTotal = result.getTokensSize();
						remainingTokens = options.getMaxTokens() - tokensTotal;
						if (result.aiDocumentsList().size() >= options.getTopK()) {
							break;
						}
					}
				}

			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End multiHopSemanticSearch({" + initialQuery.length() + " chars}, " + options + ",..." + ", "
					+ firstSearchThreshold + ", " + otherSearchThreshold + ")=>" + print(result));
		}
		return result;
	}

	/**
	 * Prints a summary of the RagDocumentsCachedDaoResult including total tokens
	 * and segments.
	 * 
	 * @param result The result to be printed.
	 * @return A string representation of the result summary.
	 */
	String print(AIDocumentsSet result) {
		String s = "{";
		int nSegments = 0;
		for (AIDocumentReferenceItem item : result.getDocumentItems()) {
			s += item.getCode() + ": " + item.getTokensSize() + ",";
			nSegments += item.getFragments().size();
		}
		s += ",totalTokens: " + result.getTokensSize() + ",totalSegments: " + nSegments + "}";
		return s;
	}

	/**
	 * Merges two RagDocumentsCachedDaoResult objects by concatenating their
	 * contents, ensuring the total tokens remain within the limit.
	 * 
	 * @param r1        The first result to merge.
	 * @param r2        The second result to merge.
	 * @param maxTokens The maximum allowable number of tokens.
	 * @return The merged result.
	 */
	private AIDocumentsSet mergeResults(AIDocumentsSet r1, AIDocumentsSet r2, long maxTokens) {
		AIDocumentsSet merged = new AIDocumentsSet();
		Map<String, AIDocumentReferenceItem> map = new HashMap<>();
		for (AIDocumentReferenceItem item : r1.getDocumentItems()) {
			if (!map.containsKey(item.getCode())) {
				if (merged.getTokensSize() + item.getTokensSize() <= maxTokens) {
					merged.getDocumentItems().add(item);
					merged.recalculateSize();
					map.put(item.getCode(), item);
				} else
					return merged;

			} else {
				AIDocumentReferenceItem alreadyIn = map.get(item.getCode());
				tryMerge(alreadyIn, item, merged, maxTokens);
			}
		}
		for (AIDocumentReferenceItem item : r2.getDocumentItems()) {
			if (!map.containsKey(item.getCode())) {
				if (merged.getTokensSize() + item.getTokensSize() <= maxTokens) {
					merged.getDocumentItems().add(item);
					merged.recalculateSize();
					map.put(item.getCode(), item);
				} else
					return merged;
			} else {
				AIDocumentReferenceItem alreadyIn = map.get(item.getCode());
				tryMerge(alreadyIn, item, merged, maxTokens);
			}
		}
		return merged;
	}

	/**
	 * Attempts to merge fragments of two document reference items within a token
	 * limit.
	 * 
	 * @param alreadyIn The document item already in the result.
	 * @param item      The new document item to merge.
	 * @param result    The result object into which merging is done.
	 * @param maxTokens The maximum allowable number of tokens.
	 */
	private void tryMerge(AIDocumentReferenceItem alreadyIn, AIDocumentReferenceItem item, AIDocumentsSet result,
			long maxTokens) {
		// the same fragment once, by its identity (see AIDocumentFragment#identity())
		for (AIDocumentFragment nested : item.getFragments()) {
			if (!alreadyIn.containsFragment(nested)) {
				if (result.getTokensSize() + nested.getTokensSize() <= maxTokens) {
					alreadyIn.getFragments().add(nested);
					result.recalculateSize();
				} else
					return;
			}
		}
	}

	/**
	 * Cleans up the result by removing document items that do not have any
	 * segments.
	 * 
	 * @param result The result to be cleaned.
	 */
	private void cleanWithoutSegments(AIDocumentsSet result) {
		List<AIDocumentReferenceItem> items2remove = result.getDocumentItems().stream()
				.filter(x -> x.getFragments().isEmpty()).toList();
		for (AIDocumentReferenceItem toremove : items2remove) {
			result.getDocumentItems().remove(toremove);
		}
	}

}