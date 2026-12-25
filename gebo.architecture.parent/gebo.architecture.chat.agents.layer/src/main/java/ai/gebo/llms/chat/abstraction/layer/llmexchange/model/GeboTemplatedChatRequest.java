/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.chat.abstraction.layer.llmexchange.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import ai.gebo.knlowledgebase.model.contents.UserUploadedContent;
import ai.gebo.llms.abstraction.layer.model.RequestContextType;
import ai.gebo.llms.chat.abstraction.layer.model.GeboRagRequestCustomConfig;
import lombok.Data;

/**
 * GeboTemplatedChatRequest is a generic class for managing chat requests with
 * type parameter RequestType representing the type of query. It provides
 * various configurations required for processing chat requests.
 * 
 * AI generated comments
 * 
 * type param RequestType The type of the query used in the chat request.
 */
@Data
public class GeboTemplatedChatRequest<RequestType> implements Serializable {

	/** Unique identifier for each chat request instance */
	private String id = UUID.randomUUID().toString();

	/** Code representing the user's chat context */
	private String userChatContextCode = null;

	/** Code representing the chat profile used for the request */
	private String chatProfileCode = null;

	/** Code representing the chat model being used */
	private String chatModelCode = null;

	/**
	 * Flag to determine whether responses should be streamed.
	 *
	 * <p>
	 * Wrapper, not primitive: the generated OpenAPI clients type this field
	 * untyped/nullable and serialize an unset value as an explicit JSON
	 * {@code null} - which a primitive {@code boolean} field rejects outright
	 * (Jackson: "Cannot map `null` into type `boolean`"), turning every request
	 * that doesn't set it into a 400 before this object is even built.
	 */
	private Boolean streamResponse = Boolean.FALSE;

	/** The chat query, parameterized by RequestType */
	private RequestType query = null;
	private RequestType rewrittenQuery = null;
	/** Custom configuration for RAG (Retrieval-Augmented Generation) requests */
	private GeboRagRequestCustomConfig customRagConfig = null;

	/** List of knowledge bases selected for the request */
	private List<String> choosedKnowledgeBases = null;
	private String chatPipelineProcessId = null;
	/**
	 * List of documents that are forcibly requested (knowledge-base document codes)
	 */
	private List<String> forcedRequestDocuments = new ArrayList<String>();

	/**
	 * Rich references of the documents the user wants to "chat with". Unlike
	 * {@link #forcedRequestDocuments} - which can only carry knowledge-base
	 * document codes - this list can also carry external search results: a
	 * {@link GResponseDocumentRef} whose {@code nestedSearchResult} is populated
	 * represents data retrieved from an external data source, which cannot be
	 * addressed by an internal document code. When present, this list is
	 * authoritative and {@link #forcedRequestDocuments} is used only as a fallback
	 * for older clients that don't populate it.
	 */
	private List<GResponseDocumentRef> forcedDocumentsRef = new ArrayList<GResponseDocumentRef>();

	private List<UserUploadedContent> userUploadedContents = new ArrayList<>();
	private List<String> deepSearchDataSources = null;
	private DeliverableIntent userIntent = DeliverableIntent.UNKNOWN;
	/**
	 * Whether the user asked to search, find, research, look up or verify something
	 * (in any language), or named the sources to use: the answer then has to rest
	 * on what the searches return. Set by the request understanding.
	 */
	private Boolean searchRequested = Boolean.FALSE;
	/**
	 * Whether the user asked to answer without searching (from memory, from the
	 * conversation): the answer is then neither held for a search nor checked
	 * against the documents read. Set by the request understanding.
	 */
	private Boolean searchForbidden = Boolean.FALSE;
	/**
	 * The English name of the language the user's message is written in (e.g.
	 * "English"), detected once when the request enters the pipelines; null when
	 * not detected. The prompts name it as the answer's language.
	 */
	private String userLanguage = null;
	/**
	 * Where the run serving this request comes from: {@code CHAT} for a chat, else
	 * the caller's name ({@code HARNESS}, {@code A2A}, {@code MCP}...); null until
	 * the run says.
	 */
	private String runOrigin = null;
	/** Whether a person is waiting for the answer; null until the run says. */
	private Boolean attended = null;
	/**
	 * Whether the agents can ask in the conversation what they need a person for, or
	 * a human in the loop validates it because a service asked; null is
	 * {@link RequestContextType#CHAT}. Not the same as {@link #attended}: a chat
	 * that goes on while its user is away is still a chat.
	 */
	private RequestContextType requestContextType = null;
	/**
	 * The caller's own name of the conversation, when it has a dialogue of its own
	 * (see {@code ExternalSessionRef}): the system as it names itself and its key.
	 * With no conversation code, or one that names no conversation, the
	 * conversation opened by that key is used, and opened when there is none; the
	 * key is kept on it. Gebo's own code wins when it names a conversation.
	 */
	private String externalSystem = null;
	private String externalSessionKey = null;
	private NetworkOfAgentsSuspendedStateReaction networkOfAgentsSuspendedStateReaction = null;

	public static <RequestType> RequestType actualQuery(GeboTemplatedChatRequest<RequestType> request) {
		return request.getRewrittenQuery() != null ? request.getRewrittenQuery() : request.getQuery();
	}

}