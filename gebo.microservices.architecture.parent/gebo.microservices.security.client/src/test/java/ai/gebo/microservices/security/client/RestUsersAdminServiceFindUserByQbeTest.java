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

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityAuditLoggerService;

/**
 * The users heimdall finds by example come back as users: the page it answers
 * carries user infos, which are read into the concrete class.
 */
class RestUsersAdminServiceFindUserByQbeTest {

	private static final String PAGE = "{\"content\":[{\"username\":\"mario.rossi\",\"name\":\"Mario\","
			+ "\"sourname\":\"Rossi\",\"roles\":[\"USER\"],\"email\":\"mario.rossi@example.org\","
			+ "\"oauth2RegistrationId\":\"keycloak-main\"}],\"totalElements\":21,\"number\":1,\"size\":20}";

	private HeimdallStub heimdall;
	private RestUsersAdminService users;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		users = new RestUsersAdminService(heimdall.webClient(), HeimdallStub.urlResolver(), () -> "caller-token",
				HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, mock(IGSecurityAuditLoggerService.class));
	}

	private static void assertTheFoundUser(Page<UserInfos> page) {
		assertThat(page.getTotalElements()).isEqualTo(21);
		assertThat(page.getNumber()).isEqualTo(1);
		List<UserInfos> found = page.getContent();
		assertThat(found).hasSize(1);
		assertThat(found.get(0).getUsername()).isEqualTo("mario.rossi");
		assertThat(found.get(0).getName()).isEqualTo("Mario");
		assertThat(found.get(0).getSourname()).isEqualTo("Rossi");
		assertThat(found.get(0).getRoles()).containsExactly("USER");
		assertThat(found.get(0).getEmail()).isEqualTo("mario.rossi@example.org");
		assertThat(found.get(0).getOauth2RegistrationId()).isEqualTo("keycloak-main");
	}

	@Test
	void theUsersFoundByAUserExampleAreRead() {
		heimdall.answers(PAGE);

		Page<UserInfos> page = users.findUserByQbe(new User(), PageRequest.of(1, 20));

		assertThat(heimdall.last().url().getPath()).endsWith("/findUserByQbe");
		assertTheFoundUser(page);
	}

	@Test
	void theUsersFoundByAnEditableUserExampleAreRead() {
		heimdall.answers(PAGE);

		Page<UserInfos> page = users.findUserByQbe(new EditableUser(), PageRequest.of(1, 20));

		assertThat(heimdall.last().url().getPath()).endsWith("/findEditableUserByQbe");
		assertTheFoundUser(page);
	}
}
