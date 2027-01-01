/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.abstraction.layer.services;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.AssistantMessage.ToolCall;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.part.MessagePart;
import org.springframework.ai.chat.messages.part.TextPart;
import org.springframework.ai.chat.messages.part.ToolCallPart;
import org.springframework.ai.chat.messages.part.ToolResultPart;

import reactor.core.publisher.Flux;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.json.JsonMapper;

/**
 * Keeps a tool call the model wrote badly from ending the whole answer.
 * <p>
 * A model can write the arguments of a call as something that is not a JSON object: a
 * key without its quotes, a text cut short. The call fails and its error goes back to
 * the model ({@link RunAsToolCallback}), for it to write the call again. But the next
 * model call carries the call too, as it was written, and a provider reading the
 * arguments of the calls it is sent refuses the request ("function.arguments must be
 * valid JSON"): the model never reads the error, and the answer stops there.
 * <p>
 * So in the request of each round a call with such arguments goes with an empty object,
 * and what the model had written goes, as text, at the end of that call's result, after
 * the error. The arguments are not repaired by guessing: the model writes them again.
 * Every other call, and everything else of the messages (the reasoning, the signatures a
 * provider wants back), goes as it is.
 * <p>
 * Ordered inside the tool calling loop, whoever runs it, so it reads the request of every
 * round; the loop's own history keeps the call as the model wrote it.
 */
public final class ToolCallArgumentsAdvisor implements CallAdvisor, StreamAdvisor {
	private static final Logger LOGGER = LoggerFactory.getLogger(ToolCallArgumentsAdvisor.class);
	/** Right inside the tool calling loop, after the identity of the round is restored. */
	static final int ORDER = StreamedCallIdentity.Restorer.ORDER + 1;
	static final String NO_ARGUMENTS = "{}";
	/** What precedes, in the result of the call, the arguments as the model wrote them. */
	static final String AS_WRITTEN = "\n\nThe arguments of this call were not a valid JSON object, so the call is shown"
			+ " without them. To make the call again, write them as one valid JSON object. They were written as:\n";
	private static final ObjectReader JSON = JsonMapper.builder().enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
			.build().reader();

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		return chain.nextCall(readable(request));
	}

	@Override
	public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
		return chain.nextStream(readable(request));
	}

	@Override
	public String getName() {
		return "Gebo Tool Call Arguments Advisor";
	}

	@Override
	public int getOrder() {
		return ORDER;
	}

	/** The request with every call it carries readable by the provider, itself when they all are. */
	private static ChatClientRequest readable(ChatClientRequest request) {
		final List<Message> messages = request.prompt().getInstructions();
		final List<Message> readable = readable(messages);
		return readable == messages ? request
				: request.mutate().prompt(request.prompt().mutate().messages(readable).build()).build();
	}

	/** The messages with every tool call readable, the same list when they all are. */
	static List<Message> readable(List<Message> messages) {
		List<Message> readable = null;
		// the calls of the last assistant message, whose results come in the next one
		List<ToolCall> calls = List.of();
		for (int i = 0; i < messages.size(); i++) {
			final Message message = messages.get(i);
			Message replaced = message;
			if (message instanceof AssistantMessage assistant) {
				calls = assistant.getToolCalls();
				replaced = withReadableCalls(assistant);
			} else if (message instanceof ToolResponseMessage results) {
				replaced = withArgumentsAsWritten(results, calls);
				calls = List.of();
			}
			if (replaced != message) {
				if (readable == null) {
					readable = new ArrayList<>(messages);
				}
				readable.set(i, replaced);
			}
		}
		return readable != null ? readable : messages;
	}

	private static AssistantMessage withReadableCalls(AssistantMessage message) {
		if (message.getToolCalls().stream().allMatch(call -> isJsonObject(call.arguments()))) {
			return message;
		}
		final List<MessagePart> parts = new ArrayList<>();
		for (MessagePart part : message.getParts()) {
			if (part instanceof ToolCallPart callPart && !isJsonObject(callPart.toolCall().arguments())) {
				final ToolCall call = callPart.toolCall();
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("The call " + call.id() + " of the tool " + call.name()
							+ " goes back to the model without its arguments: "
							+ (isBlank(call.arguments()) ? "it had none" : "they are not a JSON object"));
				}
				if (LOGGER.isTraceEnabled()) {
					LOGGER.trace("<TOOL_CALL_ARGUMENTS_AS_WRITTEN tool=" + call.name() + ">");
					LOGGER.trace(call.arguments());
					LOGGER.trace("</TOOL_CALL_ARGUMENTS_AS_WRITTEN>");
				}
				parts.add(new ToolCallPart(new ToolCall(call.id(), call.type(), call.name(), NO_ARGUMENTS),
						callPart.payload(), callPart.attributes()));
			} else {
				parts.add(part);
			}
		}
		// from the message's own builder, for the providers having a message class of theirs
		final AssistantMessage.Builder<?> sameClass = message.mutate();
		return sameClass.getClass() == AssistantMessage.Builder.class
				? AssistantMessage.builder().parts(parts).properties(message.getMetadata()).build()
				: sameClass.toolCalls(parts.stream().filter(ToolCallPart.class::isInstance)
						.map(part -> ((ToolCallPart) part).toolCall()).toList()).build();
	}

	private static ToolResponseMessage withArgumentsAsWritten(ToolResponseMessage message, List<ToolCall> calls) {
		if (calls.stream().allMatch(call -> isBlank(call.arguments()) || isJsonObject(call.arguments()))) {
			return message;
		}
		final List<MessagePart> parts = new ArrayList<>();
		int position = 0;
		for (MessagePart part : message.getParts()) {
			if (!(part instanceof ToolResultPart result)) {
				parts.add(part);
				continue;
			}
			final ToolCall call = callOf(result, position++, calls);
			if (call == null || isBlank(call.arguments()) || isJsonObject(call.arguments())) {
				parts.add(part);
				continue;
			}
			final List<MessagePart> content = new ArrayList<>(result.content());
			content.add(TextPart.of(AS_WRITTEN + call.arguments()));
			parts.add(new ToolResultPart(result.id(), result.name(), content, result.isError(), result.payload(),
					result.attributes()));
		}
		return ToolResponseMessage.builder().parts(parts).metadata(message.getMetadata()).build();
	}

	/** The call a result answers: the one of its id, or of its position when the calls have no id. */
	private static ToolCall callOf(ToolResultPart result, int position, List<ToolCall> calls) {
		if (!isBlank(result.id())) {
			for (ToolCall call : calls) {
				if (result.id().equals(call.id())) {
					return call;
				}
			}
			return null;
		}
		return position < calls.size() ? calls.get(position) : null;
	}

	private static boolean isJsonObject(String arguments) {
		if (isBlank(arguments)) {
			return false;
		}
		try {
			return JSON.readTree(arguments).isObject();
		} catch (JacksonException notJson) {
			return false;
		}
	}

	private static boolean isBlank(String text) {
		return text == null || text.isBlank();
	}
}
