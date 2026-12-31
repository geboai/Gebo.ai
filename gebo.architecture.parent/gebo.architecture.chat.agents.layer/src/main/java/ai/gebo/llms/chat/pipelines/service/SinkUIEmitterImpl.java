package ai.gebo.llms.chat.pipelines.service;

import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.ChatNotificationContent;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.ChatNotificationContent.NotificationType;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Sinks;

@RequiredArgsConstructor
public class SinkUIEmitterImpl implements ISinkUIEmitter {

	private static final Logger LOGGER = LoggerFactory.getLogger(SinkUIEmitterImpl.class);

	private final Sinks.Many<GeboChatMessageEnvelope> sink;
	private volatile GUserMessage lastFailure = null;

	/**
	 * The last error the user was told while the request was answered, null when none
	 * was: what an answer that never came is saved with (see
	 * {@link ai.gebo.llms.chat.abstraction.layer.services.ChatRequestEnding}).
	 */
	public GUserMessage getLastFailure() {
		return lastFailure;
	}

	@Override
	public synchronized void next(GeboChatMessageEnvelope event) {
		if (event != null && event.getContent() instanceof GUserMessage message
				&& message.getSeverity() == MsgServerity.error) {
			lastFailure = message;
		}
		sink.emitNext(event, Sinks.EmitFailureHandler.FAIL_FAST);

	}

	@Override
	public synchronized void error(Throwable error) {
		LOGGER.error("Emitting error to the chat UI sink", error);
		sink.emitError(error, Sinks.EmitFailureHandler.FAIL_FAST);

	}

	@Override
	public synchronized void complete() {
		sink.emitComplete(Sinks.EmitFailureHandler.FAIL_FAST);

	}

	@Override
	public void notifyUser(String code, String message, String icon, Long duration, NotificationType notificationType) {
		ChatNotificationContent content = new ChatNotificationContent(code, message, icon, duration, notificationType);
		GeboChatMessageEnvelope envelope = new GeboChatMessageEnvelope(content);
		this.next(envelope);

	}

}
