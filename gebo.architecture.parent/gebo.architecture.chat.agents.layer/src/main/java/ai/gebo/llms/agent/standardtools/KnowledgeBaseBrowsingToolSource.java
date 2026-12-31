/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import ai.gebo.llms.agent.standardtools.KnowledgeBaseDocumentChunksReader.ContentIdentity;
import ai.gebo.architecture.ai.model.ToolDataFlowTarget;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.ai.service.IGToolCallbackSource;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.ai.service.ToolsTokenBudget;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.core.contents.security.services.VirtualFilesystemQuery;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.llms.agent.standardtools.KnowledgeBaseDocumentChunksReader.DocumentChunks;
import ai.gebo.llms.chat.abstraction.layer.config.GeboRagSearchConfig;
import ai.gebo.model.EmbedType;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GResponseDocumentRef;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.architecture.ai.model.ITokensCountable;
import org.springframework.ai.util.JsonHelper;
import lombok.Data;

/**
 * Tools to know and walk the knowledge bases of the chat, query-by-example style,
 * each returning a list: how many documents they hold, their knowledge bases,
 * projects and project endpoints (content sources), their folders and documents,
 * and the whole content of documents by their uniqueId (see
 * {@link GAbstractVirtualFilesystemObject#getUniqueId()}).
 *
 * <p>
 * Everything is limited to the knowledge bases of the chat the tools are called for,
 * as its chat profile gives them (none when the chat has none), and to what the user
 * may read: the access rights apply as in the knowledge base search. The lists come
 * a page at a time and are fitted in the room the model call leaves to its tools.
 * </p>
 */
@Component
public class KnowledgeBaseBrowsingToolSource implements IGToolCallbackSource {
	/** Spring AI's JSON, the one its tool result converter writes. */
	private static final JsonHelper JSON_HELPER = new JsonHelper();

	private static final Logger LOGGER = LoggerFactory.getLogger(KnowledgeBaseBrowsingToolSource.class);

	public static final String KNOWLEDGE_BASE_BROWSING_TOOL_SOURCE = "knowledge-base-browsing-tool-source";
	public static final String COUNT_DOCUMENTS_TOOL = "countKnowledgeBaseDocuments";
	public static final String BROWSE_KNOWLEDGE_BASES_TOOL = "browseKnowledgeBases";
	public static final String BROWSE_PROJECTS_TOOL = "browseKnowledgeBaseProjects";
	public static final String BROWSE_PROJECT_ENDPOINTS_TOOL = "browseKnowledgeBaseProjectEndpoints";
	public static final String BROWSE_FOLDERS_TOOL = "browseKnowledgeBaseFolders";
	public static final String BROWSE_DOCUMENTS_TOOL = "browseKnowledgeBaseDocuments";
	public static final String DOCUMENT_CONTENTS_TOOL = "getKnowledgeBaseDocumentContents";
	public static final String FIND_DOCUMENTS_BY_TITLE_TOOL = "findKnowledgeBaseDocumentsByTitle";
	public static final String FIND_DOCUMENTS_BY_FILE_NAME_TOOL = "findKnowledgeBaseDocumentsByFileName";
	public static final String FIND_DOCUMENTS_BY_AUTHOR_TOOL = "findKnowledgeBaseDocumentsByAuthor";
	/** Every tool of this source. */
	public static final Set<String> TOOLS = Set.of(COUNT_DOCUMENTS_TOOL, BROWSE_KNOWLEDGE_BASES_TOOL,
			BROWSE_PROJECTS_TOOL, BROWSE_PROJECT_ENDPOINTS_TOOL, BROWSE_FOLDERS_TOOL, BROWSE_DOCUMENTS_TOOL,
			DOCUMENT_CONTENTS_TOOL, FIND_DOCUMENTS_BY_TITLE_TOOL, FIND_DOCUMENTS_BY_FILE_NAME_TOOL,
			FIND_DOCUMENTS_BY_AUTHOR_TOOL);

	/** Items in a page when the call does not say. */
	public static final int DEFAULT_PAGE_SIZE = 50;
	/** Most items in a page. */
	public static final int MAX_PAGE_SIZE = 200;
	static final String COUNT_DOCUMENTS_DESCRIPTION = "Counts the documents of the knowledge bases of this chat, in total and by knowledge base, "
			+ "optionally only those of a project or of a project endpoint (content source).";
	static final String BROWSE_KNOWLEDGE_BASES_DESCRIPTION = "Lists the knowledge bases of this chat (code, description, parent), a page at a time.";
	static final String BROWSE_PROJECTS_DESCRIPTION = "Lists the projects of the knowledge bases of this chat (code, description, knowledge base, parent project), "
			+ "optionally of one knowledge base or one parent project, a page at a time.";
	static final String BROWSE_PROJECT_ENDPOINTS_DESCRIPTION = "Lists the project endpoints (the content sources: folders, sites, repositories...) of a project, "
			+ "a page at a time.";
	static final String BROWSE_FOLDERS_DESCRIPTION = "Lists the folders of the knowledge bases of this chat (uniqueId, name, title, description, code, "
			+ "parentCode, customMetaData), filtered by knowledge base, project, project endpoint, parent folder, "
			+ "roots only or a part of the name, a page at a time.";
	static final String BROWSE_DOCUMENTS_DESCRIPTION = "Lists the documents of the knowledge bases of this chat (uniqueId, name, title, description, code, "
			+ "parentCode the folder, hasChilds when it has child documents, parentDocumentCode the ticket, page or e-mail "
			+ "they are attached to, customMetaData), "
			+ "filtered by knowledge base, project, project endpoint, parent folder, parent document, "
			+ "roots only or a part of the name, a page at a time. A folder lists a ticket, a page or an e-mail without "
			+ "what is attached to it: list that with its code as parent document. Use their uniqueId to read them whole.";
	static final String DOCUMENT_CONTENTS_DESCRIPTION = "Returns the whole text of documents of the knowledge bases of this chat by their uniqueId "
			+ "(from the document lists, or the documentUniqueId of the fragments a search returned), "
			+ "as far as the room left in the context allows.";

	static final String FIND_DOCUMENTS_BY_TITLE_DESCRIPTION = "Finds the documents of the knowledge bases of this chat "
			+ "whose title is similar in meaning to the text given, even when not worded the same (uniqueId, name, title, "
			+ "similarity), the most similar first. Use their uniqueId to read them whole.";
	static final String FIND_DOCUMENTS_BY_FILE_NAME_DESCRIPTION = "Finds the documents of the knowledge bases of this chat "
			+ "whose file name is similar in meaning to the text given, even when not written the same (uniqueId, name, "
			+ "similarity), the most similar first. Use their uniqueId to read them whole.";
	static final String FIND_DOCUMENTS_BY_AUTHOR_DESCRIPTION = "Finds the documents of the knowledge bases of this chat "
			+ "whose author is similar to the name given, even when not written the same (uniqueId, name, title, "
			+ "author matched, similarity), the most similar first; only the documents whose author is known. "
			+ "Use their uniqueId to read them whole.";

