/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

/**
 * The language of a person's profile, read through the directory: the same from
 * the user, from its view and from what the directory of the services sends.
 */
class UserInfosLanguageTest {

	private static User user(String langCode) {
		final User user = new User();
		user.setUsername("anna@example.com");
		user.setName("Anna");
		user.setLangCode(langCode);
		return user;
	}

	@Test
	void theLanguageOfTheProfileIsRead() {
		assertEquals("it", new UserInfosImpl(user("it")).getLangCode());
		assertEquals("it", UserInfos.of(user("it")).getLangCode());
		assertNull(new UserInfosImpl(user(null)).getLangCode(), "a person who chose none");
	}

	@Test
	void aDirectoryThatDoesNotKeepItSaysNone() {
		final UserInfos kept = new UserInfos() {
			public String getUsername() { return "bruno@example.com"; }
			public String getName() { return "Bruno"; }
			public String getSourname() { return null; }
			public Boolean getDisabled() { return false; }
			public Map<String, Object> getCustomInfos() { return Map.of(); }
			public List<String> getRoles() { return List.of(); }
			public String getEmail() { return null; }
			public String getOauth2RegistrationId() { return null; }
			public String getOauth2Subject() { return null; }
		};
		assertNull(kept.getLangCode());
	}

	@Test
	void theLanguageTravelsWithTheInfosBetweenTheServices() {
		final JsonMapper mapper = JsonMapper.builder().build();
		final String sent = mapper.writeValueAsString(new UserInfosImpl(user("de")));
		assertEquals("de", mapper.readValue(sent, UserInfosImpl.class).getLangCode());
	}
}
