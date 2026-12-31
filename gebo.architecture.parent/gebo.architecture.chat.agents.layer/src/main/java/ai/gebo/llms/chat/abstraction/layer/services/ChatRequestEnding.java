/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.security.services.ReactiveIdentityUtil;
import reactor.core.publisher.Flux;
import reactor.core.publisher.SignalType;

/**
 * How a streamed chat request ends, the same way whatever route answered it.
 * <p>
 * Whoever streams a request (the chat pipelines executor, or the direct
 * {@code streamChat(request)} entry points of the chat services) wraps its answer
 * stream here once, after {@link IGChatSessionLifeCycleService#startRequest}. The
 * route that answers fills the request's response and emits it as the content of the
 * envelope flagged as the last message; it never ends the request itself.
 * <ul>
 * <li>As that last message passes, before the client gets it, the interaction is saved
 * ({@link IGChatSessionLifeCycleService#endRequest}): the client asks for the chat
 * title as soon as it receives the message, and a title written from a session saved
 * without the answer overwrote it.</li>
 * <li>A stream ending without that message is saved however it ended, but cancelled
 * before any answer text came: a cancelled answer the user saw part of is kept, an
 * empty turn is not.</li>
 * <li>A request that failed with no answer is saved with the error the user was told
 * while it ran, among the messages of its response: who opens the conversation later
 * reads why the question has no answer.</li>
 * <li>The session maintenance of a completed request
 * ({@link IGChatSessionLifeCycleService#chatRequestCompleted}) runs unless the request
 * was cancelled; the request is released in every case.</li>
 * </ul>
 */
public final class ChatRequestEnding {
	private static final Logger LOGGER = LoggerFactory.getLogger(ChatRequestEnding.class);

	private ChatRequestEnding() {
	}

	/**
	 * The answer stream of the request, ending it as described by this class.
	 *
	 * @param stream    the answer stream, whose last message carries the response
	 * @param lifeCycle the lifecycle service the request was started with
	 * @param request   the request being answered
	 * @param response  its response, the one the stream's last message carries
	 * @param chatModel the chat model answering, the session maintenance's reference
	 * @param runAs     the identity of the user the request belongs to
	 */
	public static Flux<GeboChatMessageEnvelope> ending(Flux<GeboChatMessageEnvelope> stream,
			IGChatSessionLifeCycleService lifeCycle, GeboChatRequest request, GeboChatResponse response,
			IGConfigurableChatModel chatModel, ReactiveIdentityUtil runAs) {
		return ending(stream, lifeCycle, request, response, chatModel, runAs, () -> null);
	}

	/**
	 * As {@link #ending(Flux, IGChatSessionLifeCycleService, GeboChatRequest, GeboChatResponse, IGConfigurableChatModel, ReactiveIdentityUtil)}.
	 *
	 * @param toldAside the last error the user was told outside this stream, null when
	 *                  none was
	 */
	public static Flux<GeboChatMessageEnvelope> ending(Flux<GeboChatMessageEnvelope> stream,
			IGChatSessionLifeCycleService lifeCycle, GeboChatRequest request, GeboChatResponse response,
			IGConfigurableChatModel chatModel, ReactiveIdentityUtil runAs, Supplier<GUserMessage> toldAside) {
		final AtomicBoolean ended = new AtomicBoolean(false);
		final AtomicReference<GUserMessage> toldInStream = new AtomicReference<>();
		final Supplier<GUserMessage> failure = () -> toldInStream.get() != null ? toldInStream.get() : toldAside.get();
		return stream.doOnError(error -> toldInStream
				.set(GUserMessage.errorMessage("Error while answering the request", error))).doOnNext(envelope -> {
			if (envelope != null && envelope.getContent() instanceof GUserMessage message
					&& message.getSeverity() == MsgServerity.error) {
				toldInStream.set(message);
			}
			if (envelope != null && envelope.isLastMessage() && envelope.getContent() instanceof GeboChatResponse
					&& ended.compareAndSet(false, true)) {
				tellWhyNoAnswer(request, response, failure.get());
				runAs.doAs(() -> endRequest(lifeCycle, request, response));
			}
		}).doFinally(signal -> runAs.doAs(() -> {
			try {
				final boolean cancelled = signal == SignalType.CANCEL;
				if (!ended.get()) {
					final boolean hasContent = response != null && response.getQueryResponse() != null
							&& !response.getQueryResponse().isBlank();
					if (cancelled && !hasContent) {
						LOGGER.debug("Request {} of chat {} cancelled before any answer: nothing saved",
								request.getId(), request.getUserChatContextCode());
					} else if (ended.compareAndSet(false, true)) {
						if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("Request {} of chat {} ended on {} without its last message: saved as it is",
									request.getId(), request.getUserChatContextCode(), signal);
						}
						tellWhyNoAnswer(request, response, failure.get());
						endRequest(lifeCycle, request, response);
					}
				}
				if (!cancelled) {
					try {
						lifeCycle.chatRequestCompleted(request, chatModel);
					} catch (Throwable e) {
						LOGGER.error("Error completing request " + request.getId(), e);
					}
				}
			} finally {
				lifeCycle.releaseRequest(request);
			}
		}));
	}

	/**
	 * Leaves on a response with no answer the error that stopped it. A run waiting for the
	 * user is not without answer, and a response already telling an error keeps its own.
	 */
	private static void tellWhyNoAnswer(GeboChatRequest request, GeboChatResponse response, GUserMessage failure) {
		if (failure == null || response == null || response.getNetworkOfAgentsSuspendedState() != null
				|| (response.getQueryResponse() != null && !response.getQueryResponse().isBlank())) {
			return;
		}
		if (response.getBackendMessages() == null) {
			response.setBackendMessages(new ArrayList<>());
		}
		if (response.getBackendMessages().stream().anyMatch(x -> x != null && x.getSeverity() == MsgServerity.error)) {
			return;
		}
		response.getBackendMessages().add(failure);
		LOGGER.debug("Request {} of chat {} has no answer: saved with the error that stopped it", request.getId(),
				request.getUserChatContextCode());
		LOGGER.trace("The error saved with request {}: {}", request.getId(), failure.getSummary());
	}

	private static void endRequest(IGChatSessionLifeCycleService lifeCycle, GeboChatRequest request,
			GeboChatResponse response) {
		try {
			lifeCycle.endRequest(request, response);
		} catch (Throwable e) {
			LOGGER.error("Error ending request " + request.getId(), e);
		}
	}
}