	private final ObjectProvider<IGKnowledgebaseVisibilityService> visibilityService;
	private final ObjectProvider<KnowledgeBaseDocumentChunksReader> chunksReader;
	private final ObjectProvider<KnowledgeBaseDocumentIdentitySearch> identitySearch;
	private final ObjectProvider<GeboRagSearchConfig> ragSearchConfig;

	public KnowledgeBaseBrowsingToolSource(ObjectProvider<IGKnowledgebaseVisibilityService> visibilityService,
			ObjectProvider<KnowledgeBaseDocumentChunksReader> chunksReader,
			ObjectProvider<KnowledgeBaseDocumentIdentitySearch> identitySearch,
			ObjectProvider<GeboRagSearchConfig> ragSearchConfig) {
		this.visibilityService = visibilityService;
		this.chunksReader = chunksReader;
		this.identitySearch = identitySearch;
		this.ragSearchConfig = ragSearchConfig;
	}

	// ----------------------------------------------------------------- parameters

	@Data
	public static class PageParam {
		@JsonPropertyDescription("Optional page number, from 0, 0 when not given")
		private Integer page;
		@JsonPropertyDescription("Optional number of items in a page, 50 when not given, at most 200")
		private Integer pageSize;
	}

	@Data
	@JsonClassDescription("Which documents to count")
	public static class CountDocumentsParam {
		@JsonPropertyDescription("Optional code of one knowledge base of the chat")
		private String knowledgeBaseCode;
		@JsonPropertyDescription("Optional code of a project")
		private String projectCode;
		@JsonPropertyDescription("Optional code of a project endpoint (content source)")
		private String projectEndpointCode;
	}

	@Data
	@lombok.EqualsAndHashCode(callSuper = true)
	@JsonClassDescription("Which knowledge bases to list")
	public static class BrowseKnowledgeBasesParam extends PageParam {
		@JsonPropertyDescription("Optional part of the code or of the description, ignoring case")
		private String textContains;
	}

	@Data
	@lombok.EqualsAndHashCode(callSuper = true)
	@JsonClassDescription("Which projects to list")
	public static class BrowseProjectsParam extends PageParam {
		@JsonPropertyDescription("Optional code of one knowledge base of the chat")
		private String knowledgeBaseCode;
		@JsonPropertyDescription("Optional code of the parent project, for its sub-projects")
		private String parentProjectCode;
		@JsonPropertyDescription("Optional part of the code or of the description, ignoring case")
		private String textContains;
	}

	@Data
	@lombok.EqualsAndHashCode(callSuper = true)
	@JsonClassDescription("Whose project endpoints to list")
	public static class BrowseProjectEndpointsParam extends PageParam {
		@JsonPropertyDescription("The code of the project")
		private String projectCode;
	}

	@Data
	@lombok.EqualsAndHashCode(callSuper = true)
	@JsonClassDescription("Which folders or documents to list")
	public static class BrowseVirtualFilesystemParam extends PageParam {
		@JsonPropertyDescription("Optional code of one knowledge base of the chat")
		private String knowledgeBaseCode;
		@JsonPropertyDescription("Optional code of a project")
		private String projectCode;
		@JsonPropertyDescription("Optional code of a project endpoint (content source)")
		private String projectEndpointCode;
		@JsonPropertyDescription("Optional code of the folder they are directly in")
		private String parentFolderCode;
		@JsonPropertyDescription("Optional: true for only those at the root of their project endpoint (in no folder)")
		private Boolean rootsOnly;
		@JsonPropertyDescription("Optional part of the name, ignoring case")
		private String nameContains;
	}

	@Data
	@lombok.EqualsAndHashCode(callSuper = true)
	@lombok.ToString(callSuper = true)
	@JsonClassDescription("Which documents to list")
	public static class BrowseDocumentsParam extends BrowseVirtualFilesystemParam {
		@JsonPropertyDescription("Optional code of the document they are childs of: the attachments, notes and comments of a ticket, a page or an e-mail")
		private String parentDocumentCode;
	}

	@Data
	@JsonClassDescription("Which documents to find")
	public static class FindDocumentsParam {
		@JsonPropertyDescription("The text to compare the titles, file names or authors with: the title, the file name, the author's name, or words meaning them")
		private String text;
		@JsonPropertyDescription("Optional code of one knowledge base of the chat")
		private String knowledgeBaseCode;
		@JsonPropertyDescription("Optional number of documents to find, at most 200")
		private Integer maxResults;
	}

	@Data
	@JsonClassDescription("Which documents to read whole")
	public static class DocumentContentsParam {
		@JsonPropertyDescription("The uniqueIds of the documents")
		private List<Long> uniqueIds;
	}

	// -------------------------------------------------------------------- results

	/** A page of a list: its items, and where it stands in the whole list. */
	public record ListPage<T>(List<T> items, int page, int pageSize, long total, boolean hasMorePages,
			Integer itemsLeftOutForRoom, String message) {
	}

	public record KnowledgeBaseItem(String code, String description, String parentKnowledgeBaseCode) {
	}

	public record ProjectItem(String code, String description, String knowledgeBaseCode, String parentProjectCode) {
	}

	public record ProjectEndpointItem(String code, String description, String projectCode, String type) {
	}

	public record VirtualFilesystemItem(Long uniqueId, String name, String title, String description, String code,
			String parentCode, String parentDocumentCode, Boolean hasChilds, Map<String, Object> customMetaData) {
	}

	public record DocumentsCount(long total, Map<String, Long> byKnowledgeBase, String message) {
	}

	/**
	 * A document found by its title or file name: the title or file name matched,
	 * and how similar it is to the text searched (from 0 to 1).
	 */
	public record FoundDocumentItem(Long uniqueId, String name, String title, String matched, double similarity,
			String code, String parentCode) {
	}

	public record DocumentContent(Long uniqueId, String name, String code, String content, boolean complete,
			String message, String doc) {
		public DocumentContent(Long uniqueId, String name, String code, String content, boolean complete,
				String message) {
			this(uniqueId, name, code, content, complete, message, null);
		}

		/** The same, with the short id of the document in the request (see {@link ToolsFoundDocuments}). */
		public DocumentContent withDoc(String doc) {
			return new DocumentContent(uniqueId, name, code, content, complete, message, doc);
		}
	}

