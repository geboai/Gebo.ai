/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.architecture.ai.model.ContextContentRequired;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel.ChatModelConfigOptions;
import ai.gebo.llms.abstraction.layer.tests.TestChatModel;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMChatRequestResources;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMRequestGenerationPolicy;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;

/**
 * Certifies, over the real path of a streamed request, that a tool call the model wrote
 * with arguments that are not JSON does not end the answer: the provider, which refuses
 * such arguments in what it is sent, takes the next round, the model writes the call
 * again, the tool runs and the answer comes.
 */
public class BrokenToolCallIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String ANSWER = "GEBO_TEST_BROKEN_CALL_ANSWER: done.";
	private static final String TOOL = "broken_call_test_tool";
	private static final String BROKEN = "{\"dialog\":{stepTitle\":\"Base\"}}";
	private static final String GOOD = "{\"dialog\":\"Base\"}";

	@Autowired
	private IGChatSessionLifeCycleService lifeCycleService;

	private final AtomicInteger rounds = new AtomicInteger();
	/** The arguments of the calls each model call is sent. */
	private final List<List<String>> sent = new CopyOnWriteArrayList<>();

	@Override
	protected void beforeEachCallback() throws Exception {
		TestChatModel.setGlobalToolCallLogic(content -> switch (rounds.incrementAndGet()) {
		case 1 -> List.of(new AssistantMessage.ToolCall("call-broken-1", "function", TOOL, BROKEN));
		case 2 -> List.of(new AssistantMessage.ToolCall("call-broken-2", "function", TOOL, GOOD));
		default -> null;
		});
		TestChatModel.setGlobalResponseLogic(content -> ANSWER);
		TestChatModel.setGlobalPromptObserver(prompt -> {
			final List<String> arguments = prompt.getInstructions().stream()
					.filter(AssistantMessage.class::isInstance)
					.flatMap(message -> ((AssistantMessage) message).getToolCalls().stream())
					.map(AssistantMessage.ToolCall::arguments).toList();
			sent.add(arguments);
			if (arguments.contains(BROKEN)) {
				throw new IllegalStateException("400: Assistant tool call function.arguments must be valid JSON.");
			}
		});
	}

	@Override
	protected void afterEachCallback() throws Exception {
		TestChatModel.clearGlobalToolCallLogic();
		TestChatModel.clearGlobalResponseLogic();
		TestChatModel.clearGlobalPromptObserver();
	}

	@Test
	public void anAnswerGoesOnAfterACallWithArgumentsThatAreNotJson() throws Exception {
		final AtomicInteger toolRuns = new AtomicInteger();
		final ToolCallback tool = FunctionToolCallback.builder(TOOL, (Map<String, Object> input) -> {
			toolRuns.incrementAndGet();
			return "GEBO_TEST_BROKEN_CALL_TOOL_RESULT";
		}).description("A tool of the test of the calls written badly.").inputType(Map.class).build();
		@SuppressWarnings("rawtypes")
		final IGConfigurableChatModel model = chatModelRuntimeDao.defaultHandler().cloneWithOptions("broken-call-test-",
				new ChatModelConfigOptions(null, null, null, List.of(TOOL), List.of(tool)));
		final GeboChatRequest first = new GeboChatRequest();
		first.setQuery("a chat whose model writes a call badly");
		lifeCycleService.createChatSession(first);
		final GeboChatRequest request = new GeboChatRequest();
		request.setUserChatContextCode(first.getUserChatContextCode());
		request.setQuery("Use your tool and answer.");
		@SuppressWarnings("unchecked")
		final LLMChatRequestResources resources = lifeCycleService.startRequest(request, model,
				LLMRequestGenerationPolicy.ADDING_RESOURCES_FIT_TOKENS_BUDGET);
		try {
			final IChatRequestContext context = resources.createChatRequestContext();
			final GPromptTemplateConfig prompt = new GPromptTemplateConfig();
			prompt.setSystemPromptTemplate("You answer with the help of your tool.");
			prompt.setUserPromptTemplate("{question}");
			prompt.setContextDocuments(ContextContentRequired.NOT_REQUIRED);
			rounds.set(0);
			sent.clear();

			@SuppressWarnings("unchecked")
			final List<String> streamed = (List<String>) model.streamStringResponse(prompt, Map.of(), context)
					.collectList().block(Duration.ofSeconds(60));

			assertNotNull(streamed);
			assertTrue(String.join("", streamed).contains(ANSWER), "the answer came: " + streamed);
			assertEquals(1, toolRuns.get(), "only the call written again ran");
			assertEquals(List.of(List.of(), List.of("{}"), List.of("{}", GOOD)), List.copyOf(sent));
		} finally {
			lifeCycleService.releaseRequest(request);
		}
	}
}
