package ai.gebo.llms.abstraction.layer.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;

import ai.gebo.architecture.ai.service.ToolsTokenBudget;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext.ChatRequestContextImpl.ChatRequestContextImplBuilder;
import ai.gebo.llms.abstraction.layer.services.ToolCallsListener;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

public interface IChatRequestContext {
	public static final String USER_QUESTION_PROMPT_PARAM = "question";
	public static final String CONSOLIDATED_HISTORY_PROMPT_PARAM = "consolidatedChatHistory";
	public static final String DOCUMENTS_PROMPT_PARAM = "documents";
	public static final String CONSOLIDATED_SUMMARY_PROMPT_PARAM = "consolidated";
	/**
	 * The prompts' placeholder naming the language the answer is written in (see
	 * {@link #getUserLanguage()}): every model call renders it, with
	 * {@link #USER_LANGUAGE_UNDETECTED} when the user's language was not detected.
	 */
	public static final String USER_LANGUAGE_PROMPT_PARAM = "userLanguage";
	/** What the prompts say of the answer's language when the user's one was not detected. */
	public static final String USER_LANGUAGE_UNDETECTED = "the language of the user's current request";

	public static interface IDocument {
		public String getId();

		public String getUrl();

		public String getTitle();

		public String getName();

		public String getContent();

		public Map<String, Object> getMetaData();

		public boolean isEmpty();

		public Document toDocument();
	}

	public String getRequestID();

	public String getSessionID();

	public String getConsolidatedHistory();

	public List<IChatSessionEntry> getInteractions();

	public List<Document> getDocuments();

	public String getActualUserRequest();

	public Map<String, Object> getToolsContext();

	public Map<String, Object> getPipelineInfos();

	public ToolCallsListener getToolCallListener();

	// Rules the user or the administrators set for the answers of this chat.
	public default List<String> getRulesToFollow() {
		return List.of();
	}

	/**
	 * The rules the run serving this request was started with by who started it,
	 * beside the conversation's: they are among {@link #getRulesToFollow()}, and
	 * they are what a suspension of the run keeps, since the request that respawns
	 * a suspended run carries the rules of its conversation only. None for a
	 * request of a chat.
	 */
	public default List<String> getRulesOfThisRun() {
		return List.of();
	}

	/**
	 * What the application the conversation belongs to wants every model of the
	 * conversation to know (the conversation's fixed context object): rendered by
	 * the renderer of its type and put in the context of every call. Null when the
	 * conversation has none.
	 */
	public default Object getFixedContextObject() {
		return null;
	}

	/**
	 * The files the tools of the conversation's earlier requests wrote, each at
	 * the request that last wrote it (by its index, 0 the first) - those of the
	 * requests summarized away too. The current request's are its tools
	 * context's keeper's ({@link ai.gebo.architecture.ai.files.IGConversationFilesKeeper}).
	 */
	public default List<ai.gebo.architecture.ai.files.GConversationFilesText.Entry> getEarlierWrittenFiles() {
		return List.of();
	}


	/**
	 * The files of the request that may go to the model as they are, besides its text:
	 * the pictures, PDF files and recordings of the conversation no content handler
	 * turned into text. They are candidates: each model call attaches the ones its
	 * model declares and its provider's integration carries, see
	 * {@link GModelMediaGuard}. None by default.
	 */
	public default List<IChatRequestMedia> getMedia() {
		return List.of();
	}

	/**
	 * This context without its media, for the calls that work on the request's text
	 * only - the router, the query rewriter, the image prompt writer - so that a
	 * picture is sent, and paid, once: to the model that answers.
	 */
	public default IChatRequestContext withoutMedia() {
		if (getMedia() == null || getMedia().isEmpty()) {
			return this;
		}
		return new ForwardingChatRequestContext(this) {
			@Override
			public List<IChatRequestMedia> getMedia() {
				return List.of();
			}
		};
	}
	/** The index of the request being answered in its conversation, 0 the first; -1 when not known. */
	public default int getCurrentRequestIndex() {
		return -1;
	}

	/**
	 * The English name of the language the user's message is written in (e.g.
	 * "English"), detected once for the request; null when not detected.
	 */
	public default String getUserLanguage() {
		return null;
	}

