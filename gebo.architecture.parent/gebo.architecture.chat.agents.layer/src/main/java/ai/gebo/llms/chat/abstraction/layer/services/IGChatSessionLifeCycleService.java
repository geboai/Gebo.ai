package ai.gebo.llms.chat.abstraction.layer.services;

import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentsSet;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GResponseDocumentRef;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMChatRequestResources;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMGeneratedResource;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMRequestGenerationPolicy;
import ai.gebo.knlowledgebase.model.contents.UserUploadedContent;
import ai.gebo.llms.chat.abstraction.layer.model.GUserChatInfo;
import ai.gebo.llms.chat.abstraction.layer.session.model.GChatSessionOpeningOptions;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.abstraction.layer.session.model.MinimalChatContext;

/******************************************************************************************************
 * Mantains the 2 session levels transparently letting adding resources in the
 * chat requests/session transparently always returned an updated and trimmed to
 * tokensBudgetSize LLMChatRequestResources directly usable for llms call. At
 * the beginning of a chat user context life the chat session is created, in the
 * chat interaction user request, resources are added/removed, the assistant
 * response is registered, and once chatRequestCompleted is called the service
 * will choose if generate or update the shrinked session state. A shrinked
 * session state is managed only when the target tokensBudget is reached in a
 * call to chatRequestCompleted, untill that moment adding resources reaching
 * the tokensBudget causes only the returned LLMChatRequestResources to discard
 * oldest references (even if is created from the full or the shrinked session
 * state.
 */
public interface IGChatSessionLifeCycleService {

	public boolean isSessionExisting(GeboChatRequest request);

	public GeboChatResponse createEmptyResponse(GeboChatRequest request) throws GeboChatSessionLifecycleException;

	public void ensureChatSessionExists(GeboChatRequest request)
			throws GeboChatSessionLifecycleException, GeboPersistenceException;

	/**
	 * The same, for a run from outside a chat: the conversation is opened as the
	 * options say when the request names none, and shared with whom they name when
	 * it names an existing one (see {@link GChatSessionOpeningOptions}).
	 */
	public void ensureChatSessionExists(GeboChatRequest request, GChatSessionOpeningOptions options)
			throws GeboChatSessionLifecycleException, GeboPersistenceException;

	public void createChatSession(GeboChatRequest request)
			throws GeboChatSessionLifecycleException, GeboPersistenceException;

	/** Creates the conversation of a run from outside a chat, as the options say. */
	public void createChatSession(GeboChatRequest request, GChatSessionOpeningOptions options)
			throws GeboChatSessionLifecycleException, GeboPersistenceException;

	public void removeChatSession(String code) throws GeboChatSessionLifecycleException;

	/**
	 * Grants the conversation to more people and groups, beside its owner and
	 * whoever it is granted to already. This is for a run that happens as several
	 * identities over time (the account a harness runs as, the person who woke it,
	 * an administrator trying it again), each of which must find the conversation
	 * granted when its turn comes: it is <b>not</b> checked against the current
	 * user, so it is for runners, never for a controller.
	 */
	public void shareChatSession(String code, List<String> users, List<String> groups)
			throws GeboChatSessionLifecycleException;

	/**
	 * Drops the transient conversations opened before the given moment, whose run
	 * never came back to drop them (see {@link GUserChatSession#getTransientRun()}),
	 * with their states and stored contents.
	 *
	 * @return how many were dropped
	 */
	public int dropTransientChatSessionsOpenedBefore(Date before);

	public LLMChatRequestResources startRequest(GeboChatRequest request, IGConfigurableChatModel targetChatModel,
			LLMRequestGenerationPolicy policy) throws GeboChatSessionLifecycleException, IOException;

	public void updateRequest(GeboChatRequest request) throws GeboChatSessionLifecycleException, IOException;

	public LLMChatRequestResources addUploadedDocument(GeboChatRequest request, UserUploadedContent content,
			IGConfigurableChatModel targetChatModel, LLMRequestGenerationPolicy policy)
			throws GeboChatSessionLifecycleException, IOException;

	public LLMChatRequestResources removeUploadedDocument(GeboChatRequest request, UserUploadedContent content,
			IGConfigurableChatModel targetChatModel, LLMRequestGenerationPolicy policy)
			throws GeboChatSessionLifecycleException;

