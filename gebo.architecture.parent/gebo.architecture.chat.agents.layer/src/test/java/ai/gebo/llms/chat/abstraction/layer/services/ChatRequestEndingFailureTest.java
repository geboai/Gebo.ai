/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.agents.services.INotificationSink.NotificationObject.NotificationType;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.pipelines.service.SinkUIEmitterImpl;
import ai.gebo.model.GUserMessage;
import ai.gebo.security.services.ReactiveIdentityUtil;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/** A question a provider's failure left without an answer is saved with that failure. */
class ChatRequestEndingFailureTest {
	private final IGChatSessionLifeCycleService lifeCycle = mock(IGChatSessionLifeCycleService.class);
	private final ReactiveIdentityUtil runAs = ReactiveIdentityUtil.create();
	private final GeboChatRequest request = new GeboChatRequest();
	private final GeboChatResponse response = new GeboChatResponse();
	private final Sinks.Many<GeboChatMessageEnvelope> live = Sinks.many().unicast().onBackpressureBuffer();
	private final SinkUIEmitterImpl emitter = new SinkUIEmitterImpl(live);

	private GeboChatMessageEnvelope last() {
		final GeboChatMessageEnvelope envelope = new GeboChatMessageEnvelope(response);
		envelope.setLastMessage(true);
		return envelope;
	}

	private void end(Flux<GeboChatMessageEnvelope> stream) {
		ChatRequestEnding.ending(stream, lifeCycle, request, response, null, runAs, emitter::getLastFailure)
				.onErrorComplete().blockLast();
	}

	private List<String> saved() throws Exception {
		verify(lifeCycle).endRequest(same(request), same(response));
		return response.getBackendMessages().stream().map(GUserMessage::getSummary).toList();
	}

	@Test
	void theFailureOfAnAgentToldAsideIsSavedWithTheQuestion() throws Exception {
		end(Flux.defer(() -> {
			emitter.notifyFailure("Agent failed", new IllegalStateException("what the provider said"));
			return Flux.just(last());
		}));

		assertEquals(List.of("Agent failed"), saved());
		emitter.complete();
		assertTrue(live.asFlux().any(x -> x.getContent() == response.getBackendMessages().get(0)).block(),
				"and still told live, while the request runs");
		assertTrue(response.getBackendMessages().get(0).getDetail().contains("what the provider said"));
	}

	@Test
	void theFailureOfAnInputAgentToldAsANotificationIsSavedToo() throws Exception {
		emitter.next("Input node agent failed", NotificationType.ERROR);
		end(Flux.just(last()));

		assertEquals(List.of("Input node agent failed"), saved());
	}

	@Test
	void theErrorToldInTheStreamOrEndingItIsSaved() throws Exception {
		end(Flux.just(new GeboChatMessageEnvelope(GUserMessage.errorMessage("Model error", "what the provider said")), last()));

		assertEquals(List.of("Model error"), saved());
	}

	@Test
	void aStreamBrokenByAnErrorIsSavedWithIt() throws Exception {
		end(Flux.error(new IllegalStateException("connection reset")));

		assertEquals(1, saved().size());
		assertTrue(response.getBackendMessages().get(0).getDetail().contains("connection reset"));
	}

	@Test
	void anAnswerThatCameOrAPlainEndingCarriesNoError() throws Exception {
		emitter.next("Reading", NotificationType.INFO);
		end(Flux.just(last()));
		assertEquals(List.of(), saved());

		response.setQueryResponse("Here it is");
		emitter.notifyFailure("One agent of two failed", null);
		end(Flux.just(last()));
		assertEquals(List.of(), response.getBackendMessages());
	}
}
