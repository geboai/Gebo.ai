/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.abstraction.layer.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.AssistantMessage.ToolCall;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage.ToolResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.part.TextPart;
import org.springframework.ai.chat.messages.part.ToolCallPart;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.ToolCallback;

import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.security.services.ReactiveIdentityUtil;
import io.micrometer.observation.ObservationRegistry;
import reactor.core.publisher.Flux;
import tools.jackson.databind.json.JsonMapper;

/**
 * A tool call whose arguments the model did not write as a JSON object: the next round is
 * one the provider takes, and the model reads what it wrote and writes it again.
 */
class ToolCallArgumentsAdvisorTest {
	private static final String TOOL = "createBase";
	/** As a real model wrote it: a key without its quotes. */
	private static final String BROKEN = "{\"dialog\":{stepDetailedIndications\":\"Check\"},\"name\":\"Base\"}";
	private static final String GOOD = "{\"name\":\"Base\"}";

	public static class Param {
		public String name;
	}

	private static ToolCall toolCall(String id, String arguments) {
		return new ToolCall(id, "function", TOOL, arguments);
	}

	private static AssistantMessage calling(ToolCall... calls) {
		return AssistantMessage.builder().content("Now I create it").toolCalls(List.of(calls)).build();
	}

	private static ToolResponseMessage results(ToolResponse... responses) {
		return ToolResponseMessage.builder().responses(List.of(responses)).build();
	}

	private static List<String> argumentsOf(Message message) {
		return ((AssistantMessage) message).getToolCalls().stream().map(ToolCall::arguments).toList();
	}

	private static String resultOf(Message message, int index) {
		return ((ToolResponseMessage) message).getResponses().get(index).responseData();
	}

	/** A provider as strict as the real ones: a call it is sent must have a JSON object of arguments. */
	private static final class StrictProvider implements ChatModel {
		final List<Prompt> prompts = new ArrayList<>();

		@Override
		public ChatResponse call(Prompt prompt) {
			prompts.add(prompt);
			for (Message message : prompt.getInstructions()) {
				if (message instanceof AssistantMessage assistant) {
					for (ToolCall call : assistant.getToolCalls()) {
						try {
							if (!JsonMapper.shared().readTree(call.arguments()).isObject()) {
								throw new IllegalArgumentException("not an object");
							}
						} catch (RuntimeException refused) {
							throw new IllegalStateException(
									"400: Assistant tool call function.arguments must be valid JSON.", refused);
						}
					}
				}
			}
			final AssistantMessage answer = switch (prompts.size()) {
			case 1 -> calling(toolCall("call-1", BROKEN));
			case 2 -> calling(toolCall("call-2", GOOD));
			default -> AssistantMessage.builder().content("Created").build();
			};
			return new ChatResponse(List.of(new Generation(answer)));
		}

		@Override
		public Flux<ChatResponse> stream(Prompt prompt) {
			return Flux.defer(() -> Flux.just(call(prompt)));
		}

		@Override
		public ChatOptions getOptions() {
			return ToolCallingChatOptions.builder().build();
		}
	}

	private final List<String> created = new ArrayList<>();

	private ToolCallback tool() {
		return new RunAsToolCallback(ToolCallbackDeclarationUtil.declare((Param param, ToolContext context) -> {
			created.add(param.name);
			return "Created " + param.name;
		}, TOOL, "Creates a base", Param.class, String.class, null), ReactiveIdentityUtil.create(), null);
	}

	private void assertTheModelWroteItAgain(StrictProvider provider) {
		assertEquals(List.of("Base"), created, "the call written again is the one that ran");
		assertEquals(3, provider.prompts.size());
		final List<Message> second = provider.prompts.get(1).getInstructions();
		assertEquals(List.of("{}"), argumentsOf(second.get(second.size() - 2)));
		final String result = resultOf(second.get(second.size() - 1), 0);
		assertTrue(result.contains("could not") || result.contains("failed"), "the error is still told: " + result);
		assertTrue(result.endsWith(BROKEN), "and what was written: " + result);
		final List<Message> third = provider.prompts.get(2).getInstructions();
		assertEquals(List.of(GOOD), argumentsOf(third.get(third.size() - 2)));
		assertFalse(resultOf(third.get(third.size() - 1), 0).contains("not a valid JSON object"));
	}

	/** What the advisor is for: without it the provider refuses the round after the broken call. */
	@Test
	void withoutItTheNextRoundIsRefused() {
		final StrictProvider provider = new StrictProvider();

		final IllegalStateException refused = assertThrows(IllegalStateException.class,
				() -> ChatClient.builder(provider).build().prompt("Create a base").tools(tool()).call().content());

		assertTrue(refused.getMessage().startsWith("400"), refused.getMessage());
		assertTrue(created.isEmpty());
	}

