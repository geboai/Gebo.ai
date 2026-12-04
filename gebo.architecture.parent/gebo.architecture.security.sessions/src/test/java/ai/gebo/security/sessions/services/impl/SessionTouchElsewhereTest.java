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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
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
import ai.gebo.security.sessions.services.IGUserSessionService;

/**
 * A touch another service saw and reported later is recorded by the sessions store
 * by the rule of a request authenticated here, as of when it was seen: at most once
 * a minute per session, never moving the last activity back.
 */
class SessionTouchElsewhereTest {

	private MongoTemplate mongo;
	private GUserSessionServiceImpl sessions;

	@BeforeEach
	void setUp() {
		mongo = mock(MongoTemplate.class);
		sessions = storeOver(mongo);
	}

	private static GUserSessionServiceImpl storeOver(MongoTemplate mongo) {
		return new GUserSessionServiceImpl(mock(GUserSessionRepository.class), mongo,
				mock(LocalJwtTokenProvider.class));
	}

	/** The claims a touch carries for a login's token. */
	private static Map<String, Object> sessionClaims(String sessionId) {
		Map<String, Object> claims = new HashMap<>();
		claims.put(LocalJwtTokenProvider.SESSION_ID_CLAIM, sessionId);
		claims.put("sub", "mario.rossi@example.org");
		claims.put(LocalJwtTokenProvider.AUTH_TYPE_CLAIM, "LOCAL_JWT");
		claims.put(LocalJwtTokenProvider.AUTH_PROVIDER_CLAIM, "local");
		claims.put("exp", 1_900_000_000);
		return claims;
	}

	private static List<Update> upserts(MongoTemplate mongo, int count) {
		ArgumentCaptor<Update> updates = ArgumentCaptor.forClass(Update.class);
		verify(mongo, times(count)).upsert(any(Query.class), updates.capture(), eq(GUserSession.class));
		return updates.getAllValues();
	}

	private static Document part(Update update, String operator) {
		return (Document) update.getUpdateObject().get(operator);
	}

	@Test
	void aTouchSeenElsewhereIsRecordedLikeOneSeenHereAsOfItsTime() {
		long seenAt = System.currentTimeMillis() - 90_000L;
		sessions.touch("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox", seenAt);
		MongoTemplate hereMongo = mock(MongoTemplate.class);
		storeOver(hereMongo).touch("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox");

		Update elsewhere = upserts(mongo, 1).get(0);
		Update here = upserts(hereMongo, 1).get(0);
		Document set = new Document(part(elsewhere, "$set"));
		Document setOnInsert = new Document(part(elsewhere, "$setOnInsert"));
		Document hereSet = new Document(part(here, "$set"));
		Document hereSetOnInsert = new Document(part(here, "$setOnInsert"));
		assertThat(set.get("lastSeen")).isEqualTo(new Date(seenAt));
		assertThat(setOnInsert.get("firstSeen")).isEqualTo(new Date(seenAt));
		assertThat(setOnInsert.get("dateCreated")).isEqualTo(new Date(seenAt));
		// but for the time, the same record
		for (Document document : new Document[] { set, setOnInsert, hereSet, hereSetOnInsert }) {
			document.remove("lastSeen");
			document.remove("firstSeen");
			document.remove("dateCreated");
		}
		assertThat(set).isEqualTo(hereSet).containsEntry("lastTokenId", "jti-1")
				.containsEntry("lastClientIp", "192.168.1.10").containsEntry("lastUserAgent", "Firefox")
				.containsEntry("expiresAt", new Date(1_900_000_000_000L));
		assertThat(setOnInsert).isEqualTo(hereSetOnInsert)
				.containsEntry("username", "mario.rossi@example.org").containsEntry("kind", "SESSION")
				.containsEntry("authType", "LOCAL_JWT").containsEntry("authProvider", "local");
	}

	@Test
	void aSessionIsRecordedAtMostOnceAMinuteAndItsLastActivityNeverGoesBack() {
		long now = System.currentTimeMillis();
		sessions.touch("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox", now - 300_000L);
		// within the minute of the last one recorded
		sessions.touch("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox", now - 270_000L);
		// older than the last one recorded
		sessions.touch("jti-1", sessionClaims("session-1"), "192.168.1.11", "Chrome", now - 400_000L);
		// a minute and more after it
		sessions.touch("jti-2", sessionClaims("session-1"), "192.168.1.12", "Safari", now - 200_000L);
		// within the minute of that one
		sessions.touch("jti-3", sessionClaims("session-1"), "192.168.1.13", "Edge", now - 170_000L);

		List<Update> recorded = upserts(mongo, 2);
		assertThat(part(recorded.get(0), "$set").get("lastSeen")).isEqualTo(new Date(now - 300_000L));
		assertThat(part(recorded.get(1), "$set")).containsEntry("lastSeen", new Date(now - 200_000L))
				.containsEntry("lastClientIp", "192.168.1.12").containsEntry("lastUserAgent", "Safari");
	}

	@Test
	void aTimeAfterNowIsTakenAsNow() {
		long before = System.currentTimeMillis();
		sessions.touch("jti-1", sessionClaims("session-1"), "192.168.1.10", "Firefox", before + 3_600_000L);

		Date lastSeen = (Date) part(upserts(mongo, 1).get(0), "$set").get("lastSeen");
		assertThat(lastSeen.getTime()).isBetween(before, System.currentTimeMillis());
	}

	@Test
	void aTokenOfNoSessionIsNotRecorded() {
		sessions.touch("jti-9", Map.of("sub", "gebo-system"), "10.0.0.5", "ReactorNetty",
				System.currentTimeMillis());

		upserts(mongo, 0);
	}

	@Test
	void theObserverHandsTheStoreWhenTheTouchWasSeen() {
		IGUserSessionService store = mock(IGUserSessionService.class);
		Map<String, Object> claims = sessionClaims("session-1");

		new SessionRevocationChecker(store).onAuthenticatedElsewhere("jti-1", claims, "192.168.1.10", "Firefox",
				1_764_500_000_000L);

		verify(store).touch("jti-1", claims, "192.168.1.10", "Firefox", 1_764_500_000_000L);
	}
}
