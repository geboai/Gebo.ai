/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import ai.gebo.acl.AclGrantType;
import ai.gebo.llms.chat.abstraction.layer.model.GChatAnswerFeedback;
import ai.gebo.llms.chat.abstraction.layer.repository.ChatAnswerFeedbackRepository;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatSessionLifecycleException;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.security.services.IGSecurityService;

/**
 * Who reads the feedbacks of a conversation and who changes them: reading them
 * is reading the conversation, so it asks what reading its history asks; giving
 * one or taking it back is writing in it.
 */
class GChatAnswerFeedbackServiceImplTest {
	private static final String CHAT = "a-conversation";
	private final ChatAnswerFeedbackRepository repository = mock(ChatAnswerFeedbackRepository.class);
	private final GUserChatSessionRepository sessions = mock(GUserChatSessionRepository.class);
	private final IGSecurityService security = mock(IGSecurityService.class);
	private final GChatAnswerFeedbackServiceImpl service = new GChatAnswerFeedbackServiceImpl(repository, sessions,
			security);

	private GUserChatSession conversation() {
		final GUserChatSession session = new GUserChatSession();
		session.setCode(CHAT);
		when(sessions.findById(CHAT)).thenReturn(Optional.of(session));
		return session;
	}

	@Test
	void whoReadsTheConversationReadsItsFeedbacks() throws Exception {
		final GUserChatSession session = conversation();
		final GChatAnswerFeedback given = new GChatAnswerFeedback();
		when(repository.findByUserChatContextCode(CHAT)).thenReturn(List.of(given));

		assertEquals(List.of(given), service.getChatFeedbacks(CHAT));

		verify(security).checkBeingCreatorOrGranted(session, AclGrantType.READ);
		verify(security, never()).checkBeingCreatorOrGranted(session, AclGrantType.WRITE);
	}

	@Test
	void whoMayNotReadTheConversationReadsNoFeedback() {
		final GUserChatSession session = conversation();
		doThrow(new SecurityException("neither the owner nor granted")).when(security)
				.checkBeingCreatorOrGranted(session, AclGrantType.READ);

		assertThrows(SecurityException.class, () -> service.getChatFeedbacks(CHAT));

		verify(repository, never()).findByUserChatContextCode(any());
	}

	@Test
	void takingAFeedbackBackIsWritingInTheConversation() throws Exception {
		final GUserChatSession session = conversation();

		service.removeFeedback(CHAT, "a-request");

		verify(security).checkBeingCreatorOrGranted(session, AclGrantType.WRITE);
		verify(repository).deleteById(GChatAnswerFeedback.idOf(CHAT, "a-request"));
	}

	@Test
	void whoOnlyReadsTheConversationTakesNoFeedbackBack() {
		final GUserChatSession session = conversation();
		doThrow(new SecurityException("neither the owner nor granted")).when(security)
				.checkBeingCreatorOrGranted(session, AclGrantType.WRITE);

		assertThrows(SecurityException.class, () -> service.removeFeedback(CHAT, "a-request"));

		verify(repository, never()).deleteById(any());
	}

	@Test
	void aConversationThatIsNotThereHasNoFeedbackToRead() {
		when(sessions.findById("no-such")).thenReturn(Optional.empty());

		assertThrows(GeboChatSessionLifecycleException.class, () -> service.getChatFeedbacks("no-such"));
		assertThrows(GeboChatSessionLifecycleException.class, () -> service.getChatFeedbacks(null));
	}
}
