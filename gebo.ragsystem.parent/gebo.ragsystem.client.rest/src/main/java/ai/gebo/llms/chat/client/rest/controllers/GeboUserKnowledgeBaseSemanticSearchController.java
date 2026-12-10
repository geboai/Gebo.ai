/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */




package ai.gebo.llms.chat.client.rest.controllers;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SearchRequest.Builder;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.acl.AclGrantType;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.rag.support.layer.model.SemanticSearchMetaDataFilter;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.security.services.IGSecurityService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * AI generated comments
 *
 * REST controller responsible for semantic search operations on Gebo user knowledge bases.
 * This controller handles queries to search across multiple knowledge bases using semantic
 * vector similarity search capabilities.
 *
 * <p>
 * Like the chat, it searches only the knowledge bases the user can see and, when
 * the contents access control is enforced, only the documents the user can read.
 * </p>
 */
@PreAuthorize("hasAnyRole('USER','ADMIN','APPLICATION')")
@RestController
@RequestMapping(path = "api/users/GeboUserKnowledgeBaseSemanticSearchController")
public class GeboUserKnowledgeBaseSemanticSearchController {
	private final Logger LOGGER = LoggerFactory.getLogger(getClass());

	/** Data access object for embedding model runtime configurations */
	@Autowired
	IGEmbeddingModelRuntimeConfigurationDao embeddingModelsDao;

	/** The knowledge bases the current user can see */
	@Autowired
	IGKnowledgebaseVisibilityService visibilityService;

	/** The current user's access to the documents */
	@Autowired
	IGSecurityService securityService;

	/**
	 * Inner class representing parameters for semantic search queries.
	 */
	public static class SemanticQueryParam {
		/** The text query to find semantically similar documents */
		@NotNull
		public String query = null;

		/** List of knowledge base codes to search within */
		@NotNull
		public List<String> knowledgeBaseCodes = null;

		/** Optional parameter to limit the number of results returned */
		public Integer topK = null;
	}

	/**
	 * Performs a semantic search across the specified knowledge bases the user can
	 * see, in the documents the user can read.
	 *
	 * @param param Contains the query, knowledge base codes, and optional topK parameter
	 * @return List of content codes for documents that match the semantic query
	 * @throws GeboPersistenceException If there's an error fetching objects from the persistent store
	 */
	@PostMapping(value = "semanticSearch", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public List<String> semanticSearch(@NotNull @Valid @RequestBody SemanticQueryParam param)
			throws GeboPersistenceException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin semanticSearch(knowledge bases:" + param.knowledgeBaseCodes + " topK:" + param.topK
					+ ")");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("semanticSearch(...) query:" + param.query);
		}
		List<String> out = new ArrayList<String>();
		if (param.knowledgeBaseCodes.isEmpty()) {
			return out;
		}

		// Only the asked knowledge bases the user can see
		final List<GKnowledgeBase> kbases = visibilityService.getVisibleKnowledgeBaseByCodes(param.knowledgeBaseCodes);
		final List<String> visibleCodes = kbases != null ? kbases.stream().map(GKnowledgeBase::getCode).toList()
				: List.of();
		if (visibleCodes.isEmpty()) {
			LOGGER.debug("semanticSearch(...) none of the knowledge bases is visible to the user: no results");
			return out;
		}
		if (LOGGER.isDebugEnabled() && visibleCodes.size() < param.knowledgeBaseCodes.size()) {
			LOGGER.debug("semanticSearch(...) searching only the visible knowledge bases " + visibleCodes);
		}

		// Collect embedding models to use for search
		List<IGConfigurableEmbeddingModel> embeddingModels = new ArrayList<IGConfigurableEmbeddingModel>();

		// Add default embedding model if available
		IGConfigurableEmbeddingModel defaultEmbeddingModel = this.embeddingModelsDao.defaultHandler();
		if (defaultEmbeddingModel != null)
			embeddingModels.add(defaultEmbeddingModel);

		// Add specific embedding models from each knowledge base
		for (GKnowledgeBase kb : kbases) {
			List<GObjectRef> _embeddingModels = kb.getEmbeddingModelReferences();
			if (_embeddingModels != null && !_embeddingModels.isEmpty()) {
				final GObjectRef emRef = _embeddingModels.get(0);
				IGConfigurableEmbeddingModel embeddingModel = embeddingModelsDao.findByPredicate(x -> {
					String className = x.getConfig().getClass().getName();
					String code = x.getConfig().getCode();
					return className != null && code != null && emRef.getClassName().equals(className)
							&& emRef.getCode().equals(code);
				});
				if (embeddingModel != null) {
					embeddingModels.add(embeddingModel);
				}
			}
		}

		// The chat's filter: the visible knowledge bases, the documents the user can
		// read, the vectors of the contents (not those of the file names and titles)
		final SemanticSearchMetaDataFilter filter = new SemanticSearchMetaDataFilter();
		filter.setKnowledgeBasesCodes(visibleCodes);
		if (securityService.isContentAclEnforced()) {
			filter.setAclAliases(
					securityService.getCurrentAclGrantedAccessor(AclGrantType.READ).getAllOwnedAclAliases());
			LOGGER.debug("semanticSearch(...) contents access control enforced: only the user's readable documents");
		}

		// Execute semantic search across all embedding models
		for (IGConfigurableEmbeddingModel embeddingModel : embeddingModels) {
			VectorStore vectorStore = embeddingModel.getVectorStore();
			Builder searchRequestBuilder = SearchRequest.builder();
			searchRequestBuilder.query(param.query);
			if (param.topK != null) {
				searchRequestBuilder.topK(param.topK);
			}
			searchRequestBuilder.filterExpression(filter.build());
			SearchRequest searchRequest = searchRequestBuilder.build();

			// Retrieve similar documents and extract their content codes
			List<Document> results = vectorStore.similaritySearch(searchRequest);
			List<String> foundCodes = results.stream().map(x -> {
				Object code = x.getMetadata().get(DocumentMetaInfos.CONTENT_CODE);
				return code != null ? code.toString() : null;
			}).filter(y -> y != null).toList();

			// Add unique content codes to the result list
			foundCodes.forEach(x -> {
				if (!out.contains(x))
					out.add(x);
			});
		}
		if (filter.getAclAliases() != null) {
			// the store knows the ACL of each document only, not its parents'
			out.retainAll(visibilityService.readableDocumentCodes(out));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End semanticSearch(...) found " + out.size() + " documents");
		}
		return out;
	}
}
