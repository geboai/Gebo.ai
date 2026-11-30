/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

/** Switching DEBUG on never writes a request's credentials to the log. */
class SecurityHeaderUtilLogTest {
	private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.secret-payload.signature";
	private final Logger logger = (Logger) LoggerFactory.getLogger(SecurityHeaderUtil.class);
	private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
	private Level previous;

	@BeforeEach
	void attach() {
		previous = logger.getLevel();
		logger.setLevel(Level.DEBUG);
		appender.start();
		logger.addAppender(appender);
	}

	@AfterEach
	void detach() {
		logger.detachAppender(appender);
		logger.setLevel(previous);
	}

	@Test
	void theCredentialsOfARequestAreMaskedInTheDebugLog() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader("Authorization", "Bearer " + TOKEN);
		request.addHeader("Proxy-Authorization", "Basic dXNlcjpwYXNz");
		request.addHeader("Cookie", "SESSION=abc123");
		request.addHeader("X-AuthType", "LOCAL_JWT");

		SecurityHeaderData data = SecurityHeaderUtil.getSecurityHeaderData(request);

		// the token is still read for the authentication
		assertThat(data.getToken()).isEqualTo(TOKEN);
		String logged = String.join("\n", appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList());
		assertThat(logged).doesNotContain(TOKEN).doesNotContain("dXNlcjpwYXNz").doesNotContain("abc123")
				.contains("Header[Authorization]=Bearer ***").contains("Header[Proxy-Authorization]=Basic ***")
				.contains("Header[Cookie]=***").contains("Header[X-AuthType]=LOCAL_JWT");
	}

	@Test
	void anAuthorizationWithoutSchemeIsMaskedWhole() {
		assertThat(SecurityHeaderUtil.loggable("authorization", TOKEN)).isEqualTo("***");
		assertThat(SecurityHeaderUtil.loggable("Set-Cookie", "SESSION=abc; HttpOnly")).isEqualTo("***");
		assertThat(SecurityHeaderUtil.loggable("Accept", "application/json")).isEqualTo("application/json");
		assertThat(SecurityHeaderUtil.loggable("Authorization", null)).isNull();
	}
}
