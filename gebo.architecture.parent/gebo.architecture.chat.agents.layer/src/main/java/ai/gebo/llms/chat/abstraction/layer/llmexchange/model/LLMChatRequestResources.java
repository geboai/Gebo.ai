package ai.gebo.llms.chat.abstraction.layer.llmexchange.model;

import ai.gebo.llms.abstraction.layer.model.IChatRequestMedia;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ai.gebo.architecture.ai.model.ITokensCountable;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentFragment;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentReferenceItem;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentsSet;
import ai.gebo.llms.abstraction.layer.model.GChatRunInfo;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.model.IChatSessionEntry;
import ai.gebo.llms.abstraction.layer.services.ToolCallsListener;
import ai.gebo.llms.chat.abstraction.layer.session.model.CSSConsolidatedChatHistory;
import ai.gebo.llms.chat.abstraction.layer.session.model.CSSSimplefiedInteraction;
import ai.gebo.llms.chat.abstraction.layer.session.model.CSSWrittenFile;
import ai.gebo.llms.chat.abstraction.layer.session.model.IChatSessionEntryDocuments;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class LLMChatRequestResources implements ITokensCountable {
	// documents that are inherently choosed to chat with from the user or in the
	// last not consolidated turns
	private AIDocumentsSet chatWithDocuments = null;
	// retrieved documents in the last request
	private AIDocumentsSet retrievedDocuments = null;
	// documents specifically uploaded from the user in the last not consolidated
	// turns
	private AIDocumentsSet uploadedDocuments = null;
	private AIDocumentsSet llmGeneratedDocuments = null;
	private CSSConsolidatedChatHistory chathistory = null;
	private GeboChatRequest currentRequest = null;
	private LLMRequestGenerationPolicy generationPolicy;
	/**
	 * The recorder of every tool called while answering the current request, handed to
	 * the model calls through the request contexts; set by the owner of the response
	 * (the pipeline executor), never persisted.
	 */
	@JsonIgnore
	private transient ToolCallsListener toolCallsListener = null;

	/**
	 * The keeper of the files the tools of the current request write: one for
	 * the whole request, handed to every tool through the request contexts;
	 * what it kept goes with the answer. Never persisted.
	 */
	@JsonIgnore
	private transient ai.gebo.architecture.ai.files.GConversationFilesKeeper conversationFilesKeeper = null;

	// Request id -> note appended to that answer in the history shown to the model.
	private Map<String, String> answerFeedbackNotes = new HashMap<String, String>();
	private List<String> rulesToFollow = new ArrayList<String>();
	/**
	 * The rules the run serving this request was started with, beside the
	 * conversation's: they are among {@link #rulesToFollow} too, and are told apart
	 * here for the suspension of the run to keep them (see
	 * {@link #followInThisRun(List)}).
	 */
	private List<String> rulesOfThisRun = new ArrayList<String>();
	/**
	 * The fixed context object of the conversation, as it was when the request
	 * started: given to every model call of the request; never persisted here.
	 */
	@JsonIgnore
	private transient Object fixedContextObject = null;
	// The codes of the knowledge bases of the chat (its chat profile's), given to the
	// tools of every model call of this request; computed per request, never persisted.
	@JsonIgnore
	private transient List<String> availableKnowledgeBaseCodes = null;
	/**
	 * The environment of the run serving this request - what the pipeline steps
	 * and the caller put there for the network of agents - set by whoever runs
	 * the network, read by whoever fills a prompt from it; never persisted.
	 */
	@JsonIgnore
	private transient Map<String, Object> runEnvironment = null;
	/**
	 * The files of the conversation that may go to the model as they are, see
	 * {@link IChatRequestContext#getMedia()}; set where the request's resources are
	 * assembled, never serialized.
	 */
	@JsonIgnore
	private transient List<IChatRequestMedia> media = null;

	public LLMChatRequestResources(AIDocumentsSet chatWithDocuments, AIDocumentsSet retrievedDocuments,
			AIDocumentsSet uploadedDocuments, AIDocumentsSet llmGeneratedDocuments,
			CSSConsolidatedChatHistory chathistory, GeboChatRequest currentRequest,
			LLMRequestGenerationPolicy generationPolicy) {
		this.chatWithDocuments = chatWithDocuments;
		this.retrievedDocuments = retrievedDocuments;
		this.uploadedDocuments = uploadedDocuments;
		this.llmGeneratedDocuments = llmGeneratedDocuments;
		this.chathistory = chathistory;
		this.currentRequest = currentRequest;
		this.generationPolicy = generationPolicy;
	}

	/**
	 * Takes the values the session lifecycle gives each request (the rules to follow,
	 * the feedback notes of the answers, the tool calls recorder, the knowledge bases of
	 * the chat) from the resources of the same request: for resources rebuilt from
	 * another set, which would otherwise lose them.
	 */
	public void copyRequestValuesFrom(LLMChatRequestResources request) {
		if (request == null) {
			return;
		}
		this.rulesToFollow = request.rulesToFollow != null ? new ArrayList<String>(request.rulesToFollow)
				: new ArrayList<String>();
		this.rulesOfThisRun = request.rulesOfThisRun != null ? new ArrayList<String>(request.rulesOfThisRun)
				: new ArrayList<String>();
		this.answerFeedbackNotes = request.answerFeedbackNotes != null
				? new HashMap<String, String>(request.answerFeedbackNotes)
				: new HashMap<String, String>();
		this.toolCallsListener = request.toolCallsListener;
		this.availableKnowledgeBaseCodes = request.availableKnowledgeBaseCodes;
		this.runEnvironment = request.runEnvironment;
		this.media = request.media;
		this.fixedContextObject = request.fixedContextObject;
	}

	@AllArgsConstructor
	static final class InteractionWrapper implements IChatSessionEntry, IChatSessionEntryDocuments {
		CSSSimplefiedInteraction interaction = null;
		String feedbackNote = null;

		@Override
		public String getUser() {

			final String user = interaction.getUser() != null ? interaction.getUser() : "";
			return interaction.getPutToTheUser() != null ? user + putToTheUserNote(interaction.getPutToTheUser())
					: user;
		}

		@Override
		public String getAssistant() {

			// the answer as the user read it: the documents it rested on are told apart (see
			// getDocumentsRef), and a note naming them an answer copied is not given again.
			// What a tool put to the user is told with the request: read as an answer of its
			// own, a model writes it again instead of calling the tool
			if (interaction.getPutToTheUser() != null && interaction.writtenByTheModel() == null) {
				return feedbackNote;
			}
			String assistant = interaction.getAssistant() != null
					? CSSSimplefiedInteraction.withoutDocumentsNotes(interaction.writtenByTheModel())
					: "";
			return feedbackNote != null ? assistant + feedbackNote : assistant;
		}

		private static String putToTheUserNote(String putToTheUser) {
			return "\n\n[Added by the platform, the user did not write it. After this message you called one of your"
					+ " tools, which stopped your work and put this to the user:\n" + putToTheUser
					+ "\nThe next message is what came after it.]";
		}

		@Override
		public List<GResponseDocumentRef> getDocumentsRef() {
			return interaction.getDocumentsRef() != null ? interaction.getDocumentsRef() : List.of();
		}

		@Override
		public List<String> getListedDocumentNames() {
			return interaction.getListedDocumentNames() != null ? interaction.getListedDocumentNames() : List.of();
		}
	}

	@Override
	public int getTokensSize() {
		int size = 0;
		size += ITokensCountable.tokensSize(llmGeneratedDocuments, chatWithDocuments, uploadedDocuments,
				retrievedDocuments, currentRequest);
		size += ITokensCountable.tokensSize(chathistory);
		return size;
	}

	/** The keeper of the files the tools of the current request write (see {@link #conversationFilesKeeper}). */
	@JsonIgnore
	public synchronized ai.gebo.architecture.ai.files.GConversationFilesKeeper getConversationFilesKeeper() {
		if (conversationFilesKeeper == null) {
			conversationFilesKeeper = new ai.gebo.architecture.ai.files.GConversationFilesKeeper();
		}
		return conversationFilesKeeper;
	}

	/**
	 * The files the tools of the earlier requests wrote, each at the last request
	 * that wrote it: the summarized requests' first, then those of the history.
	 */
	List<ai.gebo.architecture.ai.files.GConversationFilesText.Entry> earlierWrittenFiles() {
		final List<ai.gebo.architecture.ai.files.GConversationFilesText.Entry> entries = new ArrayList<>();
		if (chathistory == null) {
			return entries;
		}
		if (chathistory.getEarlierWrittenFiles() != null) {
			for (CSSWrittenFile written : chathistory.getEarlierWrittenFiles()) {
				if (written != null && written.getFile() != null) {
					entries.add(new ai.gebo.architecture.ai.files.GConversationFilesText.Entry(
							written.getInteractionIndex() != null ? written.getInteractionIndex() : 0,
							written.getFile()));
				}
			}
		}
		final List<CSSSimplefiedInteraction> latest = chathistory.getLatestEntries() != null
				? chathistory.getLatestEntries().getInteractions()
				: List.of();
		for (int position = 0; position < latest.size(); position++) {
			final CSSSimplefiedInteraction interaction = latest.get(position);
			if (interaction.getWrittenFiles() == null) {
				continue;
			}
			for (ai.gebo.architecture.ai.files.GConversationFile file : interaction.getWrittenFiles()) {
				if (file != null) {
					entries.add(new ai.gebo.architecture.ai.files.GConversationFilesText.Entry(
							interaction.getInteractionIndex() != null ? interaction.getInteractionIndex() : position,
							file));
				}
			}
		}
		return entries;
	}

	/** The index of the current request: the one after the last the history holds; 0 for the first. */
	int currentRequestIndex() {
		int next = 0;
		if (chathistory != null) {
			if (chathistory.getLastInteractionPointer() != null) {
				next = chathistory.getLastInteractionPointer();
			}
			final List<CSSSimplefiedInteraction> latest = chathistory.getLatestEntries() != null
					? chathistory.getLatestEntries().getInteractions()
					: List.of();
			for (int position = 0; position < latest.size(); position++) {
				final Integer index = latest.get(position).getInteractionIndex();
				next = Math.max(next, (index != null ? index : next + position) + 1);
			}
		}
		return next;
	}

	final class NestedChatRequestContext implements IChatRequestContext {
		@Override
		public List<ai.gebo.architecture.ai.files.GConversationFilesText.Entry> getEarlierWrittenFiles() {
			return earlierWrittenFiles();
		}

		@Override
		public int getCurrentRequestIndex() {
			return currentRequestIndex();
		}

		@Override
		public List<IChatRequestMedia> getMedia() {
			return media != null ? media : List.of();
		}

		@Override
		public String getRequestID() {

			return currentRequest != null ? currentRequest.getId() : "No current request";
		}

		@Override
		public String getSessionID() {

			return currentRequest != null ? currentRequest.getUserChatContextCode() : "No current context code";
		}

		@Override
		public String getConsolidatedHistory() {

			return chathistory != null && chathistory.getConsolidationText() != null
					? chathistory.getConsolidationText()
					: "";
		}
		@Override
		public ToolCallsListener getToolCallListener() {
			return toolCallsListener;
		}

		@Override
		public List<String> getRulesToFollow() {
			return rulesToFollow != null ? rulesToFollow : List.of();
		}

		@Override
		public List<String> getRulesOfThisRun() {
			return rulesOfThisRun != null ? rulesOfThisRun : List.of();
		}

		@Override
		public Object getFixedContextObject() {
			return fixedContextObject;
		}

		@Override
		public String getUserLanguage() {
			return currentRequest != null ? currentRequest.getUserLanguage() : null;
		}

		@Override
		public List<IChatSessionEntry> getInteractions() {
			List<IChatSessionEntry> entries = new ArrayList<IChatSessionEntry>();
			if (chathistory.getLatestEntries() != null) {
				for (CSSSimplefiedInteraction i : chathistory.getLatestEntries().getInteractions()) {
					String note = answerFeedbackNotes != null && i.getRequestId() != null
							? answerFeedbackNotes.get(i.getRequestId())
							: null;
					entries.add(new InteractionWrapper(i, note));
				}
			}
			return entries;
		}

		@Override
		public List<Document> getDocuments() {

			return allDocuments().aiDocumentsList();
		}

		@Override
		public String getActualUserRequest() {

			// No current request outside of a request, e.g. when the history is summarized in background.
			return currentRequest != null ? GeboChatRequest.actualQuery(currentRequest) : "";
		}

		@Override
		public Map<String, Object> getToolsContext() {
			// The request id lets the tools keep request-scoped state across their calls
			// (e.g. the search tools not returning twice the same content in one answer).
			Map<String, Object> toolsContext = new HashMap<String, Object>();
			if (currentRequest != null && currentRequest.getId() != null) {
				toolsContext.put(ToolCallbackDeclarationUtil.REQUEST_ID_CONTEXT_KEY, currentRequest.getId());
			}
			// the keeper of the files the request's tools write, the same for every tool of the request
			toolsContext.put(ai.gebo.architecture.ai.files.IGConversationFilesKeeper.TOOLS_CONTEXT_KEY,
					getConversationFilesKeeper());
			// the conversation, whose files locations the tools working on files reach
			if (currentRequest != null && currentRequest.getUserChatContextCode() != null) {
				toolsContext.put(ToolCallbackDeclarationUtil.CHAT_SESSION_CONTEXT_KEY,
						currentRequest.getUserChatContextCode());
			}
			// the knowledge bases the tools may search, browse and read: the chat's
			if (availableKnowledgeBaseCodes != null) {
				toolsContext.put(ToolCallbackDeclarationUtil.CHAT_KNOWLEDGE_BASES_CONTEXT_KEY,
						List.copyOf(availableKnowledgeBaseCodes));
			}
			// the tools calling a model of their own name the answer's language to it
			if (currentRequest != null && currentRequest.getUserLanguage() != null) {
				toolsContext.put(ToolCallbackDeclarationUtil.USER_LANGUAGE_CONTEXT_KEY, currentRequest.getUserLanguage());
			}
			return toolsContext;
		}

		@Override
		public GChatRunInfo getRunInfo() {
			return currentRequest != null && (currentRequest.getRunOrigin() != null || currentRequest.getAttended() != null
					|| currentRequest.getRequestContextType() != null)
							? GChatRunInfo.of(currentRequest.getRunOrigin(), currentRequest.getAttended(),
									currentRequest.getRequestContextType())
					: null;
		}

		@Override
		public Map<String, Object> getRunEnvironment() {
			return runEnvironment != null ? runEnvironment : Map.of();
		}

		@Override
		public Map<String, Object> getPipelineInfos() {
			Map<String, Object> pipelineInfos = new HashMap<>();
			if (currentRequest != null) {

				if (currentRequest.getChatPipelineProcessId() != null) {
					pipelineInfos.put("user-choosed-pipelineId", currentRequest.getChatPipelineProcessId());
				}
				if (currentRequest.getUserIntent() != null) {
					pipelineInfos.put("user-intent", currentRequest.getUserIntent().name());
				}

			}
			return pipelineInfos; 
		}
	}

	public IChatRequestContext createChatRequestContext() {
		return new NestedChatRequestContext();
	}

	/**
	 * The run serving this request follows these rules of its own, beside the ones
	 * the conversation and its profile carry: they are added to the rules to follow
	 * and told as the rules of the run, which a suspension of the run keeps.
	 *
	 * @return how many rules were given
	 */
	public int followInThisRun(List<String> rules) {
		if (rules == null || rules.isEmpty()) {
			return 0;
		}
		if (rulesToFollow == null) {
			rulesToFollow = new ArrayList<String>();
		}
		if (rulesOfThisRun == null) {
			rulesOfThisRun = new ArrayList<String>();
		}
		rulesToFollow.addAll(rules);
		rulesOfThisRun.addAll(rules);
		return rules.size();
	}

	public AIDocumentsSet allDocuments() {
		return AIDocumentsSet.join(chatWithDocuments, retrievedDocuments, uploadedDocuments, llmGeneratedDocuments);
	}

	public AIDocumentReferenceItem findAIDocumentReferenceByCode(String docId) {
		AIDocumentsSet allDocs = allDocuments();
		List<AIDocumentReferenceItem> optdoc = allDocs.getDocumentItems().stream()
				.filter(x -> x.getCode().equals(docId)).toList();
		Map<String, AIDocumentFragment> fragments = new HashMap<String, AIDocumentFragment>();

		optdoc.forEach(x -> {
			List<AIDocumentFragment> localFragments = x.getFragments();
			if (localFragments != null) {
				localFragments.forEach(y -> {
					fragments.put(y.getDocumentId(), y);
				});
			}
		});
		if (!optdoc.isEmpty()) {
			AIDocumentReferenceItem doc = optdoc.get(0);
			doc.setFragments(new ArrayList<AIDocumentFragment>(fragments.values()));
			doc.recalculateSize();
			doc.reorderFragmentsByPosition();
			return doc;
		}
		return null;
	}

	public void removeAIDocumentReferenceByCode(String docId) {
		AIDocumentsSet.removeAIDocumentReferenceByCode(docId, chatWithDocuments, retrievedDocuments, uploadedDocuments,
				llmGeneratedDocuments);
	}

}