	@Test
	void aBlockingAnswerGoesOnAfterABrokenCall() {
		final StrictProvider provider = new StrictProvider();

		final String answer = ChatClient.builder(provider).defaultAdvisors(new ToolCallArgumentsAdvisor()).build()
				.prompt("Create a base").tools(tool()).call().content();

		assertEquals("Created", answer);
		assertTheModelWroteItAgain(provider);
	}

	@Test
	void aStreamedAnswerOfGebosOwnLoopGoesOnAfterABrokenCall() {
		final StrictProvider provider = new StrictProvider();
		final GeboToolCalling toolCalling = GeboToolCalling.builder().build();

		final List<String> answer = ChatClient.builder(provider).defaultAdvisors(new ToolCallArgumentsAdvisor()).build()
				.prompt("Create a base").tools(tool()).toolContext(toolCalling.toolsContext(null))
				.advisors(toolCalling.advisor(ObservationRegistry.NOOP)).stream().content().collectList().block();

		assertTrue(String.join("", answer).endsWith("Created"), () -> "answered: " + answer);
		assertTheModelWroteItAgain(provider);
	}

	@Test
	void readableCallsGoAsTheyAre() {
		final List<Message> messages = List.of(new UserMessage("q"), calling(toolCall("1", GOOD), toolCall("2", "{}")),
				results(new ToolResponse("1", TOOL, "a"), new ToolResponse("2", TOOL, "b")));

		assertSame(messages, ToolCallArgumentsAdvisor.readable(messages));
	}

	@Test
	void onlyTheBrokenCallOfARoundIsTouched() {
		final List<Message> messages = List.of(new UserMessage("q"),
				calling(toolCall("1", GOOD), toolCall("2", BROKEN), toolCall("3", "[1]"), toolCall("4", "{} {}"), toolCall("5", "")),
				results(new ToolResponse("5", TOOL, "r5"), new ToolResponse("1", TOOL, "r1"),
						new ToolResponse("2", TOOL, "r2"), new ToolResponse("3", TOOL, "r3"),
						new ToolResponse("4", TOOL, "r4")));

		final List<Message> readable = ToolCallArgumentsAdvisor.readable(messages);

		assertSame(messages.get(0), readable.get(0));
		assertEquals("Now I create it", readable.get(1).getText());
		assertEquals(List.of(GOOD, "{}", "{}", "{}", "{}"), argumentsOf(readable.get(1)));
		// the results are matched by the id of their call, whatever their order
		assertEquals("r5", resultOf(readable.get(2), 0), "a call with no arguments has nothing to tell");
		assertEquals("r1", resultOf(readable.get(2), 1));
		assertEquals("r2" + ToolCallArgumentsAdvisor.AS_WRITTEN + BROKEN, resultOf(readable.get(2), 2));
		assertEquals("r3" + ToolCallArgumentsAdvisor.AS_WRITTEN + "[1]", resultOf(readable.get(2), 3));
		assertEquals("r4" + ToolCallArgumentsAdvisor.AS_WRITTEN + "{} {}", resultOf(readable.get(2), 4));
		// the loop's own history is not changed
		assertEquals(BROKEN, argumentsOf(messages.get(1)).get(1));
	}

	@Test
	void callsWithoutIdsAreMatchedByPosition() {
		final List<Message> readable = ToolCallArgumentsAdvisor.readable(List.of(calling(toolCall("", GOOD), toolCall("", BROKEN)),
				results(new ToolResponse("", TOOL, "r1"), new ToolResponse("", TOOL, "r2"))));

		assertEquals("r1", resultOf(readable.get(1), 0));
		assertEquals("r2" + ToolCallArgumentsAdvisor.AS_WRITTEN + BROKEN, resultOf(readable.get(1), 1));
	}

	/** What a provider attaches to a call (Gemini's signatures) and to the message goes back to it. */
	@Test
	void theRestOfTheMessageIsKept() {
		final AssistantMessage message = AssistantMessage.builder().part(TextPart.of("text"))
				.part(new ToolCallPart(toolCall("1", BROKEN), null, Map.of("signature", "s"))).properties(Map.of("key", "value"))
				.build();

		final AssistantMessage readable = (AssistantMessage) ToolCallArgumentsAdvisor.readable(List.of(message)).get(0);

		assertEquals("value", readable.getMetadata().get("key"));
		assertEquals("text", readable.getText());
		final ToolCallPart part = (ToolCallPart) readable.getParts().get(1);
		assertEquals("{}", part.toolCall().arguments());
		assertEquals(Map.of("signature", "s"), part.attributes());
	}
}
