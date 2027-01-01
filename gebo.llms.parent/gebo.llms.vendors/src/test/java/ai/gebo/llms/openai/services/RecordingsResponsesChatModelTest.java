/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.openai.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.util.MimeTypeUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.errors.BadRequestException;
import com.sun.net.httpserver.HttpServer;

import io.micrometer.observation.ObservationRegistry;

/**
 * The recordings a model of the Responses api listens to, against a local server
 * answering as OpenAI's does: the request its guide on audio tells, with the model's own
 * settings; what the model answers and the tokens it took; a refusal as it comes; every
 * other request left to Spring AI's model.
 */
class RecordingsResponsesChatModelTest {
	private static final byte[] WAV = "RIFF....WAVEthe recording".getBytes(StandardCharsets.ISO_8859_1);

	private HttpServer server;
	private final List<JsonNode> requests = new CopyOnWriteArrayList<>();
	private volatile int status = 200;
	private volatile String reply;

	@BeforeEach
	void start() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/v1/responses", exchange -> {
			assertEquals("Bearer sk-test", exchange.getRequestHeaders().getFirst("Authorization"));
			requests.add(new ObjectMapper().readTree(exchange.getRequestBody().readAllBytes()));
			final byte[] bytes = reply.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(status, bytes.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(bytes);
			}
		});
		server.start();
		reply = OpenAiResponsesUsageTest.response("completed", OpenAiResponsesUsageTest.usage(120, 9),
				"{\"type\":\"reasoning\",\"id\":\"rs_1\",\"summary\":[]}", OpenAiResponsesUsageTest.MESSAGE);
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private ChatModel model() {
		return OpenAIChatModelConfigurationSupportService.responsesModel(
				OpenAiResponsesOptions.of(OpenAiChatOptions.builder().model("gpt-6.3-astra").apiKey("sk-test")
						.baseUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/v1").maxRetries(0)
						.reasoningEffort("medium").maxCompletionTokens(4096).user("gebo").build()),
				ToolCallingManager.builder().build(), ObservationRegistry.NOOP, null);
	}

	private static Prompt recording() {
		return new Prompt(UserMessage.builder().text("Write down the words").media(Media.builder()
				.mimeType(MimeTypeUtils.parseMimeType("audio/wav")).data(WAV).name("recording").build()).build());
	}

	@Test
	void aRecordingGoesAsAudioInputWithTheSettingsOfTheModel() {
		final ChatResponse response = model().call(recording());

		assertEquals("Rome found", response.getResult().getOutput().getText());
		assertEquals(120, response.getMetadata().getUsage().getPromptTokens());
		assertEquals(9, response.getMetadata().getUsage().getCompletionTokens());
		assertEquals(129, response.getMetadata().getUsage().getTotalTokens());

		assertEquals(1, requests.size());
		final JsonNode request = requests.get(0);
		assertEquals("gpt-6.3-astra", request.path("model").asText());
		assertEquals("medium", request.path("reasoning").path("effort").asText());
		assertEquals(4096, request.path("max_output_tokens").asInt());
		assertEquals("gebo", request.path("safety_identifier").asText());
		assertTrue(request.path("store").isBoolean() && !request.path("store").asBoolean(),
				"OpenAI is asked not to keep the recording");
		assertFalse(request.has("temperature") || request.has("top_p"), "what is not set is not sent");
		assertEquals(1, request.path("input").size());
		assertEquals("user", request.path("input").get(0).path("role").asText());
		final JsonNode content = request.path("input").get(0).path("content");
		assertEquals(2, content.size());
		assertEquals("input_audio", content.get(0).path("type").asText());
		assertEquals("data:audio/wav;base64," + Base64.getEncoder().encodeToString(WAV),
				content.get(0).path("audio_url").asText());
		assertEquals("input_text", content.get(1).path("type").asText());
		assertEquals("Write down the words", content.get(1).path("text").asText());
	}

	@Test
	void aRefusedRecordingIsTheRefusalOfOpenAI() {
		status = 400;
		reply = "{\"error\":{\"message\":\"This model does not support audio input\",\"type\":\"invalid_request_error\",\"param\":null,\"code\":null}}";
		final BadRequestException refusal = assertThrows(BadRequestException.class, () -> model().call(recording()));
		assertTrue(refusal.getMessage().contains("does not support audio input"), refusal.getMessage());
		assertEquals(1, requests.size(), "it is not asked again");
	}

	@Test
	void aFailedResponseIsAnError() {
		reply = OpenAiResponsesUsageTest.response("failed", OpenAiResponsesUsageTest.usage(80, 0));
		assertEquals("The model failed",
				assertThrows(IllegalStateException.class, () -> model().call(recording())).getMessage());
	}

	@Test
	void anyOtherRequestGoesThroughSpringAI() {
		assertEquals("Rome found", model().call(new Prompt("Where is Rome?")).getResult().getOutput().getText());
		assertTrue(requests.get(0).path("reasoning").has("summary"), "the request Spring AI makes");

		final Prompt picture = new Prompt(UserMessage.builder().text("What is it?").media(Media.builder()
				.mimeType(MimeTypeUtils.IMAGE_PNG).data(new byte[] { 1, 2, 3 }).name("picture").build()).build());
		model().call(picture);
		assertTrue(requests.get(1).path("input").toString().contains("input_image"));
	}
}
