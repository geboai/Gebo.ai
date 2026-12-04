/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.llms.abstraction.layer.functions.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfosImpl;

/**
 * The e-mail a model is told of a user is the user's e-mail, which is no longer the
 * username; a user that has none is still told by its username, as before.
 */
class RestrictedUserInfosTest {

	private static User user(String username, String email) {
		User user = new User();
		user.setUsername(username);
		user.setEmail(email);
		return user;
	}

	@Test
	void theEmailIsTheUsersEmailWhenItHasOne() {
		User user = user("abianchi", "Anna.Bianchi@Example.com");

		assertEquals("anna.bianchi@example.com", RestrictedUserInfos.of(user).getEmail());
		assertEquals("abianchi", RestrictedUserInfos.of(user).getUsername());
		assertEquals("anna.bianchi@example.com", RestrictedUserInfos.of(new UserInfosImpl(user)).getEmail());
		assertEquals("abianchi", RestrictedUserInfos.of(new UserInfosImpl(user)).getUsername());
	}

	@Test
	void aUserWithoutAnEmailIsToldByItsUsername() {
		User user = user("anna.bianchi@example.com", null);

		assertEquals("anna.bianchi@example.com", RestrictedUserInfos.of(user).getEmail());
		assertEquals("anna.bianchi@example.com", RestrictedUserInfos.of(new UserInfosImpl(user)).getEmail());
	}
}