	public LLMChatRequestResources addChatWithDocument(GeboChatRequest request, GDocumentReference reference,
			IGConfigurableChatModel targetChatModel, LLMRequestGenerationPolicy policy)
			throws GeboChatSessionLifecycleException;

	public LLMChatRequestResources removeChatWithDocument(GeboChatRequest request, GDocumentReference reference,
			IGConfigurableChatModel targetChatModel, LLMRequestGenerationPolicy policy)
			throws GeboChatSessionLifecycleException;

	public LLMChatRequestResources addRetrievedDocuments(GeboChatRequest request, AIDocumentsSet retrieved,
			IGConfigurableChatModel targetChatModel, LLMRequestGenerationPolicy policy)
			throws GeboChatSessionLifecycleException;

	public LLMChatRequestResources removeRetrievedDocuments(GeboChatRequest request, AIDocumentsSet retrieved,
			IGConfigurableChatModel targetChatModel, LLMRequestGenerationPolicy policy)
			throws GeboChatSessionLifecycleException;

	public LLMChatRequestResources addLLMGenerated(GeboChatRequest request, LLMGeneratedResource resource,
			IGConfigurableChatModel targetChatModel, LLMRequestGenerationPolicy policy)
			throws GeboChatSessionLifecycleException;

	public void endRequest(GeboChatRequest request, GeboChatResponse response) throws GeboChatSessionLifecycleException;

	// Called when a request's processing is over, however it ended: it no longer blocks new requests
	// of its chat, and is forgotten shortly after unless endRequest saves it first.
	public void releaseRequest(GeboChatRequest request);

	/**
	 * Resolves knowledge-base document codes into the rich {@link GResponseDocumentRef}
	 * incarnation used by the chat request's {@code forcedDocumentsRef}. This lets the
	 * UI keep its document pickers working purely with codes while the chat control
	 * converts them to the ref type at submit time (external search results, which
	 * cannot be addressed by a code, are carried whole by the client instead).
	 */
	public List<GResponseDocumentRef> resolveResponseDocumentRefs(List<String> codes);

	/**
	 * The chat profile of the request's chat session.
	 *
	 * @return the profile, null for a chat without one (a free chat)
	 */
	public GChatProfileConfiguration getSessionChatProfile(GeboChatRequest request)
			throws GeboChatSessionLifecycleException;

	public List<GKnowledgeBase> getSessionAvailableKnowledgeBases(GeboChatRequest request)
			throws GeboChatSessionLifecycleException;

	/**
	 * The language the user explicitly asked the answers of the request's chat in,
	 * null when none.
	 */
	public default String getUserRequiredLanguage(GeboChatRequest request)
			throws GeboChatSessionLifecycleException {
		return null;
	}

	/** Keeps on the request's chat the language the user explicitly asked its answers in. */
	public default void setUserRequiredLanguage(GeboChatRequest request, String language)
			throws GeboChatSessionLifecycleException {
	}

	/**
	 * The language the request's chat is held in: set by the first trusted detection of
	 * a user's message, null when none was detected yet.
	 */
	public default String getChatLanguage(GeboChatRequest request) throws GeboChatSessionLifecycleException {
		return null;
	}

	/** Keeps on the request's chat the language it is held in. */
	public default void setChatLanguage(GeboChatRequest request, String language)
			throws GeboChatSessionLifecycleException {
	}

	public IGConfigurableChatModel getSessionChatModel(GeboChatRequest request)
			throws GeboChatSessionLifecycleException;

	public void chatRequestCompleted(GeboChatRequest request, IGConfigurableChatModel targetChatModel)
			throws GeboChatSessionLifecycleException, LLMConfigException, IOException;

	public default GUserChatInfo createCleanChatByModel(IGConfigurableChatModel chatModel)
			throws GeboPersistenceException {
		return createCleanChatByModel(chatModel, null);
	}

	/**
	 * Creates a clean model-based chat (no chat profile, no RAG), optionally pinning
	 * the chat pipeline the session runs through. A {@code null} pipelineCode uses the
	 * default pipeline; a non-null value (e.g. {@code "open-chat"}) is persisted on the
	 * session so it reopens through that pipeline. This is the path a pipeline-only
	 * chat takes: it needs only a model, not a chat profile (profiles are for RAG).
	 */
	public default GUserChatInfo createCleanChatByModel(IGConfigurableChatModel chatModel, String pipelineCode)
			throws GeboPersistenceException {
		return createCleanChatByModel(chatModel, null, pipelineCode);
	}