	/** The answer's language as the prompts name it: the user's one, or what says to deduce it. */
	public static String answerLanguage(IChatRequestContext context) {
		final String language = context != null ? context.getUserLanguage() : null;
		return language != null && !language.isBlank() ? language : USER_LANGUAGE_UNDETECTED;
	}

	/**
	 * What the call knows of the run it serves beside the request: where it comes
	 * from, whether somebody waits for it. Null when nothing is known.
	 */
	public default GChatRunInfo getRunInfo() {
		return null;
	}

	/**
	 * The environment of the run the request is served in - what the pipeline
	 * steps and the caller put there for the network of agents - for whoever
	 * fills a prompt from it. Empty when the run has none.
	 */
	public default Map<String, Object> getRunEnvironment() {
		return Map.of();
	}

	public default IChatRequestContext integrateWithDocuments(Object documents) {
		if (documents == null) {
			return this;
		} else if (documents instanceof String text) {
			if (text.trim().length() == 0) {
				return this;
			}
			List<Document> docs = getDocuments();
			if (docs == null)
				docs = new ArrayList<>();
			else
				docs = new ArrayList<>(docs);
			Document doc = new Document(UUID.randomUUID().toString(), text, new HashMap<>());
			docs.add(doc);
			return this.cloneWithNewDocumentsList(docs);
		} else if (documents instanceof Collection collection) {
			List<Document> docs = getDocuments();
			if (docs == null)
				docs = new ArrayList<>();
			else
				docs = new ArrayList<>(docs);
			for (Object intern : collection) {
				if (intern instanceof Document doc) {
					docs.add(doc);
				} else if (intern instanceof String text && text.trim().length() > 0) {
					Document doc = new Document(UUID.randomUUID().toString(), text, new HashMap<>());
					docs.add(doc);
				} else if (intern instanceof IDocument doc) {
					if (!doc.isEmpty()) {
						docs.add(doc.toDocument());
					}
				} else
					throw new RuntimeException(
							"Tye type: " + intern.getClass().getName() + " is not supported as document param");
			}
			return cloneWithNewDocumentsList(docs);
		} else if (documents instanceof Document doc) {
			List<Document> docs = getDocuments();
			if (docs == null)
				docs = new ArrayList<>();
			else
				docs = new ArrayList<>(docs);
			docs.add(doc);
			return cloneWithNewDocumentsList(docs);
		} else if (documents instanceof IDocument doc) {
			if (doc.isEmpty())
				return this;
			List<Document> docs = getDocuments();
			if (docs == null)
				docs = new ArrayList<>();
			else
				docs = new ArrayList<>(docs);
			docs.add(doc.toDocument());
			return cloneWithNewDocumentsList(docs);
		}
		throw new RuntimeException(
				"Tye type: " + documents.getClass().getName() + " is not supported as document param");
	}

	public default IChatRequestContext cloneWithNewDocumentsList(List<Document> docs) {
		final List<Document> sampledList = docs != null ? new ArrayList<>(docs) : new ArrayList<>();
		return new ForwardingChatRequestContext(this) {
			@Override
			public List<Document> getDocuments() {
				return sampledList;
			}
		};
	}

	public static IChatRequestContext of(String userQuery) {
		return ChatRequestContextImpl.builder().actualUserRequest(userQuery).build();
	}

	@AllArgsConstructor
	@Getter
	@Builder
	public static class ChatRequestContextImpl implements IChatRequestContext {
		private final String requestID;
		private final String actualUserRequest;
		private final String consolidatedHistory;
		private final String sessionID;
		private final List<IChatSessionEntry> interactions;
		private final List<Document> documents;
		private final Map<String, Object> toolsContext;
		private final Map<String, Object> pipelineInfos;
		private final ToolCallsListener toolCallListener;
		private final List<String> rulesToFollow;
		private final List<String> rulesOfThisRun;
		private final String userLanguage;
		private final GChatRunInfo runInfo;
		private final Map<String, Object> runEnvironment;
		private final Object fixedContextObject;

		@Override
		public Map<String, Object> getRunEnvironment() {
			return runEnvironment != null ? runEnvironment : Map.of();
		}

		@Override
		public List<String> getRulesOfThisRun() {
			return rulesOfThisRun != null ? rulesOfThisRun : List.of();
		}
	}

	public static ChatRequestContextImplBuilder builder() {
		return ChatRequestContextImpl.builder();
	}