	// ---------------------------------------------------------------- the source

	@Override
	public String getId() {
		return KNOWLEDGE_BASE_BROWSING_TOOL_SOURCE;
	}

	/** What this source is for the administrator: it shares its category with the knowledge base search. */
	@Override
	public String getDescription() {
		return "Knowledge base browsing";
	}

	@Override
	public ToolsCategory getToolCategory() {
		return ToolsCategory.KNOWLEDGE_BASE_VARIOUS_SEARCHES;
	}

	@Override
	public List<ToolReference> getFullToolReferences() {
		final List<ToolReference> references = new ArrayList<>();
		// name, the description the model reads, the description the admin reads
		for (String[] tool : new String[][] {
				{ COUNT_DOCUMENTS_TOOL, COUNT_DOCUMENTS_DESCRIPTION, "Count the documents of the knowledge bases" },
				{ BROWSE_KNOWLEDGE_BASES_TOOL, BROWSE_KNOWLEDGE_BASES_DESCRIPTION, "List the knowledge bases" },
				{ BROWSE_PROJECTS_TOOL, BROWSE_PROJECTS_DESCRIPTION, "List the projects of the knowledge bases" },
				{ BROWSE_PROJECT_ENDPOINTS_TOOL, BROWSE_PROJECT_ENDPOINTS_DESCRIPTION,
						"List the content sources (folders, sites, repositories) of a project" },
				{ BROWSE_FOLDERS_TOOL, BROWSE_FOLDERS_DESCRIPTION, "List the folders of the knowledge bases, with filters" },
				{ BROWSE_DOCUMENTS_TOOL, BROWSE_DOCUMENTS_DESCRIPTION,
						"List the documents of the knowledge bases, with filters" },
				{ DOCUMENT_CONTENTS_TOOL, DOCUMENT_CONTENTS_DESCRIPTION, "Read the whole text of documents" },
				{ FIND_DOCUMENTS_BY_TITLE_TOOL, FIND_DOCUMENTS_BY_TITLE_DESCRIPTION,
						"Find documents by a title similar in meaning" },
				{ FIND_DOCUMENTS_BY_FILE_NAME_TOOL, FIND_DOCUMENTS_BY_FILE_NAME_DESCRIPTION,
						"Find documents by a similar file name" },
				{ FIND_DOCUMENTS_BY_AUTHOR_TOOL, FIND_DOCUMENTS_BY_AUTHOR_DESCRIPTION,
						"Find documents by a similar author name" } }) {
			final ToolReference reference = new ToolReference();
			reference.setName(tool[0]);
			reference.setDescription(tool[1]);
			reference.setUserUIfunctionDescription(tool[2]);
			references.add(reference);
		}
		return references;
	}

	/**
	 * The browsing tools read the platform's catalogue of the knowledge bases; the
	 * contents tool reads the documents' chunks from the vector store, the query it
	 * needs going through the embedding model.
	 */
	@Override
	public List<ToolDataFlowTarget> getDataFlowTargets(String toolName) {
		if (DOCUMENT_CONTENTS_TOOL.equals(toolName)) {
			return List.of(
					ToolDataFlowTarget.of(ToolDataFlowTarget.Kind.KNOWLEDGE_BASE_VECTOR_STORE,
							"Knowledge base documents read whole"),
					ToolDataFlowTarget.of(ToolDataFlowTarget.Kind.EMBEDDING_MODEL, "Document name embedded to read its chunks"));
		}
		if (FIND_DOCUMENTS_BY_TITLE_TOOL.equals(toolName) || FIND_DOCUMENTS_BY_FILE_NAME_TOOL.equals(toolName)
				|| FIND_DOCUMENTS_BY_AUTHOR_TOOL.equals(toolName)) {
			return List.of(
					ToolDataFlowTarget.of(ToolDataFlowTarget.Kind.KNOWLEDGE_BASE_VECTOR_STORE,
							"Knowledge base documents found by their title, file name or author"),
					ToolDataFlowTarget.of(ToolDataFlowTarget.Kind.EMBEDDING_MODEL, "Text searched embedded"));
		}
		return TOOLS.contains(toolName)
				? List.of(ToolDataFlowTarget.platformData("Knowledge bases catalogue",
						"Knowledge bases, projects, folders and documents listed"))
				: List.of();
	}

