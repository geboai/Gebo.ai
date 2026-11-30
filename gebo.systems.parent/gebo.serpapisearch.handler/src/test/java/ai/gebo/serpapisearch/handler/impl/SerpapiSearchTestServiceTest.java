/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.serpapisearch.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;

import ai.gebo.model.OperationStatus;
import ai.gebo.restintegration.abstraction.layer.GeboInvalidAccessException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.serpapisearch.handler.model.SerpapiApiResponse;

class SerpapiSearchTestServiceTest {

	/** The HTTP client: answers, or refuses the key */
	static final class FakeRest extends RestTemplateWrapperService {
		private final boolean refuse;
		int calls = 0;

		FakeRest(boolean refuse) {
			this.refuse = refuse;
		}

		@SuppressWarnings("unchecked")
		@Override
		public <T> ResponseEntity<T> exchange(RequestEntity<Object> requestEntity,
				ParameterizedTypeReference<T> returnType) throws GeboRestIntegrationException {
			calls++;
			if (refuse) {
				throw new GeboInvalidAccessException("401 UNAUTHORIZED");
			}
			return (ResponseEntity<T>) ResponseEntity.ok(new SerpapiApiResponse());
		}
	}

	@Test
	void aKeyAnsweredPassesWithOneSearch() {
		FakeRest rest = new FakeRest(false);
		SerpapiSearchTestService service = new SerpapiSearchTestService(new SerpapiSearchApi(rest), null);
		OperationStatus<String> status = service.test("GOOD_KEY", "settings");
		assertFalse(status.isHasErrorMessages(), status.getMessages().toString());
		assertEquals(1, rest.calls, "one search per test");
	}

	@Test
	void aRefusedKeyIsTold() {
		SerpapiSearchTestService service = new SerpapiSearchTestService(new SerpapiSearchApi(new FakeRest(true)),
				null);
		OperationStatus<String> status = service.test("BAD_KEY", null);
		assertTrue(status.isHasErrorMessages());
		assertEquals("SerpApi refused the settings", status.getMessages().get(0).getSummary());
	}

	@Test
	void noKeyIsAMissingValueWithoutAnySearch() {
		FakeRest rest = new FakeRest(false);
		SerpapiSearchTestService service = new SerpapiSearchTestService(new SerpapiSearchApi(rest), null);
		OperationStatus<String> status = service.test("", null);
		assertEquals("Missing value", status.getMessages().get(0).getSummary());
		assertEquals(0, rest.calls);
	}
}
