/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.chat.abstraction.layer.services.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import org.springframework.beans.factory.ObjectProvider;
import java.util.function.Predicate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.content.Media;
import org.springframework.ai.document.Document;
import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import ai.gebo.architecture.ai.model.ContextContentRequired;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.LLMtInteractionContextThreadLocal;
import ai.gebo.architecture.ai.model.LLMtInteractionContextThreadLocal.CalledFunction;
import ai.gebo.architecture.ai.model.LLMtInteractionContextThreadLocal.KBContext;
import ai.gebo.architecture.ai.model.ToolCategoriesTree;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentsSet;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelChoice;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption;
import ai.gebo.llms.abstraction.layer.model.GChatAnswer;
import ai.gebo.llms.abstraction.layer.model.GChatAnswerChunk;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.services.ClientChatCallUtil;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel.ChatModelConfigOptions;
import ai.gebo.llms.abstraction.layer.services.IGTextToSpeechModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGTranscriptModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCallingManagerFactory;
import ai.gebo.llms.abstraction.layer.services.ToolCallsListener;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GResponseDocumentRef;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GThinkingEvent;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GToolCallProgress;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMChatRequestResources;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMGeneratedResource;
import ai.gebo.llms.chat.abstraction.layer.model.AgentToolsInfo;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.llms.chat.abstraction.layer.model.GeboChatUserInfo;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatAgentsToolsDescriber;
import ai.gebo.llms.chat.pipelines.service.IPipelineStepModelsService;
import ai.gebo.llms.chat.abstraction.layer.repository.LLMGeneratedResourceRepository;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatException;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatResponseParsingFixerServiceRepository;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatStorageAreaService;
import ai.gebo.llms.chat.abstraction.layer.services.IGGenericalChatService;
import ai.gebo.llms.deepsearch.service.impl.DeepSearchQuotations;
import ai.gebo.model.GUserMessage;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.ReactiveIdentityUtil;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * AI generated comments Provides an abstract implementation of chat services,
 * facilitating integration with different chat models.
 */
@AllArgsConstructor
public abstract class AbstractChatService implements IGGenericalChatService {
	private static final String CONVERSATION_SUMMARY_SO_FAR = "Conversation summary so far:";
	/** The caller a chat request names itself as to its model calls: {@code chat:<request id>}. */
	public static final String CHAT_CALLER_PREFIX = "chat:";
	protected final static ObjectMapper mapper = new ObjectMapper(); // JSON object mapper for
																		// serialization/deserialization
	protected final Logger LOGGER = LoggerFactory.getLogger(getClass()); // Logger for logging events
	final protected IGChatModelRuntimeConfigurationDao chatModelConfigurations; // DAO for fetching chat model
																				// configurations

	final protected IGToolCallbackSourceRepositoryPattern callbacksRepoPattern; // Repository pattern for tool callbacks
	final protected IGPersistentObjectManager persistenceManager; // Manager for handling persistence operations
	final protected IGPromptConfigDao promptsDao;
	final protected InteractionsContextService interactionsContext;
	final protected IGSecurityService securityService;
	final protected IGChatResponseParsingFixerServiceRepository fixerServiceRepository;
	final protected IGChatStorageAreaService chatStorageAreaService;
	final protected LLMGeneratedResourceRepository generatedResourceRepository;
	final protected IGKnowledgebaseVisibilityService knowledgeBaseSecurityService;
	final protected IGChatSessionLifeCycleService chatSessionLifecycleService;
	final protected IGTextToSpeechModelRuntimeConfigurationDao ttsModelsDao;
	final protected IGTranscriptModelRuntimeConfigurationDao transcriptModelsDao;
	final protected IGSecurityAuditLoggerService securityAuditLoggerService;
	/** The agents layer's view of the agentic chats' tools: absent without the agents. */
	final protected ObjectProvider<IGChatAgentsToolsDescriber> agentsToolsDescriber;
	/** Builds what the chat adds to every model call made for a request (see {@link #toolCallingOf}). */
	final protected GeboToolCallingManagerFactory toolCallingFactory;
	/** Tells the tools configured for the steps of a pipeline, which the users are shown. */
	final protected IPipelineStepModelsService stepModels;
	final static JTokkitTokenCountEstimator tokenCountEstimator = new JTokkitTokenCountEstimator();