	/**
	 * The same, opening the chat in an external context: a chat with a context code is
	 * listed by that context only, never among the user's own chats.
	 */
	public GUserChatInfo createCleanChatByModel(IGConfigurableChatModel chatModel, String contextCode,
			String pipelineCode) throws GeboPersistenceException;

	public default GUserChatInfo createCleanChatByChatProfileCode(String chatProfileCode)
			throws GeboPersistenceException {
		return createCleanChatByChatProfileCode(chatProfileCode, null);
	}

	/**
	 * Creates a clean chat for the given chat profile, bound to the given external
	 * context code (e.g. the office document the chat assists). A {@code null}
	 * contextCode creates an unbound chat, as the single-argument overload does.
	 */
	public default GUserChatInfo createCleanChatByChatProfileCode(String chatProfileCode, String contextCode)
			throws GeboPersistenceException {
		return createCleanChatByChatProfileCode(chatProfileCode, contextCode, null);
	}

	/**
	 * Creates a clean chat for the given chat profile, additionally pinning the chat
	 * pipeline the session runs through. A {@code null} pipelineCode uses the default
	 * pipeline (identical to the two-argument overload); a non-null value (e.g.
	 * {@code "open-chat"}) is persisted on the session so it reopens through that
	 * pipeline.
	 */
	public GUserChatInfo createCleanChatByChatProfileCode(String chatProfileCode, String contextCode,
			String pipelineCode) throws GeboPersistenceException;

	public default GUserChatInfo createCleanChatByModelCode(String modelCode) throws GeboPersistenceException {
		return createCleanChatByModelCode(modelCode, null);
	}

	/**
	 * Creates a clean model-based chat by model code, optionally pinning the chat
	 * pipeline (e.g. {@code "open-chat"}) the session reopens through. No chat profile
	 * is involved.
	 */
	public GUserChatInfo createCleanChatByModelCode(String modelCode, String pipelineCode)
			throws GeboPersistenceException;

	/**
	 * Creates a clean model-based chat on the system default chat model, pinned to the
	 * given pipeline (e.g. {@code "open-chat"}). Used by pipeline-only chats where the
	 * user does not pick a model: the open-chat network of agents runs on the default
	 * chat model anyway, so the session simply adopts it.
	 */
	public GUserChatInfo createCleanChatByDefaultModel(String pipelineCode) throws GeboPersistenceException;

	public GUserChatInfo suggestChatDescription(String id) throws GeboChatSessionLifecycleException;

	public MinimalChatContext getMinimalChatContext(GeboChatRequest request, int tokensBudget)
			throws GeboChatSessionLifecycleException;

	public void persist(GeboChatRequest request) throws GeboChatSessionLifecycleException;

	public List<IGConfigurableEmbeddingModel> getSessionEmbeddingModels(GeboChatRequest request)
			throws GeboChatSessionLifecycleException;

	/**
	 * Sets, or with null takes away, the fixed context object of a chat
	 * ({@link ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession#getFixedContextObject()}):
	 * what every model of the chat is told at every request, rendered by the
	 * renderer of its type. Only this is written, so a request of the chat that is
	 * being served loses nothing; the requests that start afterwards carry the new
	 * value, the one being served keeps the value it started with.
	 * <p>
	 * Refused to who cannot write the chat.
	 */
	public void setFixedContextObject(String sessionCode, Object fixedContextObject)
			throws GeboChatSessionLifecycleException;

	/**
	 * Closes a chat
	 * ({@link ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession#getClosed()}):
	 * from then on it is read and nothing more is written in it, no request is
	 * served in it ({@link #ensureChatSessionExists} refuses one), and the chat
	 * shows it with nothing to write with. Closing a closed chat does nothing; a
	 * closed chat is not opened again. Only this is written, as for the fixed
	 * context object.
	 * <p>
	 * Refused to who cannot write the chat.
	 */
	public void closeChatSession(String sessionCode) throws GeboChatSessionLifecycleException;

	// New chat holding the history of sessionCode up to and including the exchange of requestId.
	public GUserChatInfo branchChatSession(String sessionCode, String requestId)
			throws GeboChatSessionLifecycleException, GeboPersistenceException;

	

}
