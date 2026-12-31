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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;

/** A group inserted without a code: heimdall writes it, and the audit names it. */
class RestUsersAdminServiceInsertGroupTest {

	@Test
	void theCodeHeimdallGivesIsReturnedAndAudited() {
		HeimdallStub heimdall = new HeimdallStub();
		IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
		SecurityEvent event = new SecurityEvent(null, "admin", null, null, null, null, null, null, null);
		when(audit.newSecurityEvent()).thenReturn(event);
		heimdall.answers("{\"code\":\"hardware-design\",\"description\":\"Hardware Design\"}");
		UsersGroup group = new UsersGroup();
		group.setDescription("Hardware Design");

		UsersGroup saved = new RestUsersAdminService(heimdall.webClient(), HeimdallStub.urlResolver(),
				() -> "caller-token", HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, audit).insertGroup(group);

		assertThat(heimdall.last().json().get("code")).isNull();
		assertThat(saved.getCode()).isEqualTo("hardware-design");
		assertThat(event.getResourceId()).isEqualTo("hardware-design");
		verify(audit).log(event);
	}
}
