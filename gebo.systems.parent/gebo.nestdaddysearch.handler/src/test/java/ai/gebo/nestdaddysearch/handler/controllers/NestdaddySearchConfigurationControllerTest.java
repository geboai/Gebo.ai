/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.nestdaddysearch.handler.controllers;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.model.OperationStatus;
import ai.gebo.restintegration.abstraction.layer.GeboInvalidAccessException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.nestdaddysearch.handler.impl.NestdaddySearchTestService;
import ai.gebo.nestdaddysearch.handler.impl.NestdaddyTestClients;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.model.NestdaddySearchConfig;
import ai.gebo.nestdaddysearch.handler.repository.GNestdaddySearchApiCredentialsRepository;

class NestdaddySearchConfigurationControllerTest {

	static final class RefusingRest extends RestTemplateWrapperService {
		@Override
		public <T> ResponseEntity<T> exchange(URI url, HttpMethod method, HttpEntity<?> requestEntity,
				Class<T> responseType) throws GeboRestIntegrationException {
			throw new GeboInvalidAccessException("401 UNAUTHORIZED");
		}
	}

	@Test
	void refusedSettingsAreNotStored() throws Exception {
		GNestdaddySearchApiCredentialsRepository repository = mock(GNestdaddySearchApiCredentialsRepository.class);
		IGPersistentObjectManager persistence = mock(IGPersistentObjectManager.class);
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
		NestdaddySearchTestService testService = NestdaddyTestClients.testService(new RefusingRest(), secrets);
		NestdaddySearchConfigurationController controller = new NestdaddySearchConfigurationController(repository,
				persistence, secrets, testService, audit);

		NestdaddySearchConfig config = new NestdaddySearchConfig();
		config.setApiKey("BAD_KEY");
		config.setEnabled(true);
		OperationStatus<GNestdaddySearchApiCredentials> status = controller.fastInsertNestdaddySearchApiCredentials(config);

		assertTrue(status.isHasErrorMessages());
		assertNull(status.getResult());
		// no secret stored, nothing saved, no configuration change audited
		verifyNoInteractions(secrets, persistence, repository, audit);
	}
}
