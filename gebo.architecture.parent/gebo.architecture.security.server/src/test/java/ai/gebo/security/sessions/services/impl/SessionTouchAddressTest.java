/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.sessions.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Map;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import ai.gebo.security.sessions.model.GUserSession;
import ai.gebo.security.sessions.repository.GUserSessionRepository;

/**
 * The address and the user agent of a session are those of the last touch that
 * carried them: a touch without them refreshes the session's last activity and
 * keeps them, and a new session touched without them has none.
 */
class SessionTouchAddressTest {

	private MongoTemplate mongo;
	private GUserSessionServiceImpl sessions;

	@BeforeEach
	void setUp() {
		mongo = mock(MongoTemplate.class);
		sessions = new GUserSessionServiceImpl(mock(GUserSessionRepository.class), mongo,
				mock(LocalJwtTokenProvider.class));
	}

	private static Map<String, Object> sessionClaims(String sessionId) {
		return Map.of(LocalJwtTokenProvider.SESSION_ID_CLAIM, sessionId, "sub", "mario.rossi@example.org");
	}

	/** The upsert of the touch, as Mongo receives it: $set and $setOnInsert. */
	private Document upsert() {
		ArgumentCaptor<Update> update = ArgumentCaptor.forClass(Update.class);
		verify(mongo).upsert(any(Query.class), update.capture(), eq(GUserSession.class));
		return update.getValue().getUpdateObject();
	}

	private static Document part(Document upsert, String operator) {
		return (Document) upsert.get(operator);
	}

	@Test
	void aTouchWithAnAddressAndAUserAgentRecordsThem() {
		sessions.touch("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");

		assertThat(part(upsert(), "$set")).containsEntry("lastClientIp", "192.168.1.10")
				.containsEntry("lastUserAgent", "Firefox").containsKey("lastSeen");
	}

	@Test
	void aTouchWithoutThemRefreshesTheLastActivityAndKeepsThem() {
		sessions.touch("jti-1", sessionClaims("session-1"), null, null);

		Document upsert = upsert();
		// neither set nor set on insert: an existing record keeps its own
		assertThat(part(upsert, "$set")).containsKeys("lastSeen", "lastTokenId")
				.doesNotContainKeys("lastClientIp", "lastUserAgent");
		assertThat(part(upsert, "$setOnInsert")).doesNotContainKeys("lastClientIp", "lastUserAgent");
	}

	@Test
	void aNewSessionTouchedWithoutAnAddressHasNone() {
		sessions.touch("jti-1", sessionClaims("session-new"), null, "Firefox");

		Document upsert = upsert();
		assertThat(part(upsert, "$set")).doesNotContainKey("lastClientIp").containsEntry("lastUserAgent", "Firefox");
		assertThat(part(upsert, "$setOnInsert")).doesNotContainKey("lastClientIp")
				.containsEntry("username", "mario.rossi@example.org");
	}

	@Test
	void aTouchSeenElsewhereWithoutThemKeepsThemToo() {
		sessions.touch("jti-1", sessionClaims("session-1"), null, null, System.currentTimeMillis() - 90_000L);

		assertThat(part(upsert(), "$set")).containsKey("lastSeen").doesNotContainKeys("lastClientIp",
				"lastUserAgent");
	}
}
