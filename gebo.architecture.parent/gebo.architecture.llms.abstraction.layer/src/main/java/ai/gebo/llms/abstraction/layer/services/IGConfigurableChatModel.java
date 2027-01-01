/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.abstraction.layer.services;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.resolution.ToolCallbackResolver;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.llms.abstraction.layer.model.GModelCarriedMediaTypes;
import ai.gebo.llms.abstraction.layer.model.GModelInputModality;
import ai.gebo.llms.abstraction.layer.model.GModelMediaGuard;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption;
import ai.gebo.llms.abstraction.layer.model.GChatAnswer;
import ai.gebo.llms.abstraction.layer.model.GChatAnswerChunk;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.security.services.ReactiveIdentityUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import reactor.core.publisher.Flux;

/**
 * Gebo.ai comment agent
 * 
 * Interface for a configurable chat model that defines the methods required for
 * configuring and interacting with chat models in the system.
 *
 * @param <ModelConfig> The type of the model configuration, extending
 *                      GBaseChatModelConfig.
 */
public interface IGConfigurableChatModel<ModelConfig extends GBaseChatModelConfig>
		extends IGConfigurableModel<ModelConfig, GChatModelType> {

	/**
	 * Gets the length of the context maintained by the chat model.
	 *
	 * @return The context length.
	 */
	public int getContextLength();

	/**
	 * Checks if the chat model supports function calls.
	 *
	 * @return True if supports functions, false otherwise.
	 */
	public default boolean isSupportsFunctionsCall() {
		return false;
	}

	/**
	 * Checks if the chat model supports structured output.
	 *
	 * @return True if supports structured output, false otherwise.
	 */
	/**
	 * What the model's configuration declares it accepts as input; text only when it
	 * declares nothing.
	 */
	public default List<GModelInputModality> getInputModalities() {
		final ModelConfig config = getConfig();
		return config != null && config.getInputModalities() != null && !config.getInputModalities().isEmpty()
				? config.getInputModalities()
				: List.of(GModelInputModality.TEXT);
	}

	/**
	 * What the provider's integration can deliver to this model besides text; nothing
	 * unless the provider states it.
	 */
	public default GModelCarriedMediaTypes getCarriedMediaTypes() {
		return GModelCarriedMediaTypes.none();
	}

	/**
	 * The MIME types of the files a request of this model may carry: what its
	 * configuration declares and its integration carries, see {@link GModelMediaGuard}.
	 */
	public default List<String> getEffectiveInputMimeTypes() {
		return GModelMediaGuard.effectiveMimeTypes(getInputModalities(), getCarriedMediaTypes());
	}

	/** Whether a file of this MIME type may be attached to a request of this model. */
	public default boolean acceptsMedia(String mimeType) {
		return GModelMediaGuard.sends(getInputModalities(), getCarriedMediaTypes(), mimeType);
	}

	public default boolean isSupportsStructuredOutput() {
		return false;
	}

	/*********************************************************************************
	 * Adaptes streaming response to specific infrastructure element calling
	 * requirement
	 * 
	 * @param promptTemplate
	 * @param params         TODO
	 * @param chatContext
	 * @return
	 * @throws LLMConfigException
	 * @deprecated the chunks as Spring AI gives them: read
	 *             {@link #streamAnswer(GPromptTemplateConfig, Map, IChatRequestContext)},
	 *             the answer and its reasoning every provider alike. To be removed.
	 */
	@Deprecated
	public Flux<ChatResponse> streamResponse(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext) throws LLMConfigException;

	/**
	 * The answer streamed without its reasoning: the pieces of answer text only, empty
	 * ones left out.
	 */
	public Flux<String> streamStringResponse(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext) throws LLMConfigException;

	/**
	 * The answer streamed with its reasoning apart, every provider alike: each piece
	 * carries the answer text and the reasoning it adds, the reasoning of every model round
	 * of a tool calling loop included.
	 */
	public Flux<GChatAnswerChunk> streamAnswer(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext) throws LLMConfigException;

	/***********************************************************************************************
	 * Adaptes response to specific infrastructure element calling requirement
	 * 
	 * @param promptTemplate
	 * @param params         TODO
	 * @param chatContext
	 * @return
	 * @throws LLMConfigException
	 */
	public ChatResponse response(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext) throws LLMConfigException;

	public String textResponse(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext) throws LLMConfigException;

	/**
	 * The answer of a blocking call with its reasoning apart, every provider alike.
	 */
	public GChatAnswer answer(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext) throws LLMConfigException;

	public <ResponseType> ResponseType structuredResponse(GPromptTemplateConfig promptTemplate,
			Map<String, Object> params, IChatRequestContext chatContext, Class<ResponseType> rt)
			throws LLMConfigException;

	public <ResponseType> ResponseType structuredResponse(GPromptTemplateConfig promptTemplate,
			Map<String, Object> params, IChatRequestContext chatContext, Class<ResponseType> rt,
			BeanOutputConverter<ResponseType> outputConverter) throws LLMConfigException;

	public default boolean isApplyThinkingMarkupHandling() {
		return false;
	}

	public default <T> BeanOutputConverter<T> createConverter(Class<T> type) {
		return new BeanOutputConverter<T>(type);
	}

	/*
	 * The same calls made with what the controlling software adds to them (see
	 * GeboToolCalling): the tools it wants declared whatever the configuration says, the
	 * interfaces the tools call back, the tool calling loop's limits. A null
	 * toolCalling is the plain call.
	 */

	/** @deprecated as {@link #streamResponse(GPromptTemplateConfig, Map, IChatRequestContext)}. */
	@Deprecated
	public Flux<ChatResponse> streamResponse(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext, GeboToolCalling toolCalling) throws LLMConfigException;

	public Flux<String> streamStringResponse(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext, GeboToolCalling toolCalling) throws LLMConfigException;

	public Flux<GChatAnswerChunk> streamAnswer(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext, GeboToolCalling toolCalling) throws LLMConfigException;

	public ChatResponse response(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext, GeboToolCalling toolCalling) throws LLMConfigException;

	public String textResponse(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext, GeboToolCalling toolCalling) throws LLMConfigException;

	public GChatAnswer answer(GPromptTemplateConfig promptTemplate, Map<String, Object> params,
			IChatRequestContext chatContext, GeboToolCalling toolCalling) throws LLMConfigException;

	/** The response, parsed; null when a tool returning directly ended the call. */
	public <ResponseType> ResponseType structuredResponse(GPromptTemplateConfig promptTemplate,
			Map<String, Object> params, IChatRequestContext chatContext, Class<ResponseType> rt,
			GeboToolCalling toolCalling) throws LLMConfigException;

	public <ResponseType> ResponseType structuredResponse(GPromptTemplateConfig promptTemplate,
			Map<String, Object> params, IChatRequestContext chatContext, Class<ResponseType> rt,
			BeanOutputConverter<ResponseType> outputConverter, GeboToolCalling toolCalling)
			throws LLMConfigException;

	@AllArgsConstructor
	@Getter
	public static class RequestSpec {
		private final ChatClientRequestSpec requestSpec;
		private final long tokensCount;
		private final String modelCode;
	}

	public RequestSpec prepareCall(GPromptTemplateConfig prompt, Map<String, Object> params,
			IChatRequestContext chatContext, ReactiveIdentityUtil runAs) throws LLMConfigException;

	/**
	 * The call prepared with what the controlling software adds to it (null for the
	 * plain call): its mandatory tools declared, its interfaces in the tools context,
	 * its tool calling loop in place of the default one.
	 */
	public RequestSpec prepareCall(GPromptTemplateConfig prompt, Map<String, Object> params,
			IChatRequestContext chatContext, ReactiveIdentityUtil runAs, GeboToolCalling toolCalling)
			throws LLMConfigException;

	/**
	 * Has the model write down a spoken recording instead of answering it, for a model
	 * that passed its hearing test ({@link #checkVoice()}).
	 *
	 * @param recording the recording, as WAV
	 * @return the words said, empty when there are none
	 * @throws LLMConfigException when the recording is not WAV or the model is not usable
	 */
	public String writeDown(byte[] recording) throws LLMConfigException;

	@FunctionalInterface
	public static interface UseChatModel<T> {
		public T call(ChatModel client);
	}

	public <T> T doWithChatModel(UseChatModel<T> chatModelCalling) throws LLMConfigException;

	@FunctionalInterface
	public static interface UseChatClient<T> {
		public T call(ChatClient client);
	}

	public <T> T doWithChatClient(UseChatClient<T> chatClientCalling) throws LLMConfigException;

	@AllArgsConstructor
	@Getter
	public static class ChatModelConfigOptions {
		private final Double temperature;
		private final Double topP;
		private final ChatModelThinkingOption thinking;
		private final List<String> toolsName;
		/**
		 * Tools made for one use of the model, not in the tools repository (e.g. an agent's
		 * notifyUser, bound to its notification sink): the model declares them with the
		 * repository ones, which are the only ones its configuration names resolve to.
		 */
		private final List<ToolCallback> additionalTools;

		public ChatModelConfigOptions(Double temperature, Double topP, ChatModelThinkingOption thinking,
				List<String> toolsName) {
			this(temperature, topP, thinking, toolsName, null);
		}
	}

	public IGConfigurableChatModel<ModelConfig> cloneWithOptions(String codePrefix,
			ChatModelConfigOptions configOptions) throws LLMConfigException;

	/** The names of the tools this model declares: a configured model has none, a clone those it was given. */
	public List<String> getToolNames();

	/**
	 * This model offering no tools, for a call that must not use any: a copy enabling
	 * none, made once and kept, or this very model when it has no tools to leave out.
	 * Everything else stays as it is, the code included, so the use of the copy is
	 * recorded on this model.
	 */
	public IGConfigurableChatModel<ModelConfig> withoutTools() throws LLMConfigException;

	public List<ToolCallback> wrapTools(ReactiveIdentityUtil runAs, ToolCallsListener toolCallListener);
}