/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.mongodb.client.result.UpdateResult;

import ai.gebo.security.exception.ResourceNotFoundException;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfo;
import ai.gebo.security.repository.UserRepository;

/** The language a user chose in the bar of the application, kept on their account. */
class UserControllerLanguageTest {
	private static final String USER = "someone@demo-company.example";

	private UserController controller;
	private MongoTemplate mongoTemplate;
	private UserRepository users;
	private User user;

	@BeforeEach
	void setUp() {
		controller = new UserController();
		mongoTemplate = mock(MongoTemplate.class);
		users = mock(UserRepository.class);
		ReflectionTestUtils.setField(controller, "mongoTemplate", mongoTemplate);
		ReflectionTestUtils.setField(controller, "userRepository", users);
		user = new User();
		user.setUsername(USER);
		when(users.findById(USER)).thenReturn(Optional.of(user));
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(USER, null));
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	private static UserController.MyLanguageParam languageOf(String langCode) {
		final UserController.MyLanguageParam param = new UserController.MyLanguageParam();
		param.langCode = langCode;
		return param;
	}

	private void matches(long count) {
		when(mongoTemplate.updateFirst(any(Query.class), any(Update.class), eq(User.class)))
				.thenReturn(UpdateResult.acknowledged(count, count, null));
	}

	@Test
	void theLanguageChosenIsKeptOnTheAccountOfWhoIsSignedInAndNothingElseOfIt() {
		matches(1);
		when(users.findById(USER)).thenAnswer(x -> {
			user.setLangCode("it");
			return Optional.of(user);
		});
		final UserInfo me = controller.setMyLanguage(languageOf(" it "));
		final ArgumentCaptor<Query> query = ArgumentCaptor.forClass(Query.class);
		final ArgumentCaptor<Update> update = ArgumentCaptor.forClass(Update.class);
		verify(mongoTemplate).updateFirst(query.capture(), update.capture(), eq(User.class));
		assertEquals(new Document("_id", USER), query.getValue().getQueryObject());
		assertEquals(new Document("$set", new Document("langCode", "it")), update.getValue().getUpdateObject());
		assertEquals("it", me.getLangCode());
		assertEquals("it", controller.getCurrentUser().getLangCode());
		// a language with its region or script, as the bar may offer
		controller.setMyLanguage(languageOf("pt-BR"));
		controller.setMyLanguage(languageOf("zh-Hant"));
	}

	@Test
	void anEmptyLanguageForgetsTheOneKept() {
		matches(1);
		final UserInfo me = controller.setMyLanguage(languageOf(""));
		final ArgumentCaptor<Update> update = ArgumentCaptor.forClass(Update.class);
		verify(mongoTemplate).updateFirst(any(Query.class), update.capture(), eq(User.class));
		assertEquals(new Document("$unset", new Document("langCode", 1)), update.getValue().getUpdateObject());
		assertNull(me.getLangCode());
	}

	@Test
	void whatIsNotALanguageCodeIsRefusedAndNothingIsWritten() {
		for (String wrong : new String[] { "Italian", "it_IT", "i", "it; drop", "{\"$ne\": 1}" }) {
			final ResponseStatusException refused = assertThrows(ResponseStatusException.class,
					() -> controller.setMyLanguage(languageOf(wrong)), wrong);
			assertEquals(HttpStatus.BAD_REQUEST, refused.getStatusCode());
		}
		verify(mongoTemplate, never()).updateFirst(any(Query.class), any(Update.class), eq(User.class));
	}

	@Test
	void anAccountThatIsNotThereIsNotFound() {
		matches(0);
		assertThrows(ResourceNotFoundException.class, () -> controller.setMyLanguage(languageOf("it")));
		SecurityContextHolder.clearContext();
		assertThrows(ResourceNotFoundException.class, () -> controller.setMyLanguage(languageOf("it")));
	}
}
