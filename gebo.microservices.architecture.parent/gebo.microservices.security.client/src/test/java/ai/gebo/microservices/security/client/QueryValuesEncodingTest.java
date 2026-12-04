/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;

/**
 * A username in a query string reaches heimdall as it is: a {@code +}, which a
 * plus-addressed e-mail has and a query string reads as a space, is sent as
 * {@code %2B}.
 */
class QueryValuesEncodingTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH + "/";
	private static final String PLUS_ADDRESSED = "mario.rossi+gebo@example.org";

	private HeimdallStub heimdall;
	private RestSecurityDirectory directory;
	private RestUsersAdminService usersAdmin;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
		when(audit.newSecurityEvent())
				.thenAnswer(x -> new SecurityEvent(null, null, null, null, null, null, null, null, null));
		directory = new RestSecurityDirectory(heimdall.webClient(), HeimdallStub.urlResolver(), () -> "caller-token",
				HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, new GeboTtlCache(Duration.ZERO, 100), audit);
		usersAdmin = new RestUsersAdminService(heimdall.webClient(), HeimdallStub.urlResolver(), () -> "caller-token",
				HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, audit);
	}

	@Test
	void theDirectorySendsThePlusOfAUsernameEncoded() {
		heimdall.answers(null);
		directory.findUserByUsername(PLUS_ADDRESSED);
		assertThat(heimdall.last().url()).hasToString(URL + "findUserByUsername?username=mario.rossi%2Bgebo%40example.org");

		heimdall.answers("[]");
		directory.findGroupsOfUser(PLUS_ADDRESSED);
		assertThat(heimdall.last().url()).hasToString(URL + "findGroupsOfUser?username=mario.rossi%2Bgebo%40example.org");
	}

	@Test
	void theUsersAdministrationSendsThePlusOfAUsernameEncoded() {
		heimdall.answers(null);
		usersAdmin.findUserByUsername(PLUS_ADDRESSED);
		assertThat(heimdall.last().url().getRawQuery()).isEqualTo("email=mario.rossi%2Bgebo%40example.org");
	}

	@Test
	void whatAQueryStringReservesIsEncodedToo() {
		heimdall.answers(null);
		directory.findUserByUsername("a&b=c d#e%f");
		assertThat(heimdall.last().url().getRawQuery()).isEqualTo("username=a%26b%3Dc%20d%23e%25f");
	}
}