	// The llmInvokeChat audit event of every model call is written by the usage
	// recorder (LLMUsageRecorder), on the Spring AI advisor and the recording model
	// every chat model carries: the agentic chats never pass through this service,
	// and logging here as well doubled the events of the classic chats.

	/**
	 * Retrieves chat model user information based on the provided model code: of the
	 * model that answers the chat (see {@link #answeringModel}), with no provider and no
	 * model when none is configured.
	 *
	 * @param modelCode Code of the model
	 * @return GeboChatUserInfo containing model user information
	 * @throws GeboChatException  if a chat-related exception occurs
	 * @throws LLMConfigException if a configuration error occurs
	 */
	@Override
	public GeboChatUserInfo getChatModelUserInfo(String modelCode, String pipelineCode)
			throws GeboChatException, LLMConfigException {
		IGConfigurableChatModel model = answeringModel(modelCode);
		GBaseChatModelConfig config = model != null ? (GBaseChatModelConfig) model.getConfig() : null;
		GBaseChatModelChoice choice = config != null ? (GBaseChatModelChoice) config.getChoosedModel() : null;

		List<ToolCategoriesTree> trees = pipelineCode != null ? pipelineToolsTree(pipelineCode) : List.of();
		GeboChatUserInfo infos = new GeboChatUserInfo(config != null ? config.getModelTypeCode() : null, choice,
				trees);
		infos.setAgentsTools(agentsTools(null));
		return infos;
	}