	/**
	 * This same context, whose tool calls are recorded by the given listener: every other
	 * value is still read from this context, so nothing it carries is frozen.
	 */
	public default IChatRequestContext withToolCallListener(ToolCallsListener listener) {
		return new ForwardingChatRequestContext(this) {
			@Override
			public ToolCallsListener getToolCallListener() {
				return listener;
			}
		};
	}

	/**
	 * This same context, with more rules to follow after its own (a copy: this
	 * context's list is never changed); every other value is still read from this
	 * context. The context itself when nothing is added.
	 */
	public default IChatRequestContext withRulesToFollow(List<String> more) {
		if (more == null || more.isEmpty()) {
			return this;
		}
		final List<String> rules = new java.util.ArrayList<>(getRulesToFollow() != null ? getRulesToFollow() : List.of());
		rules.addAll(more);
		return new ForwardingChatRequestContext(this) {
			@Override
			public List<String> getRulesToFollow() {
				return rules;
			}
		};
	}

	/**
	 * This same context, serving a run started with these rules of its own: they
	 * are followed after the context's own rules, the ones already among them not
	 * twice, and they are told as the rules of the run
	 * ({@link #getRulesOfThisRun()}); every other value is still read from this
	 * context. The context itself when there is none.
	 */
	public default IChatRequestContext withRulesOfThisRun(List<String> rulesOfThisRun) {
		if (rulesOfThisRun == null || rulesOfThisRun.isEmpty()) {
			return this;
		}
		final List<String> ofTheRun = List.copyOf(rulesOfThisRun);
		final List<String> rules = new java.util.ArrayList<>(getRulesToFollow() != null ? getRulesToFollow() : List.of());
		for (String rule : ofTheRun) {
			if (!rules.contains(rule)) {
				rules.add(rule);
			}
		}
		return new ForwardingChatRequestContext(this) {
			@Override
			public List<String> getRulesToFollow() {
				return rules;
			}

			@Override
			public List<String> getRulesOfThisRun() {
				return ofTheRun;
			}
		};
	}

	/**
	 * This same context, its tools context also carrying the value under the key (a copy:
	 * this context's map is never changed); every other value is still read from this
	 * context.
	 */
	public default IChatRequestContext withToolsContextValue(String key, Object value) {
		return new ForwardingChatRequestContext(this) {
			@Override
			public Map<String, Object> getToolsContext() {
				final Map<String, Object> toolsContext = delegate.getToolsContext() != null
						? new HashMap<>(delegate.getToolsContext())
						: new HashMap<>();
				toolsContext.put(key, value);
				return toolsContext;
			}
		};
	}

	/** This same context, serving the given run: what it knows of it is this. */
	public default IChatRequestContext withRunInfo(GChatRunInfo runInfo) {
		return new ForwardingChatRequestContext(this) {
			@Override
			public GChatRunInfo getRunInfo() {
				return runInfo;
			}
		};
	}

	/**
	 * This same context, its model calls answering the given request in place of what
	 * the user wrote last.
	 */
	public default IChatRequestContext withActualUserRequest(String request) {
		return new ForwardingChatRequestContext(this) {
			@Override
			public String getActualUserRequest() {
				return request;
			}
		};
	}

	/** This same context, in the given run environment (not copied: the run's own map). */
	public default IChatRequestContext withRunEnvironment(Map<String, Object> environment) {
		return new ForwardingChatRequestContext(this) {
			@Override
			public Map<String, Object> getRunEnvironment() {
				return environment != null ? environment : Map.of();
			}
		};
	}

	/**
	 * This same context, its model calls leaving {@code tokens} to their tools' results
	 * (see {@link ToolsTokenBudget}); each model call caps it to the room its own
	 * context leaves.
	 */
	public default IChatRequestContext withToolsRoom(int tokens) {
		return withToolsContextValue(ToolsTokenBudget.TOOLS_CONTEXT_KEY, new ToolsTokenBudget(tokens));
	}

	/**
	 * This context for an agent: the agent's tool calls are recorded by its own listener,
	 * which forwards them to the listener of this context (the user request's one).
	 */
	public static IChatRequestContext forAgent(IChatRequestContext context, ToolCallsListener agentListener) {
		return context != null ? context.withToolCallListener(agentListener) : null;
	}
}
