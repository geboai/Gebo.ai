/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.openai.services;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.DefaultUsage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.openai.responses.OpenAiResponsesChatOptions;

import com.openai.client.OpenAIClient;
import com.openai.core.JsonValue;
import com.openai.models.Reasoning;
import com.openai.models.ReasoningEffort;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseStatus;

import reactor.core.publisher.Flux;

/**
 * Gives a model of the Responses api the recordings Gebo.ai asks it to listen to: the
 * one of its listening test and the spoken questions it writes down, each a request of
 * its own with one user message. The api takes a recording as an {@code input_audio}
 * item (developers.openai.com/api/docs/guides/audio-understanding, 2027-01-01), which
 * Spring AI's Responses model refuses (2.1.1) and the OpenAI library has no class for
 * (4.101.0), so the input is written here. Any other request goes to the model as it is.
 */
final class RecordingsResponsesChatModel implements ChatModel {
	private final ChatModel delegate;
	private final OpenAiResponsesChatOptions options;
	private final Supplier<OpenAIClient> clients;
	/** Made at the first recording: most models are never given one. */
	private OpenAIClient client = null;

	RecordingsResponsesChatModel(ChatModel delegate, OpenAiResponsesChatOptions options,
			Supplier<OpenAIClient> clients) {
		this.delegate = delegate;
		this.options = options;
		this.clients = clients;
	}

	@Override
	public ChatOptions getOptions() {
		return delegate.getOptions();
	}

	@Override
	public ChatResponse call(Prompt prompt) {
		final UserMessage message = withRecording(prompt);
		return message != null ? listen(message) : delegate.call(prompt);
	}

	@Override
	public Flux<ChatResponse> stream(Prompt prompt) {
		return delegate.stream(prompt);
	}

	/** The only message of the request when it carries recordings and nothing else, otherwise null. */
	private static UserMessage withRecording(Prompt prompt) {
		return prompt.getInstructions().size() == 1 && prompt.getInstructions().get(0) instanceof UserMessage message
				&& !message.getMedia().isEmpty()
				&& message.getMedia().stream().allMatch(media -> "audio".equals(media.getMimeType().getType())) ? message
						: null;
	}

	private ChatResponse listen(UserMessage message) {
		final List<Map<String, String>> content = new ArrayList<>();
		for (Media media : message.getMedia()) {
			content.add(Map.of("type", "input_audio", "audio_url", "data:" + media.getMimeType() + ";base64,"
					+ Base64.getEncoder().encodeToString(media.getDataAsByteArray())));
		}
		content.add(Map.of("type", "input_text", "text", message.getText()));
		// the model's own settings, as its other requests have them; never stored at OpenAI
		final ResponseCreateParams.Builder request = ResponseCreateParams.builder().model(options.getModel())
				.putAdditionalBodyProperty("input",
						JsonValue.from(List.of(Map.of("role", "user", "content", content))))
				.store(false);
		if (options.getMaxOutputTokens() != null) {
			request.maxOutputTokens(options.getMaxOutputTokens().longValue());
		}
		if (options.getReasoningEffort() != null) {
			request.reasoning(Reasoning.builder().effort(ReasoningEffort.of(options.getReasoningEffort())).build());
		}
		if (options.getTemperature() != null) {
			request.temperature(options.getTemperature());
		}
		if (options.getTopP() != null) {
			request.topP(options.getTopP());
		}
		if (options.getSafetyIdentifier() != null) {
			request.safetyIdentifier(options.getSafetyIdentifier());
		}
		final Response response = client().responses().create(request.build());
		if (response.status().filter(ResponseStatus.FAILED::equals).isPresent()) {
			throw new IllegalStateException(
					response.error().map(error -> error.message()).orElse("The OpenAI response failed"));
		}
		final String text = response.output().stream().flatMap(item -> item.message().stream())
				.flatMap(said -> said.content().stream()).flatMap(part -> part.outputText().stream())
				.map(part -> part.text()).collect(Collectors.joining());
		final ChatResponseMetadata.Builder metadata = ChatResponseMetadata.builder().id(response.id())
				.model(options.getModel());
		response.usage().ifPresent(usage -> metadata.usage(new DefaultUsage(Math.toIntExact(usage.inputTokens()),
				Math.toIntExact(usage.outputTokens()), Math.toIntExact(usage.totalTokens()), usage)));
		return new ChatResponse(List.of(new Generation(new AssistantMessage(text))), metadata.build());
	}

	private synchronized OpenAIClient client() {
		if (client == null) {
			client = clients.get();
		}
		return client;
	}
}