	/**
	 * The model that answers the messages of a chat opened with the model given: that one,
	 * or the default chat model once that one is deleted, as
	 * {@link IGChatSessionLifeCycleService#getSessionChatModel} chooses it for a request.
	 *
	 * @return null when the model is gone and no default chat model is configured
	 */
	protected IGConfigurableChatModel answeringModel(String modelCode) {
		IGConfigurableChatModel model = chatModelConfigurations.findByCode(modelCode);
		if (model == null) {
			model = chatModelConfigurations.defaultHandler();
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("answeringModel(...) the chat model:" + modelCode
						+ " is not configured any more, the default is used:" + (model != null ? model.getCode() : null));
			}
		}
		return model;
	}

	/** The tools the steps of a pipeline can call, as the users are shown them; null is the default pipeline. */
	protected List<ToolCategoriesTree> pipelineToolsTree(String pipelineCode) {
		return callbacksRepoPattern.getEnabledToolsTree(stepModels.pipelineFunctions(pipelineCode));
	}

	/**
	 * The agents, with their tools, of the network the chats are handed to: asked to
	 * the agents layer when it is there, null otherwise.
	 *
	 * @param profile the chat profile, null for a free chat
	 */
	protected List<AgentToolsInfo> agentsTools(GChatProfileConfiguration profile) {
		IGChatAgentsToolsDescriber describer = agentsToolsDescriber != null ? agentsToolsDescriber.getIfAvailable()
				: null;
		if (describer == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("agentsTools(...) no agents tools describer: the agents are not part of this build");
			}
			return null;
		}
		List<AgentToolsInfo> agents = describer.describeAgentsTools(profile);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("agentsTools(...) profile:" + (profile != null ? profile.getCode() : null) + " described "
					+ (agents != null ? agents.size() : 0) + " agent(s)");
		}
		return agents;
	}

	/**
	 * Converts the given query response object to a string, handling JSON
	 * processing exceptions.
	 *
	 * @param queryResponse Object to be converted
	 * @return String representation of the query response
	 */
	private String stringhify(Object queryResponse) {

		try {
			return queryResponse instanceof String ? (String) queryResponse : mapper.writeValueAsString(queryResponse);
		} catch (JacksonException e) {
			LOGGER.error("Exception stringhifying a queryResponse", e);
			return "";
		}
	}

	/**
	 * The quotations of an answer, checked against what the model is given to answer:
	 * the documents of the call (the prompt's documents parameter, the request's
	 * documents when the prompt takes them) and the results of the tools it calls.
	 */
	protected DeepSearchQuotations answerQuotations(GPromptTemplateConfig prompt, Map<String, Object> params,
			IChatRequestContext chatRequestContext) {
		final DeepSearchQuotations quotations = new DeepSearchQuotations();
		final List<Document> documents = new ArrayList<>();
		final Object given = params != null ? params.get(IChatRequestContext.DOCUMENTS_PROMPT_PARAM) : null;
		if (given instanceof AIDocumentsSet set) {
			documents.addAll(set.aiDocumentsList());
		} else if (given instanceof Collection<?> collection) {
			for (Object item : collection) {
				if (item instanceof Document document) {
					documents.add(document);
				}
			}
		}
		if (chatRequestContext != null && (prompt == null || prompt.getContextDocuments() == null
				|| prompt.getContextDocuments() == ContextContentRequired.REQUIRED)) {
			final List<Document> requestDocuments = chatRequestContext.getDocuments();
			if (requestDocuments != null) {
				documents.addAll(requestDocuments);
			}
		}
		quotations.addSources(documents);
		if (chatRequestContext != null) {
			quotations.addToolResults(chatRequestContext.getToolCallListener());
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Answer quotations checked against " + documents.size() + " document(s)"
					+ (chatRequestContext != null && chatRequestContext.getToolCallListener() != null
							? " and the tools' results"
							: ""));
		}
		return quotations;
	}

	/**
	 * Calls the chat client, processes the chat response, and updates the
	 * associated GeboChatResponse.
	 *
	 * @param configurableChatModel Configurable chat model
	 * @param prompt                Chat prompt
	 * @param context               Knowledge base context
	 * @param request               Request object
	 * @param response              Response object to update
	 * @param chatRequestContext    TODO
	 * @param showedDocuments       TODO
	 * @return Updated GeboChatResponse
	 * @throws LLMConfigException if a configuration error occurs
	 */
	protected GeboChatResponse callChatClient(IGConfigurableChatModel configurableChatModel,
			final GPromptTemplateConfig prompt, final KBContext context, final GeboChatRequest request,
			final GeboChatResponse response, IChatRequestContext chatRequestContext, AIDocumentsSet showedDocuments)
			throws LLMConfigException {
		return callChatClient(configurableChatModel, prompt, context, request, response, chatRequestContext,
				showedDocuments, null);
	}

	/**
	 * What the chat adds to every model call made for the request (see
	 * {@link GeboToolCalling}): the chat as the caller, the platform's loop limits, no
	 * listener - the request's recorder keeps recording the calls. Null when the
	 * factory is not there, which is the call as it always has been.
	 */
	protected GeboToolCalling toolCallingOf(GeboChatRequest request) {
		if (toolCallingFactory == null) {
			return null;
		}
		return toolCallingFactory.builder().caller(CHAT_CALLER_PREFIX + (request != null ? request.getId() : null))
				.build();
	}

	/**
	 * The same, with what the chat adds to the model call (see {@link #toolCallingOf});
	 * null for nothing, which is the call as it always has been.
	 */
	protected GeboChatResponse callChatClient(IGConfigurableChatModel configurableChatModel,
			final GPromptTemplateConfig prompt, final KBContext context, final GeboChatRequest request,
			final GeboChatResponse response, IChatRequestContext chatRequestContext, AIDocumentsSet showedDocuments,
			GeboToolCalling toolCalling) throws LLMConfigException {
		try {
			final DeepSearchQuotations quotations = answerQuotations(prompt, Map.of(), chatRequestContext);
			// the answer without its reasoning, every provider alike
			final GChatAnswer called = toolCalling != null
					? configurableChatModel.answer(prompt, Map.of(), chatRequestContext, toolCalling)
					: configurableChatModel.answer(prompt, Map.of(), chatRequestContext);
			final GChatAnswer answer = writtenAgainIfCut(called, configurableChatModel, prompt, Map.of(),
					chatRequestContext, response, toolCalling);
			// the quotations the standard way, checked against the answer's sources (best effort)
			response.setQueryResponse(quotations.render(answer.answer()));
			response.setThinkingOutputs(ClientChatCallUtil.thinkingSteps(answer.thinking()));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Answer with " + quotations.quotes().size() + " verified quotation(s)");
			}
			// the called functions are recorded into the response as the tools run (see
			// recordToolCalls(...))

			response.setDocumentsRef(showedDocuments != null ? GResponseDocumentRef.from(showedDocuments) : List.of());
			return response;
		} catch (RuntimeException | LLMConfigException e) {
			LOGGER.error("Error while calling the chat client", e);
			throw e;
		}
	}

	/**
	 * Streams chat response and finalizes the GUserChatContext update when
	 * finished.
	 *
	 * @param configurableChatModel Configurable chat model
	 * @param prompt                Chat prompt
	 * @param params                TODO
	 * @param context               Knowledge base context
	 * @param request               Request object
	 * @param response              Response object to update
	 * @param chatRequestContext    TODO
	 * @param showedDocuments       TODO
	 * @param docrefs               List of document references
	 * @param docs                  List of documents
	 * @return A Flux of GeboChatMessageEnvelope representing the streamed messages
	 * @throws LLMConfigException if a configuration error occurs
	 */
	protected Flux<GeboChatMessageEnvelope> streamChatClient(IGConfigurableChatModel configurableChatModel,
			final GPromptTemplateConfig prompt, Map<String, Object> params, final KBContext context,
			final GeboChatRequest request, final GeboChatResponse response, IChatRequestContext chatRequestContext,
			boolean chatHistoryConsolidation, int historySizeTarget, AIDocumentsSet showedDocuments)
			throws LLMConfigException {
		return streamChatClient(configurableChatModel, prompt, params, context, request, response, chatRequestContext,
				chatHistoryConsolidation, historySizeTarget, showedDocuments, null);
	}

	/**
	 * The same, with what the chat adds to the model call (see {@link #toolCallingOf});
	 * null for nothing, which is the call as it always has been.
	 */
	protected Flux<GeboChatMessageEnvelope> streamChatClient(IGConfigurableChatModel configurableChatModel,
			final GPromptTemplateConfig prompt, final Map<String, Object> params, final KBContext context,
			final GeboChatRequest request, final GeboChatResponse response, IChatRequestContext chatRequestContext,
			boolean chatHistoryConsolidation, int historySizeTarget, AIDocumentsSet showedDocuments,
			GeboToolCalling toolCalling) throws LLMConfigException {
		// the user of the request, as the model's stream samples it (see streamResponse)
		final ReactiveIdentityUtil runAs = ReactiveIdentityUtil.create();
		try {
			final DeepSearchQuotations quotations = answerQuotations(prompt, params, chatRequestContext);
			Flux<GChatAnswerChunk> res = toolCalling != null
					? configurableChatModel.streamAnswer(prompt, params, chatRequestContext, toolCalling)
					: configurableChatModel.streamAnswer(prompt, params, chatRequestContext);
			Flux<GeboChatMessageEnvelope> composed = composeFlux(res, context, request, response,
					chatRequestContext.getToolsContext(), chatHistoryConsolidation, historySizeTarget,
					configurableChatModel, showedDocuments, quotations,
					// the copy of the model is made as the user (its tools resolved for the user): the
					// stream's thread, where an answer turns out cut, carries no identity
					thinking -> runAs.doRunAsWithReturnAndException(() -> toolCalling != null
							? withThinking(configurableChatModel, thinking).streamAnswer(prompt, params,
									chatRequestContext, toolCalling)
							: withThinking(configurableChatModel, thinking).streamAnswer(prompt, params,
									chatRequestContext)));
			return composed;
		} catch (Throwable th) {
			LOGGER.error("Error while streaming chat respose", th);
			GUserMessage userMessage = GUserMessage.errorMessage("Error while streaming chat respose", th);
			return Flux.just(new GeboChatMessageEnvelope(userMessage))
					.concatWithValues(GeboChatMessageEnvelope.FINAL_MESSAGE);
		}

	}

	/**
	 * Composes a Flux of GeboChatMessageEnvelope from the streaming chat response.
	 *
	 * @param res                      Flux of chat responses
	 * @param context                  Knowledge base context
	 * @param request                  Request object
	 * @param response                 Response object to update
	 * @param userContext              User chat context to update
	 * @param toolsContext             Context for tools involved in chat
	 * @param chatHistoryConsolidation
	 * @param historySizeTarget
	 * @param configurableChatModel
	 * @param showedDocuments          TODO
	 * @param docrefs                  List of document references
	 * @return A Flux of GeboChatMessageEnvelope representing the whole stream
	 */
	protected Flux<GeboChatMessageEnvelope> composeFlux(Flux<GChatAnswerChunk> res, final KBContext context,
			final GeboChatRequest request, final GeboChatResponse response, final Map<String, Object> toolsContext,
			boolean chatHistoryConsolidation, int historySizeTarget, IGConfigurableChatModel configurableChatModel,
			AIDocumentsSet showedDocuments) {
		return composeFlux(res, context, request, response, toolsContext, chatHistoryConsolidation, historySizeTarget,
				configurableChatModel, showedDocuments, null);
	}

	/**
	 * The same, the answer's quotations given the standard way as it streams and as it is
	 * saved (see {@link DeepSearchQuotations}); as the model wrote them when
	 * {@code quotations} is null.
	 */
	protected Flux<GeboChatMessageEnvelope> composeFlux(Flux<GChatAnswerChunk> res, final KBContext context,
			final GeboChatRequest request, final GeboChatResponse response, final Map<String, Object> toolsContext,
			boolean chatHistoryConsolidation, int historySizeTarget, IGConfigurableChatModel configurableChatModel,
			AIDocumentsSet showedDocuments, final DeepSearchQuotations quotations) {
		return composeFlux(res, context, request, response, toolsContext, chatHistoryConsolidation, historySizeTarget,
				configurableChatModel, showedDocuments, quotations, null);
	}

	/** The same answer streamed again by the model asked for another thinking level. */
	@FunctionalInterface
	protected static interface AnswerRetry {
		Flux<GChatAnswerChunk> stream(ChatModelThinkingOption thinking) throws LLMConfigException;
	}

	/**
	 * The same, an answer cut because the model's generated tokens ran out written again
	 * once by {@code retry} with less reasoning when its reasoning took them (see
	 * {@link CutAnswer}); the user is warned the answer is incomplete otherwise, or when
	 * {@code retry} is null.
	 */
	protected Flux<GeboChatMessageEnvelope> composeFlux(Flux<GChatAnswerChunk> res, final KBContext context,
			final GeboChatRequest request, final GeboChatResponse response, final Map<String, Object> toolsContext,
			boolean chatHistoryConsolidation, int historySizeTarget, IGConfigurableChatModel configurableChatModel,
			AIDocumentsSet showedDocuments, final DeepSearchQuotations quotations, final AnswerRetry retry) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Beginning composeFlux(....)");
		}
		final List<GResponseDocumentRef> docrefs = showedDocuments != null ? GResponseDocumentRef.from(showedDocuments)
				: List.of();
		final StringBuffer buffer = new StringBuffer();
		// the quotations rendering of the answer, a new one when the answer is written again
		final AtomicReference<DeepSearchQuotations.Streaming> quoting = new AtomicReference<>(
				quotations != null ? quotations.streaming() : null);
		// why the model stopped writing, as the chunk ending the answer gave it
		final AtomicReference<String> finishReason = new AtomicReference<>();

		Mono<GeboChatMessageEnvelope> startFlux = Mono.fromSupplier(() -> {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Sending a GeboChatResponse opening content");
			}
			response.setDocumentsRef(docrefs);

			GeboChatMessageEnvelope<GeboChatResponse> startEnvelope = new GeboChatMessageEnvelope<GeboChatResponse>();
			startEnvelope.setContent(response);
			return startEnvelope;
		});

		// the reasoning the model writes before its answer, streamed to the user as it comes
		final ThinkingStream thinking = new ThinkingStream();
		// all the reasoning of the answer, saved with it
		final StringBuilder reasoning = new StringBuilder();
		// each chunk: the answer and the reasoning it adds, every provider alike
		final Function<GChatAnswerChunk, Flux<GeboChatMessageEnvelope>> chunkEnvelopes = chunk -> {
			final List<GeboChatMessageEnvelope> out = new ArrayList<>();
			// why the model stopped writing (stop, length...), on the chunk that ends it
			if (chunk.finishReason() != null) {
				finishReason.set(chunk.finishReason());
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Streamed answer finish reason: " + chunk.finishReason() + " after "
							+ buffer.length() + " character(s)");
				}
			}
			for (Media media : chunk.media()) {
				try {
					LLMGeneratedResource generatedResource = this.chatStorageAreaService.addMedia(media,
							request.getUserChatContextCode());
					response.getGeneratedResources().add(generatedResource);
				} catch (Throwable e) {
					LOGGER.error("Error receiving media", e);
				}
			}
			buffer.append(chunk.answer());
			reasoning.append(chunk.thinking());
			thinkingEvents(out, thinking.delta(chunk.thinking()));
			// the tool calls the model is writing: the pieces of their arguments, then each
			// call complete (a chunk carrying only these adds no answer envelope)
			for (GChatAnswerChunk.ToolCallProgress toolCall : chunk.toolCalls()) {
				out.add(new GeboChatMessageEnvelope<GToolCallProgress>(GToolCallProgress.of(toolCall)));
			}
			if (!chunk.answer().isBlank()) {
				// the answer starts: the reasoning ended
				thinkingEvents(out, thinking.complete());
			}
			// a quotation still open is held until it closes
			final DeepSearchQuotations.Streaming quotingNow = quoting.get();
			out.add(new GeboChatMessageEnvelope<String>(
					quotingNow != null ? quotingNow.next(chunk.answer()) : chunk.answer()));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Sending a String content:" + chunk.answer());
			}
			return Flux.fromIterable(out);
		};
		final Function<Throwable, Flux<GeboChatMessageEnvelope>> streamError = exc -> {
			final String msg = "Error while streaming chat respose";
			LOGGER.error(msg, exc);
			GeboChatMessageEnvelope<GUserMessage> exceptionEnvelope = new GeboChatMessageEnvelope<GUserMessage>();
			GUserMessage userMessage = GUserMessage.errorMessage(msg, exc);
			exceptionEnvelope.setContent(userMessage);
			return Flux.just(exceptionEnvelope);
		};
		final Predicate<GeboChatMessageEnvelope> sent = x -> {
			if (x.getContentObjectType() == null || x.getContent() == null) {
				return false;
			}
			// a piece of the answer made only of line ends is part of it (paragraphs, headings,
			// tables): only an empty one is dropped
			return x.getContent() instanceof String text ? !text.isEmpty()
					: x.getContent().toString().trim().length() > 0;
		};
		Flux<GeboChatMessageEnvelope> bodyFlux = res.concatMap(chunkEnvelopes).onErrorResume(streamError).filter(sent);
		// an answer cut because the model's generated tokens ran out: written again once with
		// less reasoning when its reasoning took them, the user warned otherwise
		final ChatModelThinkingOption lowerThinking = retry != null
				&& configurableChatModel.getConfig() instanceof GBaseChatModelConfig modelConfig
						? CutAnswer.lower(modelConfig.getThinking())
						: null;
		Flux<GeboChatMessageEnvelope> cutFlux = Flux.defer(() -> {
			if (!CutAnswer.isCut(finishReason.get())) {
				return Flux.<GeboChatMessageEnvelope>empty();
			}
			final long reasoningChars = thinking.writtenChars();
			final long answerChars = ClientChatCallUtil.removeThinking(buffer.toString()).length();
			if (lowerThinking == null || !CutAnswer.reasoningTookTheBudget(reasoningChars, answerChars)) {
				return cutWarning(response, finishReason.get(), reasoningChars, answerChars);
			}
			final Flux<GChatAnswerChunk> again;
			try {
				again = retry.stream(lowerThinking);
			} catch (LLMConfigException | RuntimeException e) {
				LOGGER.error("Cannot write the cut answer again with thinking " + lowerThinking, e);
				return cutWarning(response, finishReason.get(), reasoningChars, answerChars);
			}
			LOGGER.warn("Streamed answer cut (finish reason " + finishReason.get() + ") after " + answerChars
					+ " answer and " + reasoningChars + " reasoning character(s): written again with thinking "
					+ lowerThinking);
			final List<GeboChatMessageEnvelope> out = new ArrayList<>();
			thinkingEvents(out, thinking.complete());
			final GUserMessage note = CutAnswer.writtenAgainNote();
			response.getBackendMessages().add(note);
			out.add(new GeboChatMessageEnvelope<GUserMessage>(note));
			out.add(new GeboChatMessageEnvelope<String>(ANSWER_WRITTEN_AGAIN_SEPARATOR));
			// the answer saved is the one written again, with its reasoning
			buffer.setLength(0);
			reasoning.setLength(0);
			quoting.set(quotations != null ? quotations.streaming() : null);
			finishReason.set(null);
			final long reasoningBefore = thinking.writtenChars();
			return Flux.fromIterable(out)
					.concatWith(again.concatMap(chunkEnvelopes).onErrorResume(streamError).filter(sent))
					.concatWith(Flux.defer(() -> CutAnswer.isCut(finishReason.get())
							? cutWarning(response, finishReason.get(), thinking.writtenChars() - reasoningBefore,
									ClientChatCallUtil.removeThinking(buffer.toString()).length())
							: Flux.<GeboChatMessageEnvelope>empty()));
		});
		// a reasoning the answer never came after (the model was cut while reasoning) ends here
		Flux<GeboChatMessageEnvelope> thinkingEndFlux = Flux.defer(() -> {
			final List<GeboChatMessageEnvelope> out = new ArrayList<>();
			thinkingEvents(out, thinking.complete());
			return Flux.fromIterable(out);
		});
		// what the quotations rendering still holds once the answer ended
		Mono<GeboChatMessageEnvelope> heldFlux = Mono.fromSupplier(() -> {
			final DeepSearchQuotations.Streaming quotingNow = quoting.get();
			final String held = quotingNow != null ? quotingNow.rest() : "";
			if (held.isEmpty()) {
				return null;
			}
			GeboChatMessageEnvelope<String> envelope = new GeboChatMessageEnvelope<String>();
			envelope.setContent(held);
			return envelope;
		});
		Mono<GeboChatMessageEnvelope> trailingFlux = Mono.fromSupplier(() -> {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Sending a GeboChatResponse trailing content with lastMessage: true");
			}
			String responseText = buffer.toString();
			response.setThinkingOutputs(ClientChatCallUtil.thinkingSteps(reasoning.toString()));
			if (quotations != null) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Streamed answer with " + quotations.quotes().size() + " verified quotation(s)");
				}
				// saved as it was streamed: the quotations the standard way
				response.setQueryResponse(quotations.render(ClientChatCallUtil.removeThinking(responseText)));
			} else {
				response.setQueryResponse(ClientChatCallUtil.removeThinking(responseText));
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Streamed response carries " + response.getCalledFunctions().size()
						+ " recorded called function(s)");
			}
			response.setDocumentsRef(docrefs);
			GeboChatMessageEnvelope<GeboChatResponse> finalEnvelope = new GeboChatMessageEnvelope<GeboChatResponse>();
			finalEnvelope.setContent(response); // Use the accumulated text
			finalEnvelope.setLastMessage(true);
			// the request is not ended here: whoever streams it (the pipelines executor, or
			// the direct streamChat(request) entry points) ends it as this message passes
			LLMtInteractionContextThreadLocal.Context.remove();
			return finalEnvelope;
		});
		Flux<GeboChatMessageEnvelope> responseFlux = startFlux.concatWith(bodyFlux).concatWith(cutFlux)
				.concatWith(thinkingEndFlux)
				.concatWith(heldFlux)
				.concatWith(trailingFlux)
				.concatWithValues(GeboChatMessageEnvelope.FINAL_MESSAGE);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End composeFlux(....)");
		}
		return responseFlux;
	}

	/** What parts, while it streams, the cut answer from the one written again. */
	static final String ANSWER_WRITTEN_AGAIN_SEPARATOR = CutAnswer.SEPARATOR;

	/** The user warned that the streamed answer was cut. */
	private Flux<GeboChatMessageEnvelope> cutWarning(GeboChatResponse response, String finishReason,
			long reasoningChars, long answerChars) {
		LOGGER.warn("Streamed answer cut (finish reason " + finishReason + ") after " + answerChars + " answer and "
				+ reasoningChars + " reasoning character(s): the user is warned it is incomplete");
		final GUserMessage warning = CutAnswer.incompleteWarning();
		response.getBackendMessages().add(warning);
		return Flux.just(new GeboChatMessageEnvelope<GUserMessage>(warning));
	}

	/**
	 * A copy of the model asked for another thinking level: the same code, so its use is
	 * recorded on the model, and the same tools (a copy given none has none).
	 */
	protected IGConfigurableChatModel withThinking(IGConfigurableChatModel model, ChatModelThinkingOption thinking)
			throws LLMConfigException {
		final List<String> functions = model.getToolNames();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("withThinking(...) model " + model.getCode() + " with thinking " + thinking + " and "
					+ (functions != null ? functions.size() : 0) + " tool(s)");
		}
		return model.cloneWithOptions("", new ChatModelConfigOptions(null, null, thinking, functions));
	}

	/**
	 * A called answer cut because the model's generated tokens ran out: asked again once
	 * with less reasoning when its reasoning took them (the user never saw the cut one),
	 * the user warned it is incomplete otherwise.
	 */
	private GChatAnswer writtenAgainIfCut(GChatAnswer answer, IGConfigurableChatModel model,
			GPromptTemplateConfig prompt, Map<String, Object> params, IChatRequestContext chatRequestContext,
			GeboChatResponse response, GeboToolCalling toolCalling) throws LLMConfigException {
		final String finish = answer.finishReason();
		if (!CutAnswer.isCut(finish)) {
			return answer;
		}
		final long answerChars = answer.answer().length();
		final long reasoningChars = answer.thinking().length();
		final ChatModelThinkingOption lower = model.getConfig() instanceof GBaseChatModelConfig modelConfig
				? CutAnswer.lower(modelConfig.getThinking())
				: null;
		if (lower == null || !CutAnswer.reasoningTookTheBudget(reasoningChars, answerChars)) {
			LOGGER.warn("Answer cut (finish reason " + finish + ") after " + answerChars + " answer and "
					+ reasoningChars + " reasoning character(s): the user is warned it is incomplete");
			response.getBackendMessages().add(CutAnswer.incompleteWarning());
			return answer;
		}
		LOGGER.warn("Answer cut (finish reason " + finish + ") after " + answerChars + " answer and "
				+ reasoningChars + " reasoning character(s): asked again with thinking " + lower);
		final GChatAnswer again;
		try {
			again = toolCalling != null
					? withThinking(model, lower).answer(prompt, params, chatRequestContext, toolCalling)
					: withThinking(model, lower).answer(prompt, params, chatRequestContext);
		} catch (LLMConfigException | RuntimeException e) {
			LOGGER.error("Cannot ask the cut answer again with thinking " + lower, e);
			response.getBackendMessages().add(CutAnswer.incompleteWarning());
			return answer;
		}
		if (again == null || again.source() == null || again.source().getResult() == null) {
			response.getBackendMessages().add(CutAnswer.incompleteWarning());
			return answer;
		}
		if (CutAnswer.isCut(again.finishReason())) {
			LOGGER.warn("Answer asked again with thinking " + lower + " cut again: the user is warned it is incomplete");
			response.getBackendMessages().add(CutAnswer.incompleteWarning());
		}
		return again;
	}

	/** The reasoning events as envelopes, added to the ones a chunk gives. */
	private static void thinkingEvents(List<GeboChatMessageEnvelope> out, List<GThinkingEvent> events) {
		for (GThinkingEvent event : events) {
			out.add(new GeboChatMessageEnvelope<GThinkingEvent>(event));
		}
	}

	/**
	 * Makes the tools called while answering the request recorded into the response
	 * (its called functions, filled as the tools run). Within a chat pipeline the
	 * executor already owns the request recorder; a direct model chat has none, so the
	 * response being built here gets its own.
	 */
	protected void recordToolCalls(LLMChatRequestResources requestResources, GeboChatResponse response) {
		if (requestResources == null || response == null || requestResources.getToolCallsListener() != null) {
			return;
		}
		requestResources.setToolCallsListener(ToolCallsListener.appendingTo(response.getCalledFunctions()));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Recording the tool calls of a direct chat request into its response");
		}
	}

	public List<GKnowledgeBase> getVisibleKnowledgeBases() {

		return this.knowledgeBaseSecurityService.allVisibleKnowledgebases();
	}

	@Override
	public GeboChatResponse chat(GPromptTemplateConfig overriddenPrompt, LLMChatRequestResources requestResources,
			GeboChatResponse response, IGConfigurableChatModel chatModel) throws GeboChatException, LLMConfigException {
		KBContext kbcontext = new KBContext();
		LLMtInteractionContextThreadLocal.Context.set(kbcontext);
		recordToolCalls(requestResources, response);

		return callChatClient(chatModel, overriddenPrompt, kbcontext, requestResources.getCurrentRequest(), response,
				requestResources.createChatRequestContext(), null, toolCallingOf(requestResources.getCurrentRequest()));
	}

	@Override
	public Flux<GeboChatMessageEnvelope> streamChat(GPromptTemplateConfig overriddenPrompt, Map<String, Object> params,
			LLMChatRequestResources requestResources, GeboChatResponse response, IGConfigurableChatModel chatModel)
			throws GeboChatException, LLMConfigException {
		KBContext kbcontext = new KBContext();
		LLMtInteractionContextThreadLocal.Context.set(kbcontext);
		recordToolCalls(requestResources, response);
		int tokensLength = requestResources.getTokensSize();
		final int contextWindow = chatModel.getContextLength();
		boolean shrink = tokensLength > contextWindow / 2;
		int targetSize = shrink ? contextWindow / 3 : 0;

		AIDocumentsSet allDocuments = requestResources.allDocuments();
		return streamChatClient(chatModel, overriddenPrompt, params, kbcontext, requestResources.getCurrentRequest(),
				response, requestResources.createChatRequestContext(), shrink, targetSize, allDocuments,
				toolCallingOf(requestResources.getCurrentRequest()));
	}
}