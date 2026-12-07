/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

import ai.gebo.acl.AclGrantType;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatSessionLifecycleException;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.security.services.IGSecurityService;

/**
 * A closed conversation: closing it writes that and nothing else of it, by who
 * may write it; from then on no request is served in it.
 */
class ClosedChatSessionTest {
	private static final String CHAT = "a-conversation";
	private final GUserChatSessionRepository sessions = mock(GUserChatSessionRepository.class);
	private final IGSecurityService security = mock(IGSecurityService.class);
	private final MongoTemplate mongo = mock(MongoTemplate.class);

	/** The service with what closing uses; whatever else it is built with is there and never asked. */
	@SuppressWarnings("unchecked")
	private GChatSessionLifeCycleServiceImpl service(boolean withMongo) throws Exception {
		final Constructor<?> constructor = GChatSessionLifeCycleServiceImpl.class.getConstructors()[0];
		final Class<?>[] types = constructor.getParameterTypes();
		final Type[] generics = constructor.getGenericParameterTypes();
		final Object[] given = new Object[types.length];
		for (int i = 0; i < types.length; i++) {
			if (types[i] == GUserChatSessionRepository.class) {
				given[i] = sessions;
			} else if (types[i] == IGSecurityService.class) {
				given[i] = security;
			} else if (types[i] == ObjectProvider.class) {
				final ObjectProvider<Object> provider = mock(ObjectProvider.class);
				final boolean ofMongo = generics[i] instanceof ParameterizedType of
						&& of.getActualTypeArguments()[0] == MongoTemplate.class;
				when(provider.getIfAvailable()).thenReturn(ofMongo && withMongo ? mongo : null);
				given[i] = provider;
			} else {
				given[i] = mock(types[i]);
			}
		}
		return (GChatSessionLifeCycleServiceImpl) constructor.newInstance(given);
	}

	private GUserChatSession conversation(Boolean closed) {
		final GUserChatSession session = new GUserChatSession();
		session.setCode(CHAT);
		session.setClosed(closed);
		when(sessions.findById(CHAT)).thenReturn(Optional.of(session));
		when(sessions.existsById(CHAT)).thenReturn(true);
		return session;
	}

	private static GeboChatRequest requestIn(String code) {
		final GeboChatRequest request = new GeboChatRequest();
		request.setUserChatContextCode(code);
		return request;
	}

	@Test
	void closingWritesThatAndNothingElseOfTheConversation() throws Exception {
		final GUserChatSession session = conversation(null);

		service(true).closeChatSession(CHAT);

		verify(security).checkBeingCreatorOrGranted(session, AclGrantType.WRITE);
		final ArgumentCaptor<Query> where = ArgumentCaptor.forClass(Query.class);
		final ArgumentCaptor<UpdateDefinition> written = ArgumentCaptor.forClass(UpdateDefinition.class);
		verify(mongo).updateFirst(where.capture(), written.capture(), eq(GUserChatSession.class));
		assertEquals(CHAT, where.getValue().getQueryObject().get("_id"));
		assertEquals("{\"$set\": {\"closed\": true}}", written.getValue().getUpdateObject().toJson());
		verify(sessions, never()).save(any());
	}

	@Test
	void withNoWayToWriteOneFieldTheConversationIsSavedClosed() throws Exception {
		final GUserChatSession session = conversation(false);

		service(false).closeChatSession(CHAT);

		assertEquals(Boolean.TRUE, session.getClosed());
		verify(sessions).save(session);
	}

	@Test
	void closingAClosedConversationWritesNothing() throws Exception {
		conversation(true);

		service(true).closeChatSession(CHAT);

		verify(mongo, never()).updateFirst(any(Query.class), any(UpdateDefinition.class), eq(GUserChatSession.class));
		verify(sessions, never()).save(any());
	}

	@Test
	void whoCannotWriteTheConversationDoesNotCloseIt() throws Exception {
		final GUserChatSession session = conversation(null);
		doThrow(new SecurityException("neither the owner nor granted")).when(security)
				.checkBeingCreatorOrGranted(session, AclGrantType.WRITE);

		assertThrows(SecurityException.class, () -> service(true).closeChatSession(CHAT));

		verify(mongo, never()).updateFirst(any(Query.class), any(UpdateDefinition.class), eq(GUserChatSession.class));
	}

	@Test
	void noRequestIsServedInAClosedConversation() throws Exception {
		conversation(true);
		when(mongo.exists(any(Query.class), eq(GUserChatSession.class))).thenReturn(true);

		final GeboChatSessionLifecycleException asked = assertThrows(GeboChatSessionLifecycleException.class,
				() -> service(true).ensureChatSessionExists(requestIn(CHAT)));
		assertTrue(asked.getMessage().contains(CHAT) && asked.getMessage().contains("is closed"), asked.getMessage());
		assertThrows(GeboChatSessionLifecycleException.class,
				() -> service(true).ensureChatSessionExists(requestIn(CHAT), null));
		// and where one field cannot be asked of the database, the conversation says it
		assertThrows(GeboChatSessionLifecycleException.class,
				() -> service(false).ensureChatSessionExists(requestIn(CHAT)));

		final ArgumentCaptor<Query> where = ArgumentCaptor.forClass(Query.class);
		verify(mongo, org.mockito.Mockito.times(2)).exists(where.capture(), eq(GUserChatSession.class));
		assertEquals(CHAT, where.getValue().getQueryObject().get("_id"));
		assertEquals(Boolean.TRUE, where.getValue().getQueryObject().get("closed"));
	}

	@Test
	void aConversationThatGoesOnIsServedAsBefore() throws Exception {
		conversation(null);
		when(mongo.exists(any(Query.class), eq(GUserChatSession.class))).thenReturn(false);

		assertDoesNotThrow(() -> service(true).ensureChatSessionExists(requestIn(CHAT)));
		assertDoesNotThrow(() -> service(false).ensureChatSessionExists(requestIn(CHAT)));
	}
}