	@Override
	public List<ToolCallback> getToolCallbacks() {
		final List<ToolCallback> callbacks = new ArrayList<>();
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<CountDocumentsParam, ToolContext, DocumentsCount>) (param, context) -> countDocuments(param,
						ToolCallbackDeclarationUtil.chatKnowledgeBases(context)),
				COUNT_DOCUMENTS_TOOL, COUNT_DOCUMENTS_DESCRIPTION, CountDocumentsParam.class, DocumentsCount.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<BrowseKnowledgeBasesParam, ToolContext, ListPage>) (param, context) -> browseKnowledgeBases(
						param, ToolCallbackDeclarationUtil.chatKnowledgeBases(context), ToolsTokenBudget.from(context)),
				BROWSE_KNOWLEDGE_BASES_TOOL, BROWSE_KNOWLEDGE_BASES_DESCRIPTION, BrowseKnowledgeBasesParam.class,
				ListPage.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<BrowseProjectsParam, ToolContext, ListPage>) (param, context) -> browseProjects(param,
						ToolCallbackDeclarationUtil.chatKnowledgeBases(context), ToolsTokenBudget.from(context)),
				BROWSE_PROJECTS_TOOL, BROWSE_PROJECTS_DESCRIPTION, BrowseProjectsParam.class, ListPage.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<BrowseProjectEndpointsParam, ToolContext, ListPage>) (param, context) -> browseProjectEndpoints(
						param, ToolCallbackDeclarationUtil.chatKnowledgeBases(context), ToolsTokenBudget.from(context)),
				BROWSE_PROJECT_ENDPOINTS_TOOL, BROWSE_PROJECT_ENDPOINTS_DESCRIPTION, BrowseProjectEndpointsParam.class,
				ListPage.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<BrowseVirtualFilesystemParam, ToolContext, ListPage>) (param, context) -> browseFolders(param,
						ToolCallbackDeclarationUtil.chatKnowledgeBases(context), ToolsTokenBudget.from(context)),
				BROWSE_FOLDERS_TOOL, BROWSE_FOLDERS_DESCRIPTION, BrowseVirtualFilesystemParam.class, ListPage.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<BrowseDocumentsParam, ToolContext, ListPage>) (param, context) -> browseDocuments(param,
						ToolCallbackDeclarationUtil.chatKnowledgeBases(context), ToolsTokenBudget.from(context),
						ToolsFoundDocuments.from(context)),
				BROWSE_DOCUMENTS_TOOL, BROWSE_DOCUMENTS_DESCRIPTION, BrowseDocumentsParam.class, ListPage.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<DocumentContentsParam, ToolContext, List>) (param, context) -> documentContents(param,
						ToolCallbackDeclarationUtil.chatKnowledgeBases(context), ToolsTokenBudget.from(context),
						ToolsFoundDocuments.from(context)),
				DOCUMENT_CONTENTS_TOOL, DOCUMENT_CONTENTS_DESCRIPTION, DocumentContentsParam.class, List.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<FindDocumentsParam, ToolContext, ListPage>) (param, context) -> findDocuments(param,
						EmbedType.TITLE, ToolCallbackDeclarationUtil.chatKnowledgeBases(context),
						ToolsTokenBudget.from(context), ToolsFoundDocuments.from(context)),
				FIND_DOCUMENTS_BY_TITLE_TOOL, FIND_DOCUMENTS_BY_TITLE_DESCRIPTION, FindDocumentsParam.class,
				ListPage.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<FindDocumentsParam, ToolContext, ListPage>) (param, context) -> findDocuments(param,
						EmbedType.FILE_NAME, ToolCallbackDeclarationUtil.chatKnowledgeBases(context),
						ToolsTokenBudget.from(context), ToolsFoundDocuments.from(context)),
				FIND_DOCUMENTS_BY_FILE_NAME_TOOL, FIND_DOCUMENTS_BY_FILE_NAME_DESCRIPTION, FindDocumentsParam.class,
				ListPage.class));
		callbacks.add(ToolCallbackDeclarationUtil.declare(
				(BiFunction<FindDocumentsParam, ToolContext, ListPage>) (param, context) -> findDocuments(param,
						EmbedType.AUTHOR, ToolCallbackDeclarationUtil.chatKnowledgeBases(context),
						ToolsTokenBudget.from(context), ToolsFoundDocuments.from(context)),
				FIND_DOCUMENTS_BY_AUTHOR_TOOL, FIND_DOCUMENTS_BY_AUTHOR_DESCRIPTION, FindDocumentsParam.class,
				ListPage.class));
		return callbacks;
	}

	// ---------------------------------------------------------------------- scope

	/**
	 * The codes of the knowledge bases a call may read: those of the chat the tool is
	 * called for, as its chat profile gives them (see
	 * {@link ToolCallbackDeclarationUtil#chatKnowledgeBases(org.springframework.ai.chat.model.ToolContext)}),
	 * none when the chat has none; only the requested one when the call names one of them.
	 */
	List<String> scope(List<String> chatKnowledgeBases, String requestedKnowledgeBaseCode) {
		final Set<String> codes = new LinkedHashSet<>();
		if (chatKnowledgeBases != null) {
			for (String code : chatKnowledgeBases) {
				if (notBlank(code)) {
					codes.add(code);
				}
			}
		}
		final List<String> scope;
		if (notBlank(requestedKnowledgeBaseCode)) {
			scope = codes.contains(requestedKnowledgeBaseCode) ? List.of(requestedKnowledgeBaseCode) : List.of();
		} else {
			scope = new ArrayList<>(codes);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("scope(...) chat knowledge bases:" + codes + " requested:" + requestedKnowledgeBaseCode + " -> "
					+ scope);
		}
		return scope;
	}

	static int pageOf(PageParam param) {
		return param != null && param.getPage() != null && param.getPage() > 0 ? param.getPage() : 0;
	}

	static int pageSizeOf(PageParam param) {
		final Integer asked = param != null ? param.getPageSize() : null;
		if (asked == null || asked <= 0) {
			return DEFAULT_PAGE_SIZE;
		}
		return Math.min(asked, MAX_PAGE_SIZE);
	}

	// ---------------------------------------------------------------------- tools

	DocumentsCount countDocuments(CountDocumentsParam param, List<String> chatKnowledgeBases) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin countDocuments(" + param + ")");
		}
		try {
			final List<String> scope = scope(chatKnowledgeBases, param != null ? param.getKnowledgeBaseCode() : null);
			if (scope.isEmpty()) {
				return new DocumentsCount(0, Map.of(), noKnowledgeBaseMessage(param != null ? param.getKnowledgeBaseCode() : null));
			}
			final Map<String, Long> byKnowledgeBase = new LinkedHashMap<>();
			long total = 0;
			for (String kbCode : scope) {
				final long count = visibilityService.getObject()
						.countVisibleDocuments(VirtualFilesystemQuery.builder().knowledgeBaseCodes(List.of(kbCode))
								.projectCode(param != null ? param.getProjectCode() : null)
								.projectEndpointCode(param != null ? param.getProjectEndpointCode() : null).build());
				byKnowledgeBase.put(kbCode, count);
				total += count;
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End countDocuments(...) " + total + " document(s) " + byKnowledgeBase);
			}
			return new DocumentsCount(total, byKnowledgeBase, total == 0 && param != null
					? wrongCodes(chatKnowledgeBases, scope, param.getProjectCode(), param.getProjectEndpointCode(), null, null)
					: null);
		} catch (RuntimeException e) {
			LOGGER.error("countDocuments(...) failed", e);
			return new DocumentsCount(0, Map.of(), "The documents could not be counted: go on without this count.");
		}
	}

	ListPage<KnowledgeBaseItem> browseKnowledgeBases(BrowseKnowledgeBasesParam param, List<String> chatKnowledgeBases,
			ToolsTokenBudget budget) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin browseKnowledgeBases(" + param + ")");
		}
		try {
			final List<String> scope = scope(chatKnowledgeBases, null);
			if (scope.isEmpty()) {
				return empty(param, noKnowledgeBaseMessage(null));
			}
			final List<KnowledgeBaseItem> items = new ArrayList<>();
			for (GKnowledgeBase kb : visibilityService.getObject().getVisibleKnowledgeBaseByCodes(scope)) {
				if (kb != null && contains(param != null ? param.getTextContains() : null, kb.getCode(), kb.getDescription())) {
					items.add(new KnowledgeBaseItem(kb.getCode(), kb.getDescription(), kb.getParentKnowledgebaseCode()));
				}
			}
			return page(items, param, budget, BROWSE_KNOWLEDGE_BASES_TOOL);
		} catch (RuntimeException e) {
			LOGGER.error("browseKnowledgeBases(...) failed", e);
			return failed(param, BROWSE_KNOWLEDGE_BASES_TOOL);
		}
	}

	ListPage<ProjectItem> browseProjects(BrowseProjectsParam param, List<String> chatKnowledgeBases, ToolsTokenBudget budget) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin browseProjects(" + param + ")");
		}
		try {
			final List<String> scope = scope(chatKnowledgeBases, param != null ? param.getKnowledgeBaseCode() : null);
			if (scope.isEmpty()) {
				return empty(param, noKnowledgeBaseMessage(param != null ? param.getKnowledgeBaseCode() : null));
			}
			final List<ProjectItem> items = new ArrayList<>();
			for (String kbCode : scope) {
				for (GProject project : visibilityService.getObject().getVisibleProjectsByKnowledgeBaseCode(kbCode)) {
					if (project == null) {
						continue;
					}
					if (notBlank(param != null ? param.getParentProjectCode() : null)
							&& !param.getParentProjectCode().equals(project.getParentProjectCode())) {
						continue;
					}
					if (contains(param != null ? param.getTextContains() : null, project.getCode(), project.getDescription())) {
						items.add(new ProjectItem(project.getCode(), project.getDescription(), project.getRootKnowledgeBaseCode(),
								project.getParentProjectCode()));
					}
				}
			}
			final String wrong = items.isEmpty() && param != null
					? wrongCodes(chatKnowledgeBases, scope, param.getParentProjectCode(), null, null, null)
					: null;
			return wrong != null ? empty(param, wrong) : page(items, param, budget, BROWSE_PROJECTS_TOOL);
		} catch (RuntimeException e) {
			LOGGER.error("browseProjects(...) failed", e);
			return failed(param, BROWSE_PROJECTS_TOOL);
		}
	}

	ListPage<ProjectEndpointItem> browseProjectEndpoints(BrowseProjectEndpointsParam param, List<String> chatKnowledgeBases,
			ToolsTokenBudget budget) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin browseProjectEndpoints(" + param + ")");
		}
		if (param == null || !notBlank(param.getProjectCode())) {
			return empty(param, "Give the code of the project whose endpoints to list.");
		}
		try {
			final List<String> scope = scope(chatKnowledgeBases, null);
			// the project must be one of the chat's knowledge bases
			boolean inScope = false;
			for (String kbCode : scope) {
				for (GProject project : visibilityService.getObject().getVisibleProjectsByKnowledgeBaseCode(kbCode)) {
					if (project != null && param.getProjectCode().equals(project.getCode())) {
						inScope = true;
					}
				}
			}
			if (!inScope) {
				final String wrong = wrongCodes(chatKnowledgeBases, scope, param.getProjectCode(), null, null, null);
				return empty(param, wrong != null ? wrong : noSuch("project", param.getProjectCode(), BROWSE_PROJECTS_TOOL));
			}
			final List<ProjectEndpointItem> items = new ArrayList<>();
			for (GProjectEndpoint endpoint : visibilityService.getObject()
					.getVisibleProjectsEndpointByParentProjectCode(param.getProjectCode())) {
				if (endpoint != null) {
					items.add(new ProjectEndpointItem(endpoint.getCode(), endpoint.getDescription(),
							endpoint.getParentProjectCode(), endpoint.getClass().getSimpleName()));
				}
			}
			return page(items, param, budget, BROWSE_PROJECT_ENDPOINTS_TOOL);
		} catch (RuntimeException e) {
			LOGGER.error("browseProjectEndpoints(...) failed", e);
			return failed(param, BROWSE_PROJECT_ENDPOINTS_TOOL);
		}
	}

	ListPage<VirtualFilesystemItem> browseFolders(BrowseVirtualFilesystemParam param, List<String> chatKnowledgeBases,
			ToolsTokenBudget budget) {
		return browseVirtualFilesystem(param, chatKnowledgeBases, budget, true);
	}

	ListPage<VirtualFilesystemItem> browseDocuments(BrowseVirtualFilesystemParam param, List<String> chatKnowledgeBases,
			ToolsTokenBudget budget) {
		return browseDocuments(param, chatKnowledgeBases, budget, null);
	}

	/**
	 * A page of the documents, their names shared with the calling agent when it
	 * collects them (see {@link ToolsFoundDocuments#addListed}): an answer listing them
	 * rests on this request, though they were not read.
	 */
	ListPage<VirtualFilesystemItem> browseDocuments(BrowseVirtualFilesystemParam param, List<String> chatKnowledgeBases,
			ToolsTokenBudget budget, ToolsFoundDocuments collector) {
		final ListPage<VirtualFilesystemItem> page = browseVirtualFilesystem(param, chatKnowledgeBases, budget, false);
		if (collector != null && page.items() != null && !page.items().isEmpty()) {
			final List<String> names = page.items().stream().map(VirtualFilesystemItem::name).toList();
			collector.addListed(names);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug(BROWSE_DOCUMENTS_TOOL + " shared " + names.size()
						+ " listed document name(s) with the calling agent's answer");
			}
		}
		return page;
	}

	ListPage<VirtualFilesystemItem> browseVirtualFilesystem(BrowseVirtualFilesystemParam param, List<String> chatKnowledgeBases,
			ToolsTokenBudget budget, boolean folders) {
		final String tool = folders ? BROWSE_FOLDERS_TOOL : BROWSE_DOCUMENTS_TOOL;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin " + tool + "(" + param + ")");
		}
		try {
			final List<String> scope = scope(chatKnowledgeBases, param != null ? param.getKnowledgeBaseCode() : null);
			if (scope.isEmpty()) {
				return empty(param, noKnowledgeBaseMessage(param != null ? param.getKnowledgeBaseCode() : null));
			}
			final VirtualFilesystemQuery query = VirtualFilesystemQuery.builder().knowledgeBaseCodes(scope)
					.projectCode(param != null ? param.getProjectCode() : null)
					.projectEndpointCode(param != null ? param.getProjectEndpointCode() : null)
					.parentVirtualFolderCode(param != null ? param.getParentFolderCode() : null)
					.parentDocumentCode(
							param instanceof BrowseDocumentsParam documents ? documents.getParentDocumentCode() : null)
					.rootsOnly(param != null && Boolean.TRUE.equals(param.getRootsOnly()))
					.nameContains(param != null ? param.getNameContains() : null).build();
			final int page = pageOf(param);
			final int pageSize = pageSizeOf(param);
			final IGKnowledgebaseVisibilityService visibility = visibilityService.getObject();
			final Page<? extends GAbstractVirtualFilesystemObject> found = folders
					? visibility.browseVisibleVirtualFolders(query, PageRequest.of(page, pageSize))
					: visibility.browseVisibleDocuments(query, PageRequest.of(page, pageSize));
			final String wrong = found.getTotalElements() == 0 && param != null
					? wrongCodes(chatKnowledgeBases, scope, param.getProjectCode(), param.getProjectEndpointCode(),
							param.getParentFolderCode(),
							param instanceof BrowseDocumentsParam documents ? documents.getParentDocumentCode() : null)
					: null;
			if (wrong != null) {
				return empty(param, wrong);
			}
			final Map<String, ContentIdentity> identities = folders ? Map.of() : identities(found.getContent());
			final List<VirtualFilesystemItem> items = found.getContent().stream()
					.map(x -> item(x, identities.get(x.getCode()))).toList();
			return fitted(items, page, pageSize, found.getTotalElements(), budget, tool);
		} catch (RuntimeException e) {
			LOGGER.error(tool + "(...) failed", e);
			return failed(param, tool);
		}
	}

	/**
	 * The documents of the chat's knowledge bases whose title, file name or author (as
	 * the type says) is the most similar in meaning to the text, the most similar first, among
	 * those the user can read; their names shared with the calling agent when it
	 * collects them (see {@link ToolsFoundDocuments#addListed}). As many as asked, at
	 * most {@link #MAX_PAGE_SIZE}, else as many as a knowledge base search gives; as
	 * similar as a knowledge base search asks.
	 */
	ListPage<FoundDocumentItem> findDocuments(FindDocumentsParam param, EmbedType type, List<String> chatKnowledgeBases,
			ToolsTokenBudget budget, ToolsFoundDocuments collector) {
		final String tool = type == EmbedType.TITLE ? FIND_DOCUMENTS_BY_TITLE_TOOL
				: type == EmbedType.AUTHOR ? FIND_DOCUMENTS_BY_AUTHOR_TOOL : FIND_DOCUMENTS_BY_FILE_NAME_TOOL;
		final String what = type == EmbedType.TITLE ? "title" : type == EmbedType.AUTHOR ? "author" : "file name";
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin " + tool + "(" + param + ")");
		}
		if (param == null || !notBlank(param.getText())) {
			return empty(null, "Give the text to compare the " + what + "s with.");
		}
		try {
			final List<String> scope = scope(chatKnowledgeBases, param.getKnowledgeBaseCode());
			if (scope.isEmpty()) {
				return empty(null, noKnowledgeBaseMessage(param.getKnowledgeBaseCode()));
			}
			final GeboRagSearchConfig config = ragSearchConfig.getIfAvailable();
			final int maxResults = param.getMaxResults() != null && param.getMaxResults() > 0
					? Math.min(param.getMaxResults(), MAX_PAGE_SIZE)
					: (config != null ? config.getDefaultTopK() : DEFAULT_PAGE_SIZE);
			final double threshold = config != null ? config.getDefaultSimilarityThreshold() : 0.0;
			final List<KnowledgeBaseDocumentIdentitySearch.FoundDocument> found = identitySearch.getObject()
					.search(param.getText(), type, scope, maxResults, threshold);
			if (found.isEmpty()) {
				return empty(null, "No document of this chat's knowledge bases the user can read has a " + what
						+ " similar to this text: try other words, or list the documents by a part of their name.");
			}
			final List<Long> uniqueIds = found.stream().map(KnowledgeBaseDocumentIdentitySearch.FoundDocument::uniqueId)
					.toList();
			final Map<Long, GDocumentReference> visibles = new LinkedHashMap<>();
			for (GDocumentReference document : visibilityService.getObject()
					.browseVisibleDocuments(VirtualFilesystemQuery.builder().knowledgeBaseCodes(scope).uniqueIds(uniqueIds)
							.build(), PageRequest.of(0, uniqueIds.size()))
					.getContent()) {
				visibles.put(document.getUniqueId(), document);
			}
			final List<FoundDocumentItem> items = new ArrayList<>();
			final Map<String, ContentIdentity> identities = identities(visibles.values());
			for (KnowledgeBaseDocumentIdentitySearch.FoundDocument document : found) {
				final GDocumentReference reference = visibles.get(document.uniqueId());
				if (reference == null) {
					continue;
				}
				final VirtualFilesystemItem item = item(reference, identities.get(reference.getCode()));
				items.add(new FoundDocumentItem(item.uniqueId(), item.name(),
						type == EmbedType.TITLE ? document.matched() : item.title(), document.matched(),
						document.score(), item.code(), item.parentCode()));
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug(tool + "(...) " + found.size() + " found, " + items.size() + " the user can read");
			}
			if (items.isEmpty()) {
				return empty(null, "No document of this chat's knowledge bases the user can read has a " + what
						+ " similar to this text: try other words, or list the documents by a part of their name.");
			}
			final ListPage<FoundDocumentItem> page = fitted(items, 0, maxResults, items.size(), budget, tool);
			if (collector != null && page.items() != null && !page.items().isEmpty()) {
				final List<String> names = page.items().stream().map(FoundDocumentItem::name).toList();
				collector.addListed(names);
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug(tool + " shared " + names.size() + " found document name(s) with the calling agent's answer");
				}
			}
			return page;
		} catch (RuntimeException e) {
			LOGGER.error(tool + "(...) failed", e);
			return failed(null, tool);
		}
	}

	/**
	 * The whole text of the visible documents with the uniqueIds, in the order asked,
	 * rebuilt from their chunks in the vector store; each document as much of it as
	 * the room left allows, the next ones nothing once the room is used up.
	 */
	List<DocumentContent> documentContents(DocumentContentsParam param, List<String> chatKnowledgeBases, ToolsTokenBudget budget) {
		return documentContents(param, chatKnowledgeBases, budget, null);
	}

	/**
	 * The whole text of the documents (see the overload), the documents read shared
	 * with the calling agent when it collects them: they become its answer's
	 * documents.
	 */
	List<DocumentContent> documentContents(DocumentContentsParam param, List<String> chatKnowledgeBases, ToolsTokenBudget budget,
			ToolsFoundDocuments collector) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin documentContents(" + param + ")");
		}
		if (param == null || param.getUniqueIds() == null || param.getUniqueIds().isEmpty()) {
			return List.of(new DocumentContent(null, null, null, null, false, "Give the uniqueIds of the documents to read."));
		}
		final List<DocumentContent> contents = new ArrayList<>();
		// the documents read, by their place among the contents, to give them their id
		final Map<Integer, GResponseDocumentRef> readAt = new LinkedHashMap<>();
		try {
			final List<String> scope = scope(chatKnowledgeBases, null);
			final List<Long> asked = param.getUniqueIds().stream().filter(id -> id != null).distinct().toList();
			final Map<Long, GDocumentReference> visibles = new LinkedHashMap<>();
			if (!scope.isEmpty() && !asked.isEmpty()) {
				for (GDocumentReference document : visibilityService.getObject()
						.browseVisibleDocuments(VirtualFilesystemQuery.builder().knowledgeBaseCodes(scope).uniqueIds(asked).build(),
								PageRequest.of(0, asked.size()))
						.getContent()) {
					visibles.put(document.getUniqueId(), document);
				}
			}
			final KnowledgeBaseDocumentChunksReader reader = chunksReader.getObject();
			// the documents whose text was read, for the calling agent's answer
			final List<GResponseDocumentRef> read = new ArrayList<>();
			// the documents named without their text (none, not readable, no room): citable
			// by name in the answer, not documents found
			final List<String> namedOnly = new ArrayList<>();
			// the room left to the tools, all of it for these documents
			int room = budget != null ? budget.grant(budget.left()) : Integer.MAX_VALUE;
			for (Long uniqueId : asked) {
				final GDocumentReference document = visibles.get(uniqueId);
				if (document == null) {
					contents.add(new DocumentContent(uniqueId, null, null, null, false,
							"No document with this uniqueId among the documents of this chat's knowledge bases the user can read."));
					continue;
				}
				if (room < ToolsTokenBudget.MIN_USEFUL_TOKENS) {
					contents.add(new DocumentContent(uniqueId, document.getName(), document.getCode(), null, false,
							"Not read: no room is left in the context for it."));
					namedOnly.add(document.getName());
					continue;
				}
				final DocumentContent content = documentContent(reader, document, room);
				room -= content.content() != null ? ITokensCountable.stringsTokensSize(content.content()) : 0;
				contents.add(content);
				if (content.content() != null) {
					final GResponseDocumentRef ref = new GResponseDocumentRef(document);
					read.add(ref);
					readAt.put(contents.size() - 1, ref);
				} else {
					namedOnly.add(document.getName());
				}
			}
			if (collector != null && !namedOnly.isEmpty()) {
				collector.addListed(namedOnly);
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug(DOCUMENT_CONTENTS_TOOL + " named " + namedOnly.size()
							+ " document(s) without their text to the calling agent's answer");
				}
			}
			if (collector != null && !read.isEmpty()) {
				collector.add(read);
				// each document read carries its short id of the request, the one the answer gives back
				for (Map.Entry<Integer, GResponseDocumentRef> entry : readAt.entrySet()) {
					contents.set(entry.getKey(),
							contents.get(entry.getKey()).withDoc(collector.idOf(entry.getValue().getDocumentCode())));
				}
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug(DOCUMENT_CONTENTS_TOOL + " shared " + read.size()
							+ " document(s) read with the calling agent's answer");
				}
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End documentContents(...) " + contents.size() + " document(s), "
						+ contents.stream().filter(DocumentContent::complete).count() + " complete");
			}
			return contents;
		} catch (RuntimeException e) {
			LOGGER.error("documentContents(...) failed", e);
			return List.of(new DocumentContent(null, null, null, null, false,
					"The documents could not be read: go on without them."));
		}
	}

	/** The text of a document from its chunks in the vector store, at most {@code room} tokens of it. */
	DocumentContent documentContent(KnowledgeBaseDocumentChunksReader reader, GDocumentReference document, int room) {
		final DocumentChunks read;
		try {
			read = reader.read(document);
		} catch (Exception e) {
			LOGGER.error("Cannot read the chunks of document " + document.getCode(), e);
			return new DocumentContent(document.getUniqueId(), document.getName(), document.getCode(), null, false,
					"The text of this document could not be read.");
		}
		if (read.chunks().isEmpty()) {
			return new DocumentContent(document.getUniqueId(), document.getName(), document.getCode(), null, false,
					"No text of this document is in the knowledge base: it is not vectorized (yet).");
		}
		final StringBuilder text = new StringBuilder();
		int chunks = 0;
		int tokens = 0;
		boolean complete = true;
		for (Document chunk : read.chunks()) {
			if (chunk.getText() == null) {
				continue;
			}
			text.append(chunk.getText()).append('\n');
			chunks++;
			tokens += ITokensCountable.stringsTokensSize(chunk.getText());
			if (tokens > room) {
				complete = false;
				break;
			}
		}
		String content = text.toString();
		if (!complete) {
			content = ToolsTokenBudget.fitText(content, room);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("documentContent(...) uniqueId:" + document.getUniqueId() + " code:" + document.getCode() + " "
					+ chunks + " chunk(s) of " + read.chunks().size() + " from the vector store of "
					+ read.embeddingModelCode() + ", " + content.length() + " character(s), complete:" + complete);
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<KNOWLEDGE_BASE_DOCUMENT_CONTENT uniqueId=" + document.getUniqueId() + ">");
			LOGGER.trace(content);
			LOGGER.trace("</KNOWLEDGE_BASE_DOCUMENT_CONTENT>");
		}
		return new DocumentContent(document.getUniqueId(), document.getName(), document.getCode(), content, complete,
				complete ? null : "Only the beginning of the document fits the room left in the context.");
	}

	// -------------------------------------------------------------------- helpers

	/** A folder or a document as the tools list it. */
	static VirtualFilesystemItem item(GAbstractVirtualFilesystemObject object) {
		return item(object, null);
	}

	/**
	 * A folder or a document as the tools list it: its title the one its content
	 * source gives, else the one its contents tell (kept with its vectors, since a
	 * publication replaces the reference with the source's).
	 */
	static VirtualFilesystemItem item(GAbstractVirtualFilesystemObject object, ContentIdentity identity) {
		final Map<String, Object> meta = object.getCustomMetaInfos();
		final Object sourceTitle = meta != null ? meta.get(DocumentMetaInfos.TITLE) : null;
		final String title = sourceTitle != null && !sourceTitle.toString().isBlank() ? sourceTitle.toString()
				: (identity != null ? identity.title() : null);
		return new VirtualFilesystemItem(object.getUniqueId(), object.getName(), title, object.getDescription(),
				object.getCode(), object.getParentVirtualFolderCode(),
				object instanceof GDocumentReference document ? document.getParentDocumentCode() : null,
				object instanceof GDocumentReference document ? document.getHasChilds() : null, meta);
	}

	/**
	 * The titles and authors the contents of the documents tell, by code; none when
	 * they cannot be read, the listing is not failed for them.
	 */
	private Map<String, ContentIdentity> identities(Collection<? extends GAbstractVirtualFilesystemObject> documents) {
		if (documents == null || documents.isEmpty()) {
			return Map.of();
		}
		try {
			return chunksReader.getObject().identities(
					documents.stream().map(GAbstractVirtualFilesystemObject::getCode).filter(x -> x != null).toList());
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot read the titles the documents' contents tell: " + e.getMessage());
			return Map.of();
		}
	}

	/** A page of an in-memory list. */
	<T> ListPage<T> page(List<T> all, PageParam param, ToolsTokenBudget budget, String tool) {
		final int page = pageOf(param);
		final int pageSize = pageSizeOf(param);
		final int from = (int) Math.min((long) page * pageSize, all.size());
		final int to = Math.min(from + pageSize, all.size());
		return fitted(all.subList(from, to), page, pageSize, all.size(), budget, tool);
	}

	/** A page fitted in the room left to the tools, whole items only. */
	<T> ListPage<T> fitted(List<T> items, int page, int pageSize, long total, ToolsTokenBudget budget, String tool) {
		List<T> kept = items;
		if (budget != null) {
			final Function<T, String> rendering = JSON_HELPER::toJson;
			kept = ToolsTokenBudget.fitItems(items, budget.grant(budget.left()), rendering);
		}
		final int leftOut = items.size() - kept.size();
		final boolean hasMore = (long) (page + 1) * pageSize < total;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End " + tool + "(...) page:" + page + " size:" + pageSize + " " + kept.size() + " item(s) of "
					+ total + (leftOut > 0 ? ", " + leftOut + " left out for room" : "") + " hasMorePages:" + hasMore);
		}
		return new ListPage<>(kept, page, pageSize, total, hasMore, leftOut > 0 ? leftOut : null,
				leftOut > 0 ? "Some items of this page do not fit the room left in the context." : null);
	}

	<T> ListPage<T> empty(PageParam param, String message) {
		return new ListPage<>(List.of(), pageOf(param), pageSizeOf(param), 0, false, null, message);
	}

	<T> ListPage<T> failed(PageParam param, String tool) {
		return empty(param, "The list could not be read: go on without it.");
	}

	/**
	 * What is wrong with the codes a call that found nothing was given, for the model not
	 * to take a wrong code for an empty project, source or folder: which code is not
	 * there, what it is the one of when it is of something else, and the tool listing the
	 * right ones. Null when the codes are right, nothing matching them.
	 *
	 * @param scope the knowledge bases the call looked in, among the chat's
	 */
	private String wrongCodes(List<String> chatKnowledgeBases, List<String> scope, String projectCode,
			String endpointCode, String folderCode, String documentCode) {
		if (!notBlank(projectCode) && !notBlank(endpointCode) && !notBlank(folderCode) && !notBlank(documentCode)) {
			return null;
		}
		final List<String> wrong = new ArrayList<>();
		try {
			final IGKnowledgebaseVisibilityService visibility = visibilityService.getObject();
			final List<String> chat = scope(chatKnowledgeBases, null);
			if (notBlank(projectCode) || notBlank(endpointCode)) {
				final Map<String, GProject> projects = new LinkedHashMap<>();
				for (String kbCode : chat) {
					for (GProject project : visibility.getVisibleProjectsByKnowledgeBaseCode(kbCode)) {
						if (project != null) {
							projects.put(project.getCode(), project);
						}
					}
				}
				if (notBlank(projectCode)) {
					final GProject project = projects.get(projectCode);
					if (project == null) {
						wrong.add(noSuch("project", projectCode, BROWSE_PROJECTS_TOOL)
								+ (chat.contains(projectCode) ? " It is the code of a knowledge base: give it as knowledgeBaseCode." : ""));
					} else if (project.getRootKnowledgeBaseCode() != null
							&& !scope.contains(project.getRootKnowledgeBaseCode())) {
						wrong.add("The project " + projectCode + " is in the knowledge base "
								+ project.getRootKnowledgeBaseCode() + ", not in the one given.");
					}
				}
				if (notBlank(endpointCode)) {
					final String projectOfIt = projects.keySet().stream()
							.filter(code -> visibility.getVisibleProjectsEndpointByParentProjectCode(code).stream()
									.anyMatch(x -> x != null && endpointCode.equals(x.getCode())))
							.findFirst().orElse(null);
					if (projectOfIt == null) {
						wrong.add(noSuch("project endpoint", endpointCode, BROWSE_PROJECT_ENDPOINTS_TOOL)
								+ (projects.containsKey(endpointCode) ? " It is the code of a project: give it as projectCode."
										: chat.contains(endpointCode) ? " It is the code of a knowledge base: give it as knowledgeBaseCode."
												: ""));
					} else if (notBlank(projectCode) && !projectOfIt.equals(projectCode)) {
						wrong.add("The project endpoint " + endpointCode + " is of the project " + projectOfIt
								+ ", not of the one given.");
					}
				}
			}
			if (notBlank(folderCode) && nothing(visibility.browseVisibleVirtualFolders(withCode(chat, folderCode), PageRequest.of(0, 1)))) {
				wrong.add(noSuch("folder", folderCode, BROWSE_FOLDERS_TOOL));
			}
			if (notBlank(documentCode) && nothing(visibility.browseVisibleDocuments(withCode(chat, documentCode), PageRequest.of(0, 1)))) {
				wrong.add(noSuch("document", documentCode, BROWSE_DOCUMENTS_TOOL));
			}
		} catch (RuntimeException e) {
			// the call itself went well: it is answered as it is
			LOGGER.warn("The codes of a call that found nothing cannot be checked: " + e.getMessage(), e);
			return null;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Nothing found, wrong codes told to the model: " + wrong);
		}
		return wrong.isEmpty() ? null : String.join(" ", wrong);
	}

	private static VirtualFilesystemQuery withCode(List<String> knowledgeBases, String code) {
		return VirtualFilesystemQuery.builder().knowledgeBaseCodes(knowledgeBases).codes(List.of(code)).build();
	}

	private static boolean nothing(Page<?> page) {
		return page == null || page.getTotalElements() == 0;
	}

	private static String noSuch(String what, String code, String listingTool) {
		return "The " + what + " " + code + " is not among the " + what
				+ "s of this chat's knowledge bases the user can see: read the right code with " + listingTool
				+ " and call again.";
	}

	static String noKnowledgeBaseMessage(String requestedKnowledgeBaseCode) {
		return notBlank(requestedKnowledgeBaseCode)
				? "The knowledge base " + requestedKnowledgeBaseCode + " is not among this chat's knowledge bases the user can see:"
						+ " read the right code with " + BROWSE_KNOWLEDGE_BASES_TOOL + " and call again."
				: "This chat has no knowledge base.";
	}

	static boolean contains(String part, String... values) {
		if (!notBlank(part)) {
			return true;
		}
		final String lower = part.trim().toLowerCase(Locale.ROOT);
		for (String value : values) {
			if (value != null && value.toLowerCase(Locale.ROOT).contains(lower)) {
				return true;
			}
		}
		return false;
	}

	static boolean notBlank(String value) {
		return value != null && !value.isBlank();
	}
}
